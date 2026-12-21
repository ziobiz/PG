package com.pg.integration.pg;

import java.util.Locale;

/**
 * 결제대행사(PG) 벤더 식별자와 {@code pg_cd} 계열 판별.
 * <p>
 * DB·API·거래의 {@code van} 필드 등에 쓰는 <strong>표준 코드 문자열</strong>을 한곳에서 관리합니다.
 * ChillPay 외 JPAY 등 신규 PG는 상수와 판별 로직을 여기에 추가한 뒤, 전용 연동 서비스에서 참조합니다.
 */
public final class PgVendor {

    /** ChillPay 계열 기본 코드 및 {@code van} 저장값. */
    public static final String CHILLPAY = "CHILLPAY";

    /** JPAY(J-Pay) — {@code JPAY} 또는 {@code JPAY_…} 접두. */
    public static final String JPAY = "JPAY";

    /** Eximbay(엑심베이) — 해외/대체결제. {@code EXIMBAY} 또는 {@code EXIMBAY_…} 접두. */
    public static final String EXIMBAY = "EXIMBAY";

    /** ElementPay(태국 THB·카드·PromptPay). {@code ELEMENTPAY} 또는 {@code ELEMENTPAY_…} 접두. */
    public static final String ELEMENTPAY = "ELEMENTPAY";

    /** ILK(아이엘케이). {@code ILK} 또는 {@code ILK_…} 접두. */
    public static final String ILK = "ILK";

    /** ox(OxPay Financial). {@code OX} 또는 {@code OX_…} 접두. 병칭 ox — 가맹 노출은 ICOPAY 중립. */
    public static final String OX = "OX";

    /** QXIPAY 게이트웨이. {@code QXIPAY} 또는 {@code QXIPAY_…} 접두. 가맹 노출은 ICOPAY 중립. */
    public static final String QXIPAY = "QXIPAY";

    /** OMSPAY(Waylar OMS) HPP 리다이렉트. {@code OMSPAY} 또는 {@code OMSPAY_…} 접두. 가맹 노출은 ICOPAY 중립. */
    public static final String OMSPAY = "OMSPAY";

    /** Payso(Pay Solutions) HPP 리다이렉트. {@code PAYSO} 또는 {@code PAYSO_…} 접두. 가맹 노출은 ICOPAY 중립. */
    public static final String PAYSO = "PAYSO";

    /** QBANG(㈜큐뱅 QR 중계). {@code QBANG} 또는 {@code QBANG_…} 접두. 가맹 노출은 ICOPAY 중립. */
    public static final String QBANG = "QBANG";

    /** KSNET(KSPAY 해외 USD 결제창). {@code KSNET} 또는 {@code KSNET_…} 접두. 가맹 노출은 ICOPAY 중립. */
    public static final String KSNET = "KSNET";

    /** Tazapay 카드 인라인(embed). {@code TAZAPAY} 또는 {@code TAZAPAY_…} 접두. 가맹 노출은 ICOPAY 중립. */
    public static final String TAZAPAY = "TAZAPAY";

    /** Omise(Opn) THB 카드 인라인. {@code OMISE} 또는 {@code OMISE_…} 접두. 가맹 노출은 ICOPAY 중립. */
    public static final String OMISE = "OMISE";

    /** 크립토(USDT/USDC/EURC 수탁 결제). {@code CRYPTO} 또는 {@code CRYPTO_…} 접두. 가맹 노출은 ICOPAY 중립. */
    public static final String CRYPTO = "CRYPTO";

    private PgVendor() {
    }

    /** {@code pg_cd} 비교·접두 판별용 — 공백을 {@code _} 로 통일(예: {@code JPAY API} → {@code JPAY_API}). */
    public static String normalizePgCdKey(String pgCd) {
        if (pgCd == null) {
            return "";
        }
        return pgCd.trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", "_");
    }

