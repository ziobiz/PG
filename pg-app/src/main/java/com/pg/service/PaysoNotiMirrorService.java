package com.pg.service;

import com.pg.entity.PgTrnsctn;
import com.pg.integration.pg.PgVendor;
import com.pg.noti.NotiProvisionClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PAYSO Void API·포털 무효 후 ICOPAY 후속조치 시 NOTI {@code /noti/payso} 로 통합 통보.
 * <p>공식 Web API Guideline: postbackUrl 은 <strong>successful payment</strong> 용이며,
 * Void API 응답에 Post Back 재송 규정이 없다. 따라서 관리자 무효/환불 반영 후
 * ICOPAY 가 NOTI(가맹 릴레이)로 무효·환불 상태를 보낸다.
 */
@Service
public class PaysoNotiMirrorService {

    private static final Logger log = LoggerFactory.getLogger(PaysoNotiMirrorService.class);

    public static final String NOTI_WEBHOOK_PATH = "/noti/payso";
    public static final String SOURCE_PAY_FOLLOW = "payso_pay_follow";
    public static final String SOURCE_FAIL_MIRROR = "payso_fail_mirror";

    private final HqNotifyEnvService hqNotifyEnvService;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ConcurrentHashMap<String, Long> recentlyMirrored = new ConcurrentHashMap<>();

    public PaysoNotiMirrorService(HqNotifyEnvService hqNotifyEnvService) {
        this.hqNotifyEnvService = hqNotifyEnvService;
    }

