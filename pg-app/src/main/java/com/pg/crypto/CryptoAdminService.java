package com.pg.crypto;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pg.crypto.chain.CryptoChainCredentialsService;
import com.pg.crypto.chain.CryptoChainVerifyOutcome;
import com.pg.crypto.chain.CryptoChainVerifyService;
import com.pg.crypto.chain.CryptoChainWatchRegistry;
import com.pg.crypto.chain.CryptoHeliusSolanaClient;
import com.pg.crypto.chain.CryptoNearBlocksClient;
import com.pg.crypto.chain.CryptoTonApiClient;
import com.pg.crypto.chain.CryptoTronGridClient;
import com.pg.entity.CryptoCustodyAddress;
import com.pg.entity.CryptoDepositTxn;
import com.pg.entity.HqApiConfig;
import com.pg.entity.MerchantCryptoConfig;
import com.pg.entity.MerchantProfile;
import com.pg.entity.OrgLevel;
import com.pg.entity.OrgUnit;
import com.pg.repository.CryptoCustodyAddressRepository;
import com.pg.repository.CryptoDepositTxnRepository;
import com.pg.repository.HqApiConfigRepository;
import com.pg.repository.MerchantCryptoConfigRepository;
import com.pg.repository.MerchantProfileRepository;
import com.pg.repository.OrgUnitRepository;
import com.pg.urlpay.CheckoutHeaderSubtitleCopyService;
import com.pg.urlpay.CryptoPaymentCopyDefaults;
import com.pg.util.CommissionFeeChannel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CryptoAdminService {

    private static final ObjectMapper JSON = new ObjectMapper();

    private final CryptoCatalogService catalogService;
    private final CryptoCustodyAddressRepository custodyAddressRepository;
    private final CryptoDepositTxnRepository depositTxnRepository;
    private final MerchantCryptoConfigRepository configRepository;
    private final MerchantProfileRepository merchantProfileRepository;
    private final OrgUnitRepository orgUnitRepository;
    private final CryptoCheckoutService checkoutService;
    private final CryptoPayoutService payoutService;
    private final CryptoChainVerifyService chainVerifyService;
    private final CryptoChainCredentialsService chainCredentialsService;
    private final CryptoTronGridClient tronGridClient;
    private final CryptoHeliusSolanaClient heliusSolanaClient;
    private final CryptoTonApiClient tonApiClient;
    private final CryptoNearBlocksClient nearBlocksClient;
    private final CryptoReserveResolver reserveResolver;
    private final HqApiConfigRepository hqApiConfigRepository;
    private final CheckoutHeaderSubtitleCopyService checkoutHeaderSubtitleCopyService;

    public CryptoAdminService(CryptoCatalogService catalogService,
                              CryptoCustodyAddressRepository custodyAddressRepository,
                              CryptoDepositTxnRepository depositTxnRepository,
                              MerchantCryptoConfigRepository configRepository,
                              MerchantProfileRepository merchantProfileRepository,
                              OrgUnitRepository orgUnitRepository,
                              CryptoCheckoutService checkoutService,
                              CryptoPayoutService payoutService,
                              CryptoChainVerifyService chainVerifyService,
                              CryptoChainCredentialsService chainCredentialsService,
                              CryptoTronGridClient tronGridClient,
                              CryptoHeliusSolanaClient heliusSolanaClient,
                              CryptoTonApiClient tonApiClient,
                              CryptoNearBlocksClient nearBlocksClient,
                              CryptoReserveResolver reserveResolver,
                              HqApiConfigRepository hqApiConfigRepository,
                              CheckoutHeaderSubtitleCopyService checkoutHeaderSubtitleCopyService) {
        this.catalogService = catalogService;
        this.custodyAddressRepository = custodyAddressRepository;
        this.depositTxnRepository = depositTxnRepository;
        this.configRepository = configRepository;
        this.merchantProfileRepository = merchantProfileRepository;
        this.orgUnitRepository = orgUnitRepository;
        this.reserveResolver = reserveResolver;
        this.checkoutService = checkoutService;
        this.payoutService = payoutService;
        this.chainVerifyService = chainVerifyService;
        this.chainCredentialsService = chainCredentialsService;
        this.tronGridClient = tronGridClient;
        this.heliusSolanaClient = heliusSolanaClient;
        this.tonApiClient = tonApiClient;
        this.nearBlocksClient = nearBlocksClient;
        this.hqApiConfigRepository = hqApiConfigRepository;
        this.checkoutHeaderSubtitleCopyService = checkoutHeaderSubtitleCopyService;
    }

    /** HQ 화면 자산 카드 순서: USDC → USDT → EURC */
    public static final List<String> CUSTODY_ASSET_ORDER = List.of("USDC", "USDT", "EURC");

    public Map<String, Object> hqSettings() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("catalog", catalogService.publicCatalog(null, null));
        out.put("custodyAssetOrder", CUSTODY_ASSET_ORDER);
        List<Map<String, Object>> custody = new ArrayList<>();
        for (CryptoCustodyAddress a : custodyAddressRepository.findByUseYnOrderByIdAsc("Y")) {
            custody.add(toCustodyMap(a));
        }
        custody.sort(Comparator
                .comparing((Map<String, Object> m) -> assetOrderIndex(String.valueOf(m.get("assetCode"))))
                .thenComparing(m -> String.valueOf(m.get("networkCode")), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(m -> "Y".equalsIgnoreCase(String.valueOf(m.get("primaryYn"))) ? 0 : 1)
                .thenComparing(m -> String.valueOf(m.get("id"))));
        out.put("custodyAddresses", custody);
        Map<String, List<Map<String, Object>>> byAsset = new LinkedHashMap<>();
        for (String code : CUSTODY_ASSET_ORDER) {
            byAsset.put(code, new ArrayList<>());
        }
        for (Map<String, Object> m : custody) {
            String ac = m.get("assetCode") != null ? String.valueOf(m.get("assetCode")).toUpperCase(Locale.ROOT) : "";
            byAsset.computeIfAbsent(ac.isBlank() ? "_" : ac, k -> new ArrayList<>()).add(m);
        }
        out.put("custodyByAsset", byAsset);
        out.put("merchantConfigs", listMerchantConfigs());
        putCryptoCopyDefaults(out);
        putChainApiSettings(out);
        return out;
    }

    private void putCryptoCopyDefaults(Map<String, Object> out) {
        HqApiConfig c = hqApiConfigRepository.findAll().stream().findFirst().orElseGet(HqApiConfig::new);
        out.put("cryptoPaymentHeaderLogoModeDefault",
                c.getCryptoPaymentHeaderLogoModeDefault() != null
                        ? c.getCryptoPaymentHeaderLogoModeDefault() : "FOLLOW_WEB");
        out.put("cryptoPaymentHeaderSubtitleModeDefault",
                c.getCryptoPaymentHeaderSubtitleModeDefault() != null
                        ? c.getCryptoPaymentHeaderSubtitleModeDefault() : "ACTIVE");
        out.put("cryptoPaymentHeaderSubtitleTextDefault",
                c.getCryptoPaymentHeaderSubtitleTextDefault() != null
                        && !c.getCryptoPaymentHeaderSubtitleTextDefault().isBlank()
                        ? c.getCryptoPaymentHeaderSubtitleTextDefault()
                        : CryptoPaymentCopyDefaults.HEADER_KO);
    }

    private void putChainApiSettings(Map<String, Object> out) {
        String alchemyHq = chainCredentialsService.hqAlchemyApiKeyRaw();
        String tronHq = chainCredentialsService.hqTrongridApiKeyRaw();
        String heliusHq = chainCredentialsService.hqHeliusApiKeyRaw();
        String tonHq = chainCredentialsService.hqTonApiKeyRaw();
        String nearHq = chainCredentialsService.hqNearBlocksApiKeyRaw();
        out.put("cryptoChainWatchEnabledYn", chainCredentialsService.hqWatchEnabledYn());
        out.put("alchemyApiKey", alchemyHq);
        out.put("trongridApiKey", tronHq);
        out.put("heliusApiKey", heliusHq);
        out.put("tonapiApiKey", tonHq);
        out.put("nearblocksApiKey", nearHq);
        out.put("alchemyApiKeyConfigured", chainCredentialsService.hasAlchemyKey());
        out.put("trongridApiKeyConfigured", chainCredentialsService.hasTrongridKey());
        out.put("heliusApiKeyConfigured", chainCredentialsService.hasHeliusKey());
        out.put("tonapiApiKeyConfigured", chainCredentialsService.hasTonApiKey());
        out.put("nearblocksApiKeyConfigured", chainCredentialsService.hasNearBlocksKey());
        out.put("alchemyApiKeyMasked", CryptoChainCredentialsService.maskKey(
                alchemyHq.isBlank() ? chainCredentialsService.alchemyApiKey() : alchemyHq));
        out.put("trongridApiKeyMasked", CryptoChainCredentialsService.maskKey(
                tronHq.isBlank() ? chainCredentialsService.trongridApiKey() : tronHq));
        out.put("heliusApiKeyMasked", CryptoChainCredentialsService.maskKey(
                heliusHq.isBlank() ? chainCredentialsService.heliusApiKey() : heliusHq));
        out.put("tonapiApiKeyMasked", CryptoChainCredentialsService.maskKey(
                tonHq.isBlank() ? chainCredentialsService.tonApiKey() : tonHq));
        out.put("nearblocksApiKeyMasked", CryptoChainCredentialsService.maskKey(
                nearHq.isBlank() ? chainCredentialsService.nearBlocksApiKey() : nearHq));
        out.put("alchemyKeySource", alchemyHq.isBlank()
                ? (chainCredentialsService.hasAlchemyKey() ? "ENV" : "NONE")
                : "HQ");
        out.put("trongridKeySource", tronHq.isBlank()
                ? (chainCredentialsService.hasTrongridKey() ? "ENV" : "NONE")
                : "HQ");
        out.put("heliusKeySource", heliusHq.isBlank()
                ? (chainCredentialsService.hasHeliusKey() ? "ENV" : "NONE")
                : "HQ");
        out.put("tonapiKeySource", tonHq.isBlank()
                ? (chainCredentialsService.hasTonApiKey() ? "ENV" : "NONE")
                : "HQ");
        out.put("nearblocksKeySource", nearHq.isBlank()
                ? (chainCredentialsService.hasNearBlocksKey() ? "ENV" : "NONE")
                : "HQ");
        out.put("chainAutoWatchProviders", CryptoChainWatchRegistry.summaryForAdmin());
        HqApiConfig hq = hqApiConfigRepository.findAll().stream().findFirst().orElse(null);
        String apiBase = "https://api.icopay.co.kr";
        if (hq != null && hq.getPublicApiBaseUrl() != null && !hq.getPublicApiBaseUrl().isBlank()) {
            apiBase = hq.getPublicApiBaseUrl().trim().replaceAll("/+$", "");
        }
        out.put("cryptoChainWebhookAlchemyUrl", apiBase + "/api/pay/crypto/chain-webhook/alchemy");
        out.put("cryptoChainWebhookHeliusUrl", apiBase + "/api/pay/crypto/chain-webhook/helius");
        if (hq != null) {
            out.put("cryptoChainWebhookFastYn",
                    hq.getCryptoChainWebhookFastYn() != null && !hq.getCryptoChainWebhookFastYn().isBlank()
                            ? hq.getCryptoChainWebhookFastYn().trim().toUpperCase(Locale.ROOT)
                            : "Y");
            out.put("alchemyNotifyAuthToken", nz(hq.getCryptoAlchemyNotifyAuthToken()));
            out.put("alchemyWebhookSigningKey", nz(hq.getCryptoAlchemyWebhookSigningKey()));
            out.put("alchemyWebhookIdsJson",
                    hq.getCryptoAlchemyWebhookIdsJson() != null ? hq.getCryptoAlchemyWebhookIdsJson().trim() : "");
            out.put("heliusWebhookAuthSecret", nz(hq.getCryptoHeliusWebhookAuthSecret()));
            out.put("alchemyNotifyAuthTokenMasked", CryptoChainCredentialsService.maskKey(hq.getCryptoAlchemyNotifyAuthToken()));
            out.put("alchemyWebhookSigningKeyMasked", CryptoChainCredentialsService.maskKey(hq.getCryptoAlchemyWebhookSigningKey()));
            out.put("heliusWebhookAuthSecretMasked", CryptoChainCredentialsService.maskKey(hq.getCryptoHeliusWebhookAuthSecret()));
        } else {
            out.put("cryptoChainWebhookFastYn", "Y");
            out.put("alchemyNotifyAuthToken", "");
            out.put("alchemyWebhookSigningKey", "");
            out.put("alchemyWebhookIdsJson", "");
            out.put("heliusWebhookAuthSecret", "");
        }
    }

    private static String nz(String s) {
        return s == null ? "" : s.trim();
    }

    /** Alchemy·TronGrid 연결 테스트 (키는 저장값·env 사용). */
    public Map<String, Object> testChainApi(String vendor) {
        String v = vendor != null ? vendor.trim().toUpperCase(Locale.ROOT) : "TRONGRID";
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("vendor", v);
        if ("ALCHEMY".equals(v) || "EVM".equals(v)) {
            out.putAll(testAlchemy());
            return out;
        }
        if ("HELIUS".equals(v) || "SOL".equals(v) || "SOLANA".equals(v)) {
            out.putAll(heliusSolanaClient.ping());
            return out;
        }
        if ("TONAPI".equals(v) || "TON".equals(v)) {
            out.putAll(tonApiClient.ping());
            return out;
        }
        if ("NEARBLOCKS".equals(v) || "NEAR".equals(v)) {
            out.putAll(nearBlocksClient.ping());
            return out;
        }
        out.putAll(tronGridClient.ping());
        return out;
    }

    private Map<String, Object> testAlchemy() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("apiKeyConfigured", chainCredentialsService.hasAlchemyKey());
        out.put("apiKeySource", chainCredentialsService.hqAlchemyApiKeyRaw().isBlank()
                ? (chainCredentialsService.hasAlchemyKey() ? "ENV" : "NONE")
                : "HQ");
        String key = chainCredentialsService.alchemyApiKey();
        if (key == null || key.isBlank()) {
            out.put("success", false);
            out.put("message", "Alchemy API Key가 없습니다.");
            return out;
        }
        try {
            String url = "https://eth-mainnet.g.alchemy.com/v2/" + key.trim();
            java.net.http.HttpClient http = java.net.http.HttpClient.newBuilder()
                    .connectTimeout(java.time.Duration.ofSeconds(10)).build();
            String body = "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"eth_blockNumber\",\"params\":[]}";
            java.net.http.HttpRequest req = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create(url))
                    .timeout(java.time.Duration.ofSeconds(20))
                    .header("Content-Type", "application/json")
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(body))
                    .build();
            java.net.http.HttpResponse<String> resp = http.send(req, java.net.http.HttpResponse.BodyHandlers.ofString());
            boolean ethOk = resp.statusCode() >= 200 && resp.statusCode() < 300
                    && resp.body() != null && resp.body().contains("result");
            String bnbUrl = "https://bnb-mainnet.g.alchemy.com/v2/" + key.trim();
            java.net.http.HttpRequest bnbReq = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create(bnbUrl))
                    .timeout(java.time.Duration.ofSeconds(20))
                    .header("Content-Type", "application/json")
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(body))
                    .build();
            java.net.http.HttpResponse<String> bnbResp = http.send(bnbReq, java.net.http.HttpResponse.BodyHandlers.ofString());
            boolean bnbOk = bnbResp.statusCode() >= 200 && bnbResp.statusCode() < 300
                    && bnbResp.body() != null && bnbResp.body().contains("result")
                    && !bnbResp.body().contains("BNB_MAINNET is not enabled");
            out.put("success", ethOk);
            out.put("httpStatus", resp.statusCode());
            out.put("bep20AlchemyEnabled", bnbOk);
            StringBuilder msg = new StringBuilder();
            msg.append(ethOk ? "Alchemy Ethereum 연결 정상" : "Alchemy Ethereum 응답 실패");
            msg.append(" · BNB Smart Chain(BEP20): ");
            if (bnbOk) {
                msg.append("Alchemy 활성");
            } else {
                msg.append("Alchemy 미활성(대시보드 Networks에서 BNB Mainnet 추가 권장) — 입금 스캔은 공개 BSC RPC로 폴백");
            }
            out.put("message", msg.toString());
        } catch (Exception e) {
            out.put("success", false);
            out.put("message", "Alchemy 호출 실패: " + e.getMessage());
        }
        return out;
    }

    /** 본사 온체인 감시 API 키·활성. OTP는 컨트롤러. */
    @Transactional
    public Map<String, Object> saveChainApiSettings(Map<String, Object> body) {
        HqApiConfig c = hqApiConfigRepository.findAll().stream().findFirst().orElseGet(HqApiConfig::new);
        if (body != null) {
            if (body.containsKey("cryptoChainWatchEnabledYn")) {
                String yn = String.valueOf(body.get("cryptoChainWatchEnabledYn")).trim();
                c.setCryptoChainWatchEnabledYn("N".equalsIgnoreCase(yn) ? "N" : "Y");
            }
            if (body.containsKey("alchemyApiKey")) {
                String k = body.get("alchemyApiKey") != null ? String.valueOf(body.get("alchemyApiKey")).trim() : "";
                if (!CryptoChainCredentialsService.looksLikeMaskedPlaceholder(k)) {
                    c.setCryptoAlchemyApiKey(k.isBlank() ? null : k);
                }
            }
            if (body.containsKey("trongridApiKey")) {
                String k = body.get("trongridApiKey") != null ? String.valueOf(body.get("trongridApiKey")).trim() : "";
                if (!CryptoChainCredentialsService.looksLikeMaskedPlaceholder(k)) {
                    c.setCryptoTrongridApiKey(k.isBlank() ? null : k);
                }
            }
            if (body.containsKey("heliusApiKey")) {
                String k = body.get("heliusApiKey") != null ? String.valueOf(body.get("heliusApiKey")).trim() : "";
                if (!CryptoChainCredentialsService.looksLikeMaskedPlaceholder(k)) {
                    c.setCryptoHeliusApiKey(k.isBlank() ? null : k);
                }
            }
            if (body.containsKey("tonapiApiKey")) {
                String k = body.get("tonapiApiKey") != null ? String.valueOf(body.get("tonapiApiKey")).trim() : "";
                if (!CryptoChainCredentialsService.looksLikeMaskedPlaceholder(k)) {
                    c.setCryptoTonapiApiKey(k.isBlank() ? null : k);
                }
            }
            if (body.containsKey("nearblocksApiKey")) {
                String k = body.get("nearblocksApiKey") != null ? String.valueOf(body.get("nearblocksApiKey")).trim() : "";
                if (!CryptoChainCredentialsService.looksLikeMaskedPlaceholder(k)) {
                    c.setCryptoNearblocksApiKey(k.isBlank() ? null : k);
                }
            }
            if (body.containsKey("cryptoChainWebhookFastYn")) {
                String yn = String.valueOf(body.get("cryptoChainWebhookFastYn")).trim();
                c.setCryptoChainWebhookFastYn("N".equalsIgnoreCase(yn) ? "N" : "Y");
            }
            if (body.containsKey("alchemyNotifyAuthToken")) {
                String k = body.get("alchemyNotifyAuthToken") != null
                        ? String.valueOf(body.get("alchemyNotifyAuthToken")).trim() : "";
                if (!CryptoChainCredentialsService.looksLikeMaskedPlaceholder(k)) {
                    c.setCryptoAlchemyNotifyAuthToken(k.isBlank() ? null : k);
                }
            }
            if (body.containsKey("alchemyWebhookSigningKey")) {
                String k = body.get("alchemyWebhookSigningKey") != null
                        ? String.valueOf(body.get("alchemyWebhookSigningKey")).trim() : "";
                if (!CryptoChainCredentialsService.looksLikeMaskedPlaceholder(k)) {
                    c.setCryptoAlchemyWebhookSigningKey(k.isBlank() ? null : k);
                }
            }
            if (body.containsKey("alchemyWebhookIdsJson")) {
                String j = body.get("alchemyWebhookIdsJson") != null
                        ? String.valueOf(body.get("alchemyWebhookIdsJson")).trim() : "";
                c.setCryptoAlchemyWebhookIdsJson(j.isBlank() ? null : j);
            }
            if (body.containsKey("heliusWebhookAuthSecret")) {
                String k = body.get("heliusWebhookAuthSecret") != null
                        ? String.valueOf(body.get("heliusWebhookAuthSecret")).trim() : "";
                if (!CryptoChainCredentialsService.looksLikeMaskedPlaceholder(k)) {
                    c.setCryptoHeliusWebhookAuthSecret(k.isBlank() ? null : k);
                }
            }
            if (body.containsKey("clearAlchemyApiKey")
                    && "Y".equalsIgnoreCase(String.valueOf(body.get("clearAlchemyApiKey")))) {
                c.setCryptoAlchemyApiKey(null);
            }
            if (body.containsKey("clearTrongridApiKey")
                    && "Y".equalsIgnoreCase(String.valueOf(body.get("clearTrongridApiKey")))) {
                c.setCryptoTrongridApiKey(null);
            }
            if (body.containsKey("clearHeliusApiKey")
                    && "Y".equalsIgnoreCase(String.valueOf(body.get("clearHeliusApiKey")))) {
                c.setCryptoHeliusApiKey(null);
            }
            if (body.containsKey("clearTonapiApiKey")
                    && "Y".equalsIgnoreCase(String.valueOf(body.get("clearTonapiApiKey")))) {
                c.setCryptoTonapiApiKey(null);
            }
            if (body.containsKey("clearNearblocksApiKey")
                    && "Y".equalsIgnoreCase(String.valueOf(body.get("clearNearblocksApiKey")))) {
                c.setCryptoNearblocksApiKey(null);
            }
        }
        hqApiConfigRepository.save(c);
        Map<String, Object> out = new LinkedHashMap<>();
        putChainApiSettings(out);
        out.put("success", true);
        return out;
    }

    /** 본사 크립토 로고·안내 기본. OTP 불필요. */
    @Transactional
    public Map<String, Object> saveCryptoCopyDefaults(Map<String, Object> body) {
        HqApiConfig c = hqApiConfigRepository.findAll().stream().findFirst().orElseGet(HqApiConfig::new);
        if (body != null) {
            if (body.containsKey("cryptoPaymentHeaderLogoModeDefault")) {
                c.setCryptoPaymentHeaderLogoModeDefault(String.valueOf(
                        body.getOrDefault("cryptoPaymentHeaderLogoModeDefault", "FOLLOW_WEB")));
            }
            c.setCryptoPaymentHeaderSubtitleModeDefault(String.valueOf(
                    body.getOrDefault("cryptoPaymentHeaderSubtitleModeDefault", "ACTIVE")));
            Object t = body.get("cryptoPaymentHeaderSubtitleTextDefault");
            String ts = t != null ? t.toString().trim() : "";
            c.setCryptoPaymentHeaderSubtitleTextDefault(ts.isEmpty()
                    ? CryptoPaymentCopyDefaults.HEADER_KO : ts);
        }
        checkoutHeaderSubtitleCopyService.applyCryptoDefaultsToHq(c);
        hqApiConfigRepository.save(c);
        Map<String, Object> out = new LinkedHashMap<>();
        putCryptoCopyDefaults(out);
        out.put("ok", true);
        return out;
    }

    private static int assetOrderIndex(String assetCode) {
        String a = assetCode == null || "null".equalsIgnoreCase(assetCode) ? "" : assetCode.toUpperCase(Locale.ROOT);
        int i = CUSTODY_ASSET_ORDER.indexOf(a);
        return i >= 0 ? i : 99;
    }

    private static Map<String, Object> toCustodyMap(CryptoCustodyAddress a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("networkCode", a.getNetworkCode());
        m.put("assetCode", a.getAssetCode());
        m.put("address", a.getAddress());
        m.put("label", a.getLabel());
        m.put("useYn", a.getUseYn());
        m.put("primaryYn", a.getPrimaryYn() == null ? "N" : a.getPrimaryYn());
        return m;
    }

    /** 등록된 가맹 크립토설정 전체 목록(본사 화면용). */
    public List<Map<String, Object>> listMerchantConfigs() {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (MerchantCryptoConfig cfg : configRepository.findAll()) {
            OrgUnit ou = orgUnitRepository.findById(cfg.getOrgUnitId()).orElse(null);
            if (ou == null || ou.getOrgLevel() != OrgLevel.MERCHANT) continue;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("compId", ou.getCode());
            m.put("compNm", ou.getName());
            m.put("orgUnitId", ou.getId());
            m.put("useYn", cfg.getUseYn());
            m.put("checkoutMeans", cfg.getCheckoutMeans());
            m.put("settleMode", cfg.getSettleMode());
            m.put("payoutMode", cfg.getPayoutMode());
            putReserveFields(m, cfg, ou.getCode());
            m.put("assetsCsv", cfg.getAssetsCsv());
            m.put("networksCsv", cfg.getNetworksCsv());
            m.put("sellerWalletJson", cfg.getSellerWalletJson());
            Map<String, String> wallets = parseSellerWallets(cfg.getSellerWalletJson());
            m.put("usdtTrc20", wallets.getOrDefault("USDT_TRC20", wallets.getOrDefault("TRC20", "")));
            m.put("erc20", wallets.getOrDefault("ERC20", ""));
            rows.add(m);
        }
        rows.sort(Comparator.comparing(r -> String.valueOf(r.get("compId")), String.CASE_INSENSITIVE_ORDER));
        return rows;
    }

    private static Map<String, String> parseSellerWallets(String json) {
        Map<String, String> out = new LinkedHashMap<>();
        if (json == null || json.isBlank()) return out;
        try {
            Map<String, Object> o = JSON.readValue(json, new TypeReference<Map<String, Object>>() {});
            if (o == null) return out;
            for (Map.Entry<String, Object> e : o.entrySet()) {
                if (e.getKey() != null && e.getValue() != null) {
                    String v = String.valueOf(e.getValue()).trim();
                    if (!v.isEmpty()) out.put(e.getKey().toUpperCase(Locale.ROOT), v);
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    @Transactional
    public Map<String, Object> saveCustody(Map<String, Object> body) {
        Long id = body.get("id") != null ? Long.valueOf(body.get("id").toString()) : null;
        CryptoCustodyAddress a = id != null
                ? custodyAddressRepository.findById(id).orElse(new CryptoCustodyAddress())
                : new CryptoCustodyAddress();
        a.setNetworkCode(str(body.get("networkCode")).toUpperCase(Locale.ROOT));
        String asset = str(body.get("assetCode"));
        a.setAssetCode(asset.isBlank() ? null : asset.toUpperCase(Locale.ROOT));
        a.setAddress(str(body.get("address")));
        a.setLabel(str(body.get("label")));
        a.setUseYn("N".equalsIgnoreCase(str(body.get("useYn"))) ? "N" : "Y");
        if (a.getNetworkCode().isBlank() || a.getAddress().isBlank()) {
            throw new IllegalArgumentException("networkCode와 address가 필요합니다.");
        }
        if (CryptoCustodyAddressUtil.isPlaceholder(a.getAddress())) {
            throw new IllegalArgumentException(
                    "임시(ReplaceMe) 주소는 저장할 수 없습니다. 실제 수탁 지갑 주소를 입력하세요.");
        }
        if (a.getAssetCode() == null || a.getAssetCode().isBlank()) {
            throw new IllegalArgumentException("assetCode(자산)가 필요합니다.");
        }
        boolean makePrimary = "Y".equalsIgnoreCase(str(body.get("primaryYn")))
                || "true".equalsIgnoreCase(str(body.get("primaryYn")));
        if (a.getPrimaryYn() == null || a.getPrimaryYn().isBlank()) {
            a.setPrimaryYn("N");
        }
        custodyAddressRepository.save(a);
        if (makePrimary) {
            promotePrimary(a);
        } else if (!hasPrimaryForPair(a.getNetworkCode(), a.getAssetCode())) {
            /* 해당 자산×네트워크에 대표가 없으면 이번 주소를 자동 대표 */
            promotePrimary(a);
        }
        return hqSettings();
    }

    /** 동일 자산×네트워크의 입금 대표 수탁으로 지정. OTP는 컨트롤러에서 검증. */
    @Transactional
    public Map<String, Object> setCustodyPrimary(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("대표로 지정할 수탁 지갑 ID가 필요합니다.");
        }
        CryptoCustodyAddress a = custodyAddressRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("대표수탁지갑을 찾을 수 없습니다."));
        if (!"Y".equalsIgnoreCase(a.getUseYn())) {
            throw new IllegalArgumentException("삭제(비활성)된 주소는 대표로 지정할 수 없습니다.");
        }
        promotePrimary(a);
        return hqSettings();
    }

    /** 대표수탁지갑 삭제(사용 N). OTP는 컨트롤러에서 검증. */
    @Transactional
    public Map<String, Object> deleteCustody(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("삭제할 대표수탁지갑 ID가 필요합니다.");
        }
        CryptoCustodyAddress a = custodyAddressRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("대표수탁지갑을 찾을 수 없습니다."));
        boolean wasPrimary = "Y".equalsIgnoreCase(a.getPrimaryYn());
        String net = a.getNetworkCode();
        String asset = a.getAssetCode();
        a.setUseYn("N");
        a.setPrimaryYn("N");
        custodyAddressRepository.save(a);
        if (wasPrimary) {
            promoteFirstActive(net, asset);
        }
        return hqSettings();
    }

    private void promotePrimary(CryptoCustodyAddress target) {
        clearPrimaryForPair(target.getNetworkCode(), target.getAssetCode(), target.getId());
        target.setPrimaryYn("Y");
        target.setUseYn("Y");
        custodyAddressRepository.save(target);
    }

    private void clearPrimaryForPair(String networkCode, String assetCode, Long excludeId) {
        List<CryptoCustodyAddress> peers = assetCode == null || assetCode.isBlank()
                ? custodyAddressRepository.findByNetworkCodeAndAssetCodeIsNullAndUseYn(networkCode, "Y")
                : custodyAddressRepository.findByNetworkCodeAndAssetCodeAndUseYn(networkCode, assetCode, "Y");
        for (CryptoCustodyAddress p : peers) {
            if (excludeId != null && excludeId.equals(p.getId())) continue;
            if ("Y".equalsIgnoreCase(p.getPrimaryYn())) {
                p.setPrimaryYn("N");
                custodyAddressRepository.save(p);
            }
        }
    }

    private boolean hasPrimaryForPair(String networkCode, String assetCode) {
        List<CryptoCustodyAddress> peers = assetCode == null || assetCode.isBlank()
                ? custodyAddressRepository.findByNetworkCodeAndAssetCodeIsNullAndUseYn(networkCode, "Y")
                : custodyAddressRepository.findByNetworkCodeAndAssetCodeAndUseYn(networkCode, assetCode, "Y");
        return peers.stream().anyMatch(p -> "Y".equalsIgnoreCase(p.getPrimaryYn()));
    }

    private void promoteFirstActive(String networkCode, String assetCode) {
        List<CryptoCustodyAddress> peers = assetCode == null || assetCode.isBlank()
                ? custodyAddressRepository.findByNetworkCodeAndAssetCodeIsNullAndUseYn(networkCode, "Y")
                : custodyAddressRepository.findByNetworkCodeAndAssetCodeAndUseYn(networkCode, assetCode, "Y");
        if (peers.isEmpty()) return;
        peers.sort(Comparator.comparing(CryptoCustodyAddress::getId));
        promotePrimary(peers.get(0));
    }

    public Map<String, Object> merchantConfig(String compId) {
        OrgUnit ou = orgUnitRepository.findByCode(compId.trim())
                .orElseThrow(() -> new IllegalArgumentException("업체를 찾을 수 없습니다."));
        if (ou.getOrgLevel() != OrgLevel.MERCHANT) {
            throw new IllegalArgumentException("가맹점만 설정할 수 있습니다.");
        }
        boolean exists = configRepository.existsById(ou.getId());
        MerchantCryptoConfig cfg = exists
                ? configRepository.findById(ou.getId()).orElseThrow()
                : newUnusedMerchantCryptoConfig(ou.getId());
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("compId", ou.getCode());
        m.put("compNm", ou.getName());
        m.put("orgUnitId", ou.getId());
        /* 미등록 가맹 = 기본 미사용(N) · 허용자산 비활성 */
        m.put("useYn", exists ? cfg.getUseYn() : "N");
        m.put("checkoutMeans", exists ? cfg.getCheckoutMeans() : MerchantCryptoConfig.MEANS_CARD);
        m.put("settleMode", cfg.getSettleMode());
        m.put("payoutMode", cfg.getPayoutMode());
        putReserveFields(m, cfg, ou.getCode());
        m.put("assetsCsv", exists ? cfg.getAssetsCsv() : "");
        m.put("networksCsv", exists ? cfg.getNetworksCsv() : "");
        m.put("sellerWalletJson", exists ? cfg.getSellerWalletJson() : null);
        String disp = exists && cfg.getDisplayCurrency() != null && !cfg.getDisplayCurrency().isBlank()
                ? cfg.getDisplayCurrency().trim().toUpperCase(Locale.ROOT) : "USD";
        if (!CryptoFxService.DISPLAY_CURRENCIES.contains(disp)) {
            disp = "USD";
        }
        m.put("displayCurrency", disp);
        m.put("quoteCurrency", CryptoCheckoutService.QUOTE_CURRENCY);
        m.put("catalog", catalogService.publicCatalog(null, null));
        return m;
    }

    /** 보증금 본사따름/직접입력 + 실효값·CRYPTO 롤링 미리보기. */
    private void putReserveFields(Map<String, Object> m, MerchantCryptoConfig cfg, String merchantCode) {
        boolean follow = CryptoReserveResolver.isFollowHq(cfg.getReserveFollowHq());
        m.put("reserveFollowHq", follow ? "Y" : "N");
        m.put("customReservePct", cfg.getReservePct() != null ? cfg.getReservePct() : java.math.BigDecimal.ZERO);
        m.put("customHoldDays", cfg.getHoldDays() != null ? cfg.getHoldDays() : 3);
        CryptoReserveResolver.Effective eff = reserveResolver.resolve(cfg, merchantCode);
        CryptoReserveResolver.HqRolling hq = reserveResolver.hqRolling(merchantCode);
        m.put("hqRollingPct", hq.rollingPct());
        m.put("hqRollingDays", hq.rollingDays());
        m.put("reservePct", eff.effectiveReservePct());
        m.put("holdDays", eff.effectiveHoldDays());
    }

    /** 가맹 크립토 미등록 시 기본값 — 사용=미사용, 자산·네트워크 비활성. */
    private static MerchantCryptoConfig newUnusedMerchantCryptoConfig(Long orgUnitId) {
        MerchantCryptoConfig c = new MerchantCryptoConfig();
        c.setOrgUnitId(orgUnitId);
        c.setUseYn("N");
        c.setCheckoutMeans(MerchantCryptoConfig.MEANS_CARD);
        c.setSettleMode(MerchantCryptoConfig.SETTLE_SCHEDULED);
        c.setPayoutMode(MerchantCryptoConfig.PAYOUT_MANUAL);
        c.setHoldDays(3);
        c.setReservePct(java.math.BigDecimal.ZERO);
        c.setReserveFollowHq("Y");
        c.setDisplayCurrency("USD");
        c.setAssetsCsv("");
        c.setNetworksCsv("");
        c.setSellerWalletJson(null);
        return c;
    }

    @Transactional
    public Map<String, Object> saveMerchantConfig(Map<String, Object> body) {
        String compId = str(body.get("compId"));
        OrgUnit ou = orgUnitRepository.findByCode(compId)
                .orElseThrow(() -> new IllegalArgumentException("업체를 찾을 수 없습니다."));
        MerchantCryptoConfig cfg = configRepository.findById(ou.getId())
                .orElseGet(() -> newUnusedMerchantCryptoConfig(ou.getId()));
        cfg.setUseYn("Y".equalsIgnoreCase(str(body.get("useYn"))) ? "Y" : "N");
        /*
         * 결제수단 CARD/CRYPTO/BOTH UI는 제거됨. 카드는 URL·PG 바인딩이 우선.
         * 크립토 사용(Y) 시 BOTH — CRYPTO 단독으로 두면 FIAT 수수료슬롯이 꺼져
         * 수수료관리에서 카드 가맹이 사라지는 오류가 난다.
         */
        cfg.setCheckoutMeans("Y".equalsIgnoreCase(cfg.getUseYn())
                ? MerchantCryptoConfig.MEANS_BOTH
                : MerchantCryptoConfig.MEANS_CARD);
        String settle = str(body.get("settleMode")).toUpperCase(Locale.ROOT);
        cfg.setSettleMode(MerchantCryptoConfig.SETTLE_IMMEDIATE.equals(settle)
                ? MerchantCryptoConfig.SETTLE_IMMEDIATE : MerchantCryptoConfig.SETTLE_SCHEDULED);
        String payout = str(body.get("payoutMode")).toUpperCase(Locale.ROOT);
        cfg.setPayoutMode(MerchantCryptoConfig.PAYOUT_AUTO.equals(payout)
                ? MerchantCryptoConfig.PAYOUT_AUTO : MerchantCryptoConfig.PAYOUT_MANUAL);
        boolean followHq = CryptoReserveResolver.isFollowHq(str(body.get("reserveFollowHq")));
        cfg.setReserveFollowHq(followHq ? "Y" : "N");
        /* 본사따름이면 저장값(직접입력 백업)은 유지. 직접입력일 때만 본문 수치 반영. */
        if (!followHq) {
            try {
                cfg.setHoldDays(Integer.parseInt(str(body.get("holdDays"))));
            } catch (Exception e) {
                cfg.setHoldDays(3);
            }
            if (cfg.getHoldDays() < 0) {
                cfg.setHoldDays(0);
            }
            try {
                java.math.BigDecimal rp = new java.math.BigDecimal(str(body.get("reservePct")).isBlank()
                        ? "0" : str(body.get("reservePct")));
                if (rp.compareTo(java.math.BigDecimal.ZERO) < 0) {
                    rp = java.math.BigDecimal.ZERO;
                }
                if (rp.compareTo(new java.math.BigDecimal("100")) > 0) {
                    rp = new java.math.BigDecimal("100");
                }
                cfg.setReservePct(rp);
            } catch (Exception e) {
                cfg.setReservePct(java.math.BigDecimal.ZERO);
            }
        }
        String disp = str(body.get("displayCurrency")).toUpperCase(Locale.ROOT);
        if (!CryptoFxService.DISPLAY_CURRENCIES.contains(disp)) {
            disp = "USD";
        }
        cfg.setDisplayCurrency(disp);
        String assets = str(body.get("assetsCsv"));
        /* 빈값=전 자산 비활성. 활성 자산만 CSV. */
        cfg.setAssetsCsv(assets.isBlank() ? "" : assets.toUpperCase(Locale.ROOT));
        String nets = str(body.get("networksCsv"));
        /* 빈값=네트워크 미선택(기본 미사용). 예전 기본 TRC20,ERC20 자동채움 제거 */
        cfg.setNetworksCsv(nets.isBlank() ? "" : nets.toUpperCase(Locale.ROOT));
        if (body.containsKey("sellerWalletJson")) {
            cfg.setSellerWalletJson(str(body.get("sellerWalletJson")));
        }
        configRepository.save(cfg);
        /* CRYPTO 수수료 슬롯 부여. 카드 PG는 별도이므로 이 경로에서는 FIAT 슬롯을 끄지 않음. */
        boolean cryptoOn = "Y".equalsIgnoreCase(cfg.getUseYn());
        assignCryptoCommissionSlot(ou.getId(), cryptoOn, false);
        return merchantConfig(ou.getCode());
    }

    /** 가맹 크립토설정 삭제(행 제거). 수수료 CRYPTO 슬롯은 비활성 쪽으로 정리. */
    @Transactional
    public Map<String, Object> deleteMerchantConfig(String compId) {
        OrgUnit ou = orgUnitRepository.findByCode(str(compId))
                .orElseThrow(() -> new IllegalArgumentException("업체를 찾을 수 없습니다."));
        if (ou.getOrgLevel() != OrgLevel.MERCHANT) {
            throw new IllegalArgumentException("가맹점만 삭제할 수 있습니다.");
        }
        if (!configRepository.existsById(ou.getId())) {
            throw new IllegalArgumentException("등록된 크립토설정이 없습니다.");
        }
        configRepository.deleteById(ou.getId());
        assignCryptoCommissionSlot(ou.getId(), false, false);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("compId", ou.getCode());
        out.put("deleted", true);
        return out;
    }

    public Map<String, Object> searchDeposits(String compId, String status, int page, int size) {
        /* UI page는 1부터. Spring PageRequest는 0부터. */
        int pageIdx = page <= 1 ? 0 : page - 1;
        Page<CryptoDepositTxn> p = depositTxnRepository.search(
                nz(compId), nz(status),
                PageRequest.of(pageIdx, Math.min(200, Math.max(1, size))));
        List<Map<String, Object>> rows = new ArrayList<>();
        int base = (int) p.getPageable().getOffset();
        int i = 0;
        for (CryptoDepositTxn t : p.getContent()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("rowNo", base + (++i));
            m.put("id", t.getId());
            m.put("compId", t.getCompId());
            m.put("orderNo", t.getOrderNo());
            m.put("amount", t.getAmount());
            m.put("assetCode", t.getAssetCode());
            m.put("networkCode", t.getNetworkCode());
            m.put("productName", t.getProductName());
            m.put("status", t.getStatus());
            m.put("statusNm", depositStatusNm(t.getStatus()));
            m.put("settleMode", t.getSettleMode());
            m.put("payoutMode", t.getPayoutMode());
            m.put("custodyAddress", t.getCustodyAddress());
            m.put("depositTxHash", t.getDepositTxHash());
            m.put("confirmedAt", t.getConfirmedAt());
            m.put("expireAt", t.getExpireAt());
            m.put("createdAt", t.getCreatedAt());
            rows.add(m);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("list", rows);
        long total = p.getTotalElements();
        int uiPage = page <= 1 ? 1 : page;
        int pageSize = Math.min(200, Math.max(1, size));
        out.put("total", total);
        out.put("totalElements", total);
        out.put("page", uiPage);
        out.put("size", pageSize);
        out.put("totalPages", Math.max(1, (int) Math.ceil(total / (double) pageSize)));
        return out;
    }

    /**
     * 관리자 입금확정 — 기본은 온체인 검증 후 확정.
     * {@code force=true} 는 체인 조회 실패·미지원 네트워크 등 운영 예외용(OTP는 컨트롤러에서 검증).
     */
    public Map<String, Object> confirmDeposit(Long id, String txHash, boolean force) {
        CryptoDepositTxn txn = depositTxnRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("입금 건을 찾을 수 없습니다."));
        if (CryptoDepositTxn.ST_CONFIRMED.equals(txn.getStatus())) {
            Map<String, Object> already = new LinkedHashMap<>();
            already.put("success", true);
            already.put("status", txn.getStatus());
            already.put("id", txn.getId());
            already.put("depositTxHash", txn.getDepositTxHash());
            return already;
        }
        String hash = txHash != null ? txHash.trim() : "";
        if (hash.isBlank()) {
            throw new IllegalArgumentException("depositTxHash가 필요합니다.");
        }
        if (hash.toUpperCase(Locale.ROOT).startsWith("BUYER_ACK")
                || CryptoHttpPayoutWalletGateway.isStubHash(hash)) {
            throw new IllegalArgumentException("유효한 온체인 Tx 해시가 필요합니다.");
        }
        if (!force) {
            CryptoChainVerifyOutcome outcome = chainVerifyService.verifyByTxHash(txn, hash);
            if (!outcome.matched() || outcome.transfer() == null) {
                throw new IllegalArgumentException(outcome.message() != null ? outcome.message()
                        : "온체인 입금이 확인되지 않았습니다. 강제 확정은 OTP와 함께 forceYn=Y 를 사용하세요.");
            }
            String confirmed = outcome.transfer().txHash();
            if (confirmed == null || confirmed.isBlank()) {
                confirmed = hash;
            }
            Optional<CryptoDepositTxn> reused = depositTxnRepository.findFirstByDepositTxHashIgnoreCase(confirmed);
            if (reused.isPresent() && !reused.get().getId().equals(txn.getId())) {
                throw new IllegalArgumentException("이미 다른 주문에 사용된 Tx 해시입니다.");
            }
            return checkoutService.confirmDeposit(id, confirmed);
        }
        return checkoutService.confirmDeposit(id, hash);
    }

    /** 호환: 체인 검증 필수. */
    public Map<String, Object> confirmDeposit(Long id, String txHash) {
        return confirmDeposit(id, txHash, false);
    }

    public CryptoPayoutService payouts() {
        return payoutService;
    }

    private static String depositStatusNm(String st) {
        if (st == null) return "";
        return switch (st) {
            case CryptoDepositTxn.ST_PENDING -> "대기";
            case CryptoDepositTxn.ST_AWAITING -> "입금대기";
            case CryptoDepositTxn.ST_CONFIRMED -> "입금확정";
            case CryptoDepositTxn.ST_EXPIRED -> "만료";
            case CryptoDepositTxn.ST_FAILED -> "실패";
            default -> st;
        };
    }

    private void assignCryptoCommissionSlot(Long orgUnitId, boolean cryptoOn, boolean cryptoOnly) {
        if (orgUnitId == null) {
            return;
        }
        Optional<MerchantProfile> mpOpt = merchantProfileRepository.findByOrgUnitId(orgUnitId);
        if (mpOpt.isEmpty()) {
            return;
        }
        MerchantProfile mp = mpOpt.get();
        Map<String, Object> rs = new LinkedHashMap<>();
        String raw = mp.getRegionalSettings();
        if (raw != null && !raw.isBlank()) {
            try {
                rs.putAll(JSON.readValue(raw, new TypeReference<Map<String, Object>>() {}));
            } catch (Exception ignored) {
            }
        }
        if (cryptoOn) {
            if (!rs.containsKey("commissionCryptoFollowHq")
                    || String.valueOf(rs.getOrDefault("commissionCryptoFollowHq", "")).isBlank()) {
                rs.put("commissionCryptoFollowHq", "Y");
            }
            String hqCrypto = String.valueOf(rs.getOrDefault("hqCryptoPolicyScope", "")).trim();
            if (hqCrypto.isEmpty() || "null".equalsIgnoreCase(hqCrypto)) {
                rs.put("hqCryptoPolicyScope", CommissionFeeChannel.DEFAULT_SCOPE_CRYPTO);
            }
            rs.put("fiatCommissionSlotYn", cryptoOnly ? "N" : "Y");
        } else {
            /* 크립토 비활성 시 FIAT 슬롯 복구 — 이전 크립토전용 N이 남아 수수료관리 FIAT에서 사라지는 오류 방지 */
            rs.put("fiatCommissionSlotYn", "Y");
        }
        try {
            mp.setRegionalSettings(JSON.writeValueAsString(rs));
            merchantProfileRepository.save(mp);
        } catch (Exception ignored) {
        }
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString().trim();
    }
}
