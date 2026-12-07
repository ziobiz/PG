package com.pg.service;

import com.pg.api.dto.PayListSearchRequest;
import com.pg.service.recon.AcquirerReconPolicy;
import com.pg.util.PayListStatusBarBuckets;
import com.pg.util.ViewDisplayTimezoneResolver;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 통합체크 — 선택한 결제대행사 일별 집계와 ICOPAY 같은 대행사 거래를 대조합니다.
 */
@Service
public class IntegratedCheckService {

    private static final List<String> COMPARE_BUCKETS = PayListStatusBarBuckets.DEFAULT_STATUS_BAR_BUCKET_ORDER;
    private static final List<String> COMPARE_CURRENCIES = List.of("THB", "JPY", "KRW", "USD", "CNY");

    private final JpayIntegratedListService jpayIntegratedListService;
    private final PayListService payListService;
    private final HqLedgerSysSettingsService hqLedgerSysSettingsService;
    private final ElementPayClientApiService elementPayClientApiService;
    private final PaysoIntegratedListService paysoIntegratedListService;
    private final KsnetIntegratedListService ksnetIntegratedListService;

    public IntegratedCheckService(JpayIntegratedListService jpayIntegratedListService,
                                  PayListService payListService,
                                  HqLedgerSysSettingsService hqLedgerSysSettingsService,
                                  ElementPayClientApiService elementPayClientApiService,
                                  PaysoIntegratedListService paysoIntegratedListService,
                                  KsnetIntegratedListService ksnetIntegratedListService) {
        this.jpayIntegratedListService = jpayIntegratedListService;
        this.payListService = payListService;
        this.hqLedgerSysSettingsService = hqLedgerSysSettingsService;
        this.elementPayClientApiService = elementPayClientApiService;
        this.paysoIntegratedListService = paysoIntegratedListService;
        this.ksnetIntegratedListService = ksnetIntegratedListService;
    }

    private static final List<String> ALL_ACQUIRER_CODES = List.of(
            "ELEMENTPAY", "JPAY", "PAYSO", "KSNET", "OX");

