package com.pg.merchantdeploy;

import com.pg.integration.pg.PgVendor;
import com.pg.service.ChillPayService;
import com.pg.service.MerchantChatbotProductService;
import com.pg.service.MerchantPayLimitService;
import com.pg.service.UrlPayChargeResolutionService;
import com.pg.urlpay.CheckoutFailI18n;
import com.pg.urlpay.IcipayBuyerContactUtil;
import com.pg.urlpay.NeutralCheckoutRoute;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * PG 무관 통합 가맹 REDIRECT checkout — 운영 WEB PG({@link ChillPayService#resolveUrlPayOperationalPgCd})에 따라
 * ChillPay/JPAY prepare 로 위임합니다.
 */
@Service
public class MerchantUnifiedRedirectCheckoutService {

    private final ChillPayService chillPayService;
    private final MerchantChillpayRedirectCheckoutService chillpayRedirectCheckoutService;
    private final MerchantJpayRedirectCheckoutService jpayRedirectCheckoutService;
    private final MerchantEximbayInlineCheckoutService eximbayInlineCheckoutService;
    private final MerchantElementPayInlineCheckoutService elementPayInlineCheckoutService;
    private final MerchantIlkInlineCheckoutService ilkInlineCheckoutService;
    private final MerchantOxInlineCheckoutService oxInlineCheckoutService;
    private final MerchantQxipayInlineCheckoutService qxipayInlineCheckoutService;
    private final MerchantOmspayInlineCheckoutService omspayInlineCheckoutService;
    private final MerchantPaysoInlineCheckoutService paysoInlineCheckoutService;
    private final MerchantKsnetInlineCheckoutService ksnetInlineCheckoutService;
    private final MerchantTazapayInlineCheckoutService tazapayInlineCheckoutService;
    private final MerchantInlineCheckoutTokenService tokenService;
    private final MerchantChatbotProductService productService;
    private final MerchantApiIntegrationChannelService integrationChannelService;
    private final MerchantPayLimitService merchantPayLimitService;
    private final UrlPayChargeResolutionService urlPayChargeResolutionService;

    public MerchantUnifiedRedirectCheckoutService(ChillPayService chillPayService,
                                                  MerchantChillpayRedirectCheckoutService chillpayRedirectCheckoutService,
                                                  MerchantJpayRedirectCheckoutService jpayRedirectCheckoutService,
                                                  MerchantEximbayInlineCheckoutService eximbayInlineCheckoutService,
                                                  MerchantElementPayInlineCheckoutService elementPayInlineCheckoutService,
                                                  MerchantIlkInlineCheckoutService ilkInlineCheckoutService,
                                                  MerchantOxInlineCheckoutService oxInlineCheckoutService,
                                                  MerchantQxipayInlineCheckoutService qxipayInlineCheckoutService,
                                                  MerchantOmspayInlineCheckoutService omspayInlineCheckoutService,
                                                  MerchantPaysoInlineCheckoutService paysoInlineCheckoutService,
                                                  MerchantKsnetInlineCheckoutService ksnetInlineCheckoutService,
                                                  MerchantTazapayInlineCheckoutService tazapayInlineCheckoutService,
                                                  MerchantInlineCheckoutTokenService tokenService,
                                                  MerchantChatbotProductService productService,
                                                  MerchantApiIntegrationChannelService integrationChannelService,
                                                  MerchantPayLimitService merchantPayLimitService,
                                                  UrlPayChargeResolutionService urlPayChargeResolutionService) {
        this.chillPayService = chillPayService;
        this.chillpayRedirectCheckoutService = chillpayRedirectCheckoutService;
        this.jpayRedirectCheckoutService = jpayRedirectCheckoutService;
        this.eximbayInlineCheckoutService = eximbayInlineCheckoutService;
        this.elementPayInlineCheckoutService = elementPayInlineCheckoutService;
        this.ilkInlineCheckoutService = ilkInlineCheckoutService;
        this.oxInlineCheckoutService = oxInlineCheckoutService;
        this.qxipayInlineCheckoutService = qxipayInlineCheckoutService;
        this.omspayInlineCheckoutService = omspayInlineCheckoutService;
        this.paysoInlineCheckoutService = paysoInlineCheckoutService;
        this.ksnetInlineCheckoutService = ksnetInlineCheckoutService;
        this.tazapayInlineCheckoutService = tazapayInlineCheckoutService;
        this.tokenService = tokenService;
        this.productService = productService;
        this.integrationChannelService = integrationChannelService;
        this.merchantPayLimitService = merchantPayLimitService;
        this.urlPayChargeResolutionService = urlPayChargeResolutionService;
    }

    public Map<String, Object> prepare(Long orgUnitId, Map<String, Object> body, HttpServletRequest request) {
        Optional<String> redirectDeny = integrationChannelService.denyMessage(orgUnitId,
                MerchantApiIntegrationChannelService.Channel.API_BROKER_REDIRECT);
        if (redirectDeny.isPresent()) {
            return fail(redirectDeny.get(), MerchantApiIntegrationChannelService.CODE_INTEGRATION_CHANNEL_DISABLED);
        }
        Optional<Map<String, Object>> returnUrlReject = MerchantRedirectCheckoutPrepareUtil.rejectMerchantReturnUrlsInBody(body);
        if (returnUrlReject.isPresent()) {
            return returnUrlReject.get();
        }

        Map<String, String> buyer;
        try {
            buyer = IcipayBuyerContactUtil.extractAndValidateRequired(body);
        } catch (IcipayBuyerContactUtil.BuyerRequiredException ex) {
            return ex.toFailMap();
        } catch (IllegalArgumentException ex) {
            return CheckoutFailI18n.buyerRequiredGeneric();
        }

        String opPg = chillPayService.resolveUrlPayOperationalPgCd(orgUnitId);
        if (opPg == null || opPg.isBlank()) {
            return fail("URL 결제 운영 PG가 설정되지 않았습니다.", "URL_PAYMENT_PG_MISSING");
        }

        Map<String, Object> enriched = new LinkedHashMap<>(body != null ? body : Map.of());
        enriched.put("buyerPrefill", IcipayBuyerContactUtil.toPublicMap(buyer));

        try {
            UrlPayChargeResolutionService.ResolvedCharge charge =
                    urlPayChargeResolutionService.resolve(orgUnitId, enriched, opPg);
            Object langObj = enriched.get("lang");
            if (langObj == null) langObj = enriched.get("langCode");
            if (langObj == null) langObj = enriched.get("language");
            String lang = langObj != null ? langObj.toString() : "";
            Optional<Map<String, Object>> limitBlock =
                    merchantPayLimitService.check(orgUnitId, charge.pgAmount(), charge.settlementCurrency(), lang);
            if (limitBlock.isPresent()) {
                return limitBlock.get();
            }
        } catch (IllegalArgumentException ignored) {
            /* 금액 오류는 각 PG prepare 에서 처리 */
        }

        Map<String, Object> result;
        if (PgVendor.isJpayFamily(opPg)) {
            result = jpayRedirectCheckoutService.prepare(orgUnitId, enriched, request);
        } else if (PgVendor.isEximbayFamily(opPg)) {
            result = eximbayInlineCheckoutService.prepare(orgUnitId, enriched, request);
        } else if (PgVendor.isElementPayFamily(opPg)) {
            result = elementPayInlineCheckoutService.prepare(orgUnitId, enriched, request);
        } else if (PgVendor.isIlkFamily(opPg)) {
            result = ilkInlineCheckoutService.prepare(orgUnitId, enriched, request);
        } else if (PgVendor.isOxFamily(opPg)) {
            result = oxInlineCheckoutService.prepare(orgUnitId, enriched, request);
        } else if (PgVendor.isQxipayFamily(opPg)) {
            result = qxipayInlineCheckoutService.prepare(orgUnitId, enriched, request);
        } else if (PgVendor.isOmspayFamily(opPg)) {
            result = omspayInlineCheckoutService.prepare(orgUnitId, enriched, request);
        } else if (PgVendor.isPaysoFamily(opPg)) {
            result = paysoInlineCheckoutService.prepare(orgUnitId, enriched, request);
        } else if (PgVendor.isKsnetFamily(opPg)) {
            result = ksnetInlineCheckoutService.prepare(orgUnitId, enriched, request);
        } else if (PgVendor.isTazapayFamily(opPg)) {
            enriched.put("checkoutChannel", "REDIRECT");
            enriched.put("preferredIntegrationMode", "HOSTED");
            result = tazapayInlineCheckoutService.prepare(orgUnitId, enriched, request);
        } else if (PgVendor.isChillPayFamily(opPg)) {
            result = chillpayRedirectCheckoutService.prepare(orgUnitId, enriched, request);
        } else {
            return fail("지원하지 않는 결제 구성입니다.", "PG_NOT_SUPPORTED");
        }

        patchUnifiedPrepareResponse(result, request, orgUnitId);
        return result;
    }

    public Map<String, Object> readSession(String token) {
        return tokenService.parseValid(token)
                .map(session -> {
                    Map<String, Object> out = new LinkedHashMap<>();
                    out.put("success", true);
                    out.put("data", tokenService.toClientPublicMap(session));
                    return out;
                })
                .orElseGet(() -> fail("세션이 유효하지 않거나 만료되었습니다.", "INVALID_SESSION"));
    }

    public Map<String, Object> orderStatus(Long orgUnitId, String orderNo) {
        String opPg = chillPayService.resolveUrlPayOperationalPgCd(orgUnitId);
        if (opPg == null || opPg.isBlank()) {
            return fail("URL 결제 운영 PG가 설정되지 않았습니다.", "URL_PAYMENT_PG_MISSING");
        }
        if (PgVendor.isJpayFamily(opPg)) {
            return jpayRedirectCheckoutService.orderStatus(orgUnitId, orderNo);
        }
        if (PgVendor.isEximbayFamily(opPg)) {
            return eximbayInlineCheckoutService.orderStatus(orgUnitId, orderNo);
        }
        if (PgVendor.isElementPayFamily(opPg)) {
            return elementPayInlineCheckoutService.orderStatus(orgUnitId, orderNo);
        }
        if (PgVendor.isIlkFamily(opPg)) {
            return ilkInlineCheckoutService.orderStatus(orgUnitId, orderNo);
        }
        if (PgVendor.isOxFamily(opPg)) {
            return oxInlineCheckoutService.orderStatus(orgUnitId, orderNo);
        }
        if (PgVendor.isQxipayFamily(opPg)) {
            return qxipayInlineCheckoutService.orderStatus(orgUnitId, orderNo);
        }
        if (PgVendor.isOmspayFamily(opPg)) {
            return omspayInlineCheckoutService.orderStatus(orgUnitId, orderNo);
        }
        if (PgVendor.isPaysoFamily(opPg)) {
            return paysoInlineCheckoutService.orderStatus(orgUnitId, orderNo);
        }
        if (PgVendor.isKsnetFamily(opPg)) {
            return ksnetInlineCheckoutService.orderStatus(orgUnitId, orderNo);
        }
        if (PgVendor.isTazapayFamily(opPg)) {
            return tazapayInlineCheckoutService.orderStatus(orgUnitId, orderNo);
        }
        if (PgVendor.isChillPayFamily(opPg)) {
            return chillpayRedirectCheckoutService.orderStatus(orgUnitId, orderNo);
        }
        return fail("지원하지 않는 결제 구성입니다.", "PG_NOT_SUPPORTED");
    }

    @SuppressWarnings("unchecked")
    private void patchUnifiedPrepareResponse(Map<String, Object> result, HttpServletRequest request, Long orgUnitId) {
        Object ok = result.get("success");
        if (!(ok instanceof Boolean) || !(Boolean) ok) {
            return;
        }
        Map<String, Object> data = (Map<String, Object>) result.get("data");
        if (data == null) {
            return;
        }
        String base = trimSlash(productService.resolvePublicCustomerSiteBase(request));
        String compId = str(data.get("compId"));
        String sessionToken = str(data.get("sessionToken"));
        String lang = str(data.get("langCode"));
        if (lang.isBlank()) {
            lang = str(data.get("lang"));
        }
        /* 가맹 간편결제(QR URL) ON 이면 redirect/prepare 도 /pay-simple 로 — 가맹 코드 수정 불필요 */
        boolean simpleQr = orgUnitId != null && integrationChannelService.isSimpleQrEffective(orgUnitId);
        if (!compId.isBlank() && !sessionToken.isBlank()) {
            String chargeUrl = NeutralCheckoutRoute.buildPayUrl(base, compId, sessionToken, lang, false);
            if (simpleQr) {
                String simpleUrl = NeutralCheckoutRoute.buildSimplePayUrl(base, compId, sessionToken, lang);
                data.put("payUrl", simpleUrl);
                data.put("checkoutUrl", simpleUrl);
                data.put("qrPayloadUrl", simpleUrl);
                data.put("chargePayUrl", chargeUrl);
                data.put("integrationMode", "SIMPLE_QR");
                data.put("redirectUsageHint",
                        "ICOPAY 간편결제(QR URL): 가맹 간편결제 ON + 리다이렉트 ON + 본사 제공 시 "
                                + "redirect/prepare 의 payUrl=/pay-simple (가맹 연동 수정 없음). "
                                + "PC=/pay-simple QR만 · 모바일=/pay-simple 확인 후 「결제하기」→ chargePayUrl(/checkout). "
                                + "간편결제 미사용이면 payUrl 은 일반 /checkout(PC·모바일 동일·QR 아님).");
            } else {
                String payOut = chargeUrl;
                if (Boolean.TRUE.equals(data.get("tazapayHostedCard"))
                        || "HOSTED".equalsIgnoreCase(str(data.get("tazapayCardMode")))
                        || "HOSTED".equalsIgnoreCase(str(data.get("integrationMode")))) {
                    payOut = chargeUrl + (chargeUrl.contains("?") ? "&" : "?") + "tzFlow=HOSTED";
                    data.put("tazapayHostedCard", true);
                    data.put("tazapayCardMode", "HOSTED");
                }
                data.put("payUrl", payOut);
                data.put("integrationMode", "REDIRECT_UNIFIED");
                data.put("redirectUsageHint",
                        "ICOPAY 통합 REDIRECT(간편결제 미사용): payUrl=/checkout — PC·모바일 모두 ICOPAY 확인창에 정지 후 "
                                + "「결제하기」클릭 시에만 PG 카드창(자동 건너뛰기 없음·QR/pay-simple 아님). "
                                + "buyer(email·phone·countryIso2·name) 필수. returnUrl/cancelUrl body 금지 — NOTI Result 복귀.");
            }
        }
        data.put("redirectCheckoutPrepareUrl",
                base + "/api/middleware/v1/merchant/checkout/redirect/prepare");
        data.put("pgVendor", MerchantApiResponseMapper.MERCHANT_FACING_BRAND);
    }

    private static Map<String, Object> fail(String message, String code) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", false);
        out.put("message", message);
        out.put("errorCode", code);
        return out;
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString().trim();
    }

    private static String trimSlash(String s) {
        if (s == null) {
            return "";
        }
        String t = s.trim();
        while (t.endsWith("/")) {
            t = t.substring(0, t.length() - 1);
        }
        return t;
    }
}
