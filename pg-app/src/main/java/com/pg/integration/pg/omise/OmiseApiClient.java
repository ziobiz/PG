package com.pg.integration.pg.omise;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pg.util.PgOutboundMerchantPrivacy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Omise REST — Charges (secret). 토큰은 브라우저 Omise.js → vault.
 * 가맹 상호·MID·주문설명은 전달하지 않는다.
 */
@Component
public class OmiseApiClient {

    private static final Logger log = LoggerFactory.getLogger(OmiseApiClient.class);

    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    public OmiseApiClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(15_000);
        f.setReadTimeout(45_000);
        this.restTemplate = new RestTemplate(f);
    }

    /**
     * @param tokenId     Omise.js 토큰 {@code tokn_…}
     * @param amountMinor satang 등
     * @param currency    {@code thb}
     * @param returnUri   3DS 복귀 URL
     * @param icopayRef   ICOPAY 불투명 주문 ref → metadata only
     */
    public Map<String, Object> createCharge(OmiseCredentials creds,
                                            String tokenId,
                                            long amountMinor,
                                            String currency,
                                            String returnUri,
                                            String icopayRef) {
        if (creds == null || !creds.isApiUsable()) {
            return err("OMISE_CREDENTIALS", "Omise secret key가 없습니다.");
        }
        if (tokenId == null || tokenId.isBlank()) {
            return err("OMISE_TOKEN", "카드 토큰이 없습니다.");
        }
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("amount", String.valueOf(amountMinor));
        form.add("currency", currency != null ? currency.trim().toLowerCase() : "thb");
        form.add("card", tokenId.trim());
        form.add("capture", "true");
        form.add("description", PgOutboundMerchantPrivacy.SAFE_PG_DESCRIPTION);
        if (returnUri != null && !returnUri.isBlank()) {
            form.add("return_uri", returnUri.trim());
        }
        String ref = icopayRef != null ? icopayRef.trim() : "";
        if (!ref.isBlank()) {
            form.add("metadata[icopay_ref]", ref);
        }
        return exchangeForm(creds, HttpMethod.POST, "/charges", form);
    }

    public Map<String, Object> getCharge(OmiseCredentials creds, String chargeId) {
        if (creds == null || !creds.isApiUsable() || chargeId == null || chargeId.isBlank()) {
            return err("OMISE_CREDENTIALS", "chargeId가 필요합니다.");
        }
        return exchangeForm(creds, HttpMethod.GET, "/charges/" + chargeId.trim(), null);
    }

    private Map<String, Object> exchangeForm(OmiseCredentials creds, HttpMethod method,
                                            String path, MultiValueMap<String, String> form) {
        String url = join(creds.apiBase(), path);
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        String basic = Base64.getEncoder().encodeToString(
                (creds.secretKey() + ":").getBytes(StandardCharsets.UTF_8));
        headers.set(HttpHeaders.AUTHORIZATION, "Basic " + basic);
        try {
            HttpEntity<?> entity;
            if (form != null && method == HttpMethod.POST) {
                headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
                entity = new HttpEntity<>(form, headers);
            } else {
                entity = new HttpEntity<>(headers);
            }
            ResponseEntity<String> resp = restTemplate.exchange(url, method, entity, String.class);
            return okMap(resp.getStatusCode().value(), resp.getBody());
        } catch (HttpStatusCodeException e) {
            log.warn("OMISE {} {} → {}", method, path, e.getStatusCode().value());
            Map<String, Object> m = okMap(e.getStatusCode().value(), e.getResponseBodyAsString());
            m.put("ok", false);
            return m;
        } catch (Exception e) {
            log.warn("OMISE {} {} failed: {}", method, path, e.getMessage());
            return err("OMISE_HTTP", e.getMessage() != null ? e.getMessage() : "request failed");
        }
    }

    private Map<String, Object> okMap(int status, String raw) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("httpStatus", status);
        out.put("raw", raw != null ? raw : "");
        boolean ok = status >= 200 && status < 300;
        out.put("ok", ok);
        if (raw != null && !raw.isBlank()) {
            try {
                JsonNode n = objectMapper.readTree(raw);
                out.put("json", n);
                if (n.has("id")) {
                    out.put("id", n.get("id").asText(""));
                }
                if (n.has("status")) {
                    out.put("status", n.get("status").asText(""));
                }
                if (n.has("authorize_uri") && !n.get("authorize_uri").isNull()) {
                    out.put("authorizeUri", n.get("authorize_uri").asText(""));
                }
                if (n.has("paid")) {
                    out.put("paid", n.get("paid").asBoolean(false));
                }
                if (n.has("failure_code") && !n.get("failure_code").isNull()) {
                    out.put("errorCode", n.get("failure_code").asText(""));
                    out.put("ok", false);
                }
                if (n.has("failure_message") && !n.get("failure_message").isNull()) {
                    out.put("message", n.get("failure_message").asText(""));
                }
                if (n.has("code") && !n.get("code").isNull() && !ok) {
                    out.put("errorCode", n.get("code").asText(""));
                }
                if (n.has("message") && !n.get("message").isNull() && !ok) {
                    out.put("message", n.get("message").asText(""));
                }
            } catch (Exception ignored) {
                /* keep raw */
            }
        }
        return out;
    }

    private static Map<String, Object> err(String code, String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ok", false);
        m.put("errorCode", code);
        m.put("message", message);
        m.put("httpStatus", 0);
        return m;
    }

    private static String join(String base, String path) {
        String b = base != null ? base.replaceAll("/+$", "") : "";
        String p = path != null ? path : "";
        if (!p.startsWith("/")) {
            p = "/" + p;
        }
        return b + p;
    }
}
