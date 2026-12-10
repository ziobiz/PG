package com.pg.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Set;

/**
 * 카드 폼이 같은 출처에서 동작할 때 승인 API를 카드 입력 출처로 전달한다.
 */
@RestController
@RequestMapping("/api/pay/tazapay/tz-api")
public class ApiTazapayCardApiProxyController {

    private static final String SANDBOX = "https://service-sandbox.tazapay.com";
    private static final String LIVE = "https://service.tazapay.com";
    private static final Set<String> SKIP = Set.of(
            "host", "origin", "referer", "content-length", "connection", "accept-encoding",
            "cookie", "authorization", "sec-fetch-dest", "sec-fetch-mode", "sec-fetch-site",
            "sec-fetch-user", "sec-ch-ua", "sec-ch-ua-mobile", "sec-ch-ua-platform",
            "x-real-ip", "x-forwarded-for", "x-forwarded-host", "x-forwarded-proto", "forwarded");

    /**
     * 승인 요청의 3DS 복귀 주소는 카드 입력 화면의 원래 출처여야 한다.
     * 같은 출처 전달용 주소가 그대로 가면 가맹 직접 연동으로 거절된다.
     */
    private static byte[] restoreHostedCallbackUrls(byte[] body, String mode) {
        if (body == null || body.length == 0) {
            return body;
        }
        String text = new String(body, java.nio.charset.StandardCharsets.UTF_8);
        if (!text.contains("/api/pay/tazapay/tz-ui/")) {
            return body;
        }
        String hosted = "live".equals(mode) ? "https://payinui.tazapay.com" : "https://payinui-sandbox.tazapay.com";
        String envPath = "/api/pay/tazapay/tz-ui/" + mode;
        text = text.replaceAll("https?://[^/\"\\\\]+" + java.util.regex.Pattern.quote(envPath), hosted);
        String hostedEsc = hosted.replace("/", "\\/");
        text = text.replaceAll("https?:\\\\/\\\\/[^\\\\\"/]+\\\\/api\\\\/pay\\\\/tazapay\\\\/tz-ui\\\\/" + mode,
                java.util.regex.Matcher.quoteReplacement(hostedEsc));
        return text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @RequestMapping(value = "/{env}/**", method = {
            RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.OPTIONS
    })
    public ResponseEntity<byte[]> proxy(@PathVariable String env, HttpServletRequest request) {
        String mode = env != null ? env.trim().toLowerCase(Locale.ROOT) : "";
        String base = "live".equals(mode) ? LIVE : ("sandbox".equals(mode) ? SANDBOX : "");
        if (base.isBlank()) {
            return ResponseEntity.notFound().build();
        }
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return ResponseEntity.ok().build();
        }
        String uri = request.getRequestURI() != null ? request.getRequestURI() : "";
        String marker = "/api/pay/tazapay/tz-api/" + mode;
        int at = uri.indexOf(marker);
        String rest = at >= 0 ? uri.substring(at + marker.length()) : "";
        if (rest.isBlank()) {
            rest = "/";
        }
        String doubled = "/api/pay/tazapay/tz-api/" + mode;
        while (rest.startsWith(doubled)) {
            rest = rest.substring(doubled.length());
            if (rest.isBlank()) {
                rest = "/";
            }
        }
        if (!rest.startsWith("/") || rest.contains("..") || rest.contains("\\")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        String query = request.getQueryString();
        String target = base + rest + (query != null && !query.isBlank() ? "?" + query : "");
        try {
            byte[] body = request.getInputStream().readAllBytes();
            body = restoreHostedCallbackUrls(body, mode);
            String origin = "live".equals(mode) ? "https://payinui.tazapay.com" : "https://payinui-sandbox.tazapay.com";
            HttpRequest.Builder up = HttpRequest.newBuilder(URI.create(target))
                    .timeout(Duration.ofSeconds(45))
                    .header("Accept-Encoding", "identity")
                    .header("User-Agent", "Mozilla/5.0")
                    .header("Origin", origin)
                    .header("Referer", origin + "/");
            Enumeration<String> names = request.getHeaderNames();
            while (names != null && names.hasMoreElements()) {
                String name = names.nextElement();
                if (name == null || SKIP.contains(name.toLowerCase(Locale.ROOT))) {
                    continue;
                }
                String value = request.getHeader(name);
                if (value != null && !value.isBlank()) {
                    try {
                        up.header(name, value);
                    } catch (IllegalArgumentException ignored) {
                        /* restricted header */
                    }
                }
            }
            up.setHeader("Origin", origin);
            up.setHeader("Referer", origin + "/");
            String method = request.getMethod() != null ? request.getMethod().toUpperCase(Locale.ROOT) : "GET";
            if ("GET".equals(method)) {
                up.GET();
            } else {
                up.method(method, HttpRequest.BodyPublishers.ofByteArray(body != null ? body : new byte[0]));
            }
            HttpRequest built = up.build();
            HttpResponse<byte[]> res = http.send(built, HttpResponse.BodyHandlers.ofByteArray());
            HttpHeaders headers = new HttpHeaders();
            String ct = res.headers().firstValue("content-type").orElse(MediaType.APPLICATION_JSON_VALUE);
            try {
                headers.setContentType(MediaType.parseMediaType(ct));
            } catch (Exception e) {
                headers.set(HttpHeaders.CONTENT_TYPE, ct);
            }
            headers.setCacheControl(org.springframework.http.CacheControl.noStore());
            return ResponseEntity.status(res.statusCode()).headers(headers).body(res.body() != null ? res.body() : new byte[0]);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        }
    }
}
