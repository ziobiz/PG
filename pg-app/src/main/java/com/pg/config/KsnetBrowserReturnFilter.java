package com.pg.config;

import com.pg.util.KsnetBrowserReturnParams;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

/**
 * KSNET 3DS·모바일 복귀가 {@code /}·{@code /login*} 로 떨어질 때
 * {@code /api/pay/ksnet/browser-return} 으로 넘겨 서버 승인을 태운다.
 * POST 본문 파라미터는 쿼리로 실어 303 한다(리다이렉트 시 body 소실 방지).
 */
public class KsnetBrowserReturnFilter extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !looksLikeKsnetBrowserReturn(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String ctx = request.getContextPath() == null ? "" : request.getContextPath();
        StringBuilder loc = new StringBuilder(ctx).append("/api/pay/ksnet/browser-return");
        Map<String, String> all = KsnetBrowserReturnParams.allParams(request);
        boolean first = true;
        for (Map.Entry<String, String> e : all.entrySet()) {
            if (e.getKey() == null || e.getKey().isBlank()) {
                continue;
            }
            loc.append(first ? '?' : '&');
            first = false;
            loc.append(enc(e.getKey())).append('=').append(enc(e.getValue() != null ? e.getValue() : ""));
        }
        /* 우리 callback 에 심어 둔 orderNo 가 쿼리에만 있고 form 에 없을 수 있음 — 이미 all 에 포함 */
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", loc.toString());
    }

    static boolean looksLikeKsnetBrowserReturn(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        String uri = request.getRequestURI();
        String ctx = request.getContextPath() == null ? "" : request.getContextPath();
        String path = uri;
        if (!ctx.isEmpty() && uri != null && uri.startsWith(ctx)) {
            path = uri.substring(ctx.length());
        }
        if (path == null || path.isEmpty()) {
            path = "/";
        }
        String p = path.toLowerCase(Locale.ROOT);
        boolean targetPath = "/".equals(path)
                || "/login".equals(p)
                || "/login.html".equals(p)
                || "/index.html".equals(p)
                || "/main".equals(p);
        if (!targetPath) {
            return false;
        }
        String payKey = KsnetBrowserReturnParams.payKey(request);
        if (!payKey.isEmpty()) {
            return true;
        }
        String orderHint = KsnetBrowserReturnParams.first(request, "orderNumb", "orderNumber", "ordernumber", "ordno");
        String authYn = KsnetBrowserReturnParams.authYn(request);
        return !orderHint.isEmpty() && !authYn.isEmpty();
    }

    private static String enc(String s) {
        return URLEncoder.encode(s != null ? s : "", StandardCharsets.UTF_8);
    }
}
