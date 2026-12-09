package com.pg.service;

import com.pg.entity.AppUser;
import com.pg.entity.OrgUnit;
import com.pg.entity.PgTrnsctn;
import com.pg.integration.pg.PgVendor;
import com.pg.receipt.TransactionReceiptEmailService;
import com.pg.repository.OrgUnitRepository;
import com.pg.repository.PgTrnsctnRepository;
import com.pg.service.settlement.SettlementArrearsService;
import com.pg.util.JpayNotifyStatusResolver;
import com.pg.util.TxnOutcomeReasonApplier;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * 결제내역 그리드 후속조치 ({@code tb_hq_notify_env_config} 자동무효·이메일무효·자동환불·강제환불 — 본사설정 전산설정관리에서 편집).
 * <p>
 * ChillPay: 자동무효·환불·강제환불은 Transaction API 호출 후 내부 상태 갱신.
 * JPAY: 자동환불·강제환불은 {@code /pay/trade/refund} API 호출. 무효는 수동무효·포털 처리.
 * ElementPay: 자동환불·강제환불은 {@code /merchant/initRefund}. 캐비닛 환불은 payment.refunded·refund.paid 웹훅으로 반영.
 * 자동무효(voidPayment)·이메일무효는 미지원 — UI에서 숨김.
 * Eximbay: 자동환불·강제환불은 {@code /v1/payments/{transaction_id}/cancel}. 자동무효는 미지원.
 * Payso: 자동무효·자동환불·강제환불은 {@code /payment/gateway/v2/payment/voidpayment}(정산 전 Void). 정산 후 환불 REST 없음.
 * PAYSO는 Void 후 Post Back 재송이 문서화되어 있지 않으므로, 후속조치 시
 * {@link PaysoNotiMirrorService} 로 NOTI {@code /noti/payso} 에 무효·환불을 미러한다.
 */
@Service
public class PayListActionService {

    public enum PayFollowAction {
        AUTO_VOID,
        EMAIL_VOID,
        AUTO_REFUND,
        FORCE_REFUND,
        /** JPAY 전용 — JPAY 포털 무효 승인 후 ICOPAY 수동 반영 */
        MANUAL_VOID,
        /** JPAY 전용 — JPAY 포털 환불 승인 후 ICOPAY 수동 반영 */
        MANUAL_REFUND
    }

    private final PayFollowPolicyService payFollowPolicyService;
    private final PgTrnsctnRepository trnsctnRepository;
    private final OrgUnitRepository orgUnitRepository;
    private final ChillPayService chillPayService;
    private final PayFollowEmailVoidService payFollowEmailVoidService;
    private final SettlementArrearsService settlementArrearsService;
    private final JpayManualFollowUpNotifyService jpayManualFollowUpNotifyService;
    private final JpayTradeApiService jpayTradeApiService;
    private final ElementPayPaymentService elementPayPaymentService;
    private final EximbayPaymentService eximbayPaymentService;
    private final QxipayPaymentService qxipayPaymentService;
    private final KsnetPaymentService ksnetPaymentService;
    private final PaysoPaymentService paysoPaymentService;
    private final OutcomeReasonWarmCoordinator outcomeReasonWarmCoordinator;
    private final MerchantOutboundNotifyService merchantOutboundNotifyService;
    private final TransactionReceiptEmailService transactionReceiptEmailService;
    private final PaysoNotiMirrorService paysoNotiMirrorService;
    private final KsnetNotiMirrorService ksnetNotiMirrorService;