    @Transactional(readOnly = true)
    public Map<String, Object> buildIntegratedCheckSummary(LocalDate tFrom,
                                                           LocalDate tTo,
                                                           String searchKeyword,
                                                           String searchOrderNo,
                                                           String searchPayDivCd,
                                                           String searchOrderDir,
                                                           String searchAcquirer,
                                                           PayListSearchRequest payTemplate,
                                                           Authentication authentication) {
        return buildIntegratedCheckSummary(tFrom, tTo, searchKeyword, searchOrderNo, searchPayDivCd,
                searchOrderDir, searchAcquirer, payTemplate, authentication, false);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> buildIntegratedCheckSummary(LocalDate tFrom,
                                                           LocalDate tTo,
                                                           String searchKeyword,
                                                           String searchOrderNo,
                                                           String searchPayDivCd,
                                                           String searchOrderDir,
                                                           String searchAcquirer,
                                                           PayListSearchRequest payTemplate,
                                                           Authentication authentication,
                                                           boolean includeZeroCount) {
        Map<String, Object> payload;
        if (isAllAcquirers(searchAcquirer)) {
            payload = buildAllAcquirersSummary(tFrom, tTo, searchKeyword, searchOrderNo, searchPayDivCd,
                    searchOrderDir, payTemplate, authentication);
        } else {
            payload = buildOneAcquirerSummary(tFrom, tTo, searchKeyword, searchOrderNo, searchPayDivCd,
                    searchOrderDir, normalizeAcquirer(searchAcquirer), payTemplate, authentication);
        }
        if (!includeZeroCount) {
            filterZeroCountRows(payload);
        }
        if (payload.get("meta") instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<String, Object> meta = (Map<String, Object>) payload.get("meta");
            meta.put("includeZeroCount", includeZeroCount);
        }
        return payload;
    }

    /** 대행사·ICOPAY 건수가 모두 0인 일자 행 제거 후 번호 재부여. */
    @SuppressWarnings("unchecked")
    private static void filterZeroCountRows(Map<String, Object> payload) {
        if (!(payload.get("list") instanceof List<?> raw)) {
            return;
        }
        List<Map<String, Object>> list = (List<Map<String, Object>>) raw;
        List<Map<String, Object>> kept = new ArrayList<>();
        for (Map<String, Object> row : list) {
            if (row == null) {
                continue;
            }
            Map<String, Object> acq = row.get("acquirer") instanceof Map<?, ?> a
                    ? (Map<String, Object>) a : (row.get("jpay") instanceof Map<?, ?> j ? (Map<String, Object>) j : Map.of());
            Map<String, Object> ico = row.get("icopay") instanceof Map<?, ?> i
                    ? (Map<String, Object>) i : Map.of();
            long acqCnt = longVal(acq.get("totalCount"));
            long icoCnt = longVal(ico.get("totalCount"));
            if (acqCnt == 0L && icoCnt == 0L) {
                continue;
            }
            kept.add(row);
        }
        int rowNo = 1;
        for (Map<String, Object> row : kept) {
            row.put("rowNo", rowNo++);
        }
        payload.put("list", kept);
    }

    private Map<String, Object> buildAllAcquirersSummary(LocalDate tFrom,
                                                         LocalDate tTo,
                                                         String searchKeyword,
                                                         String searchOrderNo,
                                                         String searchPayDivCd,
                                                         String searchOrderDir,
                                                         PayListSearchRequest payTemplate,
                                                         Authentication authentication) {
        List<Map<String, Object>> merged = new ArrayList<>();
        Map<String, Object> jpaySyncMeta = Map.of();
        for (String acq : ALL_ACQUIRER_CODES) {
            Map<String, Object> one = buildOneAcquirerSummary(tFrom, tTo, searchKeyword, searchOrderNo,
                    searchPayDivCd, searchOrderDir, acq, payTemplate, authentication);
            if ("JPAY".equals(acq) && one.get("meta") instanceof Map<?, ?> mm) {
                @SuppressWarnings("unchecked")
                Map<String, Object> m = (Map<String, Object>) mm;
                jpaySyncMeta = m;
            }
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> days = one.get("list") instanceof List<?> l
                    ? (List<Map<String, Object>>) l : List.of();
            merged.addAll(days);
        }
        boolean asc = searchOrderDir != null && "ASC".equalsIgnoreCase(searchOrderDir.trim());
        merged.sort((a, b) -> {
            String da = String.valueOf(a.getOrDefault("day", ""));
            String db = String.valueOf(b.getOrDefault("day", ""));
            int c = asc ? da.compareTo(db) : db.compareTo(da);
            if (c != 0) {
                return c;
            }
            int ia = ALL_ACQUIRER_CODES.indexOf(String.valueOf(a.getOrDefault("acquirerCode", "")));
            int ib = ALL_ACQUIRER_CODES.indexOf(String.valueOf(b.getOrDefault("acquirerCode", "")));
            return Integer.compare(ia < 0 ? 99 : ia, ib < 0 ? 99 : ib);
        });
        int rowNo = 1;
        for (Map<String, Object> row : merged) {
            row.put("rowNo", rowNo++);
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("list", merged);
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("integratedCheck", true);
        meta.put("acquirer", "ALL");
        meta.put("acquirerLabel", "전체");
        meta.putAll(jpaySyncMeta);
        meta.put("jpayIntegrated", true);
        meta.put("integratedCheckNote",
                "전체: ElementPay·JPAY·PAYSO·KSNET·ox 대행사를 일자·대행사 행으로 나열합니다. "
                        + "각 행은 해당 대행사 대사와 ICOPAY를 대조한 결과입니다. "
                        + "기본은 건수 0 행을 숨기고, 「무건수노출」사용 시 모두 표시합니다.");
        payload.put("meta", meta);
        return payload;
    }

    private Map<String, Object> buildOneAcquirerSummary(LocalDate tFrom,
                                                         LocalDate tTo,
                                                         String searchKeyword,
                                                         String searchOrderNo,
                                                         String searchPayDivCd,
                                                         String searchOrderDir,
                                                         String acquirer,
                                                         PayListSearchRequest payTemplate,
                                                         Authentication authentication) {
        ZoneId ledgerTz = hqLedgerSysSettingsService.resolveLedgerDisplayZoneId();
        ZoneId compareZone = ViewDisplayTimezoneResolver.currentCompareAlign().orElse(ledgerTz);
        LocalDate today = LocalDate.now(compareZone);
        LocalDate effectiveTo = tTo.isAfter(today) ? today : tTo;

        List<Map<String, Object>> acquirerDays;
        boolean acquirerCapped = false;
        Map<String, Object> jpaySyncMeta = Map.of();
        if ("ELEMENTPAY".equals(acquirer)) {
            String epKeyword = searchOrderNo != null && !searchOrderNo.isBlank() ? searchOrderNo : searchKeyword;
            String epField = searchOrderNo != null && !searchOrderNo.isBlank() ? "ORDER_NO" : "ALL";
            Map<String, Object> ep = elementPayClientApiService.buildDailyCheckRows(
                    tFrom, effectiveTo, epField, epKeyword, searchPayDivCd, compareZone);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> epDays = ep.get("list") instanceof List<?> el
                    ? (List<Map<String, Object>>) el : List.of();
            acquirerDays = epDays;
            acquirerCapped = Boolean.TRUE.equals(ep.get("capped"));
        } else if ("PAYSO".equals(acquirer)) {
            String psKeyword = searchOrderNo != null && !searchOrderNo.isBlank() ? searchOrderNo : searchKeyword;
            String psField = searchOrderNo != null && !searchOrderNo.isBlank() ? "ORDER_NO" : "ALL";
            Map<String, Object> ps = paysoIntegratedListService.buildDailyCheckRows(
                    tFrom, effectiveTo, psField, psKeyword, searchPayDivCd, compareZone);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> psDays = ps.get("list") instanceof List<?> el
                    ? (List<Map<String, Object>>) el : List.of();
            acquirerDays = psDays;
            acquirerCapped = Boolean.TRUE.equals(ps.get("capped"));
        } else if ("KSNET".equals(acquirer)) {
            String ksKeyword = searchOrderNo != null && !searchOrderNo.isBlank() ? searchOrderNo : searchKeyword;
            String ksField = searchOrderNo != null && !searchOrderNo.isBlank() ? "ORDER_NO" : "ALL";
            Map<String, Object> ks = ksnetIntegratedListService.buildDailyCheckRows(
                    tFrom, effectiveTo, ksField, ksKeyword, searchPayDivCd, compareZone);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> ksDays = ks.get("list") instanceof List<?> el
                    ? (List<Map<String, Object>>) el : List.of();
            acquirerDays = ksDays;
            acquirerCapped = Boolean.TRUE.equals(ks.get("capped"));
        } else if ("OX".equals(acquirer)) {
            acquirerDays = List.of();
        } else {
            Map<String, Object> jpayPayload = jpayIntegratedListService.buildDailyIntegratedSummary(
                    tFrom, tTo, effectiveTo, searchKeyword, searchOrderNo, searchPayDivCd, searchOrderDir, authentication);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> jpayDays = jpayPayload.get("list") instanceof List<?> jl
                    ? (List<Map<String, Object>>) jl : List.of();
            acquirerDays = jpayDays;
            jpaySyncMeta = jpayIntegratedListService.jpaySyncMetaMap();
        }

        PayListSearchRequest payReq = PayListSearchRequest.shallowCopy(payTemplate);
        payReq.setSearchPgCd(acquirer);
        payReq.setSearchFromDate(tFrom);
        payReq.setSearchToDate(effectiveTo);
        if (searchKeyword != null && !searchKeyword.isBlank()) {
            payReq.setSearchKeyword(searchKeyword.trim());
        }
        if (searchPayDivCd != null && !searchPayDivCd.isBlank()) {
            payReq.setSearchPayDivCd(searchPayDivCd.trim());
        }
        List<Map<String, Object>> icopayDays = payListService.buildDailyPayListSummary(
                tFrom, effectiveTo, payReq, authentication);

        Map<String, Map<String, Object>> jpayByDay = indexByDay(acquirerDays);
        Map<String, Map<String, Object>> icopayByDay = indexByDay(icopayDays);

        List<LocalDate> orderedDays = new ArrayList<>();
        for (LocalDate d = effectiveTo; !d.isBefore(tFrom); d = d.minusDays(1)) {
            orderedDays.add(d);
        }
        if (searchOrderDir != null && "ASC".equalsIgnoreCase(searchOrderDir.trim())) {
            List<LocalDate> asc = new ArrayList<>(orderedDays);
            Collections.reverse(asc);
            orderedDays = asc;
        }

        List<Map<String, Object>> out = new ArrayList<>();
        int rowNo = 1;
        Instant now = Instant.now();
        AcquirerReconPolicy.Policy reconPolicy = AcquirerReconPolicy.forAcquirer(acquirer);
        for (LocalDate d : orderedDays) {
            String day = d.toString();
            Map<String, Object> jRow = jpayByDay.getOrDefault(day, emptyJpayDay(day));
            Map<String, Object> iRow = icopayByDay.getOrDefault(day, emptyIcopayDay(day));
            Map<String, Object> jSnap = snapshotFromExternalDay(jRow, acquirer);
            Map<String, Object> iSnap = snapshotFromIcopayDay(iRow);
            boolean reconDataAvailable;
            if (jRow.containsKey("reconAvailable")) {
                reconDataAvailable = Boolean.TRUE.equals(jRow.get("reconAvailable"));
            } else {
                reconDataAvailable = reconPolicy.deliveryMode() != AcquirerReconPolicy.ReconDeliveryMode.UNAVAILABLE;
            }
            boolean confirmReached = reconPolicy.isConfirmWindowReached(d, now);
            boolean queryReady = confirmReached && reconDataAvailable;
            if (!queryReady) {
                jSnap.put("queryPending", Boolean.TRUE);
            }
            List<String> mismatchKeys = queryReady ? diffKeys(jSnap, iSnap) : List.of();
            AcquirerReconPolicy.ReconStatus reconStatus = AcquirerReconPolicy.resolveStatus(
                    acquirer, d, reconDataAvailable, mismatchKeys.isEmpty(), now);
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("day", day);
            one.put("rowNo", rowNo++);
            one.put("match", reconStatus == AcquirerReconPolicy.ReconStatus.CONFIRMED);
            one.put("acquirerQueryReady", queryReady);
            one.put("reconStatus", reconStatus.name());
            one.put("reconStatusLabel", reconStatus.koLabel());
            one.put("reconDeliveryMode", reconPolicy.deliveryMode().name());
            one.put("reconConfirmRule", reconPolicy.confirmRuleKo());
            one.put("mismatchKeys", mismatchKeys);
            one.put("acquirerCode", acquirer);
            one.put("acquirerLabel", acquirerLabel(acquirer));
            one.put("acquirer", jSnap);
            one.put("jpay", jSnap);
            one.put("icopay", iSnap);
            out.add(one);
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("list", out);
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("integratedCheck", true);
        meta.put("acquirer", acquirer);
        meta.put("acquirerLabel", acquirerLabel(acquirer));
        meta.put("reconPolicy", reconPolicy.toMetaMap());
        meta.putAll(jpaySyncMeta);
        meta.put("jpayIntegrated", "JPAY".equals(acquirer));
        if ("ELEMENTPAY".equals(acquirer)) {
            meta.put("integratedCheckNote",
                    "ElementPay 결제 조회와 ICOPAY에 적재된 ElementPay 거래를 일자별로 대조합니다. "
                            + "금액은 실결제 THB 승인금액입니다.");
            if (acquirerCapped) {
                meta.put("note", "ElementPay 조회 건수가 많아 최근 5,000건까지만 대조했습니다.");
            }
        } else if ("PAYSO".equals(acquirer)) {
            meta.put("integratedCheckNote",
                    "PAYSO Inquiry 조회와 ICOPAY에 적재된 PAYSO(·PAYSO JPDP) 거래를 일자별로 대조합니다. "
                            + "금액은 실결제 승인금액(통화별)입니다.");
            if (acquirerCapped) {
                meta.put("note", "PAYSO 조회 건수가 많아 최근 5,000건까지만 대조했습니다.");
            }
        } else if ("KSNET".equals(acquirer)) {
            meta.put("integratedCheckNote",
                    "KSNET 거래내역 대사(PGLST·익일 03:00 KST 이후 확정)와 ICOPAY KSNET 거래를 일자별로 대조합니다. "
                            + "당일·03시 이전 거래는 미확정으로 표시되며, 당일 승인·취소 짝은 무효 1건으로 묶어 집계합니다.");
        } else if ("OX".equals(acquirer)) {
            meta.put("acquirerQueryReady", false);
            meta.put("integratedCheckNote",
                    "ox 결제 조회 API는 아직 없습니다. ICOPAY에 저장된 ox 거래만 보여 주며, 대행사 칸은 연결 대기입니다. "
                            + "ox는 별도 샌드박스 API가 없습니다.");
        } else {
            meta.put("integratedCheckNote",
                    "JPAY(조회통합·DB Export 캐시·거래일)과 ICOPAY에 적재된 JPAY 거래를 일자별로 대조합니다. "
                            + "JPAY는 전산설정 JPAY 통합개요 스케줄로 자동 동기화·DB 저장되며 로그인 후 [검색]만으로 조회됩니다. "
                            + "즉시 갱신이 필요할 때만 [JPAY 동기화]를 사용하세요.");
            Object cached = jpaySyncMeta.get("cachedTotal");
            if (cached instanceof Number n && n.longValue() == 0L) {
                meta.put("note",
                        "저장된 JPAY Export 캐시가 없습니다. 전산설정관리에서 JPAY 자동 동기화 주기를 켜거나 [JPAY 동기화]를 실행하세요.");
            }
        }
        if (tTo.isAfter(today)) {
            meta.put("displayToDate", today.toString());
            meta.put("requestedToDate", tTo.toString());
        }
        payload.put("meta", meta);
        return payload;
    }

    private static Map<String, Map<String, Object>> indexByDay(List<Map<String, Object>> rows) {
        Map<String, Map<String, Object>> out = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            if (row == null) {
                continue;
            }
            Object day = row.get("day");
            if (day != null) {
                out.put(String.valueOf(day), row);
            }
        }
        return out;
    }

    private static Map<String, Object> emptyJpayDay(String day) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("day", day);
        m.put("totalElements", 0L);
        m.put("statusBucketCounts", new LinkedHashMap<>());
        m.put("meta", Map.of("payListFinancialSummary", Map.of("paymentByCurrency", Map.of())));
        return m;
    }

    private static Map<String, Object> emptyIcopayDay(String day) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("day", day);
        m.put("txnCount", 0L);
        m.put("statusBucketCounts", new LinkedHashMap<>());
        m.put("payListFinancialSummary", Map.of("paymentByCurrency", Map.of()));
        return m;
    }

