package com.pg.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * 원장 {@code paid_at} 저장 규약.
 * naive 값은 원장 표준시각 {@code Asia/Bangkok}(태국 표준시) 벽시계다.
 * 신규 결제대행사 승인시각은 이 규약으로 맞춘 뒤 저장한다.
 */
public final class LedgerPaidAtClock {

    public static final ZoneId STANDARD = ZoneId.of("Asia/Bangkok");

    private LedgerPaidAtClock() {
    }

    public static LocalDateTime now() {
        return LocalDateTime.now(STANDARD);
    }

    public static LocalDateTime fromInstant(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, STANDARD);
    }

    public static LocalDateTime fromOffset(OffsetDateTime offsetDateTime) {
        return offsetDateTime == null ? null : fromInstant(offsetDateTime.toInstant());
    }

    public static LocalDateTime fromZoned(ZonedDateTime zonedDateTime) {
        return zonedDateTime == null ? null : fromInstant(zonedDateTime.toInstant());
    }

    /**
     * 대행사 현지 벽시계를 원장 표준시각(태국)으로 변환한다.
     * {@code sourceZone} 이 없으면 이미 표준시각으로 본다.
     */
    public static LocalDateTime fromAgencyWall(LocalDateTime agencyWall, ZoneId sourceZone) {
        if (agencyWall == null) {
            return null;
        }
        ZoneId src = sourceZone != null ? sourceZone : STANDARD;
        return agencyWall.atZone(src).withZoneSameInstant(STANDARD).toLocalDateTime();
    }

    /** 승인시각이 있으면 태국 표준시로 변환하고, 없으면 태국 현재시각을 쓴다. */
    public static LocalDateTime forStore(LocalDateTime agencyWall, ZoneId sourceZone) {
        LocalDateTime converted = fromAgencyWall(agencyWall, sourceZone);
        return converted != null ? converted : now();
    }
}
