package com.pg.crypto.chain;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * TonAPI v2 — TON Jetton(USDT 등) 입금 감시.
 */
@Component
public class CryptoTonApiClient {

    private static final Logger log = LoggerFactory.getLogger(CryptoTonApiClient.class);
    private static final String API_BASE = "https://tonapi.io";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CryptoChainCredentialsService credentials;

    public CryptoTonApiClient(CryptoChainCredentialsService credentials) {
        this.credentials = credentials;
    }

    public boolean isConfigured() {
        return credentials.hasTonApiKey();
    }

    public Optional<CryptoOnChainTransfer> findTransferByTxHash(String txHashOrEventId,
                                                                String expectedTo,
                                                                String expectedJettonMaster,
                                                                int decimals) {
        String id = nz(txHashOrEventId);
        if (id.isEmpty() || !isConfigured()) {
            return Optional.empty();
        }
        try {
            String url = API_BASE + "/v2/events/" + encodePath(id);
            JsonNode ev = getJson(url);
            if (ev == null) {
                url = API_BASE + "/v2/blockchain/transactions/" + encodePath(id) + "/events";
                JsonNode arr = getJson(url);
                if (arr != null && arr.isArray() && !arr.isEmpty()) {
                    ev = arr.get(0);
                }
            }
            return parseEvent(ev, expectedTo, expectedJettonMaster, decimals, id);
        } catch (Exception e) {
            log.warn("TonAPI tx lookup failed id={}: {}", id, e.getMessage());
            return Optional.empty();
        }
    }

    public List<CryptoOnChainTransfer> findIncomingTransfers(String toAddress,
                                                             String jettonMaster,
                                                             int decimals,
                                                             Instant notBefore) {
        if (!isConfigured() || nz(toAddress).isEmpty()) {
            return List.of();
        }
        try {
            String url = UriComponentsBuilder
                    .fromHttpUrl(API_BASE + "/v2/accounts/" + encodePath(toAddress.trim()) + "/events")
                    .queryParam("limit", 50)
                    .toUriString();
            JsonNode root = getJson(url);
            if (root == null) {
                return List.of();
            }
            JsonNode events = root.has("events") ? root.get("events") : (root.isArray() ? root : null);
            if (events == null || !events.isArray()) {
                return List.of();
            }
            List<CryptoOnChainTransfer> out = new ArrayList<>();
            for (JsonNode ev : events) {
                Optional<CryptoOnChainTransfer> row = parseEvent(ev, toAddress, jettonMaster, decimals, null);
                if (row.isEmpty()) {
                    continue;
                }
                CryptoOnChainTransfer t = row.get();
                if (notBefore != null && t.observedAt().isBefore(notBefore)) {
                    continue;
                }
                out.add(t);
            }
            return out;
        } catch (Exception e) {
            log.warn("TonAPI account events failed: {}", e.getMessage());
            return List.of();
        }
    }

    public Map<String, Object> ping() {
        Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("apiKeyConfigured", isConfigured());
        out.put("apiKeySource", credentials.hqTonApiKeyRaw().isBlank()
                ? (isConfigured() ? "ENV" : "NONE")
                : "HQ");
        if (!isConfigured()) {
            out.put("success", false);
            out.put("message", "TonAPI Bearer 키가 없습니다.");
            return out;
        }
        try {
            JsonNode head = getJson(API_BASE + "/v2/blockchain/masterchain-head");
            boolean ok = head != null && (head.has("seqno") || head.has("workchain"));
            out.put("success", ok);
            out.put("message", ok ? "TonAPI TON Mainnet 연결 정상" : "TonAPI 응답 없음");
        } catch (Exception e) {
            out.put("success", false);
            out.put("message", "TonAPI 호출 실패: " + e.getMessage());
        }
        return out;
    }

    private Optional<CryptoOnChainTransfer> parseEvent(JsonNode ev,
                                                       String expectedTo,
                                                       String expectedJettonMaster,
                                                       int decimals,
                                                       String hashFallback) {
        if (ev == null || ev.isNull()) {
            return Optional.empty();
        }
        long ts = ev.has("timestamp") ? ev.get("timestamp").asLong(0) : 0;
        Instant at = ts > 0 ? Instant.ofEpochSecond(ts) : Instant.now();
        String eventId = text(ev, "event_id");
        if (eventId.isEmpty()) {
            eventId = hashFallback != null ? hashFallback : "";
        }
        JsonNode actions = ev.get("actions");
        if (actions == null || !actions.isArray()) {
            return Optional.empty();
        }
        String wantTo = nz(expectedTo);
        String wantJetton = nz(expectedJettonMaster);
        for (JsonNode action : actions) {
            String type = text(action, "type");
            if (!type.toLowerCase(Locale.ROOT).contains("jetton")) {
                continue;
            }
            JsonNode jt = action.has("JettonTransfer") ? action.get("JettonTransfer")
                    : (action.has("jetton_transfer") ? action.get("jetton_transfer") : action);
            if (jt == null || jt.isNull()) {
                continue;
            }
            String recipient = recipientAddress(jt);
            if (!wantTo.isEmpty() && !sameTonAddress(wantTo, recipient)) {
                continue;
            }
            String jettonAddr = jettonMasterAddress(jt);
            if (!wantJetton.isEmpty() && !sameTonAddress(wantJetton, jettonAddr)) {
                continue;
            }
            String amountRaw = text(jt, "amount");
            if (amountRaw.isEmpty() && jt.has("amount")) {
                amountRaw = jt.get("amount").asText("");
            }
            BigDecimal amt = decodeAmount(amountRaw, decimals);
            if (amt == null || amt.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            String from = senderAddress(jt);
            return Optional.of(new CryptoOnChainTransfer(
                    eventId, recipient, from, jettonAddr, amt, at, 1));
        }
        return Optional.empty();
    }

    private static String recipientAddress(JsonNode jt) {
        if (jt.has("recipient") && jt.get("recipient").has("address")) {
            return jt.get("recipient").get("address").asText("");
        }
        return text(jt, "recipient");
    }

    private static String senderAddress(JsonNode jt) {
        if (jt.has("sender") && jt.get("sender").has("address")) {
            return jt.get("sender").get("address").asText("");
        }
        return text(jt, "sender");
    }

    private static String jettonMasterAddress(JsonNode jt) {
        if (jt.has("jetton") && jt.get("jetton").has("address")) {
            return jt.get("jetton").get("address").asText("");
        }
        return text(jt, "jetton");
    }

    private static boolean sameTonAddress(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        String x = a.trim();
        String y = b.trim();
        if (x.isEmpty() || y.isEmpty()) {
            return false;
        }
        return x.equalsIgnoreCase(y);
    }

    private static BigDecimal decodeAmount(String raw, int decimals) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            BigInteger bi = new BigInteger(raw.trim());
            return new BigDecimal(bi).movePointLeft(Math.max(0, decimals)).setScale(8, RoundingMode.HALF_UP);
        } catch (Exception e) {
            return null;
        }
    }

    private JsonNode getJson(String url) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(credentials.tonApiKey().trim());
        ResponseEntity<String> resp = restTemplate.exchange(
                url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            return null;
        }
        return objectMapper.readTree(resp.getBody());
    }

    private static String encodePath(String segment) {
        return segment.replace(" ", "%20");
    }

    private static String text(JsonNode n, String field) {
        if (n == null || !n.has(field) || n.get(field).isNull()) {
            return "";
        }
        return n.get(field).asText("");
    }

    private static String nz(String s) {
        return s == null ? "" : s.trim();
    }
}