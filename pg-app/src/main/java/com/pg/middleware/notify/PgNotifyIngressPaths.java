package com.pg.middleware.notify;

import java.util.Locale;

/**
 * PG·NOTI 등에서 호출하는 <strong>공개 노티 수신</strong> URL 경로 접두.
 * 레거시({@value com.pg.middleware.notify.PgNotifyIngressPaths#OPEN_PREFIX})와
 * 권장 미들웨어({@value com.pg.middleware.notify.PgNotifyIngressPaths#MIDDLEWARE_PREFIX})는 동일 핸들러를 씁니다.
 */
public final class PgNotifyIngressPaths {

    /** 레거시 베이스 — {@code …/api/open/pg-notify/{token}/…} */
    public static final String OPEN_PREFIX = "/api/open/pg-notify/";

    /** 권장 베이스 — {@code …/api/middleware/notify/v1/pg-notify/{token}/…} */
    public static final String MIDDLEWARE_PREFIX = "/api/middleware/notify/v1/pg-notify/";

    private PgNotifyIngressPaths() {
    }

    /**
     * @param publicBaseUrl 끝 슬래시 없이 트림된 공개 API 베이스
     * @param ingressToken  노티 환경 토큰
     */
    public static String buildIngressBase(String publicBaseUrl, String ingressToken) {
        String base = publicBaseUrl != null ? publicBaseUrl.trim().replaceAll("/+$", "") : "";
        String tok = ingressToken != null ? ingressToken.trim() : "";
        return base + MIDDLEWARE_PREFIX + tok;
    }

    public static String buildIngressBaseOpen(String publicBaseUrl, String ingressToken) {
        String base = publicBaseUrl != null ? publicBaseUrl.trim().replaceAll("/+$", "") : "";
        String tok = ingressToken != null ? ingressToken.trim() : "";
        return base + OPEN_PREFIX + tok;
    }

    /** 가맹점 결제통보 URL이 ICOPAY 노티 수신 경로를 가리키면 아웃바운드→인바운드 루프가 납니다. */
    public static boolean isIcopayNotifyIngressUrl(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }
        String lower = url.trim().toLowerCase(Locale.ROOT);
        return lower.contains(OPEN_PREFIX) || lower.contains(MIDDLEWARE_PREFIX);
    }

    /**
     * NOTI 구매자 Result 페이지({@code /noti/result/...}) — 브라우저 복귀용.
     * 가맹 서버 통보(JSON POST) 대상으로 쓰면 404·재시도 폭주가 납니다.
     */
    public static boolean isNotiBrowserResultUrl(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }
        String lower = url.trim().toLowerCase(Locale.ROOT);
        return lower.contains("/noti/result/");
    }

    /**
     * NOTI PG 웹훅 입구({@code /noti/ksnet}, {@code /noti/payso} 등) —
     * 업체 「수신통보 URL」에 고정 입구로 저장되지만, ICOPAY→가맹 직통 아웃바운드 대상이 아니다.
     * 여기에 서명(HMAC) POST 하면 PG 웹훅으로 재진입·본문 재직렬화로 raw-body 검증이 들쭉날쭉해진다.
     * 가맹 서버 통보는 NOTI 미러(릴레이)만 사용한다.
     */
    public static boolean isNotiPgWebhookIngressUrl(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }
        String lower = url.trim().toLowerCase(Locale.ROOT);
        if (isNotiBrowserResultUrl(lower)) {
            return false;
        }
        /* /noti/{slug} — slug 에 / 없음. result·api 제외 */
        int idx = lower.indexOf("/noti/");
        if (idx < 0) {
            return false;
        }
        String rest = lower.substring(idx + "/noti/".length());
        if (rest.isEmpty()) {
            return false;
        }
        if (rest.startsWith("result/") || rest.startsWith("api/") || rest.startsWith("callback/")) {
            return false;
        }
        int slash = rest.indexOf('/');
        String slug = slash < 0 ? rest : rest.substring(0, slash);
        if (slug.isEmpty() || slug.contains("?")) {
            slug = slug.contains("?") ? slug.substring(0, slug.indexOf('?')) : slug;
        }
        return !slug.isEmpty() && slug.indexOf('.') < 0;
    }

    /** 아웃바운드 가맹 통보로 보내면 안 되는 URL(루프·브라우저 Result·NOTI PG 입구). */
    public static boolean isForbiddenMerchantOutboundUrl(String url) {
        return isIcopayNotifyIngressUrl(url)
                || isNotiBrowserResultUrl(url)
                || isNotiPgWebhookIngressUrl(url);
    }
}
