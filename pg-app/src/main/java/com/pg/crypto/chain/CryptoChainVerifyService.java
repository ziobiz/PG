package com.pg.crypto.chain;

import com.pg.entity.CryptoDepositTxn;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * 수탁 주소 온체인 입금 검증.
 * 구매자 지갑 종류와 무관 — ICOPAY가 체인(RPC/인덱서)을 조회한다.
 */
@Service
public class CryptoChainVerifyService {

    private final CryptoTokenMetaService tokenMetaService;
    private final CryptoEvmJsonRpcClient evmClient;
    private final CryptoTronGridClient tronClient;
    private final CryptoHeliusSolanaClient heliusClient;
    private final CryptoTonApiClient tonApiClient;
    private final CryptoNearBlocksClient nearBlocksClient;

    @Value("${pg.crypto.chain.amount-tolerance-abs:0.05}")
    private BigDecimal amountToleranceAbs;

    @Value("${pg.crypto.chain.amount-tolerance-pct:0.002}")
    private BigDecimal amountTolerancePct;

    @Value("${pg.crypto.chain.min-confirmations:1}")
    private long minConfirmations;

    private final CryptoChainCredentialsService credentials;

    public CryptoChainVerifyService(CryptoTokenMetaService tokenMetaService,
                                    CryptoEvmJsonRpcClient evmClient,
                                    CryptoTronGridClient tronClient,
                                    CryptoHeliusSolanaClient heliusClient,
                                    CryptoTonApiClient tonApiClient,
                                    CryptoNearBlocksClient nearBlocksClient,
                                    CryptoChainCredentialsService credentials) {
        this.tokenMetaService = tokenMetaService;
        this.evmClient = evmClient;
        this.tronClient = tronClient;
        this.heliusClient = heliusClient;
        this.tonApiClient = tonApiClient;
        this.nearBlocksClient = nearBlocksClient;
        this.credentials = credentials;
    }

    public boolean isEnabled() {
        return credentials.isWatchEnabled();
    }

    /** Tx 해시로 검증. */
    public CryptoChainVerifyOutcome verifyByTxHash(CryptoDepositTxn txn, String txHash) {
        if (!isEnabled()) {
            return CryptoChainVerifyOutcome.fail("CHAIN_WATCH_DISABLED", "온체인 입금 감시가 비활성입니다.");
        }
        if (txHash == null || txHash.isBlank()) {
            return CryptoChainVerifyOutcome.fail("TX_HASH_REQUIRED", "Tx 해시가 필요합니다.");
        }
        String hash = txHash.trim();
        if (hash.toUpperCase(Locale.ROOT).startsWith("BUYER_ACK")) {
            return CryptoChainVerifyOutcome.fail("INVALID_TX_HASH", "구매자 확인만으로는 확정할 수 없습니다.");
        }
        Optional<CryptoTokenMeta> metaOpt = tokenMetaService.resolve(txn.getAssetCode(), txn.getNetworkCode());
        if (metaOpt.isEmpty()) {
            return CryptoChainVerifyOutcome.fail("NETWORK_UNSUPPORTED",
                    "이 네트워크는 아직 자동 입금확인을 지원하지 않습니다. 관리자 확인이 필요합니다.");
        }
        CryptoTokenMeta meta = metaOpt.get();
        Optional<CryptoChainVerifyOutcome> gate = autoWatchGate(meta);
        if (gate.isPresent()) {
            return gate.get();
        }
        Optional<CryptoOnChainTransfer> found = findByTxHash(meta, hash, txn.getCustodyAddress());
        if (found.isEmpty()) {
            return CryptoChainVerifyOutcome.fail("TX_NOT_FOUND",
                    "체인에서 해당 Tx의 입금을 찾지 못했습니다. 해시·네트워크를 확인해 주세요.");
        }
        return matchAmountAndConfirmations(txn, found.get());
    }

