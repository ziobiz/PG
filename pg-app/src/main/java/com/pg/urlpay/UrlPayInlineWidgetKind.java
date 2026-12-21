package com.pg.urlpay;

/**
 * 공개 URL 결제 페이지 인라인 카드 UI 종류.
 * <p>프론트 {@code pay.html} / {@code jpay-pay.html} / 향후 PG 전용 페이지는
 * {@link UrlPayVendorCapabilityRegistry} 가 반환하는 값으로 분기합니다.
 */
public final class UrlPayInlineWidgetKind {

    /** ChillPay CCD 인라인 위젯 */
    public static final String CHILLPAY_CCD = "CHILLPAY_CCD";
    /** JPAY 서버 프록시 카드 폼({@code jpay-pay.html}) */
    public static final String JPAY_INLINE = "JPAY_INLINE";
    /** Eximbay JS SDK 결제창({@code eximbay-pay.html}) — 카드정보 미보유(호스티드) */
    public static final String EXIMBAY_SDK = "EXIMBAY_SDK";
    /** ElementPay THB 결제창({@code elementpay-pay.html}) — 카드·PromptPay */
    public static final String ELEMENTPAY_INLINE = "ELEMENTPAY_INLINE";
    /** ILK 카드 인라인({@code ilk-pay.html}) — 3DS/NONE3D */
    public static final String ILK_INLINE = "ILK_INLINE";
    /** ox 카드 인라인({@code ox-pay.html}) — 승인 API 연결 전 결제창 */
    public static final String OX_INLINE = "OX_INLINE";
    /** QXIPAY 카드 인라인({@code qxipay-pay.html}) — token + charge + 3DS */
    public static final String QXIPAY_INLINE = "QXIPAY_INLINE";
    /** OMSPAY HPP 리다이렉트({@code omspay-pay.html}) — 호스티드 결제창 */
    public static final String OMSPAY_REDIRECT = "OMSPAY_REDIRECT";
    /** Payso HPP 리다이렉트({@code payso-pay.html}) — ui-payments */
    public static final String PAYSO_REDIRECT = "PAYSO_REDIRECT";
    /** KSNET KSPAY JS SDK 결제창({@code ksnet-pay.html}) — 해외 USD 전용, 카드정보 미보유(호스티드) */
    public static final String KSNET_SDK = "KSNET_SDK";
    /** Tazapay 카드 embed({@code tazapay-pay.html}) — client_token */
    public static final String TAZAPAY_EMBED = "TAZAPAY_EMBED";
    /** Omise 카드 인라인({@code omise-pay.html}) — Omise.js token + Charge + 3DS */
    public static final String OMISE_INLINE = "OMISE_INLINE";
    /** QBANG QR({@code qbang-pay.html}) — 화면 QR + 폴링 */
    public static final String QBANG_QR = "QBANG_QR";
    /** 본사 REDIRECT 플로우 — 카드 인라인 없음 */
    public static final String REDIRECT_ONLY = "REDIRECT_ONLY";
    /** 인라인 미구현 — 안내 배너만 */
    public static final String UNSUPPORTED_INLINE = "UNSUPPORTED_INLINE";

    private UrlPayInlineWidgetKind() {
    }
}
