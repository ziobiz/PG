package com.pg.service.ops;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pg.entity.AppUser;
import com.pg.entity.ChargebackFeePolicy;
import com.pg.entity.ChargebackFeeTier;
import com.pg.entity.CommissionPolicy;
import com.pg.entity.MerchantProfile;
import com.pg.entity.OrgLevel;
import com.pg.entity.OrgUnit;
import com.pg.entity.PgAgency;
import com.pg.entity.PgAgencyCostPolicy;
import com.pg.integration.pg.PgVendor;
import com.pg.repository.ChargebackFeePolicyRepository;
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
import java.util.Comparator;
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
    private final ChargebackFeePolicyRepository chargebackFeePolicyRepository;
    private final EntityManager entityManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OpsExportService(PgAgencyRepository pgAgencyRepository,
                            OrgUnitRepository orgUnitRepository,
                            MerchantProfileRepository merchantProfileRepository,
                            UserRepository userRepository,
                            PgAgencyCostPolicyRepository costPolicyRepository,
                            CommissionPolicyRepository commissionPolicyRepository,
                            ChargebackFeePolicyRepository chargebackFeePolicyRepository,
                            EntityManager entityManager) {
        this.pgAgencyRepository = pgAgencyRepository;
        this.orgUnitRepository = orgUnitRepository;
        this.merchantProfileRepository = merchantProfileRepository;
        this.userRepository = userRepository;
        this.costPolicyRepository = costPolicyRepository;
        this.commissionPolicyRepository = commissionPolicyRepository;
        this.chargebackFeePolicyRepository = chargebackFeePolicyRepository;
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

        Set<String> merchantIds = rows.stream().map(r -> str(r[3])).filter(StringUtils::hasText)
                .collect(Collectors.toSet());
        Map<String, String> remittanceByMerchant = buildRemittanceByMerchantCode(merchantIds);
        Map<String, String> merchantNameByCode = buildMerchantNameByCode(merchantIds);

        String pspWant = pspFilter != null ? PgVendor.normalizePgCdKey(pspFilter) : "";
        String curWant = currencyFilter != null ? currencyFilter.trim().toUpperCase(Locale.ROOT) : "";

        /* date|psp|merchant|currency — 가맹점 단위. 총판 합산은 ON 정산·리포트에서 수행 */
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
            final String merchantName = merchantNameByCode.getOrDefault(merchantId, merchantId);

            if (!pspWant.isBlank() && !pspWant.equals(PgVendor.normalizePgCdKey(pspCode))
                    && !PgVendor.normalizePgCdKey(str(r[1])).startsWith(pspWant)) {
                continue;
            }
            if (!curWant.isBlank() && !curWant.equals(currency)) {
                continue;
            }

            String key = paymentDate + "|" + pspCode + "|" + merchantId + "|" + currency;
            Map<String, Object> item = merged.computeIfAbsent(key, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("paymentDate", paymentDate);
                m.put("pspCode", pspCode);
                m.put("merchantCode", merchantId);
                m.put("merchantName", merchantName);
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
                m.put("sourceRef", "icopay:daily:" + paymentDate + ":" + pspCode + ":" + remittance + ":"
                        + merchantId + ":" + currency);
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

        Map<Long, ChargebackFeePolicy> chargebackById = loadChargebackPoliciesWithTiers();

        for (PgAgencyCostPolicy p : costPolicyRepository.findAll()) {
            String family = vendorFamily(p.getPgCd());
            if (!pspWant.isBlank()
                    && !pspWant.equals(family)
                    && !PgVendor.normalizePgCdKey(p.getPgCd()).startsWith(pspWant)) {
                continue;
            }
            Map<String, Object> cost = mapPspCostSchedule(p, family);
            putChargebackFields(cost, p.getChargebackPolicyId(), chargebackById);
            items.add(cost);
        }

        // sell 정책은 PSP 필터와 무관(조직/본사 스코프). psp 지정 시에도 함께 내려 ON 매핑에 사용.
        for (CommissionPolicy c : commissionPolicyRepository.findAll()) {
            Map<String, Object> sell = mapSellSchedule(c);
            putChargebackFields(sell, c.getChargebackPolicyId(), chargebackById);
            items.add(sell);
        }
        return items;
    }

    /** 결제대행사(연동배포) 근원원가 — ON 원가수수료 표·정산 계산 기준 */
    private Map<String, Object> mapPspCostSchedule(PgAgencyCostPolicy p, String family) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("kind", "psp_cost");
        row.put("pspCode", family);
        row.put("scheduleCode", nz(p.getPgCd()));
        row.put("name", firstNonBlank(p.getCostNm(), p.getVendorNm(), p.getPgCd()));
        row.put("costNm", nz(p.getCostNm()));
        row.put("vendorNm", nz(p.getVendorNm()));
        row.put("pgCd", nz(p.getPgCd()));
        row.put("payRatePct", toDouble(p.getPayRate()));
        row.put("perTxFee", toDouble(p.getPerTxFee()));
        row.put("failFee", toDouble(p.getFailFee()));
        row.put("refundFee", toDouble(p.getRefundRate()));
        row.put("chargebackFee", toDouble(p.getChargebackFeePerTx()));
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
        row.put("usageFee", toDouble(p.getUsageRate()));
        row.put("fee3ds", toDouble(p.getFee3dsRate()));
        row.put("currencyCode", firstNonBlank(p.getCurrencyCode(), "KRW"));
        row.put("settleBasis", nz(p.getSettleBasis()));
        row.put("settleScheduleType", nz(p.getSettleScheduleType()));
        row.put("settleLagN", p.getSettleLagN() != null ? p.getSettleLagN() : 0);
        row.put("cardFeeMode", nz(p.getCardFeeMode()));
        row.put("feeCardVisa", toDouble(p.getFeeCardVisa()));
        row.put("feeCardMaster", toDouble(p.getFeeCardMaster()));
        row.put("feeCardJcb", toDouble(p.getFeeCardJcb()));
        row.put("feeCardAmex", toDouble(p.getFeeCardAmex()));
        row.put("feeCardUnion", toDouble(p.getFeeCardUnion()));
        row.put("feeCardDiners", toDouble(p.getFeeCardDiners()));
        row.put("extraFee1Name", nz(p.getExtraFee1Name()));
        row.put("extraFee1Mode", nz(p.getExtraFee1Mode()));
        row.put("extraFee1Value", toDouble(p.getExtraFee1Value()));
        row.put("extraFee2Name", nz(p.getExtraFee2Name()));
        row.put("extraFee2Mode", nz(p.getExtraFee2Mode()));
        row.put("extraFee2Value", toDouble(p.getExtraFee2Value()));
        row.put("extraFee3Name", nz(p.getExtraFee3Name()));
        row.put("extraFee3Mode", nz(p.getExtraFee3Mode()));
        row.put("extraFee3Value", toDouble(p.getExtraFee3Value()));
        row.put("extraFee4Name", nz(p.getExtraFee4Name()));
        row.put("extraFee4Mode", nz(p.getExtraFee4Mode()));
        row.put("extraFee4Value", toDouble(p.getExtraFee4Value()));
        row.put("updatedAt", p.getUpdatedAt() != null ? p.getUpdatedAt().toString() : "");
        row.put("active", p.getUseYn() == null || "Y".equalsIgnoreCase(p.getUseYn().trim()));
        return row;
    }

    private Map<String, Object> mapSellSchedule(CommissionPolicy c) {
        Map<String, Object> row = mapCommissionFees(c);
        row.put("kind", "sell");
        row.put("scope", nz(c.getScope()));
        row.put("scheduleCode", nz(c.getScope()));
        row.put("scopeKind", classifyCommissionScope(c.getScope()));
        row.put("policyName", firstNonBlank(c.getPolicyName(), c.getScope()));
        row.put("name", firstNonBlank(c.getPolicyName(), c.getScope()));
        row.put("feeChannel", firstNonBlank(c.getFeeChannel(), "FIAT"));
        row.put("deployYn", nz(c.getDeployYn()));
        row.put("active", true);
        return row;
    }

    /**
     * 가맹점별 적용 수수료 스냅샷.
     * ICOPAY 가맹 등록 시 선택한 본사정책명·차지백정책 + 실제 적용 수수료 전 항목.
     */
    public List<Map<String, Object>> listMerchantFees() {
        Map<Long, ChargebackFeePolicy> chargebackById = loadChargebackPoliciesWithTiers();

        Map<String, CommissionPolicy> byScope = new HashMap<>();
        for (CommissionPolicy c : commissionPolicyRepository.findAll()) {
            String key = scopeChannelKey(c.getScope(), c.getFeeChannel());
            byScope.put(key, c);
            // scope 단독 lookup (FIAT 우선 유지)
            String sc = nz(c.getScope());
            if (!sc.isBlank()) {
                CommissionPolicy prev = byScope.get(sc);
                if (prev == null || "FIAT".equalsIgnoreCase(firstNonBlank(c.getFeeChannel(), "FIAT"))) {
                    byScope.put(sc, c);
                }
            }
        }

        List<OrgUnit> merchants = orgUnitRepository.findAll().stream()
                .filter(o -> o.getOrgLevel() == OrgLevel.MERCHANT)
                .toList();
        List<Long> merchantIds = merchants.stream()
                .map(OrgUnit::getId)
                .filter(Objects::nonNull)
                .toList();
        Map<Long, MerchantProfile> profileByOrgId = merchantIds.isEmpty()
                ? Map.of()
                : merchantProfileRepository.findByOrgUnitIdIn(merchantIds).stream()
                .filter(mp -> mp.getOrgUnitId() != null)
                .collect(Collectors.toMap(MerchantProfile::getOrgUnitId, mp -> mp, (a, b) -> a));

        List<Map<String, Object>> items = new ArrayList<>();
        for (OrgUnit ou : merchants) {
            String code = nz(ou.getCode());
            if (code.isBlank()) {
                continue;
            }
            MerchantProfile mp = ou.getId() != null ? profileByOrgId.get(ou.getId()) : null;
            Map<String, Object> rs = parseRegionalSettings(mp != null ? mp.getRegionalSettings() : null);
            String followHq = str(rs.getOrDefault("commissionFollowHq", "Y"));
            boolean follow = !"N".equalsIgnoreCase(followHq);
            String hqScope = str(rs.getOrDefault("hqPolicyScope", ""));
            if (hqScope.isBlank()) {
                hqScope = "DEFAULT";
            }

            CommissionPolicy applied = byScope.get(code);
            if (applied == null && follow) {
                applied = byScope.get(hqScope);
                if (applied == null) {
                    applied = byScope.get("DEFAULT");
                }
            }

            CommissionPolicy hqTemplate = byScope.get(hqScope);
            if (hqTemplate == null) {
                hqTemplate = byScope.get("DEFAULT");
            }
            String selectedPolicyName;
            String selectedPolicyScope;
            if (follow) {
                selectedPolicyScope = hqScope;
                selectedPolicyName = hqTemplate != null
                        ? firstNonBlank(hqTemplate.getPolicyName(), hqTemplate.getScope(), hqScope)
                        : hqScope;
            } else {
                selectedPolicyScope = code;
                selectedPolicyName = "직접입력";
            }

            Long cbId = applied != null ? applied.getChargebackPolicyId() : null;
            if (cbId == null && hqTemplate != null) {
                cbId = hqTemplate.getChargebackPolicyId();
            }

            boolean merchantActive = ou.getStatus() == null
                    || ou.getStatus().isBlank()
                    || "ACTIVE".equalsIgnoreCase(ou.getStatus().trim());

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("kind", "merchant_fee");
            row.put("merchantCode", code);
            row.put("merchantName", nz(ou.getName()));
            row.put("active", merchantActive);
            row.put("status", nz(ou.getStatus()));
            row.put("currencyCode", firstNonBlank(
                    mp != null ? firstCurrencyToken(mp.getBaseCurrency()) : "",
                    applied != null ? applied.getCurrencyCode() : "",
                    "KRW"));
            row.put("followHq", follow ? "Y" : "N");
            row.put("feeMode", follow ? "HQ_POLICY" : "CUSTOM");
            row.put("selectedPolicyScope", selectedPolicyScope);
            row.put("selectedPolicyName", selectedPolicyName);
            row.put("feeChannel", applied != null ? firstNonBlank(applied.getFeeChannel(), "FIAT") : "FIAT");
            row.put("hasAppliedPolicy", applied != null);
            if (applied != null) {
                row.putAll(mapCommissionFees(applied));
            } else {
                row.put("payRatePct", 0d);
                row.put("perTxFee", 0d);
                row.put("chargebackFee", 0d);
            }
            putChargebackFields(row, cbId, chargebackById);
            items.add(row);
        }
        items.sort((a, b) -> {
            boolean aa = Boolean.TRUE.equals(a.get("active"));
            boolean ba = Boolean.TRUE.equals(b.get("active"));
            if (aa != ba) {
                return aa ? -1 : 1;
            }
            return String.valueOf(a.get("merchantCode"))
                    .compareToIgnoreCase(String.valueOf(b.get("merchantCode")));
        });
        return items;
    }

    /** 본사 가맹점수수료 정책 템플릿(DEFAULT / HQPOL:*) 목록 */
    public List<Map<String, Object>> listHqFeePolicies() {
        Map<Long, ChargebackFeePolicy> chargebackById = loadChargebackPoliciesWithTiers();
        List<Map<String, Object>> items = new ArrayList<>();
        for (CommissionPolicy c : commissionPolicyRepository.findAll()) {
            String kind = classifyCommissionScope(c.getScope());
            if (!"default".equals(kind) && !"hq_template".equals(kind)) {
                continue;
            }
            Map<String, Object> row = mapSellSchedule(c);
            putChargebackFields(row, c.getChargebackPolicyId(), chargebackById);
            items.add(row);
        }
        items.sort((a, b) -> String.valueOf(a.get("scope")).compareToIgnoreCase(String.valueOf(b.get("scope"))));
        return items;
    }

    private Map<Long, ChargebackFeePolicy> loadChargebackPoliciesWithTiers() {
        return chargebackFeePolicyRepository.findAllWithTiersOrderByNameAsc().stream()
                .filter(p -> p.getId() != null)
                .collect(Collectors.toMap(ChargebackFeePolicy::getId, p -> p, (a, b) -> a, LinkedHashMap::new));
    }

    private void putChargebackFields(Map<String, Object> row, Long cbId, Map<Long, ChargebackFeePolicy> byId) {
        row.put("chargebackPolicyId", cbId);
        if (cbId == null || byId == null || !byId.containsKey(cbId)) {
            row.put("chargebackPolicyName", "");
            row.put("chargebackCurrency", "");
            row.put("chargebackTiers", List.of());
            row.put("chargebackTiersText", "");
            return;
        }
        ChargebackFeePolicy pol = byId.get(cbId);
        row.put("chargebackPolicyName", nz(pol.getName()));
        row.put("chargebackCurrency", firstNonBlank(pol.getCurrencyCode(), "KRW"));
        List<Map<String, Object>> tiers = mapChargebackTiers(pol);
        row.put("chargebackTiers", tiers);
        row.put("chargebackTiersText", formatChargebackTiersText(tiers));
    }

    private static List<Map<String, Object>> mapChargebackTiers(ChargebackFeePolicy pol) {
        List<Map<String, Object>> out = new ArrayList<>();
        if (pol == null || pol.getTiers() == null) {
            return out;
        }
        List<ChargebackFeeTier> sorted = pol.getTiers().stream()
                .sorted(Comparator.comparingInt(ChargebackFeeTier::getSortOrder).thenComparingInt(ChargebackFeeTier::getCountMin))
                .toList();
        for (ChargebackFeeTier t : sorted) {
            Map<String, Object> m = new LinkedHashMap<>();
            int min = t.getCountMin();
            Integer max = t.getCountMax();
            // 헤더 표기: 0:5 / 30:~
            String rangeKey = max == null ? min + ":~" : min + ":" + max;
            m.put("countMin", min);
            m.put("countMax", max);
            m.put("rangeKey", rangeKey);
            m.put("feePerCase", toDouble(t.getFeePerCase()));
            out.add(m);
        }
        return out;
    }

    private static String formatChargebackTiersText(List<Map<String, Object>> tiers) {
        if (tiers == null || tiers.isEmpty()) {
            return "";
        }
        List<String> parts = new ArrayList<>();
        for (Map<String, Object> t : tiers) {
            String key = str(t.get("rangeKey"));
            if (key.isBlank()) {
                int min = (int) toLong(t.get("countMin"));
                Object maxObj = t.get("countMax");
                key = maxObj == null ? min + ":~" : min + ":" + maxObj;
            }
            parts.add(key + "=" + stripTrailingZero(toDouble(t.get("feePerCase"))));
        }
        return String.join(" | ", parts);
    }

    private static String stripTrailingZero(double v) {
        if (Math.rint(v) == v) {
            return String.valueOf((long) v);
        }
        return BigDecimal.valueOf(v).stripTrailingZeros().toPlainString();
    }

    private Map<String, Object> mapCommissionFees(CommissionPolicy c) {
        Map<String, Object> row = new LinkedHashMap<>();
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
        row.put("usageFee", toDouble(c.getUsageRate()));
        row.put("fee3ds", toDouble(c.getFee3dsRate()));
        row.put("chargebackFee", toDouble(c.getChargebackFeePerTx()));
        row.put("chargebackPolicyId", c.getChargebackPolicyId());
        row.put("splitPayFeePct", toDouble(c.getSplitPayFeePct()));
        row.put("splitPayFixedFee", toDouble(c.getSplitPayFixedFeePerInst()));
        row.put("acquisitionOpsFeePct", toDouble(c.getAcquisitionOpsFeePct()));
        row.put("escrowOpsFeePct", toDouble(c.getEscrowOpsFeePct()));
        row.put("authFeePerTx", toDouble(c.getAuthFeePerTx()));
        row.put("currencyCode", firstNonBlank(c.getCurrencyCode(), "KRW"));
        row.put("extraFee1Name", nz(c.getExtraFee1Name()));
        row.put("extraFee1Mode", nz(c.getExtraFee1Mode()));
        row.put("extraFee1Value", toDouble(c.getExtraFee1Value()));
        row.put("extraFee2Name", nz(c.getExtraFee2Name()));
        row.put("extraFee2Mode", nz(c.getExtraFee2Mode()));
        row.put("extraFee2Value", toDouble(c.getExtraFee2Value()));
        row.put("extraFee3Name", nz(c.getExtraFee3Name()));
        row.put("extraFee3Mode", nz(c.getExtraFee3Mode()));
        row.put("extraFee3Value", toDouble(c.getExtraFee3Value()));
        row.put("extraFee4Name", nz(c.getExtraFee4Name()));
        row.put("extraFee4Mode", nz(c.getExtraFee4Mode()));
        row.put("extraFee4Value", toDouble(c.getExtraFee4Value()));
        return row;
    }

    private static String classifyCommissionScope(String scope) {
        String s = nz(scope).toUpperCase(Locale.ROOT);
        if (s.isBlank() || "DEFAULT".equals(s) || "DEFAULT_CRYPTO".equals(s)) {
            return "default";
        }
        if (s.startsWith("HQPOL:")) {
            return "hq_template";
        }
        return "merchant";
    }

    private static String scopeChannelKey(String scope, String channel) {
        String ch = channel != null && !channel.isBlank() ? channel.trim().toUpperCase(Locale.ROOT) : "FIAT";
        return nz(scope) + "|" + ch;
    }

    private Map<String, Object> parseRegionalSettings(String raw) {
        if (!StringUtils.hasText(raw)) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(raw, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            return new HashMap<>();
        }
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

    private Map<String, String> buildMerchantNameByCode(Set<String> merchantCodes) {
        Map<String, String> out = new HashMap<>();
        if (merchantCodes == null || merchantCodes.isEmpty()) {
            return out;
        }
        Map<String, OrgUnit> byCode = orgUnitRepository.findAll().stream()
                .filter(o -> o.getCode() != null && !o.getCode().isBlank())
                .collect(Collectors.toMap(
                        o -> o.getCode().trim().toUpperCase(Locale.ROOT),
                        o -> o,
                        (a, b) -> a));
        for (String mid : merchantCodes) {
            OrgUnit ou = byCode.get(mid.trim().toUpperCase(Locale.ROOT));
            out.put(mid, ou != null && StringUtils.hasText(ou.getName()) ? ou.getName().trim() : mid);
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
