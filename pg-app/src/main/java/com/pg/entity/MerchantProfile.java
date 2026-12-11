package com.pg.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 가맹점/영업조직 상세 정보 (업체관리 등록 화면의 상세 필드 보관)
 */
@Entity
@Table(name = "tb_merchant_profile")
public class MerchantProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** OrgUnit.id (총본사/지사/대리점/가맹점 공통) */
    @Column(name = "org_unit_id", nullable = false)
    private Long orgUnitId;

    @Column(name = "comp_div", length = 20)
    private String compDiv;

    @Column(name = "tel", length = 50)
    private String compTel;

    @Column(name = "zip_code", length = 32)
    private String zipCode;

    @Column(name = "addr", length = 255)
    private String addr;

    @Column(name = "addr_detail", length = 255)
    private String addrDetail;

    @Column(name = "addr_etc", length = 255)
    private String addrEtc;

    @Column(name = "ceo_nm", length = 100)
    private String ceoNm;

    @Column(name = "ceo_mobile", length = 50)
    private String ceoMobile;

    @Column(name = "use_yn", length = 1)
    /** Y=사용, N=미사용(로그인 가능·서비스 중단), S=영구정지(로그인 불가) */
    private String useYn;

    /**
     * 상위 조직(총판·본사 등) 미사용/정지에 따라 함께 미사용 처리된 하위 조직 표시.
     * Y=상위연쇄로 미사용됨(상위가 다시 사용되면 자동 복원 대상).
     * N=직접(개별) 설정 — 상위 복원과 무관하게 현재 상태 유지.
     */
    @Column(name = "parent_cascade_disabled_yn", length = 1, nullable = false)
    private String parentCascadeDisabledYn = "N";

    @Column(name = "login_id", length = 50)
    private String loginId;

    @Column(name = "reg_no", length = 50)
    private String regNo;

    /** 업태 (사업자등록증) */
    @Column(name = "biz_type", length = 100)
    private String bizType;

    /** 종목 (사업자등록증) */
    @Column(name = "industry", length = 100)
    private String industry;

    /**
     * 거래명세서 「결제대행사」에 표시하는 상호명.
     * 본사(REGIONAL)·총판(MASTER_DIST)만 사용. 업체명({@code OrgUnit.name})은 그룹명으로 분리.
     */
    @Column(name = "trade_nm", length = 200)
    private String tradeNm;

    /** 사업자형태 (가맹점 전용) */
    @Column(name = "biz_nature", length = 100)
    private String bizNature;

    /** 취급물품 (가맹점 전용) */
    @Column(name = "product", length = 100)
    private String product;

    /** 대표사이트 (가맹점 전용) */
    @Column(name = "homepage", length = 255)
    private String homepage;

    /** 사이트 주소 */
    @Column(name = "site_url", length = 255)
    private String siteUrl;

    /** 사이트개요 */
    @Column(name = "site_summary", length = 500)
    private String siteSummary;

    /** 정산담당자명 (가맹점 전용) */
    @Column(name = "settle_name", length = 100)
    private String settleName;

    /** 정산담당자연락처 (가맹점 전용) */
    @Column(name = "settle_tel_no", length = 50)
    private String settleTelNo;

    /** 정산형태 (총판/지사/대리점): M=가맹점별정산, G=총판정산 */
    @Column(name = "settle_type", length = 5)
    private String settleType;

    /** 요율 (총판/지사/대리점) */
    @Column(name = "commission_rate", precision = 10, scale = 4)
    private java.math.BigDecimal commissionRate;

    /** 사용한도 (총판/지사/대리점) */
    @Column(name = "limit_amt", precision = 18, scale = 0)
    private java.math.BigDecimal limitAmt;

    @Column(name = "fax", length = 50)
    private String fax;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "pwd", length = 200)
    private String pwd;

    @Column(name = "bank_cd", length = 100)
    private String bankCd;

    @Column(name = "transfer_fee", length = 50)
    private String transferFee;

    @Column(name = "crypto_transfer_fee", length = 50)
    private String cryptoTransferFee;

    @Column(name = "account_no", length = 50)
    private String accountNo;

    @Column(name = "account_holder", length = 100)
    private String accountHolder;

    @Column(name = "country_cd", length = 64)
    private String countryCd;

    /** 주소 국가 (기본정보) JP/KR/TH 또는 기타 시 국가명 */
    @Column(name = "addr_country_cd", length = 64)
    private String addrCountryCd;

    @Column(name = "swift", length = 50)
    private String swift;

    @Column(name = "branch_name", length = 100)
    private String branchName;

    @Column(name = "branch_addr", length = 255)
    private String branchAddr;

    @Column(name = "contact_tel", length = 50)
    private String contactTel;

    @Column(name = "wallet_address", length = 255)
    private String walletAddress;

    @Column(name = "network_name", length = 50)
    private String networkName;

    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 가맹점 운영기록 — 총본사·본사·총판만 열람·저장.
     * 변경 시 업체변경이력(tb_org_unit_change_log)에 작성자(로그인ID)와 함께 기록.
     */
    @Column(name = "operation_record", columnDefinition = "TEXT")
    private String operationRecord;

    /** 수수료 설정 권한 (총본사가 본사/총판에 부여) Y/N */
    @Column(name = "commission_config_allowed", length = 1)
    private String commissionConfigAllowed = "N";

    /** 웹결제 사용여부 (가맹점) - 미사용 시 WEB 결제 시스템 중지 */
    @Column(name = "web_payment_use_yn", length = 1)
    private String webPaymentUseYn = "Y";

    /**
     * 웹용 QR(공개 URL /checkout) — {@link com.pg.urlpay.WebPaymentQrModeUtil}.
     * AUTO(기본)|ACTIVE|DISABLED
     */
    @Column(name = "web_payment_qr_mode", nullable = false, length = 16)
    private String webPaymentQrMode = "AUTO";

    /** 웹용 QR 열기 상단 이름 — FOLLOW_HQ|ACTIVE|DISABLED */
    @Column(name = "web_pay_qr_title_mode", nullable = false, length = 16)
    private String webPayQrTitleMode = "FOLLOW_HQ";

    @Column(name = "web_pay_qr_title_text", length = 120)
    private String webPayQrTitleText;

    /** 웹용 QR 열기 하단 문구 — FOLLOW_HQ|ACTIVE|DISABLED */
    @Column(name = "web_pay_qr_footer_mode", nullable = false, length = 16)
    private String webPayQrFooterMode = "FOLLOW_HQ";

    @Column(name = "web_pay_qr_footer_text", length = 120)
    private String webPayQrFooterText;

    /**
     * 웹결제(URL·JPAY) 결제창 상단 로고 — {@link com.pg.urlpay.WebPaymentHeaderLogoModeUtil}.
     */
    @Column(name = "web_payment_header_logo_mode", nullable = false, length = 16)
    private String webPaymentHeaderLogoMode = "FOLLOW_HQ";

    /** 웹결제 상단 로고 URL — mode=ACTIVE 일 때 가맹 업로드 */
    @Column(name = "web_payment_header_logo_url", length = 500)
    private String webPaymentHeaderLogoUrl;

    /** 웹결제 HTML 로고 모드 상단 표시명 — mode=HTML 일 때 결제창 상단 문구(최대 20자) */
    @Column(name = "web_payment_header_html_title", length = 80)
    private String webPaymentHeaderHtmlTitle;

    /**
     * API/embed({@code entry=merchant_api}) 결제창 상단 로고 —
     * {@link com.pg.urlpay.WebPaymentHeaderLogoModeUtil}. 기본 {@code DISABLED}.
     * {@code FOLLOW_HQ} 이면 웹결제 로고설정을 따름.
     */
    @Column(name = "api_payment_header_logo_mode", nullable = false, length = 16)
    private String apiPaymentHeaderLogoMode = "DISABLED";

    /** API 결제창 상단 로고 URL — mode=ACTIVE 일 때 가맹 업로드 */
    @Column(name = "api_payment_header_logo_url", length = 500)
    private String apiPaymentHeaderLogoUrl;

    /** API HTML 로고 모드 표시명 */
    @Column(name = "api_payment_header_html_title", length = 80)
    private String apiPaymentHeaderHtmlTitle;

    /**
     * 크립토 결제·수단선택 상단 로고.
     * FOLLOW_HQ|FOLLOW_WEB|DEFAULT|HTML|ACTIVE|DISABLED
     */
    @Column(name = "crypto_payment_header_logo_mode", nullable = false, length = 16)
    private String cryptoPaymentHeaderLogoMode = "FOLLOW_HQ";

    @Column(name = "crypto_payment_header_logo_url", length = 500)
    private String cryptoPaymentHeaderLogoUrl;

    @Column(name = "crypto_payment_header_html_title", length = 80)
    private String cryptoPaymentHeaderHtmlTitle;

    /** 크립토 결제창 로고 아래 안내 — FOLLOW_HQ|ACTIVE|DISABLED */
    @Column(name = "crypto_payment_header_subtitle_mode", nullable = false, length = 16)
    private String cryptoPaymentHeaderSubtitleMode = "FOLLOW_HQ";

    @Column(name = "crypto_payment_header_subtitle_text", length = 200)
    private String cryptoPaymentHeaderSubtitleText;

    @Column(name = "crypto_payment_header_subtitle_text_i18n", columnDefinition = "TEXT")
    private String cryptoPaymentHeaderSubtitleTextI18n;

    /** QR 결제 사용 — FOLLOW_HQ|Y|N (실효는 본사기본 또는 Y + 운영 WEB QR 바인딩) */
    @Column(name = "qr_payment_use_yn", nullable = false, length = 16)
    private String qrPaymentUseYn = "FOLLOW_HQ";

    /** QR 결제창 로고 아래 안내 — FOLLOW_HQ|ACTIVE|DISABLED */
    @Column(name = "qr_payment_header_subtitle_mode", nullable = false, length = 16)
    private String qrPaymentHeaderSubtitleMode = "FOLLOW_HQ";

    @Column(name = "qr_payment_header_subtitle_text", length = 500)
    private String qrPaymentHeaderSubtitleText;

    @Column(name = "qr_payment_header_subtitle_text_i18n", columnDefinition = "TEXT")
    private String qrPaymentHeaderSubtitleTextI18n;

    /** QR 상단 로고 FOLLOW_HQ|FOLLOW_WEB|DEFAULT|HTML|ACTIVE|DISABLED */
    @Column(name = "qr_payment_header_logo_mode", nullable = false, length = 16)
    private String qrPaymentHeaderLogoMode = "FOLLOW_HQ";

    @Column(name = "qr_payment_header_logo_url", length = 500)
    private String qrPaymentHeaderLogoUrl;

    @Column(name = "qr_payment_header_html_title", length = 80)
    private String qrPaymentHeaderHtmlTitle;

    /** 로고 아래 브랜드제목(PayPay QR) FOLLOW_HQ|ACTIVE|DISABLED */
    @Column(name = "qr_payment_brand_title_mode", nullable = false, length = 16)
    private String qrPaymentBrandTitleMode = "FOLLOW_HQ";

    @Column(name = "qr_payment_brand_title_text", length = 120)
    private String qrPaymentBrandTitleText;

    @Column(name = "qr_payment_brand_title_text_i18n", columnDefinition = "TEXT")
    private String qrPaymentBrandTitleTextI18n;

    /** QR 하단 푸터 FOLLOW_HQ|ACTIVE|DISABLED */
    @Column(name = "qr_payment_footer_mode", nullable = false, length = 16)
    private String qrPaymentFooterMode = "FOLLOW_HQ";

    @Column(name = "qr_payment_footer_text", length = 500)
    private String qrPaymentFooterText;

    @Column(name = "qr_payment_footer_text_i18n", columnDefinition = "TEXT")
    private String qrPaymentFooterTextI18n;

    /** 통합결제(수단선택) 로고 아래 안내 — FOLLOW_HQ|DEFAULT|ACTIVE|DISABLED */
    @Column(name = "unified_payment_header_subtitle_mode", nullable = false, length = 16)
    private String unifiedPaymentHeaderSubtitleMode = "FOLLOW_HQ";

    @Column(name = "unified_payment_header_subtitle_text", length = 200)
    private String unifiedPaymentHeaderSubtitleText;

    @Column(name = "unified_payment_header_subtitle_text_i18n", columnDefinition = "TEXT")
    private String unifiedPaymentHeaderSubtitleTextI18n;

    /** 통합결제 노란 주의(푸터메시지) — FOLLOW_HQ|ACTIVE|DISABLED */
    @Column(name = "unified_payment_notice_mode", nullable = false, length = 16)
    private String unifiedPaymentNoticeMode = "FOLLOW_HQ";

    @Column(name = "unified_payment_notice_text", length = 1000)
    private String unifiedPaymentNoticeText;

    @Column(name = "unified_payment_notice_text_i18n", columnDefinition = "TEXT")
    private String unifiedPaymentNoticeTextI18n;

    /** 통합결제 추가푸터 — FOLLOW_HQ|ACTIVE|DISABLED */
    @Column(name = "unified_payment_extra_footer_mode", nullable = false, length = 16)
    private String unifiedPaymentExtraFooterMode = "FOLLOW_HQ";

    @Column(name = "unified_payment_extra_footer_text", length = 1000)
    private String unifiedPaymentExtraFooterText;

    @Column(name = "unified_payment_extra_footer_text_i18n", columnDefinition = "TEXT")
    private String unifiedPaymentExtraFooterTextI18n;

    /** 통합결제 로고 — FOLLOW_WEB|FOLLOW_HQ|DEFAULT|HTML|ACTIVE|DISABLED */
    @Column(name = "unified_pay_logo_mode", nullable = false, length = 16)
    private String unifiedPayLogoMode = "FOLLOW_WEB";

    @Column(name = "unified_pay_logo_url", length = 500)
    private String unifiedPayLogoUrl;

    @Column(name = "unified_pay_html_title", length = 80)
    private String unifiedPayHtmlTitle;

    @Column(name = "unified_pay_show_wallet_logo_yn", nullable = false, length = 16)
    private String unifiedPayShowWalletLogoYn = "Y";

    @Column(name = "unified_pay_show_amount_yn", nullable = false, length = 16)
    private String unifiedPayShowAmountYn = "Y";

    @Column(name = "unified_pay_show_order_no_yn", nullable = false, length = 16)
    private String unifiedPayShowOrderNoYn = "FOLLOW_WEB";

    @Column(name = "unified_pay_show_product_yn", nullable = false, length = 16)
    private String unifiedPayShowProductYn = "FOLLOW_WEB";

    @Column(name = "unified_pay_show_name_yn", nullable = false, length = 16)
    private String unifiedPayShowNameYn = "FOLLOW_WEB";

    @Column(name = "unified_pay_show_email_yn", nullable = false, length = 16)
    private String unifiedPayShowEmailYn = "FOLLOW_WEB";

    @Column(name = "unified_pay_show_phone_yn", nullable = false, length = 16)
    private String unifiedPayShowPhoneYn = "FOLLOW_WEB";

    @Column(name = "unified_pay_show_country_yn", nullable = false, length = 16)
    private String unifiedPayShowCountryYn = "FOLLOW_WEB";

    @Column(name = "unified_pay_show_shipping_yn", nullable = false, length = 16)
    private String unifiedPayShowShippingYn = "FOLLOW_WEB";

    /**
     * 웹결제 결제창 로고 아래 경고/안내 문구 — {@link com.pg.urlpay.CheckoutHeaderSubtitleModeUtil}.
     */
    @Column(name = "web_payment_header_subtitle_mode", nullable = false, length = 16)
    private String webPaymentHeaderSubtitleMode = "FOLLOW_HQ";

    /** 웹결제 상단 경고문구 — mode=ACTIVE 일 때 가맹 입력 */
    @Column(name = "web_payment_header_subtitle_text", length = 200)
    private String webPaymentHeaderSubtitleText;

    /** 경고메세지 직접입력 다국어 JSON — 저장 시 1회 번역, 표시 시 재번역 금지 */
    @Column(name = "web_payment_header_subtitle_text_i18n", columnDefinition = "TEXT")
    private String webPaymentHeaderSubtitleTextI18n;

    /**
     * 웹결제 카드입력 — ACTIVE=기존 입력 / DISABLED=인라인 카드란이 있을 때 금액·카드번호·유효·CVV·성·이름 숨김.
     * RE 확인창(인라인 카드란 없음)은 금액·성명(리다이렉트용)·결제하기를 유지.
     */
    @Column(name = "url_pay_card_input_mode", nullable = false, length = 16)
    private String urlPayCardInputMode = "ACTIVE";

    /** 카드입력 비활성 시 안내 원문(KO) */
    @Column(name = "url_pay_card_input_disabled_text", length = 500)
    private String urlPayCardInputDisabledText;

    /** 카드입력 비활성 안내 다국어 JSON — 저장 시 1회 번역, 표시 시 재번역 금지 */
    @Column(name = "url_pay_card_input_disabled_text_i18n", columnDefinition = "TEXT")
    private String urlPayCardInputDisabledTextI18n;

    /** 결제창이동 — {@link com.pg.urlpay.UrlPayCheckoutMoveModeUtil} */
    @Column(name = "url_pay_checkout_move_mode", nullable = false, length = 16)
    private String urlPayCheckoutMoveMode = "DISABLED";

    @Column(name = "url_pay_checkout_move_target_type", nullable = false, length = 16)
    private String urlPayCheckoutMoveTargetType = "COMP_CODE";

    @Column(name = "url_pay_checkout_move_target", length = 500)
    private String urlPayCheckoutMoveTarget;

    @Column(name = "url_pay_checkout_move_message", length = 2000)
    private String urlPayCheckoutMoveMessage;

    @Column(name = "url_pay_checkout_move_message_i18n", columnDefinition = "TEXT")
    private String urlPayCheckoutMoveMessageI18n;

    /**
     * 공개 URL 결제 방식 — {@link com.pg.urlpay.UrlPayCheckoutModeUtil}.
     * STANDARD=일반 URL, REPAY=저장 카드 재결제 URL.
     */
    @Column(name = "url_pay_checkout_mode", nullable = false, length = 16)
    private String urlPayCheckoutMode = "STANDARD";

    /** URL 결제창 상품명 — FOLLOW_HQ | Y | N */
    @Column(name = "url_pay_product_name_use_yn", nullable = false, length = 16)
    private String urlPayProductNameUseYn = "FOLLOW_HQ";

    /** URL 결제창 가맹점명 — FOLLOW_HQ | Y | N */
    @Column(name = "url_pay_company_name_show_yn", nullable = false, length = 16)
    private String urlPayCompanyNameShowYn = "FOLLOW_HQ";

    /** URL 결제창 다국어 메뉴 — FOLLOW_HQ | Y | N */
    @Column(name = "url_pay_lang_menu_use_yn", nullable = false, length = 16)
    private String urlPayLangMenuUseYn = "FOLLOW_HQ";

    /** 결제창 연락처 자동기억 — FOLLOW_HQ | Y | N */
    @Column(name = "checkout_contact_remember_mode", nullable = false, length = 16)
    private String checkoutContactRememberMode = "FOLLOW_HQ";

    /** URL 결제창 배송주소 — FOLLOW_HQ | Y | N */
    @Column(name = "url_pay_shipping_address_use_yn", nullable = false, length = 16)
    private String urlPayShippingAddressUseYn = "FOLLOW_HQ";

    /** 결제창 이메일 입력 — FOLLOW_HQ | Y | N (전 PG 공통) */
    @Column(name = "url_pay_buyer_email_use_yn", nullable = false, length = 16)
    private String urlPayBuyerEmailUseYn = "FOLLOW_HQ";

    /** 결제창 국가코드 입력 — FOLLOW_HQ | Y | N (전 PG 공통) */
    @Column(name = "url_pay_buyer_country_use_yn", nullable = false, length = 16)
    private String urlPayBuyerCountryUseYn = "FOLLOW_HQ";

    /** 결제창 전화번호 입력 — FOLLOW_HQ | Y | N (전 PG 공통) */
    @Column(name = "url_pay_buyer_phone_use_yn", nullable = false, length = 16)
    private String urlPayBuyerPhoneUseYn = "FOLLOW_HQ";

    /** 결제창 성명(리다이렉트·URL) — FOLLOW_HQ | Y | N (프리셋 잠금 제외·개별 제어). */
    @Column(name = "url_pay_buyer_name_use_yn", nullable = false, length = 16)
    private String urlPayBuyerNameUseYn = "FOLLOW_HQ";

    /** 가맹 API 결제창 성명 — FOLLOW_HQ | Y | N (URL 성명과 분리). */
    @Column(name = "api_buyer_name_use_yn", nullable = false, length = 16)
    private String apiBuyerNameUseYn = "FOLLOW_HQ";

    /** 결제창 주문번호 행 노출 — FOLLOW_HQ | Y | N. 백단 orderNo 생성·저장은 유지. */
    @Column(name = "url_pay_order_no_show_yn", nullable = false, length = 16)
    private String urlPayOrderNoShowYn = "FOLLOW_HQ";

    /** PG 이메일증명 — FOLLOW_HQ|Y|N (Y=실제 구매자 이메일 전송, N=noreply 치환) */
    @Column(name = "pg_buyer_email_attest_yn", nullable = false, length = 16)
    private String pgBuyerEmailAttestYn = "FOLLOW_HQ";

    /** 서버통보(웹훅) HMAC 서명 — FOLLOW_HQ|Y|N (가맹 명시값이 본사보다 우선) */
    @Column(name = "outbound_webhook_sign_yn", nullable = false, length = 16)
    private String outboundWebhookSignYn = "FOLLOW_HQ";

    /** 서버통보 HMAC 공유 시크릿 — {@code X-Icopay-Signature} */
    @Column(name = "outbound_webhook_sign_secret", length = 128)
    private String outboundWebhookSignSecret;

    /**
     * 결제창 구매자 입력 필드 프리셋 FK.
     * NULL = 프리셋 비활성(가맹이 이메일·국가·전화·배송을 개별 활성/비활성).
     * 값이 있으면 해당 프리셋(기본형·N형)을 따르며 개별 설정은 무시.
     */
    @Column(name = "url_pay_checkout_field_preset_id")
    private Long urlPayCheckoutFieldPresetId;

    /** URL 공개 결제창 입력방식 — {@link com.pg.urlpay.UrlPayInputModeUtil} */
    @Column(name = "url_pay_input_mode", nullable = false, length = 16)
    private String urlPayInputMode = "GENERAL";

    /** JPAY URL 결제창 카드 유효기간 입력 — {@link com.pg.urlpay.UrlPayCardExpiryModeUtil} */
    @Column(name = "url_pay_card_expiry_mode", nullable = false, length = 16)
    private String urlPayCardExpiryMode = "FOLLOW_HQ";

    /** 일반결제 카드 인증 — {@link com.pg.urlpay.CardAuthModeUtil} FOLLOW_HQ|THREE_DS|NONE3D (가맹 우선) */
    @Column(name = "card_auth_mode", nullable = false, length = 16)
    private String cardAuthMode = "FOLLOW_HQ";

    /**
     * API URL 인라인 중계 결제 방식 — {@link com.pg.urlpay.UrlPayCheckoutModeUtil}.
     */
    @Column(name = "api_url_pay_checkout_mode", nullable = false, length = 16)
    private String apiUrlPayCheckoutMode = "STANDARD";

    /** JPAY 가맹 API 구독(정기) 인라인 사용 — 본사 jpaySubscriptionEnabledYn 과 함께 */
    @Column(name = "api_jpay_subscription_use_yn", nullable = false, length = 1)
    private String apiJpaySubscriptionUseYn = "N";

    /** 가맹 API 인라인(embed) 연동 — 본사 apiBrokerInlineEnabledYn·urlPayInlineEnabledYn 과 함께 */
    @Column(name = "api_broker_inline_use_yn", nullable = false, length = 1)
    private String apiBrokerInlineUseYn = "Y";

    /** 가맹 API 리다이렉트 연동 — 본사 apiBrokerRedirectEnabledYn·urlPayRedirectEnabledYn 과 함께 */
    @Column(name = "api_broker_redirect_use_yn", nullable = false, length = 1)
    private String apiBrokerRedirectUseYn = "Y";

    /**
     * 간편결제(QR URL) — REDIRECT 확장. prepare → 확인·QR 페이지.
     * 본사 {@code apiBrokerSimpleQrEnabledYn} × 리다이렉트 채널과 교집합.
     */
    @Column(name = "simple_qr_checkout_use_yn", nullable = false, length = 1)
    private String simpleQrCheckoutUseYn = "N";

    /** 간편결제 확인·QR 페이지 — 주문번호 노출 */
    @Column(name = "simple_qr_show_order_no_yn", nullable = false, length = 1)
    private String simpleQrShowOrderNoYn = "Y";

    /** 간편결제 확인·QR 페이지 — 상품명 노출 */
    @Column(name = "simple_qr_show_product_yn", nullable = false, length = 1)
    private String simpleQrShowProductYn = "Y";

    /** 간편결제 확인·QR 페이지 — 성명 노출 */
    @Column(name = "simple_qr_show_name_yn", nullable = false, length = 1)
    private String simpleQrShowNameYn = "Y";

    /** 간편결제 확인·QR 페이지 — 이메일 노출 */
    @Column(name = "simple_qr_show_email_yn", nullable = false, length = 1)
    private String simpleQrShowEmailYn = "Y";

    /** 간편결제 확인·QR 페이지 — 전화번호 노출 */
    @Column(name = "simple_qr_show_phone_yn", nullable = false, length = 1)
    private String simpleQrShowPhoneYn = "Y";

    /** 간편결제(/pay-simple) 로고 — {@link com.pg.urlpay.SimplePayBrandModeUtil} */
    @Column(name = "simple_pay_logo_mode", nullable = false, length = 20)
    private String simplePayLogoMode = "FOLLOW_HQ";

    @Column(name = "simple_pay_logo_url", length = 500)
    private String simplePayLogoUrl;

    @Column(name = "simple_pay_html_title", length = 80)
    private String simplePayHtmlTitle;

    /** 간편결제 부제(간편결제 문구) */
    @Column(name = "simple_pay_brand_sub_mode", nullable = false, length = 20)
    private String simplePayBrandSubMode = "FOLLOW_HQ";

    @Column(name = "simple_pay_brand_sub_text", length = 200)
    private String simplePayBrandSubText;

    @Column(name = "simple_pay_brand_sub_text_i18n", columnDefinition = "TEXT")
    private String simplePayBrandSubTextI18n;

    /** 간편결제 QR URL(/pay-simple) 상단 안내 — RE 확인창과 분리 */
    @Column(name = "simple_pay_checkout_lead_mode", nullable = false, length = 16)
    private String simplePayCheckoutLeadMode = "FOLLOW_HQ";

    @Column(name = "simple_pay_checkout_lead_text", length = 500)
    private String simplePayCheckoutLeadText;

    @Column(name = "simple_pay_checkout_lead_text_i18n", columnDefinition = "TEXT")
    private String simplePayCheckoutLeadTextI18n;

    @Column(name = "simple_pay_checkout_hint_mode", nullable = false, length = 16)
    private String simplePayCheckoutHintMode = "FOLLOW_HQ";

    @Column(name = "simple_pay_checkout_hint_text", length = 500)
    private String simplePayCheckoutHintText;

    @Column(name = "simple_pay_checkout_hint_text_i18n", columnDefinition = "TEXT")
    private String simplePayCheckoutHintTextI18n;

    @Column(name = "simple_pay_checkout_auto_mode", nullable = false, length = 16)
    private String simplePayCheckoutAutoMode = "FOLLOW_HQ";

    @Column(name = "simple_pay_checkout_auto_text", length = 500)
    private String simplePayCheckoutAutoText;

    @Column(name = "simple_pay_checkout_auto_text_i18n", columnDefinition = "TEXT")
    private String simplePayCheckoutAutoTextI18n;

    /** RE 결제창 상단 안내 — {@link com.pg.urlpay.RedirectCheckoutCopyModeUtil} */
    @Column(name = "redirect_checkout_lead_mode", nullable = false, length = 16)
    private String redirectCheckoutLeadMode = "FOLLOW_HQ";

    @Column(name = "redirect_checkout_lead_text", length = 500)
    private String redirectCheckoutLeadText;

    @Column(name = "redirect_checkout_lead_text_i18n", columnDefinition = "TEXT")
    private String redirectCheckoutLeadTextI18n;

    /** RE 결제창 하단 안내 — {@link com.pg.urlpay.RedirectCheckoutCopyModeUtil} */
    @Column(name = "redirect_checkout_hint_mode", nullable = false, length = 16)
    private String redirectCheckoutHintMode = "FOLLOW_HQ";

    @Column(name = "redirect_checkout_hint_text", length = 500)
    private String redirectCheckoutHintText;

    @Column(name = "redirect_checkout_hint_text_i18n", columnDefinition = "TEXT")
    private String redirectCheckoutHintTextI18n;

    /** WordPress/WooCommerce 플러그인 연동 — 본사 apiWordpressPluginEnabledYn 과 함께 */
    @Column(name = "api_wordpress_use_yn", nullable = false, length = 1)
    private String apiWordpressUseYn = "N";

    /** 가맹 ICOPAY 샌드박스 활성 — 관리자만. Y일 때 샌드박스 키·SANDBOX 결제통보 사용 */
    @Column(name = "sandbox_use_yn", nullable = false, length = 1)
    private String sandboxUseYn = "N";

    /** 모바일·embed 결제창 오버라이드 — NULL=본사 mobileCheckoutModeDefault */
    @Column(name = "mobile_checkout_mode", length = 32)
    private String mobileCheckoutMode;

    /**
     * JPAY URL 결제창(jpay-pay.html) 입력 필드 가맹 오버라이드 —
     * {@link com.pg.urlpay.JpayCheckoutFieldModeUtil}. NULL/빈값이면 본사 기본값을 따름.
     */
    @Column(name = "jpay_checkout_field_mode", length = 20)
    private String jpayCheckoutFieldMode;

    /** JPAY 결제창 전화 국가번호 드롭다운 가맹 오버라이드 — NULL=본사 기본. */
    @Column(name = "jpay_phone_dial_code_yn", length = 1)
    private String jpayPhoneDialCodeYn;

    /**
     * 챗봇 결제 URL 방식 — {@link com.pg.urlpay.UrlPayCheckoutModeUtil}.
     * 웹결제(공개 URL)·API 중계와 별도 선택.
     */
    @Column(name = "chatbot_url_pay_checkout_mode", nullable = false, length = 16)
    private String chatbotUrlPayCheckoutMode = "STANDARD";

    /** 챗봇결제 사용여부 (가맹점) - 미사용 시 관리자 챗봇 메뉴 비표시 */
    @Column(name = "chatbot_payment_use_yn", length = 1)
    private String chatbotPaymentUseYn = "N";

    /**
     * 상위 조직(본사·총판 등) 운영 보류. 챗봇결제=Y 이어도 공개 고객 챗봇에서 상품·주문·예약·결제는 막고 일반 문의만 허용.
     */
    @Column(name = "chatbot_commerce_hold_yn", length = 1, nullable = false)
    private String chatbotCommerceHoldYn = "N";

    /** 챗봇 카탈로그 등록 가능 상품 수(10·20·50·80·100·150·200). 월 이용료·등록 건수 제한 */
    @Column(name = "chatbot_product_slot_limit")
    private Integer chatbotProductSlotLimit;

    /**
     * 다음 플랜(예약): 상향·하향 모두 익월(서울 달력) 적용 시 본 값을 {@link #chatbotProductSlotLimit} 로 이관.
     * 당월에는 {@link #chatbotProductSlotLimit} 이 유효하며, {@link #chatbotProductSlotPendingApplyYm} 에 도달하면 이관.
     */
    @Column(name = "chatbot_product_slot_limit_pending")
    private Integer chatbotProductSlotLimitPending;

    /** {@code chatbot_product_slot_limit_pending} 적용 시작 월(YYYY-MM, Asia/Seoul) */
    @Column(name = "chatbot_product_slot_pending_apply_ym", length = 7)
    private String chatbotProductSlotPendingApplyYm;

    /** 고객 대면 챗봇 안내 — 회사명(비우면 조직명) */
    @Column(name = "chatbot_kb_company_nm", length = 200)
    private String chatbotKbCompanyNm;

    /** 고객 대면 챗봇 안내 — 주소 */
    @Column(name = "chatbot_kb_addr", length = 600)
    private String chatbotKbAddr;

    @Column(name = "chatbot_kb_tel", length = 100)
    private String chatbotKbTel;

    @Column(name = "chatbot_kb_email", length = 120)
    private String chatbotKbEmail;

    @Column(name = "chatbot_kb_contact_nm", length = 100)
    private String chatbotKbContactNm;

    @Column(name = "chatbot_kb_intro", columnDefinition = "TEXT")
    private String chatbotKbIntro;

    @Column(name = "chatbot_kb_product_desc", columnDefinition = "TEXT")
    private String chatbotKbProductDesc;

    /** 공개 챗봇 첫 진입 상단 안내 문구. 비우면 서버·클라이언트 기본 문구 사용 */
    @Column(name = "chatbot_kb_welcome_hint", columnDefinition = "TEXT")
    private String chatbotKbWelcomeHint;

    /**
     * 챗봇관리 기본설정 — 운영방식 코드.
     * {@link com.pg.chatbot.ChatbotOperationMode} 참조. 미설정 시 응답·LLM 에서는 SALE_PREPAID 로 간주.
     */
    @Column(name = "chatbot_operation_mode", length = 40)
    private String chatbotOperationMode;

    /**
     * 챗봇관리 기본설정 — 가맹점 업체성격(운영방식과 별개: 주문·예약 질문 흐름).
     * {@link com.pg.chatbot.ChatbotMerchantVertical} 코드.
     */
    @Column(name = "chatbot_merchant_vertical", nullable = false, length = 40)
    private String chatbotMerchantVertical = "GENERAL_SALE";

    /** 본사·총판: 업체성격 보조 메모(필수 질문 키워드 등). LLM 반영 */
    @Column(name = "chatbot_merchant_vertical_notes", columnDefinition = "TEXT")
    private String chatbotMerchantVerticalNotes;

    /**
     * 챗봇 고객 주문·예약 시트(필드 표시·라벨·숨김 등) 가맹별 JSON.
     * 비우면 {@link com.pg.chatbot.ChatbotOrderSheetUiResolver} 가 업체성격 기본만 적용합니다.
     */
    @Column(name = "chatbot_order_sheet_ui_json", columnDefinition = "TEXT")
    private String chatbotOrderSheetUiJson;

    /** 예약 상품 시 겹침 방지용 기본 슬롯 길이(분). 기본 60 */
    @Column(name = "chatbot_reservation_slot_minutes", nullable = false)
    private Integer chatbotReservationSlotMinutes = 60;

    /** 예약 시작 시각 해석용 타임존(예: Asia/Seoul) */
    @Column(name = "chatbot_reservation_zone_id", nullable = false, length = 64)
    private String chatbotReservationZoneId = "Asia/Seoul";

    /** 공개 챗봇 결제 페이지 상단 로고(URL). 미설정 시 상위 본사·총판 브랜딩 로고 사용 */
    @Column(name = "chatbot_header_logo_url", length = 500)
    private String chatbotHeaderLogoUrl;

    /** 챗봇에서 상품 등록 허용 관리자(tb_user.id), 가맹당 1명 */
    @Column(name = "chatbot_admin_user_id")
    private Long chatbotAdminUserId;

    /** 산하 가맹 허용 카탈로그 유형(SALE,RESERVATION_TIME,RESERVATION_PLACE) 교집합. 비우면 해당 조직 단계에서 추가 제한 없음 */
    @Column(name = "chatbot_catalog_listing_grant", length = 160)
    private String chatbotCatalogListingGrant;

    /** 가맹: 실제 사용할 유형. 비우면 상위 교집합 전부 */
    @Column(name = "chatbot_catalog_listing_enabled", length = 160)
    private String chatbotCatalogListingEnabled;

    /** 산하 상품 이미지 최대 장수(1~4) 상한. 실효=체인 최소, 미설정은 최종 1 */
    @Column(name = "chatbot_max_product_images_grant")
    private Integer chatbotMaxProductImagesGrant;

    /**
     * 챗봇-pay 상단 프로모션 인텔리전트 모드.
     * {@link com.pg.chatbot.ChatbotPromotionShelfMode} 코드 저장.
     */
    @Column(name = "chatbot_promotion_shelf_mode", nullable = false, length = 16)
    private String chatbotPromotionShelfMode = "PROMOTION";

    /** DYNAMIC·HYBRID 순환 주기(초). 30초 단위, 기본 30 */
    @Column(name = "chatbot_promotion_rotate_seconds", nullable = false)
    private Integer chatbotPromotionRotateSeconds = 30;

    /** URL·챗봇 인라인(DirectCredit) 승인 시 가맹점 대표 이메일로 알림 */
    @Column(name = "url_pay_alert_email_yn", length = 1)
    private String urlPayAlertEmailYn = "N";

    /** LINE Notify(https://notify-bot.line.me/) 발급 토큰. 비면 미사용 */
    @Column(name = "url_pay_line_notify_token", length = 256)
    private String urlPayLineNotifyToken;

    /** 고객 거래명세서 이메일 — Y=상위(총판·본사) 정책 따름 */
    @Column(name = "receipt_email_follow_hq_yn", length = 1, nullable = false)
    private String receiptEmailFollowHqYn = "Y";

    /** 고객 거래명세서 이메일 — follow_hq_yn=N 일 때 직접 사용 여부 */
    @Column(name = "receipt_email_use_yn", length = 1, nullable = false)
    private String receiptEmailUseYn = "N";

    /** URL 분할결제 사용 Y/N */
    @Column(name = "split_pay_enabled_yn", length = 1, nullable = false)
    private String splitPayEnabledYn = "N";

    /**
     * 분할 계약취소 권한 — FOLLOW_HQ | Y | N.
     * FOLLOW_HQ면 본사 split_pay_contract_cancel_default_yn.
     */
    @Column(name = "split_pay_contract_cancel_yn", length = 16, nullable = false)
    private String splitPayContractCancelYn = "FOLLOW_HQ";

    /** 분할결제 — 월 단위 간격 허용 */
    @Column(name = "split_pay_interval_month_yn", length = 1, nullable = false)
    private String splitPayIntervalMonthYn = "Y";

    /** 분할결제 — 일 단위 간격 허용 */
    @Column(name = "split_pay_interval_day_yn", length = 1, nullable = false)
    private String splitPayIntervalDayYn = "N";

    /** 일 단위 간격 기본 일수 (예: 10일 간격) */
    @Column(name = "split_pay_day_interval_days", nullable = false)
    private Integer splitPayDayIntervalDays = 10;

    /** 월 단위 간격 기본 개월 수 (예: 1=매월, 2=2개월마다) */
    @Column(name = "split_pay_month_interval_months", nullable = false)
    private Integer splitPayMonthIntervalMonths = 1;

    /** 1회차: IMMEDIATE=즉시결제, LINK=링크만 */
    @Column(name = "split_pay_first_pay_mode", length = 16, nullable = false)
    private String splitPayFirstPayMode = "IMMEDIATE";

    /** 분할결제 — 멀티(고객 선택 개월) 모드 */
    @Column(name = "split_pay_interval_multi_yn", length = 1, nullable = false)
    private String splitPayIntervalMultiYn = "N";

    /** 멀티 모드 최대 선택 개월 (3·5·6·12) */
    @Column(name = "split_pay_multi_max_months", nullable = false)
    private Integer splitPayMultiMaxMonths = 6;

    /** URL 분할결제 결제창 상단 로고 — {@link com.pg.urlpay.WebPaymentHeaderLogoModeUtil} */
    @Column(name = "split_pay_header_logo_mode", nullable = false, length = 16)
    private String splitPayHeaderLogoMode = "HTML";

    /** URL 분할결제 상단 로고 URL — mode=ACTIVE 일 때 가맹 업로드 */
    @Column(name = "split_pay_header_logo_url", length = 500)
    private String splitPayHeaderLogoUrl;

    /** URL 분할결제 HTML 로고 모드 상단 표시명 — mode=HTML 일 때 결제창 상단 문구(최대 20자) */
    @Column(name = "split_pay_header_html_title", length = 80)
    private String splitPayHeaderHtmlTitle;

    /** URL 분할결제 결제창 로고 아래 안내문구 — {@link com.pg.urlpay.WebPaymentHeaderLogoModeUtil} */
    @Column(name = "split_pay_header_subtitle_mode", nullable = false, length = 16)
    private String splitPayHeaderSubtitleMode = "DEFAULT";

    /** URL 분할결제 상단 안내문구 — mode=ACTIVE 일 때 가맹 입력 */
    @Column(name = "split_pay_header_subtitle_text", length = 200)
    private String splitPayHeaderSubtitleText;

    /** URL 분할결제 결제창 다국어 변경 메뉴 — Y=표시, N=숨김 */
    @Column(name = "split_pay_lang_menu_use_yn", nullable = false, length = 1)
    private String splitPayLangMenuUseYn = "Y";

    /** 기준 화폐. 본사: 최대 4종 comma구분. 총판: 본사 통화 중 최대 4종. 가맹점: 1종 */
    @Column(name = "base_currency", length = 30)
    private String baseCurrency;

    /** 터미널[단말] 개수 */
    @Column(name = "terminal_count_terminal")
    private Integer terminalCountTerminal;

    /** 터미널[웹] 개수 */
    @Column(name = "terminal_count_web")
    private Integer terminalCountWeb;

    /** 본사(REGIONAL) 전용 JSON 설정 */
    @Column(name = "regional_settings", columnDefinition = "TEXT")
    private String regionalSettings;

    /** 가맹점 관리자 결제 후속조치 사용 (NULL=기존 호환 허용) */
    @Column(name = "pay_follow_merchant_use_yn", length = 1)
    private String payFollowMerchantUseYn;

    @Column(name = "pay_follow_auto_void_yn", length = 1)
    private String payFollowAutoVoidYn;

    @Column(name = "pay_follow_email_void_yn", length = 1)
    private String payFollowEmailVoidYn;

    @Column(name = "pay_follow_auto_refund_yn", length = 1)
    private String payFollowAutoRefundYn;

    @Column(name = "pay_follow_force_refund_yn", length = 1)
    private String payFollowForceRefundYn;

    @Column(name = "pay_follow_manual_void_yn", length = 1)
    private String payFollowManualVoidYn;

    @Column(name = "pay_follow_manual_refund_yn", length = 1)
    private String payFollowManualRefundYn;

    /** FOLLOW_HQ | CUSTOM | DISABLED */
    @Column(name = "card_risk_policy_mode", length = 16)
    private String cardRiskPolicyMode = "DISABLED";

    @Column(name = "card_risk_tier1_hours")
    private Integer cardRiskTier1Hours;

    @Column(name = "card_risk_tier1_min")
    private Integer cardRiskTier1Min;

    @Column(name = "card_risk_tier2_hours")
    private Integer cardRiskTier2Hours;

    @Column(name = "card_risk_tier2_min")
    private Integer cardRiskTier2Min;

    @Column(name = "card_risk_tier3_hours")
    private Integer cardRiskTier3Hours;

    @Column(name = "card_risk_tier3_min")
    private Integer cardRiskTier3Min;

    @Column(name = "card_risk_tier4_hours")
    private Integer cardRiskTier4Hours;

    @Column(name = "card_risk_tier4_min")
    private Integer cardRiskTier4Min;

    @Column(name = "card_risk_auto_blacklist_tier")
    private Integer cardRiskAutoBlacklistTier;

    /** NONE | FOLLOW_HQ | CUSTOM — 추적기간 기간정책(가맹점) */
    @Column(name = "card_risk_track_period_policy", length = 16)
    private String cardRiskTrackPeriodPolicy;

    @Column(name = "card_risk_track_period_mode", length = 8)
    private String cardRiskTrackPeriodMode;

    @Column(name = "card_risk_track_period_value")
    private Integer cardRiskTrackPeriodValue;

    /** FOLLOW_HQ | CUSTOM | DISABLED — 사전 리스크 필터(본사 전역과 별도) */
    @Column(name = "card_risk_presale_mode", length = 16)
    private String cardRiskPresaleMode = "FOLLOW_HQ";

    /** FOLLOW_HQ | Y | N — 차단 대기 고객 최종 결제 안내 */
    @Column(name = "blocked_customer_notice_mode", length = 16)
    private String blockedCustomerNoticeMode = "FOLLOW_HQ";

    @Column(name = "card_risk_presale_buyer_mismatch_yn", length = 1)
    private String cardRiskPresaleBuyerMismatchYn;

    @Column(name = "card_risk_presale_holder_name_yn", length = 1)
    private String cardRiskPresaleHolderNameYn;

    @Column(name = "card_risk_presale_phone_invalid_yn", length = 1)
    private String cardRiskPresalePhoneInvalidYn;

    @Column(name = "card_risk_presale_email_invalid_yn", length = 1)
    private String cardRiskPresaleEmailInvalidYn;

    @Column(name = "card_risk_presale_velocity_card_yn", length = 1)
    private String cardRiskPresaleVelocityCardYn;

    @Column(name = "card_risk_presale_velocity_email_yn", length = 1)
    private String cardRiskPresaleVelocityEmailYn;

    @Column(name = "card_risk_presale_velocity_ip_yn", length = 1)
    private String cardRiskPresaleVelocityIpYn;

    @Column(name = "card_risk_presale_vel_card_win_min")
    private Integer cardRiskPresaleVelCardWinMin;

    @Column(name = "card_risk_presale_vel_card_max")
    private Integer cardRiskPresaleVelCardMax;

    @Column(name = "card_risk_presale_vel_email_win_min")
    private Integer cardRiskPresaleVelEmailWinMin;

    @Column(name = "card_risk_presale_vel_email_max")
    private Integer cardRiskPresaleVelEmailMax;

    @Column(name = "card_risk_presale_vel_ip_win_min")
    private Integer cardRiskPresaleVelIpWinMin;

    @Column(name = "card_risk_presale_vel_ip_max")
    private Integer cardRiskPresaleVelIpMax;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrgUnitId() { return orgUnitId; }
    public void setOrgUnitId(Long orgUnitId) { this.orgUnitId = orgUnitId; }
    public String getCompDiv() { return compDiv; }
    public void setCompDiv(String compDiv) { this.compDiv = compDiv; }
    public String getCompTel() { return compTel; }
    public void setCompTel(String compTel) { this.compTel = compTel; }
    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getAddrDetail() { return addrDetail; }
    public void setAddrDetail(String addrDetail) { this.addrDetail = addrDetail; }
    public String getAddrEtc() { return addrEtc; }
    public void setAddrEtc(String addrEtc) { this.addrEtc = addrEtc; }
    public String getCeoNm() { return ceoNm; }
    public void setCeoNm(String ceoNm) { this.ceoNm = ceoNm; }
    public String getCeoMobile() { return ceoMobile; }
    public void setCeoMobile(String ceoMobile) { this.ceoMobile = ceoMobile; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
    public String getParentCascadeDisabledYn() { return parentCascadeDisabledYn; }
    public void setParentCascadeDisabledYn(String parentCascadeDisabledYn) {
        this.parentCascadeDisabledYn = parentCascadeDisabledYn != null
                && "Y".equalsIgnoreCase(parentCascadeDisabledYn.trim()) ? "Y" : "N";
    }
    public String getLoginId() { return loginId; }
    public void setLoginId(String loginId) { this.loginId = loginId; }
    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }
    public String getBizType() { return bizType; }
    public void setBizType(String bizType) { this.bizType = bizType; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getTradeNm() { return tradeNm; }
    public void setTradeNm(String tradeNm) { this.tradeNm = tradeNm; }
    public String getBizNature() { return bizNature; }
    public void setBizNature(String bizNature) { this.bizNature = bizNature; }
    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }
    public String getHomepage() { return homepage; }
    public void setHomepage(String homepage) { this.homepage = homepage; }
    public String getSiteUrl() { return siteUrl; }
    public void setSiteUrl(String siteUrl) { this.siteUrl = siteUrl; }
    public String getSiteSummary() { return siteSummary; }
    public void setSiteSummary(String siteSummary) { this.siteSummary = siteSummary; }
    public String getSettleName() { return settleName; }
    public void setSettleName(String settleName) { this.settleName = settleName; }
    public String getSettleTelNo() { return settleTelNo; }
    public void setSettleTelNo(String settleTelNo) { this.settleTelNo = settleTelNo; }
    public String getSettleType() { return settleType; }
    public void setSettleType(String settleType) { this.settleType = settleType; }
    public java.math.BigDecimal getCommissionRate() { return commissionRate; }
    public void setCommissionRate(java.math.BigDecimal commissionRate) { this.commissionRate = commissionRate; }
    public java.math.BigDecimal getLimitAmt() { return limitAmt; }
    public void setLimitAmt(java.math.BigDecimal limitAmt) { this.limitAmt = limitAmt; }
    public String getFax() { return fax; }
    public void setFax(String fax) { this.fax = fax; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPwd() { return pwd; }
    public void setPwd(String pwd) { this.pwd = pwd; }
    public String getBankCd() { return bankCd; }
    public void setBankCd(String bankCd) { this.bankCd = bankCd; }
    public String getTransferFee() { return transferFee; }
    public void setTransferFee(String transferFee) { this.transferFee = transferFee; }
    public String getCryptoTransferFee() { return cryptoTransferFee; }
    public void setCryptoTransferFee(String cryptoTransferFee) { this.cryptoTransferFee = cryptoTransferFee; }
    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }
    public String getAccountHolder() { return accountHolder; }
    public void setAccountHolder(String accountHolder) { this.accountHolder = accountHolder; }
    public String getCountryCd() { return countryCd; }
    public void setCountryCd(String countryCd) { this.countryCd = countryCd; }
    public String getAddrCountryCd() { return addrCountryCd; }
    public void setAddrCountryCd(String addrCountryCd) { this.addrCountryCd = addrCountryCd; }
    public String getSwift() { return swift; }
    public void setSwift(String swift) { this.swift = swift; }
    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }
    public String getBranchAddr() { return branchAddr; }
    public void setBranchAddr(String branchAddr) { this.branchAddr = branchAddr; }
    public String getContactTel() { return contactTel; }
    public void setContactTel(String contactTel) { this.contactTel = contactTel; }
    public String getWalletAddress() { return walletAddress; }
    public void setWalletAddress(String walletAddress) { this.walletAddress = walletAddress; }
    public String getNetworkName() { return networkName; }
    public void setNetworkName(String networkName) { this.networkName = networkName; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getOperationRecord() { return operationRecord; }
    public void setOperationRecord(String operationRecord) { this.operationRecord = operationRecord; }
    public String getCommissionConfigAllowed() { return commissionConfigAllowed; }
    public void setCommissionConfigAllowed(String commissionConfigAllowed) { this.commissionConfigAllowed = commissionConfigAllowed; }
    public String getWebPaymentUseYn() { return webPaymentUseYn; }
    public void setWebPaymentUseYn(String webPaymentUseYn) { this.webPaymentUseYn = webPaymentUseYn; }
    public String getWebPaymentQrMode() { return webPaymentQrMode; }
    public void setWebPaymentQrMode(String webPaymentQrMode) {
        this.webPaymentQrMode = com.pg.urlpay.WebPaymentQrModeUtil.normalize(webPaymentQrMode);
    }
    public String getWebPayQrTitleMode() { return webPayQrTitleMode; }
    public void setWebPayQrTitleMode(String webPayQrTitleMode) {
        this.webPayQrTitleMode = com.pg.urlpay.WebPayQrBrandLabelModeUtil.normalizeMerchantStored(webPayQrTitleMode);
    }
    public String getWebPayQrTitleText() { return webPayQrTitleText; }
    public void setWebPayQrTitleText(String webPayQrTitleText) {
        String t = com.pg.urlpay.WebPayQrBrandLabelModeUtil.trimText(webPayQrTitleText, 120);
        this.webPayQrTitleText = t.isEmpty() ? null : t;
    }
    public String getWebPayQrFooterMode() { return webPayQrFooterMode; }
    public void setWebPayQrFooterMode(String webPayQrFooterMode) {
        this.webPayQrFooterMode = com.pg.urlpay.WebPayQrBrandLabelModeUtil.normalizeMerchantStored(webPayQrFooterMode);
    }
    public String getWebPayQrFooterText() { return webPayQrFooterText; }
    public void setWebPayQrFooterText(String webPayQrFooterText) {
        String t = com.pg.urlpay.WebPayQrBrandLabelModeUtil.trimText(webPayQrFooterText, 120);
        this.webPayQrFooterText = t.isEmpty() ? null : t;
    }
    public String getWebPaymentHeaderLogoMode() { return webPaymentHeaderLogoMode; }
    public void setWebPaymentHeaderLogoMode(String webPaymentHeaderLogoMode) {
        this.webPaymentHeaderLogoMode = com.pg.urlpay.WebPaymentHeaderLogoModeUtil.normalizeMerchantStored(webPaymentHeaderLogoMode);
    }
    public String getWebPaymentHeaderLogoUrl() { return webPaymentHeaderLogoUrl; }
    public void setWebPaymentHeaderLogoUrl(String webPaymentHeaderLogoUrl) { this.webPaymentHeaderLogoUrl = webPaymentHeaderLogoUrl; }
    public String getApiPaymentHeaderLogoMode() { return apiPaymentHeaderLogoMode; }
    public void setApiPaymentHeaderLogoMode(String apiPaymentHeaderLogoMode) {
        if (apiPaymentHeaderLogoMode == null || apiPaymentHeaderLogoMode.isBlank()) {
            this.apiPaymentHeaderLogoMode = "DISABLED";
            return;
        }
        String u = apiPaymentHeaderLogoMode.trim().toUpperCase(java.util.Locale.ROOT);
        if ("FOLLOW_HQ".equals(u) || "HQ".equals(u)) {
            this.apiPaymentHeaderLogoMode = "FOLLOW_HQ";
            return;
        }
        this.apiPaymentHeaderLogoMode = com.pg.urlpay.WebPaymentHeaderLogoModeUtil.normalize(u);
    }
    public String getApiPaymentHeaderLogoUrl() { return apiPaymentHeaderLogoUrl; }
    public void setApiPaymentHeaderLogoUrl(String apiPaymentHeaderLogoUrl) { this.apiPaymentHeaderLogoUrl = apiPaymentHeaderLogoUrl; }
    public String getApiPaymentHeaderHtmlTitle() { return apiPaymentHeaderHtmlTitle; }
    public void setApiPaymentHeaderHtmlTitle(String apiPaymentHeaderHtmlTitle) { this.apiPaymentHeaderHtmlTitle = apiPaymentHeaderHtmlTitle; }
    public String getCryptoPaymentHeaderLogoMode() { return cryptoPaymentHeaderLogoMode; }
    public void setCryptoPaymentHeaderLogoMode(String cryptoPaymentHeaderLogoMode) {
        this.cryptoPaymentHeaderLogoMode =
                com.pg.urlpay.WebPaymentHeaderLogoModeUtil.normalizeChannelMerchantStored(cryptoPaymentHeaderLogoMode);
    }
    public String getCryptoPaymentHeaderLogoUrl() { return cryptoPaymentHeaderLogoUrl; }
    public void setCryptoPaymentHeaderLogoUrl(String cryptoPaymentHeaderLogoUrl) {
        this.cryptoPaymentHeaderLogoUrl = cryptoPaymentHeaderLogoUrl;
    }
    public String getCryptoPaymentHeaderHtmlTitle() { return cryptoPaymentHeaderHtmlTitle; }
    public void setCryptoPaymentHeaderHtmlTitle(String cryptoPaymentHeaderHtmlTitle) {
        this.cryptoPaymentHeaderHtmlTitle = cryptoPaymentHeaderHtmlTitle;
    }
    public String getCryptoPaymentHeaderSubtitleMode() { return cryptoPaymentHeaderSubtitleMode; }
    public void setCryptoPaymentHeaderSubtitleMode(String cryptoPaymentHeaderSubtitleMode) {
        this.cryptoPaymentHeaderSubtitleMode = normalizeCryptoSubtitleMode(cryptoPaymentHeaderSubtitleMode);
    }
    public String getCryptoPaymentHeaderSubtitleText() { return cryptoPaymentHeaderSubtitleText; }
    public void setCryptoPaymentHeaderSubtitleText(String cryptoPaymentHeaderSubtitleText) {
        this.cryptoPaymentHeaderSubtitleText = cryptoPaymentHeaderSubtitleText;
    }
    public String getCryptoPaymentHeaderSubtitleTextI18n() { return cryptoPaymentHeaderSubtitleTextI18n; }
    public void setCryptoPaymentHeaderSubtitleTextI18n(String cryptoPaymentHeaderSubtitleTextI18n) {
        this.cryptoPaymentHeaderSubtitleTextI18n = cryptoPaymentHeaderSubtitleTextI18n;
    }
    public String getQrPaymentUseYn() { return qrPaymentUseYn; }
    public void setQrPaymentUseYn(String qrPaymentUseYn) {
        this.qrPaymentUseYn = normalizeQrPaymentUseYn(qrPaymentUseYn);
    }
    public String getQrPaymentHeaderSubtitleMode() { return qrPaymentHeaderSubtitleMode; }
    public void setQrPaymentHeaderSubtitleMode(String qrPaymentHeaderSubtitleMode) {
        this.qrPaymentHeaderSubtitleMode = normalizeCryptoSubtitleMode(qrPaymentHeaderSubtitleMode);
    }
    public String getQrPaymentHeaderSubtitleText() { return qrPaymentHeaderSubtitleText; }
    public void setQrPaymentHeaderSubtitleText(String qrPaymentHeaderSubtitleText) {
        this.qrPaymentHeaderSubtitleText = qrPaymentHeaderSubtitleText;
    }
    public String getQrPaymentHeaderSubtitleTextI18n() { return qrPaymentHeaderSubtitleTextI18n; }
    public void setQrPaymentHeaderSubtitleTextI18n(String qrPaymentHeaderSubtitleTextI18n) {
        this.qrPaymentHeaderSubtitleTextI18n = qrPaymentHeaderSubtitleTextI18n;
    }
    public String getQrPaymentHeaderLogoMode() { return qrPaymentHeaderLogoMode; }
    public void setQrPaymentHeaderLogoMode(String qrPaymentHeaderLogoMode) {
        this.qrPaymentHeaderLogoMode =
                com.pg.urlpay.WebPaymentHeaderLogoModeUtil.normalizeChannelMerchantStored(qrPaymentHeaderLogoMode);
    }
    public String getQrPaymentHeaderLogoUrl() { return qrPaymentHeaderLogoUrl; }
    public void setQrPaymentHeaderLogoUrl(String qrPaymentHeaderLogoUrl) {
        this.qrPaymentHeaderLogoUrl = qrPaymentHeaderLogoUrl;
    }
    public String getQrPaymentHeaderHtmlTitle() { return qrPaymentHeaderHtmlTitle; }
    public void setQrPaymentHeaderHtmlTitle(String qrPaymentHeaderHtmlTitle) {
        this.qrPaymentHeaderHtmlTitle = qrPaymentHeaderHtmlTitle;
    }
    public String getQrPaymentBrandTitleMode() { return qrPaymentBrandTitleMode; }
    public void setQrPaymentBrandTitleMode(String qrPaymentBrandTitleMode) {
        this.qrPaymentBrandTitleMode = normalizeCryptoSubtitleMode(qrPaymentBrandTitleMode);
    }
    public String getQrPaymentBrandTitleText() { return qrPaymentBrandTitleText; }
    public void setQrPaymentBrandTitleText(String qrPaymentBrandTitleText) {
        this.qrPaymentBrandTitleText = qrPaymentBrandTitleText;
    }
    public String getQrPaymentBrandTitleTextI18n() { return qrPaymentBrandTitleTextI18n; }
    public void setQrPaymentBrandTitleTextI18n(String qrPaymentBrandTitleTextI18n) {
        this.qrPaymentBrandTitleTextI18n = qrPaymentBrandTitleTextI18n;
    }
    public String getQrPaymentFooterMode() { return qrPaymentFooterMode; }
    public void setQrPaymentFooterMode(String qrPaymentFooterMode) {
        this.qrPaymentFooterMode = normalizeCryptoSubtitleMode(qrPaymentFooterMode);
    }
    public String getQrPaymentFooterText() { return qrPaymentFooterText; }
    public void setQrPaymentFooterText(String qrPaymentFooterText) {
        this.qrPaymentFooterText = qrPaymentFooterText;
    }
    public String getQrPaymentFooterTextI18n() { return qrPaymentFooterTextI18n; }
    public void setQrPaymentFooterTextI18n(String qrPaymentFooterTextI18n) {
        this.qrPaymentFooterTextI18n = qrPaymentFooterTextI18n;
    }
    private static String normalizeQrPaymentUseYn(String raw) {
        if (raw == null || raw.isBlank()) {
            return "FOLLOW_HQ";
        }
        String u = raw.trim().toUpperCase(java.util.Locale.ROOT);
        if ("N".equals(u) || "NO".equals(u) || "OFF".equals(u) || "DISABLED".equals(u)) {
            return "N";
        }
        if ("Y".equals(u) || "YES".equals(u) || "ON".equals(u) || "ACTIVE".equals(u)) {
            return "Y";
        }
        return "FOLLOW_HQ";
    }
    public String getUnifiedPaymentHeaderSubtitleMode() { return unifiedPaymentHeaderSubtitleMode; }
    public void setUnifiedPaymentHeaderSubtitleMode(String unifiedPaymentHeaderSubtitleMode) {
        this.unifiedPaymentHeaderSubtitleMode = normalizeUnifiedSubtitleMode(unifiedPaymentHeaderSubtitleMode);
    }
    public String getUnifiedPaymentHeaderSubtitleText() { return unifiedPaymentHeaderSubtitleText; }
    public void setUnifiedPaymentHeaderSubtitleText(String unifiedPaymentHeaderSubtitleText) {
        this.unifiedPaymentHeaderSubtitleText = unifiedPaymentHeaderSubtitleText;
    }
    public String getUnifiedPaymentHeaderSubtitleTextI18n() { return unifiedPaymentHeaderSubtitleTextI18n; }
    public void setUnifiedPaymentHeaderSubtitleTextI18n(String unifiedPaymentHeaderSubtitleTextI18n) {
        this.unifiedPaymentHeaderSubtitleTextI18n = unifiedPaymentHeaderSubtitleTextI18n;
    }
    public String getUnifiedPaymentNoticeMode() { return unifiedPaymentNoticeMode; }
    public void setUnifiedPaymentNoticeMode(String unifiedPaymentNoticeMode) {
        this.unifiedPaymentNoticeMode = normalizeFollowHqActiveDisabled(unifiedPaymentNoticeMode);
    }
    public String getUnifiedPaymentNoticeText() { return unifiedPaymentNoticeText; }
    public void setUnifiedPaymentNoticeText(String unifiedPaymentNoticeText) {
        this.unifiedPaymentNoticeText = unifiedPaymentNoticeText;
    }
    public String getUnifiedPaymentNoticeTextI18n() { return unifiedPaymentNoticeTextI18n; }
    public void setUnifiedPaymentNoticeTextI18n(String unifiedPaymentNoticeTextI18n) {
        this.unifiedPaymentNoticeTextI18n = unifiedPaymentNoticeTextI18n;
    }
    public String getUnifiedPaymentExtraFooterMode() { return unifiedPaymentExtraFooterMode; }
    public void setUnifiedPaymentExtraFooterMode(String unifiedPaymentExtraFooterMode) {
        this.unifiedPaymentExtraFooterMode = normalizeFollowHqActiveDisabled(unifiedPaymentExtraFooterMode);
    }
    public String getUnifiedPaymentExtraFooterText() { return unifiedPaymentExtraFooterText; }
    public void setUnifiedPaymentExtraFooterText(String unifiedPaymentExtraFooterText) {
        this.unifiedPaymentExtraFooterText = unifiedPaymentExtraFooterText;
    }
    public String getUnifiedPaymentExtraFooterTextI18n() { return unifiedPaymentExtraFooterTextI18n; }
    public void setUnifiedPaymentExtraFooterTextI18n(String unifiedPaymentExtraFooterTextI18n) {
        this.unifiedPaymentExtraFooterTextI18n = unifiedPaymentExtraFooterTextI18n;
    }

    public String getUnifiedPayLogoMode() { return unifiedPayLogoMode; }
    public void setUnifiedPayLogoMode(String unifiedPayLogoMode) {
        this.unifiedPayLogoMode = normalizeUnifiedPayLogoMode(unifiedPayLogoMode);
    }
    public String getUnifiedPayLogoUrl() { return unifiedPayLogoUrl; }
    public void setUnifiedPayLogoUrl(String unifiedPayLogoUrl) { this.unifiedPayLogoUrl = unifiedPayLogoUrl; }
    public String getUnifiedPayHtmlTitle() { return unifiedPayHtmlTitle; }
    public void setUnifiedPayHtmlTitle(String unifiedPayHtmlTitle) { this.unifiedPayHtmlTitle = unifiedPayHtmlTitle; }
    public String getUnifiedPayShowWalletLogoYn() { return unifiedPayShowWalletLogoYn; }
    public void setUnifiedPayShowWalletLogoYn(String v) { this.unifiedPayShowWalletLogoYn = normalizeUnifiedPayYn(v, "Y"); }
    public String getUnifiedPayShowAmountYn() { return unifiedPayShowAmountYn; }
    public void setUnifiedPayShowAmountYn(String v) { this.unifiedPayShowAmountYn = normalizeUnifiedPayYn(v, "Y"); }
    public String getUnifiedPayShowOrderNoYn() { return unifiedPayShowOrderNoYn; }
    public void setUnifiedPayShowOrderNoYn(String v) { this.unifiedPayShowOrderNoYn = normalizeUnifiedPayShowYn(v); }
    public String getUnifiedPayShowProductYn() { return unifiedPayShowProductYn; }
    public void setUnifiedPayShowProductYn(String v) { this.unifiedPayShowProductYn = normalizeUnifiedPayShowYn(v); }
    public String getUnifiedPayShowNameYn() { return unifiedPayShowNameYn; }
    public void setUnifiedPayShowNameYn(String v) { this.unifiedPayShowNameYn = normalizeUnifiedPayShowYn(v); }
    public String getUnifiedPayShowEmailYn() { return unifiedPayShowEmailYn; }
    public void setUnifiedPayShowEmailYn(String v) { this.unifiedPayShowEmailYn = normalizeUnifiedPayShowYn(v); }
    public String getUnifiedPayShowPhoneYn() { return unifiedPayShowPhoneYn; }
    public void setUnifiedPayShowPhoneYn(String v) { this.unifiedPayShowPhoneYn = normalizeUnifiedPayShowYn(v); }
    public String getUnifiedPayShowCountryYn() { return unifiedPayShowCountryYn; }
    public void setUnifiedPayShowCountryYn(String v) { this.unifiedPayShowCountryYn = normalizeUnifiedPayShowYn(v); }
    public String getUnifiedPayShowShippingYn() { return unifiedPayShowShippingYn; }
    public void setUnifiedPayShowShippingYn(String v) { this.unifiedPayShowShippingYn = normalizeUnifiedPayShowYn(v); }

    private static String normalizeUnifiedPayLogoMode(String raw) {
        if (raw == null || raw.isBlank()) {
            return "FOLLOW_WEB";
        }
        String u = raw.trim().toUpperCase(java.util.Locale.ROOT);
        if ("FOLLOW_HQ".equals(u) || "HQ".equals(u) || "FOLLOW_WEB".equals(u) || "WEB".equals(u)) {
            return "FOLLOW_HQ".equals(u) || "HQ".equals(u) ? "FOLLOW_WEB" : "FOLLOW_WEB";
        }
        if ("DEFAULT".equals(u) || "HTML".equals(u) || "ACTIVE".equals(u) || "DISABLED".equals(u)) {
            return u;
        }
        return "FOLLOW_WEB";
    }

    private static String normalizeUnifiedPayYn(String raw, String fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        String u = raw.trim().toUpperCase(java.util.Locale.ROOT);
        if ("N".equals(u) || "NO".equals(u) || "DISABLED".equals(u)) {
            return "N";
        }
        return "Y";
    }

    private static String normalizeUnifiedPayShowYn(String raw) {
        if (raw == null || raw.isBlank()) {
            return "FOLLOW_WEB";
        }
        String u = raw.trim().toUpperCase(java.util.Locale.ROOT);
        if ("Y".equals(u) || "YES".equals(u) || "ACTIVE".equals(u)) {
            return "Y";
        }
        if ("N".equals(u) || "NO".equals(u) || "DISABLED".equals(u)) {
            return "N";
        }
        return "FOLLOW_WEB";
    }
    private static String normalizeCryptoSubtitleMode(String raw) {
        if (raw == null || raw.isBlank()) {
            return "FOLLOW_HQ";
        }
        String u = raw.trim().toUpperCase(java.util.Locale.ROOT);
        if ("FOLLOW_HQ".equals(u) || "HQ".equals(u)) {
            return "FOLLOW_HQ";
        }
        if ("DISABLED".equals(u) || "N".equals(u) || "OFF".equals(u)) {
            return "DISABLED";
        }
        if ("ACTIVE".equals(u) || "Y".equals(u) || "ON".equals(u)) {
            return "ACTIVE";
        }
        /* 레거시 DEFAULT → 본사 기본 따름 */
        if ("DEFAULT".equals(u)) {
            return "FOLLOW_HQ";
        }
        return "FOLLOW_HQ";
    }
    private static String normalizeUnifiedSubtitleMode(String raw) {
        if (raw == null || raw.isBlank()) {
            return "FOLLOW_HQ";
        }
        String u = raw.trim().toUpperCase(java.util.Locale.ROOT);
        if ("FOLLOW_HQ".equals(u) || "HQ".equals(u)) {
            return "FOLLOW_HQ";
        }
        if ("DISABLED".equals(u) || "N".equals(u) || "OFF".equals(u)) {
            return "DISABLED";
        }
        if ("ACTIVE".equals(u) || "Y".equals(u) || "ON".equals(u)) {
            return "ACTIVE";
        }
        if ("DEFAULT".equals(u)) {
            return "DEFAULT";
        }
        return "FOLLOW_HQ";
    }
    private static String normalizeFollowHqActiveDisabled(String raw) {
        if (raw == null || raw.isBlank()) {
            return "FOLLOW_HQ";
        }
        String u = raw.trim().toUpperCase(java.util.Locale.ROOT);
        if ("DISABLED".equals(u) || "N".equals(u) || "OFF".equals(u)) {
            return "DISABLED";
        }
        if ("ACTIVE".equals(u) || "Y".equals(u) || "ON".equals(u)) {
            return "ACTIVE";
        }
        return "FOLLOW_HQ";
    }
    public String getWebPaymentHeaderHtmlTitle() { return webPaymentHeaderHtmlTitle; }
    public void setWebPaymentHeaderHtmlTitle(String webPaymentHeaderHtmlTitle) { this.webPaymentHeaderHtmlTitle = webPaymentHeaderHtmlTitle; }
    public String getWebPaymentHeaderSubtitleMode() { return webPaymentHeaderSubtitleMode; }
    public void setWebPaymentHeaderSubtitleMode(String webPaymentHeaderSubtitleMode) {
        this.webPaymentHeaderSubtitleMode = com.pg.urlpay.CheckoutHeaderSubtitleModeUtil.normalizeMerchantStored(webPaymentHeaderSubtitleMode);
    }
    public String getWebPaymentHeaderSubtitleText() { return webPaymentHeaderSubtitleText; }
    public void setWebPaymentHeaderSubtitleText(String webPaymentHeaderSubtitleText) { this.webPaymentHeaderSubtitleText = webPaymentHeaderSubtitleText; }
    public String getWebPaymentHeaderSubtitleTextI18n() { return webPaymentHeaderSubtitleTextI18n; }
    public void setWebPaymentHeaderSubtitleTextI18n(String webPaymentHeaderSubtitleTextI18n) {
        this.webPaymentHeaderSubtitleTextI18n = webPaymentHeaderSubtitleTextI18n;
    }

    public String getUrlPayCardInputMode() { return urlPayCardInputMode; }
    public void setUrlPayCardInputMode(String urlPayCardInputMode) {
        this.urlPayCardInputMode = com.pg.urlpay.UrlPayCardInputModeUtil.normalize(urlPayCardInputMode);
    }
    public String getUrlPayCardInputDisabledText() { return urlPayCardInputDisabledText; }
    public void setUrlPayCardInputDisabledText(String urlPayCardInputDisabledText) {
        this.urlPayCardInputDisabledText = urlPayCardInputDisabledText;
    }
    public String getUrlPayCardInputDisabledTextI18n() { return urlPayCardInputDisabledTextI18n; }
    public void setUrlPayCardInputDisabledTextI18n(String urlPayCardInputDisabledTextI18n) {
        this.urlPayCardInputDisabledTextI18n = urlPayCardInputDisabledTextI18n;
    }

    public String getUrlPayCheckoutMoveMode() { return urlPayCheckoutMoveMode; }
    public void setUrlPayCheckoutMoveMode(String urlPayCheckoutMoveMode) {
        this.urlPayCheckoutMoveMode = com.pg.urlpay.UrlPayCheckoutMoveModeUtil.normalizeMerchant(urlPayCheckoutMoveMode);
    }
    public String getUrlPayCheckoutMoveTargetType() { return urlPayCheckoutMoveTargetType; }
    public void setUrlPayCheckoutMoveTargetType(String urlPayCheckoutMoveTargetType) {
        this.urlPayCheckoutMoveTargetType = com.pg.urlpay.UrlPayCheckoutMoveTargetTypeUtil.normalize(urlPayCheckoutMoveTargetType);
    }
    public String getUrlPayCheckoutMoveTarget() { return urlPayCheckoutMoveTarget; }
    public void setUrlPayCheckoutMoveTarget(String urlPayCheckoutMoveTarget) {
        this.urlPayCheckoutMoveTarget = urlPayCheckoutMoveTarget;
    }
    public String getUrlPayCheckoutMoveMessage() { return urlPayCheckoutMoveMessage; }
    public void setUrlPayCheckoutMoveMessage(String urlPayCheckoutMoveMessage) {
        this.urlPayCheckoutMoveMessage = urlPayCheckoutMoveMessage;
    }
    public String getUrlPayCheckoutMoveMessageI18n() { return urlPayCheckoutMoveMessageI18n; }
    public void setUrlPayCheckoutMoveMessageI18n(String urlPayCheckoutMoveMessageI18n) {
        this.urlPayCheckoutMoveMessageI18n = urlPayCheckoutMoveMessageI18n;
    }

    public String getUrlPayCheckoutMode() { return urlPayCheckoutMode; }
    public void setUrlPayCheckoutMode(String urlPayCheckoutMode) {
        this.urlPayCheckoutMode = urlPayCheckoutMode != null && !urlPayCheckoutMode.isBlank()
                ? urlPayCheckoutMode.trim().toUpperCase(java.util.Locale.ROOT) : "STANDARD";
    }

    public String getUrlPayProductNameUseYn() { return urlPayProductNameUseYn; }
    public void setUrlPayProductNameUseYn(String urlPayProductNameUseYn) {
        this.urlPayProductNameUseYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(urlPayProductNameUseYn);
    }

    public String getUrlPayCompanyNameShowYn() { return urlPayCompanyNameShowYn; }
    public void setUrlPayCompanyNameShowYn(String urlPayCompanyNameShowYn) {
        this.urlPayCompanyNameShowYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(urlPayCompanyNameShowYn);
    }

    public String getUrlPayLangMenuUseYn() { return urlPayLangMenuUseYn; }
    public void setUrlPayLangMenuUseYn(String urlPayLangMenuUseYn) {
        this.urlPayLangMenuUseYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(urlPayLangMenuUseYn);
    }
    public String getCheckoutContactRememberMode() { return checkoutContactRememberMode; }
    public void setCheckoutContactRememberMode(String checkoutContactRememberMode) {
        this.checkoutContactRememberMode = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(checkoutContactRememberMode);
    }

    public String getUrlPayShippingAddressUseYn() { return urlPayShippingAddressUseYn; }
    public void setUrlPayShippingAddressUseYn(String urlPayShippingAddressUseYn) {
        this.urlPayShippingAddressUseYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(urlPayShippingAddressUseYn);
    }

    public String getUrlPayBuyerEmailUseYn() { return urlPayBuyerEmailUseYn; }
    public void setUrlPayBuyerEmailUseYn(String v) {
        this.urlPayBuyerEmailUseYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(v);
    }
    public String getUrlPayBuyerCountryUseYn() { return urlPayBuyerCountryUseYn; }
    public void setUrlPayBuyerCountryUseYn(String v) {
        this.urlPayBuyerCountryUseYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(v);
    }
    public String getUrlPayBuyerPhoneUseYn() { return urlPayBuyerPhoneUseYn; }
    public void setUrlPayBuyerPhoneUseYn(String v) {
        this.urlPayBuyerPhoneUseYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(v);
    }
    public String getUrlPayBuyerNameUseYn() { return urlPayBuyerNameUseYn; }
    public void setUrlPayBuyerNameUseYn(String v) {
        this.urlPayBuyerNameUseYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(v);
    }

    public String getApiBuyerNameUseYn() { return apiBuyerNameUseYn; }
    public void setApiBuyerNameUseYn(String v) {
        this.apiBuyerNameUseYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(v);
    }

    public String getUrlPayOrderNoShowYn() { return urlPayOrderNoShowYn; }
    public void setUrlPayOrderNoShowYn(String v) {
        this.urlPayOrderNoShowYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(v);
    }

    public String getPgBuyerEmailAttestYn() { return pgBuyerEmailAttestYn; }
    public void setPgBuyerEmailAttestYn(String v) {
        this.pgBuyerEmailAttestYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(v);
    }

    public String getOutboundWebhookSignYn() { return outboundWebhookSignYn; }
    public void setOutboundWebhookSignYn(String v) {
        this.outboundWebhookSignYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(v);
    }

    public String getOutboundWebhookSignSecret() { return outboundWebhookSignSecret; }
    public void setOutboundWebhookSignSecret(String outboundWebhookSignSecret) {
        this.outboundWebhookSignSecret = outboundWebhookSignSecret;
    }

    public Long getUrlPayCheckoutFieldPresetId() { return urlPayCheckoutFieldPresetId; }
    public void setUrlPayCheckoutFieldPresetId(Long urlPayCheckoutFieldPresetId) {
        this.urlPayCheckoutFieldPresetId = urlPayCheckoutFieldPresetId;
    }

    public String getUrlPayInputMode() { return urlPayInputMode; }
    public void setUrlPayInputMode(String urlPayInputMode) {
        this.urlPayInputMode = com.pg.urlpay.UrlPayInputModeUtil.normalizeMerchantStored(urlPayInputMode);
    }
    public String getUrlPayCardExpiryMode() { return urlPayCardExpiryMode; }
    public void setUrlPayCardExpiryMode(String urlPayCardExpiryMode) {
        this.urlPayCardExpiryMode = com.pg.urlpay.UrlPayCardExpiryModeUtil.normalizeMerchantStored(urlPayCardExpiryMode);
    }

    public String getCardAuthMode() { return cardAuthMode; }
    public void setCardAuthMode(String cardAuthMode) {
        this.cardAuthMode = com.pg.urlpay.CardAuthModeUtil.normalizeMerchantStored(cardAuthMode);
    }

    public String getApiUrlPayCheckoutMode() { return apiUrlPayCheckoutMode; }
    public void setApiUrlPayCheckoutMode(String apiUrlPayCheckoutMode) {
        this.apiUrlPayCheckoutMode = com.pg.urlpay.UrlPayCheckoutModeUtil.normalize(apiUrlPayCheckoutMode);
    }
    public String getApiJpaySubscriptionUseYn() { return apiJpaySubscriptionUseYn; }
    public void setApiJpaySubscriptionUseYn(String apiJpaySubscriptionUseYn) {
        this.apiJpaySubscriptionUseYn = apiJpaySubscriptionUseYn != null && "Y".equalsIgnoreCase(apiJpaySubscriptionUseYn.trim()) ? "Y" : "N";
    }

    public String getApiBrokerInlineUseYn() { return apiBrokerInlineUseYn; }
    public void setApiBrokerInlineUseYn(String apiBrokerInlineUseYn) {
        this.apiBrokerInlineUseYn = apiBrokerInlineUseYn != null && "Y".equalsIgnoreCase(apiBrokerInlineUseYn.trim()) ? "Y" : "N";
    }

    public String getApiBrokerRedirectUseYn() { return apiBrokerRedirectUseYn; }
    public void setApiBrokerRedirectUseYn(String apiBrokerRedirectUseYn) {
        this.apiBrokerRedirectUseYn = apiBrokerRedirectUseYn != null && "Y".equalsIgnoreCase(apiBrokerRedirectUseYn.trim()) ? "Y" : "N";
    }

    public String getSimpleQrCheckoutUseYn() { return simpleQrCheckoutUseYn; }
    public void setSimpleQrCheckoutUseYn(String simpleQrCheckoutUseYn) {
        this.simpleQrCheckoutUseYn = simpleQrCheckoutUseYn != null && "Y".equalsIgnoreCase(simpleQrCheckoutUseYn.trim()) ? "Y" : "N";
    }

    public String getSimpleQrShowOrderNoYn() { return simpleQrShowOrderNoYn; }
    public void setSimpleQrShowOrderNoYn(String v) {
        this.simpleQrShowOrderNoYn = v != null && "Y".equalsIgnoreCase(v.trim()) ? "Y" : "N";
    }
    public String getSimpleQrShowProductYn() { return simpleQrShowProductYn; }
    public void setSimpleQrShowProductYn(String v) {
        this.simpleQrShowProductYn = v != null && "Y".equalsIgnoreCase(v.trim()) ? "Y" : "N";
    }
    public String getSimpleQrShowNameYn() { return simpleQrShowNameYn; }
    public void setSimpleQrShowNameYn(String v) {
        this.simpleQrShowNameYn = v != null && "Y".equalsIgnoreCase(v.trim()) ? "Y" : "N";
    }
    public String getSimpleQrShowEmailYn() { return simpleQrShowEmailYn; }
    public void setSimpleQrShowEmailYn(String v) {
        this.simpleQrShowEmailYn = v != null && "Y".equalsIgnoreCase(v.trim()) ? "Y" : "N";
    }
    public String getSimpleQrShowPhoneYn() { return simpleQrShowPhoneYn; }
    public void setSimpleQrShowPhoneYn(String v) {
        this.simpleQrShowPhoneYn = v != null && "Y".equalsIgnoreCase(v.trim()) ? "Y" : "N";
    }

    public String getSimplePayLogoMode() { return simplePayLogoMode; }
    public void setSimplePayLogoMode(String v) {
        this.simplePayLogoMode = com.pg.urlpay.SimplePayBrandModeUtil.normalizeLogoMerchantStored(v);
    }
    public String getSimplePayLogoUrl() { return simplePayLogoUrl; }
    public void setSimplePayLogoUrl(String v) { this.simplePayLogoUrl = v; }
    public String getSimplePayHtmlTitle() { return simplePayHtmlTitle; }
    public void setSimplePayHtmlTitle(String v) { this.simplePayHtmlTitle = v; }
    public String getSimplePayBrandSubMode() { return simplePayBrandSubMode; }
    public void setSimplePayBrandSubMode(String v) {
        this.simplePayBrandSubMode = com.pg.urlpay.SimplePayBrandModeUtil.normalizeSubMerchantStored(v);
    }
    public String getSimplePayBrandSubText() { return simplePayBrandSubText; }
    public void setSimplePayBrandSubText(String v) { this.simplePayBrandSubText = v; }
    public String getSimplePayBrandSubTextI18n() { return simplePayBrandSubTextI18n; }
    public void setSimplePayBrandSubTextI18n(String v) { this.simplePayBrandSubTextI18n = v; }

    public String getSimplePayCheckoutLeadMode() { return simplePayCheckoutLeadMode; }
    public void setSimplePayCheckoutLeadMode(String v) {
        this.simplePayCheckoutLeadMode = com.pg.urlpay.SimplePayCheckoutCopyModeUtil.normalizeMerchantStored(v);
    }
    public String getSimplePayCheckoutLeadText() { return simplePayCheckoutLeadText; }
    public void setSimplePayCheckoutLeadText(String v) { this.simplePayCheckoutLeadText = v; }
    public String getSimplePayCheckoutLeadTextI18n() { return simplePayCheckoutLeadTextI18n; }
    public void setSimplePayCheckoutLeadTextI18n(String v) { this.simplePayCheckoutLeadTextI18n = v; }
    public String getSimplePayCheckoutHintMode() { return simplePayCheckoutHintMode; }
    public void setSimplePayCheckoutHintMode(String v) {
        this.simplePayCheckoutHintMode = com.pg.urlpay.SimplePayCheckoutCopyModeUtil.normalizeMerchantStored(v);
    }
    public String getSimplePayCheckoutHintText() { return simplePayCheckoutHintText; }
    public void setSimplePayCheckoutHintText(String v) { this.simplePayCheckoutHintText = v; }
    public String getSimplePayCheckoutHintTextI18n() { return simplePayCheckoutHintTextI18n; }
    public void setSimplePayCheckoutHintTextI18n(String v) { this.simplePayCheckoutHintTextI18n = v; }
    public String getSimplePayCheckoutAutoMode() { return simplePayCheckoutAutoMode; }
    public void setSimplePayCheckoutAutoMode(String v) {
        this.simplePayCheckoutAutoMode = com.pg.urlpay.SimplePayCheckoutCopyModeUtil.normalizeMerchantStored(v);
    }
    public String getSimplePayCheckoutAutoText() { return simplePayCheckoutAutoText; }
    public void setSimplePayCheckoutAutoText(String v) { this.simplePayCheckoutAutoText = v; }
    public String getSimplePayCheckoutAutoTextI18n() { return simplePayCheckoutAutoTextI18n; }
    public void setSimplePayCheckoutAutoTextI18n(String v) { this.simplePayCheckoutAutoTextI18n = v; }

    public String getRedirectCheckoutLeadMode() { return redirectCheckoutLeadMode; }
    public void setRedirectCheckoutLeadMode(String redirectCheckoutLeadMode) {
        this.redirectCheckoutLeadMode = com.pg.urlpay.RedirectCheckoutCopyModeUtil.normalizeMerchantStored(redirectCheckoutLeadMode);
    }
    public String getRedirectCheckoutLeadText() { return redirectCheckoutLeadText; }
    public void setRedirectCheckoutLeadText(String redirectCheckoutLeadText) {
        this.redirectCheckoutLeadText = redirectCheckoutLeadText;
    }
    public String getRedirectCheckoutLeadTextI18n() { return redirectCheckoutLeadTextI18n; }
    public void setRedirectCheckoutLeadTextI18n(String redirectCheckoutLeadTextI18n) {
        this.redirectCheckoutLeadTextI18n = redirectCheckoutLeadTextI18n;
    }
    public String getRedirectCheckoutHintMode() { return redirectCheckoutHintMode; }
    public void setRedirectCheckoutHintMode(String redirectCheckoutHintMode) {
        this.redirectCheckoutHintMode = com.pg.urlpay.RedirectCheckoutCopyModeUtil.normalizeMerchantStored(redirectCheckoutHintMode);
    }
    public String getRedirectCheckoutHintText() { return redirectCheckoutHintText; }
    public void setRedirectCheckoutHintText(String redirectCheckoutHintText) {
        this.redirectCheckoutHintText = redirectCheckoutHintText;
    }
    public String getRedirectCheckoutHintTextI18n() { return redirectCheckoutHintTextI18n; }
    public void setRedirectCheckoutHintTextI18n(String redirectCheckoutHintTextI18n) {
        this.redirectCheckoutHintTextI18n = redirectCheckoutHintTextI18n;
    }

    public String getApiWordpressUseYn() { return apiWordpressUseYn; }
    public void setApiWordpressUseYn(String apiWordpressUseYn) {
        this.apiWordpressUseYn = apiWordpressUseYn != null && "Y".equalsIgnoreCase(apiWordpressUseYn.trim()) ? "Y" : "N";
    }

    public String getSandboxUseYn() { return sandboxUseYn; }
    public void setSandboxUseYn(String sandboxUseYn) {
        this.sandboxUseYn = sandboxUseYn != null && "Y".equalsIgnoreCase(sandboxUseYn.trim()) ? "Y" : "N";
    }

    public String getMobileCheckoutMode() { return mobileCheckoutMode; }
    public void setMobileCheckoutMode(String mobileCheckoutMode) {
        if (mobileCheckoutMode == null || mobileCheckoutMode.isBlank()) {
            this.mobileCheckoutMode = null;
            return;
        }
        this.mobileCheckoutMode = com.pg.urlpay.MobileCheckoutModeUtil.normalizeMerchantOverride(mobileCheckoutMode);
    }

    public String getJpayCheckoutFieldMode() { return jpayCheckoutFieldMode; }
    public void setJpayCheckoutFieldMode(String jpayCheckoutFieldMode) {
        this.jpayCheckoutFieldMode = com.pg.urlpay.JpayCheckoutFieldModeUtil.normalizeMerchantOverride(jpayCheckoutFieldMode);
    }
    public String getJpayPhoneDialCodeYn() { return jpayPhoneDialCodeYn; }
    public void setJpayPhoneDialCodeYn(String jpayPhoneDialCodeYn) {
        this.jpayPhoneDialCodeYn = com.pg.urlpay.JpayPhoneDialCodeUtil.normalizeMerchantOverride(jpayPhoneDialCodeYn);
    }

    public String getChatbotUrlPayCheckoutMode() { return chatbotUrlPayCheckoutMode; }
    public void setChatbotUrlPayCheckoutMode(String chatbotUrlPayCheckoutMode) {
        this.chatbotUrlPayCheckoutMode = com.pg.urlpay.UrlPayCheckoutModeUtil.normalize(chatbotUrlPayCheckoutMode);
    }
    public String getChatbotPaymentUseYn() { return chatbotPaymentUseYn; }
    public void setChatbotPaymentUseYn(String chatbotPaymentUseYn) { this.chatbotPaymentUseYn = chatbotPaymentUseYn; }

    public String getChatbotCommerceHoldYn() {
        return chatbotCommerceHoldYn;
    }

    public void setChatbotCommerceHoldYn(String chatbotCommerceHoldYn) {
        this.chatbotCommerceHoldYn = chatbotCommerceHoldYn != null ? chatbotCommerceHoldYn : "N";
    }

    public Integer getChatbotProductSlotLimit() { return chatbotProductSlotLimit; }
    public void setChatbotProductSlotLimit(Integer chatbotProductSlotLimit) {
        this.chatbotProductSlotLimit = chatbotProductSlotLimit;
    }

    public Integer getChatbotProductSlotLimitPending() {
        return chatbotProductSlotLimitPending;
    }

    public void setChatbotProductSlotLimitPending(Integer chatbotProductSlotLimitPending) {
        this.chatbotProductSlotLimitPending = chatbotProductSlotLimitPending;
    }

    public String getChatbotProductSlotPendingApplyYm() {
        return chatbotProductSlotPendingApplyYm;
    }

    public void setChatbotProductSlotPendingApplyYm(String chatbotProductSlotPendingApplyYm) {
        this.chatbotProductSlotPendingApplyYm = chatbotProductSlotPendingApplyYm;
    }

    public String getChatbotKbCompanyNm() { return chatbotKbCompanyNm; }
    public void setChatbotKbCompanyNm(String chatbotKbCompanyNm) { this.chatbotKbCompanyNm = chatbotKbCompanyNm; }
    public String getChatbotKbAddr() { return chatbotKbAddr; }
    public void setChatbotKbAddr(String chatbotKbAddr) { this.chatbotKbAddr = chatbotKbAddr; }
    public String getChatbotKbTel() { return chatbotKbTel; }
    public void setChatbotKbTel(String chatbotKbTel) { this.chatbotKbTel = chatbotKbTel; }
    public String getChatbotKbEmail() { return chatbotKbEmail; }
    public void setChatbotKbEmail(String chatbotKbEmail) { this.chatbotKbEmail = chatbotKbEmail; }
    public String getChatbotKbContactNm() { return chatbotKbContactNm; }
    public void setChatbotKbContactNm(String chatbotKbContactNm) { this.chatbotKbContactNm = chatbotKbContactNm; }
    public String getChatbotKbIntro() { return chatbotKbIntro; }
    public void setChatbotKbIntro(String chatbotKbIntro) { this.chatbotKbIntro = chatbotKbIntro; }
    public String getChatbotKbProductDesc() { return chatbotKbProductDesc; }
    public void setChatbotKbProductDesc(String chatbotKbProductDesc) { this.chatbotKbProductDesc = chatbotKbProductDesc; }
    public String getChatbotKbWelcomeHint() { return chatbotKbWelcomeHint; }
    public void setChatbotKbWelcomeHint(String chatbotKbWelcomeHint) { this.chatbotKbWelcomeHint = chatbotKbWelcomeHint; }
    public String getChatbotOperationMode() { return chatbotOperationMode; }
    public void setChatbotOperationMode(String chatbotOperationMode) { this.chatbotOperationMode = chatbotOperationMode; }

    public String getChatbotMerchantVertical() {
        return chatbotMerchantVertical;
    }

    public void setChatbotMerchantVertical(String chatbotMerchantVertical) {
        this.chatbotMerchantVertical = chatbotMerchantVertical != null ? chatbotMerchantVertical : "GENERAL_SALE";
    }

    public String getChatbotMerchantVerticalNotes() {
        return chatbotMerchantVerticalNotes;
    }

    public void setChatbotMerchantVerticalNotes(String chatbotMerchantVerticalNotes) {
        this.chatbotMerchantVerticalNotes = chatbotMerchantVerticalNotes;
    }

    public String getChatbotOrderSheetUiJson() {
        return chatbotOrderSheetUiJson;
    }

    public void setChatbotOrderSheetUiJson(String chatbotOrderSheetUiJson) {
        this.chatbotOrderSheetUiJson = chatbotOrderSheetUiJson;
    }

    public Integer getChatbotReservationSlotMinutes() {
        return chatbotReservationSlotMinutes;
    }

    public void setChatbotReservationSlotMinutes(Integer chatbotReservationSlotMinutes) {
        this.chatbotReservationSlotMinutes = chatbotReservationSlotMinutes;
    }

    public String getChatbotReservationZoneId() {
        return chatbotReservationZoneId;
    }

    public void setChatbotReservationZoneId(String chatbotReservationZoneId) {
        this.chatbotReservationZoneId = chatbotReservationZoneId;
    }

    public String getChatbotHeaderLogoUrl() { return chatbotHeaderLogoUrl; }
    public void setChatbotHeaderLogoUrl(String chatbotHeaderLogoUrl) { this.chatbotHeaderLogoUrl = chatbotHeaderLogoUrl; }
    public Long getChatbotAdminUserId() { return chatbotAdminUserId; }
    public void setChatbotAdminUserId(Long chatbotAdminUserId) { this.chatbotAdminUserId = chatbotAdminUserId; }

    public String getChatbotCatalogListingGrant() {
        return chatbotCatalogListingGrant;
    }

    public void setChatbotCatalogListingGrant(String chatbotCatalogListingGrant) {
        this.chatbotCatalogListingGrant = chatbotCatalogListingGrant;
    }

    public String getChatbotCatalogListingEnabled() {
        return chatbotCatalogListingEnabled;
    }

    public void setChatbotCatalogListingEnabled(String chatbotCatalogListingEnabled) {
        this.chatbotCatalogListingEnabled = chatbotCatalogListingEnabled;
    }

    public Integer getChatbotMaxProductImagesGrant() {
        return chatbotMaxProductImagesGrant;
    }

    public void setChatbotMaxProductImagesGrant(Integer chatbotMaxProductImagesGrant) {
        this.chatbotMaxProductImagesGrant = chatbotMaxProductImagesGrant;
    }

    public String getChatbotPromotionShelfMode() {
        return chatbotPromotionShelfMode;
    }

    public void setChatbotPromotionShelfMode(String chatbotPromotionShelfMode) {
        this.chatbotPromotionShelfMode = chatbotPromotionShelfMode != null ? chatbotPromotionShelfMode : "PROMOTION";
    }

    public Integer getChatbotPromotionRotateSeconds() {
        return chatbotPromotionRotateSeconds;
    }

    public void setChatbotPromotionRotateSeconds(Integer chatbotPromotionRotateSeconds) {
        this.chatbotPromotionRotateSeconds = chatbotPromotionRotateSeconds != null ? chatbotPromotionRotateSeconds : 30;
    }

    public String getUrlPayAlertEmailYn() { return urlPayAlertEmailYn; }
    public void setUrlPayAlertEmailYn(String urlPayAlertEmailYn) { this.urlPayAlertEmailYn = urlPayAlertEmailYn; }
    public String getUrlPayLineNotifyToken() { return urlPayLineNotifyToken; }
    public void setUrlPayLineNotifyToken(String urlPayLineNotifyToken) { this.urlPayLineNotifyToken = urlPayLineNotifyToken; }
    public String getReceiptEmailFollowHqYn() { return receiptEmailFollowHqYn; }
    public void setReceiptEmailFollowHqYn(String receiptEmailFollowHqYn) { this.receiptEmailFollowHqYn = receiptEmailFollowHqYn; }
    public String getReceiptEmailUseYn() { return receiptEmailUseYn; }
    public void setReceiptEmailUseYn(String receiptEmailUseYn) { this.receiptEmailUseYn = receiptEmailUseYn; }
    public String getSplitPayEnabledYn() { return splitPayEnabledYn; }
    public void setSplitPayEnabledYn(String splitPayEnabledYn) { this.splitPayEnabledYn = splitPayEnabledYn != null && "Y".equalsIgnoreCase(splitPayEnabledYn.trim()) ? "Y" : "N"; }
    public String getSplitPayContractCancelYn() { return splitPayContractCancelYn; }
    public void setSplitPayContractCancelYn(String splitPayContractCancelYn) {
        this.splitPayContractCancelYn = com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeStored(splitPayContractCancelYn);
    }
    public String getSplitPayIntervalMonthYn() { return splitPayIntervalMonthYn; }
    public void setSplitPayIntervalMonthYn(String splitPayIntervalMonthYn) { this.splitPayIntervalMonthYn = splitPayIntervalMonthYn != null && "Y".equalsIgnoreCase(splitPayIntervalMonthYn.trim()) ? "Y" : "N"; }
    public String getSplitPayIntervalDayYn() { return splitPayIntervalDayYn; }
    public void setSplitPayIntervalDayYn(String splitPayIntervalDayYn) { this.splitPayIntervalDayYn = splitPayIntervalDayYn != null && "Y".equalsIgnoreCase(splitPayIntervalDayYn.trim()) ? "Y" : "N"; }
    public Integer getSplitPayDayIntervalDays() { return splitPayDayIntervalDays; }
    public void setSplitPayDayIntervalDays(Integer splitPayDayIntervalDays) { this.splitPayDayIntervalDays = splitPayDayIntervalDays != null && splitPayDayIntervalDays > 0 ? splitPayDayIntervalDays : 10; }
    public Integer getSplitPayMonthIntervalMonths() { return splitPayMonthIntervalMonths; }
    public void setSplitPayMonthIntervalMonths(Integer splitPayMonthIntervalMonths) {
        this.splitPayMonthIntervalMonths = splitPayMonthIntervalMonths != null && splitPayMonthIntervalMonths > 0
                ? splitPayMonthIntervalMonths : 1;
    }
    public String getSplitPayFirstPayMode() { return splitPayFirstPayMode; }
    public void setSplitPayFirstPayMode(String splitPayFirstPayMode) {
        this.splitPayFirstPayMode = splitPayFirstPayMode != null && "LINK".equalsIgnoreCase(splitPayFirstPayMode.trim()) ? "LINK" : "IMMEDIATE";
    }
    public String getSplitPayIntervalMultiYn() { return splitPayIntervalMultiYn; }
    public void setSplitPayIntervalMultiYn(String splitPayIntervalMultiYn) {
        this.splitPayIntervalMultiYn = splitPayIntervalMultiYn != null && "Y".equalsIgnoreCase(splitPayIntervalMultiYn.trim()) ? "Y" : "N";
    }
    public Integer getSplitPayMultiMaxMonths() { return splitPayMultiMaxMonths; }
    public void setSplitPayMultiMaxMonths(Integer splitPayMultiMaxMonths) {
        int v = splitPayMultiMaxMonths != null ? splitPayMultiMaxMonths : 6;
        this.splitPayMultiMaxMonths = (v == 3 || v == 5 || v == 6 || v == 12) ? v : 6;
    }
    public String getSplitPayHeaderLogoMode() { return splitPayHeaderLogoMode; }
    public void setSplitPayHeaderLogoMode(String splitPayHeaderLogoMode) {
        this.splitPayHeaderLogoMode = splitPayHeaderLogoMode;
    }
    public String getSplitPayHeaderLogoUrl() { return splitPayHeaderLogoUrl; }
    public void setSplitPayHeaderLogoUrl(String splitPayHeaderLogoUrl) { this.splitPayHeaderLogoUrl = splitPayHeaderLogoUrl; }
    public String getSplitPayHeaderHtmlTitle() { return splitPayHeaderHtmlTitle; }
    public void setSplitPayHeaderHtmlTitle(String splitPayHeaderHtmlTitle) { this.splitPayHeaderHtmlTitle = splitPayHeaderHtmlTitle; }
    public String getSplitPayHeaderSubtitleMode() { return splitPayHeaderSubtitleMode; }
    public void setSplitPayHeaderSubtitleMode(String splitPayHeaderSubtitleMode) {
        this.splitPayHeaderSubtitleMode = splitPayHeaderSubtitleMode;
    }
    public String getSplitPayHeaderSubtitleText() { return splitPayHeaderSubtitleText; }
    public void setSplitPayHeaderSubtitleText(String splitPayHeaderSubtitleText) {
        this.splitPayHeaderSubtitleText = splitPayHeaderSubtitleText;
    }
    public String getSplitPayLangMenuUseYn() { return splitPayLangMenuUseYn; }
    public void setSplitPayLangMenuUseYn(String splitPayLangMenuUseYn) {
        this.splitPayLangMenuUseYn = splitPayLangMenuUseYn != null && "Y".equalsIgnoreCase(splitPayLangMenuUseYn.trim()) ? "Y" : "N";
    }
    public String getBaseCurrency() { return baseCurrency; }
    public void setBaseCurrency(String baseCurrency) { this.baseCurrency = baseCurrency; }
    public Integer getTerminalCountTerminal() { return terminalCountTerminal; }
    public void setTerminalCountTerminal(Integer terminalCountTerminal) { this.terminalCountTerminal = terminalCountTerminal; }
    public Integer getTerminalCountWeb() { return terminalCountWeb; }
    public void setTerminalCountWeb(Integer terminalCountWeb) { this.terminalCountWeb = terminalCountWeb; }
    public String getRegionalSettings() { return regionalSettings; }
    public void setRegionalSettings(String regionalSettings) { this.regionalSettings = regionalSettings; }
    public String getPayFollowMerchantUseYn() { return payFollowMerchantUseYn; }
    public void setPayFollowMerchantUseYn(String payFollowMerchantUseYn) { this.payFollowMerchantUseYn = payFollowMerchantUseYn; }
    public String getPayFollowAutoVoidYn() { return payFollowAutoVoidYn; }
    public void setPayFollowAutoVoidYn(String payFollowAutoVoidYn) { this.payFollowAutoVoidYn = payFollowAutoVoidYn; }
    public String getPayFollowEmailVoidYn() { return payFollowEmailVoidYn; }
    public void setPayFollowEmailVoidYn(String payFollowEmailVoidYn) { this.payFollowEmailVoidYn = payFollowEmailVoidYn; }
    public String getPayFollowAutoRefundYn() { return payFollowAutoRefundYn; }
    public void setPayFollowAutoRefundYn(String payFollowAutoRefundYn) { this.payFollowAutoRefundYn = payFollowAutoRefundYn; }
    public String getPayFollowForceRefundYn() { return payFollowForceRefundYn; }
    public void setPayFollowForceRefundYn(String payFollowForceRefundYn) { this.payFollowForceRefundYn = payFollowForceRefundYn; }
    public String getPayFollowManualVoidYn() { return payFollowManualVoidYn; }
    public void setPayFollowManualVoidYn(String payFollowManualVoidYn) { this.payFollowManualVoidYn = payFollowManualVoidYn; }
    public String getPayFollowManualRefundYn() { return payFollowManualRefundYn; }
    public void setPayFollowManualRefundYn(String payFollowManualRefundYn) { this.payFollowManualRefundYn = payFollowManualRefundYn; }
    public String getCardRiskPolicyMode() { return cardRiskPolicyMode; }
    public void setCardRiskPolicyMode(String cardRiskPolicyMode) { this.cardRiskPolicyMode = cardRiskPolicyMode; }
    public Integer getCardRiskTier1Hours() { return cardRiskTier1Hours; }
    public void setCardRiskTier1Hours(Integer cardRiskTier1Hours) { this.cardRiskTier1Hours = cardRiskTier1Hours; }
    public Integer getCardRiskTier1Min() { return cardRiskTier1Min; }
    public void setCardRiskTier1Min(Integer cardRiskTier1Min) { this.cardRiskTier1Min = cardRiskTier1Min; }
    public Integer getCardRiskTier2Hours() { return cardRiskTier2Hours; }
    public void setCardRiskTier2Hours(Integer cardRiskTier2Hours) { this.cardRiskTier2Hours = cardRiskTier2Hours; }
    public Integer getCardRiskTier2Min() { return cardRiskTier2Min; }
    public void setCardRiskTier2Min(Integer cardRiskTier2Min) { this.cardRiskTier2Min = cardRiskTier2Min; }
    public Integer getCardRiskTier3Hours() { return cardRiskTier3Hours; }
    public void setCardRiskTier3Hours(Integer cardRiskTier3Hours) { this.cardRiskTier3Hours = cardRiskTier3Hours; }
    public Integer getCardRiskTier3Min() { return cardRiskTier3Min; }
    public void setCardRiskTier3Min(Integer cardRiskTier3Min) { this.cardRiskTier3Min = cardRiskTier3Min; }
    public Integer getCardRiskTier4Hours() { return cardRiskTier4Hours; }
    public void setCardRiskTier4Hours(Integer cardRiskTier4Hours) { this.cardRiskTier4Hours = cardRiskTier4Hours; }
    public Integer getCardRiskTier4Min() { return cardRiskTier4Min; }
    public void setCardRiskTier4Min(Integer cardRiskTier4Min) { this.cardRiskTier4Min = cardRiskTier4Min; }
    public Integer getCardRiskAutoBlacklistTier() { return cardRiskAutoBlacklistTier; }
    public void setCardRiskAutoBlacklistTier(Integer cardRiskAutoBlacklistTier) {
        this.cardRiskAutoBlacklistTier = cardRiskAutoBlacklistTier;
    }
    public String getCardRiskTrackPeriodPolicy() { return cardRiskTrackPeriodPolicy; }
    public void setCardRiskTrackPeriodPolicy(String cardRiskTrackPeriodPolicy) {
        this.cardRiskTrackPeriodPolicy = cardRiskTrackPeriodPolicy;
    }
    public String getCardRiskTrackPeriodMode() { return cardRiskTrackPeriodMode; }
    public void setCardRiskTrackPeriodMode(String cardRiskTrackPeriodMode) {
        this.cardRiskTrackPeriodMode = cardRiskTrackPeriodMode;
    }
    public Integer getCardRiskTrackPeriodValue() { return cardRiskTrackPeriodValue; }
    public void setCardRiskTrackPeriodValue(Integer cardRiskTrackPeriodValue) {
        this.cardRiskTrackPeriodValue = cardRiskTrackPeriodValue;
    }
    public String getCardRiskPresaleMode() { return cardRiskPresaleMode; }
    public void setCardRiskPresaleMode(String cardRiskPresaleMode) {
        this.cardRiskPresaleMode = cardRiskPresaleMode;
    }
    public String getBlockedCustomerNoticeMode() { return blockedCustomerNoticeMode; }
    public void setBlockedCustomerNoticeMode(String blockedCustomerNoticeMode) {
        this.blockedCustomerNoticeMode = blockedCustomerNoticeMode;
    }
    public String getCardRiskPresaleBuyerMismatchYn() { return cardRiskPresaleBuyerMismatchYn; }
    public void setCardRiskPresaleBuyerMismatchYn(String cardRiskPresaleBuyerMismatchYn) {
        this.cardRiskPresaleBuyerMismatchYn = cardRiskPresaleBuyerMismatchYn;
    }
    public String getCardRiskPresaleHolderNameYn() { return cardRiskPresaleHolderNameYn; }
    public void setCardRiskPresaleHolderNameYn(String cardRiskPresaleHolderNameYn) {
        this.cardRiskPresaleHolderNameYn = cardRiskPresaleHolderNameYn;
    }
    public String getCardRiskPresalePhoneInvalidYn() { return cardRiskPresalePhoneInvalidYn; }
    public void setCardRiskPresalePhoneInvalidYn(String cardRiskPresalePhoneInvalidYn) {
        this.cardRiskPresalePhoneInvalidYn = cardRiskPresalePhoneInvalidYn;
    }
    public String getCardRiskPresaleEmailInvalidYn() { return cardRiskPresaleEmailInvalidYn; }
    public void setCardRiskPresaleEmailInvalidYn(String cardRiskPresaleEmailInvalidYn) {
        this.cardRiskPresaleEmailInvalidYn = cardRiskPresaleEmailInvalidYn;
    }
    public String getCardRiskPresaleVelocityCardYn() { return cardRiskPresaleVelocityCardYn; }
    public void setCardRiskPresaleVelocityCardYn(String cardRiskPresaleVelocityCardYn) {
        this.cardRiskPresaleVelocityCardYn = cardRiskPresaleVelocityCardYn;
    }
    public String getCardRiskPresaleVelocityEmailYn() { return cardRiskPresaleVelocityEmailYn; }
    public void setCardRiskPresaleVelocityEmailYn(String cardRiskPresaleVelocityEmailYn) {
        this.cardRiskPresaleVelocityEmailYn = cardRiskPresaleVelocityEmailYn;
    }
    public String getCardRiskPresaleVelocityIpYn() { return cardRiskPresaleVelocityIpYn; }
    public void setCardRiskPresaleVelocityIpYn(String cardRiskPresaleVelocityIpYn) {
        this.cardRiskPresaleVelocityIpYn = cardRiskPresaleVelocityIpYn;
    }
    public Integer getCardRiskPresaleVelCardWinMin() { return cardRiskPresaleVelCardWinMin; }
    public void setCardRiskPresaleVelCardWinMin(Integer cardRiskPresaleVelCardWinMin) {
        this.cardRiskPresaleVelCardWinMin = cardRiskPresaleVelCardWinMin;
    }
    public Integer getCardRiskPresaleVelCardMax() { return cardRiskPresaleVelCardMax; }
    public void setCardRiskPresaleVelCardMax(Integer cardRiskPresaleVelCardMax) {
        this.cardRiskPresaleVelCardMax = cardRiskPresaleVelCardMax;
    }
    public Integer getCardRiskPresaleVelEmailWinMin() { return cardRiskPresaleVelEmailWinMin; }
    public void setCardRiskPresaleVelEmailWinMin(Integer cardRiskPresaleVelEmailWinMin) {
        this.cardRiskPresaleVelEmailWinMin = cardRiskPresaleVelEmailWinMin;
    }
    public Integer getCardRiskPresaleVelEmailMax() { return cardRiskPresaleVelEmailMax; }
    public void setCardRiskPresaleVelEmailMax(Integer cardRiskPresaleVelEmailMax) {
        this.cardRiskPresaleVelEmailMax = cardRiskPresaleVelEmailMax;
    }
    public Integer getCardRiskPresaleVelIpWinMin() { return cardRiskPresaleVelIpWinMin; }
    public void setCardRiskPresaleVelIpWinMin(Integer cardRiskPresaleVelIpWinMin) {
        this.cardRiskPresaleVelIpWinMin = cardRiskPresaleVelIpWinMin;
    }
    public Integer getCardRiskPresaleVelIpMax() { return cardRiskPresaleVelIpMax; }
    public void setCardRiskPresaleVelIpMax(Integer cardRiskPresaleVelIpMax) {
        this.cardRiskPresaleVelIpMax = cardRiskPresaleVelIpMax;
    }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

