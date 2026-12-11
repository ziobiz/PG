package com.pg.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 업체 이동 직전 설정 스냅샷 저장·복원.
 * 거래·정산 원장은 그대로 두고, 업체 설정만 이동 전 값으로 되돌립니다.
 */
@Service
public class MerchantMoveSnapshotService {

    private static final String[] ORG_TABLES = {
            "tb_merchant_profile",
            "tb_merchant_pg_binding",
            "tb_settlement_setting",
            "tb_merchant_crypto_config",
            "tb_merchant_notify_url",
            "tb_org_branding",
            "tb_merchant_default_product",
            "tb_merchant_commission_extra",
            "tb_org_unit_page_permission",
            "tb_org_unit_assistant_page_permission",
            "tb_merchant_icopay_broker_credential",
            "tb_org_tablet_menu",
            "tb_merchant_chatbot_product"
    };

    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper = new ObjectMapper();

    @PersistenceContext
    private EntityManager entityManager;

    public MerchantMoveSnapshotService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public String capture(Long orgUnitId, String compId) {
        try {
            Map<String, Object> snap = new LinkedHashMap<>();
            snap.put("org", readOrg(orgUnitId));
            Map<String, Object> tables = new LinkedHashMap<>();
            for (String table : ORG_TABLES) {
                if (tableExists(table) && columnExists(table, "org_unit_id")) {
                    tables.put(table, readRows(table, "org_unit_id", orgUnitId));
                }
            }
            if (tableExists("tb_distribution_fee_config") && columnExists("tb_distribution_fee_config", "comp_id")) {
                tables.put("tb_distribution_fee_config", readRows("tb_distribution_fee_config", "comp_id", compId));
            }
            if (tableExists("tb_volume_commitment") && columnExists("tb_volume_commitment", "merchant_id")) {
                tables.put("tb_volume_commitment", readRows("tb_volume_commitment", "merchant_id", compId));
            }
            snap.put("tables", tables);
            snap.put("keys", Map.of(
                    "tb_distribution_fee_config", "comp_id",
                    "tb_volume_commitment", "merchant_id"
            ));
            return mapper.writeValueAsString(snap);
        } catch (Exception e) {
            throw new IllegalArgumentException("이동 전 설정을 저장하지 못했습니다.");
        }
    }

