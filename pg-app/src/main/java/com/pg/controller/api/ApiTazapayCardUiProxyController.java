package com.pg.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

/**
 * 카드 입력은 ICOPAY 화면만 보이게 두고, 승인에 필요한 카드 폼 리소스를 같은 출처로 전달한다.
 */
@RestController
@RequestMapping("/api/pay/tazapay/tz-ui")
public class ApiTazapayCardUiProxyController {

    private static final String SANDBOX = "https://payinui-sandbox.tazapay.com";
    private static final String LIVE = "https://payinui.tazapay.com";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @GetMapping("/{env}/**")
    public ResponseEntity<byte[]> proxy(@PathVariable String env, HttpServletRequest request) {
        String mode = env != null ? env.trim().toLowerCase(Locale.ROOT) : "";
        String base = "live".equals(mode) ? LIVE : ("sandbox".equals(mode) ? SANDBOX : "");
        if (base.isBlank()) {
            return ResponseEntity.notFound().build();
        }
        String uri = request.getRequestURI() != null ? request.getRequestURI() : "";
        String marker = "/api/pay/tazapay/tz-ui/" + mode;
        int at = uri.indexOf(marker);
        String rest = at >= 0 ? uri.substring(at + marker.length()) : "";
        if (rest.isBlank()) {
            rest = "/";
        }
        if (!rest.startsWith("/") || rest.contains("..") || rest.contains("\\")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        String query = request.getQueryString();
        String target = base + rest + (query != null && !query.isBlank() ? "?" + query : "");
        try {
            HttpRequest up = HttpRequest.newBuilder(URI.create(target))
                    .timeout(Duration.ofSeconds(30))
                    .header("Accept", request.getHeader("Accept") != null ? request.getHeader("Accept") : "*/*")
                    .header("Accept-Encoding", "identity")
                    .header("User-Agent", "Mozilla/5.0")
                    .GET()
                    .build();
            HttpResponse<byte[]> res = http.send(up, HttpResponse.BodyHandlers.ofByteArray());
            String ct = res.headers().firstValue("content-type").orElse("application/octet-stream");
            byte[] body = res.body() != null ? res.body() : new byte[0];
            String prefix = marker;
            if (isText(ct)) {
                String text = new String(body, StandardCharsets.UTF_8);
                text = rewrite(text, prefix, request);
                if (ct.toLowerCase(Locale.ROOT).contains("text/html")) {
                    text = injectRoute(text, rest);
                }
                body = text.getBytes(StandardCharsets.UTF_8);
            }
            HttpHeaders headers = new HttpHeaders();
            try {
                headers.setContentType(MediaType.parseMediaType(ct));
            } catch (Exception e) {
                headers.set(HttpHeaders.CONTENT_TYPE, ct);
            }
            headers.setCacheControl(CacheControl.noStore());
            headers.set("X-Content-Type-Options", "nosniff");
            headers.set("X-Frame-Options", "SAMEORIGIN");
            headers.set("Content-Security-Policy", "frame-ancestors 'self'");
            return ResponseEntity.status(res.statusCode()).headers(headers).body(body);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        }
    }

    private static boolean isText(String ct) {
        String c = ct != null ? ct.toLowerCase(Locale.ROOT) : "";
        return c.contains("text/") || c.contains("javascript") || c.contains("json") || c.contains("xml");
    }

    /** 프록시 경로에서도 카드 폼 라우트 {@code /:type/:messengerId} 가 맞게 잡히도록 한다. */
    private static String injectRoute(String html, String rest) {
        if (html == null) {
            return "";
        }
        String path = rest != null ? rest : "";
        int q = path.indexOf('?');
        if (q >= 0) {
            path = path.substring(0, q);
        }
        if (!path.startsWith("/card/") && !path.startsWith("/3ds-callback/") && !path.startsWith("/dcc/")) {
            return html;
        }
        String safe = path.replace("\\", "").replace("'", "").replace("\"", "").replace("<", "");
        String script = "<script>try{history.replaceState(null,'','" + safe + "');}catch(e){}</script>";
        int head = html.toLowerCase(Locale.ROOT).indexOf("<head>");
        if (head >= 0) {
            int insert = head + 6;
            return html.substring(0, insert) + script + html.substring(insert);
        }
        return script + html;
    }

    private static String rewrite(String text, String prefix, HttpServletRequest request) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String origin = publicOrigin(request);
        String out = text;
        out = out.replace("\"/assets/", "\"" + prefix + "/assets/");
        out = out.replace("'/assets/", "'" + prefix + "/assets/");
        out = out.replace("(/assets/", "(" + prefix + "/assets/");
        out = out.replace(" /assets/", " " + prefix + "/assets/");
        out = out.replace("https://service-sandbox.tazapay.com", origin + "/api/pay/tazapay/tz-api/sandbox");
        out = out.replace("https://service.tazapay.com", origin + "/api/pay/tazapay/tz-api/live");
        out = out.replace("https://payinui-sandbox.tazapay.com", origin + "/api/pay/tazapay/tz-ui/sandbox");
        out = out.replace("https://payinui.tazapay.com", origin + "/api/pay/tazapay/tz-ui/live");
        out = out.replace(".js\"", ".js?r=886\"");
        out = out.replace(".js'", ".js?r=886'");
        return out;
    }

    private static String publicOrigin(HttpServletRequest request) {
        String proto = request.getHeader("X-Forwarded-Proto");
        if (proto == null || proto.isBlank()) {
            proto = request.getScheme();
        }
        if (proto.contains(",")) {
            proto = proto.split(",")[0].trim();
        }
        String host = request.getHeader("X-Forwarded-Host");
        if (host == null || host.isBlank()) {
            host = request.getHeader("Host");
        }
        if (host == null || host.isBlank()) {
            host = request.getServerName();
        }
        if (host.contains(",")) {
            host = host.split(",")[0].trim();
        }
        return proto + "://" + host;
    }
}
