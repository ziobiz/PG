package com.pg.urlpay;

import com.pg.entity.MerchantPgBinding;
import com.pg.service.ChillPayService;
import com.pg.service.ElementPayPaymentService;
import com.pg.service.EximbayPaymentService;
import com.pg.service.IlkPaymentService;
import com.pg.service.JpayPaymentService;
import com.pg.service.QxipayPaymentService;
import com.pg.service.OmspayPaymentService;
import com.pg.service.PaysoPaymentService;
import com.pg.service.KsnetPaymentService;
import com.pg.service.TazapayPaymentService;
import com.pg.service.OmisePaymentService;
import com.pg.service.QbangPaymentService;
import com.pg.service.MerchantPayLimitService;
import com.pg.service.MerchantPgBindingRouterService;
import com.pg.service.PayCardPolicyService;
import com.pg.service.UrlPayChargeResolutionService;
import com.pg.util.CardBrandScopeUtil;
import com.pg.util.QrWalletScopeUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 통합 URL 결제 승인 라우팅 — 운영 PG의 {@link UrlPaySaleChannel} 에 따라 어댑터로 위임합니다.
 */
@Service
public class UrlPaySaleDispatcher {

    private final ChillPayService chillPayService;
    private final JpayPaymentService jpayPaymentService;
    private final EximbayPaymentService eximbayPaymentService;
    private final ElementPayPaymentService elementPayPaymentService;
    private final IlkPaymentService ilkPaymentService;
    private final QxipayPaymentService qxipayPaymentService;
    private final OmspayPaymentService omspayPaymentService;
    private final PaysoPaymentService paysoPaymentService;
    private final KsnetPaymentService ksnetPaymentService;
    private final TazapayPaymentService tazapayPaymentService;
    private final OmisePaymentService omisePaymentService;
    private final QbangPaymentService qbangPaymentService;
    private final UrlPayVendorCapabilityRegistry capabilityRegistry;
    private final UrlPayChargeResolutionService urlPayChargeResolutionService;
    private final MerchantPgBindingRouterService pgBindingRouter;
    private final PayCardPolicyService payCardPolicyService;
    private final MerchantPayLimitService merchantPayLimitService;
    private final QrPaymentMeansService qrPaymentMeansService;
    private final com.pg.service.BlockedCustomerService blockedCustomerService;

    public UrlPaySaleDispatcher(ChillPayService chillPayService,
                                JpayPaymentService jpayPaymentService,
                                EximbayPaymentService eximbayPaymentService,
                                ElementPayPaymentService elementPayPaymentService,
                                IlkPaymentService ilkPaymentService,
                                QxipayPaymentService qxipayPaymentService,
                                OmspayPaymentService omspayPaymentService,
                                PaysoPaymentService paysoPaymentService,
                                KsnetPaymentService ksnetPaymentService,
                                TazapayPaymentService tazapayPaymentService,
                                OmisePaymentService omisePaymentService,
                                QbangPaymentService qbangPaymentService,
                                UrlPayVendorCapabilityRegistry capabilityRegistry,
                                UrlPayChargeResolutionService urlPayChargeResolutionService,
                                MerchantPgBindingRouterService pgBindingRouter,
                                PayCardPolicyService payCardPolicyService,
                                MerchantPayLimitService merchantPayLimitService,
                                QrPaymentMeansService qrPaymentMeansService,
                                com.pg.service.BlockedCustomerService blockedCustomerService) {
        this.chillPayService = chillPayService;
        this.jpayPaymentService = jpayPaymentService;
        this.eximbayPaymentService = eximbayPaymentService;
        this.elementPayPaymentService = elementPayPaymentService;
        this.ilkPaymentService = ilkPaymentService;
        this.qxipayPaymentService = qxipayPaymentService;
        this.omspayPaymentService = omspayPaymentService;
        this.paysoPaymentService = paysoPaymentService;
        this.ksnetPaymentService = ksnetPaymentService;
        this.tazapayPaymentService = tazapayPaymentService;
        this.omisePaymentService = omisePaymentService;
        this.qbangPaymentService = qbangPaymentService;
        this.capabilityRegistry = capabilityRegistry;
        this.urlPayChargeResolutionService = urlPayChargeResolutionService;
        this.pgBindingRouter = pgBindingRouter;
        this.payCardPolicyService = payCardPolicyService;
        this.merchantPayLimitService = merchantPayLimitService;
        this.qrPaymentMeansService = qrPaymentMeansService;
        this.blockedCustomerService = blockedCustomerService;
    }

