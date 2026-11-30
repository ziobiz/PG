package com.pg.util;

import java.util.Locale;

/**
 * 계약/원가 후속조치 노출 모드.
 * ACTIVE=사용 가능, INACTIVE=메뉴 미노출, OBSERVER=회색 노출·실행 불가.
 */
public enum PayFollowActionMode {
    ACTIVE,
    INACTIVE,
    OBSERVER;

    public static PayFollowActionMode from(String raw) {
        if (raw == null || raw.isBlank()) {
            return INACTIVE;
        }
        String u = raw.trim().toUpperCase(Locale.ROOT);
        return switch (u) {
            case "ACTIVE", "Y", "USE", "ON" -> ACTIVE;
            case "OBSERVER", "OBS", "GRAY" -> OBSERVER;
            default -> INACTIVE;
        };
    }

    public boolean visible() {
        return this == ACTIVE || this == OBSERVER;
    }

    public boolean executable() {
        return this == ACTIVE;
    }

    public String code() {
        return name();
    }
}