    /** Tx 없이 수탁 주소 최근 입금 스캔 후 금액 매칭. */
    public CryptoChainVerifyOutcome scanCustodyForMatch(CryptoDepositTxn txn) {
        if (!isEnabled()) {
            return CryptoChainVerifyOutcome.fail("CHAIN_WATCH_DISABLED", "온체인 입금 감시가 비활성입니다.");
        }
        Optional<CryptoTokenMeta> metaOpt = tokenMetaService.resolve(txn.getAssetCode(), txn.getNetworkCode());
        if (metaOpt.isEmpty()) {
            return CryptoChainVerifyOutcome.fail("NETWORK_UNSUPPORTED",
                    "이 네트워크는 아직 자동 입금확인을 지원하지 않습니다.");
        }
        CryptoTokenMeta meta = metaOpt.get();
        Optional<CryptoChainVerifyOutcome> gate = autoWatchGate(meta);
        if (gate.isPresent()) {
            return gate.get();
        }
        Instant notBefore = createdInstant(txn).minusSeconds(120);
        List<CryptoOnChainTransfer> list = scanIncoming(meta, txn.getCustodyAddress(), notBefore);
        if (list == null || list.isEmpty()) {
            return CryptoChainVerifyOutcome.fail("DEPOSIT_NOT_SEEN",
                    "아직 수탁 주소로 입금이 확인되지 않았습니다. 송금 후 잠시 뒤 다시 확인해 주세요.");
        }
        BigDecimal expected = expectedAmount(txn);
        return list.stream()
                .sorted(Comparator.comparing(CryptoOnChainTransfer::observedAt).reversed())
                .map(t -> matchAmountAndConfirmations(txn, t))
                .filter(CryptoChainVerifyOutcome::matched)
                .findFirst()
                .orElseGet(() -> CryptoChainVerifyOutcome.fail("AMOUNT_MISMATCH",
                        "입금은 보이나 주문 금액(" + expected.toPlainString() + " " + txn.getAssetCode()
                                + ")과 일치하는 건이 없습니다."));
    }

    private CryptoChainVerifyOutcome matchAmountAndConfirmations(CryptoDepositTxn txn, CryptoOnChainTransfer t) {
        if (t.confirmations() > 0 && t.confirmations() < minConfirmations) {
            return CryptoChainVerifyOutcome.fail("PENDING_CONFIRMATIONS",
                    "블록 확정 대기 중(" + t.confirmations() + "/" + minConfirmations + ")입니다.");
        }
        BigDecimal expected = expectedAmount(txn);
        if (!amountMatches(expected, t.amount())) {
            return CryptoChainVerifyOutcome.fail("AMOUNT_MISMATCH",
                    "입금 금액 " + t.amount().toPlainString() + " 이(가) 주문 "
                            + expected.toPlainString() + " " + txn.getAssetCode() + " 과 다릅니다.");
        }
        return CryptoChainVerifyOutcome.ok(t);
    }

    static BigDecimal expectedAmount(CryptoDepositTxn txn) {
        if (txn.getAssetAmount() != null && txn.getAssetAmount().compareTo(BigDecimal.ZERO) > 0) {
            return txn.getAssetAmount();
        }
        return txn.getAmount() != null ? txn.getAmount() : BigDecimal.ZERO;
    }

    private boolean amountMatches(BigDecimal expected, BigDecimal actual) {
        if (expected == null || actual == null) {
            return false;
        }
        BigDecimal exp = expected.abs().setScale(8, RoundingMode.HALF_UP);
        BigDecimal act = actual.abs().setScale(8, RoundingMode.HALF_UP);
        BigDecimal tolPct = exp.multiply(amountTolerancePct != null ? amountTolerancePct : BigDecimal.ZERO);
        BigDecimal tolAbs = amountToleranceAbs != null ? amountToleranceAbs : BigDecimal.ZERO;
        BigDecimal tol = tolPct.max(tolAbs).max(new BigDecimal("0.00000001"));
        return exp.subtract(act).abs().compareTo(tol) <= 0;
    }

