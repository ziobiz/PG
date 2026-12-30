package com.pg.crypto.chain;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pg.crypto.CryptoCheckoutService;
import com.pg.entity.CryptoDepositTxn;
import com.pg.repository.CryptoDepositTxnRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Alchemy·Helius 웹훅으로 입금 이벤트를 받아 확정(폴링 스케줄러와 병행).
 */
@Service
public class CryptoChainWebhookIngressService {

    private static final Logger log = LoggerFactory.getLogger(CryptoChainWebhookIngressService.class);

    private final ObjectMapper objectMapper;
    private final CryptoChainCredentialsService credentials;
    private final CryptoChainVerifyService chainVerifyService;
    private final CryptoDepositTxnRepository depositTxnRepository;
    private final CryptoCheckoutService checkoutService;

    public CryptoChainWebhookIngressService(ObjectMapper objectMapper,
                                              CryptoChainCredentialsService credentials,
                                              CryptoChainVerifyService chainVerifyService,
                                              CryptoDepositTxnRepository depositTxnRepository,
                                              CryptoCheckoutService checkoutService) {
        this.objectMapper = objectMapper;
        this.credentials = credentials;
        this.chainVerifyService = chainVerifyService;
        this.depositTxnRepository = depositTxnRepository;
        this.checkoutService = checkoutService;
    }

    public boolean isFastWebhookEnabled() {
        return credentials.isWebhookFastEnabled() && chainVerifyService.isEnabled();
    }

