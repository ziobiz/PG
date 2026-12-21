package com.pg.service.ops;

import com.pg.entity.AppUser;
import com.pg.entity.CommissionPolicy;
import com.pg.entity.MerchantProfile;
import com.pg.entity.OrgLevel;
import com.pg.entity.OrgUnit;
import com.pg.entity.PgAgency;
import com.pg.entity.PgAgencyCostPolicy;
import com.pg.integration.pg.PgVendor;
import com.pg.repository.CommissionPolicyRepository;
import com.pg.repository.MerchantProfileRepository;
import com.pg.repository.OrgUnitRepository;
import com.pg.repository.PgAgencyCostPolicyRepository;
import com.pg.repository.PgAgencyRepository;
import com.pg.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * ON(on.icopay.net) Ops Export — 읽기 전용 스냅샷.
 * 비밀번호·시크릿 미포함. NOTI·/api/hq 세션 API와 무관.
 */
@Service
public class OpsExportService {

    private final PgAgencyRepository pgAgencyRepository;
    private final OrgUnitRepository orgUnitRepository;
    private final MerchantProfileRepository merchantProfileRepository;
    private final UserRepository userRepository;
    private final PgAgencyCostPolicyRepository costPolicyRepository;
    private final CommissionPolicyRepository commissionPolicyRepository;
    private final EntityManager entityManager;

    public OpsExportService(PgAgencyRepository pgAgencyRepository,
                            OrgUnitRepository orgUnitRepository,
                            MerchantProfileRepository merchantProfileRepository,
                            UserRepository userRepository,
                            PgAgencyCostPolicyRepository costPolicyRepository,
                            CommissionPolicyRepository commissionPolicyRepository,
                            EntityManager entityManager) {
        this.pgAgencyRepository = pgAgencyRepository;
        this.orgUnitRepository = orgUnitRepository;
        this.merchantProfileRepository = merchantProfileRepository;
        this.userRepository = userRepository;
        this.costPolicyRepository = costPolicyRepository;
        this.commissionPolicyRepository = commissionPolicyRepository;
        this.entityManager = entityManager;
    }

    public List<Map<String, Object>> listPsps() {
        List<Map<String, Object>> items = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (PgAgency a : pgAgencyRepository.findAllByOrderByPgCdAsc()) {
            String family = vendorFamily(a.getPgCd());
            if (family.isBlank() || !seen.add(family)) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("code", family);
            row.put("name", firstNonBlank(a.getPgNm(), family));
            row.put("active", isYes(a.getUseYn()));
            items.add(row);
        }
        return items;
    }

    public List<Map<String, Object>> listOrgs(String updatedSinceRaw) {
        Instant since = parseInstant(updatedSinceRaw);
        List<OrgUnit> all = orgUnitRepository.findAll();
        Map<Long, OrgUnit> byId = all.stream()
                .filter(o -> o.getId() != null)
                .collect(Collectors.toMap(OrgUnit::getId, o -> o, (a, b) -> a, LinkedHashMap::new));
        Map<Long, String> currencyByOrgId = loadOrgCurrencies(all);

        List<Map<String, Object>> items = new ArrayList<>();
        for (OrgUnit ou : all) {
            Instant updated = toInstant(ou.getCreatedAt());
            if (since != null && updated != null && updated.isBefore(since)) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("sourceId", "org-" + ou.getId());
            row.put("code", nz(ou.getCode()));
            row.put("name", nz(ou.getName()));
            row.put("type", mapOrgType(ou.getOrgLevel()));
            Long parentId = ou.getParentId();
            row.put("parentSourceId", parentId != null && byId.containsKey(parentId)
                    ? "org-" + parentId : null);
            row.put("currency", currencyByOrgId.get(ou.getId()));
            row.put("updatedAt", updated != null ? updated.toString() : Instant.EPOCH.toString());
            items.add(row);
        }
        return items;
    }