    private static Instant createdInstant(CryptoDepositTxn txn) {
        LocalDateTime c = txn.getCreatedAt() != null ? txn.getCreatedAt() : LocalDateTime.now();
        return c.atZone(ZoneId.systemDefault()).toInstant();
    }

    private Optional<CryptoChainVerifyOutcome> autoWatchGate(CryptoTokenMeta meta) {
        if (!CryptoChainWatchRegistry.isAutoWatchNetwork(meta.networkCode())) {
            return Optional.of(CryptoChainVerifyOutcome.fail("NETWORK_MANUAL_ONLY",
                    "이 네트워크는 자동 온체인 감시가 없습니다. Tx 제출 후 관리자 OTP 확정을 이용하세요."));
        }
        if (isSolana(meta) && !credentials.hasHeliusKey()) {
            return Optional.of(CryptoChainVerifyOutcome.fail("HELIUS_KEY_MISSING",
                    "Solana 자동 확인을 위해 본사 Helius API Key가 필요합니다."));
        }
        if (isTon(meta) && !credentials.hasTonApiKey()) {
            return Optional.of(CryptoChainVerifyOutcome.fail("TONAPI_KEY_MISSING",
                    "TON 자동 확인을 위해 본사 TonAPI Key가 필요합니다."));
        }
        if (isNear(meta) && !credentials.hasNearBlocksKey()) {
            return Optional.of(CryptoChainVerifyOutcome.fail("NEARBLOCKS_KEY_MISSING",
                    "NEAR 자동 확인을 위해 본사 NearBlocks API Key가 필요합니다."));
        }
        return Optional.empty();
    }

    private Optional<CryptoOnChainTransfer> findByTxHash(CryptoTokenMeta meta, String hash, String custody) {
        if (meta.tron()) {
            return tronClient.findTransferByTxHash(hash, custody, meta.contractAddress(), meta.decimals());
        }
        if (isSolana(meta)) {
            return heliusClient.findTransferBySignature(hash, custody, meta.contractAddress(), meta.decimals());
        }
        if (isTon(meta)) {
            return tonApiClient.findTransferByTxHash(hash, custody, meta.contractAddress(), meta.decimals());
        }
        if (isNear(meta)) {
            return nearBlocksClient.findTransferByTxHash(hash, custody, meta.contractAddress(), meta.decimals());
        }
        return evmClient.findTransferByTxHash(
                meta.networkCode(), hash, custody, meta.contractAddress(), meta.decimals());
    }

    private List<CryptoOnChainTransfer> scanIncoming(CryptoTokenMeta meta, String custody, Instant notBefore) {
        if (meta.tron()) {
            return tronClient.findIncomingTransfers(custody, meta.contractAddress(), meta.decimals(), notBefore);
        }
        if (isSolana(meta)) {
            return heliusClient.findIncomingTransfers(custody, meta.contractAddress(), meta.decimals(), notBefore);
        }
        if (isTon(meta)) {
            return tonApiClient.findIncomingTransfers(custody, meta.contractAddress(), meta.decimals(), notBefore);
        }
        if (isNear(meta)) {
            return nearBlocksClient.findIncomingTransfers(custody, meta.contractAddress(), meta.decimals(), notBefore);
        }
        return evmClient.findIncomingTransfers(
                meta.networkCode(), custody, meta.contractAddress(), meta.decimals(), notBefore);
    }

    private static boolean isSolana(CryptoTokenMeta meta) {
        return "SOL".equalsIgnoreCase(meta.networkCode());
    }

    private static boolean isTon(CryptoTokenMeta meta) {
        return "TON".equalsIgnoreCase(meta.networkCode());
    }

    private static boolean isNear(CryptoTokenMeta meta) {
        return "NEAR".equalsIgnoreCase(meta.networkCode());
    }
}