    @SuppressWarnings("unchecked")
    public void restore(Long orgUnitId, String compId, String json) {
        if (json == null || json.isBlank()) {
            return;
        }
        if (entityManager != null) {
            entityManager.flush();
            entityManager.clear();
        }
        try {
            Map<String, Object> snap = mapper.readValue(json, new TypeReference<Map<String, Object>>() {});
            Object orgObj = snap.get("org");
            if (orgObj instanceof Map<?, ?> orgMap) {
                restoreOrg(orgUnitId, (Map<String, Object>) orgMap);
            }
            Object tablesObj = snap.get("tables");
            if (!(tablesObj instanceof Map<?, ?> tables)) {
                return;
            }
            for (String table : ORG_TABLES) {
                if (!tables.containsKey(table) || !tableExists(table)) {
                    continue;
                }
                replaceRows(table, "org_unit_id", orgUnitId, asRowList(tables.get(table)));
            }
            if (tables.containsKey("tb_distribution_fee_config") && tableExists("tb_distribution_fee_config")) {
                replaceRows("tb_distribution_fee_config", "comp_id", compId, asRowList(tables.get("tb_distribution_fee_config")));
            }
            if (tables.containsKey("tb_volume_commitment") && tableExists("tb_volume_commitment")) {
                replaceRows("tb_volume_commitment", "merchant_id", compId, asRowList(tables.get("tb_volume_commitment")));
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("이동 전 설정으로 복원하지 못했습니다.");
        } finally {
            if (entityManager != null) {
                entityManager.clear();
            }
        }
    }

    public void restoreParent(Long orgUnitId, Long parentId) {
        if (entityManager != null) {
            entityManager.flush();
            entityManager.clear();
        }
        jdbc.update("UPDATE tb_org_unit SET parent_id = ? WHERE id = ?", parentId, orgUnitId);
        if (entityManager != null) {
            entityManager.clear();
        }
    }

    public void markRestored(Long orgUnitId) {
        jdbc.update("UPDATE tb_org_unit SET merchant_restored_yn = 'Y' WHERE id = ?", orgUnitId);
        if (entityManager != null) {
            entityManager.clear();
        }
    }

    public void restoreMovedFlag(Long orgUnitId, String movedYn) {
        String yn = "Y".equalsIgnoreCase(movedYn) ? "Y" : "N";
        jdbc.update("UPDATE tb_org_unit SET merchant_moved_yn = ? WHERE id = ?", yn, orgUnitId);
        if (entityManager != null) {
            entityManager.clear();
        }
    }

    private Map<String, Object> readOrg(Long orgUnitId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM tb_org_unit WHERE id = ?", orgUnitId);
        if (rows.isEmpty()) {
            return Map.of();
        }
        return normalizeRow(rows.get(0));
    }

    private List<Map<String, Object>> readRows(String table, String keyCol, Object key) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT * FROM " + quote(table) + " WHERE " + quote(keyCol) + " = ?", key);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            out.add(normalizeRow(row));
        }
        return out;
    }

    private void restoreOrg(Long orgUnitId, Map<String, Object> org) {
        if (org == null || org.isEmpty()) {
            return;
        }
        Map<String, String> types = columnTypes("tb_org_unit");
        List<String> cols = new ArrayList<>();
        List<Object> vals = new ArrayList<>();
        for (Map.Entry<String, Object> e : org.entrySet()) {
            String col = e.getKey() == null ? "" : e.getKey().toLowerCase();
            if (col.isEmpty() || "id".equals(col) || "code".equals(col) || "created_at".equals(col)) {
                continue;
            }
            if (!types.containsKey(col)) {
                continue;
            }
            cols.add(col);
            vals.add(coerce(e.getValue(), types.get(col)));
        }
        if (cols.isEmpty()) {
            return;
        }
        StringBuilder sql = new StringBuilder("UPDATE tb_org_unit SET ");
        for (int i = 0; i < cols.size(); i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append(quote(cols.get(i))).append(" = ?");
        }
        sql.append(" WHERE id = ?");
        vals.add(orgUnitId);
        jdbc.update(sql.toString(), vals.toArray());
    }

    private void replaceRows(String table, String keyCol, Object key, List<Map<String, Object>> rows) {
        Map<String, String> types = columnTypes(table);
        if (!types.containsKey("id")) {
            jdbc.update("DELETE FROM " + quote(table) + " WHERE " + quote(keyCol) + " = ?", key);
            if (rows != null) {
                for (Map<String, Object> row : rows) {
                    insertRow(table, types, row);
                }
            }
            return;
        }
        List<Map<String, Object>> current = readRows(table, keyCol, key);
        java.util.Set<String> currentIds = new java.util.HashSet<>();
        for (Map<String, Object> row : current) {
            currentIds.add(idKey(row.get("id")));
        }
        java.util.Set<String> keep = new java.util.HashSet<>();
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                Object id = row.get("id");
                if (id == null) {
                    insertRow(table, types, row);
                    continue;
                }
                String ik = idKey(id);
                keep.add(ik);
                if (currentIds.contains(ik)) {
                    updateRow(table, types, row, keyCol, key);
                } else {
                    insertRow(table, types, row);
                }
            }
        }
        for (Map<String, Object> row : current) {
            String ik = idKey(row.get("id"));
            if (!keep.contains(ik)) {
                jdbc.update("DELETE FROM " + quote(table) + " WHERE " + quote("id") + " = ? AND " + quote(keyCol) + " = ?",
                        coerce(row.get("id"), types.get("id")), key);
            }
        }
        syncIdSequence(table);
    }

    private void updateRow(String table, Map<String, String> types, Map<String, Object> row, String keyCol, Object key) {
        List<String> cols = new ArrayList<>();
        List<Object> vals = new ArrayList<>();
        for (Map.Entry<String, Object> e : row.entrySet()) {
            String col = e.getKey() == null ? "" : e.getKey().toLowerCase();
            if (col.isEmpty() || "id".equals(col) || !types.containsKey(col)) {
                continue;
            }
            cols.add(col);
            vals.add(coerce(e.getValue(), types.get(col)));
        }
        if (cols.isEmpty()) {
            return;
        }
        StringBuilder sql = new StringBuilder("UPDATE ").append(quote(table)).append(" SET ");
        for (int i = 0; i < cols.size(); i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append(quote(cols.get(i))).append(" = ?");
        }
        sql.append(" WHERE ").append(quote("id")).append(" = ? AND ").append(quote(keyCol)).append(" = ?");
        vals.add(coerce(row.get("id"), types.get("id")));
        vals.add(key);
        jdbc.update(sql.toString(), vals.toArray());
    }

    private void syncIdSequence(String table) {
        try {
            String seq = jdbc.queryForObject("SELECT pg_get_serial_sequence(?, 'id')", String.class, table);
            if (seq == null || seq.isBlank()) {
                return;
            }
            jdbc.queryForObject(
                    "SELECT setval(?, GREATEST((SELECT COALESCE(MAX(id), 1) FROM " + quote(table) + "), 1))",
                    Long.class, seq);
        } catch (Exception ignored) {
            // 시퀀스가 없는 식별자는 그대로 둡니다.
        }
    }

    private static String idKey(Object id) {
        if (id == null) {
            return "";
        }
        if (id instanceof Number n) {
            return Long.toString(n.longValue());
        }
        String s = String.valueOf(id).trim();
        if (s.endsWith(".0")) {
            s = s.substring(0, s.length() - 2);
        }
        return s;
    }

    private void insertRow(String table, Map<String, String> types, Map<String, Object> row) {
        List<String> cols = new ArrayList<>();
        List<Object> vals = new ArrayList<>();
        for (Map.Entry<String, Object> e : row.entrySet()) {
            String col = e.getKey() == null ? "" : e.getKey().toLowerCase();
            if (col.isEmpty() || !types.containsKey(col)) {
                continue;
            }
            cols.add(col);
            vals.add(coerce(e.getValue(), types.get(col)));
        }
        if (cols.isEmpty()) {
            return;
        }
        StringBuilder sql = new StringBuilder("INSERT INTO ").append(quote(table)).append(" (");
        StringBuilder qs = new StringBuilder();
        for (int i = 0; i < cols.size(); i++) {
            if (i > 0) {
                sql.append(", ");
                qs.append(", ");
            }
            sql.append(quote(cols.get(i)));
            qs.append("?");
        }
        sql.append(") VALUES (").append(qs).append(")");
        jdbc.update(sql.toString(), vals.toArray());
    }

    private Map<String, Object> normalizeRow(Map<String, Object> row) {
        Map<String, Object> out = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey() == null) {
                continue;
            }
            out.put(e.getKey().toLowerCase(), jsonValue(e.getValue()));
        }
        return out;
    }

    private Object jsonValue(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Timestamp ts) {
            return ts.toLocalDateTime().toString();
        }
        if (v instanceof java.sql.Date d) {
            return d.toLocalDate().toString();
        }
        if (v instanceof java.sql.Time t) {
            return t.toLocalTime().toString();
        }
        if (v instanceof BigDecimal bd) {
            return bd.toPlainString();
        }
        if (v instanceof byte[] b) {
            return java.util.Base64.getEncoder().encodeToString(b);
        }
        if (v instanceof java.time.LocalDateTime || v instanceof java.time.LocalDate || v instanceof java.time.LocalTime
                || v instanceof java.time.OffsetDateTime || v instanceof java.time.Instant) {
            return v.toString();
        }
        if (v.getClass().getName().contains("PGobject")) {
            try {
                Object val = v.getClass().getMethod("getValue").invoke(v);
                return val != null ? val.toString() : null;
            } catch (Exception ignored) {
                return String.valueOf(v);
            }
        }
        return v;
    }

    private Object coerce(Object v, String dataType) {
        if (v == null) {
            return null;
        }
        String t = dataType == null ? "" : dataType.toLowerCase();
        if (v instanceof Boolean) {
            return v;
        }
        String s = String.valueOf(v);
        if (v instanceof Map || v instanceof List) {
            try {
                s = mapper.writeValueAsString(v);
            } catch (Exception ignored) {
                s = String.valueOf(v);
            }
        }
        try {
            if ("json".equals(t) || "jsonb".equals(t)) {
                Class<?> cls = Class.forName("org.postgresql.util.PGobject");
                Object o = cls.getDeclaredConstructor().newInstance();
                cls.getMethod("setType", String.class).invoke(o, t);
                cls.getMethod("setValue", String.class).invoke(o, s);
                return o;
            }
            if ("uuid".equals(t)) {
                return java.util.UUID.fromString(s);
            }
            if ("bytea".equals(t)) {
                return java.util.Base64.getDecoder().decode(s);
            }
            if (t.contains("int") || "bigint".equals(t) || "smallint".equals(t) || "serial".equals(t) || "bigserial".equals(t)) {
                if (s.contains(".")) {
                    s = s.substring(0, s.indexOf('.'));
                }
                return Long.valueOf(s);
            }
            if (t.contains("numeric") || t.contains("decimal") || t.contains("double") || t.contains("real") || t.contains("float")) {
                return new BigDecimal(s);
            }
            if ("boolean".equals(t) || "bool".equals(t)) {
                return Boolean.valueOf(s);
            }
            if (t.startsWith("timestamp")) {
                String n = s.replace('T', ' ');
                if (n.endsWith("Z")) {
                    n = n.substring(0, n.length() - 1);
                }
                return Timestamp.valueOf(n);
            }
            if ("date".equals(t)) {
                return java.sql.Date.valueOf(s.substring(0, Math.min(10, s.length())));
            }
            if ("time".equals(t) || t.startsWith("time ")) {
                return java.sql.Time.valueOf(s.length() == 5 ? s + ":00" : s);
            }
        } catch (Exception ignored) {
            return s;
        }
        return s;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> asRowList(Object raw) {
        List<Map<String, Object>> out = new ArrayList<>();
        if (!(raw instanceof List<?> list)) {
            return out;
        }
        for (Object item : list) {
            if (item instanceof Map<?, ?> m) {
                out.add((Map<String, Object>) m);
            }
        }
        return out;
    }

    private boolean tableExists(String table) {
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = current_schema() AND table_name = ?",
                Integer.class, table);
        return n != null && n > 0;
    }

    private boolean columnExists(String table, String column) {
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = current_schema() AND table_name = ? AND column_name = ?",
                Integer.class, table, column);
        return n != null && n > 0;
    }

    private Map<String, String> columnTypes(String table) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT column_name, data_type FROM information_schema.columns WHERE table_schema = current_schema() AND table_name = ?",
                table);
        Map<String, String> out = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            Object name = row.get("column_name");
            Object type = row.get("data_type");
            if (name != null) {
                out.put(String.valueOf(name).toLowerCase(), type != null ? String.valueOf(type) : "");
            }
        }
        return out;
    }

    private static String quote(String ident) {
        return "\"" + ident.replace("\"", "") + "\"";
    }
}