    public List<Map<String, Object>> listUsers(String updatedSinceRaw) {
        Instant since = parseInstant(updatedSinceRaw);
        Map<String, Long> orgIdByCode = orgUnitRepository.findAll().stream()
                .filter(o -> o.getCode() != null && !o.getCode().isBlank())
                .collect(Collectors.toMap(
                        o -> o.getCode().trim().toUpperCase(Locale.ROOT),
                        OrgUnit::getId,
                        (a, b) -> a));

        List<Map<String, Object>> items = new ArrayList<>();
        for (AppUser u : userRepository.findAll()) {
            Instant updated = toInstant(u.getCreatedAt());
            if (since != null && updated != null && updated.isBefore(since)) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("sourceId", "user-" + u.getId());
            row.put("loginId", nz(u.getUsername()));
            row.put("displayName", firstNonBlank(u.getName(), u.getUsername()));
            String orgCode = u.getOrgUnitCode() != null ? u.getOrgUnitCode().trim() : "";
            Long orgId = orgCode.isEmpty() ? null
                    : orgIdByCode.get(orgCode.toUpperCase(Locale.ROOT));
            row.put("orgSourceId", orgId != null ? "org-" + orgId : null);
            row.put("roles", buildRoles(u));
            row.put("active", isUserActive(u));
            row.put("updatedAt", updated != null ? updated.toString() : Instant.EPOCH.toString());
            items.add(row);
        }
        return items;
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> listDailyTransactions(String fromRaw, String toRaw,
                                                           String pspFilter, String currencyFilter) {
        LocalDate from = parseDate(fromRaw);
        LocalDate to = parseDate(toRaw);
        if (from == null || to == null || to.isBefore(from)) {
            return List.of();
        }
        LocalDateTime fromTs = from.atStartOfDay();
        LocalDateTime toExclusive = to.plusDays(1).atStartOfDay();

        String sql = """
                SELECT CAST(COALESCE(t.paid_at, t.created_at) AS date) AS payment_date,
                       UPPER(TRIM(COALESCE(t.van, ''))) AS van_raw,
                       UPPER(TRIM(COALESCE(NULLIF(t.cur_type, ''), 'KRW'))) AS currency,
                       TRIM(t.merchant_id) AS merchant_id,
                       COALESCE(SUM(CASE WHEN t.status = '10' THEN t.amt_krw ELSE 0 END), 0) AS amount_gross,
                       COALESCE(SUM(CASE WHEN t.status IN ('30','42','31') THEN t.amt_krw ELSE 0 END), 0) AS amount_refund,
                       COALESCE(SUM(CASE WHEN t.status = '10' THEN 1 ELSE 0 END), 0) AS txn_success,
                       COALESCE(SUM(CASE WHEN t.status IN ('99','F0','f0') THEN 1 ELSE 0 END), 0) AS txn_fail,
                       COALESCE(SUM(CASE WHEN t.status IN ('30','42') THEN 1 ELSE 0 END), 0) AS refund_count,
                       COALESCE(SUM(CASE WHEN t.status = '31' THEN 1 ELSE 0 END), 0) AS cb_processing,
                       COALESCE(SUM(CASE WHEN t.status IN ('40','41') THEN 1 ELSE 0 END), 0) AS cb_warning,
                       COUNT(DISTINCT CASE WHEN t.status = '10' THEN t.merchant_id END) AS settle_merchants
                FROM pg_trnsctn t
                WHERE COALESCE(t.paid_at, t.created_at) >= :fromTs
                  AND COALESCE(t.paid_at, t.created_at) < :toEx
                GROUP BY CAST(COALESCE(t.paid_at, t.created_at) AS date),
                         UPPER(TRIM(COALESCE(t.van, ''))),
                         UPPER(TRIM(COALESCE(NULLIF(t.cur_type, ''), 'KRW'))),
                         TRIM(t.merchant_id)
                ORDER BY 1, 2, 3, 4
                """;

        Query q = entityManager.createNativeQuery(sql);
        q.setParameter("fromTs", fromTs);
        q.setParameter("toEx", toExclusive);
        List<Object[]> rows = q.getResultList();

        Map<String, String> remittanceByMerchant = buildRemittanceByMerchantCode(
                rows.stream().map(r -> str(r[3])).filter(StringUtils::hasText).collect(Collectors.toSet()));

        String pspWant = pspFilter != null ? PgVendor.normalizePgCdKey(pspFilter) : "";
        String curWant = currencyFilter != null ? currencyFilter.trim().toUpperCase(Locale.ROOT) : "";

        /* date|psp|remit|currency → aggregate */
        Map<String, Map<String, Object>> merged = new LinkedHashMap<>();
        for (Object[] r : rows) {
            final String paymentDate = Objects.toString(r[0], "");
            String pspFamily = vendorFamily(str(r[1]));
            if (pspFamily.isBlank()) {
                pspFamily = "UNKNOWN";
            }
            final String pspCode = pspFamily;
            String curRaw = str(r[2]);
            final String currency = curRaw.isBlank() ? "KRW" : curRaw;
            String merchantId = str(r[3]);
            final String remittance = remittanceByMerchant.getOrDefault(merchantId, "UNASSIGNED");

            if (!pspWant.isBlank() && !pspWant.equals(PgVendor.normalizePgCdKey(pspCode))
                    && !PgVendor.normalizePgCdKey(str(r[1])).startsWith(pspWant)) {
                continue;
            }
            if (!curWant.isBlank() && !curWant.equals(currency)) {
                continue;
            }

            String key = paymentDate + "|" + pspCode + "|" + remittance + "|" + currency;
            Map<String, Object> item = merged.computeIfAbsent(key, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("paymentDate", paymentDate);
                m.put("pspCode", pspCode);
                m.put("remittanceCode", remittance);
                m.put("currency", currency);
                m.put("amountGross", 0d);
                m.put("amountRefund", 0d);
                m.put("txnSuccessCount", 0L);
                m.put("txnFailCount", 0L);
                m.put("refundCount", 0L);
                m.put("chargebackProcessingCount", 0L);
                m.put("chargebackWarningCount", 0L);
                m.put("settlementMerchantCount", 0L);
                m.put("sourceRef", "icopay:daily:" + paymentDate + ":" + pspCode + ":" + remittance + ":" + currency);
                return m;
            });
            item.put("amountGross", toDouble(item.get("amountGross")) + toDouble(r[4]));
            item.put("amountRefund", toDouble(item.get("amountRefund")) + toDouble(r[5]));
            item.put("txnSuccessCount", toLong(item.get("txnSuccessCount")) + toLong(r[6]));
            item.put("txnFailCount", toLong(item.get("txnFailCount")) + toLong(r[7]));
            item.put("refundCount", toLong(item.get("refundCount")) + toLong(r[8]));
            item.put("chargebackProcessingCount", toLong(item.get("chargebackProcessingCount")) + toLong(r[9]));
            item.put("chargebackWarningCount", toLong(item.get("chargebackWarningCount")) + toLong(r[10]));
            item.put("settlementMerchantCount",
                    toLong(item.get("settlementMerchantCount")) + toLong(r[11]));
        }
        return new ArrayList<>(merged.values());
    }

