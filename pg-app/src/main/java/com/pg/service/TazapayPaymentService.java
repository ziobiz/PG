package com.pg.service;

import com.pg.entity.OrgUnit;
import com.pg.entity.PgTrnsctn;
import com.pg.integration.pg.PgVendor;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pg.integration.pg.tazapay.TazapayApiClient;
import com.pg.integration.pg.tazapay.TazapayCredentials;
import com.pg.util.PayCardBrand;
import com.pg.util.PayCardBrandDetector;
import com.pg.middleware.notify.PgNotifyIngressPaths;
import com.pg.noti.NotiProvisionClient;
import com.pg.repository.OrgUnitRepository;
import com.pg.repository.PgAgencyRepository;
import com.pg.urlpay.PayerContextCapture;
import com.pg.urlpay.UrlPayPublicCheckoutService;
import com.pg.util.IcopayPgOrderRef;
import com.pg.util.PayPresaleRiskFilterCodes;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Tazapay — Create Payin(client_token) + 카드 embed / 한국 APM 리다이렉트 / 선택적 Hosted Checkout.
 * 가맹 API는 통합 경로만 · 응답 pgVendor=ICOPAY · Tazapay에는 가맹 식별 미전달.
 */
@Service
public class TazapayPaymentService {

    private static final Logger log = LoggerFactory.getLogger(TazapayPaymentService.class);
    public static final String NOTI_WEBHOOK_PATH = "/noti/tazapay";
    public static final String NOTI_RESULT_PATH = "/noti/result/tazapay";

    private final OrgUnitRepository orgUnitRepository;
    private final PgAgencyRepository pgAgencyRepository;
    private final ChillPayService chillPayService;
    private final UrlPayChargeResolutionService urlPayChargeResolutionService;
    private final TazapayApiClient apiClient;
    private final TazapaySaleRecordService tazapaySaleRecordService;
    private final HqNotifyEnvService hqNotifyEnvService;
    private final HostedPayReturnTokenService hostedPayReturnTokenService;
    private final PayPresaleRiskFilterService payPresaleRiskFilterService;
    private final UrlPayPublicCheckoutService urlPayPublicCheckoutService;
    private final PgBuyerEmailAttestService pgBuyerEmailAttestService;
    private final TazapayMerchantMethodScopeService methodScopeService;
    private final PayCardPolicyService payCardPolicyService;
    private final UrlPayDisplayFxService urlPayDisplayFxService;
    private final TazapayCardCheckoutModeResolver cardCheckoutModeResolver;

    @Value("${pg.public-base-url:https://api.icopay.co.kr}")
    private String publicBaseUrl;

    public TazapayPaymentService(OrgUnitRepository orgUnitRepository,
                                 PgAgencyRepository pgAgencyRepository,
                                 ChillPayService chillPayService,
                                 UrlPayChargeResolutionService urlPayChargeResolutionService,
                                 TazapayApiClient apiClient,
                                 TazapaySaleRecordService tazapaySaleRecordService,
                                 HqNotifyEnvService hqNotifyEnvService,
                                 HostedPayReturnTokenService hostedPayReturnTokenService,
                                 PayPresaleRiskFilterService payPresaleRiskFilterService,
                                 @Lazy UrlPayPublicCheckoutService urlPayPublicCheckoutService,
                                 PgBuyerEmailAttestService pgBuyerEmailAttestService,
                                 TazapayMerchantMethodScopeService methodScopeService,
                                 PayCardPolicyService payCardPolicyService,
                                 UrlPayDisplayFxService urlPayDisplayFxService,
                                 TazapayCardCheckoutModeResolver cardCheckoutModeResolver) {
        this.orgUnitRepository = orgUnitRepository;
        this.pgAgencyRepository = pgAgencyRepository;
        this.chillPayService = chillPayService;
        this.urlPayChargeResolutionService = urlPayChargeResolutionService;
        this.apiClient = apiClient;
        this.tazapaySaleRecordService = tazapaySaleRecordService;
        this.hqNotifyEnvService = hqNotifyEnvService;
        this.hostedPayReturnTokenService = hostedPayReturnTokenService;
        this.payPresaleRiskFilterService = payPresaleRiskFilterService;
        this.urlPayPublicCheckoutService = urlPayPublicCheckoutService;
        this.pgBuyerEmailAttestService = pgBuyerEmailAttestService;
        this.methodScopeService = methodScopeService;
        this.payCardPolicyService = payCardPolicyService;
        this.urlPayDisplayFxService = urlPayDisplayFxService;
        this.cardCheckoutModeResolver = cardCheckoutModeResolver;
    }

