package com.pg.util;

import com.pg.entity.PgAgency;
import com.pg.entity.PgAgencyCostPolicy;
import com.pg.integration.pg.PgVendor;
import com.pg.service.PayListActionService;

import java.util.Map;

/**
 * 결제대행사({@code tb_pg_agency})별 ICOPAY 후속조치 허용.
 * <p>
 * 노티 미들웨어({@code integ_noti_yn})는 MID·Route·Key로 <strong>거래를 적재</strong>만 한다.
 * 후속조치는 적재된 승인 건에 대해 ICOPAY UI/API가 노출하는 기능이며, 다음이 모두 Y여야 활성화된다.
 * <ol>
 *   <li>이 클래스의 대행사 허용(본사 연동배포/결제대행사 설정)</li>
 *   <li>전산설정 결제 후속조치(NOTI 환경설정 전역)</li>
 *   <li>조직 단계별 후속조치 상한</li>
 *   <li>가맹점 프로필(MERCHANT 로그인)</li>
 *   <li>계열 하드 규칙(JPAY 수동만, ChillPay 이메일무효, EP/Eximbay 환불 API만) 및 시간 창</li>
 * </ol>
 */
public final class PgAgencyPayFollowCapability {

    private PgAgencyPayFollowCapability() {
    }

    public static boolean yn(String s) {
        return s != null && "Y".equalsIgnoreCase(s.trim());
    }

    public static String ynOrN(String s) {
        return yn(s) ? "Y" : "N";
    }

    /**
     * 결제망 API·ICOPAY 구현상 해당 계열이 수행할 수 있는 후속조치.
     * HQ 스위치를 켜도 불가능한 조합은 여기서 막는다.
     */
    public static boolean familyApiAllows(String pgCd, PayListActionService.PayFollowAction action) {
        if (action == null) {
            return false;
        }
        /* OMSPAY — 환불·무효 REST 없음 */
        if (PgVendor.isOmspayFamily(pgCd)) {
            return false;
        }
        /* Payso — Void API만(정산 전). 운영상 태국 달력 당일 취소. 강제환불=수동 반영. */
        if (PgVendor.isPaysoFamily(pgCd)) {
            return switch (action) {
                case AUTO_VOID, AUTO_REFUND, FORCE_REFUND -> true;
                default -> false;
            };
        }
        /* KSNET — cancel API 하나로 당일 무효·정산전 환불·정산후 강제환불(수수료 구분). */
        if (PgVendor.isKsnetFamily(pgCd)) {
            return switch (action) {
                case AUTO_VOID, AUTO_REFUND, FORCE_REFUND -> true;
                default -> false;
            };
        }
        boolean jpay = PgVendor.isJpayFamily(pgCd);
        boolean chill = PgVendor.isChillPayFamily(pgCd);
        boolean refundApiOnly = PgVendor.isElementPayFamily(pgCd) || PgVendor.isEximbayFamily(pgCd)
                || PgVendor.isQxipayFamily(pgCd);
        return switch (action) {
            case AUTO_VOID -> chill && !jpay && !refundApiOnly;
            case EMAIL_VOID -> chill && !jpay;
            case MANUAL_VOID, MANUAL_REFUND -> jpay;
            case AUTO_REFUND, FORCE_REFUND -> true;
        };
    }

    /** PAYSO 강제환불·JPAY 수동무효/환불 — PG API 없이 ICOPAY 상태·수수료만 반영. */
    public static boolean isManualReflectAction(String pgCd, PayListActionService.PayFollowAction action) {
        if (action == null) {
            return false;
        }
        if (action == PayListActionService.PayFollowAction.MANUAL_VOID
                || action == PayListActionService.PayFollowAction.MANUAL_REFUND) {
            return true;
        }
        return action == PayListActionService.PayFollowAction.FORCE_REFUND
                && PgVendor.isPaysoFamily(pgCd);
    }

    public static boolean familyAllowsSameDayRefund(String pgCd) {
        return PgVendor.isElementPayFamily(pgCd);
    }

