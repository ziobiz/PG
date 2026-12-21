package com.pg.util;

import com.pg.integration.pg.PgVendor;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 결제내역·원가/대행 거래목록 등 — {@code searchPgCd} 를 <strong>거래의 실처리 PG({@code van})</strong> 기준으로만 필터.
 * <p>
 * 가맹에 해당 PG 바인딩이 있다는 이유만으로 그 가맹의 OMSPAY·CRYPTO 등 <em>다른 van</em> 건을
 * OR 포함하면 안 된다(PAYSO JPDP 검색에 OMSPAY가 섞이던 오탐).
 * </p>
 */
public final class PgAgencyVanMatchUtil {

    private PgAgencyVanMatchUtil() {
    }

    /**
     * {@code parts} 에 van(및 CRYPTO 시 origin) 매칭 predicate 를 AND 로 추가한다.
     * 빈 값·ALL·당일통합 특수코드는 필터 없음.
     */
    public static void addVanMatchPredicate(List<Predicate> parts,
                                            Root<?> root,
                                            CriteriaBuilder cb,
                                            String pgCdRaw) {
        if (parts == null || root == null || cb == null) {
            return;
        }
        if (pgCdRaw == null || pgCdRaw.isBlank()) {
            return;
        }
        String pgCd = pgCdRaw.trim();
        if ("ALL".equalsIgnoreCase(pgCd) || "__TODAY_INTEGRATED__".equalsIgnoreCase(pgCd)) {
            return;
        }

        Path<String> vanPath = root.get("van");
        Expression<String> vanUpper = cb.upper(cb.trim(cb.coalesce(vanPath, cb.literal(""))));
        Expression<String> pgCdUpper = null;
        try {
            Path<String> pgCdPath = root.get("pgCd");
            pgCdUpper = cb.upper(cb.trim(cb.coalesce(pgCdPath, cb.literal(""))));
        } catch (IllegalArgumentException ignored) {
            /* Root 에 pgCd 가 없으면 van 만 */
        }

        List<Predicate> ors = new ArrayList<>();

        String upperAsIs = pgCd.toUpperCase(Locale.ROOT);
        String norm = PgVendor.normalizePgCdKey(pgCd);
        String spaced = norm.replace('_', ' ');

        ors.add(cb.equal(vanUpper, upperAsIs));
        if (pgCdUpper != null) {
            ors.add(cb.equal(pgCdUpper, upperAsIs));
        }
        if (!norm.isEmpty() && !norm.equals(upperAsIs)) {
            ors.add(cb.equal(vanUpper, norm));
            if (pgCdUpper != null) {
                ors.add(cb.equal(pgCdUpper, norm));
            }
        }
        if (!spaced.isEmpty() && !spaced.equals(upperAsIs) && !spaced.equals(norm)) {
            ors.add(cb.equal(vanUpper, spaced));
            if (pgCdUpper != null) {
                ors.add(cb.equal(pgCdUpper, spaced));
            }
        }

        /*
         * 세부 결제대행사 코드(예: KSNET USDP, PAYSO JPDP)는 해당 pg_cd 와 정확히 일치하는 건만 조회.
         * 대표 코드(KSNET, PAYSO, CHILLPAY 등)일 때만 계열 전체(LIKE)로 확장한다.
         */
        boolean isBaseVendorCode = isBaseVendorFamilyCode(upperAsIs, norm);
        if (isBaseVendorCode) {
            if (PgVendor.isPaysoFamily(pgCd) || "PAYSO".equalsIgnoreCase(pgCd)) {
                ors.add(cb.like(vanUpper, "PAYSO%"));
                ors.add(cb.like(vanUpper, "PAYSOLUTIONS%"));
            }
            if (PgVendor.isOxFamily(pgCd)) {
                ors.add(cb.like(vanUpper, "OX%"));
                ors.add(cb.like(vanUpper, "OXPAY%"));
            }
            if (PgVendor.isJpayFamily(pgCd)) {
                ors.add(cb.like(vanUpper, "JPAY%"));
            }
            if (PgVendor.isChillPayFamily(pgCd)) {
                ors.add(cb.like(vanUpper, "CHILLPAY%"));
                ors.add(cb.like(vanUpper, "CHILL%"));
            }
            if (PgVendor.isElementPayFamily(pgCd)) {
                ors.add(cb.like(vanUpper, "ELEMENTPAY%"));
                ors.add(cb.like(vanUpper, "ELEMENT%"));
            }
            if (PgVendor.isEximbayFamily(pgCd)) {
                ors.add(cb.like(vanUpper, "EXIMBAY%"));
            }
            if (PgVendor.isIlkFamily(pgCd)) {
                ors.add(cb.like(vanUpper, "ILK%"));
                ors.add(cb.like(vanUpper, "ILKPAY%"));
            }
            if (PgVendor.isQxipayFamily(pgCd)) {
                ors.add(cb.like(vanUpper, "QXIPAY%"));
                ors.add(cb.like(vanUpper, "QXPAY%"));
            }
            if (PgVendor.isOmspayFamily(pgCd)) {
                ors.add(cb.like(vanUpper, "OMSPAY%"));
                ors.add(cb.like(vanUpper, "WAYLAR%"));
            }
            if (PgVendor.isQbangFamily(pgCd)) {
                ors.add(cb.like(vanUpper, "QBANG%"));
                ors.add(cb.like(vanUpper, "QBANK%"));
                ors.add(cb.like(vanUpper, "QRBANK%"));
                ors.add(cb.like(vanUpper, "PAYPAY%"));
            }
            if (PgVendor.isKsnetFamily(pgCd)) {
                ors.add(cb.like(vanUpper, "KSNET%"));
                ors.add(cb.like(vanUpper, "KSPAY%"));
            }
            if (PgVendor.isTazapayFamily(pgCd)) {
                ors.add(cb.like(vanUpper, "TAZAPAY%"));
            }
            if (PgVendor.isOmiseFamily(pgCd)) {
                ors.add(cb.like(vanUpper, "OMISE%"));
                ors.add(cb.like(vanUpper, "OPN%"));
            }
            if (PgVendor.isCryptoFamily(pgCd) || "CRYPTO".equalsIgnoreCase(pgCd)) {
                ors.add(cb.like(vanUpper, "CRYPTO%"));
                try {
                    Path<String> originPath = root.get("origin");
                    ors.add(cb.equal(cb.upper(cb.trim(cb.coalesce(originPath, cb.literal("")))), "CRYPTO"));
                } catch (IllegalArgumentException ignored) {
                    /* Root 에 origin 이 없으면 van 만 */
                }
            }
        }

        parts.add(cb.or(ors.toArray(Predicate[]::new)));
    }

    private static boolean isBaseVendorFamilyCode(String upperAsIs, String norm) {
        return switch (norm) {
            case "KSNET", "KSPAY", "PAYSO", "PAYSOLUTIONS", "CHILLPAY", "CHILL",
                    "JPAY", "ELEMENTPAY", "ELEMENT", "EP", "EXIMBAY", "ILK", "ILKPAY",
                    "OX", "OXPAY", "QXIPAY", "QXPAY", "OMSPAY", "WAYLAR",
                    "QBANG", "QBANK", "QRBANK", "PAYPAY", "TAZAPAY", "OMISE", "OPN", "CRYPTO" -> true;
            default -> false;
        };
    }
}