    /**
     * 수수료율표 스냅샷 (ON 본사정산 단일 출처).
     * kind=psp_cost: 근원원가(PgAgencyCostPolicy)
     * kind=sell: 판매수수료(CommissionPolicy, 본사 DEFAULT + 가맹 오버라이드)
     * 퍼센트 필드는 % 단위(예: 3.6 = 3.6%). asOf 는 현재 활성만.
     */
    public List<Map<String, Object>> listFeeSchedules(String pspFilter, String asOfIgnored) {
        String pspWant = pspFilter != null ? PgVendor.normalizePgCdKey(pspFilter) : "";
        List<Map<String, Object>> items = new ArrayList<>();

        for (PgAgencyCostPolicy p : costPolicyRepository.findAll()) {
            String family = vendorFamily(p.getPgCd());
            if (!pspWant.isBlank()
                    && !pspWant.equals(family)
                    && !PgVendor.normalizePgCdKey(p.getPgCd()).startsWith(pspWant)) {
                continue;
            }
            items.add(mapPspCostSchedule(p, family));
        }

        // sell 정책은 PSP 필터와 무관(조직/본사 스코프). psp 지정 시에도 함께 내려 ON 매핑에 사용.
        for (CommissionPolicy c : commissionPolicyRepository.findAll()) {
            items.add(mapSellSchedule(c));
        }
        return items;
    }