    public PayListActionService(PayFollowPolicyService payFollowPolicyService,
                                PgTrnsctnRepository trnsctnRepository,
                                OrgUnitRepository orgUnitRepository,
                                ChillPayService chillPayService,
                                PayFollowEmailVoidService payFollowEmailVoidService,
                                SettlementArrearsService settlementArrearsService,
                                JpayManualFollowUpNotifyService jpayManualFollowUpNotifyService,
                                JpayTradeApiService jpayTradeApiService,
                                ElementPayPaymentService elementPayPaymentService,
                                EximbayPaymentService eximbayPaymentService,
                                QxipayPaymentService qxipayPaymentService,
                                KsnetPaymentService ksnetPaymentService,
                                PaysoPaymentService paysoPaymentService,
                                OutcomeReasonWarmCoordinator outcomeReasonWarmCoordinator,
                                MerchantOutboundNotifyService merchantOutboundNotifyService,
                                TransactionReceiptEmailService transactionReceiptEmailService,
                                PaysoNotiMirrorService paysoNotiMirrorService,
                                KsnetNotiMirrorService ksnetNotiMirrorService) {
        this.payFollowPolicyService = payFollowPolicyService;
        this.trnsctnRepository = trnsctnRepository;
        this.orgUnitRepository = orgUnitRepository;
        this.chillPayService = chillPayService;
        this.payFollowEmailVoidService = payFollowEmailVoidService;
        this.settlementArrearsService = settlementArrearsService;
        this.jpayManualFollowUpNotifyService = jpayManualFollowUpNotifyService;
        this.jpayTradeApiService = jpayTradeApiService;
        this.elementPayPaymentService = elementPayPaymentService;
        this.eximbayPaymentService = eximbayPaymentService;
        this.qxipayPaymentService = qxipayPaymentService;
        this.ksnetPaymentService = ksnetPaymentService;
        this.paysoPaymentService = paysoPaymentService;
        this.outcomeReasonWarmCoordinator = outcomeReasonWarmCoordinator;
        this.merchantOutboundNotifyService = merchantOutboundNotifyService;
        this.transactionReceiptEmailService = transactionReceiptEmailService;
        this.paysoNotiMirrorService = paysoNotiMirrorService;
        this.ksnetNotiMirrorService = ksnetNotiMirrorService;
    }

    @Transactional
    public String apply(Authentication authentication, String trnId, String actionRaw) {
        return apply(authentication, trnId, actionRaw, null);
    }

