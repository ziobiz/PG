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
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * NearBlocks v3 — NEAR NEP-141 FT 입금 감시.
 * @see <a href="https://api.nearblocks.io/v3">NearBlocks API v3</a>
 */
@Component
public class CryptoNearBlocksClient {

    private static final Logger log = LoggerFactory.getLogger(CryptoNearBlocksClient.class);
    private static final String API_BASE = "https://api.nearblocks.io/v3";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CryptoChainCredentialsService credentials;

    public CryptoNearBlocksClient(CryptoChainCredentialsService credentials) {
        this.credentials = credentials;
    }

    public boolean isConfigured() {
        return credentials.hasNearBlocksKey();
    }

    public Optional<CryptoOnChainTransfer> findTransferByTxHash(String txnHash,
                                                                String expectedTo,
                                                                String expectedFtContract,
                                                                int decimals) {
        String hash = nz(txnHash);
        if (hash.isEmpty() || !isConfigured()) {
            return Optional.empty();
        }
        try {
            JsonNode root = getJson(API_BASE + "/txns/" + encodePath(hash));
            JsonNode data = unwrapDataObject(root);
            if (data != null) {
                Optional<CryptoOnChainTransfer> fromTxn = parseFtFromTxnDetail(data, expectedTo, expectedFtContract,
                        decimals, hash);
                if (fromTxn.isPresent()) {
                    return fromTxn;
                }
            }
            return Optional.empty();
        } catch (Exception e) {
            log.warn("NearBlocks tx lookup failed hash={}: {}", hash, e.getMessage());
            return Optional.empty();
        }
    }

    public List<CryptoOnChainTransfer> findIncomingTransfers(String toAccount,
                                                             String ftContract,
                                                             int decimals,
                                                             Instant notBefore) {
        if (!isConfigured() || nz(toAccount).isEmpty()) {
            return List.of();
        }
        try {
            UriComponentsBuilder b = UriComponentsBuilder
                    .fromHttpUrl(API_BASE + "/accounts/" + encodePath(toAccount.trim()) + "/ft-txns")
                    .queryParam("per_page", 50)
                    .queryParam("order", "desc");
            if (ftContract != null && !ftContract.isBlank()) {
                b.queryParam("contract", ftContract.trim());
            }
            JsonNode root = getJson(b.toUriString());
            JsonNode txns = unwrapDataArray(root);
            if (txns == null || !txns.isArray()) {
                return List.of();
            }
            List<CryptoOnChainTransfer> out = new ArrayList<>();
            for (JsonNode t : txns) {
                Optional<CryptoOnChainTransfer> row = parseFtFromTxn(t, toAccount, ftContract, decimals, null);
                if (row.isEmpty()) {
                    continue;
                }
                CryptoOnChainTransfer tr = row.get();
                if (notBefore != null && tr.observedAt().isBefore(notBefore)) {
                    continue;
                }
                out.add(tr);
            }
            return out;
        } catch (Exception e) {
            log.warn("NearBlocks ft-txns failed: {}", e.getMessage());
            return List.of();
        }
    }

    public Map<String, Object> ping() {
        Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("apiKeyConfigured", isConfigured());
        out.put("apiKeySource", credentials.hqNearBlocksApiKeyRaw().isBlank()
                ? (isConfigured() ? "ENV" : "NONE")
                : "HQ");
        if (!isConfigured()) {
            out.put("success", false);
            out.put("message", "NearBlocks API Key가 없습니다.");
            return out;
        }
        try {
            JsonNode root = getJson(API_BASE + "/accounts/wrap.near");
            JsonNode data = unwrapDataObject(root);
            boolean ok = data != null && !text(data, "account_id").isEmpty();
            out.put("success", ok);
            out.put("httpStatus", ok ? 200 : null);
            out.put("message", ok ? "NearBlocks NEAR Mainnet 연결 정상" : "NearBlocks 응답 형식을 인식하지 못했습니다.");
        } catch (Exception e) {
            out.put("success", false);
            out.put("message", "NearBlocks 호출 실패: " + e.getMessage());
        }
        return out;
    }

