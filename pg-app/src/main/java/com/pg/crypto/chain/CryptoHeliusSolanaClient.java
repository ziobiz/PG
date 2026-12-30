package com.pg.crypto.chain;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;

/**
 * Helius Solana — SPL 입금 스캔·서명(Tx) 검증.
 * @see <a href="https://docs.helius.dev/">Helius docs</a>
 */
@Component
public class CryptoHeliusSolanaClient {

    private static final Logger log = LoggerFactory.getLogger(CryptoHeliusSolanaClient.class);
    private static final String API_BASE = "https://api.helius.xyz";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CryptoChainCredentialsService credentials;

    public CryptoHeliusSolanaClient(CryptoChainCredentialsService credentials) {
        this.credentials = credentials;
    }

    public boolean isConfigured() {
        return credentials.hasHeliusKey();
    }

    public Optional<CryptoOnChainTransfer> findTransferBySignature(String signature,
                                                                   String expectedTo,
                                                                   String expectedMint,
                                                                   int decimals) {
        String sig = nz(signature);
        if (sig.isEmpty() || !isConfigured()) {
            return Optional.empty();
        }
        try {
            String url = API_BASE + "/v0/transactions/?api-key=" + credentials.heliusApiKey().trim();
            String body = objectMapper.writeValueAsString(new String[]{sig});
            JsonNode arr = postJson(url, body);
            if (arr == null || !arr.isArray() || arr.isEmpty()) {
                return Optional.empty();
            }
            return parseTx(arr.get(0), expectedTo, expectedMint, decimals, sig);
        } catch (Exception e) {
            log.warn("Helius tx lookup failed sig={}: {}", sig, e.getMessage());
            return Optional.empty();
        }
    }

    public List<CryptoOnChainTransfer> findIncomingTransfers(String toAddress,
                                                             String mint,
                                                             int decimals,
                                                             Instant notBefore) {
        if (!isConfigured() || toAddress == null || toAddress.isBlank()) {
            return List.of();
        }
        try {
            String url = API_BASE + "/v0/addresses/" + toAddress.trim()
                    + "/transactions?api-key=" + credentials.heliusApiKey().trim()
                    + "&limit=50";
            JsonNode arr = getJson(url);
            if (arr == null || !arr.isArray()) {
                return List.of();
            }
            List<CryptoOnChainTransfer> out = new ArrayList<>();
            for (JsonNode tx : arr) {
                Optional<CryptoOnChainTransfer> row = parseTx(tx, toAddress, mint, decimals,
                        text(tx, "signature"));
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
            log.warn("Helius address scan failed: {}", e.getMessage());
            return List.of();
        }
    }

    public Map<String, Object> ping() {
        Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("apiKeyConfigured", isConfigured());
        out.put("apiKeySource", credentials.hqHeliusApiKeyRaw().isBlank()
                ? (isConfigured() ? "ENV" : "NONE")
                : "HQ");
        if (!isConfigured()) {
            out.put("success", false);
            out.put("message", "Helius API Key가 없습니다.");
            return out;
        }
        try {
            String url = API_BASE + "/v0/addresses/11111111111111111111111111111111/transactions"
                    + "?api-key=" + credentials.heliusApiKey().trim() + "&limit=1";
            JsonNode arr = getJson(url);
            boolean ok = arr != null && arr.isArray();
            out.put("success", ok);
            out.put("message", ok ? "Helius Solana API 연결 정상" : "Helius 응답 없음");
        } catch (Exception e) {
            out.put("success", false);
            out.put("message", "Helius 호출 실패: " + e.getMessage());
        }
        return out;
    }

    private Optional<CryptoOnChainTransfer> parseTx(JsonNode tx,
                                                    String expectedTo,
                                                    String expectedMint,
                                                    int decimals,
                                                    String signatureFallback) {
        if (tx == null || tx.isNull()) {
            return Optional.empty();
        }
        String sig = text(tx, "signature");
        if (sig.isEmpty()) {
            sig = signatureFallback != null ? signatureFallback : "";
        }
        JsonNode transfers = tx.get("tokenTransfers");
        if (transfers == null || !transfers.isArray()) {
            return Optional.empty();
        }
        String wantTo = nz(expectedTo);
        String wantMint = nz(expectedMint);
        for (JsonNode tr : transfers) {
            String to = text(tr, "toUserAccount");
            if (!wantTo.isEmpty() && !wantTo.equalsIgnoreCase(to)) {
                continue;
            }
            String mint = text(tr, "mint");
            if (!wantMint.isEmpty() && !wantMint.equalsIgnoreCase(mint)) {
                continue;
            }
            BigDecimal amt = null;
            if (tr.has("tokenAmount") && !tr.get("tokenAmount").isNull()) {
                amt = new BigDecimal(tr.get("tokenAmount").asText()).setScale(8, RoundingMode.HALF_UP);
            }
            if (amt == null || amt.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            long ts = tx.has("timestamp") ? tx.get("timestamp").asLong(0) : 0;
            Instant at = ts > 0 ? Instant.ofEpochSecond(ts) : Instant.now();
            String from = text(tr, "fromUserAccount");
            return Optional.of(new CryptoOnChainTransfer(
                    sig, to, from, mint, amt, at, 1));
        }
        return Optional.empty();
    }

    private JsonNode getJson(String url) throws Exception {
        ResponseEntity<String> resp = restTemplate.exchange(
                url, HttpMethod.GET, new HttpEntity<>(new HttpHeaders()), String.class);
        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            return null;
        }
        return objectMapper.readTree(resp.getBody());
    }

    private JsonNode postJson(String url, String jsonBody) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> resp = restTemplate.exchange(
                url, HttpMethod.POST, new HttpEntity<>(jsonBody, headers), String.class);
        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            return null;
        }
        return objectMapper.readTree(resp.getBody());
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