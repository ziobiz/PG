package com.pg.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.pg.entity.OrgUnit;
import com.pg.integration.pg.PgVendor;
import com.pg.integration.pg.omise.OmiseAmountUtil;
import com.pg.integration.pg.omise.OmiseApiClient;
import com.pg.integration.pg.omise.OmiseCredentials;
import com.pg.middleware.notify.PgNotifyIngressPaths;
import com.pg.noti.NotiProvisionClient;
import com.pg.repository.OrgUnitRepository;
import com.pg.repository.PgAgencyRepository;
import com.pg.urlpay.UrlPayPublicCheckoutService;
import com.pg.util.IcopayPgOrderRef;
import com.pg.util.PayPresaleRiskFilterCodes;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Omise — Omise.js 토큰 + Charge(+3DS authorize_uri).
 * 웹훅 입구 NOTI {@code /noti/omise}. 가맹 MID는 PG로 보내지 않습니다.
 */
@Service
public class OmisePaymentService {

    private static final Logger log = LoggerFactory.getLogger(OmisePaymentService.class);

    public static final String NOTI_WEBHOOK_PATH = "/noti/omise";
    public static final String NOTI_RESULT_PATH = "/noti/result/omise";

    private final OmiseApiClient apiClient;
    private final PgAgencyRepository pgAgencyRepository;
    private final OrgUnitRepository orgUnitRepository;
    private final ChillPayService chillPayService;
    private final UrlPayChargeResolutionService urlPayChargeResolutionService;
    private final OmiseSaleRecordService omiseSaleRecordService;
    private final HostedPayReturnTokenService hostedPayReturnTokenService;
    private final HqNotifyEnvService hqNotifyEnvService;
    private final PayCardPolicyService payCardPolicyService;
    private final PayPresaleRiskFilterService payPresaleRiskFilterService;
    private final UrlPayPublicCheckoutService urlPayPublicCheckoutService;

    @Value("${app.public-base-url:https://api.icopay.co.kr}")
    private String publicBaseUrl;

    public OmisePaymentService(OmiseApiClient apiClient,
                               PgAgencyRepository pgAgencyRepository,
                               OrgUnitRepository orgUnitRepository,
                               ChillPayService chillPayService,
                               UrlPayChargeResolutionService urlPayChargeResolutionService,
                               OmiseSaleRecordService omiseSaleRecordService,
                               HostedPayReturnTokenService hostedPayReturnTokenService,
                               HqNotifyEnvService hqNotifyEnvService,
                               PayCardPolicyService payCardPolicyService,
                               PayPresaleRiskFilterService payPresaleRiskFilterService,
                               UrlPayPublicCheckoutService urlPayPublicCheckoutService) {
        this.apiClient = apiClient;
        this.pgAgencyRepository = pgAgencyRepository;
        this.orgUnitRepository = orgUnitRepository;
        this.chillPayService = chillPayService;
        this.urlPayChargeResolutionService = urlPayChargeResolutionService;
        this.omiseSaleRecordService = omiseSaleRecordService;
        this.hostedPayReturnTokenService = hostedPayReturnTokenService;
        this.hqNotifyEnvService = hqNotifyEnvService;
        this.payCardPolicyService = payCardPolicyService;
        this.payPresaleRiskFilterService = payPresaleRiskFilterService;
        this.urlPayPublicCheckoutService = urlPayPublicCheckoutService;
    }

    public Map<String, String> publicNotiIngressUrls() {
        String base = NotiProvisionClient.defaultBaseUrlIfBlank(
                hqNotifyEnvService.getOrCreate().getNotiProvisionBaseUrl());
        Map<String, String> m = new LinkedHashMap<>();
        m.put("omiseWebhookUrl", base + NOTI_WEBHOOK_PATH);
        m.put("omiseResultUrl", base + NOTI_RESULT_PATH);
        m.put("pgVendor", PgVendor.OMISE);
        String ingressToken = hqNotifyEnvService.getOrCreate().getIngressToken();
        m.put("icopayIngressBase",
                PgNotifyIngressPaths.buildIngressBase(publicBaseUrl, ingressToken) + "/" + PgVendor.OMISE);
        return m;
    }

    public Optional<OmiseCredentials> resolveCredentials(Long orgUnitId) {
        String opPg = chillPayService.resolveUrlPayOperationalPgCdPreferringFamily(
                orgUnitId, PgVendor::isOmiseFamily);
        if (opPg == null || !PgVendor.isOmiseFamily(opPg)) {
            return Optional.empty();
        }
        return pgAgencyRepository.findByPgCd(opPg).map(OmiseCredentials::fromAgency);
    }

