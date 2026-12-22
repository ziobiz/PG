package com.pg.service;

import com.pg.service.ops.OpsExportService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 연동·배포 — 본사 발급 API.
 * OPS Export Bearer 토큰을 DB에 두고, 비어 있으면 기존 {@code OPS_SYNC_TOKEN} 을 이관한다.
 */
@Service
public class HqIssuedApiService {

    public static final String API_OPS_EXPORT = "OPS_EXPORT";

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final JdbcTemplate jdbc;
    private final OpsExportService opsExportService;

    @Value("${app.ops.syncToken:}")
    private String envOpsSyncToken;

    @Value("${app.public-base-url:https://api.icopay.co.kr}")
    private String publicBaseUrl;

    public HqIssuedApiService(JdbcTemplate jdbc, OpsExportService opsExportService) {
        this.jdbc = jdbc;
        this.opsExportService = opsExportService;
    }

    @PostConstruct
    public void init() {
        try {
            ensureSchema();
            importEnvTokenIfEmpty();
        } catch (Exception ignored) {
            /* 기동 시 스키마 미적용이어도 Export 는 env 폴백으로 동작 */
        }
    }

    public void ensureSchema() {
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS tb_hq_issued_api (
                    api_cd          VARCHAR(40) PRIMARY KEY,
                    api_nm          VARCHAR(120) NOT NULL,
                    consumer_nm     VARCHAR(120),
                    token_value     VARCHAR(256),
                    token_source    VARCHAR(20) NOT NULL DEFAULT 'NONE',
                    use_yn          VARCHAR(1) NOT NULL DEFAULT 'Y',
                    issued_at       TIMESTAMP,
                    issued_by       VARCHAR(80),
                    rotated_at      TIMESTAMP,
                    rotated_by      VARCHAR(80),
                    remark          VARCHAR(500),
                    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """);
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tb_hq_issued_api WHERE api_cd = ?",
                Integer.class, API_OPS_EXPORT);
        if (n == null || n == 0) {
            jdbc.update("""
                    INSERT INTO tb_hq_issued_api (api_cd, api_nm, consumer_nm, token_source, remark)
                    VALUES (?, ?, ?, 'NONE', ?)
                    """,
                    API_OPS_EXPORT, "OPS Export API", "ON",
                    "ON 본사정산 읽기 전용 Export. Authorization Bearer.");
        }
    }

    /** Export API 검증용. DB 토큰이 있으면 그것, 없으면 env. */
    public String currentOpsExportToken() {
        try {
            ensureSchema();
            importEnvTokenIfEmpty();
            String db = readToken(API_OPS_EXPORT);
            if (StringUtils.hasText(db)) {
                return db.trim();
            }
        } catch (Exception ignored) {
            /* fall through */
        }
        return envOpsSyncToken != null ? envOpsSyncToken.trim() : "";
    }

    public boolean matchesOpsExportToken(String presented) {
        String expected = currentOpsExportToken();
        if (!StringUtils.hasText(expected) || !StringUtils.hasText(presented)) {
            return false;
        }
        byte[] a = expected.getBytes(StandardCharsets.UTF_8);
        byte[] b = presented.trim().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }

    public Map<String, Object> bootstrap() {
        ensureSchema();
        importEnvTokenIfEmpty();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", listPublic());
        out.put("opsExport", opsExportPublic());
        return out;
    }

    public Map<String, Object> reveal(String apiCd) {
        ensureSchema();
        String cd = normalizeApiCd(apiCd);
        String token = readToken(cd);
        if (!StringUtils.hasText(token) && API_OPS_EXPORT.equals(cd)) {
            token = currentOpsExportToken();
        }
        if (!StringUtils.hasText(token)) {
            throw new IllegalArgumentException("발급된 토큰이 없습니다. 먼저 토큰을 발급하세요.");
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("apiCd", cd);
        m.put("token", token);
        return m;
    }

    public Map<String, Object> issueOrRotate(String apiCd, String username) {
        ensureSchema();
        String cd = normalizeApiCd(apiCd);
        if (!API_OPS_EXPORT.equals(cd)) {
            throw new IllegalArgumentException("지원하지 않는 본사 발급 API입니다.");
        }
        String prev = readToken(cd);
        boolean rotate = StringUtils.hasText(prev);
        String token = newToken();
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        String actor = StringUtils.hasText(username) ? username.trim() : "";
        if (rotate) {
            jdbc.update("""
                    UPDATE tb_hq_issued_api
                       SET token_value = ?, token_source = 'ISSUED', use_yn = 'Y',
                           rotated_at = ?, rotated_by = ?, updated_at = ?
                     WHERE api_cd = ?
                    """, token, now, actor, now, cd);
        } else {
            jdbc.update("""
                    UPDATE tb_hq_issued_api
                       SET token_value = ?, token_source = 'ISSUED', use_yn = 'Y',
                           issued_at = ?, issued_by = ?, updated_at = ?
                     WHERE api_cd = ?
                    """, token, now, actor, now, cd);
        }
        Map<String, Object> m = opsExportPublic();
        m.put("token", token);
        m.put("rotated", rotate);
        m.put("issuedAt", formatTs(now));
        return m;
    }

    public Map<String, Object> healthCheck() {
        Map<String, Object> m = new LinkedHashMap<>();
        String token = currentOpsExportToken();
        boolean configured = StringUtils.hasText(token);
        m.put("tokenConfigured", configured);
        if (!configured) {
            m.put("ok", false);
            m.put("message", "토큰이 없습니다. 본사 발급 API에서 토큰을 발급하세요.");
            return m;
        }
        try {
            var psps = opsExportService.listPsps();
            int pspCount = psps != null ? psps.size() : 0;
            m.put("ok", true);
            m.put("pspCount", pspCount);
            m.put("message", "Export API가 응답합니다.");
        } catch (Exception e) {
            m.put("ok", false);
            m.put("message", e.getMessage() != null ? e.getMessage() : "헬스 확인에 실패했습니다.");
        }
        return m;
    }

    private Map<String, Object> opsExportPublic() {
        Map<String, Object> row = publicRow(API_OPS_EXPORT);
        String currentBase = trimSlash(publicBaseUrl);
        row.put("authHeader", "Authorization: Bearer <token>");
        row.put("exportPrefix", "/api/ops/export/v1");
        row.put("currentApiBase", currentBase);
        row.put("dvApiBase", "https://api-dev.icopay.co.kr");
        row.put("liveApiBase", "https://api.icopay.co.kr");
        row.put("onSettingsHint", "ON 동기화 화면에 Base URL과 토큰을 넣습니다.");
        row.put("endpoints", opsExportEndpoints());
        return row;
    }

    private List<Map<String, Object>> listPublic() {
        List<Map<String, Object>> rows = jdbc.query(
                "SELECT api_cd, api_nm, consumer_nm, token_value, token_source, use_yn, issued_at, issued_by, rotated_at, rotated_by, remark FROM tb_hq_issued_api ORDER BY api_cd",
                (rs, i) -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    String token = rs.getString("token_value");
                    m.put("apiCd", rs.getString("api_cd"));
                    m.put("apiNm", rs.getString("api_nm"));
                    m.put("consumerNm", rs.getString("consumer_nm"));
                    m.put("tokenMasked", maskToken(token));
                    m.put("tokenIssued", StringUtils.hasText(token));
                    m.put("tokenSource", rs.getString("token_source"));
                    m.put("useYn", rs.getString("use_yn"));
                    m.put("issuedAt", formatTs(rs.getTimestamp("issued_at")));
                    m.put("issuedBy", nvl(rs.getString("issued_by")));
                    m.put("rotatedAt", formatTs(rs.getTimestamp("rotated_at")));
                    m.put("rotatedBy", nvl(rs.getString("rotated_by")));
                    m.put("remark", nvl(rs.getString("remark")));
                    return m;
                });
        return rows != null ? rows : new ArrayList<>();
    }

    private Map<String, Object> publicRow(String apiCd) {
        List<Map<String, Object>> all = listPublic();
        for (Map<String, Object> row : all) {
            if (apiCd.equals(String.valueOf(row.get("apiCd")))) {
                return new LinkedHashMap<>(row);
            }
        }
        Map<String, Object> empty = new LinkedHashMap<>();
        empty.put("apiCd", apiCd);
        empty.put("tokenIssued", false);
        empty.put("tokenMasked", "");
        return empty;
    }

    private List<Map<String, Object>> opsExportEndpoints() {
        List<Map<String, Object>> list = new ArrayList<>();
        addEp(list, "GET", "/health", "연동 헬스");
        addEp(list, "GET", "/psps", "활성 결제사");
        addEp(list, "GET", "/orgs?updatedSince=", "조직 스냅샷");
        addEp(list, "GET", "/users?updatedSince=", "사용자(비밀번호 제외)");
        addEp(list, "GET", "/transactions/daily?from=&to=&psp=&currency=&customerNames=", "일별 집계");
        addEp(list, "GET", "/transactions/excluded?from=&to=&customerNames=", "샌드박스·테스트 고객명 거래");
        addEp(list, "GET", "/fee-schedules?psp=&asOf=", "수수료율표");
        addEp(list, "GET", "/merchant-fees", "가맹점별 적용 수수료");
        addEp(list, "GET", "/hq-fee-policies", "본사 가맹점수수료 정책");
        return list;
    }

    private static void addEp(List<Map<String, Object>> list, String method, String path, String desc) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("method", method);
        m.put("path", path);
        m.put("desc", desc);
        list.add(m);
    }

    private void importEnvTokenIfEmpty() {
        if (!StringUtils.hasText(envOpsSyncToken)) {
            return;
        }
        String db = readToken(API_OPS_EXPORT);
        if (StringUtils.hasText(db)) {
            return;
        }
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbc.update("""
                UPDATE tb_hq_issued_api
                   SET token_value = ?, token_source = 'ENV',
                       issued_at = COALESCE(issued_at, ?), issued_by = COALESCE(issued_by, 'ENV'),
                       updated_at = ?
                 WHERE api_cd = ? AND (token_value IS NULL OR TRIM(token_value) = '')
                """, envOpsSyncToken.trim(), now, now, API_OPS_EXPORT);
    }

    private String readToken(String apiCd) {
        try {
            List<String> rows = jdbc.query(
                    "SELECT token_value FROM tb_hq_issued_api WHERE api_cd = ?",
                    (rs, i) -> rs.getString(1),
                    apiCd);
            if (rows == null || rows.isEmpty() || rows.get(0) == null) {
                return "";
            }
            return rows.get(0).trim();
        } catch (Exception e) {
            return "";
        }
    }

    private static String newToken() {
        byte[] buf = new byte[24];
        RANDOM.nextBytes(buf);
        StringBuilder sb = new StringBuilder("hqops_");
        for (byte b : buf) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static String maskToken(String token) {
        if (!StringUtils.hasText(token)) {
            return "";
        }
        String t = token.trim();
        if (t.length() <= 8) {
            return "********";
        }
        return t.substring(0, 6) + "…" + t.substring(t.length() - 4);
    }

    private static String normalizeApiCd(String apiCd) {
        String cd = apiCd != null ? apiCd.trim().toUpperCase() : "";
        if (!StringUtils.hasText(cd)) {
            return API_OPS_EXPORT;
        }
        return cd;
    }

    private static String formatTs(Timestamp ts) {
        if (ts == null) {
            return "";
        }
        return ts.toLocalDateTime().format(TS);
    }

    private static String nvl(String s) {
        return s != null ? s : "";
    }

    private static String trimSlash(String url) {
        if (!StringUtils.hasText(url)) {
            return "https://api.icopay.co.kr";
        }
        return url.trim().replaceAll("/+$", "");
    }
}