    public boolean verifyAlchemySignature(byte[] rawBody, String signatureHeader) {
        if (!isFastWebhookEnabled()) {
            return false;
        }
        String key = credentials.alchemyWebhookSigningKey();
        if (key == null || key.isBlank() || signatureHeader == null || signatureHeader.isBlank()) {
            return false;
        }
        if (rawBody == null || rawBody.length == 0) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.trim().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(rawBody);
            String expected = HexFormat.of().formatHex(digest);
            return constantTimeEquals(expected, signatureHeader.trim().toLowerCase(Locale.ROOT));
        } catch (Exception e) {
            log.warn("Alchemy signature verify error: {}", e.getMessage());
            return false;
        }
    }

    public boolean verifyHeliusAuth(String authorizationHeader) {
        if (!isFastWebhookEnabled()) {
            return false;
        }
        String secret = credentials.heliusWebhookAuthSecret();
        if (secret == null || secret.isBlank()) {
            return true;
        }
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            return false;
        }
        String expected = secret.trim();
        String got = authorizationHeader.trim();
        if (got.regionMatches(true, 0, "Bearer ", 0, 7)) {
            got = got.substring(7).trim();
        }
        return constantTimeEquals(expected, got);
    }

    public int handleAlchemyPayload(byte[] rawBody) {
        if (!isFastWebhookEnabled() || rawBody == null || rawBody.length == 0) {
            return 0;
        }
        try {
            JsonNode root = objectMapper.readTree(rawBody);
            JsonNode event = root.path("event");
            String networkRaw = text(event, "network");
            if (networkRaw.isEmpty()) {
                networkRaw = text(root, "network");
            }
            Optional<String> netOpt = CryptoAlchemyWebhookNetworks.toIcopayNetwork(networkRaw);
            if (netOpt.isEmpty()) {
                log.debug("alchemy webhook: unknown network {}", networkRaw);
                return 0;
            }
            String icopayNet = netOpt.get();
            JsonNode activity = event.path("activity");
            if (!activity.isArray()) {
                activity = root.path("activity");
            }
            if (!activity.isArray()) {
                return 0;
            }
            int confirmed = 0;
            for (JsonNode item : activity) {
                String to = text(item, "toAddress");
                if (to.isEmpty()) {
                    to = text(item, "to");
                }
                String hash = text(item, "hash");
                if (hash.isEmpty()) {
                    hash = text(item.path("log"), "transactionHash");
                }
                if (to.isBlank() || hash.isBlank()) {
                    continue;
                }
                confirmed += tryConfirmCustody(to, icopayNet, hash);
            }
            return confirmed;
        } catch (Exception e) {
            log.warn("alchemy webhook parse error: {}", e.getMessage());
            return 0;
        }
    }

    public int handleHeliusPayload(byte[] rawBody) {
        if (!isFastWebhookEnabled() || rawBody == null || rawBody.length == 0) {
            return 0;
        }
        try {
            JsonNode root = objectMapper.readTree(rawBody);
            List<JsonNode> txs = new ArrayList<>();
            if (root.isArray()) {
                root.forEach(txs::add);
            } else {
                txs.add(root);
            }
            int confirmed = 0;
            for (JsonNode tx : txs) {
                String sig = text(tx, "signature");
                if (sig.isEmpty() && tx.path("transaction").isObject()) {
                    JsonNode sigs = tx.path("transaction").path("signatures");
                    if (sigs.isArray() && sigs.size() > 0) {
                        sig = sigs.get(0).asText("");
                    }
                }
                if (sig.isBlank()) {
                    continue;
                }
                JsonNode accountData = tx.path("accountData");
                if (accountData.isArray()) {
                    for (JsonNode acc : accountData) {
                        String account = text(acc, "account");
                        if (!account.isBlank()) {
                            confirmed += tryConfirmCustody(account, "SOL", sig);
                        }
                    }
                } else {
                    confirmed += tryConfirmOpenOnNetwork("SOL", sig);
                }
            }
            return confirmed;
        } catch (Exception e) {
            log.warn("helius webhook parse error: {}", e.getMessage());
            return 0;
        }
    }

    private int tryConfirmCustody(String custodyAddress, String networkCode, String txHash) {
        if (custodyAddress == null || custodyAddress.isBlank() || txHash == null || txHash.isBlank()) {
            return 0;
        }
        List<CryptoDepositTxn> open = depositTxnRepository.findOpenByCustodyAddress(
                custodyAddress.trim(),
                List.of(CryptoDepositTxn.ST_PENDING, CryptoDepositTxn.ST_AWAITING),
                LocalDateTime.now());
        if (open.isEmpty()) {
            return 0;
        }
        int n = 0;
        for (CryptoDepositTxn txn : open) {
            if (networkCode != null && txn.getNetworkCode() != null
                    && !networkCode.equalsIgnoreCase(txn.getNetworkCode().trim())) {
                continue;
            }
            n += tryConfirmTxn(txn, txHash);
        }
        return n;
    }

    private int tryConfirmOpenOnNetwork(String networkCode, String txHash) {
        List<CryptoDepositTxn> open = depositTxnRepository.findOpenByNetworkCode(
                networkCode,
                List.of(CryptoDepositTxn.ST_PENDING, CryptoDepositTxn.ST_AWAITING),
                LocalDateTime.now());
        int n = 0;
        for (CryptoDepositTxn txn : open) {
            n += tryConfirmTxn(txn, txHash);
        }
        return n;
    }

    private int tryConfirmTxn(CryptoDepositTxn txn, String txHash) {
        if (depositTxnRepository.findFirstByDepositTxHashIgnoreCase(txHash.trim())
                .filter(other -> !other.getId().equals(txn.getId()))
                .isPresent()) {
            return 0;
        }
        CryptoChainVerifyOutcome outcome = chainVerifyService.verifyByTxHash(txn, txHash.trim());
        if (!outcome.matched() || outcome.transfer() == null) {
            return 0;
        }
        String confirmedHash = outcome.transfer().txHash();
        if (confirmedHash == null || confirmedHash.isBlank()) {
            confirmedHash = txHash.trim();
        }
        try {
            checkoutService.confirmDeposit(txn.getId(), confirmedHash);
            log.info("crypto webhook: confirmed depositId={} orderNo={} hash={}",
                    txn.getId(), txn.getOrderNo(), confirmedHash);
            return 1;
        } catch (Exception e) {
            log.warn("crypto webhook confirm failed depositId={}: {}", txn.getId(), e.getMessage());
            return 0;
        }
    }

    private static String text(JsonNode node, String field) {
        if (node == null || field == null) {
            return "";
        }
        JsonNode v = node.get(field);
        return v != null && !v.isNull() ? v.asText("").trim() : "";
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        byte[] x = a.getBytes(StandardCharsets.UTF_8);
        byte[] y = b.getBytes(StandardCharsets.UTF_8);
        if (x.length != y.length) {
            return false;
        }
        int diff = 0;
        for (int i = 0; i < x.length; i++) {
            diff |= x[i] ^ y[i];
        }
        return diff == 0;
    }
}