    public Map<String, Object> checkoutContext(Long orgUnitId, HttpServletRequest request) {
        Map<String, Object> data = urlPayPublicCheckoutService.buildCheckoutContext(orgUnitId, request, false);
        String opPg = chillPayService.resolveUrlPayOperationalPgCdPreferringFamily(
                orgUnitId, PgVendor::isOmiseFamily);
        if (opPg == null || opPg.isBlank()) {
            throw new IllegalStateException("OMISE_URL_NOT_CONFIGURED");
        }
        urlPayPublicCheckoutService.rebindOperationalPg(data, orgUnitId, opPg, request);
        resolveCredentials(orgUnitId).ifPresent(c -> {
            data.put("omiseSandbox", c.sandbox());
            data.put("omisePublicKey", c.publicKey());
            data.put("omiseJsUrl", c.jsSdkUrl());
        });
        return data;
    }

    /**
     * URL/인라인 승인 — Omise.js 토큰 → Charge. 3DS면 authorize_uri 리다이렉트.
     */
    public Map<String, Object> executeSale(Long orgUnitId, Map<String, Object> body,
                                          HttpServletRequest request, String clientIp) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (orgUnitId == null) {
            return fail(out, "NOT_FOUND", "가맹점을 찾을 수 없습니다.");
        }
        Optional<OrgUnit> ouOpt = orgUnitRepository.findById(orgUnitId);
        if (ouOpt.isEmpty()) {
            return fail(out, "NOT_FOUND", "가맹점을 찾을 수 없습니다.");
        }
        Optional<OmiseCredentials> credOpt = resolveCredentials(orgUnitId);
        if (credOpt.isEmpty() || !credOpt.get().isUsable()) {
            return fail(out, "OMISE_CREDENTIALS_MISSING",
                    "Omise API 키가 없습니다. 결제대행사 설정에서 샌드박스 public/secret 키를 등록하세요.");
        }
        OmiseCredentials creds = credOpt.get();
        String opPg = chillPayService.resolveUrlPayOperationalPgCdPreferringFamily(
                orgUnitId, PgVendor::isOmiseFamily);

        UrlPayChargeResolutionService.ResolvedCharge charge;
        try {
            charge = urlPayChargeResolutionService.resolve(orgUnitId, body != null ? body : Map.of(), opPg);
        } catch (IllegalArgumentException e) {
            return fail(out, e.getMessage() != null ? e.getMessage() : "INVALID_AMOUNT",
                    UrlPayChargeResolutionService.failMessageForCode(e.getMessage()));
        }
        String orderNo = str(body, "orderNo", "order_no", "reference");
        if (orderNo.isBlank()) {
            return fail(out, "INVALID_ORDER_NO", "orderNo가 필요합니다.");
        }
        String tokenId = str(body, "omiseToken", "token", "cardToken", "tokn");
        if (tokenId.isBlank()) {
            return fail(out, "OMISE_TOKEN_REQUIRED", "카드 토큰이 필요합니다.");
        }

        if (body != null) {
            Map<String, Object> cardBlock = payCardPolicyService.saleFailIfCardRejected(
                    orgUnitId, PgVendor.OMISE, body);
            if (cardBlock != null) {
                return cardBlock;
            }
        }
        String compCode = ouOpt.get().getCode();
        if (!creds.sandbox()) {
            Optional<PayPresaleRiskFilterService.PresaleRiskBlock> presale =
                    payPresaleRiskFilterService.evaluate(orgUnitId, compCode, PgVendor.OMISE, body);
            if (presale.isPresent()) {
                PayPresaleRiskFilterService.PresaleRiskBlock block = presale.get();
                payPresaleRiskFilterService.recordEvent(orgUnitId, compCode, orderNo, null, PgVendor.OMISE, block);
                out.put("success", false);
                out.put("errorCode", PayPresaleRiskFilterCodes.ERROR_CODE);
                out.put("filterCode", block.filterCode());
                out.put("message", block.message());
                out.put("messages", block.messages());
                out.put("icopayPresaleBlock", true);
                return out;
            }
        }

        final String pgOrderRef = IcopayPgOrderRef.paysoDigits12();
        IcopayPgOrderRef.putInSaleBody(body, pgOrderRef);

        String origin = firstNonBlank(str(body, "txnOrigin", "origin"), "URL");
        omiseSaleRecordService.recordOrTouchPending(
                orgUnitId, orderNo, charge.pgAmount(), charge.settlementCurrency(),
                str(body, "productName", "item"), null, origin,
                charge.shopperDisplayAmount(), charge.shopperDisplayCurrency(), pgOrderRef, body);