    /** 신규 행·마이그레이션과 동일한 계열 기본값(현재 하드 규칙과 맞춤). */
    public static void applyFamilyDefaults(PgAgency a) {
        if (a == null) {
            return;
        }
        String cd = a.getPgCd();
        if (PgVendor.isChillPayFamily(cd)) {
            a.setPayFollowAutoVoidYn("Y");
            a.setPayFollowEmailVoidYn("Y");
            a.setPayFollowManualVoidYn("N");
            a.setPayFollowAutoRefundYn("Y");
            a.setPayFollowManualRefundYn("N");
            a.setPayFollowForceRefundYn("Y");
            a.setPayFollowSameDayRefundYn("N");
            return;
        }
        if (PgVendor.isJpayFamily(cd)) {
            a.setPayFollowAutoVoidYn("N");
            a.setPayFollowEmailVoidYn("N");
            a.setPayFollowManualVoidYn("Y");
            a.setPayFollowAutoRefundYn("Y");
            a.setPayFollowManualRefundYn("Y");
            a.setPayFollowForceRefundYn("Y");
            a.setPayFollowSameDayRefundYn("N");
            return;
        }
        if (PgVendor.isKsnetFamily(cd)) {
            a.setPayFollowAutoVoidYn("Y");
            a.setPayFollowEmailVoidYn("N");
            a.setPayFollowManualVoidYn("N");
            a.setPayFollowAutoRefundYn("Y");
            a.setPayFollowManualRefundYn("N");
            a.setPayFollowForceRefundYn("Y");
            a.setPayFollowSameDayRefundYn("N");
            return;
        }
        if (PgVendor.isElementPayFamily(cd) || PgVendor.isQxipayFamily(cd)) {
            a.setPayFollowAutoVoidYn("N");
            a.setPayFollowEmailVoidYn("N");
            a.setPayFollowManualVoidYn("N");
            a.setPayFollowAutoRefundYn("Y");
            a.setPayFollowManualRefundYn("N");
            a.setPayFollowForceRefundYn("Y");
            a.setPayFollowSameDayRefundYn(PgVendor.isElementPayFamily(cd) ? "Y" : "N");
            return;
        }
        if (PgVendor.isPaysoFamily(cd)) {
            a.setPayFollowAutoVoidYn("Y");
            a.setPayFollowEmailVoidYn("N");
            a.setPayFollowManualVoidYn("N");
            a.setPayFollowAutoRefundYn("Y");
            a.setPayFollowManualRefundYn("N");
            a.setPayFollowForceRefundYn("Y");
            a.setPayFollowSameDayRefundYn("N");
            return;
        }
        if (PgVendor.isOmspayFamily(cd)) {
            a.setPayFollowAutoVoidYn("N");
            a.setPayFollowEmailVoidYn("N");
            a.setPayFollowManualVoidYn("N");
            a.setPayFollowAutoRefundYn("N");
            a.setPayFollowManualRefundYn("N");
            a.setPayFollowForceRefundYn("N");
            a.setPayFollowSameDayRefundYn("N");
            return;
        }
        a.setPayFollowAutoVoidYn("N");
        a.setPayFollowEmailVoidYn("N");
        a.setPayFollowManualVoidYn("N");
        a.setPayFollowAutoRefundYn("Y");
        a.setPayFollowManualRefundYn("N");
        a.setPayFollowForceRefundYn("Y");
        a.setPayFollowSameDayRefundYn("N");
    }

    public static PayFollowActionMode resolveMode(PgAgency a, PgAgencyCostPolicy costPolicy,
                                                   PayListActionService.PayFollowAction action) {
        if (a == null || action == null) {
            return PayFollowActionMode.INACTIVE;
        }
        String agencyFlag = agencyFlag(a, action);
        PayFollowActionMode mode;
        if (a.getCostPolicyId() != null) {
            if (!yn(agencyFlag)) {
                return PayFollowActionMode.INACTIVE;
            }
            mode = costPolicy != null ? PayFollowActionMode.from(costMode(costPolicy, action))
                    : PayFollowActionMode.INACTIVE;
        } else {
            mode = yn(agencyFlag) ? PayFollowActionMode.ACTIVE : PayFollowActionMode.INACTIVE;
        }
        if (mode == PayFollowActionMode.ACTIVE && !familyApiAllows(a.getPgCd(), action)) {
            return PayFollowActionMode.INACTIVE;
        }
        return mode;
    }

    public static PayFollowActionMode resolveVisibility(PgAgency a, PgAgencyCostPolicy costPolicy,
                                                         PayListActionService.PayFollowAction action) {
        return resolveMode(a, costPolicy, action);
    }

