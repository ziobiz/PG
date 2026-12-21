package com.pg.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pg.entity.PgNotifyInbound;
import com.pg.entity.PgTrnsctn;
import com.pg.integration.pg.PgVendor;
import com.pg.integration.pg.notify.NotifyIdempotencyLock;
import com.pg.integration.pg.notify.PgNotifyInboundTxnHandler;
import com.pg.repository.PgTrnsctnRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

/**
 * NOTI {@code /noti/omise} → ICOPAY ingress 비동기 보완 적재.
 */
@Service
public class OmiseNotifyToTrnsctnService implements PgNotifyInboundTxnHandler {

    private static final Logger log = LoggerFactory.getLogger(OmiseNotifyToTrnsctnService.class);

    private final PgTrnsctnRepository pgTrnsctnRepository;
    private final NotifyIdempotencyLock notifyIdempotencyLock;
    private final OmiseSaleRecordService omiseSaleRecordService;
    private final MerchantOutboundNotifyService merchantOutboundNotifyService;
    private final ObjectMapper objectMapper;

    public OmiseNotifyToTrnsctnService(PgTrnsctnRepository pgTrnsctnRepository,
                                       NotifyIdempotencyLock notifyIdempotencyLock,
                                       OmiseSaleRecordService omiseSaleRecordService,
                                       MerchantOutboundNotifyService merchantOutboundNotifyService,
                                       ObjectMapper objectMapper) {
        this.pgTrnsctnRepository = pgTrnsctnRepository;
        this.notifyIdempotencyLock = notifyIdempotencyLock;
        this.omiseSaleRecordService = omiseSaleRecordService;
        this.merchantOutboundNotifyService = merchantOutboundNotifyService;
        this.objectMapper = objectMapper;
    }

    @Override
    public int order() {
        return -16;
    }

    @Override
    @Transactional
    public boolean tryRecord(PgNotifyInbound in, String notifyChannel) {
        if (in == null || in.getRawBody() == null || in.getRawBody().isBlank()) {
            return false;
        }
        String target = in.getNotifyTargetCode() != null ? in.getNotifyTargetCode().trim() : "";
        JsonNode root;
        try {
            root = objectMapper.readTree(in.getRawBody());
        } catch (Exception e) {
            return false;
        }
        if (!PgVendor.isOmiseVendorCode(target) && !looksLike(root)) {
            return false;
        }
        JsonNode charge = root.path("data");
        if (charge.path("object").isObject()) {
            charge = charge.path("object");
        }
        String orderNo = "";
        if (charge.has("metadata") && charge.get("metadata").has("icopay_ref")) {
            orderNo = charge.get("metadata").get("icopay_ref").asText("").trim();
        }
        String chargeId = text(charge, "id");
        String status = text(charge, "status");
        String key = text(root, "key").toLowerCase(Locale.ROOT);
        if (charge.path("paid").asBoolean(false) || key.contains("complete")) {
            if ("successful".equalsIgnoreCase(status) || charge.path("paid").asBoolean(false)) {
                status = "successful";
            }
        }
        if (key.contains("fail")) {
            status = "failed";
        }
        String comp = in.getMerchantId() != null ? in.getMerchantId().trim() : "";
        if (comp.isBlank() && !chargeId.isBlank()) {
            Optional<PgTrnsctn> t = pgTrnsctnRepository.findFirstByChillTransactionIdOrderByCreatedAtDesc(chargeId);
            if (t.isPresent() && PgVendor.isOmiseFamily(t.get().getVan())) {
                comp = t.get().getMerchantId() != null ? t.get().getMerchantId() : "";
                if (orderNo.isBlank()) {
                    orderNo = t.get().getOrderNo() != null ? t.get().getOrderNo() : "";
                }
            }
        }
        if (comp.isBlank() && !orderNo.isBlank()) {
            Optional<PgTrnsctn> t = com.pg.util.PgTrnsctnOrderLookup.findByOrderNoOrPayNo(pgTrnsctnRepository, orderNo);
            if (t.isPresent() && PgVendor.isOmiseFamily(t.get().getVan())) {
                comp = t.get().getMerchantId() != null ? t.get().getMerchantId() : "";
                orderNo = t.get().getOrderNo() != null ? t.get().getOrderNo() : orderNo;
            }
        }
        if (orderNo.isBlank() || comp.isBlank()) {
            return true;
        }
        notifyIdempotencyLock.lock("OMISE", "ORD:" + comp + "|" + orderNo + "|" + chargeId);
        Optional<PgTrnsctn> updated = omiseSaleRecordService.applyChargeOutcome(orderNo, comp, chargeId, status, chargeId);
        updated.ifPresent(t -> {
            try {
                merchantOutboundNotifyService.scheduleAfterTxnCommit(t, in, notifyChannel);
            } catch (Exception e) {
                log.warn("OMISE async merchant notify: {}", e.getMessage());
            }
        });
        return true;
    }

    private static boolean looksLike(JsonNode root) {
        String key = text(root, "key");
        return key.startsWith("charge.")
                || ("event".equalsIgnoreCase(text(root, "object"))
                && "charge".equals(root.path("data").path("object").asText("")));
    }

    private static String text(JsonNode n, String field) {
        if (n == null || field == null) {
            return "";
        }
        JsonNode v = n.get(field);
        return v != null && !v.isNull() && v.isValueNode() ? v.asText("").trim() : "";
    }
}
