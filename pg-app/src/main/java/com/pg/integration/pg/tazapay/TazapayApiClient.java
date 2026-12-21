package com.pg.integration.pg.tazapay;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pg.util.IcopayPublicIdentity;
import com.pg.util.PgOutboundMerchantPrivacy;
import com.pg.util.PgOutboundUrlPolicy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.node.ArrayNode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Tazapay REST — {@code POST /v3/payin}, {@code GET /v3/payin/{id}}, {@code POST /v3/checkout},
 * {@code GET /v3/metadata/collect}.
 * 가맹 상호·도메인·주문 설명·{@code on_behalf_of} 등은 전달하지 않는다.
 */
@Component
public class TazapayApiClient {

    private static final Logger log = LoggerFactory.getLogger(TazapayApiClient.class);
    private static final String STATEMENT_DESCRIPTOR = "ICOPAY";

    /** APM create+confirm 시 추가 옵션. */
    public static final class PayinOptions {
        public Collection<String> paymentMethods;
        public String paymentMethodType;
        public boolean confirm;
        public String customerCountryOverride;

        public static PayinOptions cardEmbed() {
            return new PayinOptions();
        }

        public static PayinOptions apmRedirect(String methodType) {
            PayinOptions o = new PayinOptions();
            o.confirm = true;
            o.paymentMethodType = methodType != null ? methodType.trim() : "";
            if (!o.paymentMethodType.isBlank()) {
                o.paymentMethods = List.of(o.paymentMethodType);
            }
            o.customerCountryOverride = "KR";
            return o;
        }
    }

    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    public TazapayApiClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(15_000);
        f.setReadTimeout(45_000);
        this.restTemplate = new RestTemplate(f);
    }

    public Map<String, Object> createPayin(TazapayCredentials creds,
                                           String referenceId,
                                           BigDecimal amount,
                                           String currency,
                                           String customerEmail,
                                           String customerName,
                                           String customerCountry,
                                           String successUrl,
                                           String cancelUrl,
                                           String webhookUrl) {
        return createPayin(creds, referenceId, amount, currency, customerEmail, customerName,
                customerCountry, successUrl, cancelUrl, webhookUrl, false);
    }

    public Map<String, Object> createPayin(TazapayCredentials creds,
                                           String referenceId,
                                           BigDecimal amount,
                                           String currency,
                                           String customerEmail,
                                           String customerName,
                                           String customerCountry,
                                           String successUrl,
                                           String cancelUrl,
                                           String webhookUrl,
                                           boolean sendRealBuyerEmail) {
        return createPayin(creds, referenceId, amount, currency, customerEmail, customerName,
                customerCountry, successUrl, cancelUrl, webhookUrl, sendRealBuyerEmail, PayinOptions.cardEmbed());
    }

    public Map<String, Object> createPayin(TazapayCredentials creds,
                                           String referenceId,
                                           BigDecimal amount,
                                           String currency,
                                           String customerEmail,
                                           String customerName,
                                           String customerCountry,
                                           String successUrl,
                                           String cancelUrl,
                                           String webhookUrl,
                                           boolean sendRealBuyerEmail,
                                           PayinOptions options) {
        if (creds == null || !creds.isApiUsable()) {
            return err("TAZAPAY_CREDENTIALS", "Tazapay API 키가 없습니다.");
        }
        String ref = referenceId != null ? referenceId.trim() : "";
        if (ref.isBlank()) {
            return err("INVALID_REFERENCE", "reference_id가 필요합니다.");
        }
        String cur = currency != null ? currency.trim().toUpperCase(Locale.ROOT) : "USD";
        long minor = toMinorUnits(amount, cur);
        PayinOptions opt = options != null ? options : PayinOptions.cardEmbed();

        ObjectNode body = objectMapper.createObjectNode();
        body.put("invoice_currency", cur);
        body.put("amount", minor);
        body.put("reference_id", ref);
        body.put("transaction_description", PgOutboundMerchantPrivacy.SAFE_PG_DESCRIPTION);
        body.put("statement_descriptor", STATEMENT_DESCRIPTOR);

        ObjectNode customer = objectMapper.createObjectNode();
        customer.put("email",
                PgOutboundMerchantPrivacy.safePgCustomerEmail(customerEmail, sendRealBuyerEmail));
        String safeName = sanitizePersonName(customerName);
        if (safeName.isBlank() || PgOutboundMerchantPrivacy.containsUrlDomainOrIp(safeName)) {
            safeName = "Customer";
        }
        customer.put("name", safeName);
        /* ISO 3166-1 alpha-2 — 가맹 도메인 유출 없이 구매자 국가만(없으면 US). APM은 KR 강제. */
        String cc = opt.customerCountryOverride != null && !opt.customerCountryOverride.isBlank()
                ? opt.customerCountryOverride.trim().toUpperCase(Locale.ROOT)
                : (customerCountry != null ? customerCountry.trim().toUpperCase(Locale.ROOT) : "");
        if (cc.length() != 2 || !cc.chars().allMatch(Character::isLetter)) {
            cc = opt.confirm && opt.paymentMethodType != null && opt.paymentMethodType.contains("_krw")
                    ? "KR" : "US";
        }
        customer.put("country", cc);
        body.set("customer_details", customer);

        putOutboundUrls(body, successUrl, cancelUrl, webhookUrl);

        if (opt.paymentMethods != null && !opt.paymentMethods.isEmpty()) {
            ArrayNode arr = body.putArray("payment_methods");
            for (String m : opt.paymentMethods) {
                if (m != null && !m.isBlank()) {
                    arr.add(m.trim());
                }
            }
        }
        if (opt.confirm) {
            body.put("confirm", true);
            String type = opt.paymentMethodType != null ? opt.paymentMethodType.trim() : "";
            if (!type.isBlank()) {
                ObjectNode pmd = objectMapper.createObjectNode();
                pmd.put("type", type);
                body.set("payment_method_details", pmd);
            }
        }

        return postJson(creds, "/v3/payin", body);
    }

    /**
     * 수집 가능 수단 조회 — {@code GET /v3/metadata/collect}.
     * 온보딩·샌드박스 검증용. 가맹 식별정보 미포함.
     */
    public Map<String, Object> collectMetadata(TazapayCredentials creds,
                                               String customerCountry,
                                               String invoiceCurrency,
                                               BigDecimal amount) {
        if (creds == null || !creds.isApiUsable()) {
            return err("TAZAPAY_CREDENTIALS", "Tazapay API 키가 없습니다.");
        }
        String cc = customerCountry != null ? customerCountry.trim().toUpperCase(Locale.ROOT) : "KR";
        String cur = invoiceCurrency != null ? invoiceCurrency.trim().toUpperCase(Locale.ROOT) : "KRW";
        long minor = toMinorUnits(amount != null ? amount : BigDecimal.ONE, cur);
        String q = "/v3/metadata/collect?customer_country=" + encPath(cc)
                + "&invoice_currency=" + encPath(cur)
                + "&amount=" + minor;
        return getJson(creds, q);
    }

    /**
     * 카드 토큰화 — {@code POST /v3/pol/token}. PAN은 요청 본문에만 쓰고 로그에 남기지 않는다.
     */
    public Map<String, Object> tokenizeCard(TazapayCredentials creds,
                                            String cardNumber,
                                            String cvv,
                                            int expiryMonth,
                                            int expiryYear,
                                            String holderName,
                                            String cardScheme) {
        if (creds == null) {
            return err("TAZAPAY_CREDENTIALS", "Tazapay API 키가 없습니다.");
        }
        ObjectNode body = objectMapper.createObjectNode();
        ObjectNode card = body.putObject("card");
        card.put("card_number", cardNumber != null ? cardNumber : "");
        card.put("cvv", cvv != null ? cvv : "");
        card.put("expiry_month", expiryMonth);
        card.put("expiry_year", expiryYear);
        card.put("card_holder_name", holderName != null ? holderName : "");
        if (cardScheme != null && !cardScheme.isBlank()) {
            card.put("card_scheme", cardScheme.trim().toLowerCase(Locale.ROOT));
        }
        return tokenizeCard(creds, cardNumber, cvv, expiryMonth, expiryYear, holderName, cardScheme, null);
    }

    public Map<String, Object> tokenizeCard(TazapayCredentials creds,
                                            String cardNumber,
                                            String cvv,
                                            int expiryMonth,
                                            int expiryYear,
                                            String holderName,
                                            String cardScheme,
                                            String sessionToken) {
        if (creds == null) {
            return err("TAZAPAY_CREDENTIALS", "Tazapay API 키가 없습니다.");
        }
        ObjectNode body = objectMapper.createObjectNode();
        ObjectNode card = body.putObject("card");
        card.put("card_number", cardNumber != null ? cardNumber : "");
        card.put("cvv", cvv != null ? cvv : "");
        card.put("expiry_month", expiryMonth);
        card.put("expiry_year", expiryYear);
        card.put("card_holder_name", holderName != null ? holderName : "");
        if (cardScheme != null && !cardScheme.isBlank()) {
            card.put("card_scheme", cardScheme.trim().toLowerCase(Locale.ROOT));
        }
        return postSessionJson(creds, "/v3/pol/token", body, sessionToken, true,
                creds.sandbox() ? "https://payinui-sandbox.tazapay.com" : "https://payinui.tazapay.com");
    }

    /** 호스티드 체크아웃 카드 승인 — {@code POST /v3/payin/attempt}. */
    public Map<String, Object> attemptCheckoutCard(TazapayCredentials creds, String sessionToken, ObjectNode body) {
        if (creds == null) {
            return err("TAZAPAY_CREDENTIALS", "Tazapay API 키가 없습니다.");
        }
        if (sessionToken == null || sessionToken.isBlank()) {
            return err("TAZAPAY_SESSION", "결제 세션이 없습니다.");
        }
        String origin = creds.sandbox() ? "https://checkout-sandbox.tazapay.com" : "https://checkout.tazapay.com";
        return postSessionJson(creds, "/v3/payin/attempt",
                body != null ? body : objectMapper.createObjectNode(),
                sessionToken.trim(), false, origin);
    }

    public Map<String, Object> getCheckout(TazapayCredentials creds, String checkoutId) {
        if (creds == null || !creds.isApiUsable()) {
            return err("TAZAPAY_CREDENTIALS", "Tazapay API 키가 없습니다.");
        }
        String id = checkoutId != null ? checkoutId.trim() : "";
        if (id.isBlank()) {
            return err("INVALID_PAYIN_ID", "checkout id가 필요합니다.");
        }
        return getJson(creds, "/v3/checkout/" + encPath(id));
    }

    /**
     * 카드 토큰으로 payin 확정 — {@code POST /v3/payin/{id}/confirm}.
     * 세션 토큰은 {@code x-session-token}.
     */
    public Map<String, Object> confirmCardPayin(TazapayCredentials creds,
                                                String payinId,
                                                String sessionToken,
                                                ObjectNode confirmBody) {
        if (creds == null) {
            return err("TAZAPAY_CREDENTIALS", "Tazapay API 키가 없습니다.");
        }
        String id = payinId != null ? payinId.trim() : "";
        if (id.isBlank() || !id.matches("[A-Za-z0-9._\\-]{4,80}")) {
            return err("INVALID_PAYIN_ID", "payin id가 필요합니다.");
        }
        if (sessionToken == null || sessionToken.isBlank()) {
            return err("TAZAPAY_SESSION", "결제 세션이 없습니다.");
        }
        return postSessionJson(creds, "/v3/payin/" + encPath(id) + "/confirm",
                confirmBody != null ? confirmBody : objectMapper.createObjectNode(),
                sessionToken.trim(), false);
    }

    public ObjectMapper objectMapper() {
        return objectMapper;
    }

    public Map<String, Object> getPayin(TazapayCredentials creds, String payinId) {
        if (creds == null || !creds.isApiUsable()) {
            return err("TAZAPAY_CREDENTIALS", "Tazapay API 키가 없습니다.");
        }
        String id = payinId != null ? payinId.trim() : "";
        if (id.isBlank()) {
            return err("INVALID_PAYIN_ID", "payin id가 필요합니다.");
        }
        return getJson(creds, "/v3/payin/" + encPath(id));
    }

    public Map<String, Object> createCheckout(TazapayCredentials creds,
                                              String referenceId,
                                              BigDecimal amount,
                                              String currency,
                                              String customerEmail,
                                              String successUrl,
                                              String cancelUrl,
                                              String webhookUrl) {
        return createCheckout(creds, referenceId, amount, currency, customerEmail,
                successUrl, cancelUrl, webhookUrl, false, null);
    }

    public Map<String, Object> createCheckout(TazapayCredentials creds,
                                              String referenceId,
                                              BigDecimal amount,
                                              String currency,
                                              String customerEmail,
                                              String successUrl,
                                              String cancelUrl,
                                              String webhookUrl,
                                              boolean sendRealBuyerEmail) {
        return createCheckout(creds, referenceId, amount, currency, customerEmail,
                successUrl, cancelUrl, webhookUrl, sendRealBuyerEmail, null);
    }

    public Map<String, Object> createCheckout(TazapayCredentials creds,
                                              String referenceId,
                                              BigDecimal amount,
                                              String currency,
                                              String customerEmail,
                                              String successUrl,
                                              String cancelUrl,
                                              String webhookUrl,
                                              boolean sendRealBuyerEmail,
                                              String customerCountry) {
        return createCheckout(creds, referenceId, amount, currency, customerEmail,
                successUrl, cancelUrl, webhookUrl, sendRealBuyerEmail, customerCountry, null);
    }

    /** APM 폴백 — 선택한 간편결제만 지정한 체크아웃. 반환 {@code url}은 구매자 리다이렉트에 쓴다. */
    public Map<String, Object> createCheckout(TazapayCredentials creds,
                                              String referenceId,
                                              BigDecimal amount,
                                              String currency,
                                              String customerEmail,
                                              String successUrl,
                                              String cancelUrl,
                                              String webhookUrl,
                                              boolean sendRealBuyerEmail,
                                              String customerCountry,
                                              java.util.Collection<String> paymentMethods) {
        if (creds == null || !creds.isApiUsable()) {
            return err("TAZAPAY_CREDENTIALS", "Tazapay API 키가 없습니다.");
        }
        String ref = referenceId != null ? referenceId.trim() : "";
        if (ref.isBlank()) {
            return err("INVALID_REFERENCE", "reference_id가 필요합니다.");
        }
        String cur = currency != null ? currency.trim().toUpperCase(Locale.ROOT) : "USD";
        long minor = toMinorUnits(amount, cur);

        ObjectNode body = objectMapper.createObjectNode();
        body.put("invoice_currency", cur);
        body.put("amount", minor);
        body.put("reference_id", ref);
        body.put("transaction_description", PgOutboundMerchantPrivacy.SAFE_PG_DESCRIPTION);
        body.put("statement_descriptor", STATEMENT_DESCRIPTOR);

        ObjectNode customer = objectMapper.createObjectNode();
        customer.put("email",
                PgOutboundMerchantPrivacy.safePgCustomerEmail(customerEmail, sendRealBuyerEmail));
        customer.put("name", "Customer");
        String cc = customerCountry != null ? customerCountry.trim().toUpperCase(Locale.ROOT) : "";
        if (cc.length() != 2 || !cc.chars().allMatch(Character::isLetter)) {
            cc = "HKD".equals(cur) ? "HK" : "US";
        }
        customer.put("country", cc);
        body.set("customer_details", customer);

        putOutboundUrls(body, successUrl, cancelUrl, webhookUrl);

        if (paymentMethods != null && !paymentMethods.isEmpty()) {
            com.fasterxml.jackson.databind.node.ArrayNode arr = body.putArray("payment_methods");
            for (String m : paymentMethods) {
                if (m != null && !m.isBlank()) {
                    arr.add(m.trim());
                }
            }
        }

        return postJson(creds, "/v3/checkout", body);
    }

    /** DV(api-dev)·라이브 return URL 유지. api-dev 를 라이브로 덮어쓰지 않음. */
    private static void putOutboundUrls(ObjectNode body, String successUrl, String cancelUrl, String webhookUrl) {
        String[] allowed = PgOutboundUrlPolicy.allowedIcopayAndNotiBases(
                IcopayPublicIdentity.API_BASE_URL, webhookUrl);
        String safeBase = originOfOwnUrl(successUrl, allowed);
        if (safeBase == null || safeBase.isBlank()) {
            safeBase = IcopayPublicIdentity.API_BASE_URL;
        }
        String safe = safeBase.replaceAll("/+$", "") + "/tazapay-pay.html";
        body.put("success_url", PgOutboundUrlPolicy.enforceOwnDomain(successUrl, safe, allowed));
        body.put("cancel_url", PgOutboundUrlPolicy.enforceOwnDomain(cancelUrl, safe, allowed));
        String webhookSafe = webhookUrl != null && webhookUrl.contains("test.noti.icopay.net")
                ? PgOutboundUrlPolicy.DEFAULT_NOTI_TEST_BASE + "/noti/tazapay"
                : PgOutboundUrlPolicy.DEFAULT_NOTI_BASE + "/noti/tazapay";
        body.put("webhook_url", PgOutboundUrlPolicy.enforceOwnDomain(webhookUrl, webhookSafe, allowed));
    }

    private static String originOfOwnUrl(String url, String... allowed) {
        if (!PgOutboundUrlPolicy.isOwnDomain(url, allowed)) {
            return null;
        }
        try {
            java.net.URI u = java.net.URI.create(url.trim());
            if (u.getScheme() == null || u.getHost() == null) {
                return null;
            }
            int port = u.getPort();
            boolean def = (("http".equalsIgnoreCase(u.getScheme()) && port == 80)
                    || ("https".equalsIgnoreCase(u.getScheme()) && port == 443)
                    || port < 0);
            return u.getScheme() + "://" + u.getHost() + (def ? "" : ":" + port);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isPaidStatus(JsonNode root) {
        if (root == null) {
            return false;
        }
        JsonNode data = root.has("data") && root.get("data").isObject() ? root.get("data") : root;
        if (hasOpenAttempt(data)) {
            return false;
        }
        String pay = textDeep(data, "payment_status").toLowerCase(Locale.ROOT);
        if (isOpenToken(pay) || isFailedToken(pay)) {
            return false;
        }
        if (isPaidToken(pay)) {
            return true;
        }
        String st = textDeep(data, "status", "state").toLowerCase(Locale.ROOT);
        if (isOpenToken(st) || isFailedToken(st)) {
            return false;
        }
        return isPaidToken(st);
    }

    public static boolean isFailedStatus(JsonNode root) {
        if (root == null) {
            return false;
        }
        if (isPaidStatus(root) || isUnsettledStatus(root)) {
            return false;
        }
        JsonNode data = root.has("data") && root.get("data").isObject() ? root.get("data") : root;
        String st = textDeep(data, "status", "payment_status", "state").toLowerCase(Locale.ROOT);
        String attempt = attemptStatus(data);
        return isFailedToken(st) || isFailedToken(attempt);
    }

    /** 승인 전 대기. unpaid·incomplete·requires_action 은 성공이 아니다. */
    public static boolean isUnsettledStatus(JsonNode root) {
        if (root == null || isPaidStatus(root)) {
            return false;
        }
        JsonNode data = root.has("data") && root.get("data").isObject() ? root.get("data") : root;
        if (hasOpenAttempt(data)) {
            return true;
        }
        String pay = textDeep(data, "payment_status").toLowerCase(Locale.ROOT);
        String st = textDeep(data, "status", "state").toLowerCase(Locale.ROOT);
        return isOpenToken(pay) || isOpenToken(st);
    }

    private static boolean hasOpenAttempt(JsonNode data) {
        String attempt = attemptStatus(data);
        return isOpenToken(attempt) || attempt.contains("requires_action") || attempt.contains("incomplete");
    }

    private static String attemptStatus(JsonNode data) {
        if (data == null) {
            return "";
        }
        JsonNode attempt = data.get("latest_payment_attempt_data");
        if (attempt != null && attempt.isObject()) {
            String st = textDeep(attempt, "status", "payment_status", "state").toLowerCase(Locale.ROOT);
            if (!st.isBlank()) {
                return st;
            }
        }
        JsonNode attempts = data.get("payment_attempts");
        if (attempts != null && attempts.isArray() && attempts.size() > 0) {
            JsonNode last = attempts.get(attempts.size() - 1);
            return textDeep(last, "status", "payment_status", "state").toLowerCase(Locale.ROOT);
        }
        return "";
    }

    private static boolean isPaidToken(String raw) {
        String v = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
        if (v.isEmpty() || isOpenToken(v) || isFailedToken(v)) {
            return false;
        }
        return "paid".equals(v) || "succeeded".equals(v) || "success".equals(v)
                || "completed".equals(v) || "complete".equals(v) || "captured".equals(v);
    }

    private static boolean isOpenToken(String raw) {
        String v = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
        if (v.isEmpty()) {
            return false;
        }
        return v.contains("unpaid") || v.contains("incomplete") || v.contains("requires_action")
                || v.contains("pending") || v.contains("processing") || "created".equals(v)
                || "open".equals(v) || "requires_payment_method".equals(v);
    }

    private static boolean isFailedToken(String raw) {
        String v = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
        if (v.isEmpty() || isOpenToken(v)) {
            return false;
        }
        return v.contains("fail") || v.contains("cancel") || v.contains("expire")
                || v.contains("void") || v.contains("decline");
    }

    private Map<String, Object> postSessionJson(TazapayCredentials creds, String path, ObjectNode body,
                                               String sessionToken, boolean tokenCall) {
        String payinUi = creds != null && !creds.sandbox()
                ? "https://payinui.tazapay.com"
                : "https://payinui-sandbox.tazapay.com";
        return postSessionJson(creds, path, body, sessionToken, tokenCall, payinUi);
    }

    private Map<String, Object> postSessionJson(TazapayCredentials creds, String path, ObjectNode body,
                                               String sessionToken, boolean tokenCall, String origin) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
            String payinUi = origin != null && !origin.isBlank()
                    ? origin
                    : (creds.sandbox() ? "https://payinui-sandbox.tazapay.com" : "https://payinui.tazapay.com");
            headers.set(HttpHeaders.ORIGIN, payinUi);
            headers.set(HttpHeaders.REFERER, payinUi + "/");
            if (sessionToken != null && !sessionToken.isBlank()) {
                headers.set("x-session-token", sessionToken);
            }
            ResponseEntity<String> res = restTemplate.exchange(
                    creds.apiBase() + path,
                    HttpMethod.POST,
                    new HttpEntity<>(objectMapper.writeValueAsString(body), headers),
                    String.class);
            return tokenCall ? parseTokenSuccess(res.getBody()) : parseSuccess(res.getBody());
        } catch (HttpStatusCodeException e) {
            log.warn("Tazapay POST {} HTTP {}: {}", path, e.getStatusCode().value(), clip(e.getResponseBodyAsString()));
            return errFromBody(e.getResponseBodyAsString());
        } catch (Exception e) {
            return err("TAZAPAY_ERROR", "카드 결제 요청에 실패했습니다.");
        }
    }

    private Map<String, Object> parseTokenSuccess(String raw) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return err("TAZAPAY_EMPTY", "빈 응답");
        }
        try {
            JsonNode root = objectMapper.readTree(raw);
            JsonNode data = root.has("data") ? root.get("data") : root;
            String token = textDeep(data, "token", "card_token", "id");
            if (token.isBlank() && data != null && data.has("card")) {
                token = textDeep(data.get("card"), "token", "card_token");
            }
            if (token.isBlank()) {
                return err("TAZAPAY_TOKEN", "카드 토큰을 받지 못했습니다.");
            }
            out.put("ok", true);
            out.put("token", token);
            return out;
        } catch (Exception e) {
            return err("TAZAPAY_PARSE", "응답 파싱 실패");
        }
    }

    private Map<String, Object> errFromBody(String raw) {
        String message = "카드 결제가 거절되었습니다.";
        String code = "TAZAPAY_HTTP";
        try {
            if (raw != null && !raw.isBlank()) {
                JsonNode root = objectMapper.readTree(raw);
                JsonNode errors = root.get("errors");
                if (errors != null && errors.isArray() && errors.size() > 0) {
                    JsonNode first = errors.get(0);
                    String m = textDeep(first, "message", "error");
                    if (!m.isBlank()) {
                        message = clip(m);
                    }
                    String c = textDeep(first, "code", "error_code");
                    if (!c.isBlank()) {
                        code = c;
                    }
                } else {
                    String m = textDeep(root, "message", "error");
                    if (!m.isBlank()) {
                        message = clip(m);
                    }
                }
            }
        } catch (Exception ignored) {
            /* keep default */
        }
        return err(code, message);
    }

    private Map<String, Object> postJson(TazapayCredentials creds, String path, ObjectNode body) {
        try {
            HttpHeaders headers = authHeaders(creds);
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Idempotency-Key", idempotencyKey(path, body));
            ResponseEntity<String> res = restTemplate.exchange(
                    creds.apiBase() + path,
                    HttpMethod.POST,
                    new HttpEntity<>(objectMapper.writeValueAsString(body), headers),
                    String.class);
            return parseSuccess(res.getBody());
        } catch (HttpStatusCodeException e) {
            log.warn("Tazapay POST {} HTTP {}: {}", path, e.getStatusCode().value(), clip(e.getResponseBodyAsString()));
            return err("TAZAPAY_HTTP", clip(e.getResponseBodyAsString()));
        } catch (Exception e) {
            return err("TAZAPAY_ERROR", e.getMessage() != null ? e.getMessage() : "Tazapay 호출 실패");
        }
    }

    private Map<String, Object> getJson(TazapayCredentials creds, String path) {
        try {
            HttpHeaders headers = authHeaders(creds);
            ResponseEntity<String> res = restTemplate.exchange(
                    creds.apiBase() + path,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    String.class);
            return parseSuccess(res.getBody());
        } catch (HttpStatusCodeException e) {
            log.warn("Tazapay GET {} HTTP {}: {}", path, e.getStatusCode().value(), clip(e.getResponseBodyAsString()));
            return err("TAZAPAY_HTTP", clip(e.getResponseBodyAsString()));
        } catch (Exception e) {
            return err("TAZAPAY_ERROR", e.getMessage() != null ? e.getMessage() : "Tazapay 조회 실패");
        }
    }

    private Map<String, Object> parseSuccess(String raw) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return err("TAZAPAY_EMPTY", "빈 응답");
        }
        try {
            JsonNode root = objectMapper.readTree(raw);
            JsonNode data = root.has("data") ? root.get("data") : root;
            String clientToken = textDeep(data, "client_token", "clientToken", "token");
            String id = textDeep(data, "id", "payin_id", "payinId");
            String status = textDeep(data, "status", "payment_status");
            String redirect = extractRedirectUrl(data);

            out.put("ok", true);
            out.put("clientToken", clientToken);
            out.put("payinId", id);
            out.put("status", status);
            out.put("redirectUrl", redirect);
            out.put("raw", root);
            return out;
        } catch (Exception e) {
            return err("TAZAPAY_PARSE", "응답 파싱 실패");
        }
    }

    /** APM confirm 후 리다이렉트 URL — data / latest_payment_attempt_data / payment_attempts. */
    private static String extractRedirectUrl(JsonNode data) {
        if (data == null) {
            return "";
        }
        String direct = textDeep(data, "url", "redirect_url", "checkout_url", "payment_url");
        if (!direct.isBlank()) {
            return direct;
        }
        JsonNode attempt = data.get("latest_payment_attempt_data");
        if (attempt != null && !attempt.isNull()) {
            String fromAttempt = textDeep(attempt, "redirect_url", "url", "payment_url", "checkout_url");
            if (!fromAttempt.isBlank()) {
                return fromAttempt;
            }
            JsonNode next = attempt.get("next_action");
            if (next != null && !next.isNull()) {
                String n = textDeep(next, "redirect_url", "url");
                if (!n.isBlank()) {
                    return n;
                }
            }
            JsonNode pmd = attempt.get("payment_method_details");
            if (pmd != null && !pmd.isNull()) {
                String p = textDeep(pmd, "redirect_url", "url");
                if (!p.isBlank()) {
                    return p;
                }
            }
        }
        JsonNode attempts = data.get("payment_attempts");
        if (attempts != null && attempts.isArray()) {
            for (JsonNode a : attempts) {
                String u = textDeep(a, "redirect_url", "url", "payment_url");
                if (!u.isBlank()) {
                    return u;
                }
            }
        }
        return "";
    }

    private static HttpHeaders authHeaders(TazapayCredentials creds) {
        HttpHeaders h = new HttpHeaders();
        String token = creds.apiKey() + ":" + creds.apiSecret();
        String basic = Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
        h.set(HttpHeaders.AUTHORIZATION, "Basic " + basic);
        return h;
    }

    /**
     * Tazapay {@code amount} 는 통화와 무관하게 소수 2자리 정수이다.
     * JPY 100 → 10000, HKD 10.00 → 1000. BTC/ETH 만 소수 8자리.
     */
    public static long toMinorUnits(BigDecimal amount, String currency) {
        if (amount == null) {
            return 0L;
        }
        String cur = currency != null ? currency.trim().toUpperCase(Locale.ROOT) : "USD";
        int places = ("BTC".equals(cur) || "ETH".equals(cur)) ? 8 : 2;
        RoundingMode mode = places == 2 ? RoundingMode.DOWN : RoundingMode.HALF_UP;
        return amount.setScale(places, mode).movePointRight(places).longValue();
    }

    private static String idempotencyKey(String path, ObjectNode body) {
        String ref = "";
        if (body != null && body.has("reference_id") && !body.get("reference_id").isNull()) {
            ref = body.get("reference_id").asText("");
        }
        String seed = (path != null ? path : "") + "|" + ref + "|" + (body != null ? body.toString() : "");
        String key = Integer.toHexString(seed.hashCode()) + "-" + java.util.UUID.randomUUID();
        return key.length() > 255 ? key.substring(0, 255) : key;
    }

    private static String sanitizePersonName(String name) {
        if (name == null || name.isBlank()) {
            return "";
        }
        return name.trim().replaceAll("[^A-Za-z \\-'.]", "").trim();
    }

    private static String encPath(String id) {
        return id.replace(" ", "%20");
    }

    private static String textDeep(JsonNode n, String... keys) {
        if (n == null) {
            return "";
        }
        for (String k : keys) {
            if (k == null) {
                continue;
            }
            JsonNode v = n.get(k);
            if (v == null && n.has("attributes")) {
                v = n.get("attributes").get(k);
            }
            if (v != null && !v.isNull() && v.isValueNode()) {
                String s = v.asText("").trim();
                if (!s.isBlank()) {
                    return s;
                }
            }
        }
        return "";
    }

    private static Map<String, Object> err(String code, String message) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("ok", false);
        out.put("errorCode", code);
        out.put("message", message);
        return out;
    }

    private static String clip(String s) {
        if (s == null) {
            return "";
        }
        String t = s.trim();
        return t.length() > 300 ? t.substring(0, 300) + "…" : t;
    }
}