    public static boolean allows(PgAgency a, PgAgencyCostPolicy costPolicy,
                                 PayListActionService.PayFollowAction action) {
        return resolveMode(a, costPolicy, action).executable();
    }

    public static boolean allows(PgAgency a, PayListActionService.PayFollowAction action) {
        return allows(a, null, action);
    }

    private static String agencyFlag(PgAgency a, PayListActionService.PayFollowAction action) {
        return switch (action) {
            case AUTO_VOID -> a.getPayFollowAutoVoidYn();
            case EMAIL_VOID -> a.getPayFollowEmailVoidYn();
            case MANUAL_VOID -> a.getPayFollowManualVoidYn();
            case AUTO_REFUND -> a.getPayFollowAutoRefundYn();
            case MANUAL_REFUND -> a.getPayFollowManualRefundYn();
            case FORCE_REFUND -> a.getPayFollowForceRefundYn();
        };
    }

    private static String costMode(PgAgencyCostPolicy p, PayListActionService.PayFollowAction action) {
        return switch (action) {
            case AUTO_VOID -> p.getPfModeAutoVoid();
            case EMAIL_VOID -> p.getPfModeEmailVoid();
            case MANUAL_VOID -> p.getPfModeManualVoid();
            case AUTO_REFUND -> p.getPfModeAutoRefund();
            case MANUAL_REFUND -> p.getPfModeManualRefund();
            case FORCE_REFUND -> p.getPfModeForceRefund();
        };
    }

    public static PayFollowActionMode resolveSameDayVisibility(PgAgency a, PgAgencyCostPolicy costPolicy) {
        if (a == null) {
            return PayFollowActionMode.INACTIVE;
        }
        PayFollowActionMode mode;
        if (a.getCostPolicyId() != null) {
            if (!yn(a.getPayFollowSameDayRefundYn())) {
                return PayFollowActionMode.INACTIVE;
            }
            mode = costPolicy != null ? PayFollowActionMode.from(costPolicy.getPfModeSameDay())
                    : PayFollowActionMode.INACTIVE;
        } else {
            mode = yn(a.getPayFollowSameDayRefundYn())
                    ? PayFollowActionMode.ACTIVE : PayFollowActionMode.INACTIVE;
        }
        if (mode == PayFollowActionMode.ACTIVE && !familyAllowsSameDayRefund(a.getPgCd())) {
            return PayFollowActionMode.INACTIVE;
        }
        return mode;
    }

    public static boolean allowsSameDayRefund(PgAgency a, PgAgencyCostPolicy costPolicy) {
        return resolveSameDayVisibility(a, costPolicy).executable();
    }

    public static boolean allowsSameDayRefund(PgAgency a) {
        return allowsSameDayRefund(a, null);
    }

    public static void putFlags(Map<String, Object> m, PgAgency p) {
        if (m == null || p == null) {
            return;
        }
        m.put("payFollowAutoVoidYn", ynOrN(p.getPayFollowAutoVoidYn()));
        m.put("payFollowEmailVoidYn", ynOrN(p.getPayFollowEmailVoidYn()));
        m.put("payFollowManualVoidYn", ynOrN(p.getPayFollowManualVoidYn()));
        m.put("payFollowAutoRefundYn", ynOrN(p.getPayFollowAutoRefundYn()));
        m.put("payFollowManualRefundYn", ynOrN(p.getPayFollowManualRefundYn()));
        m.put("payFollowForceRefundYn", ynOrN(p.getPayFollowForceRefundYn()));
        m.put("payFollowSameDayRefundYn", ynOrN(p.getPayFollowSameDayRefundYn()));
        m.put("pfVoidStartMin", p.getPfVoidStartMin());
        m.put("pfVoidEndMin", p.getPfVoidEndMin());
        m.put("pfRefundAfterDays", p.getPfRefundAfterDays());
        m.put("pfForceAfterDays", p.getPfForceAfterDays());
        m.put("pfRefundWindowStartMin", p.getPfRefundWindowStartMin());
        m.put("pfFollowRefZone", p.getPfFollowRefZone() != null ? p.getPfFollowRefZone() : "");
        boolean followGlobal = p.getPfVoidStartMin() == null && p.getPfVoidEndMin() == null
                && p.getPfRefundAfterDays() == null && p.getPfForceAfterDays() == null
                && p.getPfRefundWindowStartMin() == null;
        m.put("pfFollowGlobal", followGlobal);
    }
}