    @Transactional
    public String apply(Authentication authentication, String trnId, String actionRaw, String adminReason) {
        if (trnId == null || trnId.isBlank()) {
            throw new IllegalArgumentException("거래번호(trnId)가 필요합니다.");
        }
        if (actionRaw == null || actionRaw.isBlank()) {
            throw new IllegalArgumentException("action이 필요합니다.");
        }
        PayFollowAction action;
        try {
            action = PayFollowAction.valueOf(actionRaw.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("지원하지 않는 action입니다: " + actionRaw);
        }
        AppUser user = (authentication != null && authentication.getPrincipal() instanceof AppUser u) ? u : null;
        payFollowPolicyService.assertMayExecute(user, trnId, action);
        PgTrnsctn t = trnsctnRepository.findById(trnId.trim())
                .orElseThrow(() -> new IllegalArgumentException("거래를 찾을 수 없습니다."));

        boolean jpay = PgVendor.isJpayFamily(t.getVan());
        boolean elementPay = PgVendor.isElementPayFamily(t.getVan());
        boolean eximbay = PgVendor.isEximbayFamily(t.getVan());
        boolean qxipay = PgVendor.isQxipayFamily(t.getVan());
        boolean ksnet = PgVendor.isKsnetFamily(t.getVan());
        boolean payso = PgVendor.isPaysoFamily(t.getVan());
        if (action == PayFollowAction.EMAIL_VOID && !PayFollowPolicyService.isEmailVoidFollowTransaction(t)) {
            throw new IllegalStateException("이메일무효는 ChillPay 거래만 사용할 수 있습니다.");
        }
        if (jpay && action == PayFollowAction.AUTO_VOID) {
            throw new IllegalStateException(
                    "JPAY 거래는 자동무효·이메일무효를 사용할 수 없습니다. 수동무효 또는 JPAY 포털에서 처리하세요.");
        }
        if (elementPay && action == PayFollowAction.AUTO_VOID) {
            throw new IllegalStateException(
                    "이 거래는 승인 후 무효(void) API가 없습니다. 결제내역의 자동환불·강제환불로 처리하세요.");
        }
        if (qxipay && action == PayFollowAction.AUTO_VOID) {
            throw new IllegalStateException(
                    "이 거래는 승인 후 무효(void) API가 없습니다. 결제내역의 자동환불·강제환불로 처리하세요.");
        }
        if (eximbay && action == PayFollowAction.AUTO_VOID) {
            throw new IllegalStateException(
                    "해당 거래는 자동무효를 지원하지 않습니다. 승인 완료 건은 자동환불·강제환불을 사용하세요.");
        }
        if (!jpay && (action == PayFollowAction.MANUAL_VOID || action == PayFollowAction.MANUAL_REFUND)) {
            throw new IllegalStateException("수동무효·수동환불은 JPAY 거래만 지원합니다.");
        }

        String prevStatus = t.getStatus();
        String prevSettledYn = t.getSettledYn();
        String actor = user != null ? user.getUsername() : null;
        String apiDetail = null;
        boolean elementPayRefundPending = false;

        switch (action) {
            case EMAIL_VOID -> payFollowEmailVoidService.sendVoidRequestMail(t, actor);
            case AUTO_VOID -> {
                if (payso) {
                    String voidReason = adminReason != null && !adminReason.isBlank()
                            ? adminReason.trim() : "icopay void";
                    apiDetail = paysoPaymentService.requestVoid(t, voidReason);
                } else if (ksnet) {
                    String voidReason = adminReason != null && !adminReason.isBlank()
                            ? adminReason.trim() : "icopay void";
                    apiDetail = ksnetPaymentService.requestCancel(t, voidReason);
                } else {
                    long ouId = resolveMerchantOrgUnitId(t);
                    long chillTxn = parseChillPayTransactionId(t);
                    requireChillPayVan(t);
                    apiDetail = chillPayService.requestChillPayVoid(ouId, chillTxn);
                }
            }
            case AUTO_REFUND, FORCE_REFUND -> {
                String refundReason = adminReason != null && !adminReason.isBlank()
                        ? adminReason.trim()
                        : (action == PayFollowAction.FORCE_REFUND ? "icopay force refund" : "icopay refund");
                /* PAYSO 강제환불 = 수동 반영(Void API 없음·포털 처리 후 ICOPAY만) */
                if (payso && action == PayFollowAction.FORCE_REFUND) {
                    apiDetail = "PAYSO manual force refund (portal)";
                } else if (jpay) {
                    apiDetail = jpayTradeApiService.requestRefund(t, null, refundReason);
                } else if (elementPay) {
                    ElementPayPaymentService.RefundCallResult rr =
                            elementPayPaymentService.requestRefundOutcome(t, null, refundReason);
                    apiDetail = rr.detail();
                    elementPayRefundPending = !rr.completed();
                } else if (eximbay) {
                    apiDetail = eximbayPaymentService.requestCancel(t, refundReason);
                } else if (ksnet) {
                    apiDetail = ksnetPaymentService.requestCancel(t, refundReason);
                } else if (payso) {
                    apiDetail = paysoPaymentService.requestVoid(t, refundReason);
                } else if (qxipay) {
                    long ouId = resolveMerchantOrgUnitId(t);
                    String chargeId = t.getChillTransactionId() != null && !t.getChillTransactionId().isBlank()
                            ? t.getChillTransactionId().trim()
                            : (t.getPayNo() != null ? t.getPayNo().trim() : "");
                    if (chargeId.isBlank()) {
                        throw new IllegalStateException("QXIPAY chargeId가 없어 환불할 수 없습니다.");
                    }
                    Map<String, Object> rr = qxipayPaymentService.refund(ouId, chargeId, null, refundReason);
                    if (!Boolean.TRUE.equals(rr.get("success"))) {
                        String msg = rr.get("message") != null ? String.valueOf(rr.get("message")) : "QXIPAY 환불 실패";
                        throw new IllegalStateException(msg);
                    }
                    apiDetail = rr.get("data") != null ? String.valueOf(rr.get("data")) : "QXIPAY refund ok";
                } else {
                    long ouId = resolveMerchantOrgUnitId(t);
                    long chillTxn = parseChillPayTransactionId(t);
                    requireChillPayVan(t);
                    apiDetail = chillPayService.requestChillPayRefund(ouId, chillTxn);
                }
            }
            case MANUAL_VOID, MANUAL_REFUND -> requireJpayVan(t);
        }

        if (elementPayRefundPending) {
            TxnOutcomeReasonApplier.annotateOperationalNote(
                    t, "ELEMENTPAY_REFUND_CREATED", "REFUND_PENDING", "ELEMENTPAY");
            t.setChillPaymentStatus("refund waiting");
            trnsctnRepository.save(t);
            return "환불 요청이 접수되었습니다. 결제대행사에서 처리가 끝나면 환불 완료로 바뀝니다.";
        }

        String nextStatus = switch (action) {
            case AUTO_VOID -> "40";
            case EMAIL_VOID -> "41";
            case AUTO_REFUND -> "42";
            case FORCE_REFUND -> "31";
            case MANUAL_VOID -> "21";
            case MANUAL_REFUND -> "30";
        };
        t.setStatus(nextStatus);
        if (jpay) {
            String rc = switch (action) {
                case MANUAL_REFUND, AUTO_REFUND, FORCE_REFUND -> "09";
                case MANUAL_VOID -> "08";
                default -> "00";
            };
            t.setChillPaymentStatus(JpayNotifyStatusResolver.chillPaymentStatusLabel(nextStatus, rc));
            t.setPaidAt(null);
        } else if ((elementPay || eximbay || ksnet || payso)
                && (action == PayFollowAction.AUTO_REFUND || action == PayFollowAction.FORCE_REFUND
                || ((payso || ksnet) && action == PayFollowAction.AUTO_VOID))) {
            t.setPaidAt(null);
            if (apiDetail != null && !apiDetail.isBlank()) {
                String label = apiDetail.length() > 50 ? apiDetail.substring(0, 50) : apiDetail;
                t.setChillPaymentStatus(label);
            }
        }
        Optional<String> recordedReason = TxnOutcomeReasonApplier.applyIcopayFollowUp(t, prevStatus, nextStatus, action.name(), actor, adminReason, apiDetail);
        trnsctnRepository.save(t);
        outcomeReasonWarmCoordinator.onRecorded(recordedReason);

        try {
            settlementArrearsService.registerPostSettlementRecoveryIfDue(prevStatus, prevSettledYn, t);
        } catch (Exception ex) {
            org.slf4j.LoggerFactory.getLogger(PayListActionService.class)
                    .warn("환수금 자동등록 실패 trnId={}: {}", t.getTrnId(), ex.getMessage());
        }

        if (action == PayFollowAction.MANUAL_VOID || action == PayFollowAction.MANUAL_REFUND) {
            jpayManualFollowUpNotifyService.sendAfterManualFollowUp(t, action, actor);
        }
        if ((elementPay || payso || ksnet) && (action == PayFollowAction.AUTO_REFUND || action == PayFollowAction.FORCE_REFUND
                || action == PayFollowAction.AUTO_VOID)) {
            /* PAYSO·KSNET: 가맹 통보는 NOTI 미러만. ElementPay 등만 직통 아웃바운드 유지 */
            if (elementPay && !payso && !ksnet) {
                try {
                    merchantOutboundNotifyService.scheduleAfterTxnCommit(t, null, "PAY_FOLLOW");
                } catch (Exception e) {
                    org.slf4j.LoggerFactory.getLogger(PayListActionService.class)
                            .warn("후속 환불 가맹 통보 예약 실패 trnId={}: {}", t.getTrnId(), e.getMessage());
                }
            }
            String mirrorKind = action == PayFollowAction.AUTO_VOID ? "VOID" : "REFUND";
            if (payso) {
                try {
                    paysoNotiMirrorService.scheduleFollowUpMirrorAfterCommit(t, mirrorKind);
                } catch (Exception e) {
                    org.slf4j.LoggerFactory.getLogger(PayListActionService.class)
                            .warn("PAYSO NOTI 무효·환불 미러 예약 실패 trnId={}: {}", t.getTrnId(), e.getMessage());
                }
            }
            if (ksnet) {
                try {
                    ksnetNotiMirrorService.scheduleFollowUpAfterCommit(t, mirrorKind);
                } catch (Exception e) {
                    org.slf4j.LoggerFactory.getLogger(PayListActionService.class)
                            .warn("KSNET NOTI 무효·환불 미러 예약 실패 trnId={}: {}", t.getTrnId(), e.getMessage());
                }
            }
            try {
                transactionReceiptEmailService.scheduleAfterFollowUp(t);
            } catch (Exception e) {
                org.slf4j.LoggerFactory.getLogger(PayListActionService.class)
                        .warn("후속 거래명세서 메일 예약 실패 trnId={}: {}", t.getTrnId(), e.getMessage());
            }
        }
        return "처리되었습니다.";
    }

    private static void requireChillPayVan(PgTrnsctn t) {
        String v = t.getVan();
        if (v == null || !PgVendor.CHILLPAY.equalsIgnoreCase(v.trim())) {
            throw new IllegalStateException("ChillPay 거래만 API 무효·환불을 호출할 수 있습니다.");
        }
    }

    private static void requireJpayVan(PgTrnsctn t) {
        if (!PgVendor.isJpayFamily(t.getVan())) {
            throw new IllegalStateException("JPAY 거래만 수동무효·수동환불을 사용할 수 있습니다.");
        }
    }

    private long resolveMerchantOrgUnitId(PgTrnsctn t) {
        String code = t.getMerchantId();
        if (code == null || code.isBlank()) {
            throw new IllegalStateException("거래에 가맹점 코드가 없습니다.");
        }
        OrgUnit ou = orgUnitRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new IllegalStateException("가맹점(조직) 코드를 찾을 수 없습니다: " + code.trim()));
        return ou.getId();
    }

    private static long parseChillPayTransactionId(PgTrnsctn t) {
        String s = t.getChillTransactionId();
        if (s == null || s.isBlank()) {
            throw new IllegalStateException("ChillPay TransactionId가 없어 API 후속조치를 호출할 수 없습니다.");
        }
        try {
            return Long.parseLong(s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("ChillPay TransactionId 형식이 올바르지 않습니다: " + s);
        }
    }
}
