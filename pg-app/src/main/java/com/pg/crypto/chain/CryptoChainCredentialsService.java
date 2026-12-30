package com.pg.crypto.chain;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pg.entity.HqApiConfig;
import com.pg.repository.HqApiConfigRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * 온체인 입금 감시 자격증명 — 본사 DB(크립토설정) 우선, 없으면 환경변수·yml.
 */
@Service
public class CryptoChainCredentialsService {

    private final HqApiConfigRepository hqApiConfigRepository;
    private final ObjectMapper objectMapper;

    @Value("${pg.crypto.chain.enabled:true}")
    private boolean ymlEnabled;

    @Value("${pg.crypto.chain.alchemy-api-key:}")
    private String ymlAlchemyApiKey;

    @Value("${pg.crypto.chain.trongrid-api-key:}")
    private String ymlTrongridApiKey;

    @Value("${pg.crypto.chain.helius-api-key:}")
    private String ymlHeliusApiKey;

    @Value("${pg.crypto.chain.tonapi-api-key:}")
    private String ymlTonApiKey;

    @Value("${pg.crypto.chain.nearblocks-api-key:}")
    private String ymlNearBlocksApiKey;

    @Value("${pg.crypto.chain.trongrid-base-url:https://api.trongrid.io}")
    private String ymlTrongridBaseUrl;

    public CryptoChainCredentialsService(HqApiConfigRepository hqApiConfigRepository, ObjectMapper objectMapper) {
        this.hqApiConfigRepository = hqApiConfigRepository;
        this.objectMapper = objectMapper;
    }

    private Optional<HqApiConfig> hqRow() {
        return hqApiConfigRepository.findAll().stream().findFirst();
    }

    public boolean isWatchEnabled() {
        Optional<HqApiConfig> row = hqApiConfigRepository.findAll().stream().findFirst();
        if (row.isPresent()) {
            String yn = row.get().getCryptoChainWatchEnabledYn();
            if (yn != null && !yn.isBlank()) {
                return "Y".equalsIgnoreCase(yn.trim());
            }
        }
        return ymlEnabled;
    }

    public String alchemyApiKey() {
        Optional<HqApiConfig> row = hqApiConfigRepository.findAll().stream().findFirst();
        if (row.isPresent()) {
            String k = row.get().getCryptoAlchemyApiKey();
            if (k != null && !k.isBlank()) {
                return k.trim();
            }
        }
        return nz(ymlAlchemyApiKey);
    }

    public String trongridApiKey() {
        Optional<HqApiConfig> row = hqApiConfigRepository.findAll().stream().findFirst();
        if (row.isPresent()) {
            String k = row.get().getCryptoTrongridApiKey();
            if (k != null && !k.isBlank()) {
                return k.trim();
            }
        }
        return nz(ymlTrongridApiKey);
    }

    public String trongridBaseUrl() {
        return ymlTrongridBaseUrl != null && !ymlTrongridBaseUrl.isBlank()
                ? ymlTrongridBaseUrl.trim()
                : "https://api.trongrid.io";
    }

    public String heliusApiKey() {
        Optional<HqApiConfig> row = hqApiConfigRepository.findAll().stream().findFirst();
        if (row.isPresent()) {
            String k = row.get().getCryptoHeliusApiKey();
            if (k != null && !k.isBlank()) {
                return k.trim();
            }
        }
        return nz(ymlHeliusApiKey);
    }

    public boolean hasAlchemyKey() {
        String k = alchemyApiKey();
        return k != null && !k.isBlank();
    }

    public boolean hasTrongridKey() {
        String k = trongridApiKey();
        return k != null && !k.isBlank();
    }

    public boolean hasHeliusKey() {
        String k = heliusApiKey();
        return k != null && !k.isBlank();
    }

    public String tonApiKey() {
        Optional<HqApiConfig> row = hqApiConfigRepository.findAll().stream().findFirst();
        if (row.isPresent()) {
            String k = row.get().getCryptoTonapiApiKey();
            if (k != null && !k.isBlank()) {
                return k.trim();
            }
        }
        return nz(ymlTonApiKey);
    }

    public String nearBlocksApiKey() {
        Optional<HqApiConfig> row = hqApiConfigRepository.findAll().stream().findFirst();
        if (row.isPresent()) {
            String k = row.get().getCryptoNearblocksApiKey();
            if (k != null && !k.isBlank()) {
                return k.trim();
            }
        }
        return nz(ymlNearBlocksApiKey);
    }

