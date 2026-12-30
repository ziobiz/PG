package com.pg.crypto.chain;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Alchemy Notify API — 수탁 주소를 Address Activity 웹훅에 등록 */
@Component
public class CryptoAlchemyNotifyClient {

    private static final Logger log = LoggerFactory.getLogger(CryptoAlchemyNotifyClient.class);
    private static final URI UPDATE_URL = URI.create("https://dashboard.alchemy.com/api/update-webhook-addresses");
    private static final int BATCH = 500;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    public int syncCustodyAddresses(String authToken, String webhookId, List<String> evmAddresses) {
        if (authToken == null || authToken.isBlank() || webhookId == null || webhookId.isBlank()) {
            return 0;
        }
        if (evmAddresses == null || evmAddresses.isEmpty()) {
            return 0;
        }
        List<String> norm = evmAddresses.stream()
                .map(CryptoAlchemyNotifyClient::normalizeEvmAddress)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .toList();
        if (norm.isEmpty()) {
            return 0;
        }
        int added = 0;
        for (int i = 0; i < norm.size(); i += BATCH) {
            List<String> chunk = norm.subList(i, Math.min(i + BATCH, norm.size()));
            try {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("webhook_id", webhookId.trim());
                body.put("addresses_to_add", chunk);
                body.put("addresses_to_remove", List.of());
                String json = objectMapper.writeValueAsString(body);
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(UPDATE_URL)
                        .timeout(Duration.ofSeconds(45))
                        .header("Content-Type", "application/json")
                        .header("X-Alchemy-Token", authToken.trim())
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(json))
                        .build();
                HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                    added += chunk.size();
                } else {
                    log.warn("Alchemy webhook address sync http={} webhookId={} body={}",
                            resp.statusCode(), webhookId, truncate(resp.body(), 400));
                }
            } catch (Exception e) {
                log.warn("Alchemy webhook address sync failed webhookId={}: {}", webhookId, e.getMessage());
            }
        }
        return added;
    }

    static String normalizeEvmAddress(String address) {
        if (address == null || address.isBlank()) {
            return "";
        }
        String a = address.trim();
        if (!a.startsWith("0x") && !a.startsWith("0X")) {
            a = "0x" + a;
        }
        return a.toLowerCase(java.util.Locale.ROOT);
    }

    private static String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max);
    }
}