    /** v3 /txns/{hash} — ft_transfer 액션에서 입금 추출 */
    private Optional<CryptoOnChainTransfer> parseFtFromTxnDetail(JsonNode data,
                                                                 String expectedTo,
                                                                 String expectedFtContract,
                                                                 int decimals,
                                                                 String hash) {
        if (data == null || data.isNull()) {
            return Optional.empty();
        }
        String ftContractOnTxn = text(data, "receiver_account_id");
        JsonNode actions = data.get("actions");
        if (actions == null || !actions.isArray()) {
            return Optional.empty();
        }
        long blockTs = parseBlockTimestamp(data);
        for (JsonNode action : actions) {
            if (!"FUNCTION_CALL".equalsIgnoreCase(text(action, "action"))) {
                continue;
            }
            if (!"ft_transfer".equalsIgnoreCase(text(action, "method"))) {
                continue;
            }
            JsonNode args = action.get("args");
            if (args == null) {
                continue;
            }
            JsonNode argsJson = args.get("args_json");
            if (argsJson == null || argsJson.isNull()) {
                continue;
            }
            String receiver = text(argsJson, "receiver_id");
            String amountRaw = text(argsJson, "amount");
            if (receiver.isEmpty() || amountRaw.isEmpty()) {
                continue;
            }
            String wantTo = nz(expectedTo);
            if (!wantTo.isEmpty() && !receiver.equalsIgnoreCase(wantTo)) {
                continue;
            }
            String ft = !ftContractOnTxn.isEmpty() ? ftContractOnTxn : text(action, "receiver_account_id");
            if (!ftContractMatches(expectedFtContract, ft)) {
                continue;
            }
            int dec = decimals > 0 ? decimals : 6;
            BigDecimal amt = decodeAmount(amountRaw, dec);
            if (amt == null || amt.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            String from = text(data, "signer_account_id");
            Instant at = blockTs > 0 ? Instant.ofEpochMilli(blockTs / 1_000_000) : Instant.now();
            String txHash = !text(data, "transaction_hash").isEmpty() ? text(data, "transaction_hash") : hash;
            return Optional.of(new CryptoOnChainTransfer(txHash, receiver, from, ft, amt, at, 1));
        }
        return Optional.empty();
    }

    private Optional<CryptoOnChainTransfer> parseFtFromTxn(JsonNode t,
                                                           String expectedTo,
                                                           String expectedFtContract,
                                                           int decimals,
                                                           String hashFallback) {
        if (t == null || t.isNull()) {
            return Optional.empty();
        }
        String hash = text(t, "transaction_hash");
        if (hash.isEmpty()) {
            hash = text(t, "txn_hash");
        }
        if (hash.isEmpty() && hashFallback != null) {
            hash = hashFallback;
        }
        String receiver = text(t, "affected_account_id");
        if (receiver.isEmpty()) {
            receiver = text(t, "receiver_account_id");
        }
        String wantTo = nz(expectedTo);
        if (!wantTo.isEmpty() && !receiver.equalsIgnoreCase(wantTo)) {
            return Optional.empty();
        }
        String ft = text(t, "contract_account_id");
        if (ft.isEmpty()) {
            ft = text(t, "ft_contract");
        }
        if (ft.isEmpty() && t.has("meta")) {
            ft = text(t.get("meta"), "contract");
        }
        if (!ftContractMatches(expectedFtContract, ft)) {
            return Optional.empty();
        }
        String delta = text(t, "delta_amount");
        if (delta.isEmpty()) {
            delta = text(t, "amount");
        }
        if (delta.startsWith("-")) {
            return Optional.empty();
        }
        int dec = decimals;
        if (t.has("meta") && t.get("meta").has("decimals")) {
            dec = t.get("meta").get("decimals").asInt(decimals);
        }
        BigDecimal amt = decodeAmount(delta, dec);
        if (amt == null || amt.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }
        String from = text(t, "involved_account_id");
        if (from.isEmpty()) {
            from = text(t, "predecessor_account_id");
        }
        if (from.isEmpty()) {
            from = text(t, "sender_account_id");
        }
        Instant at = instantFromNearTimestamp(text(t, "block_timestamp"));
        if (at == null && t.has("block")) {
            at = instantFromNearTimestamp(text(t.get("block"), "block_timestamp"));
        }
        if (at == null) {
            at = Instant.now();
        }
        return Optional.of(new CryptoOnChainTransfer(hash, receiver, from, ft, amt, at, 1));
    }

    private static boolean ftContractMatches(String expectedFtContract, String actual) {
        if (nz(expectedFtContract).isEmpty()) {
            return true;
        }
        if (nz(actual).isEmpty()) {
            return false;
        }
        return expectedFtContract.trim().equalsIgnoreCase(actual.trim());
    }

    private static long parseBlockTimestamp(JsonNode data) {
        String ts = text(data, "block_timestamp");
        if (ts.isEmpty() && data.has("block")) {
            ts = text(data.get("block"), "block_timestamp");
        }
        if (ts.isEmpty()) {
            return 0;
        }
        try {
            return Long.parseLong(ts);
        } catch (Exception e) {
            return 0;
        }
    }

    private static Instant instantFromNearTimestamp(String ts) {
        if (ts == null || ts.isBlank()) {
            return null;
        }
        try {
            long nsOrMs = Long.parseLong(ts.trim());
            if (nsOrMs > 1_000_000_000_000_000L) {
                return Instant.ofEpochMilli(nsOrMs / 1_000_000);
            }
            if (nsOrMs > 1_000_000_000_000L) {
                return Instant.ofEpochMilli(nsOrMs);
            }
            return Instant.ofEpochSecond(nsOrMs);
        } catch (Exception e) {
            return null;
        }
    }

    private static JsonNode unwrapDataObject(JsonNode root) {
        if (root == null) {
            return null;
        }
        if (root.has("data") && root.get("data").isObject()) {
            return root.get("data");
        }
        if (root.has("account_id")) {
            return root;
        }
        return null;
    }

    private static JsonNode unwrapDataArray(JsonNode root) {
        if (root == null) {
            return null;
        }
        if (root.has("data") && root.get("data").isArray()) {
            return root.get("data");
        }
        if (root.has("txns") && root.get("txns").isArray()) {
            return root.get("txns");
        }
        return null;
    }

    private static BigDecimal decodeAmount(String raw, int decimals) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            BigDecimal v = new BigDecimal(raw.trim().replace(",", ""));
            if (raw.contains(".") || v.scale() > 0) {
                return v.abs().setScale(8, RoundingMode.HALF_UP);
            }
            return v.movePointLeft(Math.max(0, decimals)).setScale(8, RoundingMode.HALF_UP);
        } catch (Exception e) {
            return null;
        }
    }

    private JsonNode getJson(String url) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(credentials.nearBlocksApiKey().trim());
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