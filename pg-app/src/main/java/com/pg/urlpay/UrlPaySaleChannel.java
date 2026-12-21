package com.pg.urlpay;

/**
 * URL 결제 승인 API 라우팅 — {@link com.pg.urlpay.UrlPaySaleDispatcher} 가 사용합니다.
 */
public enum UrlPaySaleChannel {

    /** ChillPay DirectCredit + CCD 토큰 ({@code POST /api/pay/chillpay/direct-credit}) */
    CHILLPAY_DIRECT_CREDIT,
    /** JPAY pay_index 서버 프록시 ({@code POST /api/pay/jpay/sale} 또는 통합 {@code /api/pay/url/sale}) */
    JPAY_INLINE_SALE,
    /** Eximbay 결제준비(ready→fgkey) 후 JS SDK 결제창 ({@code /api/pay/url/sale} → fgkey 반환) */
    EXIMBAY_READY_SALE,
    /** ElementPay initPayment — THB 카드·PromptPay ({@code /api/pay/url/sale}) */
    ELEMENTPAY_INIT_PAYMENT,
    /** ILK 카드 인라인 — RequestAuth/Payment ({@code /api/pay/url/sale} 또는 {@code /api/pay/ilk/sale}) */
    ILK_INLINE_SALE,
    /**
     * ox Merchant Hosted — 채널·결제창은 연결. Create Payment 실호출은 상세 스펙 전 보류.
     */
    OX_APPROVAL_PENDING,
    /** QXIPAY 카드 인라인 — token + charge ({@code /api/pay/url/sale} 또는 {@code /api/pay/qxipay/sale}) */
    QXIPAY_INLINE_SALE,
    /** OMSPAY HPP 리다이렉트 — order + card-payment → payment_url */
    OMSPAY_REDIRECT_SALE,
    /** Payso HPP 리다이렉트 — ui-payments → redirectUrl */
    PAYSO_REDIRECT_SALE,
    /** KSNET 해외 USD KSPAY.requestPay → payKey → recv_post.jsp 승인 ({@code /api/pay/url/sale} → requestPay 파라미터 반환) */
    KSNET_SDK_SALE,
    /** Tazapay Create Payin → client_token + embed ({@code /api/pay/url/sale}) */
    TAZAPAY_EMBED_SALE,
    /** Omise Omise.js token + Charge ({@code /api/pay/url/sale} 또는 {@code /api/pay/omise/sale}) */
    OMISE_INLINE_SALE,
    /** QBANG(큐뱅) QR — TK/QR/PL/OKAY */
    QBANG_QR_SALE,
    /** 아직 ICOPAY URL 승인 어댑터 미등록 */
    NOT_REGISTERED
}
