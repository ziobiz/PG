package com.pg.service;

import com.pg.entity.PgTrnsctn;
import com.pg.integration.pg.PgVendor;
import com.pg.repository.PgTrnsctnRepository;
import com.pg.util.TxnOutcomeReasonApplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 전 PG 공통 — 요청(08)이 {@code staleMinutes} 경과해도 승인·웹훅이 없으면 실패(99)로 전환하고 처리사유를 남긴다.
 * OMSPAY는 기존처럼 OMS 상태 조회 후 미완료일 때만 실패. PAYSO·KSNET·기타 URL/인라인 대기는 로컬 만료.
 *
 * <p>{@code pg_trnsctn.created_at} 저장 규약은 {@link PgTrnsctn} {@code @PrePersist} 와 동일하게
 * {@link #TXN_WALL_ZONE}(Asia/Bangkok) naive. 일부 PG가 JVM 기본 Zone으로 쓴 과거 건은
 * Instant 경과 + Zone 이상 탐지로 함께 만료한다.
 */
@Service
public class PendingTxnExpireService {

    private static final Logger log = LoggerFactory.getLogger(PendingTxnExpireService.class);
    public static final String REASON_CODE = "PENDING_PAYMENT_EXPIRED";

    /** {@link PgTrnsctn} created_at 벽시계 규약 — expire·신규 기록 공통. */
    public static final ZoneId TXN_WALL_ZONE = ZoneId.of("Asia/Bangkok");

    private final PgTrnsctnRepository pgTrnsctnRepository;
    private final OmspayPendingExpireService omspayPendingExpireService;
    private final PaysoSaleRecordService paysoSaleRecordService;
    private final KsnetSaleRecordService ksnetSaleRecordService;
    private final TazapaySaleRecordService tazapaySaleRecordService;
    private final MerchantOutboundNotifyService merchantOutboundNotifyService;
    private final KsnetNotiMirrorService ksnetNotiMirrorService;
    private final PaysoNotiMirrorService paysoNotiMirrorService;

    /** 기본 30분 — OMSPAY 기존 정책과 동일. */
    @Value("${app.pendingExpire.staleMinutes:${app.omspay.pendingExpire.staleMinutes:30}}")
    private int staleMinutes;

    @Value("${app.pendingExpire.maxAgeDays:${app.omspay.pendingExpire.maxAgeDays:14}}")
    private int maxAgeDays;

    @Value("${app.pendingExpire.batchSize:${app.omspay.pendingExpire.batchSize:120}}")
    private int batchSize;

    public PendingTxnExpireService(PgTrnsctnRepository pgTrnsctnRepository,
                                   OmspayPendingExpireService omspayPendingExpireService,
                                   PaysoSaleRecordService paysoSaleRecordService,
                                   KsnetSaleRecordService ksnetSaleRecordService,
                                   TazapaySaleRecordService tazapaySaleRecordService,
                                   MerchantOutboundNotifyService merchantOutboundNotifyService,
                                   KsnetNotiMirrorService ksnetNotiMirrorService,
                                   PaysoNotiMirrorService paysoNotiMirrorService) {
        this.pgTrnsctnRepository = pgTrnsctnRepository;
        this.omspayPendingExpireService = omspayPendingExpireService;
        this.paysoSaleRecordService = paysoSaleRecordService;
        this.ksnetSaleRecordService = ksnetSaleRecordService;
        this.tazapaySaleRecordService = tazapaySaleRecordService;
        this.merchantOutboundNotifyService = merchantOutboundNotifyService;
        this.ksnetNotiMirrorService = ksnetNotiMirrorService;
        this.paysoNotiMirrorService = paysoNotiMirrorService;
    }

    @Transactional
    public Map<String, Object> expireStaleBatch() {
        Map<String, Object> out = new LinkedHashMap<>();
        int minutes = Math.max(5, staleMinutes);
        int days = Math.max(1, maxAgeDays);
        int limit = Math.min(300, Math.max(1, batchSize));

        LocalDateTime nowWall = LocalDateTime.now(TXN_WALL_ZONE);
        LocalDateTime nowJvm = LocalDateTime.now();
        LocalDateTime cutWall = nowWall.minusMinutes(minutes);
        LocalDateTime cutJvm = nowJvm.minusMinutes(minutes);
        /* 후보 조회는 더 느슨한(늦은) 컷오프 — JVM Zone으로 잘못 기록된 건도 포함 */
        LocalDateTime staleBefore = cutWall.isAfter(cutJvm) ? cutWall : cutJvm;
        LocalDateTime notOlderThan = nowWall.minusDays(days);

        List<PgTrnsctn> batch = pgTrnsctnRepository.findStalePendingForExpire(
                staleBefore, notOlderThan, PageRequest.of(0, limit));
        int paid = 0;
        int failed = 0;
        int skipped = 0;
        int errors = 0;
        for (PgTrnsctn t : batch) {
            try {
                if (!isPendingStale(t.getCreatedAt(), minutes)) {
                    skipped++;
                    continue;
                }
                String result = processOne(t, minutes);
                switch (result) {
                    case "PAID" -> paid++;
                    case "FAILED" -> failed++;
                    default -> skipped++;
                }
            } catch (Exception e) {
                errors++;
                log.warn("Pending expire skip trnId={} van={} orderNo={}: {}",
                        t.getTrnId(), t.getVan(), t.getOrderNo(), e.getMessage());
            }
        }
        int catchUp = catchUpPaysoFailedMissingOutbound(notOlderThan, limit);
        out.put("queried", batch.size());
        out.put("paid", paid);
        out.put("failed", failed);
        out.put("skipped", skipped);
        out.put("errors", errors);
        out.put("paysoFailNotifyCatchUp", catchUp);
        out.put("staleMinutes", minutes);
        if (!batch.isEmpty() || catchUp > 0) {
            log.info("Pending expire (all PG): queried={} paid={} failed={} skipped={} errors={} paysoFailNotifyCatchUp={} staleMin={}",
                    batch.size(), paid, failed, skipped, errors, catchUp, minutes);
        }
        return out;
    }

    /**
     * 실제 경과 시간으로 만료 여부 판정.
     * 정상: created_at = Bangkok naive → Instant 비교.
     * 레거시: JVM Zone naive로 써 Bangkok Instant가 「미래」면 systemDefault 로 재해석.
     */
    static boolean isPendingStale(LocalDateTime createdAt, int minutes) {
        if (createdAt == null) {
            return false;
        }
        int m = Math.max(5, minutes);
        Instant deadline = Instant.now().minus(m, ChronoUnit.MINUTES);
        Instant asWall = createdAt.atZone(TXN_WALL_ZONE).toInstant();
        if (!asWall.isAfter(deadline)) {
            return true;
        }
        /* Bangkok 해석이 미래(+1분 이상)면 Zone 불일치 기록으로 보고 JVM Zone 재시도 */
        if (asWall.isAfter(Instant.now().plusSeconds(60))) {
            ZoneId jvm = ZoneId.systemDefault();
            if (!jvm.equals(TXN_WALL_ZONE)) {
                Instant asJvm = createdAt.atZone(jvm).toInstant();
                return !asJvm.isAfter(deadline);
            }
        }
        return false;
    }

    /**
     * 이미 실패(99)인데 {@code mw_outbound_last_sent_status} 가 비어 있으면 수신통보 재시도.
     * PAYSO가 웹훅을 안 보낸 미완료→ICOPAY 만료 실패 등.
     */
    private int catchUpPaysoFailedMissingOutbound(LocalDateTime notOlderThan, int limit) {
        List<PgTrnsctn> missing = pgTrnsctnRepository.findPaysoFailedMissingOutbound(
                notOlderThan, PageRequest.of(0, limit));
        int n = 0;
        for (PgTrnsctn t : missing) {
            try {
                String tag = trim(t.getOutcomeReasonCode());
                if (tag.isBlank()) {
                    tag = "PAYSO_PENDING_EXPIRED";
                }
                paysoNotiMirrorService.scheduleFailMirrorAfterCommit(t, tag);
                n++;
                log.info("PAYSO fail-notify catch-up via NOTI mid={} order={} trnId={} tag={}",
                        t.getMerchantId(), t.getOrderNo(), t.getTrnId(), tag);
            } catch (Exception e) {
                log.warn("PAYSO fail-notify catch-up skip order={}: {}", t.getOrderNo(), e.getMessage());
            }
        }
        return n;
    }

    private String processOne(PgTrnsctn t, int minutes) {
        if (t == null || !"08".equals(trim(t.getStatus()))) {
            return "SKIP";
        }
        String van = t.getVan() != null ? t.getVan().trim() : "";
        String mid = t.getMerchantId() != null ? t.getMerchantId().trim() : "";
        String orderNo = t.getOrderNo() != null ? t.getOrderNo().trim() : "";
        if (mid.isBlank() || orderNo.isBlank()) {
            return "SKIP";
        }

        if (PgVendor.isOmspayFamily(van)) {
            return omspayPendingExpireService.expireOne(t);
        }
        if (PgVendor.isPaysoFamily(van)) {
            Optional<PgTrnsctn> failed = paysoSaleRecordService.applyFailedOutcome(
                    orderNo, mid, null, "PAYSO_PENDING_EXPIRED", expireReasonMessage(minutes));
            return notifyIfFailed(failed, "PAYSO_PENDING_EXPIRED");
        }
        if (PgVendor.isKsnetFamily(van)) {
            Optional<PgTrnsctn> failed = ksnetSaleRecordService.applyPendingExpired(mid, orderNo, minutes);
            return notifyIfFailed(failed, "KSNET_PENDING_EXPIRED");
        }
        if (PgVendor.isTazapayFamily(van)) {
            Optional<PgTrnsctn> failed = tazapaySaleRecordService.applyPendingExpired(mid, orderNo, minutes);
            return notifyIfFailed(failed, "TAZAPAY_PENDING_EXPIRED");
        }
        return expireGeneric(t, minutes);
    }

    private String expireGeneric(PgTrnsctn t, int minutes) {
        String prev = trim(t.getStatus());
        if (!"08".equals(prev)) {
            return "SKIP";
        }
        t.setStatus("99");
        String msg = expireReasonMessage(minutes);
        t.setChillPaymentStatus(msg.length() > 50 ? msg.substring(0, 50) : msg);
        TxnOutcomeReasonApplier.apply(t, prev, "99", msg, REASON_CODE, TxnOutcomeReasonApplier.SOURCE_ICOPAY);
        pgTrnsctnRepository.save(t);
        try {
            merchantOutboundNotifyService.scheduleAfterTxnCommit(t, null, REASON_CODE);
        } catch (Exception e) {
            log.warn("Pending expire notify: {}", e.getMessage());
        }
        return "FAILED";
    }

    private String notifyIfFailed(Optional<PgTrnsctn> failed, String notifyTag) {
        if (failed.isEmpty()) {
            return "SKIP";
        }
        PgTrnsctn txn = failed.get();
        if (!"99".equals(trim(txn.getStatus()))) {
            return "SKIP";
        }
        String van = txn.getVan() != null ? txn.getVan().trim() : "";
        /* 가맹 통보 = NOTI 경유. 수신통보에 저장된 /noti/{pg} 직송·HMAC 금지 */
        try {
            if (PgVendor.isKsnetFamily(van)) {
                ksnetNotiMirrorService.scheduleFailAfterCommit(txn, notifyTag);
                log.info("Pending expire fail notify via NOTI mid={} order={} tag={} (ksnet mirror)",
                        txn.getMerchantId(), txn.getOrderNo(), notifyTag);
            } else if (PgVendor.isPaysoFamily(van)) {
                paysoNotiMirrorService.scheduleFailMirrorAfterCommit(txn, notifyTag);
                log.info("Pending expire fail notify via NOTI mid={} order={} tag={} (payso mirror)",
                        txn.getMerchantId(), txn.getOrderNo(), notifyTag);
            } else {
                merchantOutboundNotifyService.scheduleAfterTxnCommit(txn, null, notifyTag);
                log.info("Pending expire fail notify mid={} order={} van={} tag={} (ICOPAY-origin)",
                        txn.getMerchantId(), txn.getOrderNo(), van, notifyTag);
            }
        } catch (Exception e) {
            log.warn("Pending expire notify {}: {}", notifyTag, e.getMessage());
        }
        return "FAILED";
    }

    public static String expireReasonMessage(int staleMinutes) {
        int m = Math.max(5, staleMinutes);
        return "결제 시간 초과(미완료) — " + m + "분 내 승인·완료 통보가 없어 실패 처리되었습니다. "
                + "/ Payment timed out — no approval within " + m + " minutes. "
                + "/ 決済時間超過(未完了) — " + m + "分以内に承認がなく失敗処理しました。 "
                + "/ 支付超时(未完成) — " + m + " 分钟内未获批准，已作失败处理。 "
                + "/ หมดเวลาชำระ (ไม่สำเร็จ) — ไม่มีการอนุมัติภายใน " + m + " นาที จึงถือว่าล้มเหลว";
    }

    private static String trim(String s) {
        return s != null ? s.trim() : "";
    }
}