    private static boolean isAllAcquirers(String raw) {
        if (raw == null || raw.isBlank()) {
            return true;
        }
        String v = raw.trim().toUpperCase(java.util.Locale.ROOT);
        return "ALL".equals(v) || "전체".equals(raw.trim()) || "__ALL__".equals(v);
    }

    private static String normalizeAcquirer(String raw) {
        if (isAllAcquirers(raw)) {
            return "ALL";
        }
        String v = raw != null ? raw.trim().toUpperCase(java.util.Locale.ROOT) : "";
        if ("ELEMENTPAY".equals(v)) {
            return "ELEMENTPAY";
        }
        if ("PAYSO".equals(v) || v.startsWith("PAYSO_") || "PAYSOLUTIONS".equals(v)) {
            return "PAYSO";
        }
        if ("KSNET".equals(v) || v.startsWith("KSNET")) {
            return "KSNET";
        }
        if ("OX".equals(v) || "OXPAY".equals(v)) {
            return "OX";
        }
        return "JPAY";
    }

    private static String acquirerLabel(String acquirer) {
        if ("ALL".equals(acquirer)) {
            return "전체";
        }
        if ("ELEMENTPAY".equals(acquirer)) {
            return "ElementPay";
        }
        if ("PAYSO".equals(acquirer)) {
            return "PAYSO";
        }
        if ("KSNET".equals(acquirer)) {
            return "KSNET";
        }
        if ("OX".equals(acquirer)) {
            return "ox";
        }
        return "JPAY";
    }