    /**
     * {@code pg_cd}가 ChillPay 계열인지 — {@code CHILLPAY} 또는 {@code CHILLPAY_…} 접두.
     */
    public static boolean isChillPayFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return CHILLPAY.equals(u) || u.startsWith(CHILLPAY);
    }

    /**
     * 확장 코드 없이 정확히 {@code CHILLPAY} 인지 — 정렬·우선순위에서 확장 행과 구분할 때 사용.
     */
    public static boolean isChillPayBaseCode(String pgCd) {
        if (pgCd == null || pgCd.isBlank()) {
            return true;
        }
        return CHILLPAY.equalsIgnoreCase(pgCd.trim());
    }

    /**
     * 노티·매핑 UI 등에서 벤더 코드 문자열이 ChillPay 계열인지(접두 CHILLPAY).
     */
    public static boolean isChillPayVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        return vendorCode.trim().toUpperCase(Locale.ROOT).startsWith(CHILLPAY);
    }

    /** {@code pg_cd}·노티 벤더 코드가 JPAY 계열인지 */
    public static boolean isJpayFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return JPAY.equals(u) || u.startsWith(JPAY + "_");
    }

    /** {@code pg_cd}·노티 벤더 코드가 Eximbay 계열인지 — {@code EXIMBAY} 또는 {@code EXIMBAY_…} 접두. */
    public static boolean isEximbayFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return EXIMBAY.equals(u) || u.startsWith(EXIMBAY + "_");
    }

    /** 노티·매핑 UI 등에서 벤더 코드 문자열이 Eximbay 계열인지(접두 EXIMBAY). */
    public static boolean isEximbayVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        return vendorCode.trim().toUpperCase(Locale.ROOT).startsWith(EXIMBAY);
    }

    /** {@code pg_cd}·노티 벤더 코드가 ElementPay 계열인지 */
    public static boolean isElementPayFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return ELEMENTPAY.equals(u) || u.startsWith(ELEMENTPAY + "_");
    }

    public static boolean isElementPayVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        return vendorCode.trim().toUpperCase(Locale.ROOT).startsWith(ELEMENTPAY);
    }

    /** {@code pg_cd}·노티 벤더 코드가 ILK 계열인지 */
    public static boolean isIlkFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return ILK.equals(u) || u.startsWith(ILK + "_");
    }

    public static boolean isIlkVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        String u = vendorCode.trim().toUpperCase(Locale.ROOT);
        return ILK.equals(u) || u.startsWith(ILK + "_") || u.startsWith("ILKPAY");
    }

    /** {@code pg_cd}·노티 벤더 코드가 ox(OxPay) 계열인지 — {@code OX} 또는 {@code OX_…} 접두. */
    public static boolean isOxFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return OX.equals(u) || u.startsWith(OX + "_") || u.startsWith("OXPAY");
    }

    public static boolean isOxVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        String u = vendorCode.trim().toUpperCase(Locale.ROOT);
        return OX.equals(u) || u.startsWith(OX + "_") || u.startsWith("OXPAY");
    }

    /** {@code pg_cd}·노티 벤더 코드가 QXIPAY 계열인지 — {@code QXIPAY} 또는 {@code QXIPAY_…} 접두. */
    public static boolean isQxipayFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return QXIPAY.equals(u) || u.startsWith(QXIPAY + "_") || u.startsWith("QXPAY");
    }

    public static boolean isQxipayVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        String u = vendorCode.trim().toUpperCase(Locale.ROOT);
        return QXIPAY.equals(u) || u.startsWith(QXIPAY + "_") || u.startsWith("QXPAY");
    }

    /** {@code pg_cd}·노티 벤더 코드가 OMSPAY 계열인지 — {@code OMSPAY} 또는 {@code OMSPAY_…} / {@code WAYLAR}. */
    public static boolean isOmspayFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return OMSPAY.equals(u) || u.startsWith(OMSPAY + "_") || u.startsWith("WAYLAR");
    }

    public static boolean isOmspayVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        String u = vendorCode.trim().toUpperCase(Locale.ROOT);
        return OMSPAY.equals(u) || u.startsWith(OMSPAY + "_") || u.startsWith("WAYLAR");
    }

    /** {@code pg_cd}·노티 벤더 코드가 Payso 계열인지 — {@code PAYSO} 또는 {@code PAYSO_…} / {@code PAYSOLUTIONS}. */
    public static boolean isPaysoFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return PAYSO.equals(u) || u.startsWith(PAYSO + "_") || u.startsWith("PAYSOLUTIONS");
    }

    public static boolean isPaysoVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        String u = vendorCode.trim().toUpperCase(Locale.ROOT);
        return PAYSO.equals(u) || u.startsWith(PAYSO + "_") || u.startsWith("PAYSOLUTIONS");
    }

    /** {@code pg_cd}·노티 벤더 코드가 QBANG(큐뱅) 계열인지 — {@code QBANG} 또는 {@code QBANG_…} / {@code QBANK}. */
    public static boolean isQbangFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return QBANG.equals(u) || u.startsWith(QBANG + "_") || u.startsWith("QBANK") || u.startsWith("QRBANK");
    }

    public static boolean isQbangVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        String u = vendorCode.trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", "_");
        return QBANG.equals(u) || u.startsWith(QBANG + "_") || u.startsWith("QBANK") || u.startsWith("QRBANK");
    }

    /** {@code pg_cd}·노티 벤더 코드가 KSNET 계열인지 — {@code KSNET} 또는 {@code KSNET_…} / {@code KSPAY}. */
    public static boolean isKsnetFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return KSNET.equals(u) || u.startsWith(KSNET + "_") || u.startsWith("KSPAY");
    }

    public static boolean isKsnetVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        String u = vendorCode.trim().toUpperCase(Locale.ROOT);
        return KSNET.equals(u) || u.startsWith(KSNET + "_") || u.startsWith("KSPAY");
    }

    /** {@code pg_cd}·노티 벤더 코드가 Tazapay 계열인지 — {@code TAZAPAY} 또는 {@code TAZAPAY_…}. */
    public static boolean isTazapayFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return TAZAPAY.equals(u) || u.startsWith(TAZAPAY + "_");
    }

    public static boolean isTazapayVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        String u = vendorCode.trim().toUpperCase(Locale.ROOT);
        return TAZAPAY.equals(u) || u.startsWith(TAZAPAY + "_");
    }

    /** {@code pg_cd}·노티 벤더 코드가 Omise 계열인지 — {@code OMISE} 또는 {@code OMISE_…} / {@code OPN}. */
    public static boolean isOmiseFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return OMISE.equals(u) || u.startsWith(OMISE + "_") || u.startsWith("OPN");
    }

    public static boolean isOmiseVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        String u = vendorCode.trim().toUpperCase(Locale.ROOT);
        return OMISE.equals(u) || u.startsWith(OMISE + "_") || u.startsWith("OPN");
    }

    /** {@code pg_cd}·노티 벤더 코드가 CRYPTO 계열인지 — {@code CRYPTO} 또는 {@code CRYPTO_…} 접두. */
    public static boolean isCryptoFamily(String pgCd) {
        if (pgCd == null) {
            return false;
        }
        String u = normalizePgCdKey(pgCd);
        return CRYPTO.equals(u) || u.startsWith(CRYPTO + "_");
    }

    public static boolean isCryptoVendorCode(String vendorCode) {
        if (vendorCode == null || vendorCode.isBlank()) {
            return false;
        }
        String u = vendorCode.trim().toUpperCase(Locale.ROOT);
        return CRYPTO.equals(u) || u.startsWith(CRYPTO + "_");
    }
}
