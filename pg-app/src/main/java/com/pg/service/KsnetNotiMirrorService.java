package com.pg.service;

import com.pg.entity.PgTrnsctn;
import com.pg.integration.pg.PgVendor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * KSNET 서버 승인 후 NOTI {@code /noti/ksnet} 로 JSON 미러 — 노티거래내역·가맹 릴레이.
 * (결제창형은 KSNET→가맹 직접 노티가 없으므로 ICOPAY가 미러한다.)
 */
@Service
public class KsnetNotiMirrorService {

    private static final Logger log = LoggerFactory.getLogger(KsnetNotiMirrorService.class);

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${app.noti.public-base:https://noti.icopay.net}")
    private String notiPublicBase;

    public void scheduleAfterCommit(PgTrnsctn txn, boolean paid) {
        if (txn == null || !PgVendor.isKsnetFamily(txn.getVan())) {
            return;
        }
        final Map<String, Object> body = buildBody(txn, paid);
        Runnable job = () -> post(body);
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
     * ICOPAY-origin 실패(대기 만료 등) — NOTI {@code /noti/ksnet} → 가맹 callback 릴레이(HMAC).
     * 수신통보 URL({@code /noti/ksnet})로 MerchantOutbound 직송하지 않는다.
     */
    public void scheduleFailAfterCommit(PgTrnsctn txn, String outcomeReasonCode) {
        if (txn == null || !PgVendor.isKsnetFamily(txn.getVan())) {
            return;
        }
        final Map<String, Object> body = buildFailBody(txn, outcomeReasonCode);
        Runnable job = () -> post(body);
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
     * ICOPAY 후속조치(자동무효·자동환불·강제환불) 커밋 후 NOTI {@code /noti/ksnet} 로 무효·환불 통보.
     * KSNET 은 취소 웹훅이 없으므로 ICOPAY 가 상태 변경을 NOTI 에 알린다.
     *
     * @param kind {@code VOID} / {@code REFUND}
     */
    public void scheduleFollowUpAfterCommit(PgTrnsctn txn, String kind) {
        if (txn == null || !PgVendor.isKsnetFamily(txn.getVan())) {
            return;
        }
        final boolean voidLike = "VOID".equalsIgnoreCase(kind != null ? kind.trim() : "");
        final Map<String, Object> body = buildFollowUpBody(txn, voidLike);
        Runnable job = () -> post(body);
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

    Map<String, Object> buildFollowUpBody(PgTrnsctn txn, boolean voidLike) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("authyn", "X");
        body.put("trno", nz(txn.getChillTransactionId(), txn.getTrnId()));
        body.put("authno", nz(txn.getApprovalNo(), ""));
        body.put("ordno", nz(txn.getOrderNo(), ""));
        body.put("orderNo", nz(txn.getOrderNo(), ""));
        body.put("amt", txn.getAmtKrw() != null
                ? txn.getAmtKrw().stripTrailingZeros().toPlainString() : "");
        body.put("currency", nz(txn.getCurType(), "USD"));
        /* resultcd 0000 이면 NOTI 가 승인으로 오인하므로 취소 전용 코드 사용 */
        body.put("resultcd", "9998");
        body.put("Comp-Id", nz(txn.getMerchantId(), ""));
        String card = nz(txn.getCardPanDisplay(), "");
        if (!card.isBlank()) {
            body.put("cardno", card);
            body.put("cardNo", card);
            body.put("cardMasked", card);
        }
        body.put("pgKind", "ksnet");
        body.put("event", "pg.payment.status");
        body.put("status", voidLike ? "40" : "42");
        body.put("paymentStatus", voidLike ? "VOID" : "REFUNDED");
        body.put("PaymentStatus", voidLike ? "7" : "9");
        body.put("notifyChannel", "PAY_FOLLOW");
        body.put("outcomeReasonCode", voidLike ? "KSNET_VOID" : "KSNET_REFUND");
        body.put("icopay_source", "ksnet_follow_mirror");
        body.put("ts", System.currentTimeMillis());
        return body;
    }

    Map<String, Object> buildBody(PgTrnsctn txn, boolean paid) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("authyn", paid ? "O" : "X");
        body.put("trno", nz(txn.getChillTransactionId(), txn.getTrnId()));
        body.put("authno", nz(txn.getApprovalNo(), ""));
        body.put("ordno", nz(txn.getOrderNo(), ""));
        body.put("orderNo", nz(txn.getOrderNo(), ""));
        body.put("amt", txn.getAmtKrw() != null
                ? txn.getAmtKrw().stripTrailingZeros().toPlainString() : "");
        body.put("currency", nz(txn.getCurType(), "USD"));
        body.put("resultcd", paid ? "0000" : "9999");
        body.put("Comp-Id", nz(txn.getMerchantId(), ""));
        String card = nz(txn.getCardPanDisplay(), "");
        if (!card.isBlank()) {
            body.put("cardno", card);
            body.put("cardNo", card);
            body.put("cardMasked", card);
        }
        body.put("pgKind", "ksnet");
        body.put("icopay_source", "ksnet_approve_mirror");
        return body;
    }

    Map<String, Object> buildFailBody(PgTrnsctn txn, String outcomeReasonCode) {
        Map<String, Object> body = buildBody(txn, false);
        body.put("status", "99");
        body.put("paymentStatus", "FAILED");
        body.put("PaymentStatus", "1");
        body.put("notifyChannel", "PENDING_EXPIRE");
        body.put("icopay_source", "ksnet_fail_mirror");
        body.put("ts", System.currentTimeMillis());
        String code = outcomeReasonCode != null && !outcomeReasonCode.isBlank()
                ? outcomeReasonCode.trim()
                : "KSNET_PENDING_EXPIRED";
        body.put("outcomeReasonCode", code);
        if (txn.getOutcomeReason() != null && !txn.getOutcomeReason().isBlank()) {
            String or = txn.getOutcomeReason().trim();
            body.put("outcomeReason", or.length() > 500 ? or.substring(0, 500) : or);
        }
        if (txn.getTrnId() != null && !txn.getTrnId().isBlank()) {
            body.put("trnId", txn.getTrnId().trim());
        }
        return body;
    }

    /** 미러 전송 최대 시도 횟수 (1회 + 재시도 2회). 전송 실패 시 backoff 후 재시도. */
    private static final int MIRROR_MAX_ATTEMPTS = 3;
    private static final long[] MIRROR_BACKOFF_MS = {3000L, 10000L};

    /** 재시도는 요청 스레드를 막지 않도록 별도 스레드에서 수행 (daemon). */
    private static final java.util.concurrent.ScheduledExecutorService MIRROR_RETRY_POOL =
            java.util.concurrent.Executors.newScheduledThreadPool(2, r -> {
                Thread th = new Thread(r, "ksnet-noti-mirror-retry");
                th.setDaemon(true);
                return th;
            });

    private void post(Map<String, Object> body) {
        postAttempt(body, 1);
    }

    /**
     * 1회 전송 시도. 실패(네트워크 오류, 5xx)면 backoff 후 재시도, 최종 실패는 ERROR 로그로 남긴다.
     * 4xx 는 요청 자체가 거절된 것이므로 재시도하지 않고 WARN 으로 남긴다.
     */
    private void postAttempt(Map<String, Object> body, int attempt) {
        String base = notiPublicBase != null ? notiPublicBase.trim().replaceAll("/+$", "")
                : "https://noti.icopay.net";
        String url = base + "/noti/ksnet";
        String order = String.valueOf(body.getOrDefault("orderNo", ""));
        try {
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            String comp = String.valueOf(body.getOrDefault("Comp-Id", ""));
            if (!comp.isBlank()) {
                h.set("X-Icopay-Comp-Id", comp);
                h.set("X-Comp-Id", comp);
            }
            if (!order.isBlank()) {
                h.set("X-Icopay-Order-No", order);
            }
            ResponseEntity<String> res = restTemplate.postForEntity(url, new HttpEntity<>(body, h), String.class);
            log.info("KSNET NOTI mirror order={} status={} attempt={}", order, res.getStatusCode().value(), attempt);
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            log.warn("KSNET NOTI mirror rejected (no retry) order={} status={} body={}",
                    order, e.getStatusCode().value(), e.getResponseBodyAsString());
        } catch (Exception e) {
            if (attempt < MIRROR_MAX_ATTEMPTS) {
                long delay = MIRROR_BACKOFF_MS[Math.min(attempt - 1, MIRROR_BACKOFF_MS.length - 1)];
                log.warn("KSNET NOTI mirror failed, retry {}/{} in {}ms order={} reason={}",
                        attempt + 1, MIRROR_MAX_ATTEMPTS, delay, order, e.getMessage());
                MIRROR_RETRY_POOL.schedule(() -> postAttempt(body, attempt + 1), delay,
                        java.util.concurrent.TimeUnit.MILLISECONDS);
            } else {
                log.error("KSNET NOTI mirror GAVE UP after {} attempts order={} reason={}",
                        MIRROR_MAX_ATTEMPTS, order, e.getMessage());
            }
        }
    }

    private static String nz(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a.trim();
        }
        return b != null ? b : "";
    }
}
