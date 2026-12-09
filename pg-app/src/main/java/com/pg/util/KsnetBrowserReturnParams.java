package com.pg.util;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * KSNET(WebFEP·모바일) 브라우저 복귀 파라미터 추출.
 * 모바일은 보통 {@code reCommConId}/{@code k.payKey} 를 callbackUrl 로 POST 한다.
 * <p>
 * payKey 이름 폴백({@code k.payKey} 등)은 {@link #payKey} 에만 적용한다.
 * orderNo·authYn 추출에 섞이면 승인키가 주문번호로 오인되어 NOT_FOUND 가 난다.
 */
public final class KsnetBrowserReturnParams {

    private KsnetBrowserReturnParams() {
    }

    public static String payKey(HttpServletRequest request) {
        String v = firstExact(request,
                "payKey", "paykey", "PAYKEY",
                "commConId", "commconid", "CommConId", "COMMCONID",
                "reCommConId", "recommconid", "ReCommConId", "RECOMMCONID",
                "sndReCommConId", "sndCommConId", "re_comm_con_id", "comm_con_id",
                "k.payKey", "k.PayKey", "k.commConId", "k.reCommConId");
        if (!v.isEmpty()) {
            return v;
        }
        return firstPayKeyAlias(request);
    }

    public static String orderNo(HttpServletRequest request) {
        /* payKey 폴백 금지 — k.payKey 값이 주문번호로 떨어지면 안 됨 */
        return firstExact(request,
                "orderNo", "order_no", "orderNumb", "orderNumber", "ordernumber", "ordno",
                "sndOrdernumber", "sndOrderNumber",
                "k.orderNumb", "k.orderNo", "k.ordno");
    }

    public static String authYn(HttpServletRequest request) {
        String v = firstExact(request, "authyn", "authYn", "auth_yn", "AuthYn", "k.authYn", "k.authyn");
        if (v.isEmpty()) {
            return "";
        }
        /* Y/N/X 만 인정 — 승인키·기타 긴 값이 authYn 으로 들어오면 무시 */
        String u = v.trim().toUpperCase(Locale.ROOT);
        if ("Y".equals(u) || "N".equals(u) || "X".equals(u) || "O".equals(u)) {
            return u;
        }
        return "";
    }

    /** 대소문자 무시 정확 매칭만. payKey 이름 폴백 없음. */
    public static String first(HttpServletRequest request, String... keys) {
        return firstExact(request, keys);
    }

    static String firstExact(HttpServletRequest request, String... keys) {
        if (request == null) {
            return "";
        }
        for (String k : keys) {
            String v = request.getParameter(k);
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        Map<String, String> all = allParams(request);
        for (String k : keys) {
            String want = k.toLowerCase(Locale.ROOT);
            for (Map.Entry<String, String> e : all.entrySet()) {
                if (e.getKey() != null && e.getKey().toLowerCase(Locale.ROOT).equals(want)
                        && e.getValue() != null && !e.getValue().isBlank()) {
                    return e.getValue().trim();
                }
            }
        }
        return "";
    }

    /** {@code k.payKey} · {@code *.commConId} 등 벤더 변형 — payKey 전용. */
    static String firstPayKeyAlias(HttpServletRequest request) {
        Map<String, String> all = allParams(request);
        for (Map.Entry<String, String> e : all.entrySet()) {
            if (e.getValue() == null || e.getValue().isBlank()) {
                continue;
            }
            String n = e.getKey() != null ? e.getKey().toLowerCase(Locale.ROOT) : "";
            if (n.contains("recommcon") || n.contains("commcon")
                    || n.equals("paykey") || n.endsWith("paykey") || n.endsWith(".paykey")) {
                return e.getValue().trim();
            }
        }
        return "";
    }

    public static Map<String, String> allParams(HttpServletRequest request) {
        Map<String, String> out = new LinkedHashMap<>();
        if (request == null) {
            return out;
        }
        Enumeration<String> names = request.getParameterNames();
        if (names == null) {
            return out;
        }
        while (names.hasMoreElements()) {
            String n = names.nextElement();
            String v = request.getParameter(n);
            if (n != null) {
                out.put(n, v != null ? v : "");
            }
        }
        return out;
    }

    /** 로그용 — 값 없이 이름만. */
    public static String paramNamesCsv(HttpServletRequest request) {
        Map<String, String> all = allParams(request);
        if (all.isEmpty()) {
            return "(none)";
        }
        return String.join(",", all.keySet());
    }

    /** callback 경로에 심어 둔 가맹/ICOPAY 주문번호 디코드. */
    public static String pathOrderNo(String orderNoPath) {
        if (orderNoPath == null || orderNoPath.isBlank()) {
            return "";
        }
        try {
            return java.net.URLDecoder.decode(orderNoPath.trim(), java.nio.charset.StandardCharsets.UTF_8).trim();
        } catch (Exception e) {
            return orderNoPath.trim();
        }
    }

    /**
     * 복귀 주문키 결정: callback 경로 주문번호를 최우선.
     * 파라미터 주문번호가 승인키와 같으면(오인) 버린다.
     */
    public static String resolveOrderNo(HttpServletRequest request, String orderNoPath, String payKey) {
        String path = pathOrderNo(orderNoPath);
        String fromParam = orderNo(request);
        String pk = payKey != null ? payKey.trim() : "";
        if (!pk.isEmpty() && fromParam.equals(pk)) {
            fromParam = "";
        }
        if (!path.isEmpty()) {
            return path;
        }
        return fromParam;
    }
}