    /**
     * 금액·통화 해석 후 PG 승인 API 호출.
     *
     * @return PG 어댑터 결과 맵({@code success}, …) 또는 실패 맵
     */
    public Map<String, Object> executeSale(Long orgUnitId,
                                           Map<String, Object> body,
                                           HttpServletRequest request,
                                           String clientIp) {
        /* 성명·카드명의 — 전 PG 공통 영문만 (한글·가나 등 차단) */
        Map<String, Object> latinFail = IcipayBuyerContactUtil.failMapIfBuyerNameNotLatin(body);
        if (latinFail != null) {
            return latinFail;
        }
        String cardBrand = "";
        String qrWallet = firstNonBlank(body, "qrWallet", "qrWalletCode");
        String payMeans = firstNonBlank(body, "payMeans", "paymentMeans");
        boolean qrSale = !qrWallet.isBlank() || "QR".equalsIgnoreCase(payMeans);
        if (qrSale && !qrPaymentMeansService.qrMeansAllowed(orgUnitId)) {
            return fail("QR 결제를 사용할 수 없습니다.", "QR_MEANS_DISABLED");
        }
        if (!qrSale) {
            cardBrand = payCardPolicyService.normalizeSaleCardBrand(body);
            if (cardBrand.isBlank()) {
                cardBrand = firstNonBlank(body, "cardBrand", "payCardBrand");
            }
        } else if (qrWallet.isBlank()) {
            qrWallet = "PAYPAY";
            /* 가맹에 등록된 QR 지갑 우선(QBANG → PAYPAY) */
            var wallets = qrPaymentMeansService.listOperationalQrWalletsIfAllowed(orgUnitId);
            if (wallets != null && wallets.stream().anyMatch(w -> QrWalletScopeUtil.QBANG.equalsIgnoreCase(w))) {
                qrWallet = QrWalletScopeUtil.QBANG;
            } else if (wallets != null && wallets.stream().anyMatch(w -> QrWalletScopeUtil.PAYPAY.equalsIgnoreCase(w))) {
                qrWallet = QrWalletScopeUtil.PAYPAY;
            } else {
                qrWallet = QrWalletScopeUtil.PAYPAY;
            }
            body.put("payMeans", "QR");
        }
        String currency = firstNonBlank(body, "currency", "displayCurrency");
        MerchantPgBindingRouterService.RoutingHint hint = qrSale
                ? MerchantPgBindingRouterService.RoutingHint.qr(qrWallet, currency)
                : MerchantPgBindingRouterService.RoutingHint.standard(cardBrand, currency);
        String paymentMethod = firstNonBlank(body, "paymentMethod", "payMethod", "apm");
        boolean apmSale = !qrSale && com.pg.service.TazapayPaymentMethodCatalog.isApm(paymentMethod);
        Optional<MerchantPgBinding> binding;
        if (apmSale && pgBindingRouter.hasOperationalTazapayApmMeans(orgUnitId)) {
            binding = pgBindingRouter.resolveTazapayApmBinding(orgUnitId, currency);
        } else {
            binding = pgBindingRouter.resolveOperationalBinding(orgUnitId, hint);
        }
        String opPg = "";
        if (binding.isPresent() && binding.get().getPgCd() != null) {
            opPg = binding.get().getPgCd().trim();
        }
        if (opPg.isBlank() && !qrSale) {
            var routes = pgBindingRouter.listOperationalRouteSummaries(orgUnitId, false);
            if (routes != null && !routes.isEmpty() && routes.get(0).get("pgCd") != null) {
                opPg = String.valueOf(routes.get(0).get("pgCd")).trim();
            }
        }
        if (qrSale && binding.isEmpty()) {
            return fail("QR 결제를 처리할 운영 결제대행사가 없습니다. 가맹 결제대행사 설정의 QR 지갑을 확인하세요.",
                    "QR_PG_NOT_CONFIGURED");
        }
        Map<String, Object> cardBlock = qrSale
                ? null
                : payCardPolicyService.saleFailIfCardRejected(orgUnitId, opPg, body);
        if (cardBlock != null) {
            return cardBlock;
        }
        String blockLang = firstNonBlank(body, "lang", "langCode", "language");
        var customerBlock = blockedCustomerService.checkBlockedFromBody(body, blockLang);
        if (customerBlock.isPresent()) {
            return customerBlock.get();
        }
        var pendingNotice = blockedCustomerService.pendingNoticeFromBody(body, blockLang, true);
        if (pendingNotice.isPresent()) {
            return pendingNotice.get();
        }
        if (binding.isEmpty()) {
            if (pgBindingRouter.isMultiPgRoutingEnabled()
                    && !CardBrandScopeUtil.toScopeLetter(cardBrand).isEmpty()) {
                return fail("이 카드 브랜드에 해당하는 운영 결제대행사가 없습니다. 가맹 결제대행사 설정의 카드브랜드를 확인하세요.",
                        "CARD_BRAND_PG_NOT_CONFIGURED");
            }
            return fail("URL 결제를 처리할 결제대행사(운영·연동용도 URL결제)가 없습니다.", "URL_PAYMENT_PG_MISSING");
        }
        opPg = binding.get().getPgCd() != null ? binding.get().getPgCd().trim() : opPg;
        UrlPayVendorCapability cap = capabilityRegistry.resolve(opPg);
        try {
            UrlPayChargeResolutionService.ResolvedCharge charge =
                    urlPayChargeResolutionService.resolve(orgUnitId, body, opPg);
            body.put("amount", charge.pgAmount().stripTrailingZeros().toPlainString());
            body.put("currency", charge.settlementCurrency());
            if (charge.shopperDisplayAmount() != null) {
                body.put("shopperDisplayAmount", charge.shopperDisplayAmount().stripTrailingZeros().toPlainString());
            }
            if (charge.shopperDisplayCurrency() != null && !charge.shopperDisplayCurrency().isBlank()) {
                body.put("shopperDisplayCurrency", charge.shopperDisplayCurrency());
            }
            String lang = firstNonBlank(body, "lang", "langCode", "language");
            var limitBlock = merchantPayLimitService.check(orgUnitId, charge.pgAmount(), charge.settlementCurrency(), lang);
            if (limitBlock.isPresent()) {
                return limitBlock.get();
            }
        } catch (IllegalArgumentException ex) {
            return fail(UrlPayChargeResolutionService.failMessageForCode(ex.getMessage()), ex.getMessage());
        }
        return switch (cap.saleChannel()) {
            case JPAY_INLINE_SALE -> jpayPaymentService.executeDirectSale(orgUnitId, body, request, clientIp);
            case EXIMBAY_READY_SALE -> eximbayPaymentService.executeReady(orgUnitId, body, request, clientIp);
            case ELEMENTPAY_INIT_PAYMENT -> elementPayPaymentService.executeInitPayment(orgUnitId, body, request, clientIp);
            case ILK_INLINE_SALE -> ilkPaymentService.executeSale(orgUnitId, body, request, clientIp);
            case QXIPAY_INLINE_SALE -> qxipayPaymentService.executeSale(orgUnitId, body, request, clientIp);
            case OMSPAY_REDIRECT_SALE -> omspayPaymentService.startRedirect(orgUnitId, body, request, clientIp);
            case QBANG_QR_SALE -> qbangPaymentService.startQr(orgUnitId, body, request, clientIp);
            case PAYSO_REDIRECT_SALE -> paysoPaymentService.startRedirect(orgUnitId, body, request, clientIp);
            case KSNET_SDK_SALE -> ksnetPaymentService.executeSale(orgUnitId, body, request, clientIp);
            case TAZAPAY_EMBED_SALE -> tazapayPaymentService.executeSale(orgUnitId, body, request, clientIp);
            case OMISE_INLINE_SALE -> omisePaymentService.executeSale(orgUnitId, body, request, clientIp);
            case OX_APPROVAL_PENDING -> fail(
                    "카드 승인을 준비 중입니다. 잠시 후 다시 시도해 주세요.",
                    "APPROVAL_NOT_READY");
            case CHILLPAY_DIRECT_CREDIT -> fail(
                    "ChillPay URL 결제는 POST /api/pay/chillpay/direct-credit 를 사용하세요(CCD 토큰 필요).",
                    "USE_CHILLPAY_DIRECT_CREDIT");
            case NOT_REGISTERED -> fail(
                    "이 PG(" + cap.operationalPgCd() + ")의 URL 결제 승인 어댑터가 아직 등록되지 않았습니다.",
                    "URL_PAY_SALE_NOT_REGISTERED");
        };
    }

    public UrlPayVendorCapability resolveCapability(Long orgUnitId, String cardBrand, String currency) {
        String opPg = pgBindingRouter.resolveOperationalPgCd(
                orgUnitId, MerchantPgBindingRouterService.RoutingHint.standard(cardBrand, currency));
        if (opPg.isEmpty()) {
            opPg = chillPayService.resolveUrlPayOperationalPgCd(orgUnitId);
        }
        return capabilityRegistry.resolve(opPg);
    }

    public UrlPayVendorCapability resolveCapability(Long orgUnitId) {
        return resolveCapability(orgUnitId, null, null);
    }

    private static String firstNonBlank(Map<String, Object> body, String... keys) {
        if (body == null || keys == null) {
            return "";
        }
        for (String key : keys) {
            Object v = body.get(key);
            if (v != null && !v.toString().isBlank()) {
                return v.toString().trim();
            }
        }
        return "";
    }

    private static Map<String, Object> fail(String message, String code) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", false);
        out.put("message", message);
        out.put("errorCode", code != null ? code : "URL_PAY_SALE_FAILED");
        return out;
    }
}
