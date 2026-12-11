package com.pg.service;

import com.pg.api.dto.PageResult;
import com.pg.api.dto.PayListItemDto;
import com.pg.api.dto.PayListRowContext;
import com.pg.api.dto.PayListSearchRequest;
import com.pg.api.dto.TxnDualLineSpec;
import com.pg.entity.AppUser;
import com.pg.entity.ChargebackFeeTier;
import com.pg.entity.CommissionPolicy;
import com.pg.entity.DistributionFeeConfig;
import com.pg.entity.MerchantPgBinding;
import com.pg.entity.MerchantProfile;
import com.pg.entity.OrgLevel;
import com.pg.entity.OrgUnit;
import com.pg.entity.PgTrnsctn;
import com.pg.entity.SplitPayInstallment;
import com.pg.entity.SettlementSetting;
import com.pg.repository.CommissionPolicyRepository;
import com.pg.repository.DistributionFeeConfigRepository;
import com.pg.repository.MerchantPgBindingRepository;
import com.pg.repository.MerchantProfileRepository;
import com.pg.repository.OrgUnitRepository;
import com.pg.repository.PgTrnsctnRepository;
import com.pg.repository.SettlementSettingRepository;
import com.pg.service.settlement.FeeListTxnAmountService;
import com.pg.util.FeeCurrencyRoundResolver;
import com.pg.service.settlement.SettlementBusinessHolidayService;
import com.pg.service.settlement.SettlementExpectedDateResolver;
import com.pg.entity.CommissionPolicy;
import com.pg.util.FeeCurrencyRoundResolver;
import com.pg.util.FeeListRoundingPolicy;
import com.pg.util.MerchantDisplayCurrencyResolver;
import com.pg.util.PayerCountryIso2Util;
import com.pg.util.PayDisplayCurrency;
import com.pg.util.PayListOperationalDayBounds;
import com.pg.util.PayListStatusBarBuckets;
import com.pg.util.PgTrnsctnTxnClock;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PayListService {

    private final PgTrnsctnRepository trnsctnRepository;
    private final OrgUnitRepository orgUnitRepository;
    private final MerchantProfileRepository merchantProfileRepository;
    private final MerchantPgBindingRepository merchantPgBindingRepository;
    private final DistributionFeeConfigRepository distributionFeeConfigRepository;
    private final CommissionPolicyRepository commissionPolicyRepository;
    private final SettlementSettingRepository settlementSettingRepository;
    private final HqNotifyMappingService hqNotifyMappingService;
    private final PayFollowPolicyService payFollowPolicyService;
    private final OrgAccessService orgAccessService;
    private final HqLedgerSysSettingsService hqLedgerSysSettingsService;
    private final MasterDistSettlementCronZoneService masterDistSettlementCronZoneService;
    private final SettlementBusinessHolidayService settlementBusinessHolidayService;
    private final CommissionService commissionService;
    private final FeeListTxnAmountService feeListTxnAmountService;
    private final com.pg.service.settlement.PgTrnsctnSummaryScanFetcher pgTrnsctnSummaryScanFetcher;
    private final OutcomeReasonTranslateService outcomeReasonTranslateService;
    private final com.pg.urlpay.PayerGeoIpLookupService payerGeoIpLookupService;

    @PersistenceContext
    private EntityManager entityManager;

    public PayListService(PgTrnsctnRepository trnsctnRepository,
                          OrgUnitRepository orgUnitRepository,
                          MerchantProfileRepository merchantProfileRepository,
                          MerchantPgBindingRepository merchantPgBindingRepository,
                          DistributionFeeConfigRepository distributionFeeConfigRepository,
                          CommissionPolicyRepository commissionPolicyRepository,
                          SettlementSettingRepository settlementSettingRepository,
                          HqNotifyMappingService hqNotifyMappingService,
                          PayFollowPolicyService payFollowPolicyService,
                          OrgAccessService orgAccessService,
                          HqLedgerSysSettingsService hqLedgerSysSettingsService,
                          MasterDistSettlementCronZoneService masterDistSettlementCronZoneService,
                          SettlementBusinessHolidayService settlementBusinessHolidayService,
                          CommissionService commissionService,
                          FeeListTxnAmountService feeListTxnAmountService,
                          com.pg.service.settlement.PgTrnsctnSummaryScanFetcher pgTrnsctnSummaryScanFetcher,
                          OutcomeReasonTranslateService outcomeReasonTranslateService,
                          com.pg.urlpay.PayerGeoIpLookupService payerGeoIpLookupService) {
        this.trnsctnRepository = trnsctnRepository;
        this.orgUnitRepository = orgUnitRepository;
        this.merchantProfileRepository = merchantProfileRepository;
        this.merchantPgBindingRepository = merchantPgBindingRepository;
        this.distributionFeeConfigRepository = distributionFeeConfigRepository;
        this.commissionPolicyRepository = commissionPolicyRepository;
        this.settlementSettingRepository = settlementSettingRepository;
        this.hqNotifyMappingService = hqNotifyMappingService;
        this.payFollowPolicyService = payFollowPolicyService;
        this.orgAccessService = orgAccessService;
        this.hqLedgerSysSettingsService = hqLedgerSysSettingsService;
        this.masterDistSettlementCronZoneService = masterDistSettlementCronZoneService;
        this.settlementBusinessHolidayService = settlementBusinessHolidayService;
        this.commissionService = commissionService;
        this.feeListTxnAmountService = feeListTxnAmountService;
        this.pgTrnsctnSummaryScanFetcher = pgTrnsctnSummaryScanFetcher;
        this.outcomeReasonTranslateService = outcomeReasonTranslateService;
        this.payerGeoIpLookupService = payerGeoIpLookupService;
    }

    /**
     * 통합 리포트 상세 — 수수료내역과 동일 건별 총수수료·부가세·정산액을 payList 행에 덮어씁니다.
     */
    private void applyFeeListAmountsToPayRow(Map<String, Object> row,
                                             PgTrnsctn t,
                                             PayListRowContext ctx,
                                             FeeCurrencyRoundResolver feeResolver,
                                             Map<String, CommissionPolicy> polCache,
                                             Map<String, Long> monthCbCountCache,
                                             Map<Long, List<ChargebackFeeTier>> tiersByPolicyId) {
        if (row == null || t == null || t.getMerchantId() == null || t.getMerchantId().isBlank()) {
            return;
        }
        String compId = t.getMerchantId().trim();
        CommissionPolicy pol = polCache.computeIfAbsent(compId,
                id -> commissionService.resolveCommissionPolicyForSettlement(id));
        String payCurKey = PayListItemDto.payCurKeyForFeeCompute(t, ctx);
        FeeListTxnAmountService.FeeListTxnAmounts amts = feeListTxnAmountService.compute(
                t, ctx, pol, payCurKey, feeResolver, monthCbCountCache, tiersByPolicyId);
        row.put("feeAmt", amts.totalFee());
        row.put("feeVat", amts.feeVat());
        row.put("settleAmt", amts.settlementAmt());
        row.put("settlementAmt", amts.settlementAmt());
        row.put("totalFee", amts.totalFee());
        row.put("expectedPayout", amts.expectedPayout());
        row.put("holdAmt", amts.rollingHoldEst());
        row.put("rollingHoldEst", amts.rollingHoldEst());
    }

    private void enrichPayListSettlementExpectedDate(Map<String, Object> row,
                                                     PgTrnsctn t,
                                                     PayListRowContext ctx,
                                                     Map<Long, Set<LocalDate>> holidayCache) {
        if (row == null || t == null || ctx == null || ctx.getSettlement() == null) {
            if (row != null) {
                row.put("expectedSettleDate", "—");
            }
            return;
        }
        String cycle = ctx.getSettlement().getCalcCycle();
        if (cycle == null || cycle.isBlank()) {
            row.put("expectedSettleDate", "—");
            return;
        }
        LocalDate trnDate = t.getCreatedAt() != null ? t.getCreatedAt().toLocalDate() : null;
        Object trnDateObj = row.get("trnDate");
        if (trnDateObj != null && !String.valueOf(trnDateObj).isBlank()) {
            try {
                trnDate = LocalDate.parse(String.valueOf(trnDateObj).trim());
            } catch (Exception ignored) {
                /* createdAt fallback */
            }
        }
        if (trnDate == null) {
            row.put("expectedSettleDate", "—");
            return;
        }
        Set<LocalDate> hol = Set.of();
        if (ctx.getProfile() != null && ctx.getProfile().getOrgUnitId() != null && holidayCache != null) {
            long orgUnitId = ctx.getProfile().getOrgUnitId();
            hol = holidayCache.computeIfAbsent(orgUnitId,
                    settlementBusinessHolidayService::resolveNonBusinessDatesForMerchantOrgUnitId);
        }
        String expected = SettlementExpectedDateResolver.formatExpectedSettlementDate(
                trnDate, t.getCreatedAt(), cycle.trim(), hol);
        row.put("expectedSettleDate", expected.isEmpty() ? "—" : expected);
    }

    /** 결제 목록 meta: 전산설정 기준 결제 통화(ISO 숫자·알파) — UI 폴백·표시 연동 */
    public void putHqLedgerPayDisplayCurrencyMeta(Map<String, Object> meta) {
        if (meta == null) {
            return;
        }
        var ls = hqLedgerSysSettingsService.getOrCreate();
        String num = PayDisplayCurrency.normalizeIsoNum(ls.getPayDisplayCurrencyIsoNum());
        meta.put("hqPayDisplayCurrencyIsoNum", num);
        meta.put("hqPayDisplayCurrencyCode", PayDisplayCurrency.alphaFromIsoNum(num));
    }

    /** 결제·수수료 그리드 금액 표시 — {@code meta.feeCurrencyFormatByCur}(수수료내역과 동일) */
    public void putFeeCurrencyFormatMeta(Map<String, Object> meta) {
        if (meta == null) {
            return;
        }
        meta.put("feeCurrencyFormatByCur",
                FeeCurrencyRoundResolver.from(hqLedgerSysSettingsService.getOrCreate()).toClientByCurrencyMap());
    }

    private String hqLedgerPayDisplayCurrencyAlpha() {
        return PayDisplayCurrency.alphaFromSettings(hqLedgerSysSettingsService.getOrCreate());
    }

    private static String resolvePayListJpaSortProperty(String raw) {
        if (raw == null || raw.isBlank()) {
            return "createdAt";
        }
        return switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "createdat", "created_at" -> "createdAt";
            case "paidat", "paid_at" -> "paidAt";
            case "trnid", "trn_id" -> "trnId";
            case "amtkrw", "amt_krw" -> "amtKrw";
            case "merchantid", "merchant_id" -> "merchantId";
            case "orderno", "order_no" -> "orderNo";
            case "status" -> "status";
            case "curtype", "cur_type" -> "curType";
            default -> "createdAt";
        };
    }

    private static Pageable payListPageable(int page, int size, PayListSearchRequest req) {
        Sort.Direction dir = req.getSearchOrderDir() != null && "ASC".equalsIgnoreCase(req.getSearchOrderDir().trim())
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        String prop = resolvePayListJpaSortProperty(req.getSearchOrderBy());
        return PageRequest.of(page - 1, size, Sort.by(dir, prop).and(Sort.by(dir, "trnId")));
    }

    public PageResult<Map<String, Object>> search(PayListSearchRequest req, Authentication authentication) {
        if (req == null) {
            req = new PayListSearchRequest();
        }
        applyDefaultPayListSearchDates(req, authentication);
        PayListOperationalDayBounds.Bounds dayBounds = resolvePayListSearchBounds(req, authentication);
        LocalDateTime from = dayBounds.fromStdInclusive();
        LocalDateTime to = dayBounds.toStdInclusive();
        int page = Math.max(1, req.getPage());
        int maxSize = req.isListExport() ? 15_000 : 1_000;
        int size = Math.min(maxSize, Math.max(1, req.getSize()));
        Specification<PgTrnsctn> spec = buildSpecification(req, from, to, authentication);
        /*
         * Spring Data findAll(spec, pageable) 는 매 요청 COUNT(*) 를 먼저 돌린다.
         * 본사·당월처럼 매칭은 적어도 OR 기간조건 COUNT 가 테이블을 크게 보면 게이트웨이 504 가 난다.
         * size+1 로 내용만 읽고, 한 페이지에 다 들어오면 COUNT 를 생략한다.
         */
        int offset = (page - 1) * size;
        List<PgTrnsctn> fetched = fetchPayListPageWithoutCount(spec, req, offset, size + 1);
        boolean hasNext = fetched.size() > size;
        List<PgTrnsctn> pageContent = hasNext ? fetched.subList(0, size) : fetched;
        long totalElements;
        int totalPages;
        if (!hasNext) {
            totalElements = (long) offset + pageContent.size();
            totalPages = Math.max(1, page);
        } else if (page == 1 && pageContent.size() < size) {
            totalElements = pageContent.size();
            totalPages = 1;
        } else if (req.isSkipCount()) {
            totalElements = (long) offset + pageContent.size() + (hasNext ? 1 : 0);
            totalPages = hasNext ? page + 1 : Math.max(1, page);
        } else {
            totalElements = trnsctnRepository.count(spec);
            totalPages = size <= 0 ? 1 : (int) Math.max(1, (totalElements + size - 1) / size);
        }
        List<String> merchantCodes = pageContent.stream().map(PgTrnsctn::getMerchantId).distinct().collect(Collectors.toList());
        Map<String, PayListRowContext> ctxByCode = buildPayListRowContextMap(merchantCodes);

        HqNotifyMappingService.DisplayTransformCache displayCache = hqNotifyMappingService.loadDisplayTransformCache();
        AppUser payListViewer = (authentication != null && authentication.getPrincipal() instanceof AppUser u) ? u : null;
        ZoneId ledgerTz = hqLedgerSysSettingsService.resolveLedgerDisplayZoneId();
        ZoneId opTz = hqLedgerSysSettingsService.resolveOperationalDisplayZoneId();
        List<Map<String, Object>> list = new ArrayList<>();
        Map<Long, Set<LocalDate>> holidayCache = new HashMap<>();
        int rowNoStart = (page - 1) * size + 1;
        int rowIdx = 0;
        String payListVariant = req.getPayListVariant() != null && !req.getPayListVariant().isBlank()
                ? req.getPayListVariant().trim().toUpperCase(Locale.ROOT) : "";
        boolean integratedFeeListAligned = "INTEGRATED".equals(payListVariant);
        FeeCurrencyRoundResolver integratedFeeResolver = integratedFeeListAligned
                ? FeeCurrencyRoundResolver.from(hqLedgerSysSettingsService.getOrCreate()) : null;
        Map<String, CommissionPolicy> integratedPolCache = integratedFeeListAligned ? new HashMap<>() : null;
        Map<String, Long> integratedMonthCbCache = integratedFeeListAligned ? new HashMap<>() : null;
        Map<Long, List<ChargebackFeeTier>> integratedTiersByPolicyId = integratedFeeListAligned ? new HashMap<>() : null;
        for (PgTrnsctn t : pageContent) {
            PayListRowContext ctx = ctxByCode.get(t.getMerchantId());
            Map<String, Object> row = PayListItemDto.from(t, ctx, ledgerTz, opTz);
            if (integratedFeeListAligned && integratedFeeResolver != null) {
                applyFeeListAmountsToPayRow(row, t, ctx, integratedFeeResolver, integratedPolCache,
                        integratedMonthCbCache, integratedTiersByPolicyId);
            }
            enrichPayListSettlementExpectedDate(row, t, ctx, holidayCache);
            String pgCd = resolvePgCdForPayListRow(ctx, t);
            hqNotifyMappingService.applyDisplayTransform(displayCache, pgCd, row);
            if (!req.isSkipPayFollow()) {
                boolean payFollowJpay = PayFollowPolicyService.isJpayManualFollowTransaction(t);
                row.put("payFollowJpay", payFollowJpay);
                row.put("payFollowRefundApiOnly", PayFollowPolicyService.isRefundApiFollowTransaction(t));
                /* PAYSO 강제환불·JPAY 수동 = 빨간 pill + 수동 반영 확인 */
                row.put("payFollowManualReflectForce",
                        com.pg.util.PgAgencyPayFollowCapability.isManualReflectAction(
                                t.getVan(), com.pg.service.PayListActionService.PayFollowAction.FORCE_REFUND));
                row.put("payFollowHidden", false);
                row.put("payFollowRow", payFollowPolicyService.payFollowRowEnabled(payListViewer, t));
                row.put("payFollowVis", payFollowPolicyService.payFollowVisibility(t));
                String followPg = t.getVan() != null ? t.getVan().trim() : "";
                row.put("payFollowPgCd", followPg.isEmpty() ? pgCd : followPg);
                /* 멀티 PG 가맹: 행마다 「이 거래를 처리한 대행사」후속조치만 노출·활성 */
                row.put("payFollowPerTxnPg", true);
            }
            row.put("rowNo", rowNoStart + rowIdx);
            rowIdx++;
            list.add(row);
        }
        outcomeReasonTranslateService.applyToPayListRows(list, req.getAdminUiLocale());
        applyPayerOverviewLabels(list, req.getAdminUiLocale());
        if (req.isSkipPayFollow() && entityManager != null) {
            entityManager.clear();
        }
        PageResult<Map<String, Object>> pr = new PageResult<>();
        pr.setList(list);
        pr.setPage(page);
        pr.setSize(size);
        pr.setTotalElements(totalElements);
        pr.setTotalPages(totalPages);
        if (!req.isSkipMeta()) {
            try {
                Map<String, Object> meta = new LinkedHashMap<>();
                long totalForMeta = totalElements;
                List<PgTrnsctn> pageRows = pageContent;
                /*
                 * 상태바·금액요약은 동일 조건으로 최대 5만 건을 각각 다시 읽으면 504 가 난다.
                 * 소량(≤1000)이면 페이지 행을 재사용하거나, 부족분만큼 한 번만 읽어 둘 다 채운다.
                 * 대량이면 금액요약 생략·상태바는 상한 샘플(capped)만.
                 */
                List<PgTrnsctn> metaRows = null;
                boolean metaCapped = false;
                if (totalForMeta <= 0) {
                    metaRows = List.of();
                } else if (totalForMeta <= pageRows.size()) {
                    metaRows = pageRows;
                } else if (totalForMeta <= PAY_LIST_META_REUSE_LOADED_MAX) {
                    metaRows = fetchPayListFinancialSummaryRows(spec, req, (int) totalForMeta);
                } else {
                    metaRows = fetchPayListFinancialSummaryRows(spec, req, (int) PAY_LIST_META_REUSE_LOADED_MAX);
                    metaCapped = true;
                }
                Map<String, Object> bar = computePgTxnStatusBarFromRows(metaRows, req, authentication, metaCapped);
                meta.put("payListStatusBar", bar);
                if (!metaCapped && totalForMeta <= PAY_LIST_FIN_SUMMARY_COMPUTE_MAX) {
                    Map<String, Object> fin = computeFinancialSummaryFromRows(metaRows, authentication, req.getSearchOrderDir(), req.getPayListVariant());
                    if (fin != null) {
                        meta.put("payListFinancialSummary", fin);
                        if (Boolean.TRUE.equals(fin.get("capped"))) {
                            meta.put("payListFinancialCapped", true);
                            meta.put("payListFinancialCapNote",
                                    "집계 대상 건수가 많아 일부만 반영되었을 수 있습니다. 기간을 줄이거나 목록에서 상세 조회하세요.");
                        }
                    }
                } else {
                    meta.put("payListFinancialCapped", true);
                    meta.put("payListFinancialCapNote",
                            "검색 건수가 많아(" + totalForMeta + "건) 금액요약 계산을 생략했습니다. 기간을 줄이면 요약이 표시됩니다.");
                }
                meta.put("payFollowAllowed", payFollowPolicyService.allowedActionsForViewer(payListViewer));
                putHqLedgerPayDisplayCurrencyMeta(meta);
                putFeeCurrencyFormatMeta(meta);
                pr.setMeta(meta);
            } catch (RuntimeException ignored) {
                /* 집계 실패 시 목록만 반환 */
            }
        }
        return pr;
    }

    /**
     * 결제내역 페이지 본문 — COUNT 없이 OFFSET/LIMIT 로만 조회(504 완화).
     */
    private List<PgTrnsctn> fetchPayListPageWithoutCount(Specification<PgTrnsctn> spec,
                                                         PayListSearchRequest req,
                                                         int offset,
                                                         int limit) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PgTrnsctn> cq = cb.createQuery(PgTrnsctn.class);
        Root<PgTrnsctn> root = cq.from(PgTrnsctn.class);
        cq.select(root);
        if (spec != null) {
            Predicate pred = spec.toPredicate(root, cq, cb);
            if (pred != null) {
                cq.where(pred);
            }
        }
        boolean asc = sortDirectionFromSearchOrderDir(req.getSearchOrderDir()).isAscending();
        String prop = resolvePayListJpaSortProperty(req.getSearchOrderBy());
        if (asc) {
            cq.orderBy(cb.asc(root.get(prop)), cb.asc(root.get("trnId")));
        } else {
            cq.orderBy(cb.desc(root.get(prop)), cb.desc(root.get("trnId")));
        }
        return entityManager.createQuery(cq)
                .setFirstResult(Math.max(0, offset))
                .setMaxResults(Math.max(1, limit))
                .getResultList();
    }

    /**
     * 정산 집계와 동일한 기간 창으로 {@link PgTrnsctnRepository#findForSettlement} 거래를 읽어
     * 결제내역 그리드와 동일한 행 맵을 구성한다(노티 매핑 display 변환 포함).
     */
    public static final class SettlementWindowPayRows {
        private final List<Map<String, Object>> rows;
        private final boolean truncated;

        public SettlementWindowPayRows(List<Map<String, Object>> rows, boolean truncated) {
            this.rows = rows;
            this.truncated = truncated;
        }

        public List<Map<String, Object>> getRows() {
            return rows;
        }

        public boolean isTruncated() {
            return truncated;
        }
    }

    public SettlementWindowPayRows listRowsForSettlementWindow(String merchantId,
                                                               LocalDateTime fromDt,
                                                               LocalDateTime toDt,
                                                               int maxRows) {
        if (merchantId == null || merchantId.isBlank()) {
            return new SettlementWindowPayRows(List.of(), false);
        }
        int cap = Math.max(1, Math.min(maxRows, 5000));
        List<PgTrnsctn> full = trnsctnRepository.findForSettlement(merchantId.trim(), fromDt, toDt);
        boolean truncated = full.size() > cap;
        List<PgTrnsctn> txs = truncated ? new ArrayList<>(full.subList(0, cap)) : full;
        List<String> codes = txs.stream().map(PgTrnsctn::getMerchantId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<String, PayListRowContext> ctxByCode = buildPayListRowContextMap(codes);
        HqNotifyMappingService.DisplayTransformCache displayCache = hqNotifyMappingService.loadDisplayTransformCache();
        ZoneId ledgerTz = hqLedgerSysSettingsService.resolveLedgerDisplayZoneId();
        ZoneId opTz = hqLedgerSysSettingsService.resolveOperationalDisplayZoneId();
        List<Map<String, Object>> list = new ArrayList<>(txs.size());
        for (PgTrnsctn t : txs) {
            PayListRowContext base = ctxByCode.get(t.getMerchantId());
            PayListRowContext ctx = base != null ? base.withOmitSettlementFeeFromApprovedTxnBreakdown(true) : null;
            Map<String, Object> row = PayListItemDto.from(t, ctx, ledgerTz, opTz);
            String pgCd = resolvePgCdForPayListRow(ctx, t);
            hqNotifyMappingService.applyDisplayTransform(displayCache, pgCd, row);
            row.put("payFollowRow", Boolean.FALSE);
            list.add(row);
        }
        return new SettlementWindowPayRows(list, truncated);
    }

    /**
     * 결제관리 payList: 기간 미입력 시 전일~당일.
     * 달력 기준 = 전산설정 <strong>운영 시간대</strong> (PC·JVM 로컬 금지).
     */
    private void applyDefaultPayListSearchDates(PayListSearchRequest req) {
        applyDefaultPayListSearchDates(req, org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication());
    }

    private void applyDefaultPayListSearchDates(PayListSearchRequest req, Authentication authentication) {
        if (req.getSearchFromDate() != null || req.getSearchToDate() != null) {
            return;
        }
        LocalDate today = PayListOperationalDayBounds.todayOperational(resolvePayListSearchZone(authentication));
        req.setSearchFromDate(today.minusDays(1));
        req.setSearchToDate(today);
    }

    /**
     * 검색일(YYYY-MM-DD) = 운영 달력 → {@code paid_at}(표준 naive) 조회 구간.
     * 총판 이하 로그인에서 총판 거래시간이 있으면 그 나라 달력을 씁니다.
     */
    private PayListOperationalDayBounds.Bounds resolvePayListSearchBounds(PayListSearchRequest req) {
        return resolvePayListSearchBounds(req,
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication());
    }

    private PayListOperationalDayBounds.Bounds resolvePayListSearchBounds(PayListSearchRequest req, Authentication authentication) {
        return PayListOperationalDayBounds.toStandardWallInclusive(
                req != null ? req.getSearchFromDate() : null,
                req != null ? req.getSearchToDate() : null,
                resolvePayListSearchZone(authentication),
                hqLedgerSysSettingsService.resolveLedgerDisplayZoneId());
    }

    private ZoneId resolvePayListSearchZone(Authentication authentication) {
        ZoneId operational = hqLedgerSysSettingsService.resolveOperationalDisplayZoneId();
        AppUser user = authentication != null && authentication.getPrincipal() instanceof AppUser u ? u : null;
        if (user == null || user.getOrgUnitCode() == null || user.getOrgUnitCode().isBlank()) {
            return operational;
        }
        Optional<OrgUnit> ou = orgUnitRepository.findByCode(user.getOrgUnitCode().trim());
        if (ou.isEmpty()) {
            ou = orgUnitRepository.findByCodeIgnoreCase(user.getOrgUnitCode().trim());
        }
        if (ou.isEmpty()) {
            return operational;
        }
        OrgLevel lvl = ou.get().getOrgLevel();
        if (lvl == OrgLevel.HEADQUARTERS || lvl == OrgLevel.REGIONAL) {
            return operational;
        }
        var md = masterDistSettlementCronZoneService.resolveTxnDualLineSpecForOrgUnitId(ou.get().getId());
        if (md.isPresent() && md.get().displayZone1() != null) {
            return md.get().displayZone1();
        }
        return operational;
    }

    /** 결제·수수료 목록 등에서 가맹점 코드 집합에 대해 컨텍스트를 한 번에 구성한다. */
    public Map<String, PayListRowContext> buildPayListRowContextMap(Collection<String> merchantCodes) {
        Map<String, PayListRowContext> ctxByCode = new HashMap<>();
        if (merchantCodes == null || merchantCodes.isEmpty()) {
            return ctxByCode;
        }
        Set<String> codes = merchantCodes.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
        if (codes.isEmpty()) {
            return ctxByCode;
        }

        List<OrgUnit> merchants = orgUnitRepository.findByCodeIn(codes);
        Map<String, OrgUnit> ouByCode = merchants.stream()
                .collect(Collectors.toMap(OrgUnit::getCode, Function.identity(), (a, b) -> a));

        Map<Long, OrgUnit> byId = new HashMap<>();
        for (OrgUnit m : merchants) {
            byId.put(m.getId(), m);
        }
        Set<Long> frontier = new HashSet<>();
        for (OrgUnit m : merchants) {
            Long pid = m.getParentId();
            if (pid != null && !byId.containsKey(pid)) {
                frontier.add(pid);
            }
        }
        while (!frontier.isEmpty()) {
            List<OrgUnit> batch = orgUnitRepository.findAllById(frontier);
            if (batch.isEmpty()) {
                break;
            }
            frontier.clear();
            for (OrgUnit p : batch) {
                byId.put(p.getId(), p);
                Long pid = p.getParentId();
                if (pid != null && !byId.containsKey(pid)) {
                    frontier.add(pid);
                }
            }
        }

        Map<Long, MerchantProfile> profileByOrgId = new HashMap<>();
        if (!byId.isEmpty()) {
            for (MerchantProfile mp : merchantProfileRepository.findByOrgUnitIdIn(byId.keySet())) {
                profileByOrgId.putIfAbsent(mp.getOrgUnitId(), mp);
            }
        }

        Set<Long> merchantOrgIds = merchants.stream().map(OrgUnit::getId).collect(Collectors.toSet());
        Map<Long, List<MerchantPgBinding>> bindingsByOrgId = new HashMap<>();
        if (!merchantOrgIds.isEmpty()) {
            for (MerchantPgBinding b : merchantPgBindingRepository.findByOrgUnitIdInOrderByOrgUnitIdAscSortOrderAsc(merchantOrgIds)) {
                bindingsByOrgId.computeIfAbsent(b.getOrgUnitId(), k -> new ArrayList<>()).add(b);
            }
        }

        Map<String, DistributionFeeConfig> distByCompId = distributionFeeConfigRepository.findByCompIdIn(codes).stream()
                .collect(Collectors.toMap(DistributionFeeConfig::getCompId, d -> d, (a, b) -> a));

        Map<Long, SettlementSetting> settlementByOrgId = new HashMap<>();
        if (!merchantOrgIds.isEmpty()) {
            for (SettlementSetting ss : settlementSettingRepository.findByOrgUnitIdIn(merchantOrgIds)) {
                settlementByOrgId.putIfAbsent(ss.getOrgUnitId(), ss);
            }
        }

        for (String code : codes) {
            OrgUnit merchant = ouByCode.get(code);
            String compNm = merchant != null ? merchant.getName() : code;
            MerchantProfile profile = merchant != null ? profileByOrgId.get(merchant.getId()) : null;
            MerchantPgBinding binding = pickBindingFromList(merchant == null ? null : bindingsByOrgId.get(merchant.getId()));
            DistributionFeeConfig dist = distByCompId.get(code);
            CommissionPolicy pol = commissionService.resolveCommissionPolicyForSettlement(code);
            SettlementSetting ss = merchant == null ? null : settlementByOrgId.get(merchant.getId());
            String[] hier = hierarchyNames(merchant, byId);
            String[] hbc = hierarchyBaseCurrencies(merchant, byId, profileByOrgId);
            TxnDualLineSpec hqDual = hqLedgerSysSettingsService.resolveLedgerTxnDualLineSpec();
            if (merchant != null) {
                var mdDual = masterDistSettlementCronZoneService.resolveTxnDualLineSpecForOrgUnitId(merchant.getId());
                if (mdDual.isPresent()) {
                    TxnDualLineSpec d = mdDual.get();
                    ZoneId standard = hqLedgerSysSettingsService.resolveLedgerDisplayZoneId();
                    String tagStd = com.pg.util.LedgerZoneDisplayTag.zoneIdToShortTag(standard);
                    hqDual = new TxnDualLineSpec(d.tag1(), d.displayZone1(), tagStd, standard);
                }
            }
            ctxByCode.put(code, new PayListRowContext(compNm, profile, binding, dist, pol, ss,
                    hier[0], hier[1], hier[2],
                    hbc[0], hbc[1], hbc[2], false, hqDual));
        }
        return ctxByCode;
    }

    /** 상위 체인에서 REGIONAL·MASTER_DIST·MERCHANT 각각의 프로필 기준통화(콤마 목록의 첫 토큰) */
    private String[] hierarchyBaseCurrencies(OrgUnit merchant, Map<Long, OrgUnit> byId,
                                             Map<Long, MerchantProfile> profileByOrgId) {
        String regional = "";
        String master = "";
        String merch = "";
        if (merchant == null || byId == null || profileByOrgId == null) {
            return new String[] { regional, master, merch };
        }
        OrgUnit cur = merchant;
        for (int guard = 0; guard < 24 && cur != null; guard++) {
            MerchantProfile pf = profileByOrgId.get(cur.getId());
            String bc = pf != null && pf.getBaseCurrency() != null ? pf.getBaseCurrency() : "";
            if (bc != null && !bc.isBlank()) {
                String tok = firstCsvCurrencyToken(bc);
                if (!tok.isEmpty() && cur.getOrgLevel() != null) {
                    switch (cur.getOrgLevel()) {
                        case MERCHANT -> merch = tok;
                        case MASTER_DIST -> master = tok;
                        case REGIONAL -> regional = tok;
                        default -> { }
                    }
                }
            }
            Long pid = cur.getParentId();
            cur = pid != null ? byId.get(pid) : null;
        }
        return new String[] { regional, master, merch };
    }

    private static String firstCsvCurrencyToken(String bc) {
        if (bc == null) {
            return "";
        }
        String[] parts = bc.split(",\\s*");
        return parts.length > 0 ? parts[0].trim() : "";
    }

    /**
     * 가맹정산내역 등 단일 가맹점 코드에 대한 결제내역과 동일한 {@link PayListRowContext}(수수료·보류·상위조직명).
     */
    public PayListRowContext buildPayListRowContextForMerchant(String merchantCode) {
        if (merchantCode == null || merchantCode.isBlank()) {
            return null;
        }
        return buildPayListRowContextMap(List.of(merchantCode.trim())).get(merchantCode.trim());
    }

    /**
     * 금액요약 집계가 읽는 거래 행 상한. 과거에는 Page 기반으로 매 페이지마다 전체 COUNT·딥 OFFSET 을
     * 반복 실행(최대 500×400=20만 건 스캔)해 한 달 등 넓은 기간에서 504(게이트웨이 타임아웃)가 발생했다.
     * 이제 COUNT 없이 정렬·LIMIT 한 번으로 이 상한까지만 읽어 응답 시간을 항상 일정 범위로 제한한다.
     * 상한 초과분은 {@code capped} 로 표시하고 화면 안내로 알린다(기간 축소 권장).
     */
    private static final int PAY_LIST_FIN_SUMMARY_MAX_ROWS = 50_000;

    /**
     * 목록 페이지에 전 검색 건이 들어올 때 상태바·금액요약을 재조회하지 않고 재사용하는 상한.
     * 소량(예: 당월 수 건)에서도 COALESCE 기간조건 풀스캔이 두 번 더 돌면 504 가 날 수 있다.
     */
    private static final long PAY_LIST_META_REUSE_LOADED_MAX = 1_000L;

    /**
     * 금액요약(건별 수수료 계산)을 동기로 수행하는 검색 건수 상한. 이 값을 넘으면 요약을 생략하고
     * 목록·상태바만 즉시 반환해, 대용량 기간 검색에서 목록이 통째로 504 나는 것을 막는다.
     */
    private static final long PAY_LIST_FIN_SUMMARY_COMPUTE_MAX = 12_000L;

    /** 통합·결제·URL·챗봇·상계취소 — 수수료내역과 동일 건별 산식 상단 요약. 상태별 단일 화면은 null. */
    private static boolean usesFeeListAlignedPayListFinancialSummary(String variant) {
        if (variant == null || variant.isBlank()) {
            return true;
        }
        return switch (variant.trim().toUpperCase(Locale.ROOT)) {
            case "INTEGRATED", "NOTI", "URL_PAY", "CHATBOT_PAY", "OFFSET_CANCEL", "PAY_OVERVIEW" -> true;
            default -> false;
        };
    }

    private static Sort.Direction sortDirectionFromSearchOrderDir(String searchOrderDir) {
        return (searchOrderDir != null && "ASC".equalsIgnoreCase(searchOrderDir.trim()))
                ? Sort.Direction.ASC : Sort.Direction.DESC;
    }

    /**
     * 금액요약 집계용 거래를 <strong>COUNT 없이</strong> 정렬·LIMIT 한 번으로 읽는다.
     * 검색 그리드와 동일한 {@code spec}(권한·기간·상태 필터)을 적용하며, 정렬은 검색 방향과 동일하다.
     * Page 기반 반복 스캔(매 페이지 COUNT·딥 OFFSET)이 유발하던 504(게이트웨이 타임아웃)를 방지한다.
     */
    private List<PgTrnsctn> fetchPayListFinancialSummaryRows(Specification<PgTrnsctn> spec,
                                                             PayListSearchRequest req, int limit) {
        boolean asc = sortDirectionFromSearchOrderDir(req.getSearchOrderDir()).isAscending();
        return pgTrnsctnSummaryScanFetcher.fetch(spec, asc, limit);
    }

    /**
     * 동일 검색 조건·조직 권한 범위 전체 건 기준 금액 요약(페이지·정렬과 무관).
     * 수수료내역·정산과 동일한 {@link FeeListTxnAmountService} 산식.
     * 지급예상·추정결산 = 검색 범위 전 건의 {@code expectedPayout}/{@code settlementAmt} 합(그리드·엑셀과 동일).
     */
    private Map<String, Object> computePayListFinancialSummary(PayListSearchRequest req, Authentication authentication) {
        String variant = req.getPayListVariant() == null || req.getPayListVariant().isBlank()
                ? "INTEGRATED" : req.getPayListVariant().trim().toUpperCase(Locale.ROOT);
        if (!usesFeeListAlignedPayListFinancialSummary(variant)) {
            return null;
        }
        PayListOperationalDayBounds.Bounds dayBounds = resolvePayListSearchBounds(req);
        Specification<PgTrnsctn> spec = buildSpecification(req,
                dayBounds.fromStdInclusive(), dayBounds.toStdInclusive(), authentication);
        return computeFinancialSummaryCore(spec, authentication, req.getSearchOrderDir(), null);
    }

    /**
     * 이미 로드된 거래 행으로 금액요약(소량 조회 시 재스캔 생략).
     */
    private Map<String, Object> computeFinancialSummaryFromRows(List<PgTrnsctn> rows,
                                                                Authentication authentication,
                                                                String searchOrderDir,
                                                                String payListVariant) {
        String variant = payListVariant == null || payListVariant.isBlank()
                ? "INTEGRATED" : payListVariant.trim().toUpperCase(Locale.ROOT);
        if (!usesFeeListAlignedPayListFinancialSummary(variant)) {
            return null;
        }
        return computeFinancialSummaryCore(null, authentication, searchOrderDir, rows != null ? rows : List.of());
    }

    /** PayListSearchRequest 외 Specification(대행수수료 등) 전체 건 금액 요약 */
    public Map<String, Object> computeFinancialSummaryForSpec(Specification<PgTrnsctn> spec,
                                                              Authentication authentication,
                                                              String searchOrderDir) {
        return computeFinancialSummaryCore(spec, authentication, searchOrderDir, null);
    }

    private Map<String, Object> computeFinancialSummaryCore(Specification<PgTrnsctn> spec,
                                                            Authentication authentication,
                                                            String searchOrderDir,
                                                            List<PgTrnsctn> preloadedRowsOrNull) {
        AppUser user = (authentication != null && authentication.getPrincipal() instanceof AppUser u) ? u : null;
        OrgLevel level = PayListStatusBarBuckets.resolveViewerOrgLevel(user, orgUnitRepository);
        boolean multi = PayListStatusBarBuckets.isMultiCurrencyViewer(level);
        String primary = PayListStatusBarBuckets.resolveViewerPrimaryCurrency(user, orgUnitRepository, commissionPolicyRepository,
                hqLedgerPayDisplayCurrencyAlpha());
        String primaryNorm = PayListStatusBarBuckets.normalizeCurrency(primary);
        boolean baseCurrencyConfigured = isViewerBaseCurrencyConfigured(user);
        final List<String> currencyOrder;
        if (baseCurrencyConfigured) {
            currencyOrder = resolveViewerDisplayCurrencyOrder(user, multi);
        } else {
            currencyOrder = new ArrayList<>();
        }
        Set<String> allowedCur = baseCurrencyConfigured ? new HashSet<>(currencyOrder) : null;
        boolean effectiveMultiCurrency = multi || !baseCurrencyConfigured;

        Map<String, BigDecimal> totalTxn = new HashMap<>();
        Map<String, BigDecimal> approve = new HashMap<>();
        Map<String, BigDecimal> reversal = new HashMap<>();
        Map<String, BigDecimal> refund = new HashMap<>();
        Map<String, BigDecimal> fail = new HashMap<>();
        Map<String, BigDecimal> cancelAmt = new HashMap<>();
        Map<String, BigDecimal> voidAmt = new HashMap<>();
        Map<String, Long> approveCountByCur = new HashMap<>();
        Map<String, Long> refundCountByCur = new HashMap<>();
        Map<String, Long> failCountByCur = new HashMap<>();
        Map<String, Long> cancelCountByCur = new HashMap<>();
        Map<String, Long> voidCountByCur = new HashMap<>();
        Map<String, Long> totalTxnCountByCur = new HashMap<>();
        Map<String, BigDecimal> totalFeeSum = new HashMap<>();
        Map<String, BigDecimal> holdSum = new HashMap<>();
        Map<String, BigDecimal> vatSum = new HashMap<>();
        Map<String, BigDecimal> fxSum = new HashMap<>();
        Map<String, BigDecimal> rowExpectedPayoutSum = new HashMap<>();
        Map<String, BigDecimal> rowSettlementSum = new HashMap<>();
        long successCount = 0;
        boolean capped = false;

        FeeCurrencyRoundResolver feeResolver = FeeCurrencyRoundResolver.from(hqLedgerSysSettingsService.getOrCreate());
        Map<String, Long> monthCbCountCache = new HashMap<>();
        Map<Long, List<ChargebackFeeTier>> tiersByPolicyId = new HashMap<>();
        Map<String, CommissionPolicy> polCache = new HashMap<>();
        Map<String, PayListRowContext> ctxByMerchant = new HashMap<>();

        /* COUNT·딥 OFFSET 반복 없이 정렬·LIMIT 한 번으로 거래를 읽는다(504 방지).
         * 상한+1 을 읽어 초과 여부로 capped 를 판정하고, 초과분은 잘라 상한까지만 집계한다.
         * 소량 조회에서는 목록에서 이미 읽은 행을 그대로 써 재스캔을 생략한다. */
        List<PgTrnsctn> scanRows;
        if (preloadedRowsOrNull != null) {
            scanRows = preloadedRowsOrNull;
        } else {
            PayListSearchRequest sortStub = new PayListSearchRequest();
            sortStub.setSearchOrderDir(searchOrderDir);
            scanRows = fetchPayListFinancialSummaryRows(spec, sortStub, PAY_LIST_FIN_SUMMARY_MAX_ROWS + 1);
            if (scanRows.size() > PAY_LIST_FIN_SUMMARY_MAX_ROWS) {
                capped = true;
                scanRows = scanRows.subList(0, PAY_LIST_FIN_SUMMARY_MAX_ROWS);
            }
        }
        List<String> scanMids = scanRows.stream()
                .map(PgTrnsctn::getMerchantId)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
        if (!scanMids.isEmpty()) {
            ctxByMerchant.putAll(buildPayListRowContextMap(scanMids));
        }
        for (PgTrnsctn t : scanRows) {
            if (t.getMerchantId() == null || t.getMerchantId().isBlank()) {
                continue;
            }
            String compId = t.getMerchantId().trim();
            PayListRowContext ctx = ctxByMerchant.get(compId);
            CommissionPolicy pol = polCache.computeIfAbsent(compId,
                    id -> commissionService.resolveCommissionPolicyForSettlement(id));
            String payCurKey = PayListItemDto.payCurKeyForFeeCompute(t, ctx);
            String cur = PayListStatusBarBuckets.normalizeCurrency(payCurKey);
            if (allowedCur != null && !allowedCur.contains(cur)) {
                continue;
            }
            String st = t.getStatus() != null ? t.getStatus().trim() : "";
            BigDecimal amt = t.getAmtKrw() != null ? t.getAmtKrw() : BigDecimal.ZERO;
            totalTxn.merge(cur, amt, BigDecimal::add);
            totalTxnCountByCur.merge(cur, 1L, Long::sum);
            String bucket = PayListStatusBarBuckets.bucketForPgStatus(st);
            if ("10".equals(st)) {
                successCount++;
                approveCountByCur.merge(cur, 1L, Long::sum);
                approve.merge(cur, amt, BigDecimal::add);
            } else if (PayListStatusBarBuckets.REFUND.equals(bucket)
                    || PayListStatusBarBuckets.FORCE_REFUND.equals(bucket)) {
                refundCountByCur.merge(cur, 1L, Long::sum);
                refund.merge(cur, amt, BigDecimal::add);
            } else if (PayListStatusBarBuckets.CANCEL.equals(bucket)) {
                cancelCountByCur.merge(cur, 1L, Long::sum);
                cancelAmt.merge(cur, amt, BigDecimal::add);
            } else if (PayListStatusBarBuckets.VOID.equals(bucket)
                    || PayListStatusBarBuckets.EMAIL_VOID.equals(bucket)) {
                voidCountByCur.merge(cur, 1L, Long::sum);
                voidAmt.merge(cur, amt, BigDecimal::add);
            } else if (PayListItemDto.isFailAmountStatus(st)) {
                failCountByCur.merge(cur, 1L, Long::sum);
                fail.merge(cur, amt, BigDecimal::add);
            }
            if (feeListTxnAmountService.countsTowardFinancialSummaryReversal(t)) {
                reversal.merge(cur, amt, BigDecimal::add);
            }
            FeeListTxnAmountService.FeeListTxnAmounts amts = feeListTxnAmountService.compute(
                    t, ctx, pol, payCurKey, feeResolver, monthCbCountCache, tiersByPolicyId);
            totalFeeSum.merge(cur, amts.totalFee(), BigDecimal::add);
            holdSum.merge(cur, amts.rollingHoldEst(), BigDecimal::add);
            vatSum.merge(cur, amts.feeVat(), BigDecimal::add);
            rowExpectedPayoutSum.merge(cur, amts.expectedPayout(), BigDecimal::add);
            rowSettlementSum.merge(cur, amts.settlementAmt(), BigDecimal::add);
            if ("10".equals(st)) {
                BigDecimal fx = feeListTxnAmountService.fxFeeForTxn(
                        t, ctx, pol, payCurKey, feeResolver, monthCbCountCache, tiersByPolicyId);
                if (fx.signum() != 0) {
                    fxSum.merge(cur, fx, BigDecimal::add);
                }
            }
        }

        if (!baseCurrencyConfigured) {
            Set<String> union = new HashSet<>();
            union.addAll(totalTxn.keySet());
            union.addAll(approve.keySet());
            union.addAll(reversal.keySet());
            union.addAll(refund.keySet());
            union.addAll(fail.keySet());
            union.addAll(cancelAmt.keySet());
            union.addAll(voidAmt.keySet());
            union.addAll(totalFeeSum.keySet());
            union.addAll(holdSum.keySet());
            union.addAll(vatSum.keySet());
            union.addAll(fxSum.keySet());
            union.addAll(rowExpectedPayoutSum.keySet());
            union.addAll(rowSettlementSum.keySet());
            currencyOrder.clear();
            currencyOrder.addAll(union);
            PayListStatusBarBuckets.sortCurrencyCodes(currencyOrder);
        }
        if (currencyOrder.isEmpty()) {
            currencyOrder.add(primaryNorm);
        }

        return packPayListFinancialSummaryPayload(totalTxn, approve, reversal, refund, fail,
                cancelAmt, cancelCountByCur, voidAmt, voidCountByCur, totalTxnCountByCur,
                approveCountByCur, refundCountByCur, failCountByCur,
                totalFeeSum, holdSum, vatSum, fxSum, successCount, capped, primaryNorm, currencyOrder, effectiveMultiCurrency,
                rowExpectedPayoutSum, rowSettlementSum);
    }

    /**
     * ChillPay 통합·정산 API 행 목록에 대해 {@link #computePayListFinancialSummary} 와 동일 키의 금액 요약을 만듭니다.
     * 승인은 Chill {@link PayListStatusBarBuckets#bucketForChillStatus} 의 SUCCESS, 취소 계열은 CANCEL·REFUND·VOID.
     * 매출 금액은 {@code amount} 우선, 없으면 정산 API의 {@code settleAmount}/{@code netAmount}.
     * 총수수료는 API {@code fee} 합, 보류는 0, 지급액은 {@code netAmount}·{@code settleAmount} 우선,
     * 그다음 숫자형 {@code settled}·아니면 {@code amount − fee}(음수는 0).
     */
    /**
     * 통합내역 ElementPay 검색처럼 이미 고른 {@link PgTrnsctn} 목록으로
     * 결제내역과 같은 상단 금액 요약·상태바를 만듭니다.
     */
    public Map<String, Object> buildIntegratedListSummary(List<PgTrnsctn> rows, Authentication authentication) {
        List<PgTrnsctn> list = rows != null ? rows : List.of();
        PayListSearchRequest req = new PayListSearchRequest();
        req.setPayListVariant("INTEGRATED");
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("payListFinancialSummary", computeFinancialSummaryCore(null, authentication, "DESC", list));
        out.put("payListStatusBar", computePgTxnStatusBarFromRows(list, req, authentication, false));
        return out;
    }

    public Map<String, Object> buildChillPayFinancialSummary(List<Map<String, Object>> rows,
                                                             Authentication authentication) {
        List<Map<String, Object>> list = rows != null ? rows : List.of();
        AppUser user = (authentication != null && authentication.getPrincipal() instanceof AppUser u) ? u : null;
        OrgLevel level = PayListStatusBarBuckets.resolveViewerOrgLevel(user, orgUnitRepository);
        boolean multi = PayListStatusBarBuckets.isMultiCurrencyViewer(level);
        String primary = PayListStatusBarBuckets.resolveViewerPrimaryCurrency(user, orgUnitRepository, commissionPolicyRepository,
                hqLedgerPayDisplayCurrencyAlpha());
        String primaryNorm = PayListStatusBarBuckets.normalizeCurrency(primary);
        boolean baseCurrencyConfigured = isViewerBaseCurrencyConfigured(user);
        final List<String> currencyOrder;
        if (baseCurrencyConfigured) {
            currencyOrder = resolveViewerDisplayCurrencyOrder(user, multi);
        } else {
            currencyOrder = new ArrayList<>();
        }
        Set<String> allowedCur = baseCurrencyConfigured ? new HashSet<>(currencyOrder) : null;
        boolean effectiveMultiCurrency = multi || !baseCurrencyConfigured;

        Map<String, BigDecimal> totalTxn = new HashMap<>();
        Map<String, BigDecimal> approve = new HashMap<>();
        Map<String, BigDecimal> reversal = new HashMap<>();
        Map<String, BigDecimal> refund = new HashMap<>();
        Map<String, BigDecimal> fail = new HashMap<>();
        Map<String, Long> approveCountByCur = new HashMap<>();
        Map<String, Long> refundCountByCur = new HashMap<>();
        Map<String, Long> failCountByCur = new HashMap<>();
        Map<String, BigDecimal> totalFeeSum = new HashMap<>();
        Map<String, BigDecimal> holdSum = new HashMap<>();
        Map<String, BigDecimal> vatSum = new HashMap<>();
        Map<String, BigDecimal> fxSum = new HashMap<>();
        Map<String, BigDecimal> rowExpectedPayoutSum = new HashMap<>();
        Map<String, BigDecimal> rowSettlementSum = new HashMap<>();
        long successCount = 0;

        for (Map<String, Object> row : list) {
            String st = chillPayRowFirstString(row, "status", "Status");
            String bucket = PayListStatusBarBuckets.bucketForChillStatus(st);
            String cur = PayListStatusBarBuckets.normalizeCurrency(chillPayRowFirstString(row, "currency", "Currency"));
            if (allowedCur != null && !allowedCur.contains(cur)) {
                continue;
            }
            BigDecimal amt = chillPayRowApproveBasisAmount(row);
            totalTxn.merge(cur, amt, BigDecimal::add);
            BigDecimal fee = chillPayRowFeeBasis(row);
            if (fee.signum() != 0) {
                totalFeeSum.merge(cur, fee, BigDecimal::add);
            }
            BigDecimal vat = PayListStatusBarBuckets.parseMoney(chillPayRowFirstObject(row, "serviceVAT", "ServiceVAT"));
            if (vat.signum() != 0) {
                vatSum.merge(cur, vat, BigDecimal::add);
            }
            BigDecimal rowExp;
            BigDecimal rowSettle;
            if (PayListStatusBarBuckets.SUCCESS.equals(bucket)) {
                successCount++;
                approveCountByCur.merge(cur, 1L, Long::sum);
                approve.merge(cur, amt, BigDecimal::add);
                rowExp = chillPayRowPreferredPayout(row, amt, fee);
                rowSettle = rowExp;
            } else if (isChillRefundFinancialBucket(bucket)) {
                refundCountByCur.merge(cur, 1L, Long::sum);
                refund.merge(cur, amt, BigDecimal::add);
                rowExp = BigDecimal.ZERO;
                rowSettle = fee.add(vat).negate();
            } else if (isChillFailFinancialBucket(bucket)) {
                failCountByCur.merge(cur, 1L, Long::sum);
                fail.merge(cur, amt, BigDecimal::add);
                rowExp = BigDecimal.ZERO;
                rowSettle = fee.add(vat).negate();
            } else {
                rowExp = chillPayRowPreferredPayout(row, amt, fee);
                rowSettle = rowExp;
            }
            rowExpectedPayoutSum.merge(cur, rowExp, BigDecimal::add);
            rowSettlementSum.merge(cur, rowSettle, BigDecimal::add);
            if (isChillReversalFinancialBucket(bucket)) {
                reversal.merge(cur, amt, BigDecimal::add);
            }
        }

        if (!baseCurrencyConfigured) {
            Set<String> union = new HashSet<>();
            union.addAll(totalTxn.keySet());
            union.addAll(approve.keySet());
            union.addAll(reversal.keySet());
            union.addAll(refund.keySet());
            union.addAll(fail.keySet());
            union.addAll(totalFeeSum.keySet());
            union.addAll(holdSum.keySet());
            union.addAll(vatSum.keySet());
            union.addAll(fxSum.keySet());
            union.addAll(rowExpectedPayoutSum.keySet());
            union.addAll(rowSettlementSum.keySet());
            currencyOrder.clear();
            currencyOrder.addAll(union);
            PayListStatusBarBuckets.sortCurrencyCodes(currencyOrder);
        }
        if (currencyOrder.isEmpty()) {
            currencyOrder.add(primaryNorm);
        }
        return packPayListFinancialSummaryPayload(totalTxn, approve, reversal, refund, fail,
                approveCountByCur, refundCountByCur, failCountByCur,
                totalFeeSum, holdSum, vatSum, fxSum, successCount, false, primaryNorm, currencyOrder, effectiveMultiCurrency,
                rowExpectedPayoutSum, rowSettlementSum);
    }

    /**
     * JPAY 통합조회 — 결제내역과 동일 키의 상단 금액 요약(총거래·승인·취소·수수료·담보·부가세·추정결산).
     * ICOPAY 매칭(trnId) 건은 수수료·담보·VAT를 정책 기준으로 계산하고, 미매칭은 포털 Export fee 합산.
     */
    public Map<String, Object> buildJpayFinancialSummary(List<Map<String, Object>> rows,
                                                         Authentication authentication) {
        List<Map<String, Object>> list = rows != null ? rows : List.of();
        AppUser user = (authentication != null && authentication.getPrincipal() instanceof AppUser u) ? u : null;
        OrgLevel level = PayListStatusBarBuckets.resolveViewerOrgLevel(user, orgUnitRepository);
        boolean multi = PayListStatusBarBuckets.isMultiCurrencyViewer(level);
        String primary = PayListStatusBarBuckets.resolveViewerPrimaryCurrency(user, orgUnitRepository, commissionPolicyRepository,
                hqLedgerPayDisplayCurrencyAlpha());
        String primaryNorm = PayListStatusBarBuckets.normalizeCurrency(primary);
        boolean baseCurrencyConfigured = isViewerBaseCurrencyConfigured(user);
        final List<String> currencyOrder;
        if (baseCurrencyConfigured) {
            currencyOrder = resolveViewerDisplayCurrencyOrder(user, multi);
        } else {
            currencyOrder = new ArrayList<>();
        }
        Set<String> allowedCur = baseCurrencyConfigured ? new HashSet<>(currencyOrder) : null;
        boolean effectiveMultiCurrency = multi || !baseCurrencyConfigured;

        Map<String, BigDecimal> totalTxn = new HashMap<>();
        Map<String, BigDecimal> approve = new HashMap<>();
        Map<String, BigDecimal> reversal = new HashMap<>();
        Map<String, BigDecimal> refund = new HashMap<>();
        Map<String, BigDecimal> fail = new HashMap<>();
        Map<String, Long> approveCountByCur = new HashMap<>();
        Map<String, Long> refundCountByCur = new HashMap<>();
        Map<String, Long> failCountByCur = new HashMap<>();
        Map<String, BigDecimal> totalFeeSum = new HashMap<>();
        Map<String, BigDecimal> holdSum = new HashMap<>();
        Map<String, BigDecimal> vatSum = new HashMap<>();
        Map<String, BigDecimal> fxSum = new HashMap<>();
        Map<String, BigDecimal> rowExpectedPayoutSum = new HashMap<>();
        Map<String, BigDecimal> rowSettlementSum = new HashMap<>();
        long successCount = 0;

        Set<String> trnIds = new HashSet<>();
        for (Map<String, Object> row : list) {
            String tid = jpayRowTrnId(row);
            if (tid != null && !tid.isBlank()) {
                trnIds.add(tid);
            }
        }
        Map<String, PgTrnsctn> txnById = new HashMap<>();
        if (!trnIds.isEmpty()) {
            for (PgTrnsctn t : trnsctnRepository.findAllById(trnIds)) {
                if (t.getTrnId() != null) {
                    txnById.put(t.getTrnId(), t);
                }
            }
        }
        Map<String, PayListRowContext> ctxByMerchant = new HashMap<>();
        if (!txnById.isEmpty()) {
            Set<String> mids = new HashSet<>();
            txnById.values().forEach(t -> {
                if (t.getMerchantId() != null && !t.getMerchantId().isBlank()) {
                    mids.add(t.getMerchantId().trim());
                }
            });
            if (!mids.isEmpty()) {
                ctxByMerchant.putAll(buildPayListRowContextMap(mids));
            }
        }
        FeeCurrencyRoundResolver feeResolver = FeeCurrencyRoundResolver.from(hqLedgerSysSettingsService.getOrCreate());
        Map<String, Long> monthCbCountCache = new HashMap<>();
        Map<Long, List<ChargebackFeeTier>> tiersByPolicyId = new HashMap<>();
        Map<String, CommissionPolicy> polCache = new HashMap<>();

        for (Map<String, Object> row : list) {
            String bucket = jpayRowAggregateBucket(row);
            String cur = jpayRowAggregateCurrency(row);
            if (allowedCur != null && !allowedCur.contains(cur)) {
                continue;
            }
            BigDecimal amt = PayListStatusBarBuckets.parseMoney(row.get("amount"));
            totalTxn.merge(cur, amt, BigDecimal::add);
            if (PayListStatusBarBuckets.SUCCESS.equals(bucket)) {
                successCount++;
                approveCountByCur.merge(cur, 1L, Long::sum);
                approve.merge(cur, amt, BigDecimal::add);
            } else if (isJpayRefundFinancialBucket(bucket)) {
                refundCountByCur.merge(cur, 1L, Long::sum);
                refund.merge(cur, amt, BigDecimal::add);
            } else if (isJpayFailFinancialBucket(bucket)) {
                failCountByCur.merge(cur, 1L, Long::sum);
                fail.merge(cur, amt, BigDecimal::add);
            }
            if (isJpayReversalFinancialBucket(bucket)) {
                reversal.merge(cur, amt, BigDecimal::add);
            }
            BigDecimal fee = PayListStatusBarBuckets.parseMoney(row.get("fee"));
            BigDecimal hold = BigDecimal.ZERO;
            BigDecimal vat = BigDecimal.ZERO;
            BigDecimal rowExp = BigDecimal.ZERO;
            BigDecimal rowSettle = BigDecimal.ZERO;
            String tid = jpayRowTrnId(row);
            PgTrnsctn txn = tid != null ? txnById.get(tid) : null;
            if (txn != null && txn.getMerchantId() != null && !txn.getMerchantId().isBlank()) {
                String compId = txn.getMerchantId().trim();
                PayListRowContext ctx = ctxByMerchant.get(compId);
                CommissionPolicy pol = polCache.computeIfAbsent(compId,
                        id -> commissionService.resolveCommissionPolicyForSettlement(id));
                String payCurKey = PayListItemDto.payCurKeyForFeeCompute(txn, ctx);
                FeeListTxnAmountService.FeeListTxnAmounts amts = feeListTxnAmountService.compute(
                        txn, ctx, pol, payCurKey, feeResolver, monthCbCountCache, tiersByPolicyId);
                fee = amts.totalFee();
                hold = amts.rollingHoldEst();
                vat = amts.feeVat();
                rowExp = amts.expectedPayout();
                rowSettle = amts.settlementAmt();
                if ("10".equals(txn.getStatus() != null ? txn.getStatus().trim() : "")) {
                    BigDecimal fx = feeListTxnAmountService.fxFeeForTxn(
                            txn, ctx, pol, payCurKey, feeResolver, monthCbCountCache, tiersByPolicyId);
                    if (fx.signum() != 0) {
                        fxSum.merge(cur, fx, BigDecimal::add);
                    }
                }
            } else if (PayListStatusBarBuckets.SUCCESS.equals(bucket)) {
                rowExp = amt.subtract(fee).subtract(vat);
                if (rowExp.signum() < 0) {
                    rowExp = BigDecimal.ZERO;
                }
                rowSettle = rowExp.subtract(hold);
            } else if (isJpayReversalFinancialBucket(bucket) || isJpayFailFinancialBucket(bucket)) {
                rowSettle = fee.add(vat).negate();
            } else {
                rowExp = amt.subtract(fee).subtract(vat);
                if (rowExp.signum() < 0) {
                    rowExp = BigDecimal.ZERO;
                }
                rowSettle = rowExp.subtract(hold);
            }
            if (fee.signum() != 0) {
                totalFeeSum.merge(cur, fee, BigDecimal::add);
            }
            if (hold.signum() != 0) {
                holdSum.merge(cur, hold, BigDecimal::add);
            }
            if (vat.signum() != 0) {
                vatSum.merge(cur, vat, BigDecimal::add);
            }
            rowExpectedPayoutSum.merge(cur, rowExp, BigDecimal::add);
            rowSettlementSum.merge(cur, rowSettle, BigDecimal::add);
        }

        if (!baseCurrencyConfigured) {
            Set<String> union = new HashSet<>();
            union.addAll(totalTxn.keySet());
            union.addAll(approve.keySet());
            union.addAll(reversal.keySet());
            union.addAll(refund.keySet());
            union.addAll(fail.keySet());
            union.addAll(totalFeeSum.keySet());
            union.addAll(holdSum.keySet());
            union.addAll(vatSum.keySet());
            union.addAll(fxSum.keySet());
            union.addAll(rowExpectedPayoutSum.keySet());
            union.addAll(rowSettlementSum.keySet());
            currencyOrder.clear();
            currencyOrder.addAll(union);
            PayListStatusBarBuckets.sortCurrencyCodes(currencyOrder);
        }
        if (currencyOrder.isEmpty()) {
            currencyOrder.add(primaryNorm);
        }
        return packPayListFinancialSummaryPayload(totalTxn, approve, reversal, refund, fail,
                approveCountByCur, refundCountByCur, failCountByCur,
                totalFeeSum, holdSum, vatSum, fxSum, successCount, false, primaryNorm, currencyOrder, effectiveMultiCurrency,
                rowExpectedPayoutSum, rowSettlementSum);
    }

    private static String jpayRowTrnId(Map<String, Object> row) {
        if (row == null) {
            return null;
        }
        Object id = row.get("trnId");
        if (id == null) {
            return null;
        }
        String s = String.valueOf(id).trim();
        return s.isEmpty() ? null : s;
    }

    private static String jpayRowAggregateBucket(Map<String, Object> row) {
        String st = String.valueOf(row.getOrDefault("icopayStatus", "")).trim();
        if (st.isEmpty()) {
            st = String.valueOf(row.getOrDefault("dbStatus", "")).trim();
        }
        if (st.isEmpty()) {
            st = String.valueOf(row.getOrDefault("status", "")).trim();
        }
        String bucket = PayListStatusBarBuckets.bucketForPgStatus(st);
        if (PayListStatusBarBuckets.OTHER.equals(bucket) && !st.isEmpty()) {
            bucket = PayListStatusBarBuckets.bucketForChillStatus(st);
        }
        return bucket;
    }

    private static String jpayRowAggregateCurrency(Map<String, Object> row) {
        String cur = MerchantDisplayCurrencyResolver.resolveJpayRowCurrencyFromMap(row);
        if (cur == null || cur.isBlank()) {
            return PayListStatusBarBuckets.normalizeCurrency(String.valueOf(row.getOrDefault("currency", "")));
        }
        return PayListStatusBarBuckets.normalizeCurrency(cur);
    }

    private static boolean isJpayCancelFinancialBucket(String bucket) {
        return PayListStatusBarBuckets.CANCEL.equals(bucket)
                || PayListStatusBarBuckets.REFUND.equals(bucket)
                || PayListStatusBarBuckets.VOID.equals(bucket)
                || PayListStatusBarBuckets.EMAIL_VOID.equals(bucket)
                || PayListStatusBarBuckets.FORCE_REFUND.equals(bucket);
    }

    private static boolean isChillCancelFinancialBucket(String bucket) {
        return PayListStatusBarBuckets.CANCEL.equals(bucket)
                || PayListStatusBarBuckets.REFUND.equals(bucket)
                || PayListStatusBarBuckets.VOID.equals(bucket)
                || PayListStatusBarBuckets.EMAIL_VOID.equals(bucket)
                || PayListStatusBarBuckets.FORCE_REFUND.equals(bucket);
    }

    private static boolean isChillRefundFinancialBucket(String bucket) {
        return PayListStatusBarBuckets.REFUND.equals(bucket);
    }

    private static boolean isChillFailFinancialBucket(String bucket) {
        return PayListStatusBarBuckets.FAIL.equals(bucket);
    }

    private static boolean isChillReversalFinancialBucket(String bucket) {
        return isChillCancelFinancialBucket(bucket);
    }

    private static boolean isJpayRefundFinancialBucket(String bucket) {
        return PayListStatusBarBuckets.REFUND.equals(bucket);
    }

    private static boolean isJpayFailFinancialBucket(String bucket) {
        return PayListStatusBarBuckets.FAIL.equals(bucket);
    }

    private static boolean isJpayReversalFinancialBucket(String bucket) {
        return isJpayCancelFinancialBucket(bucket);
    }

    /** 결제내역·통합내역·일별 상세 공통 meta.payListFinancialSummary 키 조립 */
    private static Map<String, Object> packPayListFinancialSummaryPayload(
            Map<String, BigDecimal> totalTxn,
            Map<String, BigDecimal> approve,
            Map<String, BigDecimal> reversal,
            Map<String, BigDecimal> refund,
            Map<String, BigDecimal> fail,
            Map<String, Long> approveCountByCur,
            Map<String, Long> refundCountByCur,
            Map<String, Long> failCountByCur,
            Map<String, BigDecimal> totalFeeSum,
            Map<String, BigDecimal> holdSum,
            Map<String, BigDecimal> vatSum,
            Map<String, BigDecimal> fxSum,
            long successCount,
            boolean capped,
            String primaryNorm,
            List<String> currencyOrder,
            boolean effectiveMultiCurrency) {
        return packPayListFinancialSummaryPayload(totalTxn, approve, reversal, refund, fail,
                Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
                approveCountByCur, refundCountByCur, failCountByCur,
                totalFeeSum, holdSum, vatSum, fxSum, successCount, capped, primaryNorm, currencyOrder,
                effectiveMultiCurrency, null, null);
    }

    private static Map<String, Object> packPayListFinancialSummaryPayload(
            Map<String, BigDecimal> totalTxn,
            Map<String, BigDecimal> approve,
            Map<String, BigDecimal> reversal,
            Map<String, BigDecimal> refund,
            Map<String, BigDecimal> fail,
            Map<String, Long> approveCountByCur,
            Map<String, Long> refundCountByCur,
            Map<String, Long> failCountByCur,
            Map<String, BigDecimal> totalFeeSum,
            Map<String, BigDecimal> holdSum,
            Map<String, BigDecimal> vatSum,
            Map<String, BigDecimal> fxSum,
            long successCount,
            boolean capped,
            String primaryNorm,
            List<String> currencyOrder,
            boolean effectiveMultiCurrency,
            Map<String, BigDecimal> rowExpectedPayoutSum,
            Map<String, BigDecimal> rowSettlementSum) {
        return packPayListFinancialSummaryPayload(totalTxn, approve, reversal, refund, fail,
                Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
                approveCountByCur, refundCountByCur, failCountByCur,
                totalFeeSum, holdSum, vatSum, fxSum, successCount, capped, primaryNorm, currencyOrder,
                effectiveMultiCurrency, rowExpectedPayoutSum, rowSettlementSum);
    }

    private static Map<String, Object> packPayListFinancialSummaryPayload(
            Map<String, BigDecimal> totalTxn,
            Map<String, BigDecimal> approve,
            Map<String, BigDecimal> reversal,
            Map<String, BigDecimal> refund,
            Map<String, BigDecimal> fail,
            Map<String, BigDecimal> cancelAmt,
            Map<String, Long> cancelCountByCur,
            Map<String, BigDecimal> voidAmt,
            Map<String, Long> voidCountByCur,
            Map<String, Long> totalTxnCountByCur,
            Map<String, Long> approveCountByCur,
            Map<String, Long> refundCountByCur,
            Map<String, Long> failCountByCur,
            Map<String, BigDecimal> totalFeeSum,
            Map<String, BigDecimal> holdSum,
            Map<String, BigDecimal> vatSum,
            Map<String, BigDecimal> fxSum,
            long successCount,
            boolean capped,
            String primaryNorm,
            List<String> currencyOrder,
            boolean effectiveMultiCurrency,
            Map<String, BigDecimal> rowExpectedPayoutSum,
            Map<String, BigDecimal> rowSettlementSum) {
        boolean useRowWiseFeeListPayout = rowExpectedPayoutSum != null && rowSettlementSum != null;
        Map<String, String> totalTxnPlain = new LinkedHashMap<>();
        Map<String, String> approvePlain = new LinkedHashMap<>();
        Map<String, Long> approveCountPlain = new LinkedHashMap<>();
        Map<String, String> refundPlain = new LinkedHashMap<>();
        Map<String, Long> refundCountPlain = new LinkedHashMap<>();
        Map<String, String> failPlain = new LinkedHashMap<>();
        Map<String, Long> failCountPlain = new LinkedHashMap<>();
        Map<String, String> cancelPlain = new LinkedHashMap<>();
        Map<String, Long> cancelCountPlain = new LinkedHashMap<>();
        Map<String, String> voidPlain = new LinkedHashMap<>();
        Map<String, Long> voidCountPlain = new LinkedHashMap<>();
        Map<String, Long> totalTxnCountPlain = new LinkedHashMap<>();
        Map<String, String> paymentPlain = new LinkedHashMap<>();
        Map<String, String> expectedPayoutPlain = new LinkedHashMap<>();
        Map<String, String> estimatedSettlementPlain = new LinkedHashMap<>();
        Map<String, String> feePlain = new LinkedHashMap<>();
        Map<String, String> holdPlain = new LinkedHashMap<>();
        Map<String, String> vatPlain = new LinkedHashMap<>();
        Map<String, String> fxPlain = new LinkedHashMap<>();
        for (String c : currencyOrder) {
            BigDecimal a = approve.getOrDefault(c, BigDecimal.ZERO);
            BigDecimal rev = reversal.getOrDefault(c, BigDecimal.ZERO);
            BigDecimal f = totalFeeSum.getOrDefault(c, BigDecimal.ZERO);
            BigDecimal h = holdSum.getOrDefault(c, BigDecimal.ZERO);
            BigDecimal v = vatSum.getOrDefault(c, BigDecimal.ZERO);
            BigDecimal expectedPayout;
            BigDecimal estimated;
            if (useRowWiseFeeListPayout) {
                expectedPayout = rowExpectedPayoutSum.getOrDefault(c, BigDecimal.ZERO);
                estimated = rowSettlementSum.getOrDefault(c, BigDecimal.ZERO);
            } else {
                expectedPayout = a.subtract(rev).subtract(f).subtract(v);
                estimated = expectedPayout.subtract(h);
            }
            totalTxnPlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(totalTxn.getOrDefault(c, BigDecimal.ZERO)));
            approvePlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(a));
            approveCountPlain.put(c, approveCountByCur.getOrDefault(c, 0L));
            refundPlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(refund.getOrDefault(c, BigDecimal.ZERO)));
            refundCountPlain.put(c, refundCountByCur.getOrDefault(c, 0L));
            failPlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(fail.getOrDefault(c, BigDecimal.ZERO)));
            failCountPlain.put(c, failCountByCur.getOrDefault(c, 0L));
            cancelPlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(cancelAmt.getOrDefault(c, BigDecimal.ZERO)));
            cancelCountPlain.put(c, cancelCountByCur.getOrDefault(c, 0L));
            voidPlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(voidAmt.getOrDefault(c, BigDecimal.ZERO)));
            voidCountPlain.put(c, voidCountByCur.getOrDefault(c, 0L));
            totalTxnCountPlain.put(c, totalTxnCountByCur.getOrDefault(c, 0L));
            feePlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(f));
            holdPlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(h));
            vatPlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(v));
            fxPlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(fxSum.getOrDefault(c, BigDecimal.ZERO)));
            expectedPayoutPlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(expectedPayout));
            estimatedSettlementPlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(estimated));
            paymentPlain.put(c, PayListStatusBarBuckets.stripTrailingZeros(estimated));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("payListFeeListAligned", true);
        out.put("successCount", successCount);
        out.put("multiCurrency", effectiveMultiCurrency);
        out.put("primaryCurrency", primaryNorm);
        out.put("currencyOrder", new ArrayList<>(currencyOrder));
        out.put("totalTxnByCurrency", totalTxnPlain);
        out.put("totalTxnCountByCurrency", totalTxnCountPlain);
        out.put("approveByCurrency", approvePlain);
        out.put("approveCountByCurrency", approveCountPlain);
        out.put("refundByCurrency", refundPlain);
        out.put("refundCountByCurrency", refundCountPlain);
        out.put("cancelByCurrency", cancelPlain);
        out.put("cancelCountByCurrency", cancelCountPlain);
        out.put("voidByCurrency", voidPlain);
        out.put("voidCountByCurrency", voidCountPlain);
        out.put("failByCurrency", failPlain);
        out.put("failCountByCurrency", failCountPlain);
        out.put("fxByCurrency", fxPlain);
        out.put("expectedPayoutByCurrency", expectedPayoutPlain);
        out.put("estimatedSettlementByCurrency", estimatedSettlementPlain);
        out.put("paymentByCurrency", paymentPlain);
        out.put("feeByCurrency", feePlain);
        out.put("vatByCurrency", vatPlain);
        out.put("holdByCurrency", holdPlain);
        if (capped) {
            out.put("capped", true);
        }
        return out;
    }

    /** 정산관리(수수료내역·일별수수료·통합정산) 상단·상세 공통 집계 */
    public Map<String, Object> packFeeListFinancialSummaryPayload(
            Map<String, BigDecimal> totalTxn,
            Map<String, BigDecimal> approve,
            Map<String, BigDecimal> reversal,
            Map<String, BigDecimal> refund,
            Map<String, BigDecimal> fail,
            Map<String, Long> approveCountByCur,
            Map<String, Long> refundCountByCur,
            Map<String, Long> failCountByCur,
            Map<String, BigDecimal> totalFeeSum,
            Map<String, BigDecimal> holdSum,
            Map<String, BigDecimal> vatSum,
            Map<String, BigDecimal> fxSum,
            long totalCount,
            boolean capped,
            String primaryNorm,
            List<String> currencyOrder,
            boolean effectiveMultiCurrency) {
        return packFeeListFinancialSummaryPayload(totalTxn, approve, reversal, refund, fail,
                approveCountByCur, refundCountByCur, failCountByCur,
                totalFeeSum, holdSum, vatSum, fxSum, totalCount, capped, primaryNorm, currencyOrder,
                effectiveMultiCurrency, null, null);
    }

    public Map<String, Object> packFeeListFinancialSummaryPayload(
            Map<String, BigDecimal> totalTxn,
            Map<String, BigDecimal> approve,
            Map<String, BigDecimal> reversal,
            Map<String, BigDecimal> refund,
            Map<String, BigDecimal> fail,
            Map<String, Long> approveCountByCur,
            Map<String, Long> refundCountByCur,
            Map<String, Long> failCountByCur,
            Map<String, BigDecimal> totalFeeSum,
            Map<String, BigDecimal> holdSum,
            Map<String, BigDecimal> vatSum,
            Map<String, BigDecimal> fxSum,
            long totalCount,
            boolean capped,
            String primaryNorm,
            List<String> currencyOrder,
            boolean effectiveMultiCurrency,
            Map<String, BigDecimal> rowExpectedPayoutSum,
            Map<String, BigDecimal> rowSettlementSum) {
        Map<String, Object> out = packPayListFinancialSummaryPayload(totalTxn, approve, reversal, refund, fail,
                approveCountByCur, refundCountByCur, failCountByCur,
                totalFeeSum, holdSum, vatSum, fxSum, 0, capped, primaryNorm, currencyOrder,
                effectiveMultiCurrency, rowExpectedPayoutSum, rowSettlementSum);
        out.put("feeListSummary", true);
        out.put("totalCount", totalCount);
        out.remove("payListFeeListAligned");
        out.remove("successCount");
        return out;
    }

    /** 결제 검색: amount. 정산 검색: amount 없을 때 settleAmount → netAmount. */
    private static BigDecimal chillPayRowApproveBasisAmount(Map<String, Object> row) {
        BigDecimal pay = PayListStatusBarBuckets.parseMoney(chillPayRowFirstObject(row, "amount", "Amount"));
        if (pay.compareTo(BigDecimal.ZERO) > 0) {
            return pay;
        }
        BigDecimal settle = PayListStatusBarBuckets.parseMoney(chillPayRowFirstObject(row, "settleAmount", "SettleAmount"));
        if (settle.compareTo(BigDecimal.ZERO) > 0) {
            return settle;
        }
        return PayListStatusBarBuckets.parseMoney(chillPayRowFirstObject(row, "netAmount", "NetAmount"));
    }

    private static BigDecimal chillPayRowFeeBasis(Map<String, Object> row) {
        BigDecimal fee = PayListStatusBarBuckets.parseMoney(chillPayRowFirstObject(row, "fee", "Fee"));
        if (fee.compareTo(BigDecimal.ZERO) > 0) {
            return fee;
        }
        BigDecimal svc = PayListStatusBarBuckets.parseMoney(chillPayRowFirstObject(row, "serviceAmount", "ServiceAmount"));
        BigDecimal vat = PayListStatusBarBuckets.parseMoney(chillPayRowFirstObject(row, "serviceVAT", "ServiceVAT"));
        BigDecimal wht = PayListStatusBarBuckets.parseMoney(chillPayRowFirstObject(row, "serviceWHT", "ServiceWHT"));
        return svc.add(vat).add(wht);
    }

    private static BigDecimal chillPayRowPreferredPayout(Map<String, Object> row, BigDecimal amt, BigDecimal fee) {
        BigDecimal netAmt = PayListStatusBarBuckets.parseMoney(chillPayRowFirstObject(row, "netAmount", "NetAmount"));
        if (netAmt.compareTo(BigDecimal.ZERO) > 0) {
            return netAmt;
        }
        BigDecimal settleAmt = PayListStatusBarBuckets.parseMoney(chillPayRowFirstObject(row, "settleAmount", "SettleAmount"));
        if (settleAmt.compareTo(BigDecimal.ZERO) > 0) {
            return settleAmt;
        }
        BigDecimal settledMoney = PayListStatusBarBuckets.parseMoney(chillPayRowFirstObject(row, "settled", "Settled"));
        if (settledMoney.compareTo(BigDecimal.ZERO) > 0) {
            return settledMoney;
        }
        BigDecimal net = amt.subtract(fee);
        return net.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : net;
    }

    private static String chillPayRowFirstString(Map<String, Object> row, String... keys) {
        if (row == null) {
            return "";
        }
        for (String k : keys) {
            Object v = row.get(k);
            if (v == null) {
                continue;
            }
            String s = String.valueOf(v).trim();
            if (!s.isEmpty()) {
                return s;
            }
        }
        return "";
    }

    private static Object chillPayRowFirstObject(Map<String, Object> row, String k1, String k2) {
        if (row == null) {
            return null;
        }
        if (row.containsKey(k1) && row.get(k1) != null) {
            return row.get(k1);
        }
        if (row.containsKey(k2) && row.get(k2) != null) {
            return row.get(k2);
        }
        return null;
    }

    /**
     * 로그인 사용자 소속 조직 {@link MerchantProfile#getBaseCurrency()} 순서.
     * CSV가 비어 있으면 호출부에서 집계 데이터의 통화 키로 대체한다.
     */
    private List<String> resolveViewerDisplayCurrencyOrder(AppUser user, boolean multiCurrencyViewer) {
        String primary = PayListStatusBarBuckets.resolveViewerPrimaryCurrency(user, orgUnitRepository, commissionPolicyRepository,
                hqLedgerPayDisplayCurrencyAlpha());
        if (user == null || user.getOrgUnitCode() == null || user.getOrgUnitCode().isBlank()) {
            return PayListStatusBarBuckets.resolveDisplayCurrencyOrder(multiCurrencyViewer, "", primary);
        }
        Optional<OrgUnit> ou = orgUnitRepository.findByCode(user.getOrgUnitCode().trim());
        if (ou.isEmpty()) {
            return PayListStatusBarBuckets.resolveDisplayCurrencyOrder(multiCurrencyViewer, "", primary);
        }
        String bc = merchantProfileRepository.findByOrgUnitId(ou.get().getId())
                .map(MerchantProfile::getBaseCurrency)
                .orElse("");
        return PayListStatusBarBuckets.resolveDisplayCurrencyOrder(multiCurrencyViewer, bc, primary);
    }

    /** 소속 조직 프로필에 기준통화(baseCurrency)가 한 글자라도 설정된 경우만 true */
    private boolean isViewerBaseCurrencyConfigured(AppUser user) {
        if (user == null || user.getOrgUnitCode() == null || user.getOrgUnitCode().isBlank()) {
            return false;
        }
        Optional<OrgUnit> ou = orgUnitRepository.findByCode(user.getOrgUnitCode().trim());
        if (ou.isEmpty()) {
            return false;
        }
        String bc = merchantProfileRepository.findByOrgUnitId(ou.get().getId())
                .map(MerchantProfile::getBaseCurrency)
                .orElse("");
        return bc != null && !bc.isBlank();
    }

    /**
     * 동일 검색 조건 전체 건 기준 상태·통화별 합계(페이지와 무관).
     */
    /**
     * 결제내역·통합 상단 상태바 — 버킷별 건수·금액.
     * 통화는 그리드·금액요약과 동일하게 {@link PayListItemDto#payCurKeyForFeeCompute} 로 보강한다.
     */
    private Map<String, Object> computePgTxnStatusBar(PayListSearchRequest req, Authentication authentication) {
        PayListOperationalDayBounds.Bounds dayBounds = resolvePayListSearchBounds(req);
        Specification<PgTrnsctn> spec = buildSpecification(req,
                dayBounds.fromStdInclusive(), dayBounds.toStdInclusive(), authentication);
        boolean capped = false;
        List<PgTrnsctn> scanRows = fetchPayListFinancialSummaryRows(spec, req, PAY_LIST_FIN_SUMMARY_MAX_ROWS + 1);
        if (scanRows.size() > PAY_LIST_FIN_SUMMARY_MAX_ROWS) {
            capped = true;
            scanRows = scanRows.subList(0, PAY_LIST_FIN_SUMMARY_MAX_ROWS);
        }
        return computePgTxnStatusBarFromRows(scanRows, req, authentication, capped);
    }

    /** 이미 로드된 행으로 상태바 집계(소량 조회 재스캔 생략). */
    private Map<String, Object> computePgTxnStatusBarFromRows(List<PgTrnsctn> scanRows,
                                                              PayListSearchRequest req,
                                                              Authentication authentication) {
        return computePgTxnStatusBarFromRows(scanRows != null ? scanRows : List.of(), req, authentication, false);
    }

    private Map<String, Object> computePgTxnStatusBarFromRows(List<PgTrnsctn> scanRows,
                                                              PayListSearchRequest req,
                                                              Authentication authentication,
                                                              boolean capped) {
        AppUser user = (authentication != null && authentication.getPrincipal() instanceof AppUser u) ? u : null;
        OrgLevel level = PayListStatusBarBuckets.resolveViewerOrgLevel(user, orgUnitRepository);
        boolean multi = PayListStatusBarBuckets.isMultiCurrencyViewer(level);
        String primary = PayListStatusBarBuckets.resolveViewerPrimaryCurrency(user, orgUnitRepository, commissionPolicyRepository,
                hqLedgerPayDisplayCurrencyAlpha());
        boolean baseCurrencyConfigured = isViewerBaseCurrencyConfigured(user);
        List<String> displayOrder = baseCurrencyConfigured ? resolveViewerDisplayCurrencyOrder(user, multi) : null;
        Set<String> allowedCur = displayOrder != null ? new HashSet<>(displayOrder) : null;
        boolean effectiveMultiCurrency = multi || !baseCurrencyConfigured;

        List<String> scanMids = scanRows.stream()
                .map(PgTrnsctn::getMerchantId)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
        Map<String, PayListRowContext> ctxByMerchant = scanMids.isEmpty()
                ? Map.of() : buildPayListRowContextMap(scanMids);

        PayListStatusBarBuckets.MutableRollup roll = new PayListStatusBarBuckets.MutableRollup();
        for (PgTrnsctn t : scanRows) {
            String bucket = PayListStatusBarBuckets.bucketForPgStatus(t.getStatus());
            String compId = t.getMerchantId() != null ? t.getMerchantId().trim() : "";
            PayListRowContext ctx = !compId.isEmpty() ? ctxByMerchant.get(compId) : null;
            String payCurKey = PayListItemDto.payCurKeyForFeeCompute(t, ctx);
            String c = PayListStatusBarBuckets.normalizeCurrency(payCurKey);
            if (allowedCur != null && !allowedCur.contains(c)) {
                continue;
            }
            BigDecimal amt = t.getAmtKrw() != null ? t.getAmtKrw() : BigDecimal.ZERO;
            roll.add(bucket, c, amt, 1L);
        }
        String variant = req.getPayListVariant() == null || req.getPayListVariant().isBlank()
                ? "INTEGRATED" : req.getPayListVariant().trim().toUpperCase(Locale.ROOT);
        List<String> visibleBuckets = visiblePayListStatusBarBucketsForVariant(variant);
        return roll.toPayload(effectiveMultiCurrency, primary, capped, true, displayOrder, visibleBuckets);
    }

    /** 화면별로 상태바에 노출할 버킷(0건도 슬롯 표시). 통합·결제내역은 통합내역과 동일 8종. */
    private static List<String> visiblePayListStatusBarBucketsForVariant(String variant) {
        if (variant == null || variant.isBlank()) {
            return PayListStatusBarBuckets.DEFAULT_STATUS_BAR_BUCKET_ORDER;
        }
        return switch (variant.trim().toUpperCase(Locale.ROOT)) {
            case "SUCCESS" -> List.of(PayListStatusBarBuckets.SUCCESS);
            case "FAIL" -> List.of(PayListStatusBarBuckets.FAIL);
            case "VOID" -> List.of(PayListStatusBarBuckets.VOID);
            case "MANUAL_VOID" -> List.of(PayListStatusBarBuckets.EMAIL_VOID);
            case "REFUND" -> List.of(PayListStatusBarBuckets.REFUND);
            case "FORCE_REFUND" -> List.of(PayListStatusBarBuckets.FORCE_REFUND);
            case "CANCEL" -> List.of(PayListStatusBarBuckets.CANCEL);
            case "OFFSET_CANCEL" -> List.of(
                    PayListStatusBarBuckets.VOID,
                    PayListStatusBarBuckets.EMAIL_VOID,
                    PayListStatusBarBuckets.REFUND,
                    PayListStatusBarBuckets.FORCE_REFUND,
                    PayListStatusBarBuckets.CANCEL,
                    PayListStatusBarBuckets.OTHER);
            default -> PayListStatusBarBuckets.DEFAULT_STATUS_BAR_BUCKET_ORDER;
        };
    }

    private static String resolvePgCdForPayListRow(PayListRowContext ctx, PgTrnsctn t) {
        /* 행별 실처리 PG(van) 우선 — 가맹 첫 운영 바인딩(OMSPAY 등)으로 QR/QBANG 건을 덮지 않음 */
        if (t != null && t.getVan() != null && !t.getVan().isBlank()) {
            return t.getVan().trim();
        }
        if (ctx != null && ctx.getBinding() != null) {
            String p = ctx.getBinding().getPgCd();
            if (p != null && !p.isBlank()) {
                return p.trim();
            }
        }
        return "";
    }

    private static MerchantPgBinding pickBindingFromList(List<MerchantPgBinding> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return list.stream().filter(b -> "Y".equalsIgnoreCase(String.valueOf(b.getOperationalYn()).trim()))
                .findFirst()
                .orElse(list.get(0));
    }

    /** [0]=총판, [1]=지사, [2]=대리점(영업점) */
    private String[] hierarchyNames(OrgUnit merchant, Map<Long, OrgUnit> byId) {
        String regional = "", master = "", branch = "";
        OrgUnit cur = merchant;
        for (int i = 0; i < 8 && cur != null; i++) {
            if (cur.getOrgLevel() != null) {
                switch (cur.getOrgLevel()) {
                    case MASTER_DIST -> regional = cur.getName();
                    case BRANCH -> master = cur.getName();
                    case AGENCY, SALES_OFFICE -> branch = cur.getName();
                    default -> { }
                }
            }
            Long pid = cur.getParentId();
            cur = (pid != null && byId != null) ? byId.get(pid) : null;
        }
        return new String[] { regional, master, branch };
    }

    /**
     * COALESCE(paidAt, createdAt) 기간 조건과 동일하되, 함수로 감싸지 않아
     * paid_at / created_at 인덱스를 각각 탈 수 있게 OR 로 전개한다(504 완화).
     */
    private static void addEffectiveTxnDateRange(List<Predicate> parts, Root<PgTrnsctn> root, CriteriaBuilder cb,
                                                 LocalDateTime fromDt, LocalDateTime toDt) {
        if (fromDt == null && toDt == null) {
            return;
        }
        List<Predicate> paidParts = new ArrayList<>();
        paidParts.add(cb.isNotNull(root.get("paidAt")));
        if (fromDt != null) {
            paidParts.add(cb.greaterThanOrEqualTo(root.get("paidAt"), fromDt));
        }
        if (toDt != null) {
            paidParts.add(cb.lessThanOrEqualTo(root.get("paidAt"), toDt));
        }
        List<Predicate> createdParts = new ArrayList<>();
        createdParts.add(cb.isNull(root.get("paidAt")));
        if (fromDt != null) {
            createdParts.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromDt));
        }
        if (toDt != null) {
            createdParts.add(cb.lessThanOrEqualTo(root.get("createdAt"), toDt));
        }
        parts.add(cb.or(
                cb.and(paidParts.toArray(Predicate[]::new)),
                cb.and(createdParts.toArray(Predicate[]::new))));
    }

    private Specification<PgTrnsctn> buildSpecification(PayListSearchRequest req, LocalDateTime fromDt, LocalDateTime toDt,
                                                        Authentication authentication) {
        Set<String> merchantCodes = resolveMerchantFilterCodes(req, authentication);
        if (merchantCodes != null && merchantCodes.isEmpty()) {
            return (root, query, cb) -> cb.disjunction();
        }
        String variant = req.getPayListVariant() == null || req.getPayListVariant().isBlank()
                ? "INTEGRATED" : req.getPayListVariant().trim().toUpperCase(Locale.ROOT);
        String fieldType = req.getSearchFieldType() != null ? req.getSearchFieldType().trim().toUpperCase(Locale.ROOT) : "";
        boolean unified = !fieldType.isEmpty();
        String unifiedKw = req.getSearchKeyword() != null ? req.getSearchKeyword().trim() : "";
        final Set<String> mcsFinal = merchantCodes;
        return (root, query, cb) -> {
            List<Predicate> parts = new ArrayList<>();
            if (mcsFinal != null) {
                parts.add(root.get("merchantId").in(mcsFinal));
            }
            addEffectiveTxnDateRange(parts, root, cb, fromDt, toDt);
            parts.add(variantPredicate(root, cb, variant, query));
            addNotifyChannelPredicate(parts, root, cb, variant, req);
            addFeeChannelPredicate(parts, root, cb, req);
            addPayDivPredicate(parts, root, cb, req.getSearchPayDivCd());
            addPayProcPredicate(parts, root, cb, req.getSearchPayProcCd());
            addTranFactorColumnPredicates(parts, root, cb, req.getSearchTranFactor(), req.getSearchTranValue());
            addPgAgencyPredicate(parts, root, cb, req.getSearchPgCd());
            addCurrencyFilterPredicate(parts, root, cb, req.getSearchCurrencyFilter());
            if (unified) {
                addUnifiedFieldPredicate(parts, root, cb, fieldType, unifiedKw);
            } else {
                addKeywordPredicate(parts, root, cb, req.getSearchKeyword());
                addLike(parts, root, cb, "chillTransactionId", req.getSearchChillTxnId());
                addLike(parts, root, cb, "approvalNo", req.getSearchCardAprvNo());
            }
            return cb.and(parts.toArray(Predicate[]::new));
        };
    }

    /**
     * null = 가맹점 제한 없음, 비어 있지 않은 Set = 해당 코드만, empty Set = 조건 불충족(결과 0건).
     */
    private Set<String> resolveMerchantFilterCodes(PayListSearchRequest req, Authentication authentication) {
        Set<String> mcs = null;
        String ft = req.getSearchFieldType() != null ? req.getSearchFieldType().trim().toUpperCase(Locale.ROOT) : "";
        String kw = req.getSearchKeyword() != null ? req.getSearchKeyword().trim() : "";
        if (!ft.isEmpty() && !kw.isEmpty()) {
            switch (ft) {
                case "COMP_NM" -> mcs = intersectCodes(mcs, codesFromCompField("NM", kw));
                case "COMP_ID" -> mcs = intersectCodes(mcs, codesFromCompField("CODE", kw));
                case "MID" -> mcs = intersectCodes(mcs, codesFromMid(kw));
                default -> { }
            }
        }
        mcs = intersectCodes(mcs, codesFromCompField(req.getSearchCompField(), req.getSearchCompQ()));
        mcs = intersectCodes(mcs, codesFromRegNo(req.getSearchRegNo()));
        mcs = intersectCodes(mcs, codesFromCalcCycle(req.getSearchCycle()));
        mcs = intersectCodes(mcs, codesFromMid(req.getSearchMid()));

        String tf = req.getSearchTranFactor();
        String tv = req.getSearchTranValue();
        if (tf != null && !tf.isBlank() && tv != null && !tv.isBlank()) {
            String f = tf.trim().toUpperCase(Locale.ROOT);
            if ("MERCHANT".equals(f)) {
                mcs = intersectCodes(mcs, codesFromCompField("BOTH", tv));
            } else if ("MID".equals(f)) {
                mcs = intersectCodes(mcs, codesFromMid(tv.trim()));
            }
        }
        mcs = intersectCodes(mcs, ownMerchantOnlyForPayListVariant(req, authentication));
        mcs = intersectCodes(mcs, orgAccessService.resolveSearchOrgMerchantCodes(
                req.getSearchOrgLevel(), req.getSearchOrgUnitCode(), authentication));
        mcs = intersectCodes(mcs, orgAccessService.visibleMerchantCompCodes(authentication));
        return mcs;
    }

    private void addUnifiedFieldPredicate(List<Predicate> parts, Root<PgTrnsctn> root, CriteriaBuilder cb,
                                         String fieldType, String kw) {
        if (fieldType == null || fieldType.isBlank()) {
            return;
        }
        String ft = fieldType.trim().toUpperCase(Locale.ROOT);
        String v = kw != null ? kw.trim() : "";
        if ("ALL".equals(ft) || v.isEmpty()) {
            if (!v.isEmpty()) {
                addKeywordPredicate(parts, root, cb, v);
            }
            return;
        }
        switch (ft) {
            case "CUSTOMER_ID" -> addLike(parts, root, cb, "customerId", v);
            case "CUSTOMER_NAME" -> addLike(parts, root, cb, "customerNm", v);
            case "APPROVAL_NO" -> {
                /* 승인번호 = pay_no(ICOPAY→PG ref) 우선, chill·approval 도 검색 */
                List<Predicate> aprOrs = new ArrayList<>();
                orFieldLike(aprOrs, root, cb, "payNo", v);
                orFieldLike(aprOrs, root, cb, "chillTransactionId", v);
                orFieldLike(aprOrs, root, cb, "approvalNo", v);
                if (!aprOrs.isEmpty()) {
                    parts.add(cb.or(aprOrs.toArray(new Predicate[0])));
                }
            }
            case "ORDER_NO" -> addLike(parts, root, cb, "orderNo", v);
            case "ROUTE" -> addLike(parts, root, cb, "routeNo", v);
            case "CURRENCY" -> addLike(parts, root, cb, "curType", v);
            case "STATUS" -> addLike(parts, root, cb, "status", v);
            case "AMOUNT" -> {
                try {
                    String digits = v.replace(",", "").trim();
                    BigDecimal amt = new BigDecimal(digits);
                    parts.add(cb.equal(root.get("amtKrw"), amt));
                } catch (Exception ignored) {
                    parts.add(cb.disjunction());
                }
            }
            case "COMP_NM", "COMP_ID", "MID" -> {
                /* 가맹 필터는 resolveMerchantFilterCodes에서 처리 */
            }
            default -> {
            }
        }
    }

    /**
     * URL·챗봇·상계취소 화면: 가맹점(MERCHANT) 로그인은 본인 업체 코드만 조회.
     */
    private Set<String> ownMerchantOnlyForPayListVariant(PayListSearchRequest req, Authentication authentication) {
        String raw = req.getPayListVariant();
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String v = raw.trim().toUpperCase(Locale.ROOT);
        if (!"URL_PAY".equals(v) && !"CHATBOT_PAY".equals(v) && !"OFFSET_CANCEL".equals(v)) {
            return null;
        }
        if (authentication == null || !(authentication.getPrincipal() instanceof AppUser user)) {
            return null;
        }
        String code = user.getOrgUnitCode();
        if (code == null || code.isBlank()) {
            return null;
        }
        Optional<OrgUnit> ou = orgUnitRepository.findByCode(code.trim());
        if (ou.isEmpty() || ou.get().getOrgLevel() != OrgLevel.MERCHANT) {
            return null;
        }
        return Set.of(ou.get().getCode());
    }

    private static Set<String> intersectCodes(Set<String> current, Set<String> next) {
        if (next == null) {
            return current;
        }
        if (next.isEmpty()) {
            return Set.of();
        }
        if (current == null) {
            return new HashSet<>(next);
        }
        HashSet<String> h = new HashSet<>(current);
        h.retainAll(next);
        return h;
    }

    private Set<String> codesFromCompField(String field, String q) {
        if (q == null || q.isBlank()) {
            return null;
        }
        String trimmed = q.trim();
        Set<String> set = new HashSet<>();
        String f = field == null ? "" : field.trim().toUpperCase(Locale.ROOT);
        if (f.isEmpty() || "BOTH".equals(f)) {
            orgUnitRepository.findByOrgLevelAndNameContainingIgnoreCase(OrgLevel.MERCHANT, trimmed)
                    .forEach(o -> set.add(o.getCode()));
            orgUnitRepository.findByOrgLevelAndCodeContainingIgnoreCase(OrgLevel.MERCHANT, trimmed)
                    .forEach(o -> set.add(o.getCode()));
        } else if ("NM".equals(f)) {
            orgUnitRepository.findByOrgLevelAndNameContainingIgnoreCase(OrgLevel.MERCHANT, trimmed)
                    .forEach(o -> set.add(o.getCode()));
        } else if ("CODE".equals(f)) {
            orgUnitRepository.findByOrgLevelAndCodeContainingIgnoreCase(OrgLevel.MERCHANT, trimmed)
                    .forEach(o -> set.add(o.getCode()));
        } else {
            return null;
        }
        return set.isEmpty() ? Set.of() : set;
    }

    private Set<String> codesFromRegNo(String regNo) {
        if (regNo == null || regNo.isBlank()) {
            return null;
        }
        List<Long> ids = merchantProfileRepository.findOrgUnitIdsByRegNoContainingIgnoreCase(regNo.trim());
        if (ids.isEmpty()) {
            return Set.of();
        }
        Set<String> codes = new HashSet<>();
        for (Long id : ids) {
            orgUnitRepository.findById(id).ifPresent(o -> codes.add(o.getCode()));
        }
        return codes.isEmpty() ? Set.of() : codes;
    }

    private Set<String> codesFromCalcCycle(String cycle) {
        if (cycle == null || cycle.isBlank()) {
            return null;
        }
        List<SettlementSetting> list = settlementSettingRepository.findByCalcCycle(cycle.trim());
        if (list.isEmpty()) {
            return Set.of();
        }
        Set<String> codes = new HashSet<>();
        for (SettlementSetting ss : list) {
            orgUnitRepository.findById(ss.getOrgUnitId()).ifPresent(o -> codes.add(o.getCode()));
        }
        return codes.isEmpty() ? Set.of() : codes;
    }

    private Set<String> codesFromMid(String mid) {
        if (mid == null || mid.isBlank()) {
            return null;
        }
        List<String> list = merchantPgBindingRepository.findMerchantCodesByMidContaining(mid.trim());
        if (list.isEmpty()) {
            return Set.of();
        }
        return new HashSet<>(list);
    }

    private void addPayDivPredicate(List<Predicate> parts, jakarta.persistence.criteria.Root<PgTrnsctn> root,
                                    jakarta.persistence.criteria.CriteriaBuilder cb, String cd) {
        if (cd == null || cd.isBlank()) {
            return;
        }
        String v = cd.trim();
        if ("FAIL".equalsIgnoreCase(v)) {
            parts.add(root.get("status").in("F0", "99"));
            return;
        }
        parts.add(cb.equal(root.get("status"), v));
    }

    private void addPayProcPredicate(List<Predicate> parts, jakarta.persistence.criteria.Root<PgTrnsctn> root,
                                       jakarta.persistence.criteria.CriteriaBuilder cb, String cd) {
        if (cd == null || cd.isBlank()) {
            return;
        }
        switch (cd.trim()) {
            case "10" -> parts.add(cb.and(
                    unsettled(root, cb),
                    cb.equal(root.get("status"), "10")
            ));
            case "20" -> parts.add(cb.equal(cb.upper(root.get("settledYn")), "Y"));
            case "30" -> parts.add(cb.equal(root.get("status"), "20"));
            case "40" -> parts.add(cb.and(
                    unsettled(root, cb),
                    root.get("status").in("30", "31", "40", "41", "42")
            ));
            default -> { }
        }
    }

    private static Predicate unsettled(jakarta.persistence.criteria.Root<PgTrnsctn> root,
                                       jakarta.persistence.criteria.CriteriaBuilder cb) {
        return cb.or(
                cb.isNull(root.get("settledYn")),
                cb.notEqual(cb.upper(root.get("settledYn")), "Y")
        );
    }

    private void addTranFactorColumnPredicates(List<Predicate> parts, jakarta.persistence.criteria.Root<PgTrnsctn> root,
                                               jakarta.persistence.criteria.CriteriaBuilder cb,
                                               String factorRaw, String valueRaw) {
        if (valueRaw == null || valueRaw.isBlank() || factorRaw == null || factorRaw.isBlank()) {
            return;
        }
        String factor = factorRaw.trim().toUpperCase(Locale.ROOT);
        if ("MERCHANT".equals(factor) || "MID".equals(factor)) {
            return;
        }
        String v = valueRaw.trim();
        switch (factor) {
            case "ORDER_NO" -> addLike(parts, root, cb, "orderNo", v);
            case "CUSTOMER_ID" -> addLike(parts, root, cb, "customerId", v);
            case "CUSTOMER_NAME" -> addLike(parts, root, cb, "customerNm", v);
            case "TRN_ID" -> addLike(parts, root, cb, "trnId", v);
            case "ROUTE" -> addLike(parts, root, cb, "routeNo", v);
            case "AMT" -> {
                try {
                    String digits = v.replace(",", "").trim();
                    BigDecimal amt = new BigDecimal(digits);
                    parts.add(cb.equal(root.get("amtKrw"), amt));
                } catch (Exception ignored) {
                    parts.add(cb.disjunction());
                }
            }
            default -> { }
        }
    }

    private void addPgAgencyPredicate(List<Predicate> parts, jakarta.persistence.criteria.Root<PgTrnsctn> root,
                                      jakarta.persistence.criteria.CriteriaBuilder cb, String pgCdRaw) {
        /* van(실처리 PG)만 — 가맹 바인딩 OR 금지(다른 van 혼입 오탐) */
        com.pg.util.PgAgencyVanMatchUtil.addVanMatchPredicate(parts, root, cb, pgCdRaw);
    }

    private void addCurrencyFilterPredicate(List<Predicate> parts, jakarta.persistence.criteria.Root<PgTrnsctn> root,
                                            jakarta.persistence.criteria.CriteriaBuilder cb, String currencyRaw) {
        if (currencyRaw == null || currencyRaw.isBlank()) {
            return;
        }
        String cur = PayListStatusBarBuckets.normalizeCurrency(currencyRaw.trim());
        parts.add(cb.equal(cb.upper(root.get("curType")), cur));
    }

    private void addKeywordPredicate(List<Predicate> parts, jakarta.persistence.criteria.Root<PgTrnsctn> root,
                                     jakarta.persistence.criteria.CriteriaBuilder cb, String kw) {
        if (kw == null || kw.isBlank()) {
            return;
        }
        String pat = "%" + kw.trim().toLowerCase(Locale.ROOT) + "%";
        List<Predicate> ors = new ArrayList<>();
        orFieldLike(ors, root, cb, "orderNo", pat);
        orFieldLike(ors, root, cb, "trnId", pat);
        orFieldLike(ors, root, cb, "customerId", pat);
        orFieldLike(ors, root, cb, "customerNm", pat);
        orFieldLike(ors, root, cb, "chillTransactionId", pat);
        orFieldLike(ors, root, cb, "payNo", pat);
        if (!ors.isEmpty()) {
            parts.add(cb.or(ors.toArray(Predicate[]::new)));
        }
    }

    private static void orFieldLike(List<Predicate> ors, jakarta.persistence.criteria.Root<PgTrnsctn> root,
                                    jakarta.persistence.criteria.CriteriaBuilder cb, String field, String pattern) {
        jakarta.persistence.criteria.Path<String> path = root.get(field);
        ors.add(cb.and(cb.isNotNull(path), cb.like(cb.lower(path), pattern)));
    }

    private static void addLike(List<Predicate> parts, jakarta.persistence.criteria.Root<PgTrnsctn> root,
                                jakarta.persistence.criteria.CriteriaBuilder cb, String field, String raw) {
        if (raw == null || raw.isBlank()) {
            return;
        }
        String pat = "%" + raw.trim().toLowerCase(Locale.ROOT) + "%";
        jakarta.persistence.criteria.Path<String> path = root.get(field);
        parts.add(cb.and(cb.isNotNull(path), cb.like(cb.lower(path), pat)));
    }

    /**
     * 통합·노티 결제내역: NOTI 행만 수신 채널로 제한.
     * 파라미터 없음·ALL = 필터 없음(전체). CALLBACK = CALL·CALLBACK·RETURN·공백.
     * CHILL·URL 등 비-NOTI 행은 항상 포함.
     */
    /** FIAT|CRYPTO 채널 필터(일별결제·통합결제내역 공통). */
    private void addFeeChannelPredicate(List<Predicate> parts, Root<PgTrnsctn> root, CriteriaBuilder cb,
                                        PayListSearchRequest req) {
        if (req == null) {
            return;
        }
        com.pg.util.FeeChannelTxnUtil.addJpaPredicate(parts, cb, root, req.getSearchFeeChannel());
    }

    private void addNotifyChannelPredicate(List<Predicate> parts, Root<PgTrnsctn> root, CriteriaBuilder cb,
                                           String variant, PayListSearchRequest req) {
        if (!"INTEGRATED".equals(variant) && !"NOTI".equals(variant)) {
            return;
        }
        String raw = req.getSearchNotifyChannel();
        if (raw == null || raw.isBlank()) {
            return;
        }
        String mode = raw.trim().toUpperCase(Locale.ROOT);
        if ("ALL".equals(mode)) {
            return;
        }
        Path<String> origin = root.get("origin");
        Path<String> chPath = root.get("notifyChannelType");
        Expression<String> chNorm = cb.upper(cb.trim(cb.coalesce(chPath, cb.literal(""))));

        Predicate notNoti = cb.or(cb.isNull(origin), cb.notEqual(origin, "NOTI"));

        Predicate notiMatch;
        switch (mode) {
            case "CALLBACK" -> {
                Predicate blankCh = cb.equal(chNorm, "");
                Predicate callFamily = cb.or(
                        cb.equal(chNorm, "CALLBACK"),
                        cb.equal(chNorm, "CALL"),
                        cb.equal(chNorm, "RETURN"));
                notiMatch = cb.and(cb.equal(origin, "NOTI"), cb.or(blankCh, callFamily));
            }
            case "RESULT" -> notiMatch = cb.and(cb.equal(origin, "NOTI"), cb.equal(chNorm, "RESULT"));
            case "BOTH" -> notiMatch = cb.and(cb.equal(origin, "NOTI"), cb.equal(chNorm, "BOTH"));
            default -> {
                return;
            }
        }
        parts.add(cb.or(notNoti, notiMatch));
    }

    private static final int OPS_INTEGRATED_REPORT_MAX_DAYS = 93;

    /** 통합 리포트 — 통화 표시·필터 우선순위 */
    private static final List<String> OPS_INTEGRATED_REPORT_CURRENCY_ORDER =
            List.of("JPY", "USD", "KRW", "THB", "CNY", "SGD", "HKD", "EUR");
    private static final int DAILY_PAY_SUMMARY_MAX_DAYS = 93;

    /** 스트림(ResultSet) 열린 상태에서 중첩 쿼리를 막기 위해 가맹별 정산용 수수료정책을 선로딩합니다. */
    private Map<String, CommissionPolicy> preloadSettlementCommissionPolicies(Set<String> merchantCodes) {
        Map<String, CommissionPolicy> cache = new HashMap<>();
        if (merchantCodes == null || merchantCodes.isEmpty()) {
            return cache;
        }
        for (String mid : merchantCodes) {
            if (mid == null || mid.isBlank()) {
                continue;
            }
            String key = mid.trim();
            cache.put(key, commissionService.resolveCommissionPolicyForSettlement(key));
        }
        return cache;
    }

    /** 일별 집계·통합 리포트 목록: 기본 최신일 우선(DESC). {@code searchOrderDir=ASC} 이면 일자 오름차순 */
    public static void applyDailySummaryDayListOrder(List<Map<String, Object>> rows, String searchOrderDir) {
        if (rows == null || rows.size() <= 1) {
            return;
        }
        if (searchOrderDir != null && "ASC".equalsIgnoreCase(searchOrderDir.trim())) {
            Collections.reverse(rows);
        }
    }

    /**
     * 운영관리 통합 리포트: 거래일({@link PgTrnsctnTxnClock}) 기준 일자별 전역 집계 + 가맹점 동적 열(해당 일 거래가 있는 가맹만, 업체코드 오름차순).
     * 결제내역 통합(INTEGRATED)과 동일한 {@link #buildSpecification}·조직 가맹 범위를 사용합니다.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> buildOpsIntegratedReport(PayListSearchRequest template,
                                                      Authentication authentication) {
        PayListSearchRequest reqIn = PayListSearchRequest.shallowCopy(template != null ? template : new PayListSearchRequest());
        ZoneId ledgerTz = hqLedgerSysSettingsService.resolveLedgerDisplayZoneId();
        ZoneId opTz = resolvePayListSearchZone(authentication);
        LocalDate today = PayListOperationalDayBounds.todayOperational(opTz);
        LocalDate rangeFrom = reqIn.getSearchFromDate();
        LocalDate rangeTo = reqIn.getSearchToDate();
        if (rangeTo == null) {
            rangeTo = today;
        }
        if (rangeFrom == null) {
            rangeFrom = today.minusDays(1);
        }
        if (rangeFrom.isAfter(rangeTo)) {
            throw new IllegalArgumentException("거래일자 시작이 종료보다 늦을 수 없습니다.");
        }
        long spanRequested = ChronoUnit.DAYS.between(rangeFrom, rangeTo) + 1;
        if (spanRequested > OPS_INTEGRATED_REPORT_MAX_DAYS) {
            throw new IllegalArgumentException("조회 기간은 " + OPS_INTEGRATED_REPORT_MAX_DAYS + "일 이내로 지정해 주세요.");
        }
        LocalDate effectiveTo = rangeTo.isAfter(today) ? today : rangeTo;
        LocalDate effectiveFrom = rangeFrom;
        boolean rangeStartAdjusted = false;
        if (effectiveFrom.isAfter(effectiveTo)) {
            effectiveFrom = effectiveTo;
            rangeStartAdjusted = true;
        }
        PayListSearchRequest base = PayListSearchRequest.shallowCopy(reqIn);
        base.setPayListVariant("INTEGRATED");
        base.setSearchFromDate(effectiveFrom);
        base.setSearchToDate(effectiveTo);
        PayListOperationalDayBounds.Bounds dayBounds = PayListOperationalDayBounds.toStandardWallInclusive(
                effectiveFrom, effectiveTo, opTz, ledgerTz);
        Specification<PgTrnsctn> specFull = buildSpecification(base,
                dayBounds.fromStdInclusive(), dayBounds.toStdInclusive(), authentication);

        AppUser user = (authentication != null && authentication.getPrincipal() instanceof AppUser u) ? u : null;
        OrgLevel level = PayListStatusBarBuckets.resolveViewerOrgLevel(user, orgUnitRepository);
        boolean multi = PayListStatusBarBuckets.isMultiCurrencyViewer(level);
        String primary = PayListStatusBarBuckets.resolveViewerPrimaryCurrency(user, orgUnitRepository, commissionPolicyRepository,
                hqLedgerPayDisplayCurrencyAlpha());
        String primaryNorm = PayListStatusBarBuckets.normalizeCurrency(primary);
        boolean baseCurrencyConfigured = isViewerBaseCurrencyConfigured(user);
        Set<String> allowedCur = resolveIntegratedReportAllowedCurrencies(reqIn);
        final List<String> currencyOrderTemplate;
        if (baseCurrencyConfigured) {
            currencyOrderTemplate = resolveViewerDisplayCurrencyOrder(user, multi);
        } else {
            currencyOrderTemplate = new ArrayList<>();
        }

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<String> cqMid = cb.createQuery(String.class);
        Root<PgTrnsctn> rMid = cqMid.from(PgTrnsctn.class);
        cqMid.select(rMid.get("merchantId")).distinct(true);
        cqMid.where(specFull.toPredicate(rMid, cqMid, cb));
        Set<String> mids = new HashSet<>();
        for (String sMid : entityManager.createQuery(cqMid).getResultList()) {
            if (sMid != null && !sMid.isBlank()) {
                mids.add(sMid.trim());
            }
        }
        Map<String, PayListRowContext> ctxMap = buildPayListRowContextMap(mids);
        FeeCurrencyRoundResolver feeResolver = FeeCurrencyRoundResolver.from(hqLedgerSysSettingsService.getOrCreate());
        Map<String, CommissionPolicy> integratedPolCache = preloadSettlementCommissionPolicies(mids);

        Map<LocalDate, OpsIntegratedDayAgg> byDay = new LinkedHashMap<>();
        for (LocalDate d = effectiveFrom; !d.isAfter(effectiveTo); d = d.plusDays(1)) {
            byDay.put(d, new OpsIntegratedDayAgg());
        }

        CriteriaQuery<Tuple> cqRows = cb.createTupleQuery();
        Root<PgTrnsctn> root = cqRows.from(PgTrnsctn.class);
        cqRows.multiselect(root.get("paidAt"), root.get("createdAt"), root.get("merchantId"), root.get("status"), root.get("curType"), root.get("amtKrw"));
        cqRows.where(specFull.toPredicate(root, cqRows, cb));
        List<Tuple> rowTuples = entityManager.createQuery(cqRows).getResultList();
        for (Tuple tup : rowTuples) {
                LocalDateTime paidAt = tup.get(0, LocalDateTime.class);
                LocalDateTime createdAt = tup.get(1, LocalDateTime.class);
                LocalDateTime clock = paidAt != null ? paidAt : createdAt;
                if (clock == null) {
                    continue;
                }
                /* paid_at=표준 naive → 운영 달력 일자 */
                LocalDate day = clock.atZone(ledgerTz).toInstant().atZone(opTz).toLocalDate();
                OpsIntegratedDayAgg dayAgg = byDay.get(day);
                if (dayAgg == null) {
                    continue;
                }
                String midRaw = tup.get(2, String.class);
                String st = tup.get(3, String.class);
                String curRaw = tup.get(4, String.class);
                BigDecimal amt = tup.get(5, BigDecimal.class);
                if (amt == null) {
                    amt = BigDecimal.ZERO;
                }
                String cur = PayListStatusBarBuckets.normalizeCurrency(curRaw);
                if (allowedCur != null && !allowedCur.contains(cur)) {
                    continue;
                }
                OpsIntegratedCurrencyAgg agg = dayAgg.currencyAgg(cur);
                agg.txnCount++;
                String bucket = PayListStatusBarBuckets.bucketForPgStatus(st);
                agg.bucketCount.merge(bucket, 1L, Long::sum);

                String mid = midRaw != null ? midRaw.trim() : "";
                PayListRowContext ctx = !mid.isEmpty() ? ctxMap.get(mid) : null;
                CommissionPolicy pol = null;
                BigDecimal bucketPolicyUnit = BigDecimal.ZERO;
                if (!mid.isEmpty()) {
                    pol = integratedPolCache.get(mid);
                    if (pol == null) {
                        pol = commissionService.resolveCommissionPolicyForSettlement(mid);
                        integratedPolCache.put(mid, pol);
                    }
                    bucketPolicyUnit = FeeListTxnAmountService.roundPolicyFixedFeeForBucket(bucket, pol, feeResolver);
                    if (bucketPolicyUnit.signum() > 0) {
                        agg.bucketPolicyFee.merge(bucket, bucketPolicyUnit, BigDecimal::add);
                    }
                }

                if (!mid.isEmpty()) {
                    OpsIntegratedMerchantAgg mag = agg.merchants.computeIfAbsent(mid, k -> new OpsIntegratedMerchantAgg(mid, ctx));
                    mag.txnCount++;
                    mag.bucketCount.merge(bucket, 1L, Long::sum);
                    if (bucketPolicyUnit.signum() > 0) {
                        mag.bucketPolicyFee.merge(bucket, bucketPolicyUnit, BigDecimal::add);
                    }
                    if ("10".equals(st)) {
                        mag.successCount++;
                        mag.approve = mag.approve.add(amt);
                        if (ctx != null) {
                            PayListRowContext policyCtx = ctx.withOmitSettlementFeeFromApprovedTxnBreakdown(true);
                            PayListItemDto.ApprovedSettlementParts p = PayListItemDto.approvedSettlementParts(amt, policyCtx);
                            mag.feeExVat = mag.feeExVat.add(p.feeAmt);
                            mag.feeVat = mag.feeVat.add(p.feeVat);
                            mag.hold = mag.hold.add(p.holdAmt);
                        }
                    } else if (feeListTxnAmountService.countsTowardFinancialSummaryReversal(mid, st)) {
                        mag.reversal = mag.reversal.add(amt);
                    }
                }

                if ("10".equals(st)) {
                    agg.successCount++;
                    agg.approve = agg.approve.add(amt);
                    if (ctx != null) {
                        PayListRowContext policyCtx = ctx.withOmitSettlementFeeFromApprovedTxnBreakdown(true);
                        PayListItemDto.ApprovedSettlementParts p = PayListItemDto.approvedSettlementParts(amt, policyCtx);
                        agg.feeExVat = agg.feeExVat.add(p.feeAmt);
                        agg.feeVat = agg.feeVat.add(p.feeVat);
                        agg.hold = agg.hold.add(p.holdAmt);
                    }
                } else if (feeListTxnAmountService.countsTowardFinancialSummaryReversal(mid, st)) {
                    agg.reversal = agg.reversal.add(amt);
                }
        }

        List<Map<String, Object>> list = new ArrayList<>();
        int masterRowNo = 1;
        for (LocalDate d = effectiveTo; !d.isBefore(effectiveFrom); d = d.minusDays(1)) {
            OpsIntegratedDayAgg dayAgg = byDay.getOrDefault(d, new OpsIntegratedDayAgg());
            List<Map<String, Object>> dayRows = dayAgg.toApiRows(d, masterRowNo, ctxMap, feeResolver);
            if (!dayRows.isEmpty()) {
                list.addAll(dayRows);
                masterRowNo++;
            }
        }
        applyDailySummaryDayListOrder(list, reqIn.getSearchOrderDir());

        Map<String, Object> meta = new LinkedHashMap<>();
        if (rangeStartAdjusted) {
            meta.put("dateRangeAdjusted", true);
            meta.put("note", "조회 시작일이 집계 가능한 마지막 일(" + effectiveTo + ")보다 뒤여서 해당 일 기준으로 표시합니다.");
        }
        if (rangeTo.isAfter(today)) {
            meta.put("displayToDate", effectiveTo.toString());
            meta.put("requestedToDate", rangeTo.toString());
        }
        meta.put("primaryCurrency", primaryNorm);
        meta.put("multiCurrency", multi || !baseCurrencyConfigured);
        meta.put("feeCurrencyFormats", feeResolver.toClientByCurrencyMap());
        meta.put("integratedReportNote",
                "집계 기준일은 거래 적재일(created_at)입니다. 일별결제와 동일합니다. "
                        + "일자마다 거래가 있는 통화만 행으로 표시됩니다(JPY·USD·KRW·THB·CNY·SGD·HKD·EUR). "
                        + "조직구분·검색어(조직)·통화구분으로 로그인 범위 내 하위 조직·가맹 거래를 좁혀 볼 수 있습니다. "
                        + "성공·취소·실패·무효·이메일무효·환불·강제환불 열의 금액은 결제액이 아니라 「건수 × 기본 수수료 정책의 해당 상태 건당(고정) 수수료」입니다(성공=건당, 실패=실패수수료 등). "
                        + "가맹 열은 해당 일자·통화에 한 건이라도 집계된 가맹만 표시되며 업체코드 오름차순입니다. "
                        + "가맹 「환불 | 취소 | 무효」는 각각 건수/건당비용 형식입니다. "
                        + "가맹 수수료(변동·% / 건당)은 정책 결제율(%)·건당 표시입니다. "
                        + "일자 클릭 시 하단 통합 결제내역의 수수료·정산액은 수수료내역과 동일한 건별 산식입니다.");
        try {
            Map<String, Object> bar = computePgTxnStatusBar(base, authentication);
            Map<String, Object> fin = computePayListFinancialSummary(base, authentication);
            meta.put("payListStatusBar", bar);
            if (fin != null) {
                fin.put("integratedReportSummary", true);
                meta.put("payListFinancialSummary", fin);
            }
            putHqLedgerPayDisplayCurrencyMeta(meta);
            putFeeCurrencyFormatMeta(meta);
        } catch (RuntimeException ignored) {
            /* 집계 실패 시 일자 목록만 반환 */
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("list", list);
        out.put("meta", meta);
        return out;
    }

    /** 통합리포트 검색어(조직) 드롭다운 */
    public List<Map<String, Object>> listIntegratedReportOrgUnits(String searchOrgLevel, Authentication authentication) {
        return orgAccessService.listOrgUnitsForSearchLevel(searchOrgLevel, authentication);
    }

    /** 통합리포트 조직구분 — 로그인 조직 단계부터 하위만 */
    public List<Map<String, Object>> listIntegratedReportSearchOrgLevels(Authentication authentication) {
        return orgAccessService.listSearchOrgLevelsForViewer(authentication);
    }

    /** 운영관리 통합 리포트 — 일자·통화 단위 */
    private static final class OpsIntegratedDayAgg {
        final Map<String, OpsIntegratedCurrencyAgg> byCurrency = new HashMap<>();

        OpsIntegratedCurrencyAgg currencyAgg(String cur) {
            return byCurrency.computeIfAbsent(cur, k -> new OpsIntegratedCurrencyAgg());
        }

        List<Map<String, Object>> toApiRows(LocalDate day,
                                            int rowNo,
                                            Map<String, PayListRowContext> ctxMap,
                                            FeeCurrencyRoundResolver feeResolver) {
            List<Map<String, Object>> rows = new ArrayList<>();
            List<String> currencies = new ArrayList<>();
            for (String cur : OPS_INTEGRATED_REPORT_CURRENCY_ORDER) {
                OpsIntegratedCurrencyAgg ca = byCurrency.get(cur);
                if (ca != null && ca.txnCount > 0) {
                    currencies.add(cur);
                }
            }
            for (Map.Entry<String, OpsIntegratedCurrencyAgg> e : byCurrency.entrySet()) {
                if (!currencies.contains(e.getKey()) && e.getValue() != null && e.getValue().txnCount > 0) {
                    currencies.add(e.getKey());
                }
            }
            boolean firstCur = true;
            for (String cur : currencies) {
                OpsIntegratedCurrencyAgg ca = byCurrency.get(cur);
                if (ca == null || ca.txnCount <= 0) {
                    continue;
                }
                rows.add(ca.toApiRow(day, cur, firstCur ? rowNo : null, ctxMap, feeResolver));
                firstCur = false;
            }
            return rows;
        }
    }

    private static Set<String> resolveIntegratedReportAllowedCurrencies(PayListSearchRequest req) {
        String filter = req != null ? req.getSearchCurrencyFilter() : null;
        if (filter != null && !filter.isBlank()) {
            return Set.of(PayListStatusBarBuckets.normalizeCurrency(filter.trim()));
        }
        return new HashSet<>(OPS_INTEGRATED_REPORT_CURRENCY_ORDER);
    }

    /** 통합 리포트 — 일자·통화별 집계 */
    private static final class OpsIntegratedCurrencyAgg {
        long txnCount;
        long successCount;
        BigDecimal approve = BigDecimal.ZERO;
        BigDecimal reversal = BigDecimal.ZERO;
        BigDecimal feeExVat = BigDecimal.ZERO;
        BigDecimal feeVat = BigDecimal.ZERO;
        BigDecimal hold = BigDecimal.ZERO;
        final Map<String, Long> bucketCount = new HashMap<>();
        final Map<String, BigDecimal> bucketPolicyFee = new HashMap<>();
        final Map<String, OpsIntegratedMerchantAgg> merchants = new HashMap<>();

        Map<String, Object> toApiRow(LocalDate day,
                                     String currency,
                                     Integer rowNo,
                                     Map<String, PayListRowContext> ctxMap,
                                     FeeCurrencyRoundResolver feeResolver) {
            FeeListRoundingPolicy rp = feeResolver.forCurrency(currency);
            BigDecimal totalPayment = FeeListRoundingPolicy.round(approve.subtract(reversal), rp);
            BigDecimal totalFeeExVatOut = FeeListRoundingPolicy.round(feeExVat, rp);
            BigDecimal totalVatOut = FeeListRoundingPolicy.round(feeVat, rp);
            BigDecimal totalHoldOut = FeeListRoundingPolicy.round(hold, rp);
            List<Map<String, Object>> bucketRows = new ArrayList<>();
            for (String bk : PayListStatusBarBuckets.DEFAULT_STATUS_BAR_BUCKET_ORDER) {
                if (PayListStatusBarBuckets.OTHER.equals(bk)) {
                    continue;
                }
                Map<String, Object> br = new LinkedHashMap<>();
                br.put("bucket", bk);
                br.put("count", bucketCount.getOrDefault(bk, 0L));
                br.put("amount", PayListStatusBarBuckets.stripTrailingZeros(bucketPolicyFee.getOrDefault(bk, BigDecimal.ZERO)));
                bucketRows.add(br);
            }
            List<Map<String, Object>> merchantRows = new ArrayList<>();
            merchants.values().stream()
                    .filter(m -> m.txnCount > 0)
                    .sorted(Comparator.comparing(m -> m.compId, Comparator.nullsLast(String::compareTo)))
                    .forEach(m -> merchantRows.add(m.toApiRow(currency, ctxMap, feeResolver)));
            Map<String, Object> row = new LinkedHashMap<>();
            if (rowNo != null) {
                row.put("rowNo", rowNo);
            }
            row.put("day", day.toString());
            row.put("currency", currency);
            row.put("totalPayment", PayListStatusBarBuckets.stripTrailingZeros(totalPayment));
            row.put("totalFeeExVat", PayListStatusBarBuckets.stripTrailingZeros(totalFeeExVatOut));
            row.put("depositAmount", PayListStatusBarBuckets.stripTrailingZeros(totalHoldOut));
            row.put("vat", PayListStatusBarBuckets.stripTrailingZeros(totalVatOut));
            row.put("totalTxnCount", txnCount);
            row.put("buckets", bucketRows);
            row.put("merchants", merchantRows);
            row.put("successCount", successCount);
            return row;
        }
    }

    /** 가맹점별 일·통화 집계(통합 리포트 동적 열) */
    private static final class OpsIntegratedMerchantAgg {
        final String compId;
        final PayListRowContext ctx;
        long txnCount;
        long successCount;
        BigDecimal approve = BigDecimal.ZERO;
        BigDecimal reversal = BigDecimal.ZERO;
        BigDecimal feeExVat = BigDecimal.ZERO;
        BigDecimal feeVat = BigDecimal.ZERO;
        BigDecimal hold = BigDecimal.ZERO;
        final Map<String, Long> bucketCount = new HashMap<>();
        final Map<String, BigDecimal> bucketPolicyFee = new HashMap<>();

        OpsIntegratedMerchantAgg(String compId, PayListRowContext ctx) {
            this.compId = compId;
            this.ctx = ctx;
        }

        Map<String, Object> toApiRow(String currency,
                                     Map<String, PayListRowContext> ctxMap,
                                     FeeCurrencyRoundResolver feeResolver) {
            FeeListRoundingPolicy rp = feeResolver.forCurrency(currency);
            BigDecimal totalAmt = FeeListRoundingPolicy.round(approve.subtract(reversal), rp);
            PayListRowContext cctx = ctx != null ? ctx : ctxMap.get(compId);
            String compNm = "";
            if (cctx != null && cctx.getCompNm() != null) {
                compNm = cctx.getCompNm();
            }
            String feeVar = "";
            String feePer = "";
            CommissionPolicy pol = cctx != null ? cctx.getPolicy() : null;
            if (pol != null && feeResolver != null) {
                String policyCur = pol.getCurrencyCode() != null && !pol.getCurrencyCode().isBlank()
                        ? pol.getCurrencyCode().trim().toUpperCase(Locale.ROOT) : "KRW";
                FeeListRoundingPolicy policyRp = feeResolver.forCurrency(policyCur);
                BigDecimal payRate = pol.getPayRate() != null ? pol.getPayRate() : BigDecimal.ZERO;
                BigDecimal perTx = pol.getPerTxFee() != null ? pol.getPerTxFee() : BigDecimal.ZERO;
                feeVar = PayListStatusBarBuckets.stripTrailingZeros(FeeListRoundingPolicy.round(payRate, policyRp));
                feePer = PayListStatusBarBuckets.stripTrailingZeros(FeeListRoundingPolicy.round(perTx, policyRp));
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("compId", compId);
            m.put("compNm", compNm);
            if (cctx != null && cctx.getRegionalNm() != null && !cctx.getRegionalNm().isBlank()) {
                m.put("masterDistNm", cctx.getRegionalNm().trim());
            } else {
                m.put("masterDistNm", "");
            }
            m.put("feeVariable", feeVar);
            m.put("feePerTxn", feePer);
            m.put("feePolicyCurrency", pol != null && pol.getCurrencyCode() != null ? pol.getCurrencyCode().trim().toUpperCase(Locale.ROOT) : "");
            m.put("txnCount", txnCount);
            m.put("successCount", successCount);
            m.put("refundCancelVoid", formatIntegratedMerchantRcv(bucketCount, bucketPolicyFee, rp));
            m.put("totalAmount", PayListStatusBarBuckets.stripTrailingZeros(totalAmt));
            return m;
        }
    }

    private static String formatIntegratedMerchantRcv(Map<String, Long> bucketCount,
                                                      Map<String, BigDecimal> bucketPolicyFee,
                                                      FeeListRoundingPolicy rp) {
        return formatIntegratedMerchantRcvPart(bucketCount, bucketPolicyFee, rp,
                PayListStatusBarBuckets.REFUND, PayListStatusBarBuckets.FORCE_REFUND)
                + " | "
                + formatIntegratedMerchantRcvPart(bucketCount, bucketPolicyFee, rp,
                PayListStatusBarBuckets.CANCEL)
                + " | "
                + formatIntegratedMerchantRcvPart(bucketCount, bucketPolicyFee, rp,
                PayListStatusBarBuckets.VOID, PayListStatusBarBuckets.EMAIL_VOID);
    }

    private static String formatIntegratedMerchantRcvPart(Map<String, Long> bucketCount,
                                                          Map<String, BigDecimal> bucketPolicyFee,
                                                          FeeListRoundingPolicy rp,
                                                          String... buckets) {
        long cnt = 0L;
        BigDecimal fee = BigDecimal.ZERO;
        for (String bk : buckets) {
            cnt += bucketCount.getOrDefault(bk, 0L);
            fee = fee.add(bucketPolicyFee.getOrDefault(bk, BigDecimal.ZERO));
        }
        return cnt + " / " + PayListStatusBarBuckets.stripTrailingZeros(FeeListRoundingPolicy.round(fee, rp));
    }

    /**
     * 결제내역과 동일 필터({@link PayListSearchRequest})로, 거래일({@link PgTrnsctnTxnClock}) 기준 일자별 건수·금액 요약.
     * 상세 목록은 클라이언트가 해당 일자로 {@code /api/calc/payList} 를 호출합니다.
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> buildDailyPayListSummary(LocalDate rangeFrom,
                                                              LocalDate rangeTo,
                                                              PayListSearchRequest template,
                                                              Authentication authentication) {
        if (rangeFrom == null || rangeTo == null || rangeFrom.isAfter(rangeTo)) {
            return List.of();
        }
        long span = ChronoUnit.DAYS.between(rangeFrom, rangeTo) + 1;
        if (span > DAILY_PAY_SUMMARY_MAX_DAYS) {
            throw new IllegalArgumentException("조회 기간은 " + DAILY_PAY_SUMMARY_MAX_DAYS + "일 이내로 지정해 주세요.");
        }
        ZoneId ledgerTz = hqLedgerSysSettingsService.resolveLedgerDisplayZoneId();
        ZoneId opTz = resolvePayListSearchZone(authentication);
        /* 일자 버킷 기본 = 운영 시간대(당일·전일과 동일). 비교정렬 오버라이드 시 그 Zone */
        ZoneId bucketZone = com.pg.util.ViewDisplayTimezoneResolver.currentCompareAlign().orElse(opTz);
        boolean shiftBucket = !bucketZone.equals(ledgerTz);
        LocalDate today = LocalDate.now(bucketZone);
        LocalDate effectiveTo = rangeTo.isAfter(today) ? today : rangeTo;
        if (rangeFrom.isAfter(effectiveTo)) {
            return List.of();
        }
        PayListSearchRequest base = PayListSearchRequest.shallowCopy(template);
        base.setPayListVariant("INTEGRATED");
        /* 운영(또는 비교) 달력 구간 → 표준 paid_at 벽시계 */
        PayListOperationalDayBounds.Bounds dayBounds = PayListOperationalDayBounds.toStandardWallInclusive(
                rangeFrom, effectiveTo, bucketZone, ledgerTz);
        if (shiftBucket) {
            /* 경계 누락 방지 ±1 운영일 */
            dayBounds = PayListOperationalDayBounds.toStandardWallInclusive(
                    rangeFrom.minusDays(1), effectiveTo.plusDays(1), bucketZone, ledgerTz);
        }
        base.setSearchFromDate(rangeFrom);
        base.setSearchToDate(effectiveTo);
        Specification<PgTrnsctn> specFull = buildSpecification(base,
                dayBounds.fromStdInclusive(), dayBounds.toStdInclusive(), authentication);

        AppUser user = (authentication != null && authentication.getPrincipal() instanceof AppUser u) ? u : null;
        OrgLevel level = PayListStatusBarBuckets.resolveViewerOrgLevel(user, orgUnitRepository);
        boolean multi = PayListStatusBarBuckets.isMultiCurrencyViewer(level);
        String primary = PayListStatusBarBuckets.resolveViewerPrimaryCurrency(user, orgUnitRepository, commissionPolicyRepository,
                hqLedgerPayDisplayCurrencyAlpha());
        String primaryNorm = PayListStatusBarBuckets.normalizeCurrency(primary);
        boolean baseCurrencyConfigured = isViewerBaseCurrencyConfigured(user);
        final List<String> currencyOrderTemplate;
        if (baseCurrencyConfigured) {
            currencyOrderTemplate = resolveViewerDisplayCurrencyOrder(user, multi);
        } else {
            currencyOrderTemplate = new ArrayList<>();
        }
        Set<String> allowedCur = baseCurrencyConfigured ? new HashSet<>(currencyOrderTemplate) : null;
        boolean effectiveMultiCurrency = multi || !baseCurrencyConfigured;

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        Set<String> mcodes = new HashSet<>();
        CriteriaQuery<String> cqMids = cb.createQuery(String.class);
        Root<PgTrnsctn> rootMids = cqMids.from(PgTrnsctn.class);
        cqMids.select(rootMids.get("merchantId"));
        cqMids.where(specFull.toPredicate(rootMids, cqMids, cb));
        cqMids.distinct(true);
        for (String mid : entityManager.createQuery(cqMids).getResultList()) {
            if (mid != null && !mid.isBlank()) {
                mcodes.add(mid.trim());
            }
        }
        Map<String, PayListRowContext> ctxMap = buildPayListRowContextMap(mcodes);

        FeeCurrencyRoundResolver dailyFeeResolver = FeeCurrencyRoundResolver.from(hqLedgerSysSettingsService.getOrCreate());
        Map<String, CommissionPolicy> dailyPolCache = preloadSettlementCommissionPolicies(mcodes);
        Map<String, Long> dailyMonthCbCache = new HashMap<>();
        Map<Long, List<ChargebackFeeTier>> dailyTiersByPolicyId = new HashMap<>();

        String feeChFilter = com.pg.util.FeeChannelTxnUtil.normalizeFilter(
                template != null ? template.getSearchFeeChannel() : null);
        final boolean splitFeeChannelRows = feeChFilter.isEmpty();

        Map<String, PayDayFinancialAgg> byDayChannel = new LinkedHashMap<>();
        for (LocalDate d = rangeFrom; !d.isAfter(effectiveTo); d = d.plusDays(1)) {
            byDayChannel.put(d + "|FIAT", new PayDayFinancialAgg());
            byDayChannel.put(d + "|CRYPTO", new PayDayFinancialAgg());
        }

        CriteriaQuery<Tuple> cqRows = cb.createTupleQuery();
        Root<PgTrnsctn> root = cqRows.from(PgTrnsctn.class);
        cqRows.multiselect(
                root.get("paidAt"),
                root.get("createdAt"),
                root.get("merchantId"),
                root.get("status"),
                root.get("curType"),
                root.get("amtKrw"),
                root.get("origin"),
                root.get("van"));
        cqRows.where(specFull.toPredicate(root, cqRows, cb));
        List<Tuple> rowTuples = entityManager.createQuery(cqRows).getResultList();
        for (Tuple tup : rowTuples) {
            LocalDateTime paidAt = tup.get(0, LocalDateTime.class);
            LocalDateTime createdAt = tup.get(1, LocalDateTime.class);
            LocalDateTime clock = paidAt != null ? paidAt : createdAt;
            if (clock == null) {
                continue;
            }
            LocalDate day = shiftBucket
                    ? clock.atZone(ledgerTz).toInstant().atZone(bucketZone).toLocalDate()
                    : clock.toLocalDate();
            if (day.isBefore(rangeFrom) || day.isAfter(effectiveTo)) {
                continue;
            }
            String mid = tup.get(2, String.class);
            String st = tup.get(3, String.class);
            String curRaw = tup.get(4, String.class);
            BigDecimal amt = tup.get(5, BigDecimal.class);
            if (amt == null) {
                amt = BigDecimal.ZERO;
            }
            String origin = tup.get(6, String.class);
            String van = tup.get(7, String.class);
            PgTrnsctn t = new PgTrnsctn();
            t.setMerchantId(mid);
            t.setStatus(st);
            t.setCurType(curRaw);
            t.setAmtKrw(amt);
            t.setOrigin(origin);
            t.setVan(van);
            String chKey = com.pg.util.FeeChannelTxnUtil.resolveChannel(t);
            if (!feeChFilter.isEmpty() && !feeChFilter.equals(chKey)) {
                continue;
            }
            PayDayFinancialAgg agg = byDayChannel.get(day + "|" + chKey);
            if (agg == null) {
                continue;
            }
            agg.txnCount++;
            String bucket = PayListStatusBarBuckets.bucketForPgStatus(st);
            agg.bucketCount.merge(bucket, 1L, Long::sum);
            String compId = mid != null && !mid.isBlank() ? mid.trim() : "";
            PayListRowContext ctx = !compId.isEmpty() ? ctxMap.get(compId) : null;
            String payCurKey = PayListItemDto.payCurKeyForFeeCompute(t, ctx);
            String cur = PayListStatusBarBuckets.normalizeCurrency(payCurKey);
            if (allowedCur != null && !allowedCur.contains(cur)) {
                continue;
            }
            agg.totalTxn.merge(cur, amt, BigDecimal::add);
            if ("10".equals(st)) {
                agg.successCount++;
                agg.approveCountByCur.merge(cur, 1L, Long::sum);
                agg.approve.merge(cur, amt, BigDecimal::add);
            } else if (PayListItemDto.isRefundAmountStatus(st)) {
                agg.refundCountByCur.merge(cur, 1L, Long::sum);
                agg.refund.merge(cur, amt, BigDecimal::add);
            } else if (PayListItemDto.isFailAmountStatus(st)) {
                agg.failCountByCur.merge(cur, 1L, Long::sum);
                agg.fail.merge(cur, amt, BigDecimal::add);
            }
            if (feeListTxnAmountService.countsTowardFinancialSummaryReversal(t)) {
                agg.reversal.merge(cur, amt, BigDecimal::add);
            }
            if (compId.isEmpty()) {
                continue;
            }
            String polKey = compId + "|" + chKey;
            CommissionPolicy pol = dailyPolCache.get(polKey);
            if (pol == null) {
                String polCh = com.pg.util.CommissionFeeChannel.CRYPTO.equals(chKey)
                        ? com.pg.util.CommissionFeeChannel.CRYPTO
                        : (com.pg.util.CommissionFeeChannel.QR.equals(chKey)
                        ? com.pg.util.CommissionFeeChannel.QR
                        : com.pg.util.CommissionFeeChannel.FIAT);
                pol = commissionService.resolveCommissionPolicyForSettlement(compId, polCh);
                dailyPolCache.put(polKey, pol);
            }
            FeeListTxnAmountService.FeeListTxnAmounts amts = feeListTxnAmountService.compute(
                    t, ctx, pol, payCurKey, dailyFeeResolver, dailyMonthCbCache, dailyTiersByPolicyId);
            agg.totalFeeSum.merge(cur, amts.totalFee(), BigDecimal::add);
            agg.holdSum.merge(cur, amts.rollingHoldEst(), BigDecimal::add);
            agg.vatSum.merge(cur, amts.feeVat(), BigDecimal::add);
            agg.rowExpectedPayoutSum.merge(cur, amts.expectedPayout(), BigDecimal::add);
            agg.rowSettlementSum.merge(cur, amts.settlementAmt(), BigDecimal::add);
            if ("10".equals(st)) {
                BigDecimal fx = feeListTxnAmountService.fxFeeForTxn(
                        t, ctx, pol, payCurKey, dailyFeeResolver, dailyMonthCbCache, dailyTiersByPolicyId);
                if (fx.signum() != 0) {
                    agg.fxSum.merge(cur, fx, BigDecimal::add);
                }
            }
        }

        List<Map<String, Object>> out = new ArrayList<>();
        for (LocalDate d = effectiveTo; !d.isBefore(rangeFrom); d = d.minusDays(1)) {
            String[] channelsOut = splitFeeChannelRows
                    ? new String[]{"FIAT", "CRYPTO"}
                    : new String[]{feeChFilter};
            boolean anyEmitted = false;
            for (String chOut : channelsOut) {
                PayDayFinancialAgg agg = byDayChannel.getOrDefault(d + "|" + chOut, new PayDayFinancialAgg());
                if (splitFeeChannelRows && agg.txnCount <= 0) {
                    continue;
                }
                anyEmitted = true;
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("day", d.toString());
                row.put("feeChannel", chOut);
                row.put("txnCount", agg.txnCount);
                row.put("statusBucketCounts", new LinkedHashMap<>(agg.bucketCount));
                row.put("payListFinancialSummary", agg.toPayListFinancialSummaryMap(
                        primaryNorm, allowedCur, effectiveMultiCurrency, baseCurrencyConfigured, currencyOrderTemplate));
                out.add(row);
            }
            if (splitFeeChannelRows && !anyEmitted) {
                Map<String, Object> empty = new LinkedHashMap<>();
                empty.put("day", d.toString());
                empty.put("feeChannel", "");
                empty.put("txnCount", 0);
                empty.put("statusBucketCounts", new LinkedHashMap<>());
                empty.put("payListFinancialSummary", new PayDayFinancialAgg().toPayListFinancialSummaryMap(
                        primaryNorm, allowedCur, effectiveMultiCurrency, baseCurrencyConfigured, currencyOrderTemplate));
                out.add(empty);
            }
        }
        applyDailySummaryDayListOrder(out, template != null ? template.getSearchOrderDir() : null);
        return out;
    }

    /** 일간결제 집계용 — {@link #computePayListFinancialSummary} 와 동일 규칙으로 일별 누적 */
    private static final class PayDayFinancialAgg {
        long txnCount;
        long successCount;
        final Map<String, Long> bucketCount = new HashMap<>();
        final Map<String, BigDecimal> totalTxn = new HashMap<>();
        final Map<String, BigDecimal> approve = new HashMap<>();
        final Map<String, BigDecimal> reversal = new HashMap<>();
        final Map<String, BigDecimal> refund = new HashMap<>();
        final Map<String, BigDecimal> fail = new HashMap<>();
        final Map<String, Long> approveCountByCur = new HashMap<>();
        final Map<String, Long> refundCountByCur = new HashMap<>();
        final Map<String, Long> failCountByCur = new HashMap<>();
        final Map<String, BigDecimal> totalFeeSum = new HashMap<>();
        final Map<String, BigDecimal> holdSum = new HashMap<>();
        final Map<String, BigDecimal> vatSum = new HashMap<>();
        final Map<String, BigDecimal> fxSum = new HashMap<>();
        final Map<String, BigDecimal> rowExpectedPayoutSum = new HashMap<>();
        final Map<String, BigDecimal> rowSettlementSum = new HashMap<>();

        Map<String, Object> toPayListFinancialSummaryMap(String primaryNorm,
                                                          Set<String> allowedCur,
                                                          boolean effectiveMultiCurrency,
                                                          boolean baseCurrencyConfigured,
                                                          List<String> currencyOrderTemplate) {
            List<String> currencyOrder = new ArrayList<>(currencyOrderTemplate);
            if (!baseCurrencyConfigured) {
                currencyOrder.clear();
                Set<String> union = new HashSet<>();
                union.addAll(totalTxn.keySet());
                union.addAll(approve.keySet());
                union.addAll(reversal.keySet());
                union.addAll(refund.keySet());
                union.addAll(fail.keySet());
                union.addAll(totalFeeSum.keySet());
                union.addAll(holdSum.keySet());
                union.addAll(vatSum.keySet());
                union.addAll(fxSum.keySet());
                union.addAll(rowExpectedPayoutSum.keySet());
                union.addAll(rowSettlementSum.keySet());
                currencyOrder.addAll(union);
                PayListStatusBarBuckets.sortCurrencyCodes(currencyOrder);
            }
            if (currencyOrder.isEmpty()) {
                currencyOrder.add(primaryNorm);
            }
            return packPayListFinancialSummaryPayload(totalTxn, approve, reversal, refund, fail,
                    approveCountByCur, refundCountByCur, failCountByCur,
                    totalFeeSum, holdSum, vatSum, fxSum, successCount, false, primaryNorm, currencyOrder, effectiveMultiCurrency,
                    rowExpectedPayoutSum, rowSettlementSum);
        }
    }

    private void applyPayerOverviewLabels(List<Map<String, Object>> list, String adminUiLocale) {
        if (list == null || list.isEmpty()) {
            return;
        }
        String loc = adminUiLocale != null && !adminUiLocale.isBlank() ? adminUiLocale.trim() : "KO";
        for (Map<String, Object> row : list) {
            Object preview = row.get("outcomeReasonPreview");
            row.put("outcomeCause", preview != null ? preview : "");
            String cat = row.get("payerDeviceCategory") != null ? row.get("payerDeviceCategory").toString() : "";
            row.put("payerDeviceLabel", com.pg.util.PayerDeviceCategoryUtil.displayLabel(cat, loc));
            String iso = row.get("payerCountryIso2") != null ? row.get("payerCountryIso2").toString() : "";
            iso = PayerCountryIso2Util.normalize(iso);
            row.put("payerCountryIso2", iso);
            String city = row.get("payerCity") != null ? row.get("payerCity").toString() : "";
            String storedLabel = row.get("payerLocationLabel") != null ? row.get("payerLocationLabel").toString().trim() : "";
            String normalized = com.pg.urlpay.PayerLocationLabelFormatter.normalizeForOverviewDisplay(
                    storedLabel, iso, city);
            String region = normalized;
            if (!region.contains(" | ") && !city.isBlank()) {
                String withCity = com.pg.urlpay.PayerLocationLabelFormatter.formatOverview(iso, city);
                if (withCity.contains(" | ")) {
                    region = withCity;
                }
            }
            if (!region.contains(" | ")) {
                String ip = row.get("payerClientIp") != null ? row.get("payerClientIp").toString().trim() : "";
                if (!ip.isBlank()) {
                    var geoHit = payerGeoIpLookupService.lookup(ip);
                    if (geoHit.isPresent()) {
                        var g = geoHit.get();
                        String code = PayerCountryIso2Util.normalize(
                                g.countryIso2() != null && !g.countryIso2().isBlank() ? g.countryIso2() : iso);
                        String locEn = g.locationEnglish();
                        String enriched = com.pg.urlpay.PayerLocationLabelFormatter.formatOverview(
                                code, locEn != null && !locEn.isBlank() ? locEn : city);
                        if (enriched.contains(" | ")) {
                            region = enriched;
                        }
                    }
                }
            }
            if (region.isBlank()) {
                region = PayListItemDto.payerLocationEnglishLegacy(iso, city);
            }
            row.put("payerRegion", region);
        }
    }

    private Predicate variantPredicate(jakarta.persistence.criteria.Root<PgTrnsctn> root,
                                       jakarta.persistence.criteria.CriteriaBuilder cb, String variant,
                                       jakarta.persistence.criteria.CriteriaQuery<?> query) {
        return switch (variant) {
            case "INTEGRATED", "PAY_OVERVIEW" -> cb.conjunction();
            case "SUCCESS" -> cb.equal(root.get("status"), "10");
            case "FAIL" -> root.get("status").in("F0", "99");
            case "REFUND" -> root.get("status").in("30", "42");
            case "FORCE_REFUND" -> cb.equal(root.get("status"), "31");
            case "CANCEL" -> cb.equal(root.get("status"), "20");
            case "VOID" -> root.get("status").in("21", "40");
            case "MANUAL_VOID" -> root.get("status").in("22", "41");
            case "OFFSET_CANCEL" -> cb.and(
                    cb.equal(cb.upper(cb.trim(cb.coalesce(root.get("settledYn"), cb.literal("N")))), "Y"),
                    root.get("status").in("20", "21", "22", "30", "31", "40", "41", "42"));
            case "URL_PAY" -> cb.equal(root.get("origin"), "URL");
            case "CHATBOT_PAY" -> cb.equal(root.get("origin"), "CHATBOT");
            case "SPLIT_PAY" -> {
                jakarta.persistence.criteria.Subquery<String> sq = query.subquery(String.class);
                jakarta.persistence.criteria.Root<SplitPayInstallment> inst = sq.from(SplitPayInstallment.class);
                sq.select(inst.get("orderNo"));
                yield root.get("orderNo").in(sq);
            }
            case "NOTI" -> cb.equal(root.get("origin"), "NOTI");
            default -> cb.conjunction();
        };
    }
}
