package com.pg.service.ops;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pg.entity.AppUser;
import com.pg.entity.ChargebackFeePolicy;
import com.pg.entity.ChargebackFeeTier;
import com.pg.entity.CommissionPolicy;
import com.pg.entity.HqApiConfig;
import com.pg.entity.MerchantPgBinding;
import com.pg.entity.MerchantProfile;
import com.pg.entity.OrgLevel;
import com.pg.entity.OrgUnit;
import com.pg.entity.PgAgency;
import com.pg.entity.PgAgencyCostPolicy;
import com.pg.entity.SettlementSetting;
import com.pg.integration.pg.PgVendor;
import com.pg.util.IcopayPgOrderRef;
import com.pg.util.PayListStatusBarBuckets;
import com.pg.repository.ChargebackFeePolicyRepository;
import com.pg.repository.CommissionPolicyRepository;
import com.pg.repository.HqApiConfigRepository;
import com.pg.repository.MerchantPgBindingRepository;
import com.pg.repository.MerchantProfileRepository;
import com.pg.repository.OrgUnitRepository;
import com.pg.repository.PgAgencyCostPolicyRepository;
import com.pg.repository.PgAgencyRepository;
import com.pg.repository.SettlementSettingRepository;
import com.pg.repository.UserRepository;
import com.pg.service.CommissionService;
import com.pg.service.HqLedgerSysSettingsService;
import com.pg.service.MasterDistSettlementCronZoneService;
import com.pg.util.ViewDisplayTimezoneResolver;
import java.time.Instant;
import java.time.ZoneId;
import com.pg.service.settlement.SettlementBusinessHolidayService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
    private final MerchantPgBindingRepository merchantPgBindingRepository;
    private final UserRepository userRepository;
    private final PgAgencyCostPolicyRepository costPolicyRepository;
    private final CommissionPolicyRepository commissionPolicyRepository;
    private final ChargebackFeePolicyRepository chargebackFeePolicyRepository;
    private final EntityManager entityManager;
    private final SettlementSettingRepository settlementSettingRepository;
    private final SettlementBusinessHolidayService settlementBusinessHolidayService;
    private final MasterDistSettlementCronZoneService masterDistSettlementCronZoneService;
    private final HqLedgerSysSettingsService hqLedgerSysSettingsService;
    private final HqApiConfigRepository hqApiConfigRepository;
    private final CommissionService commissionService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OpsExportService(PgAgencyRepository pgAgencyRepository,
                            OrgUnitRepository orgUnitRepository,
                            MerchantProfileRepository merchantProfileRepository,
                            MerchantPgBindingRepository merchantPgBindingRepository,
                            UserRepository userRepository,
                            PgAgencyCostPolicyRepository costPolicyRepository,
                            CommissionPolicyRepository commissionPolicyRepository,
                            ChargebackFeePolicyRepository chargebackFeePolicyRepository,
                            EntityManager entityManager,
                            SettlementSettingRepository settlementSettingRepository,
                            SettlementBusinessHolidayService settlementBusinessHolidayService,
                            MasterDistSettlementCronZoneService masterDistSettlementCronZoneService,
                            HqLedgerSysSettingsService hqLedgerSysSettingsService,
                            HqApiConfigRepository hqApiConfigRepository,
                            CommissionService commissionService) {
        this.pgAgencyRepository = pgAgencyRepository;
        this.orgUnitRepository = orgUnitRepository;
        this.merchantProfileRepository = merchantProfileRepository;
        this.merchantPgBindingRepository = merchantPgBindingRepository;
        this.userRepository = userRepository;
        this.costPolicyRepository = costPolicyRepository;
        this.commissionPolicyRepository = commissionPolicyRepository;
        this.chargebackFeePolicyRepository = chargebackFeePolicyRepository;
        this.entityManager = entityManager;
        this.settlementSettingRepository = settlementSettingRepository;
        this.settlementBusinessHolidayService = settlementBusinessHolidayService;
        this.masterDistSettlementCronZoneService = masterDistSettlementCronZoneService;
        this.hqLedgerSysSettingsService = hqLedgerSysSettingsService;
        this.hqApiConfigRepository = hqApiConfigRepository;
        this.commissionService = commissionService;
    }

    /** ICOPAY 결제목록 거래일과 동일 — 표준 Zone 해석 후 운영 달력 일자 */
    private String formatPaymentDateForExport(LocalDateTime txnClock) {
        if (txnClock == null) {
            return "";
        }
        ZoneId standard = hqLedgerSysSettingsService != null
                ? hqLedgerSysSettingsService.resolveLedgerDisplayZoneId()
                : ViewDisplayTimezoneResolver.resolveStandardFromService(null);
        ZoneId operational = hqLedgerSysSettingsService != null
                ? hqLedgerSysSettingsService.resolveOperationalDisplayZoneId()
                : ViewDisplayTimezoneResolver.resolveOperationalFromService(null);
        Instant instant = txnClock.atZone(standard).toInstant();
        return instant.atZone(operational).toLocalDate().toString();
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
        return listDailyTransactions(fromRaw, toRaw, pspFilter, currencyFilter, null);
    }

    public List<Map<String, Object>> listDailyTransactions(String fromRaw, String toRaw,
                                                           String pspFilter, String currencyFilter,
                                                           String customerNamesRaw) {
        LocalDate from = parseDate(fromRaw);
        LocalDate to = parseDate(toRaw);
        if (from == null || to == null || to.isBefore(from)) {
            return List.of();
        }
        LocalDateTime fromTs = from.atStartOfDay();
        LocalDateTime toExclusive = to.plusDays(1).atStartOfDay();

        List<TxnExportRow> rows = loadTxnExportRows(fromTs, toExclusive);
        SandboxIndex sandboxIndex = loadSandboxIndex();
        List<String> customerKeywords = parseCustomerNameKeywords(customerNamesRaw);

        Set<String> merchantIds = rows.stream().map(r -> r.merchantId).filter(StringUtils::hasText)
                .collect(Collectors.toSet());
        Map<String, String> remittanceByMerchant = buildRemittanceByMerchantCode(merchantIds);
        Map<String, String> merchantNameByCode = buildMerchantNameByCode(merchantIds);

        String pspWant = pspFilter != null ? PgVendor.normalizePgCdKey(pspFilter) : "";
        String curWant = currencyFilter != null ? currencyFilter.trim().toUpperCase(Locale.ROOT) : "";

        /* date|psp|merchant|currency — 가맹점 단위. 샌드박스·테스트 고객 거래는 정산 집계에서 제외 */
        Map<String, Map<String, Object>> merged = new LinkedHashMap<>();
        for (TxnExportRow r : rows) {
            if (excludeReason(r, sandboxIndex, customerKeywords) != null) {
                continue;
            }
            final String paymentDate = r.paymentDate;
            String pspFamily = vendorFamily(r.van);
            if (pspFamily.isBlank()) {
                pspFamily = "UNKNOWN";
            }
            final String pspCode = pspFamily;
            final String currency = r.currency.isBlank() ? "KRW" : r.currency;
            String merchantId = r.merchantId;
            final String remittance = remittanceByMerchant.getOrDefault(merchantId, "UNASSIGNED");
            final String merchantName = merchantNameByCode.getOrDefault(merchantId, merchantId);

            if (!pspWant.isBlank() && !pspWant.equals(PgVendor.normalizePgCdKey(pspCode))
                    && !PgVendor.normalizePgCdKey(r.van).startsWith(pspWant)) {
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
            String status = r.status;
            if ("10".equals(status)) {
                item.put("amountGross", toDouble(item.get("amountGross")) + r.amount);
                item.put("txnSuccessCount", toLong(item.get("txnSuccessCount")) + 1L);
                item.put("settlementMerchantCount", 1L);
            } else if ("30".equals(status) || "42".equals(status) || "31".equals(status)) {
                item.put("amountRefund", toDouble(item.get("amountRefund")) + r.amount);
            }
            if ("99".equals(status) || "F0".equals(status) || "f0".equals(status)) {
                item.put("txnFailCount", toLong(item.get("txnFailCount")) + 1L);
            }
            if ("30".equals(status) || "42".equals(status)) {
                item.put("refundCount", toLong(item.get("refundCount")) + 1L);
            }
            if ("31".equals(status)) {
                item.put("chargebackProcessingCount", toLong(item.get("chargebackProcessingCount")) + 1L);
            }
            if ("40".equals(status) || "41".equals(status)) {
                item.put("chargebackWarningCount", toLong(item.get("chargebackWarningCount")) + 1L);
            }
        }
        return new ArrayList<>(merged.values());
    }

    public record PaymentTxnPage(List<Map<String, Object>> items, long totalCount) {
    }

    /**
     * 건별 결제 내역 — 일별 집계와 동일 제외 규칙(샌드박스·테스트 고객명).
     * PSP 필수. remittanceCode·merchantCode·currency로 추가 필터.
     */
    public PaymentTxnPage listPaymentTransactions(LocalDate paymentDate, String pspFilter,
                                                  String remittanceFilter, String merchantCodeFilter,
                                                  String currencyFilter, String customerNamesRaw,
                                                  int page, int size) {
        if (paymentDate == null) {
            return new PaymentTxnPage(List.of(), 0L);
        }
        int pageIndex = Math.max(0, page);
        int pageSize = Math.min(2000, Math.max(1, size <= 0 ? 500 : size));

        LocalDateTime fromTs = paymentDate.atStartOfDay();
        LocalDateTime toExclusive = paymentDate.plusDays(1).atStartOfDay();
        String merchantWant = merchantCodeFilter != null ? merchantCodeFilter.trim() : "";
        String currencyWant = currencyFilter != null ? currencyFilter.trim().toUpperCase(Locale.ROOT) : "";

        List<PaymentTxnRow> rows = loadPaymentTxnRows(fromTs, toExclusive, merchantWant, currencyWant);
        SandboxIndex sandboxIndex = loadSandboxIndex();
        List<String> customerKeywords = parseCustomerNameKeywords(customerNamesRaw);

        Set<String> merchantIds = rows.stream().map(r -> r.merchantId).filter(StringUtils::hasText)
                .collect(Collectors.toSet());
        Map<String, String> remittanceByMerchant = buildRemittanceByMerchantCode(merchantIds);
        Map<String, String> merchantNameByCode = buildMerchantNameByCode(merchantIds);

        String pspWant = pspFilter != null ? PgVendor.normalizePgCdKey(pspFilter) : "";
        String remitWant = remittanceFilter != null ? remittanceFilter.trim() : "";

        List<Map<String, Object>> mapped = new ArrayList<>();
        for (PaymentTxnRow r : rows) {
            if (excludeReason(r, sandboxIndex, customerKeywords) != null) {
                continue;
            }
            String pspCode = vendorFamily(r.van);
            if (pspCode.isBlank()) {
                pspCode = "UNKNOWN";
            }
            if (!pspWant.isBlank() && !pspWant.equals(PgVendor.normalizePgCdKey(pspCode))
                    && !PgVendor.normalizePgCdKey(r.van).startsWith(pspWant)
                    && !PgVendor.normalizePgCdKey(r.pgCd).startsWith(pspWant)) {
                continue;
            }
            String remittance = remittanceByMerchant.getOrDefault(r.merchantId, "UNASSIGNED");
            if (!remitWant.isEmpty() && !remitWant.equalsIgnoreCase(remittance)) {
                continue;
            }
            mapped.add(toPaymentTxnExportItem(r, pspCode, remittance,
                    merchantNameByCode.getOrDefault(r.merchantId, r.merchantId)));
        }

        long total = mapped.size();
        int from = Math.min(pageIndex * pageSize, mapped.size());
        int to = Math.min(from + pageSize, mapped.size());
        return new PaymentTxnPage(mapped.subList(from, to), total);
    }

    private Map<String, Object> toPaymentTxnExportItem(PaymentTxnRow r, String pspCode,
                                                       String remittanceCode, String merchantName) {
        Map<String, Object> item = new LinkedHashMap<>();
        String currency = r.currency.isBlank() ? "KRW" : r.currency;
        item.put("sourceRef", "icopay:txn:" + r.trnId);
        item.put("paymentDate", r.paymentDate);
        if (r.paymentTs != null) {
            item.put("paymentDateTime", r.paymentTs.toString());
            item.put("paidAt", r.paymentTs.toString());
        } else {
            item.put("paymentDateTime", "");
            item.put("paidAt", "");
        }
        item.put("pspCode", pspCode);
        item.put("remittanceCode", remittanceCode);
        item.put("merchantCode", r.merchantId);
        item.put("merchantName", merchantName);
        item.put("currency", currency);
        item.put("amount", r.amount);
        item.put("amountGross", "10".equals(r.status) ? r.amount : 0d);
        item.put("amountRefund",
                ("30".equals(r.status) || "42".equals(r.status) || "31".equals(r.status)) ? r.amount : 0d);
        item.put("status", r.status);
        item.put("payStatus", PayListStatusBarBuckets.pgStatusDisplayLabel(r.status));
        item.put("approvalNo", resolveOpsApprovalNo(r));
        item.put("orderId", r.orderNo);
        item.put("trnId", r.trnId);
        item.put("customerName", maskOpsCustomerLabel(r.customerName, r.customerId));
        item.put("pgCd", r.pgCd);
        return item;
    }

    static String resolveOpsApprovalNo(PaymentTxnRow r) {
        if (r == null) {
            return "";
        }
        if (PgVendor.isKsnetFamily(r.van)) {
            String pay = r.payNo != null ? r.payNo.trim() : "";
            String apr = r.approvalNo != null ? r.approvalNo.trim() : "";
            if (IcopayPgOrderRef.looksLikeIcopayRef(pay, IcopayPgOrderRef.Profile.DIGITS_12)) {
                return pay;
            }
            if (IcopayPgOrderRef.looksLikeIcopayRef(apr, IcopayPgOrderRef.Profile.DIGITS_12)) {
                return apr;
            }
            if (!pay.isEmpty()) {
                return pay;
            }
            if (!apr.isEmpty()) {
                return apr;
            }
        }
        String chill = r.chillTxnId != null ? r.chillTxnId.trim() : "";
        if (!chill.isEmpty() && !"-".equals(chill)) {
            return chill;
        }
        String pay = r.payNo != null ? r.payNo.trim() : "";
        if (!pay.isEmpty()) {
            return pay;
        }
        String apr = r.approvalNo != null ? r.approvalNo.trim() : "";
        return apr;
    }

    static String maskOpsCustomerLabel(String name, String emailOrId) {
        String nm = maskOpsCustomerToken(name);
        String em = maskOpsEmailToken(emailOrId);
        if (!nm.isEmpty() && !em.isEmpty()) {
            return nm + " | " + em;
        }
        if (!nm.isEmpty()) {
            return nm;
        }
        return em;
    }

    static String maskOpsCustomerToken(String name) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) {
            return "";
        }
        if (n.length() <= 2) {
            return n.charAt(0) + "*";
        }
        return n.charAt(0) + "**" + n.charAt(n.length() - 1);
    }

    static String maskOpsEmailToken(String email) {
        String e = email == null ? "" : email.trim();
        if (e.isEmpty()) {
            return "";
        }
        int at = e.indexOf('@');
        if (at > 1) {
            return e.charAt(0) + "***" + e.substring(at);
        }
        if (e.length() <= 3) {
            return e.charAt(0) + "**";
        }
        return e.substring(0, 2) + "***";
    }

    /**
     * 샌드박스 결제대행사 거래와 테스트 고객명 거래.
     * ON 필터링관리가 예외 거래로 등록한다. 일별 정산 집계에는 넣지 않는다.
     */
    public List<Map<String, Object>> listExcludedTransactions(String fromRaw, String toRaw) {
        return listExcludedTransactions(fromRaw, toRaw, null);
    }

    public List<Map<String, Object>> listExcludedTransactions(String fromRaw, String toRaw,
                                                             String customerNamesRaw) {
        LocalDate from = parseDate(fromRaw);
        LocalDate to = parseDate(toRaw);
        if (from == null || to == null || to.isBefore(from)) {
            return List.of();
        }
        LocalDateTime fromTs = from.atStartOfDay();
        LocalDateTime toExclusive = to.plusDays(1).atStartOfDay();
        List<TxnExportRow> rows = loadTxnExportRows(fromTs, toExclusive);
        SandboxIndex sandboxIndex = loadSandboxIndex();
        List<String> customerKeywords = parseCustomerNameKeywords(customerNamesRaw);

        Set<String> merchantIds = rows.stream().map(r -> r.merchantId).filter(StringUtils::hasText)
                .collect(Collectors.toSet());
        Map<String, String> remittanceByMerchant = buildRemittanceByMerchantCode(merchantIds);
        Map<String, String> merchantNameByCode = buildMerchantNameByCode(merchantIds);

        List<Map<String, Object>> items = new ArrayList<>();
        for (TxnExportRow r : rows) {
            String reason = excludeReason(r, sandboxIndex, customerKeywords);
            if (reason == null) {
                continue;
            }
            String pspFamily = vendorFamily(r.van);
            if (pspFamily.isBlank()) {
                pspFamily = "UNKNOWN";
            }
            String merchantId = r.merchantId;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("paymentDate", r.paymentDate);
            item.put("pspCode", pspFamily);
            item.put("pgCd", r.pgCd);
            item.put("merchantCode", merchantId);
            item.put("merchantName", merchantNameByCode.getOrDefault(merchantId, merchantId));
            item.put("remittanceCode", remittanceByMerchant.getOrDefault(merchantId, "UNASSIGNED"));
            item.put("currency", r.currency.isBlank() ? "KRW" : r.currency);
            item.put("customerName", r.customerName);
            item.put("amountGross", "10".equals(r.status) ? r.amount : 0d);
            item.put("amountRefund",
                    ("30".equals(r.status) || "42".equals(r.status) || "31".equals(r.status))
                            ? r.amount : 0d);
            item.put("status", r.status);
            item.put("excludeReason", reason);
            item.put("sandbox", "sandbox".equals(reason));
            item.put("sourceRef", "icopay:txn:" + r.trnId);
            items.add(item);
        }
        return items;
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
            row.put("hqPolicyScope", hqScope);
            row.put("hqPolicyName", hqTemplate != null
                    ? firstNonBlank(hqTemplate.getPolicyName(), hqTemplate.getScope(), hqScope)
                    : hqScope);
            String feeCh = applied != null ? firstNonBlank(applied.getFeeChannel(), "FIAT") : "FIAT";
            if (applied != null) {
                row.putAll(mapCommissionFees(applied));
            } else {
                row.put("payRatePct", 0d);
                row.put("perTxFee", 0d);
                row.put("chargebackFee", 0d);
            }
            Map<String, Double> rateCols = commissionService.merchantFeeRateColumnsForOpsExport(code, feeCh);
            row.put("hqPayRatePct", rateCols.getOrDefault("hqPayRatePct", 0d));
            row.put("hqPerTxFee", rateCols.getOrDefault("hqPerTxFee", 0d));
            row.put("payRatePct", rateCols.getOrDefault("payRatePct", 0d));
            row.put("perTxFee", rateCols.getOrDefault("perTxFee", 0d));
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

    /** 가맹별 정산주기·영업일 프로필 메타. 영업일 해석은 {@link SettlementBusinessHolidayService} 와 동일. */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> listMerchantSettlementMeta() {
        Map<Long, OrgUnit> byId = loadOrgUnitsById();
        List<OrgUnit> merchants = sortedMerchants(byId);
        List<Long> merchantIds = merchants.stream().map(OrgUnit::getId).toList();
        Map<Long, SettlementSetting> settingByOrgId = merchantIds.isEmpty()
                ? Map.of()
                : settlementSettingRepository.findByOrgUnitIdIn(merchantIds).stream()
                .filter(s -> s.getOrgUnitId() != null)
                .collect(Collectors.toMap(SettlementSetting::getOrgUnitId, s -> s, (a, b) -> a));

        Map<Long, Map<String, Object>> regionalCache = new HashMap<>();
        Map<Long, HolidayMeta> metaByMasterDist = new HashMap<>();
        List<Map<String, Object>> items = new ArrayList<>();
        for (OrgUnit m : merchants) {
            Long mdId = masterDistSettlementCronZoneService.findNearestMasterDistOrgId(m.getId()).orElse(null);
            OrgUnit md = mdId != null ? byId.get(mdId) : null;
            HolidayMeta meta;
            if (md != null) {
                meta = metaByMasterDist.get(mdId);
                if (meta == null) {
                    meta = resolveHolidayMeta(m, md, byId, regionalCache);
                    metaByMasterDist.put(mdId, meta);
                }
            } else {
                meta = resolveHolidayMeta(m, null, byId, regionalCache);
            }
            SettlementSetting ss = settingByOrgId.get(m.getId());
            String cycle = ss != null ? nz(ss.getCalcCycle()) : "";

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("merchantCode", nz(m.getCode()));
            row.put("merchantName", nz(m.getName()));
            row.put("masterDistCode", md != null ? nz(md.getCode()) : null);
            row.put("calcCycle", cycle.isEmpty() ? null : cycle);
            row.put("holidayProfileName", meta.profileName());
            row.put("holidayCountryCode", meta.countryCode());
            row.put("holidaySource", meta.source());
            row.put("holidayManagedByHeadquartersYn", meta.managedByHq() ? "Y" : "N");
            if (ss != null) {
                row.put("feeVatApplyYn", isYes(ss.getFeeVatApplyYn()) ? "Y" : "N");
                row.put("feeVatRatePct", toDouble(ss.getFeeVatRatePct()));
            } else {
                row.put("feeVatApplyYn", "N");
                row.put("feeVatRatePct", 0d);
            }
            items.add(row);
        }
        return items;
    }

    /**
     * 기간 내 가맹별 비영업일(공휴·추가휴일). 주말은 포함하지 않으며 {@code BusinessDayCalendar} 규칙으로 별도 제외.
     * merchantCode·masterDistCode 생략 시 전 가맹.
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> listMerchantNonBusinessDates(String fromRaw, String toRaw,
                                                                  String merchantCode, String masterDistCode) {
        LocalDate from = parseDate(fromRaw);
        LocalDate to = parseDate(toRaw);
        if (from == null || to == null || to.isBefore(from)) {
            return List.of();
        }
        String wantMerchant = nz(merchantCode);
        String wantMasterDist = nz(masterDistCode);
        Map<Long, OrgUnit> byId = loadOrgUnitsById();
        Map<Long, List<String>> datesByMasterDist = new HashMap<>();
        List<Map<String, Object>> items = new ArrayList<>();
        for (OrgUnit m : sortedMerchants(byId)) {
            String code = nz(m.getCode());
            if (!wantMerchant.isEmpty() && !wantMerchant.equalsIgnoreCase(code)) {
                continue;
            }
            Long mdId = masterDistSettlementCronZoneService.findNearestMasterDistOrgId(m.getId()).orElse(null);
            OrgUnit md = mdId != null ? byId.get(mdId) : null;
            String mdCode = md != null ? nz(md.getCode()) : null;
            if (!wantMasterDist.isEmpty() && (mdCode == null || !wantMasterDist.equalsIgnoreCase(mdCode))) {
                continue;
            }
            List<String> dates;
            if (mdId != null && datesByMasterDist.containsKey(mdId)) {
                dates = datesByMasterDist.get(mdId);
            } else {
                dates = settlementBusinessHolidayService.resolveNonBusinessDatesForMerchantCode(code).stream()
                        .filter(d -> !d.isBefore(from) && !d.isAfter(to))
                        .sorted()
                        .map(LocalDate::toString)
                        .toList();
                if (mdId != null) {
                    datesByMasterDist.put(mdId, dates);
                }
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("merchantCode", code);
            row.put("masterDistCode", mdCode);
            row.put("dates", dates);
            items.add(row);
        }
        return items;
    }

    public static boolean isValidDateRange(String fromRaw, String toRaw) {
        LocalDate from = parseDate(fromRaw);
        LocalDate to = parseDate(toRaw);
        return from != null && to != null && !to.isBefore(from);
    }

    /** 본사 영업일 프로필 참조 목록. 식별·이름·국가·총본사 기준 여부만 노출. */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> listBusinessDayProfiles() {
        HqApiConfig c = hqApiConfigRepository.findAll().stream().findFirst().orElse(null);
        if (c == null || !StringUtils.hasText(c.getBusinessDaySettingsJson())) {
            return List.of();
        }
        List<Map<?, ?>> rows = new ArrayList<>();
        try {
            Object parsed = objectMapper.readValue(c.getBusinessDaySettingsJson().trim(), Object.class);
            if (parsed instanceof List<?> l) {
                for (Object it : l) {
                    if (it instanceof Map<?, ?> mm) {
                        rows.add(mm);
                    }
                }
            }
        } catch (Exception e) {
            return List.of();
        }
        String defId = nz(c.getHqDefaultBusinessDayProfileId());
        if (defId.isEmpty() && !rows.isEmpty()) {
            defId = str(rows.get(0).get("id"));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<?, ?> r : rows) {
            String id = str(r.get("id"));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", id);
            row.put("name", str(r.get("name")));
            row.put("countryCode", r.get("countryCode") == null ? "KR" : str(r.get("countryCode")));
            row.put("hqDefaultYn", !defId.isEmpty() && defId.equals(id) ? "Y" : "N");
            items.add(row);
        }
        return items;
    }

    private Map<Long, OrgUnit> loadOrgUnitsById() {
        Map<Long, OrgUnit> byId = new LinkedHashMap<>();
        for (OrgUnit o : orgUnitRepository.findAll()) {
            if (o.getId() != null) {
                byId.put(o.getId(), o);
            }
        }
        return byId;
    }

    private static List<OrgUnit> sortedMerchants(Map<Long, OrgUnit> byId) {
        return byId.values().stream()
                .filter(o -> o.getOrgLevel() == OrgLevel.MERCHANT && !nz(o.getCode()).isEmpty())
                .sorted(Comparator.comparing((OrgUnit o) -> nz(o.getCode()), String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private record HolidayMeta(String profileName, String countryCode, String source, boolean managedByHq) {}

    /** {@link SettlementBusinessHolidayService} 의 총판 유효 영업일 선택 순서와 동일하게 출처를 판별. */
    private HolidayMeta resolveHolidayMeta(OrgUnit merchant, OrgUnit md, Map<Long, OrgUnit> byId,
                                           Map<Long, Map<String, Object>> regionalCache) {
        Map<String, String> meta = settlementBusinessHolidayService.resolveHolidayProfileMetaForOrgUnitId(merchant.getId());
        Long parentId = md != null ? md.getParentId() : merchant.getParentId();
        boolean managedByHq = isParentRegionalHolidayManagedByHq(parentId, byId, regionalCache);
        boolean hasInherited = hasInheritedRegionalHoliday(parentId, byId, regionalCache);
        String source;
        if (md == null) {
            source = !hasInherited ? "NONE" : (managedByHq ? "HQ_LOCKED_REGIONAL" : "INHERITED_REGIONAL");
        } else {
            Map<String, Object> own = regionalSettingsOf(md.getId(), regionalCache);
            if (managedByHq && hasInherited) {
                source = "HQ_LOCKED_REGIONAL";
            } else if (hasOwnHolidaySetting(own)) {
                source = "MASTER_DIST_OWN";
            } else if (hasInherited) {
                source = "INHERITED_REGIONAL";
            } else if (hasHolidaySlice(own)) {
                source = "MASTER_DIST_OWN";
            } else {
                source = "NONE";
            }
        }
        return new HolidayMeta(nz(meta.get("profileName")), nz(meta.get("countryCode")), source, managedByHq);
    }

    private boolean isParentRegionalHolidayManagedByHq(Long parentId, Map<Long, OrgUnit> byId,
                                                       Map<Long, Map<String, Object>> regionalCache) {
        Long cur = parentId;
        Set<Long> seen = new HashSet<>();
        while (cur != null && seen.add(cur)) {
            OrgUnit org = byId.get(cur);
            if (org == null) {
                break;
            }
            if (org.getOrgLevel() == OrgLevel.REGIONAL) {
                return "Y".equalsIgnoreCase(str(regionalSettingsOf(org.getId(), regionalCache)
                        .get("holidayManagedByHeadquartersYn")));
            }
            cur = org.getParentId();
        }
        return false;
    }

    private boolean hasInheritedRegionalHoliday(Long parentId, Map<Long, OrgUnit> byId,
                                                Map<Long, Map<String, Object>> regionalCache) {
        Long cur = parentId;
        Set<Long> seen = new HashSet<>();
        while (cur != null && seen.add(cur)) {
            OrgUnit org = byId.get(cur);
            if (org == null) {
                break;
            }
            if (org.getOrgLevel() == OrgLevel.REGIONAL
                    && hasHolidaySlice(regionalSettingsOf(org.getId(), regionalCache))) {
                return true;
            }
            cur = org.getParentId();
        }
        return false;
    }

    private Map<String, Object> regionalSettingsOf(Long orgUnitId, Map<Long, Map<String, Object>> cache) {
        return cache.computeIfAbsent(orgUnitId, id -> {
            Map<String, Object> rs = merchantProfileRepository.findByOrgUnitId(id)
                    .map(mp -> parseRegionalSettings(mp.getRegionalSettings()))
                    .orElse(null);
            return rs != null ? rs : Map.of();
        });
    }

    private static boolean hasOwnHolidaySetting(Map<String, Object> rs) {
        return !str(rs.get("holidayProfileName")).isEmpty()
                || !str(rs.get("holidayCountryCode")).isEmpty()
                || !str(rs.get("holidayCountryCodes")).isEmpty()
                || !str(rs.get("businessHolidayExtraDates")).isEmpty();
    }

    private static boolean hasHolidaySlice(Map<String, Object> rs) {
        return hasOwnHolidaySetting(rs) || !str(rs.get("holidayProfileCountry")).isEmpty();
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

    @SuppressWarnings("unchecked")
    private List<PaymentTxnRow> loadPaymentTxnRows(LocalDateTime fromTs, LocalDateTime toExclusive,
                                                   String merchantCode, String currency) {
        String sql = """
                SELECT t.trn_id,
                       COALESCE(t.paid_at, t.created_at) AS payment_ts,
                       UPPER(TRIM(COALESCE(t.van, ''))) AS van_raw,
                       TRIM(COALESCE(t.pg_cd, '')) AS pg_cd,
                       UPPER(TRIM(COALESCE(NULLIF(t.cur_type, ''), 'KRW'))) AS currency,
                       TRIM(t.merchant_id) AS merchant_id,
                       TRIM(COALESCE(t.status, '')) AS status,
                       COALESCE(t.amt_krw, 0) AS amt,
                       TRIM(COALESCE(t.customer_nm, '')) AS customer_nm,
                       TRIM(COALESCE(t.route_no, '')) AS route_no,
                       TRIM(COALESCE(t.order_no, '')) AS order_no,
                       TRIM(COALESCE(t.pay_no, '')) AS pay_no,
                       TRIM(COALESCE(t.approval_no, '')) AS approval_no,
                       TRIM(COALESCE(t.chill_transaction_id, '')) AS chill_txn_id,
                       TRIM(COALESCE(t.customer_id, '')) AS customer_id
                FROM pg_trnsctn t
                WHERE COALESCE(t.paid_at, t.created_at) >= :fromTs
                  AND COALESCE(t.paid_at, t.created_at) < :toEx
                ORDER BY COALESCE(t.paid_at, t.created_at) DESC, t.trn_id DESC
                """;
        Query q = entityManager.createNativeQuery(sql);
        q.setParameter("fromTs", fromTs);
        q.setParameter("toEx", toExclusive);
        List<Object[]> raw = q.getResultList();
        List<PaymentTxnRow> rows = new ArrayList<>();
        String merchantWant = merchantCode != null ? merchantCode.trim() : "";
        String curWant = currency != null ? currency.trim().toUpperCase(Locale.ROOT) : "";
        for (Object[] r : raw) {
            PaymentTxnRow row = new PaymentTxnRow();
            row.trnId = str(r[0]);
            if (r[1] instanceof LocalDateTime ldt) {
                row.paymentTs = ldt;
            } else if (r[1] instanceof java.sql.Timestamp ts) {
                row.paymentTs = ts.toLocalDateTime();
            } else if (r[1] != null) {
                row.paymentTs = LocalDateTime.parse(r[1].toString().replace(' ', 'T').substring(0, 19));
            }
            row.paymentDate = formatPaymentDateForExport(row.paymentTs);
            row.van = str(r[2]);
            row.pgCd = str(r[3]);
            row.currency = str(r[4]);
            row.merchantId = str(r[5]);
            row.status = str(r[6]);
            row.amount = toDouble(r[7]);
            row.customerName = str(r[8]);
            row.routeNo = str(r[9]);
            row.orderNo = str(r[10]);
            row.payNo = str(r[11]);
            row.approvalNo = str(r[12]);
            row.chillTxnId = str(r[13]);
            row.customerId = str(r[14]);
            if (!StringUtils.hasText(row.trnId)) {
                continue;
            }
            if (!merchantWant.isEmpty() && !merchantWant.equals(row.merchantId)) {
                continue;
            }
            if (!curWant.isEmpty() && !curWant.equals(row.currency)) {
                continue;
            }
            rows.add(row);
        }
        return rows;
    }

    @SuppressWarnings("unchecked")
    private List<TxnExportRow> loadTxnExportRows(LocalDateTime fromTs, LocalDateTime toExclusive) {
        String sql = """
                SELECT t.trn_id,
                       COALESCE(t.paid_at, t.created_at) AS payment_ts,
                       UPPER(TRIM(COALESCE(t.van, ''))) AS van_raw,
                       TRIM(COALESCE(t.pg_cd, '')) AS pg_cd,
                       UPPER(TRIM(COALESCE(NULLIF(t.cur_type, ''), 'KRW'))) AS currency,
                       TRIM(t.merchant_id) AS merchant_id,
                       TRIM(COALESCE(t.status, '')) AS status,
                       COALESCE(t.amt_krw, 0) AS amt,
                       TRIM(COALESCE(t.customer_nm, '')) AS customer_nm,
                       TRIM(COALESCE(t.route_no, '')) AS route_no
                FROM pg_trnsctn t
                WHERE COALESCE(t.paid_at, t.created_at) >= :fromTs
                  AND COALESCE(t.paid_at, t.created_at) < :toEx
                ORDER BY 2, 3, 6, 1
                """;
        Query q = entityManager.createNativeQuery(sql);
        q.setParameter("fromTs", fromTs);
        q.setParameter("toEx", toExclusive);
        List<Object[]> raw = q.getResultList();
        List<TxnExportRow> rows = new ArrayList<>();
        for (Object[] r : raw) {
            TxnExportRow row = new TxnExportRow();
            row.trnId = str(r[0]);
            LocalDateTime paymentTs = null;
            if (r[1] instanceof LocalDateTime ldt) {
                paymentTs = ldt;
            } else if (r[1] instanceof java.sql.Timestamp ts) {
                paymentTs = ts.toLocalDateTime();
            } else if (r[1] != null) {
                paymentTs = LocalDateTime.parse(r[1].toString().replace(' ', 'T').substring(0, 19));
            }
            row.paymentDate = formatPaymentDateForExport(paymentTs);
            row.van = str(r[2]);
            row.pgCd = str(r[3]);
            row.currency = str(r[4]);
            row.merchantId = str(r[5]);
            row.status = str(r[6]);
            row.amount = toDouble(r[7]);
            row.customerName = str(r[8]);
            row.routeNo = str(r[9]);
            if (!StringUtils.hasText(row.trnId)) {
                continue;
            }
            rows.add(row);
        }
        return rows;
    }

    private SandboxIndex loadSandboxIndex() {
        SandboxIndex idx = new SandboxIndex();
        for (PgAgency a : pgAgencyRepository.findAll()) {
            String pgCd = PgVendor.normalizePgCdKey(a.getPgCd());
            if (pgCd.isBlank()) {
                continue;
            }
            idx.agencyByPgCd.put(pgCd, a);
            String family = vendorFamily(a.getPgCd());
            if (!family.isBlank()) {
                idx.agenciesByFamily.computeIfAbsent(family, k -> new ArrayList<>()).add(a);
            }
            String route = agencyRoute(a);
            if (!family.isBlank() && !route.isBlank()) {
                if (isSandboxAgency(a)) {
                    idx.sandboxRoutesByFamily.computeIfAbsent(family, k -> new HashSet<>()).add(route);
                } else {
                    idx.liveRoutesByFamily.computeIfAbsent(family, k -> new HashSet<>()).add(route);
                }
            }
        }
        Map<Long, String> merchantCodeByOrgId = new HashMap<>();
        for (OrgUnit ou : orgUnitRepository.findAll()) {
            if (ou.getId() != null && StringUtils.hasText(ou.getCode())) {
                merchantCodeByOrgId.put(ou.getId(), ou.getCode().trim());
            }
        }
        for (MerchantPgBinding b : merchantPgBindingRepository.findAll()) {
            String merchant = merchantCodeByOrgId.get(b.getOrgUnitId());
            String pgCd = PgVendor.normalizePgCdKey(b.getPgCd());
            if (!StringUtils.hasText(merchant) || pgCd.isBlank()) {
                continue;
            }
            idx.bindingsByMerchant.computeIfAbsent(merchant, k -> new ArrayList<>()).add(pgCd);
        }
        return idx;
    }

  /** sandbox | test_customer | null */
    private String excludeReason(TxnExportRow row, SandboxIndex idx, List<String> customerKeywords) {
        return excludeReasonRow(row, idx, customerKeywords);
    }

    private String excludeReason(PaymentTxnRow row, SandboxIndex idx, List<String> customerKeywords) {
        return excludeReasonRow(row, idx, customerKeywords);
    }

    private String excludeReasonRow(TxnExportRow row, SandboxIndex idx, List<String> customerKeywords) {
        if (isSandboxTxn(row, idx)) {
            return "sandbox";
        }
        if (isTestCustomerName(row.customerName, customerKeywords)) {
            return "test_customer";
        }
        return null;
    }

    private boolean isSandboxTxn(PaymentTxnRow row, SandboxIndex idx) {
        return isSandboxTxnRow(row, idx);
    }

    private boolean isSandboxTxn(TxnExportRow row, SandboxIndex idx) {
        return isSandboxTxnRow(row, idx);
    }

    private boolean isSandboxTxnRow(TxnExportRow row, SandboxIndex idx) {
        PgAgency agency = resolveAgency(row, idx);
        if (agency != null && isSandboxAgency(agency)) {
            return true;
        }
        /* pg_cd가 비었거나 기본 코드로만 남은 거래: 같은 벤더에서 샌드박스 대행사만 쓰는 Route면 샌드박스 */
        return isSandboxOnlyRoute(row, idx);
    }

    private boolean isSandboxOnlyRoute(PaymentTxnRow row, SandboxIndex idx) {
        return isSandboxOnlyRouteRow(row, idx);
    }

    private boolean isSandboxOnlyRoute(TxnExportRow row, SandboxIndex idx) {
        return isSandboxOnlyRouteRow(row, idx);
    }

    private boolean isSandboxOnlyRouteRow(TxnExportRow row, SandboxIndex idx) {
        String route = normalizeRoute(row.routeNo);
        if (route.isBlank()) {
            return false;
        }
        String family = vendorFamily(StringUtils.hasText(row.pgCd) ? row.pgCd : row.van);
        if (family.isBlank()) {
            family = vendorFamily(row.van);
        }
        if (family.isBlank()) {
            return false;
        }
        Set<String> sandboxRoutes = idx.sandboxRoutesByFamily.getOrDefault(family, Set.of());
        Set<String> liveRoutes = idx.liveRoutesByFamily.getOrDefault(family, Set.of());
        return sandboxRoutes.contains(route) && !liveRoutes.contains(route);
    }

    private static String agencyRoute(PgAgency agency) {
        return agency.getRouteNo() == null ? "" : normalizeRoute(String.valueOf(agency.getRouteNo()));
    }

    private static String normalizeRoute(String route) {
        if (route == null) {
            return "";
        }
        String t = route.trim();
        if (t.isEmpty()) {
            return "";
        }
        try {
            return String.valueOf(Integer.parseInt(t));
        } catch (NumberFormatException ignored) {
            return t;
        }
    }

    private PgAgency resolveAgency(PaymentTxnRow row, SandboxIndex idx) {
        return resolveAgencyRow(row, idx);
    }

    private PgAgency resolveAgency(TxnExportRow row, SandboxIndex idx) {
        return resolveAgencyRow(row, idx);
    }

    private PgAgency resolveAgencyRow(TxnExportRow row, SandboxIndex idx) {
        String pgCd = PgVendor.normalizePgCdKey(row.pgCd);
        if (!pgCd.isBlank()) {
            PgAgency direct = idx.agencyByPgCd.get(pgCd);
            if (direct != null) {
                return direct;
            }
        }
        String family = vendorFamily(StringUtils.hasText(row.pgCd) ? row.pgCd : row.van);
        if (family.isBlank()) {
            return null;
        }
        List<String> bound = idx.bindingsByMerchant.getOrDefault(row.merchantId, List.of());
        List<PgAgency> matched = new ArrayList<>();
        for (String boundCd : bound) {
            PgAgency a = idx.agencyByPgCd.get(boundCd);
            if (a != null && family.equals(vendorFamily(a.getPgCd()))) {
                matched.add(a);
            }
        }
        if (matched.size() == 1) {
            return matched.get(0);
        }
        if (!matched.isEmpty() && matched.stream().allMatch(OpsExportService::isSandboxAgency)) {
            return matched.get(0);
        }
        if (!matched.isEmpty() && matched.stream().noneMatch(OpsExportService::isSandboxAgency)) {
            return matched.get(0);
        }
        List<PgAgency> familyAgencies = idx.agenciesByFamily.getOrDefault(family, List.of());
        if (familyAgencies.size() == 1) {
            return familyAgencies.get(0);
        }
        return null;
    }

    private static boolean isSandboxAgency(PgAgency agency) {
        String yn = agency.getSandboxYn();
        return yn == null || !"N".equalsIgnoreCase(yn.trim());
    }

    static boolean isTestCustomerName(String name) {
        return isTestCustomerName(name, defaultCustomerNameKeywords());
    }

    static boolean isTestCustomerName(String name, List<String> keywords) {
        String u = name == null ? "" : name.trim().toUpperCase(Locale.ROOT);
        if (u.isEmpty() || keywords == null || keywords.isEmpty()) {
            return false;
        }
        for (String keyword : keywords) {
            if (keyword != null && !keyword.isBlank() && u.contains(keyword.trim().toUpperCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    /** customerNames 파라미터가 없으면 기본 문구. 빈 값이면 고객명 필터를 쓰지 않는다. */
    static List<String> parseCustomerNameKeywords(String raw) {
        if (raw == null) {
            return defaultCustomerNameKeywords();
        }
        List<String> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String part : raw.split(",", -1)) {
            String value = part == null ? "" : part.trim().replaceAll("\\s+", " ");
            if (value.isEmpty()) {
                continue;
            }
            if (value.length() > 40) {
                value = value.substring(0, 40);
            }
            String key = value.toUpperCase(Locale.ROOT);
            if (!seen.add(key)) {
                continue;
            }
            out.add(key);
            if (out.size() >= 50) {
                break;
            }
        }
        return out;
    }

    static List<String> defaultCustomerNameKeywords() {
        return List.of("TEST", "SANDBOX", "RICK JAMES");
    }

    static class TxnExportRow {
        String trnId = "";
        String paymentDate = "";
        String van = "";
        String pgCd = "";
        String currency = "";
        String merchantId = "";
        String status = "";
        double amount;
        String customerName = "";
        String routeNo = "";
    }

    static final class PaymentTxnRow extends TxnExportRow {
        LocalDateTime paymentTs;
        String orderNo = "";
        String payNo = "";
        String approvalNo = "";
        String chillTxnId = "";
        String customerId = "";
    }

    private static final class SandboxIndex {
        final Map<String, PgAgency> agencyByPgCd = new HashMap<>();
        final Map<String, List<PgAgency>> agenciesByFamily = new HashMap<>();
        final Map<String, List<String>> bindingsByMerchant = new HashMap<>();
        final Map<String, Set<String>> sandboxRoutesByFamily = new HashMap<>();
        final Map<String, Set<String>> liveRoutesByFamily = new HashMap<>();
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

    public static LocalDate parseDateOrNull(String raw) {
        return parseDate(raw);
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