    public Map<String, String> publicNotiIngressUrls() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("pgVendor", PgVendor.TAZAPAY);
        m.put("notiWebhookPath", NOTI_WEBHOOK_PATH);
        String notiBase = NotiProvisionClient.defaultBaseUrlIfBlank(
                hqNotifyEnvService.getOrCreate().getNotiProvisionBaseUrl());
        m.put("tazapayResultUrl", notiBase + NOTI_RESULT_PATH);
        String ingressToken = hqNotifyEnvService.getOrCreate().getIngressToken();
        m.put("icopayIngressBase",
                PgNotifyIngressPaths.buildIngressBase(publicBaseUrl, ingressToken) + "/" + PgVendor.TAZAPAY);
        String base = publicBaseUrl != null ? publicBaseUrl.trim().replaceAll("/+$", "") : "https://api.icopay.co.kr";
        m.put("icopayOrderLookupUrl", base + "/api/pay/tazapay/order-lookup?order={order}");
        return m;
    }

    public Optional<TazapayCredentials> resolveCredentials(Long orgUnitId) {
        String opPg = chillPayService.resolveUrlPayOperationalPgCdPreferringFamily(
                orgUnitId, PgVendor::isTazapayFamily);
        if (opPg == null || !PgVendor.isTazapayFamily(opPg)) {
            return Optional.empty();
        }
        return pgAgencyRepository.findByPgCd(opPg).map(TazapayCredentials::fromAgency);
    }

    public Map<String, Object> checkoutContext(Long orgUnitId, HttpServletRequest request) {
        Map<String, Object> data = urlPayPublicCheckoutService.buildCheckoutContext(orgUnitId, request, false);
        String opPg = chillPayService.resolveUrlPayOperationalPgCdPreferringFamily(
                orgUnitId, PgVendor::isTazapayFamily);
        if (opPg == null || opPg.isBlank()) {
            throw new IllegalStateException("TAZAPAY_URL_NOT_CONFIGURED");
        }
        urlPayPublicCheckoutService.rebindOperationalPg(data, orgUnitId, opPg, request);
        resolveCredentials(orgUnitId).ifPresent(c -> data.put("tazapaySandbox", c.sandbox()));
        return data;
    }

  /**
     * URL / 인라인 embed — {@code /api/pay/url/sale} 진입점. client_token·publicKey 반환.
     */
    public Map<String, Object> executeSale(Long orgUnitId, Map<String, Object> body,
                                           HttpServletRequest req, String clientIp) {
        if (orgUnitId == null) {
            return fail("가맹점을 찾을 수 없습니다.", "NOT_FOUND");
        }
        Optional<OrgUnit> ou = orgUnitRepository.findById(orgUnitId);
        if (ou.isEmpty()) {
            return fail("가맹점을 찾을 수 없습니다.", "NOT_FOUND");
        }
        Optional<TazapayCredentials> credOpt = resolveCredentials(orgUnitId);
        if (credOpt.isEmpty() || !credOpt.get().isApiUsable()) {
            return fail("Tazapay API 키가 없습니다. 결제대행사 설정에서 등록하세요.", "TAZAPAY_CREDENTIALS_MISSING");
        }
        TazapayCredentials creds = credOpt.get();

        PayerContextCapture.enrichSaleBody(body, req, clientIp);
        String compCode = ou.get().getCode();
        String opPg = chillPayService.resolveUrlPayOperationalPgCdPreferringFamily(
                orgUnitId, PgVendor::isTazapayFamily);

        String methodKey = TazapayPaymentMethodCatalog.normalizeKey(
                firstNonBlank(str(body.get("paymentMethod")), str(body.get("payMethod")), str(body.get("apm"))));
        if (methodKey.isBlank()) {
            methodKey = TazapayPaymentMethodCatalog.KEY_CARD;
        }
        boolean apm = TazapayPaymentMethodCatalog.isApm(methodKey);
        String tazapayMethodType = TazapayPaymentMethodCatalog.resolveCode(methodKey);
        if (apm && (tazapayMethodType == null || tazapayMethodType.isBlank())) {
            return fail("지원하지 않는 결제수단입니다.", "TAZAPAY_METHOD_UNSUPPORTED");
        }
        if (!methodScopeService.isAllowed(orgUnitId, methodKey)) {
            return fail("이 가맹점에서 사용할 수 없는 결제수단입니다.", "TAZAPAY_METHOD_NOT_ALLOWED");
        }
        String cardMode = apm ? TazapayCardCheckoutModeResolver.INLINE
                : cardCheckoutModeResolver.resolve(orgUnitId, body);
        boolean hosted = !apm && TazapayCardCheckoutModeResolver.isHosted(cardMode);
        if (!apm && !hosted && !creds.isUsable()) {
            return fail("Tazapay publicKey가 없습니다. 카드 결제용 키를 등록하세요.", "TAZAPAY_CREDENTIALS_MISSING");
        }

        UrlPayChargeResolutionService.ResolvedCharge charge;
        try {
            charge = urlPayChargeResolutionService.resolve(orgUnitId, body != null ? body : Map.of(), opPg);
        } catch (IllegalArgumentException e) {
            return fail(UrlPayChargeResolutionService.failMessageForCode(e.getMessage()), e.getMessage());
        }

        String orderNo = str(body.get("orderNo"));
        if (orderNo.isBlank()) {
            return fail("orderNo가 필요합니다.", "INVALID_ORDER_NO");
        }
        String buyerName = firstNonBlank(str(body.get("customerNm")), str(body.get("buyerName")),
                joinName(str(body.get("payFirstname")), str(body.get("payLastname"))));
        String buyerEmail = firstNonBlank(str(body.get("payEmailAddress")), str(body.get("buyerEmail")),
                str(body.get("email")));
        String buyerTel = firstNonBlank(str(body.get("payTelephone")), str(body.get("phone")));
        String origin = firstNonBlank(str(body.get("txnOrigin")), str(body.get("origin")), "URL");
        if (apm && buyerEmail.isBlank()) {
            return fail("간편결제는 이메일이 필요합니다.", "TAZAPAY_EMAIL_REQUIRED");
        }
        if (body != null) {
            body.put("paymentMethod", methodKey);
        }

        if (!apm && !hosted && body != null) {
            Map<String, Object> cardBlock = payCardPolicyService.saleFailIfCardRejected(
                    orgUnitId, PgVendor.TAZAPAY, body);
            if (cardBlock != null) {
                return cardBlock;
            }
        }

        if (!creds.sandbox()) {
            Optional<PayPresaleRiskFilterService.PresaleRiskBlock> presale =
                    payPresaleRiskFilterService.evaluate(orgUnitId, compCode, PgVendor.TAZAPAY, body);
            if (presale.isPresent()) {
                PayPresaleRiskFilterService.PresaleRiskBlock block = presale.get();
                payPresaleRiskFilterService.recordEvent(orgUnitId, compCode, orderNo, null, PgVendor.TAZAPAY, block);
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("success", false);
                out.put("errorCode", PayPresaleRiskFilterCodes.ERROR_CODE);
                out.put("filterCode", block.filterCode());
                out.put("message", block.message());
                out.put("messages", block.messages());
                out.put("icopayPresaleBlock", true);
                return out;
            }
        }

        /* tp(Tazapay) reference_id = 카드와 동일 숫자 12자리. 가맹 orderNo·MID 미전달. */
        final String pgOrderRef = IcopayPgOrderRef.paysoDigits12();
        IcopayPgOrderRef.putInSaleBody(body, pgOrderRef);

        BigDecimal chargeAmount = charge.pgAmount();
        String chargeCurrency = charge.settlementCurrency();
        if (apm) {
            String fromCur = chargeCurrency != null ? chargeCurrency.trim().toUpperCase(Locale.ROOT) : "";
            chargeCurrency = "KRW";
            if (!"KRW".equals(fromCur)) {
                Optional<BigDecimal> converted = urlPayDisplayFxService.convertAmountForOperationalPg(
                        chargeAmount, fromCur, "KRW", opPg);
                if (converted.isEmpty()) {
                    converted = urlPayDisplayFxService.convertAmount(chargeAmount, fromCur, "KRW");
                }
                if (converted.isEmpty() || converted.get().compareTo(BigDecimal.ZERO) <= 0) {
                    return fail("간편결제 금액을 원화로 환산할 수 없습니다.", "TAZAPAY_APM_FX");
                }
                chargeAmount = converted.get().setScale(0, java.math.RoundingMode.HALF_UP);
                if (chargeAmount.compareTo(BigDecimal.ONE) < 0) {
                    chargeAmount = BigDecimal.ONE;
                }
            } else if (chargeAmount != null) {
                chargeAmount = chargeAmount.setScale(0, java.math.RoundingMode.HALF_UP);
            }
        }

        tazapaySaleRecordService.recordOrTouchPending(orgUnitId, orderNo, chargeAmount,
                chargeCurrency, null, origin,
                charge.shopperDisplayAmount() != null ? charge.shopperDisplayAmount() : charge.pgAmount(),
                charge.shopperDisplayCurrency() != null && !charge.shopperDisplayCurrency().isBlank()
                        ? charge.shopperDisplayCurrency() : charge.settlementCurrency(),
                buyerName, buyerEmail, buyerTel, body);

        String publicBase = resolvePublicApiBase(req);
        if (body != null) {
            body.put("integrationMode", hosted ? TazapayCardCheckoutModeResolver.HOSTED
                    : TazapayCardCheckoutModeResolver.INLINE);
        }
        String returnUrl = hostedPayReturnTokenService.buildOpaqueReturnUrl(
                publicBase, "/tazapay-pay.html", PgVendor.TAZAPAY,
                compCode, orderNo, "MERCHANT_API".equalsIgnoreCase(origin),
                "tazapayReturn=1&done=1");
        String cancelUrl = hostedPayReturnTokenService.buildOpaqueReturnUrl(
                publicBase, "/tazapay-pay.html", PgVendor.TAZAPAY,
                compCode, orderNo, "MERCHANT_API".equalsIgnoreCase(origin),
                "tazapayCancel=1");
        String webhookUrl = NotiProvisionClient.defaultBaseUrlIfBlank(
                hqNotifyEnvService.getOrCreate().getNotiProvisionBaseUrl()) + NOTI_WEBHOOK_PATH;

        boolean sendRealEmail = pgBuyerEmailAttestService.shouldSendRealBuyerEmail(orgUnitId);
        Map<String, Object> api;
        if (apm) {
            /* 한국 APM — create+confirm → 지갑 리다이렉트. 실패 시 선택 수단만 연 체크아웃으로 이어간다. */
            api = apiClient.createPayin(creds, pgOrderRef, chargeAmount, chargeCurrency,
                    buyerEmail, buyerName, "KR", returnUrl, cancelUrl, webhookUrl, sendRealEmail,
                    TazapayApiClient.PayinOptions.apmRedirect(tazapayMethodType));
            String firstRedirect = str(api.get("redirectUrl"));
            if (!Boolean.TRUE.equals(api.get("ok")) || firstRedirect.isBlank()) {
                log.info("TAZAPAY APM payin fallback mid={} order={} method={} ok={} msg={}",
                        compCode, orderNo, methodKey, api.get("ok"), str(api.get("message")));
                api = apiClient.createCheckout(creds, pgOrderRef, chargeAmount, chargeCurrency,
                        buyerEmail, returnUrl, cancelUrl, webhookUrl, sendRealEmail, "KR",
                        java.util.List.of(tazapayMethodType));
            }
        } else if (hosted) {
            /* 가맹 REDIRECT/호스티드 — Tazapay-hosted checkout. 인라인은 payin(pay_)+confirm. */
            String checkoutCountry = firstNonBlank(
                    str(body.get("payCountry")), str(body.get("country")),
                    str(body.get("countryCode")), str(body.get("billingCountry")));
            api = apiClient.createCheckout(creds, pgOrderRef, charge.pgAmount(), charge.settlementCurrency(),
                    buyerEmail, returnUrl, cancelUrl, webhookUrl, sendRealEmail, checkoutCountry,
                    java.util.List.of("card"));
            if (Boolean.TRUE.equals(api.get("ok")) && str(api.get("redirectUrl")).isBlank()) {
                return fail("호스티드 결제 페이지를 열 수 없습니다.", "TAZAPAY_HOSTED_REDIRECT_MISSING");
            }
        } else {
            String buyerCountry = firstNonBlank(
                    str(body.get("payCountry")), str(body.get("country")),
                    str(body.get("countryCode")), str(body.get("billingCountry")));
            api = apiClient.createPayin(creds, pgOrderRef, charge.pgAmount(), charge.settlementCurrency(),
                    buyerEmail, buyerName, buyerCountry, returnUrl, cancelUrl, webhookUrl, sendRealEmail);
        }
        if (!Boolean.TRUE.equals(api.get("ok"))) {
            String msg = str(api.get("message"));
            if (msg.isBlank()) {
                msg = "Tazapay 결제 생성에 실패했습니다.";
            }
            String code = str(api.get("errorCode"));
            if (code.isBlank()) {
                code = "TAZAPAY_CREATE";
            }
            if (apm) {
                log.warn("TAZAPAY APM create failed mid={} order={} method={} code={} msg={}",
                        compCode, orderNo, methodKey, code, msg);
                return fail("간편결제를 시작할 수 없습니다. 잠시 후 다시 시도해 주세요.", "TAZAPAY_APM_START");
            }
            return fail(msg, code);
        }
        String payinId = str(api.get("payinId"));
        if (!payinId.isBlank()) {
            tazapaySaleRecordService.recordOrTouchPending(orgUnitId, orderNo, chargeAmount,
                    chargeCurrency, payinId, origin,
                    charge.shopperDisplayAmount() != null ? charge.shopperDisplayAmount() : charge.pgAmount(),
                    charge.shopperDisplayCurrency() != null && !charge.shopperDisplayCurrency().isBlank()
                            ? charge.shopperDisplayCurrency() : charge.settlementCurrency(),
                    buyerName, buyerEmail, buyerTel, body);
            if (!apm && body != null) {
                tazapaySaleRecordService.applyCardMask(compCode, orderNo,
                        firstNonBlank(str(body.get("payCardno")), str(body.get("cardNo")), str(body.get("cardNumber"))));
            }
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("clientToken", str(api.get("clientToken")));
        data.put("payinId", payinId);
        data.put("publicKey", creds.publicKey());
        data.put("tazapayJsUrl", creds.jsSdkUrl());
        data.put("sandbox", creds.sandbox());
        data.put("referenceId", pgOrderRef);
        data.put("orderNo", orderNo);
        data.put("compId", compCode);
        data.put("amount", chargeAmount.stripTrailingZeros().toPlainString());
        data.put("currency", chargeCurrency);
        if (apm) {
            data.put("displayAmount", (charge.shopperDisplayAmount() != null
                    ? charge.shopperDisplayAmount() : charge.pgAmount()).stripTrailingZeros().toPlainString());
            data.put("displayCurrency", charge.shopperDisplayCurrency() != null
                    && !charge.shopperDisplayCurrency().isBlank()
                    ? charge.shopperDisplayCurrency() : charge.settlementCurrency());
        }
        data.put("successUrl", returnUrl);
        data.put("cancelUrl", cancelUrl);
        data.put("paymentMethod", methodKey);
        data.put("integrationMode", apm ? "REDIRECT" : (hosted ? "HOSTED" : "INLINE"));
        String redirectUrl = str(api.get("redirectUrl"));
        if ((apm || hosted) && !redirectUrl.isBlank()) {
            data.put("redirectUrl", redirectUrl);
        }
        if (apm && redirectUrl.isBlank()) {
            return fail("간편결제를 시작할 수 없습니다. 잠시 후 다시 시도해 주세요.",
                    "TAZAPAY_APM_REDIRECT_MISSING");
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("pgVendor", "ICOPAY");
        out.put("data", data);
        log.info("TAZAPAY payin created mid={} order={} ref={} payin={} method={} apm={} hosted={}",
                compCode, orderNo, pgOrderRef, payinId, methodKey, apm, hosted);
        return out;
    }

    /**
     * ICOPAY 인라인 카드 입력 → 토큰화 후 payin 확정. 구매자 화면에는 카드 입력창만 사용한다.
     */
    public Map<String, Object> confirmInlineCard(Long orgUnitId, Map<String, Object> body,
                                                 HttpServletRequest req, String userAgent) {
        if (orgUnitId == null) {
            return fail("가맹점을 찾을 수 없습니다.", "NOT_FOUND");
        }
        Optional<OrgUnit> ou = orgUnitRepository.findById(orgUnitId);
        if (ou.isEmpty()) {
            return fail("가맹점을 찾을 수 없습니다.", "NOT_FOUND");
        }
        Optional<TazapayCredentials> credOpt = resolveCredentials(orgUnitId);
        if (credOpt.isEmpty() || !credOpt.get().isApiUsable()) {
            return fail("결제 설정을 확인해 주세요.", "TAZAPAY_CREDENTIALS_MISSING");
        }
        TazapayCredentials creds = credOpt.get();
        String compCode = ou.get().getCode();
        String orderNo = str(body != null ? body.get("orderNo") : null);
        if (orderNo.isBlank()) {
            return fail("orderNo가 필요합니다.", "INVALID_ORDER_NO");
        }
        Optional<PgTrnsctn> txnOpt = tazapaySaleRecordService.findByMerchantAndOrder(compCode, orderNo);
        if (txnOpt.isEmpty()) {
            return fail("결제 주문을 찾을 수 없습니다.", "NOT_FOUND");
        }
        PgTrnsctn txn = txnOpt.get();
        String st = txn.getStatus() != null ? txn.getStatus().trim() : "";
        if ("10".equals(st) || "00".equals(st)) {
            Map<String, Object> done = new LinkedHashMap<>();
            done.put("success", true);
            done.put("paid", true);
            done.put("pgVendor", "ICOPAY");
            return done;
        }
        String payinId = firstNonBlank(str(body.get("payinId")),
                txn.getChillTransactionId() != null ? txn.getChillTransactionId() : "");
        String storedPayin = txn.getChillTransactionId() != null ? txn.getChillTransactionId().trim() : "";
        if (payinId.isBlank() || (!storedPayin.isBlank() && !storedPayin.equals(payinId))) {
            return fail("결제 주문을 확인할 수 없습니다.", "INVALID_PAYIN_ID");
        }
        String clientToken = str(body.get("clientToken"));
        if (clientToken.isBlank()) {
            return fail("결제 세션이 없습니다.", "TAZAPAY_SESSION");
        }

        String pan = PayCardBrandDetector.normalizePan(firstNonBlank(
                str(body.get("payCardno")), str(body.get("cardNo")), str(body.get("cardNumber"))));
        String brand = firstNonBlank(str(body.get("payCardBrand")), str(body.get("cardBrand")));
        String lang = firstNonBlank(str(body.get("lang")), str(body.get("langCode")), "KO");
        String first = str(body.get("payFirstname"));
        String last = str(body.get("payLastname"));
        String holder = firstNonBlank(str(body.get("holderName")), str(body.get("cardHolderName")),
                (first + " " + last).trim(), str(body.get("buyerName")));
        if (body != null) {
            body.put("payCardno", pan);
            body.put("holderName", holder);
        }
        Map<String, Object> cardBlock = payCardPolicyService.saleFailIfCardRejected(
                orgUnitId, PgVendor.TAZAPAY, body);
        if (cardBlock != null) {
            return cardBlock;
        }
        if (pan.length() < 12) {
            return fail("카드번호를 확인해 주세요.", "INVALID_PAN");
        }
        int month = parseMonth(str(body.get("payCardmonth")), str(body.get("expiryMonth")));
        int year = parseYear(str(body.get("payCardyear")), str(body.get("expiryYear")));
        String cvv = digits(firstNonBlank(str(body.get("payCardcvv")), str(body.get("cvv"))));
        if (month < 1 || month > 12 || year < 2000) {
            return fail("유효기간을 확인해 주세요.", "INVALID_EXPIRY");
        }
        if (cvv.length() < 3 || cvv.length() > 4) {
            return fail("CVV를 확인해 주세요.", "INVALID_CVV");
        }
        if (holder.isBlank()) {
            return fail("카드 소유자 이름을 입력해 주세요.", "INVALID_HOLDER");
        }
        holder = holder.replaceAll("[^A-Za-z \\-'.]", "").trim();
        if (holder.isBlank()) {
            holder = "CARD HOLDER";
        }

        tazapaySaleRecordService.applyCardMask(compCode, orderNo, pan);
        PayCardBrand detected = PayCardBrandDetector.detect(pan);
        String scheme = schemeOf(detected, pan);
        /* chk_ = 레거시 checkout/attempt. pay_ = 공식 confirm (success_url 복귀). */
        boolean checkoutSession = payinId.startsWith("chk_");
        Map<String, Object> tokenRes = apiClient.tokenizeCard(
                creds, pan, cvv, month, year, holder, scheme, clientToken);
        if (!Boolean.TRUE.equals(tokenRes.get("ok")) && "amex".equals(scheme)) {
            tokenRes = apiClient.tokenizeCard(creds, pan, cvv, month, year, holder, "american_express",
                    clientToken);
        }
        if (!Boolean.TRUE.equals(tokenRes.get("ok"))) {
            String msg = str(tokenRes.get("message"));
            tazapaySaleRecordService.applyFailedOutcome(orderNo, compCode, payinId,
                    "TAZAPAY_TOKEN_FAIL", msg.isBlank() ? "카드 정보를 확인해 주세요." : msg);
            return fail(msg.isBlank() ? "카드 정보를 확인해 주세요." : msg, str(tokenRes.get("errorCode")));
        }
        String token = str(tokenRes.get("token"));
        String currency = firstNonBlank(
                txn.getCurType(), str(body.get("currency")), "USD").toUpperCase(Locale.ROOT);
        String successUrl = firstNonBlank(str(body.get("successUrl")), str(body.get("success_url")));
        String cancelUrl = firstNonBlank(str(body.get("cancelUrl")), str(body.get("cancel_url")));
        if (checkoutSession) {
            return confirmCheckoutCard(creds, txn, compCode, orderNo, payinId, clientToken, token,
                    pan, month, year, holder, scheme, currency, successUrl, cancelUrl);
        }
        String ua = userAgent != null && !userAgent.isBlank()
                ? userAgent
                : (req != null && req.getHeader("User-Agent") != null ? req.getHeader("User-Agent") : "");

        ObjectNode confirm = apiClient.objectMapper().createObjectNode();
        if (!successUrl.isBlank()) {
            confirm.put("success_url", successUrl);
        }
        if (!cancelUrl.isBlank()) {
            confirm.put("cancel_url", cancelUrl);
        }
        String pspOk = successUrl.isBlank() ? cancelUrl : successUrl;
        String pspCancel = cancelUrl.isBlank() ? successUrl : cancelUrl;
        if (!pspOk.isBlank()) {
            confirm.put("psp_success_url", pspOk);
        }
        if (!pspCancel.isBlank()) {
            confirm.put("psp_cancel_url", pspCancel);
        }
        confirm.put("payment_method_type", "card");
        confirm.put("charge_currency", currency);
        confirm.put("txn_source", "3.0.0-card");
        ObjectNode pmd = confirm.putObject("payment_method_details");
        pmd.put("type", "card");
        ObjectNode card = pmd.putObject("card");
        card.put("token", token);
        card.put("month", month);
        card.put("year", year);
        card.put("card_holder_name", holder);
        card.put("first_6_digits", pan.substring(0, Math.min(6, pan.length())));
        card.put("first_8_digits", pan.substring(0, Math.min(8, pan.length())));
        card.put("last_4_digits", pan.substring(Math.max(0, pan.length() - 4)));
        card.put("card_scheme", scheme);
        ObjectNode forter = card.putObject("forter_info");
        forter.put("user_agent", ua);

        Map<String, Object> confirmed = apiClient.confirmCardPayin(creds, payinId, clientToken, confirm);
        if (!Boolean.TRUE.equals(confirmed.get("ok"))) {
            String msg = str(confirmed.get("message"));
            tazapaySaleRecordService.applyFailedOutcome(orderNo, compCode, payinId,
                    "TAZAPAY_CONFIRM_FAIL", msg.isBlank() ? "결제에 실패했습니다." : msg);
            return fail(msg.isBlank() ? "결제에 실패했습니다." : msg,
                    firstNonBlank(str(confirmed.get("errorCode")), "TAZAPAY_CONFIRM"));
        }

        String redirect = str(confirmed.get("redirectUrl"));
        Object raw = confirmed.get("raw");
        if (redirect.isBlank() && raw instanceof JsonNode node) {
            JsonNode data = node.has("data") ? node.get("data") : node;
            redirect = textNode(data, "redirect_url", "url");
            if (redirect.isBlank() && data != null && data.has("latest_payment_attempt_data")) {
                redirect = textNode(data.get("latest_payment_attempt_data"), "redirect_url", "url");
            }
        }
        if (!redirect.isBlank()) {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("success", true);
            data.put("pending", true);
            data.put("redirectUrl", redirect);
            data.put("orderNo", orderNo);
            data.put("payinId", payinId);
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("success", true);
            out.put("pgVendor", "ICOPAY");
            out.put("data", data);
            out.put("redirectUrl", redirect);
            return out;
        }

        Optional<PgTrnsctn> paid = confirmPaidViaGetPayin(compCode, orderNo);
        if (paid.isEmpty()) {
            Map<String, Object> payin = apiClient.getPayin(creds, payinId);
            Object payinRaw = payin.get("raw");
            if (payinRaw instanceof JsonNode node && TazapayApiClient.isFailedStatus(node)) {
                tazapaySaleRecordService.applyFailedOutcome(orderNo, compCode, payinId,
                        "TAZAPAY_CONFIRM_FAIL", "결제에 실패했습니다.");
                return fail("결제에 실패했습니다.", "TAZAPAY_CONFIRM_FAIL");
            }
            if (raw instanceof JsonNode node && TazapayApiClient.isPaidStatus(node.has("data") ? node.get("data") : node)) {
                paid = tazapaySaleRecordService.applyPaidOutcome(orderNo, compCode, payinId,
                        txn.getPayNo() != null ? txn.getPayNo() : "");
            }
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("success", true);
        data.put("paid", paid.isPresent());
        data.put("pending", paid.isEmpty());
        data.put("orderNo", orderNo);
        data.put("payinId", payinId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("pgVendor", "ICOPAY");
        out.put("data", data);
        return out;
    }

    private Map<String, Object> confirmCheckoutCard(TazapayCredentials creds, PgTrnsctn txn,
                                                   String compCode, String orderNo, String checkoutId,
                                                   String sessionToken, String cardToken, String pan,
                                                   int month, int year, String holder, String scheme,
                                                   String currency, String successUrl, String cancelUrl) {
        ObjectNode attempt = apiClient.objectMapper().createObjectNode();
        attempt.put("payin_id", checkoutId);
        attempt.put("payment_method_type", "card");
        attempt.put("payment_method_name", "Card");
        attempt.put("charge_currency", currency);
        attempt.put("amount", TazapayApiClient.toMinorUnits(txn.getAmtKrw(), currency));
        /*
         * ACS 복귀는 반드시 Tazapay 3ds-callback 이어야 한다.
         * ICOPAY 성공 URL을 redirect_url 에 넣으면 대행사 쪽에서 3DS 결과가 비고 Incomplete 로 남고,
         * ICOPAY 는 요청(대기)만 유지된다. 구매자 복귀는 체크아웃 success/cancel + psp_* 로 처리.
         */
        String checkoutBase = creds.sandbox()
                ? "https://checkout-sandbox.tazapay.com"
                : "https://checkout.tazapay.com";
        String psp = creds.sandbox() ? "sandbox" : "live";
        String callback3ds = checkoutBase + "/3ds-callback?psp=" + psp;
        attempt.put("redirect_url", callback3ds);
        attempt.put("abort_url", callback3ds);
        if (!successUrl.isBlank()) {
            attempt.put("psp_success_url", successUrl);
        }
        if (!cancelUrl.isBlank()) {
            attempt.put("psp_cancel_url", cancelUrl);
        }
        ObjectNode meta = attempt.putObject("psp_metadata");
        meta.put("token", cardToken);
        meta.put("month", month);
        meta.put("year", year);
        meta.put("first_6_digits", pan.substring(0, Math.min(6, pan.length())));
        meta.put("last_4_digits", pan.substring(Math.max(0, pan.length() - 4)));
        meta.put("card_holder_name", holder);
        meta.put("card_scheme", scheme);

        Map<String, Object> attempted = apiClient.attemptCheckoutCard(creds, sessionToken, attempt);
        if (!Boolean.TRUE.equals(attempted.get("ok"))) {
            String msg = str(attempted.get("message"));
            tazapaySaleRecordService.applyFailedOutcome(orderNo, compCode, checkoutId,
                    "TAZAPAY_CONFIRM_FAIL", msg.isBlank() ? "결제에 실패했습니다." : msg);
            return fail(msg.isBlank() ? "결제에 실패했습니다." : msg,
                    firstNonBlank(str(attempted.get("errorCode")), "TAZAPAY_CONFIRM"));
        }
        String redirect = checkoutRedirectUrl(attempted.get("raw"));
        if (!redirect.isBlank()) {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("success", true);
            data.put("pending", true);
            data.put("redirectUrl", redirect);
            data.put("orderNo", orderNo);
            data.put("payinId", checkoutId);
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("success", true);
            out.put("pgVendor", "ICOPAY");
            out.put("data", data);
            return out;
        }
        boolean paid = checkoutPaid(creds, checkoutId);
        if (!paid) {
            try {
                Thread.sleep(1500);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            paid = checkoutPaid(creds, checkoutId);
        }
        if (paid) {
            tazapaySaleRecordService.applyPaidOutcome(orderNo, compCode, checkoutId,
                    txn.getPayNo() != null ? txn.getPayNo() : "");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("success", true);
        data.put("paid", paid);
        data.put("pending", !paid);
        data.put("orderNo", orderNo);
        data.put("payinId", checkoutId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("pgVendor", "ICOPAY");
        out.put("data", data);
        return out;
    }

    private static String checkoutRedirectUrl(Object raw) {
        if (!(raw instanceof JsonNode node)) {
            return "";
        }
        JsonNode data = node.has("data") ? node.get("data") : node;
        if (data == null) {
            return "";
        }
        String direct = textNode(data, "redirect_url");
        if (!direct.isBlank()) {
            return direct;
        }
        if (data.has("latest_payment_attempt_data")) {
            return textNode(data.get("latest_payment_attempt_data"), "redirect_url");
        }
        return "";
    }

    private boolean checkoutPaid(TazapayCredentials creds, String checkoutId) {
        Map<String, Object> got = apiClient.getCheckout(creds, checkoutId);
        Object raw = got.get("raw");
        if (!(raw instanceof JsonNode node)) {
            return false;
        }
        JsonNode data = node.has("data") ? node.get("data") : node;
        if (data == null || TazapayApiClient.isUnsettledStatus(data)) {
            return false;
        }
        String pay = data.has("payment_status") ? data.get("payment_status").asText("") : "";
        return "paid".equalsIgnoreCase(pay) || TazapayApiClient.isPaidStatus(data);
    }

    public Long resolveOrgIdByCompId(String compId) {
        if (compId == null || compId.isBlank()) {
            return null;
        }
        return orgUnitRepository.findByCode(compId.trim()).map(OrgUnit::getId).orElse(null);
    }

    public Map<String, Object> resolveHostedReturn(String rt) {
        Optional<HostedPayReturnTokenService.ReturnPayload> p =
                hostedPayReturnTokenService.parseValid(rt, PgVendor.TAZAPAY);
        Map<String, Object> out = new LinkedHashMap<>();
        if (p.isEmpty()) {
            out.put("success", false);
            out.put("message", "복귀 정보를 확인할 수 없습니다.");
            out.put("errorCode", "INVALID_RETURN_TOKEN");
            return out;
        }
        HostedPayReturnTokenService.ReturnPayload rp = p.get();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("compId", rp.compId());
        data.put("orderNo", rp.orderNo());
        data.put("merchantApi", rp.merchantApi());
        out.put("success", true);
        out.put("data", data);
        return out;
    }

    public Map<String, Object> buyerResultStatus(Long orgUnitId, String orderNo) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("pgVendor", "ICOPAY");
        if (orgUnitId == null || orderNo == null || orderNo.isBlank()) {
            return fail("orderNo가 필요합니다.", "INVALID_ORDER_NO");
        }
        Optional<OrgUnit> ou = orgUnitRepository.findById(orgUnitId);
        if (ou.isEmpty()) {
            return fail("가맹점을 찾을 수 없습니다.", "NOT_FOUND");
        }
        confirmPaidViaGetPayin(ou.get().getCode(), orderNo);
        Optional<PgTrnsctn> txn = tazapaySaleRecordService.findByMerchantAndOrder(ou.get().getCode(), orderNo);
        if (txn.isEmpty()) {
            data.put("found", false);
            data.put("paymentStatus", "NOT_FOUND");
        } else {
            PgTrnsctn t = txn.get();
            data.put("found", true);
            data.put("paymentStatus", mapPaymentStatus(t.getStatus()));
            data.put("transactionId", t.getTrnId());
            data.put("amount", t.getAmtKrw());
            data.put("currency", t.getCurType());
            if (t.getDisplayAmt() != null) {
                data.put("displayAmount", t.getDisplayAmt());
            }
            if (t.getDisplayCurType() != null && !t.getDisplayCurType().isBlank()) {
                data.put("displayCurrency", t.getDisplayCurType());
            }
            if (t.getChillTransactionId() != null && !t.getChillTransactionId().isBlank()) {
                data.put("pgTxnId", t.getChillTransactionId().trim());
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("data", data);
        return out;
    }

    public Optional<PgTrnsctn> confirmPaidViaGetPayin(String compId, String orderNo) {
        if (compId == null || compId.isBlank() || orderNo == null || orderNo.isBlank()) {
            return Optional.empty();
        }
        Optional<PgTrnsctn> txn = tazapaySaleRecordService.findByMerchantAndOrder(compId, orderNo);
        if (txn.isEmpty()) {
            return Optional.empty();
        }
        String payinId = txn.get().getChillTransactionId();
        if (payinId == null || payinId.isBlank()) {
            return Optional.empty();
        }
        Long orgId = orgUnitRepository.findByCode(compId).map(OrgUnit::getId).orElse(null);
        if (orgId == null) {
            return Optional.empty();
        }
        Optional<TazapayCredentials> credOpt = resolveCredentials(orgId);
        if (credOpt.isEmpty()) {
            return Optional.empty();
        }
        boolean paid;
        com.fasterxml.jackson.databind.JsonNode remote = null;
        if (payinId.startsWith("chk_")) {
            Map<String, Object> got = apiClient.getCheckout(credOpt.get(), payinId);
            Object raw = got.get("raw");
            if (raw instanceof com.fasterxml.jackson.databind.JsonNode node) {
                remote = node;
            }
            paid = checkoutPaid(credOpt.get(), payinId);
        } else {
            Map<String, Object> payin = apiClient.getPayin(credOpt.get(), payinId);
            if (!Boolean.TRUE.equals(payin.get("ok"))) {
                return Optional.empty();
            }
            Object raw = payin.get("raw");
            if (raw instanceof com.fasterxml.jackson.databind.JsonNode node) {
                remote = node;
            }
            paid = remote != null && TazapayApiClient.isPaidStatus(remote);
        }
        if (!paid) {
            if (remote != null && TazapayApiClient.isUnsettledStatus(remote)) {
                tazapaySaleRecordService.reopenFalsePaid(orderNo, compId);
            }
            if (remote != null && TazapayApiClient.isFailedStatus(remote)) {
                tazapaySaleRecordService.applyFailedOutcome(orderNo, compId, payinId,
                        "TAZAPAY_NOT_PAID", "결제가 완료되지 않았습니다.");
            }
            return Optional.empty();
        }
        String ref = txn.get().getPayNo() != null ? txn.get().getPayNo() : "";
        return tazapaySaleRecordService.applyPaidOutcome(orderNo, compId, payinId, ref);
    }

    private static String mapPaymentStatus(String status) {
        if (status == null || status.isBlank()) {
            return "UNKNOWN";
        }
        return switch (status.trim()) {
            case "10", "00" -> "PAID";
            case "08" -> "PENDING";
            case "99", "F0" -> "FAILED";
            default -> status.trim();
        };
    }

    private String resolvePublicApiBase(HttpServletRequest req) {
        String base = publicBaseUrl != null ? publicBaseUrl.trim().replaceAll("/+$", "") : "";
        if (!base.isBlank()) {
            return base;
        }
        if (req != null && req.getScheme() != null && req.getServerName() != null) {
            int port = req.getServerPort();
            boolean def = ("http".equalsIgnoreCase(req.getScheme()) && port == 80)
                    || ("https".equalsIgnoreCase(req.getScheme()) && port == 443);
            return req.getScheme() + "://" + req.getServerName() + (def ? "" : ":" + port);
        }
        return "https://api.icopay.co.kr";
    }

    private static String str(Object v) {
        return v == null ? "" : String.valueOf(v).trim();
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

    private static String joinName(String first, String last) {
        return (nz(first) + " " + nz(last)).trim();
    }

    private static String nz(String s) {
        return s == null ? "" : s.trim();
    }

    private static int parseMonth(String... vals) {
        for (String v : vals) {
            String d = digits(v);
            if (d.isBlank()) {
                continue;
            }
            try {
                return Integer.parseInt(d);
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }
        return -1;
    }

    private static int parseYear(String... vals) {
        for (String v : vals) {
            String d = digits(v);
            if (d.isBlank()) {
                continue;
            }
            try {
                int y = Integer.parseInt(d);
                if (y < 100) {
                    y += 2000;
                }
                return y;
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }
        return -1;
    }

    private static String digits(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                b.append(c);
            }
        }
        return b.toString();
    }

    private static String schemeOf(PayCardBrand brand, String pan) {
        if (brand == PayCardBrand.VISA) {
            return "visa";
        }
        if (brand == PayCardBrand.MASTERCARD) {
            return "mastercard";
        }
        if (brand == PayCardBrand.AMEX) {
            return "amex";
        }
        if (brand == PayCardBrand.JCB) {
            return "jcb";
        }
        if (brand == PayCardBrand.UNIONPAY) {
            return "unionpay";
        }
        if (brand == PayCardBrand.DINERS) {
            return "diners";
        }
        if (pan != null && (pan.startsWith("6011") || pan.startsWith("65"))) {
            return "discover";
        }
        return brand != null ? brand.name().toLowerCase(Locale.ROOT) : "visa";
    }

    private static String textNode(JsonNode n, String... keys) {
        if (n == null || keys == null) {
            return "";
        }
        for (String k : keys) {
            JsonNode v = n.get(k);
            if (v != null && !v.isNull() && v.isValueNode()) {
                String s = v.asText("").trim();
                if (!s.isBlank()) {
                    return s;
                }
            }
        }
        return "";
    }

    private static Map<String, Object> fail(String message, String code) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", false);
        out.put("message", message);
        out.put("errorCode", code);
        return out;
    }
}