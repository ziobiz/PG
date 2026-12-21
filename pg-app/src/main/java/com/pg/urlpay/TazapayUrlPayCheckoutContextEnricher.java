package com.pg.urlpay;

import com.pg.entity.MerchantProfile;
import com.pg.entity.PgAgency;
import com.pg.integration.pg.PgVendor;
import com.pg.repository.PgAgencyRepository;
import com.pg.service.TazapayCardCheckoutModeResolver;
import com.pg.service.TazapayMerchantMethodScopeService;
import com.pg.service.TazapayPaymentMethodCatalog;
import com.pg.service.UrlPayDisplayFxService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * tp(Tazapay) checkout-context 보강: 결제수단 목록({@code tazapayPaymentMethods}).
 *
 * <p>노출 = 본사 허용 ∩ 가맹 {@code tazapay_method_scope}.
 * APM은 리다이렉트. 카드는 가맹·본사 설정에 따라 INLINE 또는 HOSTED.
 */
@Component
public class TazapayUrlPayCheckoutContextEnricher implements UrlPayCheckoutContextEnricher {

    private final PgAgencyRepository pgAgencyRepository;
    private final TazapayMerchantMethodScopeService methodScopeService;
    private final UrlPayDisplayFxService urlPayDisplayFxService;
    private final TazapayCardCheckoutModeResolver cardCheckoutModeResolver;

    public TazapayUrlPayCheckoutContextEnricher(PgAgencyRepository pgAgencyRepository,
                                                TazapayMerchantMethodScopeService methodScopeService,
                                                UrlPayDisplayFxService urlPayDisplayFxService,
                                                TazapayCardCheckoutModeResolver cardCheckoutModeResolver) {
        this.pgAgencyRepository = pgAgencyRepository;
        this.methodScopeService = methodScopeService;
        this.urlPayDisplayFxService = urlPayDisplayFxService;
        this.cardCheckoutModeResolver = cardCheckoutModeResolver;
    }

    @Override
    public boolean supports(UrlPayVendorCapability capability) {
        return capability != null
                && PgVendor.TAZAPAY.equals(capability.vendorFamily())
                && UrlPayInlineWidgetKind.TAZAPAY_EMBED.equals(capability.inlineWidgetKind());
    }

    @Override
    public void enrich(Map<String, Object> data,
                       Long orgUnitId,
                       Optional<MerchantProfile> profile,
                       HttpServletRequest request) {
        data.put("pgVendor", "ICOPAY");
        Map<String, Object> hints = new LinkedHashMap<>();
        if (request != null) {
            String qFlow = firstNonBlank(request.getParameter("tzFlow"), request.getParameter("integrationMode"));
            if (!qFlow.isBlank()) {
                hints.put("tzFlow", qFlow);
                hints.put("integrationMode", qFlow);
            }
        }
        String mode = cardCheckoutModeResolver.resolve(orgUnitId, hints);
        data.put("integrationMode", mode);
        data.put("tazapayCardMode", mode);
        data.put("tazapayHostedCard", TazapayCardCheckoutModeResolver.isHosted(mode));

        List<String> visible = methodScopeService.resolveOrEmpty(orgUnitId);
        data.put("tazapayPaymentMethods", TazapayPaymentMethodCatalog.toPublicMethodList(visible));
        data.put("tazapayMethodsVisible", TazapayPaymentMethodCatalog.toCsv(visible));
        data.put("tazapayCardOnly", TazapayPaymentMethodCatalog.isCardOnly(visible));
        data.put("tazapayApmEnabled", visible.stream().anyMatch(TazapayPaymentMethodCatalog::isApm));
        data.put("paymentMethods", TazapayPaymentMethodCatalog.toPublicMethodList(visible));
        data.put("tazapayApmCurrency", "KRW");
        String fromCur = firstCurrency(data);
        if (!fromCur.isBlank()) {
            Optional<BigDecimal> perUnit = urlPayDisplayFxService.convertAmount(BigDecimal.ONE, fromCur, "KRW");
            if (perUnit.isPresent() && perUnit.get().compareTo(BigDecimal.ZERO) > 0) {
                data.put("tazapayApmKrwPerUnit", perUnit.get().stripTrailingZeros().toPlainString());
            }
        }

        String opPg = String.valueOf(data.getOrDefault("urlPayOperationalPgCd", "")).trim();
        Optional<PgAgency> agency = opPg.isEmpty() ? Optional.empty() : pgAgencyRepository.findByPgCd(opPg);
        boolean sandbox = agency
                .map(a -> "Y".equalsIgnoreCase(a.getSandboxYn() != null ? a.getSandboxYn().trim() : ""))
                .orElse(false);
        data.put("tazapaySandbox", sandbox);
        agency.ifPresent(a -> {
            Map<String, Object> hint = new LinkedHashMap<>();
            hint.put("sandbox", sandbox);
            data.put("tazapayHints", hint);
        });
    }

    private static String firstCurrency(Map<String, Object> data) {
        if (data == null) {
            return "";
        }
        String[] keys = {
                "checkoutCurrencyCode", "urlPaySettlementCurrencyCode", "defaultCurrency", "currency"
        };
        for (String key : keys) {
            Object v = data.get(key);
            if (v != null && !String.valueOf(v).isBlank()) {
                return String.valueOf(v).trim().toUpperCase();
            }
        }
        return "";
    }

    private static String firstNonBlank(String... vals) {
        if (vals == null) {
            return "";
        }
        for (String v : vals) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return "";
    }
}
