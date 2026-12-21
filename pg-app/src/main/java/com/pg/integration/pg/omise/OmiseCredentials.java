package com.pg.integration.pg.omise;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pg.entity.PgAgency;

/**
 * Omise(Opn) API 자격증명 — ICOPAY↔Omise 1:1 (가맹 MID 미전달).
 * <ul>
 *   <li>{@code api_key} → Secret key ({@code skey_test_…} / {@code skey_…})</li>
 *   <li>{@code md5_secret_key} 또는 credentialsExtra {@code publicKey} → Public key ({@code pkey_test_…})</li>
 *   <li>{@code endpoint_api} → API base (기본 {@code https://api.omise.co})</li>
 *   <li>credentialsExtra {@code webhookSecret} → Dashboard Webhooks signing secret (Base64)</li>
 *   <li>테스트/라이브는 키의 {@code _test_} 또는 {@code sandbox_yn} 으로 판별</li>
 * </ul>
 */
public final class OmiseCredentials {

    public static final String DEFAULT_API = "https://api.omise.co";
    public static final String DEFAULT_VAULT = "https://vault.omise.co";
    public static final String OMISE_JS = "https://cdn.omise.co/omise.js";

    private static final ObjectMapper OM = new ObjectMapper();

    private final String secretKey;
    private final String publicKey;
    private final String webhookSecret;
    private final boolean sandbox;
    private final String apiBase;
    private final String vaultBase;
    private final String jsSdkUrl;

    public OmiseCredentials(String secretKey, String publicKey, String webhookSecret, boolean sandbox,
                            String apiBase, String vaultBase, String jsSdkUrl) {
        this.secretKey = nz(secretKey);
        this.publicKey = nz(publicKey);
        this.webhookSecret = nz(webhookSecret);
        this.sandbox = sandbox;
        String api = nz(apiBase);
        this.apiBase = (api.isBlank() ? DEFAULT_API : api).replaceAll("/+$", "");
        String vault = nz(vaultBase);
        this.vaultBase = (vault.isBlank() ? DEFAULT_VAULT : vault).replaceAll("/+$", "");
        this.jsSdkUrl = nz(jsSdkUrl).isEmpty() ? OMISE_JS : nz(jsSdkUrl);
    }

    public static OmiseCredentials fromAgency(PgAgency agency) {
        if (agency == null) {
            return new OmiseCredentials("", "", "", true, DEFAULT_API, DEFAULT_VAULT, OMISE_JS);
        }
        String secret = nz(agency.getApiKey());
        String pub = nz(agency.getMd5SecretKey());
        String api = nz(agency.getEndpointApi());
        String vault = "";
        String jsUrl = "";
        String webhook = "";
        String extra = agency.getCredentialsExtraJson();
        if (extra != null && !extra.isBlank()) {
            try {
                JsonNode n = OM.readTree(extra);
                if (pub.isBlank()) {
                    pub = text(n, "publicKey", "public_key", "pkey", "pk");
                }
                if (secret.isBlank()) {
                    secret = text(n, "secretKey", "secret_key", "skey", "sk");
                }
                webhook = text(n, "webhookSecret", "webhook_secret", "signingSecret");
                vault = text(n, "vaultUrl", "vault_url", "vaultBase");
                jsUrl = text(n, "jsSdkUrl", "js_sdk_url", "omiseJsUrl");
            } catch (Exception ignored) {
                /* column fallbacks */
            }
        }
        boolean sandbox = !"N".equalsIgnoreCase(nz(agency.getSandboxYn()));
        if (secret.contains("_test_") || pub.contains("_test_")) {
            sandbox = true;
        }
        if (api.isBlank()) {
            api = DEFAULT_API;
        }
        return new OmiseCredentials(secret, pub, webhook, sandbox, api, vault, jsUrl);
    }

    public boolean isUsable() {
        return !secretKey.isBlank() && !publicKey.isBlank();
    }

    public boolean isApiUsable() {
        return !secretKey.isBlank();
    }

    public String secretKey() {
        return secretKey;
    }

    public String publicKey() {
        return publicKey;
    }

    public String webhookSecret() {
        return webhookSecret;
    }

    public boolean sandbox() {
        return sandbox;
    }

    public String apiBase() {
        return apiBase;
    }

    public String vaultBase() {
        return vaultBase;
    }

    public String jsSdkUrl() {
        return jsSdkUrl;
    }

    private static String text(JsonNode n, String... keys) {
        if (n == null || keys == null) {
            return "";
        }
        for (String k : keys) {
            if (k == null) {
                continue;
            }
            JsonNode v = n.get(k);
            if (v != null && !v.isNull() && v.isValueNode()) {
                String s = v.asText("");
                if (s != null && !s.isBlank()) {
                    return s.trim();
                }
            }
        }
        return "";
    }

    private static String nz(String s) {
        return s == null ? "" : s.trim();
    }
}
