package com.pg.service.recon;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 공통 대사 상태 체계 및 결제대행사별 대사 제공 방식·확정 가능 시점 정책.
 * <ul>
 *   <li>상태: {@link ReconStatus#UNCONFIRMED}(미확정), {@link ReconStatus#CONFIRMED}(확정),
 *       {@link ReconStatus#MISMATCH}(불일치), {@link ReconStatus#RECON_PENDING}(대사 대기)</li>
 *   <li>KSNET: 익일 03:00 KST 이후 PGLST 대사 파일 확정</li>
 *   <li>ElementPay · PAYSO: 당일 실시간 조회 가능</li>
 *   <li>JPAY: 동기화 캐시 조회</li>
 *   <li>OX: 조회 불가(대사 대기)</li>
 * </ul>
 */
public final class AcquirerReconPolicy {

    public enum ReconStatus {
        UNCONFIRMED("미확정"),
        CONFIRMED("확정"),
        MISMATCH("불일치"),
        RECON_PENDING("대사 대기");

        private final String koLabel;

        ReconStatus(String koLabel) {
            this.koLabel = koLabel;
        }

        public String koLabel() {
            return koLabel;
        }
    }

    public enum ReconDeliveryMode {
        REALTIME_QUERY("당일 조회 가능"),
        NEXT_DAY_FILE("익일 대사 파일"),
        SYNC_CACHE("동기화 캐시"),
        UNAVAILABLE("조회 불가");

        private final String koLabel;

        ReconDeliveryMode(String koLabel) {
            this.koLabel = koLabel;
        }

        public String koLabel() {
            return koLabel;
        }
    }

    public record Policy(
            String acquirerCode,
            ReconDeliveryMode deliveryMode,
            ZoneId reconZone,
            LocalTime confirmAfterTime,
            int confirmAfterDays,
            String confirmRuleKo
    ) {
        public boolean isConfirmWindowReached(LocalDate txnDay, Instant now) {
            if (deliveryMode == ReconDeliveryMode.UNAVAILABLE) {
                return false;
            }
            if (deliveryMode != ReconDeliveryMode.NEXT_DAY_FILE || txnDay == null) {
                return true;
            }
            Instant ref = now != null ? now : Instant.now();
            ZoneId zone = reconZone != null ? reconZone : ZoneId.of("Asia/Seoul");
            LocalTime time = confirmAfterTime != null ? confirmAfterTime : LocalTime.of(3, 0);
            ZonedDateTime confirmAt = ZonedDateTime.of(txnDay.plusDays(Math.max(0, confirmAfterDays)), time, zone);
            return !ref.atZone(zone).isBefore(confirmAt);
        }

        public Map<String, Object> toMetaMap() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("acquirerCode", acquirerCode);
            m.put("deliveryMode", deliveryMode.name());
            m.put("deliveryModeLabel", deliveryMode.koLabel());
            m.put("reconZone", reconZone != null ? reconZone.getId() : "UTC");
            m.put("confirmAfterDays", confirmAfterDays);
            m.put("confirmAfterTime", confirmAfterTime != null ? confirmAfterTime.toString() : "00:00");
            m.put("confirmRule", confirmRuleKo);
            return m;
        }
    }

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final ZoneId BKK = ZoneId.of("Asia/Bangkok");
    private static final ZoneId JST = ZoneId.of("Asia/Tokyo");
    private static final ZoneId UTC = ZoneId.of("UTC");

    private static final Map<String, Policy> POLICIES = Map.of(
            "KSNET", new Policy("KSNET", ReconDeliveryMode.NEXT_DAY_FILE, KST, LocalTime.of(3, 0), 1, "익일 03:00 KST 이후 확정"),
            "ELEMENTPAY", new Policy("ELEMENTPAY", ReconDeliveryMode.REALTIME_QUERY, BKK, LocalTime.MIDNIGHT, 0, "당일 조회 가능"),
            "PAYSO", new Policy("PAYSO", ReconDeliveryMode.REALTIME_QUERY, BKK, LocalTime.MIDNIGHT, 0, "당일 조회 가능"),
            "JPAY", new Policy("JPAY", ReconDeliveryMode.SYNC_CACHE, JST, LocalTime.MIDNIGHT, 0, "동기화 캐시 기준"),
            "OX", new Policy("OX", ReconDeliveryMode.UNAVAILABLE, UTC, LocalTime.MIDNIGHT, 0, "조회 불가")
    );

    private static final Policy DEFAULT_POLICY = new Policy(
            "DEFAULT", ReconDeliveryMode.REALTIME_QUERY, KST, LocalTime.MIDNIGHT, 0, "당일 조회 가능");

    private AcquirerReconPolicy() {
    }

    public static Policy forAcquirer(String acquirerCode) {
        if (acquirerCode == null || acquirerCode.isBlank()) {
            return DEFAULT_POLICY;
        }
        String key = acquirerCode.trim().toUpperCase(Locale.ROOT);
        return POLICIES.getOrDefault(key, DEFAULT_POLICY);
    }

    public static boolean isConfirmWindowReached(String acquirerCode, LocalDate txnDay, Instant now) {
        return forAcquirer(acquirerCode).isConfirmWindowReached(txnDay, now);
    }

    public static ReconStatus resolveStatus(String acquirerCode,
                                            LocalDate txnDay,
                                            boolean reconDataAvailable,
                                            boolean matched,
                                            Instant now) {
        Policy p = forAcquirer(acquirerCode);
        if (p.deliveryMode() == ReconDeliveryMode.UNAVAILABLE) {
            return ReconStatus.RECON_PENDING;
        }
        if (!p.isConfirmWindowReached(txnDay, now)) {
            return ReconStatus.UNCONFIRMED;
        }
        if (!reconDataAvailable) {
            return ReconStatus.RECON_PENDING;
        }
        return matched ? ReconStatus.CONFIRMED : ReconStatus.MISMATCH;
    }
}
