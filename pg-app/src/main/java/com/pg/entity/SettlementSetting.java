package com.pg.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 정산 기본설정 (가맹점 등록 시 설정, 정산실행에서 참조)
 * 출금제한, 지급한도, 보류율, 영업일, 정산주기, 이체옵션 등
 */
@Entity
@Table(name = "tb_settlement_setting")
public class SettlementSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "org_unit_id", nullable = false, unique = true)
    private Long orgUnitId;

    /** 출금제한일 (일) */
    @Column(name = "withdraw_limit_days")
    private Integer withdrawLimitDays;

    /** 출금제한 시작시간 */
    @Column(name = "withdraw_start_time")
    private LocalTime withdrawStartTime;

    /** 출금제한 종료시간 */
    @Column(name = "withdraw_end_time")
    private LocalTime withdrawEndTime;

    /**
     * 출금제한 유형: DAILY(매일), HOLIDAY(공휴일), EVE_HOLIDAY_17, EVE_HOLIDAY_18, NONE(미사용) 등.
     * 공휴일·전영업일 판단은 본사 영업일 설정과 연동해 출금 API·배치에서 해석합니다.
     */
    @Column(name = "withdraw_restrict_type", length = 32)
    private String withdrawRestrictType;

    /** 기본 지급한도 (원) */
    @Column(name = "pay_limit_default", precision = 18, scale = 0)
    private BigDecimal payLimitDefault;

    /** 추가 지급한도 (원) */
    @Column(name = "pay_limit_extra", precision = 18, scale = 0)
    private BigDecimal payLimitExtra;

    /** 출금한도 알림 SMS 여부 */
    @Column(name = "pay_limit_alert_sms", length = 1)
    private String payLimitAlertSms = "N";

    /** 보류율 본사정책 따름 Y/N (Y면 본사 수수료정책 롤링 비율/일수 사용) */
    @Column(name = "hold_rate_follow_hq", length = 1)
    private String holdRateFollowHq = "Y";

    /** 보류율 (%) - holdRateFollowHq=N일 때 사용 */
    @Column(name = "hold_rate", precision = 5, scale = 2)
    private BigDecimal holdRate;

    /** 보류기간 (일) - holdRateFollowHq=N일 때 사용 */
    @Column(name = "hold_days")
    private Integer holdDays;

    /** 정산주기 코드: RT,T0 / M5,M10,M30 / TM5,TM10,TM30(T0식 당일합산+격자) / H1..H12 / TH1..TH12 / D0~D90 / W+N / WK 등 */
    @Column(name = "calc_cycle", length = 64)
    private String calcCycle;

    /**
     * 예약된 다음 정산주기(전환 모드 NEXT_AFTER_RUN). 비어 있으면 없음.
     * 이 값이 있을 때는 {@link #calcCycle}을 당분간 유지하고, 정산 실행이 한 번 성공한 뒤 새 주기로 승격합니다.
     */
    @Column(name = "pending_calc_cycle", length = 64)
    private String pendingCalcCycle;

    @Column(name = "pending_calc_cycle_at")
    private LocalDateTime pendingCalcCycleAt;

    /** 정산 마감시간 */
    @Column(name = "calc_close_time")
    private LocalTime calcCloseTime;

    /** 정산구분: MANUAL(수동), AUTO(자동), FUMBANKING(펌뱅킹) */
    @Column(name = "calc_proc_type", length = 20)
    private String calcProcType = "MANUAL";

    /** 이체및송금구분: MANUAL, AUTO, AUTO_NO_MANUAL, ARBITRARY, NONE(사용안함) 등 */
    @Column(name = "transfer_type", length = 32)
    private String transferType;

    /** 이체주기 (일) */
    @Column(name = "transfer_cycle_days")
    private Integer transferCycleDays;

    /** 자동이체 최소금액 (원) — 이체및송금 최소금액(펌뱅킹) */
    @Column(name = "auto_transfer_min", precision = 18, scale = 0)
    private BigDecimal autoTransferMin;

    /** 정산 최소금액(원) — 미만이면 해당 주기 정산 연기 */
    @Column(name = "calc_min_amt", precision = 18, scale = 0)
    private BigDecimal calcMinAmt;

    /** 이체·송금 실행 시각(펌뱅킹 연동) */
    @Column(name = "transfer_exec_time")
    private LocalTime transferExecTime;

    /** 수수료 부가세(VAT) 적용 여부 — Y일 때 fee_vat_rate_pct 로 수수료 합에 부가세 산정 */
    @Column(name = "fee_vat_apply_yn", length = 1, nullable = false)
    private String feeVatApplyYn = "N";

    /** 수수료 부가세율(%) — 10이면 수수료의 10% */
    @Column(name = "fee_vat_rate_pct", precision = 7, scale = 4, nullable = false)
    private BigDecimal feeVatRatePct = BigDecimal.ZERO;

    /** 지급보류 여부 */
    @Column(name = "pay_hold_yn", length = 1)
    private String payHoldYn = "N";

    /**
     * 미수금 환수: AUTO(기본, 정산 시 FIFO 자동 차감) / MANUAL(「환수처리」 요청 후 다음 정산 마감 시만 차감).
     */
    @Column(name = "receivable_recovery_mode", length = 16, nullable = false)
    private String receivableRecoveryMode = "AUTO";

    /**
     * Y: 가맹점은 이 열({@link #receivableRecoveryMode})을 그대로 사용(개별 우선).
     * N: 가맹점은 소속 총판(MASTER_DIST) 정산설정의 동일 열을 따르고, 총판이 없으면 본사 기본(tb_hq_ledger_sys_settings).
     * 총판 조직 행은 항상 N으로 두며 총판 값이 하위 가맹 기본이 된다.
     */
    @Column(name = "receivable_recovery_override_yn", length = 1, nullable = false)
    private String receivableRecoveryOverrideYn = "N";

    /**
     * 무효(21·40) 정산 반영 방식(GENERAL/REVENUE/HYBRID). NULL이면 총판은 본사 기본, 가맹은(오버라이드 N) 총판·본사 상속.
     */
    @Column(name = "void_settlement_mode", length = 20)
    private String voidSettlementMode;

    @Column(name = "manual_void_settlement_mode", length = 20)
    private String manualVoidSettlementMode;

    @Column(name = "refund_settlement_mode", length = 20)
    private String refundSettlementMode;

    @Column(name = "force_refund_settlement_mode", length = 20)
    private String forceRefundSettlementMode;

    /**
     * Y: 가맹은 위 네 열을 우선(비어 있는 항목만 총판·본사 상속).
     * N: 가맹은 소속 총판(MASTER_DIST) 동일 열 → NULL이면 본사(tb_hq_ledger_sys_settings).
     */
    @Column(name = "void_refund_settlement_override_yn", length = 1, nullable = false)
    private String voidRefundSettlementOverrideYn = "N";

    /** 총판(MASTER_DIST) 하위 가맹 기본 — 고객 거래명세서 이메일 Y/N */
    @Column(name = "receipt_email_enabled_yn", length = 1)
    private String receiptEmailEnabledYn;

    /** 정산제외일 (쉼표 구분 문자열) */
    @Column(name = "calc_exclude_dates", length = 200)
    private String calcExcludeDates;

    /** 정산개시시간 (정산제외대상 활성 시 해당일 정산 시작시간) */
    @Column(name = "calc_start_time")
    private LocalTime calcStartTime;

    /** 정산제외대상: NONE, WEB, OFFLINE (주말/공휴일 등 제외일 시 제한할 결제수단) */
    @Column(name = "calc_exclude_target", length = 20)
    private String calcExcludeTarget;

    /** 정산제외 사용여부 (주말·공휴일 제외) */
    @Column(name = "calc_exclude_yn", length = 1)
    private String calcExcludeYn = "N";

    /** 월한도_결제 (원) */
    @Column(name = "pay_limit_month", precision = 18, scale = 0)
    private BigDecimal payLimitMonth;

    /** 연한도_결제 (원) */
    @Column(name = "pay_limit_year", precision = 18, scale = 0)
    private BigDecimal payLimitYear;

    /** 제한시(시)_결제 - 출금제한 시간(시) */
    @Column(name = "withdraw_limit_hour")
    private Integer withdrawLimitHour;

    /** 시간내결제금액 (원) */
    @Column(name = "pay_amount_in_time", precision = 18, scale = 0)
    private BigDecimal payAmountInTime;

    /** 동일카드제한 일(WEB) */
    @Column(name = "same_card_limit_day_web")
    private Integer sameCardLimitDayWeb;

    /** 동일카드제한 회(WEB) */
    @Column(name = "same_card_limit_cnt_web")
    private Integer sameCardLimitCntWeb;

    /** 동일카드제한 원(WEB) */
    @Column(name = "same_card_limit_amt_web", precision = 18, scale = 0)
    private BigDecimal sameCardLimitAmtWeb;

    /** 동일카드제한 일(단말) */
    @Column(name = "same_card_limit_day_terminal")
    private Integer sameCardLimitDayTerminal;

    /** 동일카드제한 회(단말) */
    @Column(name = "same_card_limit_cnt_terminal")
    private Integer sameCardLimitCntTerminal;

    /** 동일카드제한 원(단말) */
    @Column(name = "same_card_limit_amt_terminal", precision = 18, scale = 0)
    private BigDecimal sameCardLimitAmtTerminal;

    /** 일 지급한도 (원) */
    @Column(name = "pay_limit_daily", precision = 18, scale = 0)
    private BigDecimal payLimitDaily;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrgUnitId() { return orgUnitId; }
    public void setOrgUnitId(Long orgUnitId) { this.orgUnitId = orgUnitId; }
    public Integer getWithdrawLimitDays() { return withdrawLimitDays; }
    public void setWithdrawLimitDays(Integer withdrawLimitDays) { this.withdrawLimitDays = withdrawLimitDays; }
    public LocalTime getWithdrawStartTime() { return withdrawStartTime; }
    public void setWithdrawStartTime(LocalTime withdrawStartTime) { this.withdrawStartTime = withdrawStartTime; }
    public LocalTime getWithdrawEndTime() { return withdrawEndTime; }
    public void setWithdrawEndTime(LocalTime withdrawEndTime) { this.withdrawEndTime = withdrawEndTime; }
    public String getWithdrawRestrictType() { return withdrawRestrictType; }
    public void setWithdrawRestrictType(String withdrawRestrictType) { this.withdrawRestrictType = withdrawRestrictType; }
    public BigDecimal getPayLimitDefault() { return payLimitDefault; }
    public void setPayLimitDefault(BigDecimal payLimitDefault) { this.payLimitDefault = payLimitDefault; }
    public BigDecimal getPayLimitExtra() { return payLimitExtra; }
    public void setPayLimitExtra(BigDecimal payLimitExtra) { this.payLimitExtra = payLimitExtra; }
    public String getPayLimitAlertSms() { return payLimitAlertSms; }
    public void setPayLimitAlertSms(String payLimitAlertSms) { this.payLimitAlertSms = payLimitAlertSms; }
    public String getHoldRateFollowHq() { return holdRateFollowHq; }
    public void setHoldRateFollowHq(String holdRateFollowHq) { this.holdRateFollowHq = holdRateFollowHq; }
    public BigDecimal getHoldRate() { return holdRate; }
    public void setHoldRate(BigDecimal holdRate) { this.holdRate = holdRate; }
    public Integer getHoldDays() { return holdDays; }
    public void setHoldDays(Integer holdDays) { this.holdDays = holdDays; }
    public String getCalcCycle() { return calcCycle; }
    public void setCalcCycle(String calcCycle) { this.calcCycle = calcCycle; }
    public String getPendingCalcCycle() { return pendingCalcCycle; }
    public void setPendingCalcCycle(String pendingCalcCycle) { this.pendingCalcCycle = pendingCalcCycle; }
    public LocalDateTime getPendingCalcCycleAt() { return pendingCalcCycleAt; }
    public void setPendingCalcCycleAt(LocalDateTime pendingCalcCycleAt) { this.pendingCalcCycleAt = pendingCalcCycleAt; }
    public LocalTime getCalcCloseTime() { return calcCloseTime; }
    public void setCalcCloseTime(LocalTime calcCloseTime) { this.calcCloseTime = calcCloseTime; }
    public String getCalcProcType() { return calcProcType; }
    public void setCalcProcType(String calcProcType) { this.calcProcType = calcProcType; }
    public String getTransferType() { return transferType; }
    public void setTransferType(String transferType) { this.transferType = transferType; }
    public Integer getTransferCycleDays() { return transferCycleDays; }
    public void setTransferCycleDays(Integer transferCycleDays) { this.transferCycleDays = transferCycleDays; }
    public BigDecimal getAutoTransferMin() { return autoTransferMin; }
    public void setAutoTransferMin(BigDecimal autoTransferMin) { this.autoTransferMin = autoTransferMin; }
    public BigDecimal getCalcMinAmt() { return calcMinAmt; }
    public void setCalcMinAmt(BigDecimal calcMinAmt) { this.calcMinAmt = calcMinAmt; }
    public LocalTime getTransferExecTime() { return transferExecTime; }
    public void setTransferExecTime(LocalTime transferExecTime) { this.transferExecTime = transferExecTime; }
    public String getFeeVatApplyYn() { return feeVatApplyYn; }
    public void setFeeVatApplyYn(String feeVatApplyYn) { this.feeVatApplyYn = feeVatApplyYn; }
    public BigDecimal getFeeVatRatePct() { return feeVatRatePct; }
    public void setFeeVatRatePct(BigDecimal feeVatRatePct) { this.feeVatRatePct = feeVatRatePct; }
    public String getPayHoldYn() { return payHoldYn; }
    public void setPayHoldYn(String payHoldYn) { this.payHoldYn = payHoldYn; }
    public String getReceivableRecoveryMode() { return receivableRecoveryMode; }
    public void setReceivableRecoveryMode(String receivableRecoveryMode) { this.receivableRecoveryMode = receivableRecoveryMode; }
    public String getReceivableRecoveryOverrideYn() { return receivableRecoveryOverrideYn; }
    public void setReceivableRecoveryOverrideYn(String receivableRecoveryOverrideYn) {
        this.receivableRecoveryOverrideYn = receivableRecoveryOverrideYn;
    }
    public String getVoidSettlementMode() { return voidSettlementMode; }
    public void setVoidSettlementMode(String voidSettlementMode) { this.voidSettlementMode = voidSettlementMode; }
    public String getManualVoidSettlementMode() { return manualVoidSettlementMode; }
    public void setManualVoidSettlementMode(String manualVoidSettlementMode) { this.manualVoidSettlementMode = manualVoidSettlementMode; }
    public String getRefundSettlementMode() { return refundSettlementMode; }
    public void setRefundSettlementMode(String refundSettlementMode) { this.refundSettlementMode = refundSettlementMode; }
    public String getForceRefundSettlementMode() { return forceRefundSettlementMode; }
    public void setForceRefundSettlementMode(String forceRefundSettlementMode) { this.forceRefundSettlementMode = forceRefundSettlementMode; }
    public String getVoidRefundSettlementOverrideYn() { return voidRefundSettlementOverrideYn; }
    public void setVoidRefundSettlementOverrideYn(String voidRefundSettlementOverrideYn) {
        this.voidRefundSettlementOverrideYn = voidRefundSettlementOverrideYn;
    }
    public String getReceiptEmailEnabledYn() { return receiptEmailEnabledYn; }
    public void setReceiptEmailEnabledYn(String receiptEmailEnabledYn) { this.receiptEmailEnabledYn = receiptEmailEnabledYn; }
    public String getCalcExcludeDates() { return calcExcludeDates; }
    public void setCalcExcludeDates(String calcExcludeDates) { this.calcExcludeDates = calcExcludeDates; }
    public LocalTime getCalcStartTime() { return calcStartTime; }
    public void setCalcStartTime(LocalTime calcStartTime) { this.calcStartTime = calcStartTime; }
    public String getCalcExcludeTarget() { return calcExcludeTarget; }
    public void setCalcExcludeTarget(String calcExcludeTarget) { this.calcExcludeTarget = calcExcludeTarget; }
    public String getCalcExcludeYn() { return calcExcludeYn; }
    public void setCalcExcludeYn(String calcExcludeYn) { this.calcExcludeYn = calcExcludeYn; }
    public BigDecimal getPayLimitMonth() { return payLimitMonth; }
    public void setPayLimitMonth(BigDecimal payLimitMonth) { this.payLimitMonth = payLimitMonth; }
    public BigDecimal getPayLimitYear() { return payLimitYear; }
    public void setPayLimitYear(BigDecimal payLimitYear) { this.payLimitYear = payLimitYear; }
    public Integer getWithdrawLimitHour() { return withdrawLimitHour; }
    public void setWithdrawLimitHour(Integer withdrawLimitHour) { this.withdrawLimitHour = withdrawLimitHour; }
    public BigDecimal getPayAmountInTime() { return payAmountInTime; }
    public void setPayAmountInTime(BigDecimal payAmountInTime) { this.payAmountInTime = payAmountInTime; }
    public Integer getSameCardLimitDayWeb() { return sameCardLimitDayWeb; }
    public void setSameCardLimitDayWeb(Integer sameCardLimitDayWeb) { this.sameCardLimitDayWeb = sameCardLimitDayWeb; }
    public Integer getSameCardLimitCntWeb() { return sameCardLimitCntWeb; }
    public void setSameCardLimitCntWeb(Integer sameCardLimitCntWeb) { this.sameCardLimitCntWeb = sameCardLimitCntWeb; }
    public BigDecimal getSameCardLimitAmtWeb() { return sameCardLimitAmtWeb; }
    public void setSameCardLimitAmtWeb(BigDecimal sameCardLimitAmtWeb) { this.sameCardLimitAmtWeb = sameCardLimitAmtWeb; }
    public Integer getSameCardLimitDayTerminal() { return sameCardLimitDayTerminal; }
    public void setSameCardLimitDayTerminal(Integer sameCardLimitDayTerminal) { this.sameCardLimitDayTerminal = sameCardLimitDayTerminal; }
    public Integer getSameCardLimitCntTerminal() { return sameCardLimitCntTerminal; }
    public void setSameCardLimitCntTerminal(Integer sameCardLimitCntTerminal) { this.sameCardLimitCntTerminal = sameCardLimitCntTerminal; }
    public BigDecimal getSameCardLimitAmtTerminal() { return sameCardLimitAmtTerminal; }
    public void setSameCardLimitAmtTerminal(BigDecimal sameCardLimitAmtTerminal) { this.sameCardLimitAmtTerminal = sameCardLimitAmtTerminal; }
    public BigDecimal getPayLimitDaily() { return payLimitDaily; }
    public void setPayLimitDaily(BigDecimal payLimitDaily) { this.payLimitDaily = payLimitDaily; }

    /** 총판 기준통화 기준 1회 최대 결제 한도. 비우면 제한 없음. */
    @Column(name = "pay_lmt_tx_max", precision = 18, scale = 2)
    private BigDecimal payLmtTxMax;
    @Column(name = "pay_lmt_tx_min", precision = 18, scale = 2)
    private BigDecimal payLmtTxMin;
    @Column(name = "pay_lmt_day", precision = 18, scale = 2)
    private BigDecimal payLmtDay;
    @Column(name = "pay_lmt_month", precision = 18, scale = 2)
    private BigDecimal payLmtMonth;
    @Column(name = "pay_lmt_year_corp", precision = 18, scale = 2)
    private BigDecimal payLmtYearCorp;
    @Column(name = "pay_lmt_year_ind", precision = 18, scale = 2)
    private BigDecimal payLmtYearInd;
    /** 가맹: FOLLOW(총판설정따름) / DIRECT(직접설정). 총판 행은 사용하지 않음. */
    @Column(name = "pay_lmt_tx_max_mode", length = 8)
    private String payLmtTxMaxMode;
    @Column(name = "pay_lmt_tx_min_mode", length = 8)
    private String payLmtTxMinMode;
    @Column(name = "pay_lmt_day_mode", length = 8)
    private String payLmtDayMode;
    @Column(name = "pay_lmt_month_mode", length = 8)
    private String payLmtMonthMode;
    @Column(name = "pay_lmt_year_corp_mode", length = 8)
    private String payLmtYearCorpMode;
    @Column(name = "pay_lmt_year_ind_mode", length = 8)
    private String payLmtYearIndMode;
    /** WARN_ONLY / ALWAYS / DISABLED. 가맹은 FOLLOW(총판설정따름) 가능. */
    @Column(name = "pay_lmt_ui_mode", length = 16)
    private String payLmtUiMode;
    /** 한도 기준통화. 총판은 기본 통화, 가맹은 직접선택 값. */
    @Column(name = "pay_lmt_currency", length = 8)
    private String payLmtCurrency;
    /** 가맹: FOLLOW(총판설정 따름) / DIRECT(직접선택). 총판 행은 사용하지 않음. */
    @Column(name = "pay_lmt_currency_mode", length = 8)
    private String payLmtCurrencyMode;

    public BigDecimal getPayLmtTxMax() { return payLmtTxMax; }
    public void setPayLmtTxMax(BigDecimal payLmtTxMax) { this.payLmtTxMax = payLmtTxMax; }
    public BigDecimal getPayLmtTxMin() { return payLmtTxMin; }
    public void setPayLmtTxMin(BigDecimal payLmtTxMin) { this.payLmtTxMin = payLmtTxMin; }
    public BigDecimal getPayLmtDay() { return payLmtDay; }
    public void setPayLmtDay(BigDecimal payLmtDay) { this.payLmtDay = payLmtDay; }
    public BigDecimal getPayLmtMonth() { return payLmtMonth; }
    public void setPayLmtMonth(BigDecimal payLmtMonth) { this.payLmtMonth = payLmtMonth; }
    public BigDecimal getPayLmtYearCorp() { return payLmtYearCorp; }
    public void setPayLmtYearCorp(BigDecimal payLmtYearCorp) { this.payLmtYearCorp = payLmtYearCorp; }
    public BigDecimal getPayLmtYearInd() { return payLmtYearInd; }
    public void setPayLmtYearInd(BigDecimal payLmtYearInd) { this.payLmtYearInd = payLmtYearInd; }
    public String getPayLmtTxMaxMode() { return payLmtTxMaxMode; }
    public void setPayLmtTxMaxMode(String payLmtTxMaxMode) { this.payLmtTxMaxMode = payLmtTxMaxMode; }
    public String getPayLmtTxMinMode() { return payLmtTxMinMode; }
    public void setPayLmtTxMinMode(String payLmtTxMinMode) { this.payLmtTxMinMode = payLmtTxMinMode; }
    public String getPayLmtDayMode() { return payLmtDayMode; }
    public void setPayLmtDayMode(String payLmtDayMode) { this.payLmtDayMode = payLmtDayMode; }
    public String getPayLmtMonthMode() { return payLmtMonthMode; }
    public void setPayLmtMonthMode(String payLmtMonthMode) { this.payLmtMonthMode = payLmtMonthMode; }
    public String getPayLmtYearCorpMode() { return payLmtYearCorpMode; }
    public void setPayLmtYearCorpMode(String payLmtYearCorpMode) { this.payLmtYearCorpMode = payLmtYearCorpMode; }
    public String getPayLmtYearIndMode() { return payLmtYearIndMode; }
    public void setPayLmtYearIndMode(String payLmtYearIndMode) { this.payLmtYearIndMode = payLmtYearIndMode; }
    public String getPayLmtUiMode() { return payLmtUiMode; }
    public void setPayLmtUiMode(String payLmtUiMode) { this.payLmtUiMode = payLmtUiMode; }
    public String getPayLmtCurrency() { return payLmtCurrency; }
    public void setPayLmtCurrency(String payLmtCurrency) { this.payLmtCurrency = payLmtCurrency; }
    public String getPayLmtCurrencyMode() { return payLmtCurrencyMode; }
    public void setPayLmtCurrencyMode(String payLmtCurrencyMode) { this.payLmtCurrencyMode = payLmtCurrencyMode; }
}
