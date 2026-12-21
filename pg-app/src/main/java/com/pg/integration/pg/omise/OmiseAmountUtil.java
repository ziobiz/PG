package com.pg.integration.pg.omise;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Omise 금액 — THB 등은 최소단위(satang) 정수. */
public final class OmiseAmountUtil {

    private OmiseAmountUtil() {
    }

    /** 표시 금액(예: 20.00 THB) → Omise {@code amount}(2000). */
    public static long toMinorUnits(BigDecimal major) {
        if (major == null) {
            return 0L;
        }
        return major.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    public static BigDecimal fromMinorUnits(long minor) {
        return BigDecimal.valueOf(minor, 2);
    }
}
