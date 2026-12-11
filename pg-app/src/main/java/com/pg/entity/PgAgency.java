package com.pg.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 결제대행사 - 총본사에서 여러 국가 PG사 API로 구축한 결제 모듈.
 * 가맹점이 이 결제대행사를 선택하여 결제 서비스를 이용.
 * <p>
 * 연동 용도(노티 / URL결제 / 웹챗봇 / API)는 <strong>행당 하나</strong>만 Y로 두고, PG코드는 용도별로 분리 등록하는 것을 권장한다.
 * {@code api_endpoint}는 구버전 호환·ChillPay URL 병합용으로 유지한다.
 */
@Entity
@Table(name = "tb_pg_agency")
public class PgAgency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pg_cd", nullable = false, unique = true, length = 20)
    private String pgCd;

    @Column(name = "pg_nm", nullable = false, length = 100)
    private String pgNm;

    /** 결제대행사 등록(근원원가) FK — 필수(신규·저장 시 검증) */
    @Column(name = "cost_policy_id")
    private Long costPolicyId;

    /** 구버전 통합 URL (신규는 용도별 엔드포인트 우선) */
    @Column(name = "api_endpoint", length = 255)
    private String apiEndpoint;

    /** 노티 미들웨어·노티 처리 연동에 사용하는 기준 URL(참고·식별) */
    @Column(name = "endpoint_noti", length = 512)
    private String endpointNoti;

    /** URL 결제(피지사 URL 플로우) 연동용 엔드포인트 */
    @Column(name = "endpoint_url_pay", length = 512)
    private String endpointUrlPay;

    /** API 연동·웹챗봇 결제(피지사 API 직연동)용 엔드포인트 */
    @Column(name = "endpoint_api", length = 512)
    private String endpointApi;

    /** 연동 용도: 노티 미들웨어에서 MID·Route·Key·IV 매칭 후 가맹점 적재 */
    @Column(name = "integ_noti_yn", nullable = false, length = 1)
    private String integNotiYn = "N";

    @Column(name = "integ_url_pay_yn", nullable = false, length = 1)
    private String integUrlPayYn = "N";

    @Column(name = "integ_web_chatbot_yn", nullable = false, length = 1)
    private String integWebChatbotYn = "N";

    @Column(name = "integ_api_yn", nullable = false, length = 1)
    private String integApiYn = "N";

    /** JPAY 가맹 API 구독(정기) 연동 — integ_api_yn 과 별도 */
    @Column(name = "integ_api_subscription_yn", nullable = false, length = 1)
    private String integApiSubscriptionYn = "N";

    @Column(name = "endpoint_api_subscription", length = 512)
    private String endpointApiSubscription;

    /** URL 재결제(저장 카드·CreditToken) 연동 */
    @Column(name = "integ_url_pay_repay_yn", nullable = false, length = 1)
    private String integUrlPayRepayYn = "N";

    @Column(name = "endpoint_url_pay_repay", length = 512)
    private String endpointUrlPayRepay;

    @Column(name = "use_yn", length = 1)
    private String useYn = "Y";

    /** 결제 운영 대행사(Y): 가맹점 PG 선택·연동에 노출. 사용(use_yn)이 Y인 항목 중 운영으로 지정된 것만 */
    @Column(name = "operational_yn", length = 1)
    private String operationalYn = "N";

    /** ICOPAY 후속조치 노출 허용 — 노티 적재(integ_noti_yn)와 별개. 전산·단계·가맹 스위치와 AND */
    @Column(name = "pay_follow_auto_void_yn", nullable = false, length = 1)
    private String payFollowAutoVoidYn = "N";

    @Column(name = "pay_follow_email_void_yn", nullable = false, length = 1)
    private String payFollowEmailVoidYn = "N";

    @Column(name = "pay_follow_manual_void_yn", nullable = false, length = 1)
    private String payFollowManualVoidYn = "N";

    @Column(name = "pay_follow_auto_refund_yn", nullable = false, length = 1)
    private String payFollowAutoRefundYn = "Y";

    @Column(name = "pay_follow_manual_refund_yn", nullable = false, length = 1)
    private String payFollowManualRefundYn = "N";

    @Column(name = "pay_follow_force_refund_yn", nullable = false, length = 1)
    private String payFollowForceRefundYn = "Y";

    @Column(name = "pay_follow_same_day_refund_yn", nullable = false, length = 1)
    private String payFollowSameDayRefundYn = "N";

    /** 후속 무효 당일 시작(분). NULL=전산설정 전역 */
    @Column(name = "pf_void_start_min")
    private Integer pfVoidStartMin;

    @Column(name = "pf_void_end_min")
    private Integer pfVoidEndMin;

    /** 후속 환불(정산 전) 일수. NULL=전역 */
    @Column(name = "pf_refund_after_days")
    private Integer pfRefundAfterDays;

    /** 후속 강제환불(정산 후) 일수. NULL=전역 */
    @Column(name = "pf_force_after_days")
    private Integer pfForceAfterDays;

    @Column(name = "pf_refund_window_start_min")
    private Integer pfRefundWindowStartMin;

    /** 후속조치 기준 Zone. NULL/빈값이면 본사 시간 선택 국가 */
    @Column(name = "pf_follow_ref_zone", length = 64)
    private String pfFollowRefZone;

    /** PG별 MID / Merchant Code */
    @Column(name = "merchant_mid", length = 100)
    private String merchantMid;

    @Column(name = "api_key", length = 512)
    private String apiKey;

    /** CheckSum·서명용 시크릿 (예 ChillPay MD5 Key). 가맹점 연동 IV와 별개 */
    @Column(name = "md5_secret_key", length = 255)
    private String md5SecretKey;

    @Column(name = "route_no")
    private Integer routeNo;

    @Column(name = "sandbox_yn", length = 1)
    private String sandboxYn = "Y";

    /** PG별 추가 파라미터 JSON */
    @Column(name = "credentials_extra_json", columnDefinition = "TEXT")
    private String credentialsExtraJson;

    /**
     * PG↔ICOPAY 통합정산 예정일 규칙: {@code OFF}(미사용), {@code T}(T+N 영업일·결제와 동일 시각), {@code D}(D+N 달력일·일괄 시각).
     */
    @Column(name = "ext_settle_mode", nullable = false, length = 8)
    private String extSettleMode = "OFF";

    /** N (1~10). {@code OFF}이면 무시 */
    @Column(name = "ext_settle_lag")
    private Integer extSettleLag;

    /** {@code D} 모드: 정산일 당일의 정산 시각. {@code T} 모드에서는 무시 */
    @Column(name = "ext_settle_batch_time")
    private LocalTime extSettleBatchTime;

    /** 거래명세서 — 카드매입사(Acquirer) */
    @Column(name = "acquirer_use_yn", length = 1)
    private String acquirerUseYn;

    @Column(name = "acquirer_nm", length = 200)
    private String acquirerNm;

    @Column(name = "acquirer_tel", length = 50)
    private String acquirerTel;

    @Column(name = "acquirer_email", length = 255)
    private String acquirerEmail;

    /** 거래명세서 — 결제중계사(Payment Switcher) */
    @Column(name = "payment_switcher_use_yn", length = 1)
    private String paymentSwitcherUseYn;

    @Column(name = "payment_switcher_nm", length = 200)
    private String paymentSwitcherNm;

    @Column(name = "payment_switcher_tel", length = 50)
    private String paymentSwitcherTel;

    @Column(name = "payment_switcher_email", length = 255)
    private String paymentSwitcherEmail;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        normalizeIntegrationFlags();
    }

    @PreUpdate
    protected void onUpdate() {
        normalizeIntegrationFlags();
    }

    private void normalizeIntegrationFlags() {
        if (integNotiYn == null || integNotiYn.isBlank()) {
            integNotiYn = "N";
        }
        if (integUrlPayYn == null || integUrlPayYn.isBlank()) {
            integUrlPayYn = "N";
        }
        if (integWebChatbotYn == null || integWebChatbotYn.isBlank()) {
            integWebChatbotYn = "N";
        }
        if (integApiYn == null || integApiYn.isBlank()) {
            integApiYn = "N";
        }
        if (integApiSubscriptionYn == null || integApiSubscriptionYn.isBlank()) {
            integApiSubscriptionYn = "N";
        }
        if (integUrlPayRepayYn == null || integUrlPayRepayYn.isBlank()) {
            integUrlPayRepayYn = "N";
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPgCd() { return pgCd; }
    public void setPgCd(String pgCd) { this.pgCd = pgCd; }
    public String getPgNm() { return pgNm; }
    public void setPgNm(String pgNm) { this.pgNm = pgNm; }
    public Long getCostPolicyId() { return costPolicyId; }
    public void setCostPolicyId(Long costPolicyId) { this.costPolicyId = costPolicyId; }
    public String getApiEndpoint() { return apiEndpoint; }
    public void setApiEndpoint(String apiEndpoint) { this.apiEndpoint = apiEndpoint; }
    public String getEndpointNoti() { return endpointNoti; }
    public void setEndpointNoti(String endpointNoti) { this.endpointNoti = endpointNoti; }
    public String getEndpointUrlPay() { return endpointUrlPay; }
    public void setEndpointUrlPay(String endpointUrlPay) { this.endpointUrlPay = endpointUrlPay; }
    public String getEndpointApi() { return endpointApi; }
    public void setEndpointApi(String endpointApi) { this.endpointApi = endpointApi; }
    public String getIntegNotiYn() { return integNotiYn; }
    public void setIntegNotiYn(String integNotiYn) { this.integNotiYn = integNotiYn; }
    public String getIntegUrlPayYn() { return integUrlPayYn; }
    public void setIntegUrlPayYn(String integUrlPayYn) { this.integUrlPayYn = integUrlPayYn; }
    public String getIntegWebChatbotYn() { return integWebChatbotYn; }
    public void setIntegWebChatbotYn(String integWebChatbotYn) { this.integWebChatbotYn = integWebChatbotYn; }
    public String getIntegApiYn() { return integApiYn; }
    public void setIntegApiYn(String integApiYn) { this.integApiYn = integApiYn; }
    public String getIntegApiSubscriptionYn() { return integApiSubscriptionYn; }
    public void setIntegApiSubscriptionYn(String integApiSubscriptionYn) { this.integApiSubscriptionYn = integApiSubscriptionYn; }
    public String getEndpointApiSubscription() { return endpointApiSubscription; }
    public void setEndpointApiSubscription(String endpointApiSubscription) { this.endpointApiSubscription = endpointApiSubscription; }
    public String getIntegUrlPayRepayYn() { return integUrlPayRepayYn; }
    public void setIntegUrlPayRepayYn(String integUrlPayRepayYn) { this.integUrlPayRepayYn = integUrlPayRepayYn; }
    public String getEndpointUrlPayRepay() { return endpointUrlPayRepay; }
    public void setEndpointUrlPayRepay(String endpointUrlPayRepay) { this.endpointUrlPayRepay = endpointUrlPayRepay; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
    public String getOperationalYn() { return operationalYn; }
    public void setOperationalYn(String operationalYn) { this.operationalYn = operationalYn; }
    public String getPayFollowAutoVoidYn() { return payFollowAutoVoidYn; }
    public void setPayFollowAutoVoidYn(String payFollowAutoVoidYn) { this.payFollowAutoVoidYn = payFollowAutoVoidYn; }
    public String getPayFollowEmailVoidYn() { return payFollowEmailVoidYn; }
    public void setPayFollowEmailVoidYn(String payFollowEmailVoidYn) { this.payFollowEmailVoidYn = payFollowEmailVoidYn; }
    public String getPayFollowManualVoidYn() { return payFollowManualVoidYn; }
    public void setPayFollowManualVoidYn(String payFollowManualVoidYn) { this.payFollowManualVoidYn = payFollowManualVoidYn; }
    public String getPayFollowAutoRefundYn() { return payFollowAutoRefundYn; }
    public void setPayFollowAutoRefundYn(String payFollowAutoRefundYn) { this.payFollowAutoRefundYn = payFollowAutoRefundYn; }
    public String getPayFollowManualRefundYn() { return payFollowManualRefundYn; }
    public void setPayFollowManualRefundYn(String payFollowManualRefundYn) { this.payFollowManualRefundYn = payFollowManualRefundYn; }
    public String getPayFollowForceRefundYn() { return payFollowForceRefundYn; }
    public void setPayFollowForceRefundYn(String payFollowForceRefundYn) { this.payFollowForceRefundYn = payFollowForceRefundYn; }
    public String getPayFollowSameDayRefundYn() { return payFollowSameDayRefundYn; }
    public void setPayFollowSameDayRefundYn(String payFollowSameDayRefundYn) { this.payFollowSameDayRefundYn = payFollowSameDayRefundYn; }
    public Integer getPfVoidStartMin() { return pfVoidStartMin; }
    public void setPfVoidStartMin(Integer pfVoidStartMin) { this.pfVoidStartMin = pfVoidStartMin; }
    public Integer getPfVoidEndMin() { return pfVoidEndMin; }
    public void setPfVoidEndMin(Integer pfVoidEndMin) { this.pfVoidEndMin = pfVoidEndMin; }
    public Integer getPfRefundAfterDays() { return pfRefundAfterDays; }
    public void setPfRefundAfterDays(Integer pfRefundAfterDays) { this.pfRefundAfterDays = pfRefundAfterDays; }
    public Integer getPfForceAfterDays() { return pfForceAfterDays; }
    public void setPfForceAfterDays(Integer pfForceAfterDays) { this.pfForceAfterDays = pfForceAfterDays; }
    public Integer getPfRefundWindowStartMin() { return pfRefundWindowStartMin; }
    public void setPfRefundWindowStartMin(Integer pfRefundWindowStartMin) { this.pfRefundWindowStartMin = pfRefundWindowStartMin; }
    public String getPfFollowRefZone() { return pfFollowRefZone; }
    public void setPfFollowRefZone(String pfFollowRefZone) { this.pfFollowRefZone = pfFollowRefZone; }
    public String getMerchantMid() { return merchantMid; }
    public void setMerchantMid(String merchantMid) { this.merchantMid = merchantMid; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getMd5SecretKey() { return md5SecretKey; }
    public void setMd5SecretKey(String md5SecretKey) { this.md5SecretKey = md5SecretKey; }
    public Integer getRouteNo() { return routeNo; }
    public void setRouteNo(Integer routeNo) { this.routeNo = routeNo; }
    public String getSandboxYn() { return sandboxYn; }
    public void setSandboxYn(String sandboxYn) { this.sandboxYn = sandboxYn; }
    public String getCredentialsExtraJson() { return credentialsExtraJson; }
    public void setCredentialsExtraJson(String credentialsExtraJson) { this.credentialsExtraJson = credentialsExtraJson; }
    public String getExtSettleMode() { return extSettleMode; }
    public void setExtSettleMode(String extSettleMode) { this.extSettleMode = extSettleMode; }
    public Integer getExtSettleLag() { return extSettleLag; }
    public void setExtSettleLag(Integer extSettleLag) { this.extSettleLag = extSettleLag; }
    public LocalTime getExtSettleBatchTime() { return extSettleBatchTime; }
    public void setExtSettleBatchTime(LocalTime extSettleBatchTime) { this.extSettleBatchTime = extSettleBatchTime; }
    public String getAcquirerUseYn() { return acquirerUseYn; }
    public void setAcquirerUseYn(String acquirerUseYn) { this.acquirerUseYn = acquirerUseYn; }
    public String getAcquirerNm() { return acquirerNm; }
    public void setAcquirerNm(String acquirerNm) { this.acquirerNm = acquirerNm; }
    public String getAcquirerTel() { return acquirerTel; }
    public void setAcquirerTel(String acquirerTel) { this.acquirerTel = acquirerTel; }
    public String getAcquirerEmail() { return acquirerEmail; }
    public void setAcquirerEmail(String acquirerEmail) { this.acquirerEmail = acquirerEmail; }
    public String getPaymentSwitcherUseYn() { return paymentSwitcherUseYn; }
    public void setPaymentSwitcherUseYn(String paymentSwitcherUseYn) { this.paymentSwitcherUseYn = paymentSwitcherUseYn; }
    public String getPaymentSwitcherNm() { return paymentSwitcherNm; }
    public void setPaymentSwitcherNm(String paymentSwitcherNm) { this.paymentSwitcherNm = paymentSwitcherNm; }
    public String getPaymentSwitcherTel() { return paymentSwitcherTel; }
    public void setPaymentSwitcherTel(String paymentSwitcherTel) { this.paymentSwitcherTel = paymentSwitcherTel; }
    public String getPaymentSwitcherEmail() { return paymentSwitcherEmail; }
    public void setPaymentSwitcherEmail(String paymentSwitcherEmail) { this.paymentSwitcherEmail = paymentSwitcherEmail; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
