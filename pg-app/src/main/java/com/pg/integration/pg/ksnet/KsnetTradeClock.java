package com.pg.integration.pg.ksnet;

import com.pg.util.LedgerPaidAtClock;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * KSNET 승인시각({@code trddt}/{@code trdtm})은 한국 표준시 벽시계다.
 * {@code pg_trnsctn.paid_at} 원장 저장은 태국 표준시(Asia/Bangkok) 벽시계로 맞춘다.
 */
public final class KsnetTradeClock {

    public static final ZoneId KOREA = ZoneId.of("Asia/Seoul");
    public static final ZoneId THAILAND = LedgerPaidAtClock.STANDARD;

    private KsnetTradeClock() {
    }

    /** 한국 벽시계 승인시각을 같은 순간의 태국 벽시계로 바꾼다. 한국·태국은 서머타임이 없어 항상 2시간 차이다. */
    public static LocalDateTime toThailandWall(LocalDateTime koreaWall) {
        return LedgerPaidAtClock.fromAgencyWall(koreaWall, KOREA);
    }

    public static LocalDateTime thailandNow() {
        return LedgerPaidAtClock.now();
    }

    /** 승인시각이 있으면 태국 표준시로 변환하고, 없으면 태국 현재시각을 쓴다. */
    public static LocalDateTime paidAtForStore(LocalDateTime koreaTradeAt) {
        return LedgerPaidAtClock.forStore(koreaTradeAt, KOREA);
    }
}