    public boolean hasTonApiKey() {
        String k = tonApiKey();
        return k != null && !k.isBlank();
    }

    public boolean hasNearBlocksKey() {
        String k = nearBlocksApiKey();
        return k != null && !k.isBlank();
    }

    /** HQ 저장값만 (env 폴백 제외) — 화면 표시용. */
    public String hqAlchemyApiKeyRaw() {
        return hqApiConfigRepository.findAll().stream().findFirst()
                .map(HqApiConfig::getCryptoAlchemyApiKey)
                .map(s -> s != null ? s.trim() : "")
                .orElse("");
    }

    public String hqTrongridApiKeyRaw() {
        return hqApiConfigRepository.findAll().stream().findFirst()
                .map(HqApiConfig::getCryptoTrongridApiKey)
                .map(s -> s != null ? s.trim() : "")
                .orElse("");
    }

    public String hqHeliusApiKeyRaw() {
        return hqApiConfigRepository.findAll().stream().findFirst()
                .map(HqApiConfig::getCryptoHeliusApiKey)
                .map(s -> s != null ? s.trim() : "")
                .orElse("");
    }

    public String hqTonApiKeyRaw() {
        return hqApiConfigRepository.findAll().stream().findFirst()
                .map(HqApiConfig::getCryptoTonapiApiKey)
                .map(s -> s != null ? s.trim() : "")
                .orElse("");
    }

    public String hqNearBlocksApiKeyRaw() {
        return hqApiConfigRepository.findAll().stream().findFirst()
                .map(HqApiConfig::getCryptoNearblocksApiKey)
                .map(s -> s != null ? s.trim() : "")
                .orElse("");
    }

    public boolean isWebhookFastEnabled() {
        Optional<HqApiConfig> row = hqRow();
        if (row.isPresent()) {
            String yn = row.get().getCryptoChainWebhookFastYn();
            if (yn != null && !yn.isBlank()) {
                return "Y".equalsIgnoreCase(yn.trim());
            }
        }
        return true;
    }

    public String alchemyWebhookSigningKey() {
        return hqRow().map(HqApiConfig::getCryptoAlchemyWebhookSigningKey).map(CryptoChainCredentialsService::nz).orElse("");
    }

    public String alchemyNotifyAuthToken() {
        return hqRow().map(HqApiConfig::getCryptoAlchemyNotifyAuthToken).map(CryptoChainCredentialsService::nz).orElse("");
    }

    public String heliusWebhookAuthSecret() {
        return hqRow().map(HqApiConfig::getCryptoHeliusWebhookAuthSecret).map(CryptoChainCredentialsService::nz).orElse("");
    }

    public Map<String, String> alchemyWebhookIdsByNetwork() {
        String raw = hqRow().map(HqApiConfig::getCryptoAlchemyWebhookIdsJson).orElse("");
        if (raw == null || raw.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            Map<String, String> parsed = objectMapper.readValue(raw.trim(), new TypeReference<>() {});
            Map<String, String> out = new LinkedHashMap<>();
            if (parsed != null) {
                parsed.forEach((k, v) -> {
                    if (k != null && v != null && !v.isBlank()) {
                        out.put(k.trim().toUpperCase(Locale.ROOT), v.trim());
                    }
                });
            }
            return out;
        } catch (Exception ignored) {
            return Collections.emptyMap();
        }
    }

    public String hqWatchEnabledYn() {
        Optional<HqApiConfig> row = hqRow();
        if (row.isPresent()) {
            String yn = row.get().getCryptoChainWatchEnabledYn();
            if (yn != null && !yn.isBlank()) {
                return "Y".equalsIgnoreCase(yn.trim()) ? "Y" : "N";
            }
        }
        return ymlEnabled ? "Y" : "N";
    }

    private static String nz(String s) {
        return s == null ? "" : s.trim();
    }

    public static String maskKey(String key) {
        if (key == null || key.isBlank()) {
            return "";
        }
        String k = key.trim();
        if (k.length() <= 6) {
            return "••••";
        }
        return "••••" + k.substring(k.length() - 4);
    }

    public static boolean looksLikeMaskedPlaceholder(String v) {
        if (v == null) {
            return false;
        }
        String s = v.trim();
        return s.startsWith("••••") || s.equalsIgnoreCase("(unchanged)")
                || s.toLowerCase(Locale.ROOT).contains("unchanged");
    }
}
