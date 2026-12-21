package com.pg.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pg.dto.NotifyReceiveOutcome;
import com.pg.entity.PgTrnsctn;
import com.pg.integration.pg.PgVendor;
import com.pg.repository.PgTrnsctnRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Omise 웹훅 동기 ACK — NOTI → {@code …/pg-notify/{token}/OMISE}.
 */
@Service
public class OmiseCallbackService {

    private static final Logger log = LoggerFactory.getLogger(OmiseCallbackService.class);

    private final HqNotifyEnvService hqNotifyEnvService;
    private final OmiseSaleRecordService omiseSaleRecordService;
    private final PgTrnsctnRepository pgTrnsctnRepository;
    private final ObjectMapper objectMapper;

    public OmiseCallbackService(HqNotifyEnvService hqNotifyEnvService,
                                OmiseSaleRecordService omiseSaleRecordService,
                                PgTrnsctnRepository pgTrnsctnRepository,
                                ObjectMapper objectMapper) {
        this.hqNotifyEnvService = hqNotifyEnvService;
        this.omiseSaleRecordService = omiseSaleRecordService;
        this.pgTrnsctnRepository = pgTrnsctnRepository;
        this.objectMapper = objectMapper;
    }

    public Optional<NotifyReceiveOutcome> tryHandleSyncCallback(String pathToken,
                                                                String notifyTargetCode,
                                                                String rawBody,
                                                                String clientIp,
                                                                HttpServletRequest request) {
        if (rawBody == null || rawBody.isBlank()) {
            return Optional.empty();
        }
        String target = notifyTargetCode != null ? notifyTargetCode.trim().toUpperCase(Locale.ROOT) : "";
        boolean looksPath = PgVendor.isOmiseVendorCode(target);
        JsonNode root;
        try {
            root = objectMapper.readTree(rawBody);
        } catch (Exception e) {
            return Optional.empty();
        }
        if (!looksPath && !looksLikeOmiseEvent(root)) {
            return Optional.empty();
        }
        String expected = hqNotifyEnvService.getOrCreate().getIngressToken();
        if (expected == null || pathToken == null || !expected.equals(pathToken.trim())) {
            return Optional.of(NotifyReceiveOutcome.json("{\"ok\":false,\"error\":\"unauthorized\"}", HttpStatus.UNAUTHORIZED));
        }
        return Optional.of(handleEvent(root, clientIp));
    }

    @Transactional
    protected NotifyReceiveOutcome handleEvent(JsonNode root, String clientIp) {
        String key = text(root, "key").toLowerCase(Locale.ROOT);
        JsonNode charge = root.path("data");
        if (charge.has("object") && "charge".equalsIgnoreCase(charge.path("object").asText(""))) {
            /* data is the charge object */
        } else if (charge.path("object").isObject()) {
            charge = charge.path("object");
        }
        String chargeId = text(charge, "id");
        String status = text(charge, "status");
        String icopayRef = "";
        if (charge.has("metadata") && charge.get("metadata").has("icopay_ref")) {
            icopayRef = charge.get("metadata").get("icopay_ref").asText("").trim();
        }
        boolean paid = charge.path("paid").asBoolean(false)
                || "successful".equalsIgnoreCase(status);
        if (key.contains("fail")) {
            status = "failed";
            paid = false;
        } else if (paid) {
            status = "successful";
        }

        String orderHint = icopayRef;
        String compId = "";
        if (!chargeId.isBlank()) {
            Optional<PgTrnsctn> byChill = pgTrnsctnRepository.findFirstByChillTransactionIdOrderByCreatedAtDesc(chargeId);
            if (byChill.isPresent() && PgVendor.isOmiseFamily(byChill.get().getVan())) {
                compId = nz(byChill.get().getMerchantId());
                if (orderHint.isBlank()) {
                    orderHint = nz(byChill.get().getOrderNo());
                }
            }
        }
        if (compId.isBlank() && !icopayRef.isBlank()) {
            Optional<PgTrnsctn> byPay = pgTrnsctnRepository.findFirstByPayNoOrderByCreatedAtDesc(icopayRef);
            if (byPay.isPresent() && PgVendor.isOmiseFamily(byPay.get().getVan())) {
                compId = nz(byPay.get().getMerchantId());
                orderHint = nz(byPay.get().getOrderNo());
            }
        }
        if (!compId.isBlank() && !orderHint.isBlank()) {
            omiseSaleRecordService.applyChargeOutcome(orderHint, compId, chargeId, status, chargeId);
        } else {
            log.warn("OMISE webhook unresolved chargeId={} key={} ip={}", chargeId, key, clientIp);
        }

        Map<String, String> headers = new LinkedHashMap<>();
        if (!compId.isBlank()) {
            headers.put("X-Icopay-Comp-Id", compId);
        }
        if (!orderHint.isBlank()) {
            headers.put("X-Icopay-Order-No", orderHint);
        }
        String bodyJson;
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("ok", true);
            body.put("pg", PgVendor.OMISE);
            body.put("key", key);
            body.put("chargeId", chargeId);
            body.put("orderNo", orderHint);
            bodyJson = objectMapper.writeValueAsString(body);
        } catch (Exception e) {
            bodyJson = "{\"ok\":true}";
        }
        return NotifyReceiveOutcome.json(bodyJson, HttpStatus.OK, headers);
    }

    private static boolean looksLikeOmiseEvent(JsonNode root) {
        if (root == null) {
            return false;
        }
        String obj = text(root, "object");
        String key = text(root, "key").toLowerCase(Locale.ROOT);
        if ("event".equalsIgnoreCase(obj) && key.startsWith("charge.")) {
            return true;
        }
        return "charge".equalsIgnoreCase(obj) && text(root, "id").startsWith("chrg_");
    }

    private static String text(JsonNode n, String field) {
        if (n == null || field == null) {
            return "";
        }
        JsonNode v = n.get(field);
        return v != null && !v.isNull() && v.isValueNode() ? v.asText("").trim() : "";
    }

    private static String nz(String s) {
        return s == null ? "" : s.trim();
    }
}