    private Map<String, Object> mapPspCostSchedule(PgAgencyCostPolicy p, String family) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("kind", "psp_cost");
        row.put("pspCode", family);
        row.put("scheduleCode", nz(p.getPgCd()));
        row.put("name", firstNonBlank(p.getCostNm(), p.getVendorNm(), p.getPgCd()));
        row.put("vendorNm", nz(p.getVendorNm()));
        row.put("pgCd", nz(p.getPgCd()));
        // 하위 호환 thin 필드
        row.put("payRatePct", toDouble(p.getPayRate()));
        row.put("perTxFee", toDouble(p.getPerTxFee()));
        row.put("failFee", toDouble(p.getFailFee()));
        row.put("refundFee", toDouble(p.getRefundRate()));
        row.put("chargebackFee", toDouble(p.getChargebackFeePerTx()));
        // 풀 스냅샷
        row.put("vatRatePct", toDouble(p.getVatRatePct()));
        row.put("rollingPct", toDouble(p.getRollingPct()));
        row.put("rollingDays", p.getRollingDays() != null ? p.getRollingDays() : 0);
        row.put("cancelFee", toDouble(p.getCancelRate()));
        row.put("voidFee", toDouble(p.getVoidFeePerTx()));
        row.put("handVoidFee", toDouble(p.getHandVoidFeePerTx()));
        row.put("manualVoidFee", toDouble(p.getManualVoidFeePerTx()));
        row.put("handRefundFee", toDouble(p.getHandRefundFeePerTx()));
        row.put("settlementFee", toDouble(p.getFeeSettlementPerTx()));
        row.put("remittanceTransferFee", toDouble(p.getRemittanceTransferFee()));
        row.put("usdtTransferFeeUsd", toDouble(p.getUsdtTransferFeeUsd()));
        row.put("feeUsdtPct", toDouble(p.getFeeUsdt()));
        row.put("feeFxPct", toDouble(p.getFeeFx()));
        row.put("currencyCode", firstNonBlank(p.getCurrencyCode(), "KRW"));
        row.put("settleBasis", nz(p.getSettleBasis()));
        row.put("settleScheduleType", nz(p.getSettleScheduleType()));
        row.put("settleLagN", p.getSettleLagN() != null ? p.getSettleLagN() : 0);
        row.put("cardFeeMode", nz(p.getCardFeeMode()));
        row.put("active", true);
        return row;
    }

    private Map<String, Object> mapSellSchedule(CommissionPolicy c) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("kind", "sell");
        row.put("scope", nz(c.getScope()));
        row.put("scheduleCode", nz(c.getScope()));
        row.put("policyName", firstNonBlank(c.getPolicyName(), c.getScope()));
        row.put("name", firstNonBlank(c.getPolicyName(), c.getScope()));
        row.put("feeChannel", firstNonBlank(c.getFeeChannel(), "FIAT"));
        row.put("deployYn", nz(c.getDeployYn()));
        row.put("payRatePct", toDouble(c.getPayRate()));
        row.put("perTxFee", toDouble(c.getPerTxFee()));
        row.put("failFee", toDouble(c.getFailFee()));
        row.put("refundFee", toDouble(c.getRefundRate()));
        row.put("cancelFee", toDouble(c.getCancelRate()));
        row.put("voidFee", toDouble(c.getVoidFeePerTx()));
        row.put("handVoidFee", toDouble(c.getHandVoidFeePerTx()));
        row.put("manualVoidFee", toDouble(c.getManualVoidFeePerTx()));
        row.put("handRefundFee", toDouble(c.getHandRefundFeePerTx()));
        row.put("settlementFee", toDouble(c.getFeeSettlementPerTx()));
        row.put("remittanceTransferFee", toDouble(c.getRemittanceTransferFee()));
        row.put("usdtTransferFeeUsd", toDouble(c.getUsdtTransferFeeUsd()));
        row.put("feeUsdtPct", toDouble(c.getFeeUsdt()));
        row.put("feeFxPct", toDouble(c.getFeeFx()));
        row.put("rollingPct", toDouble(c.getRollingPct()));
        row.put("rollingDays", c.getRollingDays() != null ? c.getRollingDays() : 0);
        row.put("chargebackFee", toDouble(c.getChargebackFeePerTx()));
        row.put("currencyCode", firstNonBlank(c.getCurrencyCode(), "KRW"));
        row.put("active", true);
        return row;
    }

    private Map<Long, String> loadOrgCurrencies(List<OrgUnit> orgs) {
        Map<Long, String> out = new HashMap<>();
        List<Long> merchantIds = orgs.stream()
                .filter(o -> o.getOrgLevel() == OrgLevel.MERCHANT && o.getId() != null)
                .map(OrgUnit::getId)
                .toList();
        if (merchantIds.isEmpty()) {
            return out;
        }
        for (MerchantProfile mp : merchantProfileRepository.findByOrgUnitIdIn(merchantIds)) {
            if (mp.getOrgUnitId() == null) {
                continue;
            }
            String cur = firstCurrencyToken(mp.getBaseCurrency());
            if (!cur.isBlank()) {
                out.put(mp.getOrgUnitId(), cur);
            }
        }
        return out;
    }

    private Map<String, String> buildRemittanceByMerchantCode(Set<String> merchantCodes) {
        Map<String, String> out = new HashMap<>();
        if (merchantCodes == null || merchantCodes.isEmpty()) {
            return out;
        }
        List<OrgUnit> all = orgUnitRepository.findAll();
        Map<Long, OrgUnit> byId = all.stream()
                .filter(o -> o.getId() != null)
                .collect(Collectors.toMap(OrgUnit::getId, o -> o, (a, b) -> a));
        Map<String, OrgUnit> byCode = all.stream()
                .filter(o -> o.getCode() != null && !o.getCode().isBlank())
                .collect(Collectors.toMap(
                        o -> o.getCode().trim().toUpperCase(Locale.ROOT),
                        o -> o,
                        (a, b) -> a));

        for (String mid : merchantCodes) {
            OrgUnit ou = byCode.get(mid.trim().toUpperCase(Locale.ROOT));
            if (ou == null) {
                out.put(mid, "UNASSIGNED");
                continue;
            }
            out.put(mid, resolveRemittanceCode(ou, byId));
        }
        return out;
    }

    private static String resolveRemittanceCode(OrgUnit start, Map<Long, OrgUnit> byId) {
        Long cur = start.getId();
        Set<Long> seen = new HashSet<>();
        String regional = null;
        String hq = null;
        while (cur != null && seen.add(cur)) {
            OrgUnit ou = byId.get(cur);
            if (ou == null) {
                break;
            }
            if (ou.getOrgLevel() == OrgLevel.MASTER_DIST) {
                return nz(ou.getCode());
            }
            if (ou.getOrgLevel() == OrgLevel.REGIONAL && regional == null) {
                regional = nz(ou.getCode());
            }
            if ((ou.getOrgLevel() == OrgLevel.HEADQUARTERS) && hq == null) {
                hq = nz(ou.getCode());
            }
            cur = ou.getParentId();
        }
        if (StringUtils.hasText(regional)) {
            return regional;
        }
        if (StringUtils.hasText(hq)) {
            return hq;
        }
        return nz(start.getCode());
    }

    private static String mapOrgType(OrgLevel level) {
        if (level == null) {
            return "merchant";
        }
        return switch (level) {
            case HEADQUARTERS, REGIONAL -> "hq";
            case MASTER_DIST -> "distributor";
            case BRANCH, AGENCY, SALES_OFFICE -> "agent";
            case MERCHANT -> "merchant";
        };
    }

    private static List<String> buildRoles(AppUser u) {
        List<String> roles = new ArrayList<>();
        if (StringUtils.hasText(u.getRole())) {
            roles.add(u.getRole().trim().toUpperCase(Locale.ROOT));
        }
        if (StringUtils.hasText(u.getUserType())) {
            roles.add("TYPE_" + u.getUserType().trim().toUpperCase(Locale.ROOT));
        }
        if (StringUtils.hasText(u.getAssistantRoleType())) {
            roles.add("ASSIST_" + u.getAssistantRoleType().trim().toUpperCase(Locale.ROOT));
        }
        if (roles.isEmpty()) {
            roles.add("USER");
        }
        return roles;
    }

    private static boolean isUserActive(AppUser u) {
        if (u == null || !u.isEnabled()) {
            return false;
        }
        String st = u.getUserStatus();
        if (st == null || st.isBlank()) {
            return true;
        }
        return "ACTIVE".equalsIgnoreCase(st.trim());
    }

    /** van/pg_cd → 벤더 패밀리 코드 (TAZAPAY, KSNET, …). */
    static String vendorFamily(String vanOrPgCd) {
        String u = PgVendor.normalizePgCdKey(vanOrPgCd);
        if (u.isBlank()) {
            return "";
        }
        if (PgVendor.isTazapayFamily(u)) {
            return PgVendor.TAZAPAY;
        }
        if (PgVendor.isKsnetFamily(u)) {
            return PgVendor.KSNET;
        }
        if (PgVendor.isPaysoFamily(u)) {
            return PgVendor.PAYSO;
        }
        if (PgVendor.isJpayFamily(u)) {
            return PgVendor.JPAY;
        }
        if (PgVendor.isChillPayFamily(u)) {
            return PgVendor.CHILLPAY;
        }
        if (PgVendor.isEximbayFamily(u)) {
            return PgVendor.EXIMBAY;
        }
        if (PgVendor.isElementPayFamily(u)) {
            return PgVendor.ELEMENTPAY;
        }
        if (PgVendor.isIlkFamily(u)) {
            return PgVendor.ILK;
        }
        if (PgVendor.isOxFamily(u)) {
            return PgVendor.OX;
        }
        if (PgVendor.isQxipayFamily(u)) {
            return PgVendor.QXIPAY;
        }
        if (PgVendor.isOmiseFamily(u)) {
            return PgVendor.OMISE;
        }
        if (PgVendor.isOmspayFamily(u)) {
            return PgVendor.OMSPAY;
        }
        if (PgVendor.isQbangFamily(u)) {
            return PgVendor.QBANG;
        }
        if (PgVendor.isCryptoFamily(u)) {
            return PgVendor.CRYPTO;
        }
        int i = u.indexOf('_');
        return i > 0 ? u.substring(0, i) : u;
    }

    private static Instant parseInstant(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        try {
            return Instant.parse(raw.trim());
        } catch (DateTimeParseException e1) {
            try {
                return OffsetDateTime.parse(raw.trim()).toInstant();
            } catch (DateTimeParseException e2) {
                try {
                    return LocalDate.parse(raw.trim()).atStartOfDay().toInstant(ZoneOffset.UTC);
                } catch (DateTimeParseException e3) {
                    return null;
                }
            }
        }
    }

    private static LocalDate parseDate(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static Instant toInstant(LocalDateTime ldt) {
        if (ldt == null) {
            return null;
        }
        return ldt.toInstant(ZoneOffset.UTC);
    }

    private static boolean isYes(String yn) {
        return yn != null && "Y".equalsIgnoreCase(yn.trim());
    }

    private static String nz(String s) {
        return s != null ? s.trim() : "";
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }

    private static String firstNonBlank(String... vals) {
        if (vals == null) {
            return "";
        }
        for (String v : vals) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return "";
    }

    private static String firstCurrencyToken(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String t = raw.trim().toUpperCase(Locale.ROOT);
        if (t.contains(",")) {
            t = t.split(",")[0].trim();
        }
        if (t.contains("|")) {
            t = t.split("\\|")[0].trim();
        }
        return t.length() >= 3 ? t.substring(0, Math.min(3, t.length())) : t;
    }

    private static double toDouble(Object o) {
        if (o == null) {
            return 0d;
        }
        if (o instanceof Number n) {
            return n.doubleValue();
        }
        try {
            return new BigDecimal(String.valueOf(o).trim()).doubleValue();
        } catch (Exception e) {
            return 0d;
        }
    }

    private static long toLong(Object o) {
        if (o == null) {
            return 0L;
        }
        if (o instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(o).trim());
        } catch (Exception e) {
            return 0L;
        }
    }
}
