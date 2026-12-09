package com.pg.urlpay;

import java.util.Locale;

/**
 * 결제창 표시 Y/N·MERCHANT 항목 — 가맹 {@code FOLLOW_HQ} 이면 본사 기본, 그 외 가맹 우선.
 * <ul>
 *   <li>{@code Y} — 결제창 상품명 직접입력(대표상품) 사용</li>
 *   <li>{@code N} — 결제창 미사용 · PG(KSNET 등)로는 중립 상품명만</li>
 *   <li>{@code MERCHANT} — 가맹 API 가 보낸 상품명을 PG로 전달(결제창 직접입력란 비표시)</li>
 * </ul>
 */
public final class UrlPayFollowHqYnUtil {

    public static final String FOLLOW_HQ = "FOLLOW_HQ";
    public static final String Y = "Y";
    public static final String N = "N";
    /** 가맹점(API) 상품명 사용 */
    public static final String MERCHANT = "MERCHANT";

    private UrlPayFollowHqYnUtil() {
    }

    /** 가맹 저장값 정규화 — FOLLOW_HQ | Y | N | MERCHANT */
    public static String normalizeStored(String raw) {
        if (raw == null || raw.isBlank()) {
            return FOLLOW_HQ;
        }
        String u = raw.trim().toUpperCase(Locale.ROOT);
        if (Y.equals(u) || N.equals(u) || MERCHANT.equals(u)) {
            return u;
        }
        if ("M".equals(u) || "MERCHANT_API".equals(u) || "API".equals(u)) {
            return MERCHANT;
        }
        if (FOLLOW_HQ.equals(u) || "HQ".equals(u) || "DEFAULT".equals(u)) {
            return FOLLOW_HQ;
        }
        return FOLLOW_HQ;
    }

    /** 본사 기본 Y/N/MERCHANT */
    public static String normalizeHqDefault(String raw, String fallbackYn) {
        String fb = normalizeModeOrFallback(fallbackYn, Y);
        if (raw == null || raw.isBlank()) {
            return fb;
        }
        return normalizeModeOrFallback(raw, fb);
    }

    static String normalizeModeOrFallback(String raw, String fallback) {
        String u = raw != null ? raw.trim().toUpperCase(Locale.ROOT) : "";
        if (Y.equals(u) || N.equals(u) || MERCHANT.equals(u)) {
            return u;
        }
        if ("M".equals(u) || "MERCHANT_API".equals(u) || "API".equals(u)) {
            return MERCHANT;
        }
        String fb = fallback != null ? fallback.trim().toUpperCase(Locale.ROOT) : Y;
        if (Y.equals(fb) || N.equals(fb) || MERCHANT.equals(fb)) {
            return fb;
        }
        return Y;
    }

    /** 실효값 Y/N/MERCHANT — 가맹이 FOLLOW_HQ가 아니면 가맹 우선 */
    public static String resolveEffective(String merchantStored, String hqDefaultYn, String fallbackYn) {
        String stored = normalizeStored(merchantStored);
        if (!FOLLOW_HQ.equals(stored)) {
            return stored;
        }
        return normalizeHqDefault(hqDefaultYn, fallbackYn);
    }

    public static boolean isFollowHq(String raw) {
        return FOLLOW_HQ.equals(normalizeStored(raw));
    }

    /** 결제창에 상품명 입력란을 쓸지 (Y 만) */
    public static boolean isCheckoutProductInputEnabled(String effectiveMode) {
        return Y.equalsIgnoreCase(effectiveMode != null ? effectiveMode.trim() : "");
    }

    /** PG 로 가맹/입력 실상품명을 내보낼지 (Y·MERCHANT). N 이면 중립명만. */
    public static boolean sendRealProductNameToPg(String effectiveMode) {
        String u = effectiveMode != null ? effectiveMode.trim().toUpperCase(Locale.ROOT) : "";
        return Y.equals(u) || MERCHANT.equals(u);
    }
}