    private static Map<String, Object> snapshotFromExternalDay(Map<String, Object> row, String source) {
        Map<String, Object> snap = new LinkedHashMap<>();
        snap.put("source", source);
        snap.put("totalCount", longVal(row.get("totalElements")));
        snap.put("statusBucketCounts", bucketMap(row.get("statusBucketCounts")));
        Object metaObj = row.get("meta");
        Map<String, Object> fin = Map.of();
        if (metaObj instanceof Map<?, ?> meta && meta.get("payListFinancialSummary") instanceof Map<?, ?> f) {
            @SuppressWarnings("unchecked")
            Map<String, Object> fm = (Map<String, Object>) f;
            fin = fm;
        }
        snap.put("paymentByCurrency", compareCurrencyAmounts(fin));
        return snap;
    }

    private static Map<String, Object> snapshotFromIcopayDay(Map<String, Object> row) {
        Map<String, Object> snap = new LinkedHashMap<>();
        snap.put("source", "ICOPAY");
        snap.put("totalCount", longVal(row.get("txnCount")));
        snap.put("statusBucketCounts", bucketMap(row.get("statusBucketCounts")));
        Object finObj = row.get("payListFinancialSummary");
        Map<String, Object> fin = finObj instanceof Map<?, ?> f ? castMap(f) : Map.of();
        snap.put("paymentByCurrency", compareCurrencyAmounts(fin));
        return snap;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> castMap(Map<?, ?> m) {
        return (Map<String, Object>) m;
    }

    private static Map<String, Long> bucketMap(Object raw) {
        Map<String, Long> out = new LinkedHashMap<>();
        if (!(raw instanceof Map<?, ?> m)) {
            for (String key : COMPARE_BUCKETS) {
                out.put(key, 0L);
            }
            return out;
        }
        for (String key : COMPARE_BUCKETS) {
            out.put(key, longVal(m.get(key)));
        }
        return out;
    }

    /** JPAY·ICOPAY 통화 대조 — 결제내역 승인(성공) 금액 기준 */
    private static Map<String, String> compareCurrencyAmounts(Map<String, Object> fin) {
        Map<String, String> out = new LinkedHashMap<>();
        Object abc = fin.get("approveByCurrency");
        Object pbc = fin.get("paymentByCurrency");
        for (String cur : COMPARE_CURRENCIES) {
            Object raw = abc instanceof Map<?, ?> am ? am.get(cur) : null;
            if (raw == null && pbc instanceof Map<?, ?> pm) {
                raw = pm.get(cur);
            }
            out.put(cur, normalizeMoney(raw));
        }
        return out;
    }

    private static List<String> diffKeys(Map<String, Object> jpay, Map<String, Object> icopay) {
        List<String> keys = new ArrayList<>();
        if (longVal(jpay.get("totalCount")) != longVal(icopay.get("totalCount"))) {
            keys.add("totalCount");
        }
        Map<String, Long> jb = castLongMap(jpay.get("statusBucketCounts"));
        Map<String, Long> ib = castLongMap(icopay.get("statusBucketCounts"));
        for (String bucket : COMPARE_BUCKETS) {
            if (!Long.valueOf(jb.getOrDefault(bucket, 0L)).equals(ib.getOrDefault(bucket, 0L))) {
                keys.add(bucket);
            }
        }
        Map<String, String> jc = castStringMap(jpay.get("paymentByCurrency"));
        Map<String, String> ic = castStringMap(icopay.get("paymentByCurrency"));
        for (String cur : COMPARE_CURRENCIES) {
            if (!jc.getOrDefault(cur, "0").equals(ic.getOrDefault(cur, "0"))) {
                keys.add("payCur_" + cur);
            }
        }
        return keys;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Long> castLongMap(Object raw) {
        if (raw instanceof Map<?, ?> m) {
            return (Map<String, Long>) raw;
        }
        return Map.of();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> castStringMap(Object raw) {
        if (raw instanceof Map<?, ?> m) {
            return (Map<String, String>) raw;
        }
        return Map.of();
    }

    private static long longVal(Object v) {
        if (v instanceof Number n) {
            return n.longValue();
        }
        if (v == null) {
            return 0L;
        }
        try {
            return Long.parseLong(String.valueOf(v).trim());
        } catch (Exception ignored) {
            return 0L;
        }
    }

    private static String normalizeMoney(Object raw) {
        if (raw == null) {
            return "0";
        }
        String s = String.valueOf(raw).trim();
        if (s.isEmpty() || "—".equals(s) || "-".equals(s)) {
            return "0";
        }
        try {
            return PayListStatusBarBuckets.stripTrailingZeros(new BigDecimal(s.replace(",", "")));
        } catch (Exception ignored) {
            return s;
        }
    }
}