        String publicBase = resolvePublicApiBase(request);
        String returnUrl = hostedPayReturnTokenService.buildOpaqueReturnUrl(
                publicBase, "/omise-pay.html", PgVendor.OMISE,
                compCode, orderNo, "MERCHANT_API".equalsIgnoreCase(origin),
                "omiseReturn=1");

        String settleCcy = charge.settlementCurrency() != null && !charge.settlementCurrency().isBlank()
                ? charge.settlementCurrency().trim().toLowerCase(Locale.ROOT)
                : "thb";
        long minor = OmiseAmountUtil.toMinorUnits(charge.pgAmount());
        if (minor < 2000 && "thb".equals(settleCcy)) {
            return fail(out, "OMISE_AMOUNT_MIN", "최소 결제 금액은 THB 20.00 입니다.");
        }

        Map<String, Object> chg = apiClient.createCharge(creds, tokenId, minor, settleCcy, returnUrl, pgOrderRef);
        if (!Boolean.TRUE.equals(chg.get("ok"))) {
            String msg = str(chg.get("message"));
            if (msg.isBlank()) {
                msg = "결제 생성에 실패했습니다.";
            }
            omiseSaleRecordService.applyChargeOutcome(orderNo, compCode, str(chg.get("id")), "failed", null);
            return fail(out, firstNonBlank(str(chg.get("errorCode")), "OMISE_CHARGE"), msg);
        }

        JsonNode chgJson = (JsonNode) chg.get("json");
        String chargeId = str(chg.get("id"));
        String status = str(chg.get("status"));
        String authorizeUri = str(chg.get("authorizeUri"));
        boolean paid = Boolean.TRUE.equals(chg.get("paid"));
        if (chgJson != null) {
            if (chargeId.isBlank() && chgJson.has("id")) {
                chargeId = chgJson.get("id").asText("");
            }
            if (status.isBlank() && chgJson.has("status")) {
                status = chgJson.get("status").asText("");
            }
            if (authorizeUri.isBlank() && chgJson.has("authorize_uri") && !chgJson.get("authorize_uri").isNull()) {
                authorizeUri = chgJson.get("authorize_uri").asText("");
            }
            if (chgJson.has("paid")) {
                paid = chgJson.get("paid").asBoolean(false);
            }
        }

        omiseSaleRecordService.recordOrTouchPending(
                orgUnitId, orderNo, charge.pgAmount(), charge.settlementCurrency(),
                str(body, "productName", "item"), chargeId, origin,
                charge.shopperDisplayAmount(), charge.shopperDisplayCurrency(), pgOrderRef, body);

        if (paid || "successful".equalsIgnoreCase(status)) {
            omiseSaleRecordService.applyChargeOutcome(orderNo, compCode, chargeId, "successful", chargeId);
        } else if ("failed".equalsIgnoreCase(status)) {
            omiseSaleRecordService.applyChargeOutcome(orderNo, compCode, chargeId, "failed", null);
        }

