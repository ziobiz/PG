package com.pg.merchantdeploy;

import com.pg.integration.pg.PgVendor;

import java.util.Locale;

/**
 * 브로커 배포 키트·시크릿 범위에 쓰는 PG 벤더 식별자.
 * 신규 PG는 상수와 {@link MerchantPgBrokerCatalog} 등록만 추가하면 됩니다.
 */
public final class MerchantPgBrokerVendor {

    public static final String ALL = "ALL";
    public static final String CHILLPAY = PgVendor.CHILLPAY;
    public static final String JPAY = PgVendor.JPAY;
    public static final String EXIMBAY = PgVendor.EXIMBAY;
    public static final String ELEMENTPAY = PgVendor.ELEMENTPAY;
    public static final String ILK = PgVendor.ILK;
    public static final String OX = PgVendor.OX;
    public static final String QXIPAY = PgVendor.QXIPAY;
    public static final String OMSPAY = PgVendor.OMSPAY;
    public static final String PAYSO = PgVendor.PAYSO;
    public static final String KSNET = PgVendor.KSNET;
    public static final String TAZAPAY = PgVendor.TAZAPAY;
    public static final String OMISE = PgVendor.OMISE;
    public static final String QBANG = PgVendor.QBANG;
    public static final String CRYPTO = PgVendor.CRYPTO;

    private MerchantPgBrokerVendor() {
    }

    public static String normalizeScope(String raw) {
        if (raw == null || raw.isBlank()) {
            return ALL;
        }
        return raw.trim().toUpperCase(Locale.ROOT);
    }

    public static boolean isKnownVendorScope(String scope) {
        String s = normalizeScope(scope);
        return ALL.equals(s) || PgVendor.isChillPayFamily(s) || PgVendor.isJpayFamily(s)
                || PgVendor.isEximbayFamily(s) || PgVendor.isElementPayFamily(s)
                || PgVendor.isIlkFamily(s) || PgVendor.isOxFamily(s)
                || PgVendor.isQxipayFamily(s) || PgVendor.isOmspayFamily(s)
                || PgVendor.isPaysoFamily(s) || PgVendor.isKsnetFamily(s)
                || PgVendor.isTazapayFamily(s)
                || PgVendor.isOmiseFamily(s)
                || PgVendor.isQbangFamily(s)
                || PgVendor.isCryptoFamily(s);
    }

    /** HTTP 경로 세그먼트(소문자) → 벤더 스코프 */
    public static String fromBrokerPathSegment(String segment) {
        if (segment == null) {
            return ALL;
        }
        String u = segment.trim().toLowerCase(Locale.ROOT);
        if ("chillpay".equals(u)) {
            return CHILLPAY;
        }
        if ("jpay".equals(u)) {
            return JPAY;
        }
        if ("eximbay".equals(u)) {
            return EXIMBAY;
        }
        if ("elementpay".equals(u)) {
            return ELEMENTPAY;
        }
        if ("ilk".equals(u) || "ilkpay".equals(u)) {
            return ILK;
        }
        if ("ox".equals(u) || "oxpay".equals(u)) {
            return OX;
        }
        if ("qxipay".equals(u) || "qxpay".equals(u)) {
            return QXIPAY;
        }
        if ("omspay".equals(u) || "oms".equals(u) || "waylar".equals(u)) {
            return OMSPAY;
        }
        if ("payso".equals(u) || "paysolutions".equals(u)) {
            return PAYSO;
        }
        if ("ksnet".equals(u) || "kspay".equals(u)) {
            return KSNET;
        }
        if ("tazapay".equals(u) || "taza".equals(u)) {
            return TAZAPAY;
        }
        if ("omise".equals(u) || "opn".equals(u)) {
            return OMISE;
        }
        if ("qbang".equals(u) || "qbank".equals(u) || "qrbank".equals(u)) {
            return QBANG;
        }
        if ("crypto".equals(u) || "usdt".equals(u)) {
            return CRYPTO;
        }
        return ALL;
    }
}