    /**
     * ICOPAY-origin 실패(대기 만료 등) — NOTI {@code /noti/payso} → 가맹 callback 릴레이(HMAC).
     */
    public void scheduleFailMirrorAfterCommit(PgTrnsctn txn, String outcomeReasonCode) {
        if (txn == null || !PgVendor.isPaysoFamily(txn.getVan())) {
            return;
        }
        if (txn.getOrderNo() == null || txn.getOrderNo().isBlank()) {
            return;
        }
        final String orderNo = txn.getOrderNo().trim();
        final String compId = txn.getMerchantId() != null ? txn.getMerchantId().trim() : "";
        final String trnId = txn.getTrnId() != null ? txn.getTrnId().trim() : "";
        final String pgTxnId = firstNonBlank(txn.getChillTransactionId(), txn.getPayNo(), trnId);
        final String amount = txn.getAmtKrw() != null
                ? txn.getAmtKrw().stripTrailingZeros().toPlainString() : "";
        final String currency = txn.getCurType() != null ? txn.getCurType().trim() : "THB";
        final String code = outcomeReasonCode != null && !outcomeReasonCode.isBlank()
                ? outcomeReasonCode.trim() : "PAYSO_PENDING_EXPIRED";
        final String outcomeReason = txn.getOutcomeReason() != null ? txn.getOutcomeReason().trim() : "";

        Runnable job = () -> mirrorFailToNoti(orderNo, compId, trnId, pgTxnId, amount, currency,
                code, outcomeReason);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    job.run();
                }
            });
        } else {
            job.run();
        }
    }

    /**
     * 커밋 후 NOTI 로 무효·환불 통합 JSON POST.
     *
     * @param kind {@code VOID} / {@code REFUND}
     */
    public void scheduleFollowUpMirrorAfterCommit(PgTrnsctn txn, String kind) {
        if (txn == null || !PgVendor.isPaysoFamily(txn.getVan())) {
            return;
        }
        if (txn.getOrderNo() == null || txn.getOrderNo().isBlank()) {
            return;
        }
        final String orderNo = txn.getOrderNo().trim();
        final String compId = txn.getMerchantId() != null ? txn.getMerchantId().trim() : "";
        final String trnId = txn.getTrnId() != null ? txn.getTrnId().trim() : "";
        final String pgTxnId = firstNonBlank(txn.getChillTransactionId(), txn.getPayNo(), trnId);
        final String amount = txn.getAmtKrw() != null
                ? txn.getAmtKrw().stripTrailingZeros().toPlainString() : "";
        final String currency = txn.getCurType() != null ? txn.getCurType().trim() : "THB";
        final String status = txn.getStatus() != null ? txn.getStatus().trim() : "";
        final String kindNorm = normalizeKind(kind, status);
        final String outcomeCode = txn.getOutcomeReasonCode() != null
                ? txn.getOutcomeReasonCode().trim() : "";
        final String outcomeReason = txn.getOutcomeReason() != null
                ? txn.getOutcomeReason().trim() : "";

        Runnable job = () -> mirrorFollowUpToNoti(orderNo, compId, trnId, pgTxnId, amount, currency,
                status, kindNorm, outcomeCode, outcomeReason, false, SOURCE_PAY_FOLLOW);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    job.run();
                }
            });
        } else {
            job.run();
        }
    }

    Map<String, Object> mirrorFailToNoti(String orderNo, String compId, String trnId, String pgTxnId,
                                         String amount, String currency,
                                         String outcomeCode, String outcomeReason) {
        Map<String, Object> result = new LinkedHashMap<>();
        String dedupeKey = (orderNo != null ? orderNo : "") + "|FAIL|" + (outcomeCode != null ? outcomeCode : "");
        long now = System.currentTimeMillis();
        Long prev = recentlyMirrored.putIfAbsent(dedupeKey, now);
        if (prev != null && now - prev < 120_000L) {
            result.put("success", false);
            result.put("errorCode", "DEDUPE_SKIP");
            return result;
        }
        recentlyMirrored.put(dedupeKey, now);

        String notiBase = NotiProvisionClient.defaultBaseUrlIfBlank(
                hqNotifyEnvService.getOrCreate().getNotiProvisionBaseUrl());
        String url = trimSlash(notiBase) + NOTI_WEBHOOK_PATH;
        result.put("notiUrl", url);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("event", "pg.payment.status");
        body.put("orderNo", orderNo != null ? orderNo : "");
        body.put("status", "99");
        body.put("paymentStatus", "FAILED");
        body.put("PaymentStatus", "1");
        body.put("amount", amount != null ? amount : "");
        body.put("currency", currency != null && !currency.isBlank() ? currency : "THB");
        body.put("notifyChannel", "PENDING_EXPIRE");
        body.put("ts", System.currentTimeMillis());
        body.put("icopay_source", SOURCE_FAIL_MIRROR);
        body.put("outcomeReasonCode",
                outcomeCode != null && !outcomeCode.isBlank() ? outcomeCode : "PAYSO_PENDING_EXPIRED");
        if (trnId != null && !trnId.isBlank()) {
            body.put("trnId", trnId);
        }
        if (pgTxnId != null && !pgTxnId.isBlank()) {
            body.put("pgTxnId", pgTxnId);
            body.put("transactionId", pgTxnId);
        }
        if (compId != null && !compId.isBlank()) {
            body.put("compId", compId);
            body.put("Comp-Id", compId);
            body.put("merchantId", compId);
        }
        if (outcomeReason != null && !outcomeReason.isBlank()) {
            String or = outcomeReason.length() > 500 ? outcomeReason.substring(0, 500) : outcomeReason;
            body.put("outcomeReason", or);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Icopay-Payso-Mirror", SOURCE_FAIL_MIRROR);
        if (compId != null && !compId.isBlank()) {
            headers.set("X-Icopay-Comp-Id", compId);
            headers.set("X-Comp-Id", compId);
        }
        if (orderNo != null && !orderNo.isBlank()) {
            headers.set("X-Icopay-Order-No", orderNo);
        }
        String apiKey = hqNotifyEnvService.getOrCreate().getNotiProvisionApiKey();
        if (apiKey != null && !apiKey.isBlank()) {
            headers.set("X-Api-Key", apiKey.trim());
        }

        try {
            ResponseEntity<String> resp = restTemplate.postForEntity(
                    url, new HttpEntity<>(body, headers), String.class);
            int http = resp.getStatusCode().value();
            log.info("PAYSO NOTI fail mirror order={} code={} http={} noti={}",
                    orderNo, outcomeCode, http, url);
            result.put("success", http >= 200 && http < 400);
            result.put("httpStatus", http);
            return result;
        } catch (Exception e) {
            log.warn("PAYSO NOTI fail mirror 실패 order={} code={}: {}",
                    orderNo, outcomeCode, e.getMessage());
            result.put("success", false);
            result.put("errorCode", "NOTI_POST_FAILED");
            result.put("message", e.getMessage());
            return result;
        }
    }

    Map<String, Object> mirrorFollowUpToNoti(String orderNo, String compId, String trnId, String pgTxnId,
                                            String amount, String currency, String status, String kind,
                                            String outcomeCode, String outcomeReason,
                                            boolean force, String icopaySource) {
        Map<String, Object> result = new LinkedHashMap<>();
        String kindNorm = normalizeKind(kind, status);
        String dedupeKey = (orderNo != null ? orderNo : "") + "|" + kindNorm;
        long now = System.currentTimeMillis();
        if (!force) {
            Long prev = recentlyMirrored.putIfAbsent(dedupeKey, now);
            if (prev != null && now - prev < 120_000L) {
                result.put("success", false);
                result.put("errorCode", "DEDUPE_SKIP");
                return result;
            }
        }
        recentlyMirrored.put(dedupeKey, now);

        String notiBase = NotiProvisionClient.defaultBaseUrlIfBlank(
                hqNotifyEnvService.getOrCreate().getNotiProvisionBaseUrl());
        String url = trimSlash(notiBase) + NOTI_WEBHOOK_PATH;
        result.put("notiUrl", url);

        boolean voidLike = "VOID".equals(kindNorm);
        String st = status != null && !status.isBlank() ? status.trim()
                : (voidLike ? "40" : "42");
        String paymentStatus = voidLike ? "VOID" : "REFUNDED";
        /* ChillPay 호환 PaymentStatus — NOTI 무효·환불 이력 매칭 */
        String chillPs = voidLike ? "7" : "9";

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("event", "pg.payment.status");
        body.put("orderNo", orderNo != null ? orderNo : "");
        body.put("status", st);
        body.put("paymentStatus", paymentStatus);
        body.put("PaymentStatus", chillPs);
        body.put("amount", amount != null ? amount : "");
        body.put("currency", currency != null && !currency.isBlank() ? currency : "THB");
        body.put("notifyChannel", "PAY_FOLLOW");
        body.put("ts", System.currentTimeMillis());
        body.put("icopay_source", icopaySource != null ? icopaySource : SOURCE_PAY_FOLLOW);
        if (trnId != null && !trnId.isBlank()) {
            body.put("trnId", trnId);
        }
        if (pgTxnId != null && !pgTxnId.isBlank()) {
            body.put("pgTxnId", pgTxnId);
            body.put("transactionId", pgTxnId);
        }
        if (compId != null && !compId.isBlank()) {
            body.put("compId", compId);
            body.put("Comp-Id", compId);
            body.put("merchantId", compId);
        }
        if (outcomeCode != null && !outcomeCode.isBlank()) {
            body.put("outcomeReasonCode", outcomeCode);
        } else {
            body.put("outcomeReasonCode", voidLike ? "PAYSO_VOID" : "PAYSO_REFUND");
        }
        if (outcomeReason != null && !outcomeReason.isBlank()) {
            String or = outcomeReason.length() > 500 ? outcomeReason.substring(0, 500) : outcomeReason;
            body.put("outcomeReason", or);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Icopay-Payso-Mirror", icopaySource != null ? icopaySource : SOURCE_PAY_FOLLOW);
        if (compId != null && !compId.isBlank()) {
            headers.set("X-Icopay-Comp-Id", compId);
            headers.set("X-Comp-Id", compId);
        }
        if (orderNo != null && !orderNo.isBlank()) {
            headers.set("X-Icopay-Order-No", orderNo);
        }
        String apiKey = hqNotifyEnvService.getOrCreate().getNotiProvisionApiKey();
        if (apiKey != null && !apiKey.isBlank()) {
            headers.set("X-Api-Key", apiKey.trim());
        }

        try {
            ResponseEntity<String> resp = restTemplate.postForEntity(
                    url, new HttpEntity<>(body, headers), String.class);
            int http = resp.getStatusCode().value();
            log.info("PAYSO NOTI follow-up mirror order={} kind={} http={} noti={}",
                    orderNo, kindNorm, http, url);
            result.put("success", http >= 200 && http < 400);
            result.put("httpStatus", http);
            return result;
        } catch (Exception e) {
            log.warn("PAYSO NOTI follow-up mirror 실패 order={} kind={}: {}",
                    orderNo, kindNorm, e.getMessage());
            result.put("success", false);
            result.put("errorCode", "NOTI_POST_FAILED");
            result.put("message", e.getMessage());
            return result;
        }
    }

    private static String normalizeKind(String kind, String status) {
        String k = kind != null ? kind.trim().toUpperCase(Locale.ROOT) : "";
        if ("VOID".equals(k) || "REFUND".equals(k)) {
            return k;
        }
        String st = status != null ? status.trim() : "";
        if ("40".equals(st) || "41".equals(st) || "21".equals(st)) {
            return "VOID";
        }
        return "REFUND";
    }

    private static String firstNonBlank(String... vals) {
        if (vals == null) {
            return "";
        }
        for (String v : vals) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return "";
    }

    private static String trimSlash(String s) {
        if (s == null) {
            return "";
        }
        String t = s.trim();
        while (t.endsWith("/")) {
            t = t.substring(0, t.length() - 1);
        }
        return t;
    }
}