        out.put("success", true);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("chargeId", chargeId);
        data.put("status", status);
        data.put("orderNo", orderNo);
        data.put("compId", compCode);
        data.put("amount", charge.pgAmount());
        data.put("currency", charge.settlementCurrency());
        data.put("pgVendor", "ICOPAY");
        data.put("referenceId", pgOrderRef);
        data.put("sandbox", creds.sandbox());
        if (!authorizeUri.isBlank() && !paid && !"successful".equalsIgnoreCase(status)) {
            data.put("redirectUrl", authorizeUri);
            data.put("paymentStatus", "PENDING_3DS");
        } else {
            data.put("paymentStatus", mapStatus(status, paid));
        }
        data.put("noti", publicNotiIngressUrls());
        out.put("data", data);
        log.info("OMISE charge created mid={} order={} chargeId={} status={} sandbox={} ip={}",
                compCode, orderNo, chargeId, status, creds.sandbox(), clientIp);
        return out;
    }

    /** 3DS 복귀 — charge 재조회 후 확정. */
    public Map<String, Object> completeReturn(Long orgUnitId, String orderNo, String chargeIdHint) {
        Map<String, Object> out = new LinkedHashMap<>();
        Optional<OmiseCredentials> credOpt = resolveCredentials(orgUnitId);
        if (credOpt.isEmpty() || !credOpt.get().isApiUsable()) {
            return fail(out, "OMISE_CREDENTIALS_MISSING", "Omise API 키가 없습니다.");
        }
        Optional<OrgUnit> ou = orgUnitRepository.findById(orgUnitId);
        if (ou.isEmpty()) {
            return fail(out, "NOT_FOUND", "가맹점을 찾을 수 없습니다.");
        }
        String chargeId = chargeIdHint != null ? chargeIdHint.trim() : "";
        if (chargeId.isBlank() && orderNo != null && !orderNo.isBlank()) {
            omiseSaleRecordService.findByMerchantAndOrder(ou.get().getCode(), orderNo)
                    .ifPresent(t -> {
                        /* capture via side-effect below */
                    });
            var txn = omiseSaleRecordService.findByMerchantAndOrder(ou.get().getCode(), orderNo);
            if (txn.isPresent() && txn.get().getChillTransactionId() != null) {
                chargeId = txn.get().getChillTransactionId().trim();
            }
        }
        if (chargeId.isBlank()) {
            return fail(out, "OMISE_CHARGE_ID", "chargeId가 필요합니다.");
        }
        Map<String, Object> chg = apiClient.getCharge(credOpt.get(), chargeId);
        if (!Boolean.TRUE.equals(chg.get("ok"))) {
            return fail(out, firstNonBlank(str(chg.get("errorCode")), "OMISE_GET"),
                    firstNonBlank(str(chg.get("message")), "결제 상태를 확인할 수 없습니다."));
        }
        String status = str(chg.get("status"));
        boolean paid = Boolean.TRUE.equals(chg.get("paid"));
        JsonNode json = (JsonNode) chg.get("json");
        String icopayRef = "";
        if (json != null) {
            if (status.isBlank() && json.has("status")) {
                status = json.get("status").asText("");
            }
            if (json.has("paid")) {
                paid = json.get("paid").asBoolean(false);
            }
            if (json.has("metadata") && json.get("metadata").has("icopay_ref")) {
                icopayRef = json.get("metadata").get("icopay_ref").asText("");
            }
        }
        String order = orderNo != null && !orderNo.isBlank() ? orderNo.trim()
                : (!icopayRef.isBlank() ? icopayRef : "");
        if (order.isBlank()) {
            return fail(out, "INVALID_ORDER_NO", "orderNo가 필요합니다.");
        }
        String applyStatus = paid || "successful".equalsIgnoreCase(status) ? "successful"
                : ("failed".equalsIgnoreCase(status) ? "failed" : status);
        omiseSaleRecordService.applyChargeOutcome(order, ou.get().getCode(), chargeId, applyStatus, chargeId);
        out.put("success", true);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("chargeId", chargeId);
        data.put("orderNo", order);
        data.put("status", status);
        data.put("paymentStatus", mapStatus(status, paid));
        data.put("pgVendor", "ICOPAY");
        out.put("data", data);
        return out;
    }

    public Map<String, Object> resolveHostedReturn(String rt) {
        return hostedPayReturnTokenService.parseValid(rt, PgVendor.OMISE)
                .map(p -> {
                    Map<String, Object> out = new LinkedHashMap<>();
                    out.put("success", true);
                    Map<String, Object> data = new LinkedHashMap<>();
                    data.put("compId", p.compId());
                    data.put("orderNo", p.orderNo());
                    data.put("pgVendor", "ICOPAY");
                    out.put("data", data);
                    return out;
                })
                .orElseGet(() -> {
                    Map<String, Object> out = new LinkedHashMap<>();
                    out.put("success", false);
                    out.put("errorCode", "INVALID_RETURN_TOKEN");
                    out.put("message", "복귀 정보를 확인할 수 없습니다.");
                    return out;
                });
    }

    private String resolvePublicApiBase(HttpServletRequest request) {
        if (publicBaseUrl != null && !publicBaseUrl.isBlank()) {
            return publicBaseUrl.trim().replaceAll("/+$", "");
        }
        return "https://api-dev.icopay.co.kr";
    }

    private static String mapStatus(String status, boolean paid) {
        if (paid) {
            return "PAID";
        }
        if (status == null) {
            return "UNKNOWN";
        }
        return switch (status.trim().toLowerCase(Locale.ROOT)) {
            case "successful" -> "PAID";
            case "pending" -> "PENDING";
            case "failed", "expired", "reversed" -> "FAILED";
            default -> status.trim().toUpperCase(Locale.ROOT);
        };
    }

    private static Map<String, Object> fail(Map<String, Object> out, String code, String message) {
        out.put("success", false);
        out.put("errorCode", code);
        out.put("message", message);
        return out;
    }

    private static String str(Object v) {
        return v == null ? "" : String.valueOf(v).trim();
    }

    private static String str(Map<String, Object> body, String... keys) {
        if (body == null || keys == null) {
            return "";
        }
        for (String k : keys) {
            if (k != null && body.get(k) != null) {
                String s = String.valueOf(body.get(k)).trim();
                if (!s.isBlank() && !"null".equalsIgnoreCase(s)) {
                    return s;
                }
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
