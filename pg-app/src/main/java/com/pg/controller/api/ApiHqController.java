package com.pg.controller.api;

import com.pg.api.ApiResponse;
import com.pg.api.dto.PageResult;
import com.pg.entity.ChargebackFeePolicy;
import com.pg.entity.ChargebackFeeTier;
import com.pg.entity.CommissionPolicy;
import com.pg.entity.HqApiConfig;
import com.pg.entity.OrgLevel;
import com.pg.entity.OrgUnit;
import com.pg.entity.PgAgency;
import com.pg.entity.PgAgencyCostPolicy;
import com.pg.repository.ChargebackFeePolicyRepository;
import com.pg.repository.CommissionPolicyRepository;
import com.pg.repository.HqApiConfigRepository;
import com.pg.repository.OrgUnitRepository;
import com.pg.repository.MerchantPgBindingRepository;
import com.pg.repository.PgAgencyCostPolicyRepository;
import com.pg.repository.PgAgencyRepository;
import com.pg.entity.AppUser;
import com.pg.service.AuthService;
import com.pg.service.HolidayPresetService;
import com.pg.service.HqPayCopyTranslationService;
import com.pg.service.HqServerManageService;
import com.pg.service.OrgPagePermissionService;
import com.pg.service.OrgTabletMenuService;
import com.pg.service.PayFollowPolicyService;
import com.pg.service.OrgUnitChangeAuditService;
import com.pg.service.ServerUsageService;
import com.pg.service.UrlPayCheckoutFieldPresetService;
import com.pg.service.UrlPayDisplayFxService;
import com.pg.util.CommissionFeeChannel;
import com.pg.util.CommissionTierJsonHelper;
import com.pg.util.PercentDecimalHelper;
import com.pg.util.QrCommissionCurrency;
import com.pg.util.PgAgencyPayFollowCapability;
import com.pg.util.RouteNoDisplayUtil;
import com.pg.util.VoidRefundSettlementModeUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 본사(HQ) API — 배포설정·API연동/배포 화면에서 저장하는 구성
 * 1. PG사 API 연동  2. 기본 수수료 정책  3. API 구성 세팅  4. 조직별 권한 세팅
 */
@RestController
@RequestMapping(value = "/api/hq", produces = "application/json")
public class ApiHqController {
    private static final String TEMPLATE_SCOPE_PREFIX = "HQPOL:";
    private static final ObjectMapper HQ_OBJECT_MAPPER = new ObjectMapper();

    private final CommissionPolicyRepository commissionPolicyRepository;
    private final ChargebackFeePolicyRepository chargebackFeePolicyRepository;
    private final HqApiConfigRepository hqApiConfigRepository;
    private final PgAgencyRepository pgAgencyRepository;
    private final PgAgencyCostPolicyRepository pgAgencyCostPolicyRepository;
    private final MerchantPgBindingRepository merchantPgBindingRepository;
    private final HolidayPresetService holidayPresetService;
    private final OrgPagePermissionService orgPagePermissionService;
    private final HqServerManageService hqServerManageService;
    private final ServerUsageService serverUsageService;
    private final OrgUnitRepository orgUnitRepository;
    private final AuthService authService;
    private final OrgUnitChangeAuditService orgUnitChangeAuditService;
    private final HqPayCopyTranslationService hqPayCopyTranslationService;
    private final PayFollowPolicyService payFollowPolicyService;
    private final OrgTabletMenuService orgTabletMenuService;
    private final UrlPayCheckoutFieldPresetService urlPayCheckoutFieldPresetService;
    private final UrlPayDisplayFxService urlPayDisplayFxService;
    private final com.pg.urlpay.UrlPayCheckoutMoveService urlPayCheckoutMoveService;
    private final com.pg.urlpay.CheckoutHeaderSubtitleCopyService checkoutHeaderSubtitleCopyService;
    private final com.pg.urlpay.RedirectCheckoutCopyService redirectCheckoutCopyService;
    private final com.pg.urlpay.SimplePayCheckoutCopyService simplePayCheckoutCopyService;
    private final com.pg.urlpay.SimplePayBrandResolver simplePayBrandResolver;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.pg.service.NotiWebhookSignSyncService notiWebhookSignSyncService;

    public ApiHqController(CommissionPolicyRepository commissionPolicyRepository,
                           ChargebackFeePolicyRepository chargebackFeePolicyRepository,
                           HqApiConfigRepository hqApiConfigRepository,
                           PgAgencyRepository pgAgencyRepository,
                           PgAgencyCostPolicyRepository pgAgencyCostPolicyRepository,
                           MerchantPgBindingRepository merchantPgBindingRepository,
                           HolidayPresetService holidayPresetService,
                           OrgPagePermissionService orgPagePermissionService,
                           HqServerManageService hqServerManageService,
                           ServerUsageService serverUsageService,
                           OrgUnitRepository orgUnitRepository,
                           AuthService authService,
                           OrgUnitChangeAuditService orgUnitChangeAuditService,
                           HqPayCopyTranslationService hqPayCopyTranslationService,
                           PayFollowPolicyService payFollowPolicyService,
                           OrgTabletMenuService orgTabletMenuService,
                           UrlPayCheckoutFieldPresetService urlPayCheckoutFieldPresetService,
                           UrlPayDisplayFxService urlPayDisplayFxService,
                           com.pg.urlpay.UrlPayCheckoutMoveService urlPayCheckoutMoveService,
                           com.pg.urlpay.CheckoutHeaderSubtitleCopyService checkoutHeaderSubtitleCopyService,
                           com.pg.urlpay.RedirectCheckoutCopyService redirectCheckoutCopyService,
                           com.pg.urlpay.SimplePayCheckoutCopyService simplePayCheckoutCopyService,
                           com.pg.urlpay.SimplePayBrandResolver simplePayBrandResolver) {
        this.commissionPolicyRepository = commissionPolicyRepository;
        this.chargebackFeePolicyRepository = chargebackFeePolicyRepository;
        this.hqApiConfigRepository = hqApiConfigRepository;
        this.pgAgencyRepository = pgAgencyRepository;
        this.pgAgencyCostPolicyRepository = pgAgencyCostPolicyRepository;
        this.merchantPgBindingRepository = merchantPgBindingRepository;
        this.holidayPresetService = holidayPresetService;
        this.orgPagePermissionService = orgPagePermissionService;
        this.hqServerManageService = hqServerManageService;
        this.serverUsageService = serverUsageService;
        this.orgUnitRepository = orgUnitRepository;
        this.authService = authService;
        this.orgUnitChangeAuditService = orgUnitChangeAuditService;
        this.hqPayCopyTranslationService = hqPayCopyTranslationService;
        this.payFollowPolicyService = payFollowPolicyService;
        this.orgTabletMenuService = orgTabletMenuService;
        this.urlPayCheckoutFieldPresetService = urlPayCheckoutFieldPresetService;
        this.urlPayDisplayFxService = urlPayDisplayFxService;
        this.urlPayCheckoutMoveService = urlPayCheckoutMoveService;
        this.checkoutHeaderSubtitleCopyService = checkoutHeaderSubtitleCopyService;
        this.redirectCheckoutCopyService = redirectCheckoutCopyService;
        this.simplePayCheckoutCopyService = simplePayCheckoutCopyService;
        this.simplePayBrandResolver = simplePayBrandResolver;
    }

    private static PageResult<Map<String, Object>> emptyPage(int page, int size) {
        PageResult<Map<String, Object>> pr = new PageResult<>();
        pr.setList(new ArrayList<>());
        pr.setPage(page);
        pr.setSize(size);
        pr.setTotalElements(0);
        pr.setTotalPages(1);
        return pr;
    }

    /** 사용(Y)인 결제대행사가 정확히 1건이면 운영(operational)을 자동 Y로 맞춤 */
    private void ensureSingleUseAgencyOperational() {
        List<PgAgency> all = pgAgencyRepository.findAllByOrderByPgCdAsc();
        List<PgAgency> active = all.stream()
                .filter(a -> a.getUseYn() != null && "Y".equalsIgnoreCase(a.getUseYn().trim()))
                .toList();
        if (active.size() != 1) {
            return;
        }
        PgAgency only = active.get(0);
        String op = only.getOperationalYn();
        if (op == null || !"Y".equalsIgnoreCase(op.trim())) {
            only.setOperationalYn("Y");
            pgAgencyRepository.save(only);
        }
    }

    private static boolean isPgOperationalYes(PgAgency p) {
        return p.getOperationalYn() != null && "Y".equalsIgnoreCase(p.getOperationalYn().trim());
    }

    private static boolean ynPg(String v) {
        return v != null && "Y".equalsIgnoreCase(v.trim());
    }

    /**
     * API Key·MD5 등 — 원문 대신 앞 4자 + ***** + 뒤 4자 (미등록이면 빈 문자열).
     * 키가 짧으면 노출 글자 수를 키 길이의 1/4 이하로 제한해 원문이 거의 드러나지 않게 한다.
     */
    private static String maskSecretPreview(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String t = raw.trim();
        int side = Math.min(4, t.length() / 4);
        String head = t.substring(0, side);
        String tail = t.substring(t.length() - side);
        return head + "*****" + tail;
    }

    private static String integrationScopeLabel(PgAgency p) {
        List<String> parts = new ArrayList<>();
        if (ynPg(p.getIntegNotiYn())) {
            parts.add("노티");
        }
        if (ynPg(p.getIntegUrlPayYn())) {
            parts.add("URL");
        }
        if (ynPg(p.getIntegUrlPayRepayYn())) {
            parts.add("URL재결제");
        }
        if (ynPg(p.getIntegWebChatbotYn())) {
            parts.add("챗봇");
        }
        if (ynPg(p.getIntegApiYn())) {
            parts.add("API");
        }
        if (ynPg(p.getIntegApiSubscriptionYn())) {
            parts.add("API구독");
        }
        return parts.isEmpty() ? "—" : String.join("/", parts);
    }

    /** DB 플래그 기준 단일/복합 용도 코드: NOTI, URL_PAY, WEB_CHATBOT, API, MULTI(레거시), 빈 문자열 */
    private static String resolveIntegKind(PgAgency p) {
        List<String> ys = new ArrayList<>();
        if (ynPg(p.getIntegNotiYn())) {
            ys.add("NOTI");
        }
        if (ynPg(p.getIntegUrlPayYn())) {
            ys.add("URL_PAY");
        }
        if (ynPg(p.getIntegUrlPayRepayYn())) {
            ys.add("URL_PAY_REPAY");
        }
        if (ynPg(p.getIntegWebChatbotYn())) {
            ys.add("WEB_CHATBOT");
        }
        if (ynPg(p.getIntegApiYn())) {
            ys.add("API");
        }
        if (ynPg(p.getIntegApiSubscriptionYn())) {
            ys.add("API_SUBSCRIPTION");
        }
        if (ys.size() == 1) {
            return ys.get(0);
        }
        if (ys.size() > 1) {
            return "MULTI";
        }
        return "";
    }

    private static String integKindLabel(String kind) {
        if (kind == null || kind.isEmpty()) {
            return "";
        }
        return switch (kind) {
            case "NOTI" -> "노티";
            case "URL_PAY" -> "URL";
            case "URL_PAY_REPAY" -> "URL재결제";
            case "WEB_CHATBOT" -> "챗봇";
            case "API" -> "API";
            case "API_SUBSCRIPTION" -> "API구독";
            case "MULTI" -> "복합(레거시)";
            default -> kind;
        };
    }

    private static String primaryEndpointForRow(PgAgency p, String kind) {
        if ("NOTI".equals(kind)) {
            return nz(p.getEndpointNoti());
        }
        if ("URL_PAY".equals(kind)) {
            return nz(p.getEndpointUrlPay());
        }
        if ("URL_PAY_REPAY".equals(kind)) {
            return nz(p.getEndpointUrlPayRepay());
        }
        if ("WEB_CHATBOT".equals(kind) || "API".equals(kind)) {
            String a = nz(p.getEndpointApi());
            return !a.isEmpty() ? a : nz(p.getApiEndpoint());
        }
        if ("API_SUBSCRIPTION".equals(kind)) {
            return nz(p.getEndpointApiSubscription());
        }
        if ("MULTI".equals(kind)) {
            return endpointsSummary(p);
        }
        return firstNonBlank(nz(p.getEndpointNoti()), nz(p.getEndpointUrlPay()), nz(p.getEndpointApi()), nz(p.getApiEndpoint()));
    }

    private static String nz(String s) {
        return s != null ? s.trim() : "";
    }

    private static String firstNonBlank(String... xs) {
        if (xs == null) {
            return "";
        }
        for (String x : xs) {
            if (x != null && !x.isBlank()) {
                return x.trim();
            }
        }
        return "";
    }

    private static String endpointsSummary(PgAgency p) {
        StringBuilder sb = new StringBuilder();
        appendEp(sb, "노티", p.getEndpointNoti());
        appendEp(sb, "URL", p.getEndpointUrlPay());
        appendEp(sb, "URL재결제", p.getEndpointUrlPayRepay());
        appendEp(sb, "API", p.getEndpointApi());
        appendEp(sb, "API구독", p.getEndpointApiSubscription());
        if (p.getApiEndpoint() != null && !p.getApiEndpoint().isBlank()) {
            appendEp(sb, "구버전", p.getApiEndpoint());
        }
        String s = sb.toString().trim();
        if (s.length() > 140) {
            return s.substring(0, 137) + "...";
        }
        return s.isEmpty() ? "—" : s;
    }

    private static void appendEp(StringBuilder sb, String tag, String url) {
        if (url == null || url.isBlank()) {
            return;
        }
        if (!sb.isEmpty()) {
            sb.append(' ');
        }
        String u = url.trim();
        if (u.length() > 48) {
            u = u.substring(0, 45) + "...";
        }
        sb.append(tag).append(':').append(u);
    }

    /**
     * 본사 {@code url_pay_display_fx_json.pgSettings} 에서 PG코드별 {@code amountMode}(STANDARD|DISPLAY|BLIND) 맵.
     * 키는 대문자 PG코드.
     */
    private Map<String, String> urlPayAmountModeMapFromHqFxJson() {
        Map<String, String> map = new HashMap<>();
        try {
            String raw = hqApiConfigRepository.findAll().stream()
                    .findFirst()
                    .map(HqApiConfig::getUrlPayDisplayFxJson)
                    .orElse(null);
            if (raw == null || raw.isBlank()) {
                return map;
            }
            JsonNode root = HQ_OBJECT_MAPPER.readTree(raw);
            JsonNode pg = root.path("pgSettings");
            if (!pg.isObject()) {
                return map;
            }
            Iterator<Map.Entry<String, JsonNode>> it = pg.fields();
            while (it.hasNext()) {
                Map.Entry<String, JsonNode> e = it.next();
                String cd = e.getKey() != null ? e.getKey().trim().toUpperCase(Locale.ROOT) : "";
                if (cd.isEmpty()) {
                    continue;
                }
                JsonNode row = e.getValue();
                if (row != null && row.isObject()) {
                    String am = row.path("amountMode").asText("STANDARD").trim().toUpperCase(Locale.ROOT);
                    if ("BLIND".equals(am)) {
                        map.put(cd, "BLIND");
                    } else if ("DISPLAY".equals(am)) {
                        map.put(cd, "DISPLAY");
                    } else {
                        map.put(cd, "STANDARD");
                    }
                }
            }
        } catch (Exception ignored) {
            /* 빈 맵 */
        }
        return map;
    }

    private static String urlPayAmountModeListLabel(String upAm) {
        if ("BLIND".equals(upAm)) {
            return "BLIND";
        }
        if ("DISPLAY".equals(upAm)) {
            return "DP";
        }
        return "일반";
    }

    private void mergeUrlPayAmountModeIntoDisplayFxJson(String pgCdRaw, String modeRaw) {
        if (pgCdRaw == null || pgCdRaw.isBlank()) {
            return;
        }
        String pgU = pgCdRaw.trim().toUpperCase(Locale.ROOT);
        String modeTrim = modeRaw != null ? modeRaw.trim().toUpperCase(Locale.ROOT) : "";
        String am = "BLIND".equals(modeTrim) ? "BLIND" : ("DISPLAY".equals(modeTrim) ? "DISPLAY" : "STANDARD");
        HqApiConfig c = hqApiConfigRepository.findAll().stream().findFirst().orElse(null);
        if (c == null) {
            return;
        }
        ObjectNode root;
        try {
            String raw = c.getUrlPayDisplayFxJson();
            if (raw == null || raw.isBlank()) {
                root = HQ_OBJECT_MAPPER.createObjectNode();
            } else {
                JsonNode n = HQ_OBJECT_MAPPER.readTree(raw);
                root = n.isObject() ? (ObjectNode) n : HQ_OBJECT_MAPPER.createObjectNode();
            }
        } catch (Exception e) {
            root = HQ_OBJECT_MAPPER.createObjectNode();
        }
        if (!root.has("pgSettings") || !root.get("pgSettings").isObject()) {
            root.set("pgSettings", HQ_OBJECT_MAPPER.createObjectNode());
        }
        ObjectNode pgSettings = (ObjectNode) root.get("pgSettings");
        ObjectNode pgRow;
        if (pgSettings.has(pgU) && pgSettings.get(pgU).isObject()) {
            pgRow = (ObjectNode) pgSettings.get(pgU);
        } else {
            pgRow = HQ_OBJECT_MAPPER.createObjectNode();
        }
        pgRow.put("amountMode", am);
        if ("STANDARD".equals(am)) {
            pgRow.remove("displayCurrency");
            /* QBANG 일반형: URL결제설정에서 지정한 실결제 통화(예: DEV KRW)는 유지 */
            boolean qbangKeepSettle = pgU.startsWith("QBANG") || pgU.startsWith("QBANK") || pgU.startsWith("QRBANK");
            if (!qbangKeepSettle) {
                pgRow.remove("settlementCurrency");
            }
            pgRow.remove("fxMode");
            pgRow.remove("manualThbPerUnit");
            pgRow.remove("manualSettlementPerUnit");
            pgRow.remove("marginRate");
        }
        pgSettings.set(pgU, pgRow);
        c.setUrlPayDisplayFxJson(root.toString());
        hqApiConfigRepository.save(c);
    }

    /** 1. PG사 API 연동 - 결제대행사 목록 (가맹점 배포용 결제 모듈) */
    @GetMapping("/pgApiMng")
    public ResponseEntity<ApiResponse<PageResult<Map<String, Object>>>> pgApiMng(
            @RequestParam(required = false) String searchPgNm,
            @RequestParam(required = false) String searchUseYn,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        ensureSingleUseAgencyOperational();
        List<PgAgency> all = pgAgencyRepository.findAllByOrderByPgCdAsc();
        List<PgAgency> filtered = all.stream()
                .filter(p -> (searchPgNm == null || searchPgNm.isEmpty() || (p.getPgNm() != null && p.getPgNm().contains(searchPgNm))))
                .filter(p -> (searchUseYn == null || searchUseYn.isEmpty() || (p.getUseYn() != null && p.getUseYn().equals(searchUseYn))))
                .toList();
        int start = (page - 1) * size;
        int end = Math.min(start + size, filtered.size());
        Map<String, String> urlPayAmByPg = urlPayAmountModeMapFromHqFxJson();
        Map<Long, PgAgencyCostPolicy> costById = new HashMap<>();
        pgAgencyCostPolicyRepository.findAll().forEach(cp -> {
            if (cp.getId() == null) return;
            costById.put(cp.getId(), cp);
        });
        List<Map<String, Object>> list = filtered.subList(start, Math.max(start, end)).stream()
                .map(p -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", p.getId());
                    m.put("pgCd", p.getPgCd());
                    m.put("pgNm", p.getPgNm());
                    m.put("apiEndpoint", p.getApiEndpoint());
                    m.put("endpointNoti", p.getEndpointNoti() != null ? p.getEndpointNoti() : "");
                    m.put("endpointUrlPay", p.getEndpointUrlPay() != null ? p.getEndpointUrlPay() : "");
                    m.put("endpointUrlPayRepay", p.getEndpointUrlPayRepay() != null ? p.getEndpointUrlPayRepay() : "");
                    m.put("endpointApi", p.getEndpointApi() != null ? p.getEndpointApi() : "");
                    m.put("endpointApiSubscription", p.getEndpointApiSubscription() != null ? p.getEndpointApiSubscription() : "");
                    m.put("integNotiYn", ynPg(p.getIntegNotiYn()) ? "Y" : "N");
                    m.put("integUrlPayYn", ynPg(p.getIntegUrlPayYn()) ? "Y" : "N");
                    m.put("integUrlPayRepayYn", ynPg(p.getIntegUrlPayRepayYn()) ? "Y" : "N");
                    m.put("integWebChatbotYn", ynPg(p.getIntegWebChatbotYn()) ? "Y" : "N");
                    m.put("integApiYn", ynPg(p.getIntegApiYn()) ? "Y" : "N");
                    m.put("integApiSubscriptionYn", ynPg(p.getIntegApiSubscriptionYn()) ? "Y" : "N");
                    String integKind = resolveIntegKind(p);
                    m.put("integKind", integKind);
                    m.put("integKindLabel", integKindLabel(integKind));
                    m.put("primaryEndpoint", primaryEndpointForRow(p, integKind));
                    m.put("integrationScopeLabel", integrationScopeLabel(p));
                    if (ynPg(p.getIntegUrlPayYn())) {
                        String pgKey = p.getPgCd() != null ? p.getPgCd().trim().toUpperCase(Locale.ROOT) : "";
                        String upAm = urlPayAmByPg.getOrDefault(pgKey, "STANDARD");
                        m.put("urlPayAmountMode", upAm);
                        m.put("urlPayAmountModeLabel", urlPayAmountModeListLabel(upAm));
                    } else {
                        m.put("urlPayAmountMode", "");
                        m.put("urlPayAmountModeLabel", "—");
                    }
                    m.put("endpointsSummary", endpointsSummary(p));
                    m.put("useYn", p.getUseYn());
                    m.put("operationalYn", isPgOperationalYes(p) ? "Y" : "N");
                    m.put("merchantMid", p.getMerchantMid() != null ? p.getMerchantMid() : "");
                    boolean hasApi = p.getApiKey() != null && !p.getApiKey().isBlank();
                    boolean hasMd5 = p.getMd5SecretKey() != null && !p.getMd5SecretKey().isBlank();
                    m.put("hasApiKey", hasApi ? "Y" : "N");
                    m.put("hasMd5Key", hasMd5 ? "Y" : "N");
                    /* 원문 미노출 — 앞 4자+*****+뒤 4자만 (편집 화면에서 등록 여부·구분용) */
                    m.put("apiKeyMasked", hasApi ? maskSecretPreview(p.getApiKey()) : "");
                    m.put("md5KeyMasked", hasMd5 ? maskSecretPreview(p.getMd5SecretKey()) : "");
                    m.put("routeNo", RouteNoDisplayUtil.formatForDisplay(p.getRouteNo()));
                    m.put("sandboxYn", p.getSandboxYn() != null ? p.getSandboxYn() : "Y");
                    m.put("credentialsExtraJson", p.getCredentialsExtraJson() != null ? p.getCredentialsExtraJson() : "");
                    m.put("extSettleMode", p.getExtSettleMode() != null ? p.getExtSettleMode() : "OFF");
                    m.put("extSettleLag", p.getExtSettleLag() != null ? p.getExtSettleLag() : "");
                    m.put("extSettleBatchTime", p.getExtSettleBatchTime() != null ? p.getExtSettleBatchTime().toString() : "");
                    m.put("acquirerUseYn", p.getAcquirerUseYn() != null ? p.getAcquirerUseYn() : "N");
                    m.put("acquirerNm", p.getAcquirerNm() != null ? p.getAcquirerNm() : "");
                    m.put("acquirerTel", p.getAcquirerTel() != null ? p.getAcquirerTel() : "");
                    m.put("acquirerEmail", p.getAcquirerEmail() != null ? p.getAcquirerEmail() : "");
                    m.put("paymentSwitcherUseYn", p.getPaymentSwitcherUseYn() != null ? p.getPaymentSwitcherUseYn() : "N");
                    m.put("paymentSwitcherNm", p.getPaymentSwitcherNm() != null ? p.getPaymentSwitcherNm() : "");
                    m.put("paymentSwitcherTel", p.getPaymentSwitcherTel() != null ? p.getPaymentSwitcherTel() : "");
                    m.put("paymentSwitcherEmail", p.getPaymentSwitcherEmail() != null ? p.getPaymentSwitcherEmail() : "");
                    PgAgencyPayFollowCapability.putFlags(m, p);
                    putAgencyCostAndFollowFields(m, p, costById.get(p.getCostPolicyId()));
                    m.put("regDt", p.getCreatedAt() != null ? p.getCreatedAt().toString().substring(0, 10) : null);
                    return m;
                })
                .toList();
        PageResult<Map<String, Object>> pr = new PageResult<>();
        pr.setList(list);
        pr.setPage(page);
        pr.setSize(size);
        pr.setTotalElements(filtered.size());
        pr.setTotalPages(Math.max(1, (int) Math.ceil((double) filtered.size() / size)));
        return ResponseEntity.ok(ApiResponse.ok(pr));
    }

    /**
     * 결제대행사 목록 (가맹점 등록·결제대행사 설정 드롭다운용).
     * 사용(Y)·미사용(N) 행을 모두 내려 {@code useYn}으로 구분한다.
     * 신규 행은 사용(Y)만 선택 가능하고, 이미 묶인 미사용 대행사는 회색으로 유지한다.
     * 본사 「운영」체크 여부는 참고용(hqOperationalYn)으로만 내려가며,
     * 가맹점이 선택·운영(가맹점 행의 operational)하는 데 필수는 아닙니다.
     */
    @GetMapping("/pgAgencyList")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> pgAgencyList() {
        ensureSingleUseAgencyOperational();
        Map<String, String> urlPayAmByPg = urlPayAmountModeMapFromHqFxJson();
        Map<Long, PgAgencyCostPolicy> costById = pgAgencyCostPolicyRepository.findAll().stream()
                .filter(p -> p.getId() != null)
                .collect(Collectors.toMap(PgAgencyCostPolicy::getId, p -> p, (a, b) -> a));
        List<Map<String, Object>> list = pgAgencyRepository.findAllByOrderByPgCdAsc().stream()
                .map(p -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("pgCd", p.getPgCd());
                    m.put("pgNm", p.getPgNm());
                    m.put("useYn", p.getUseYn() != null && "N".equalsIgnoreCase(p.getUseYn().trim()) ? "N" : "Y");
                    m.put("defaultMid", p.getMerchantMid() != null ? p.getMerchantMid() : "");
                    m.put("routeNo", RouteNoDisplayUtil.formatForDisplay(p.getRouteNo()));
                    m.put("sandboxYn", p.getSandboxYn() != null ? p.getSandboxYn() : "Y");
                    m.put("apiEndpoint", p.getApiEndpoint() != null ? p.getApiEndpoint() : "");
                    m.put("endpointNoti", p.getEndpointNoti() != null ? p.getEndpointNoti() : "");
                    m.put("endpointUrlPay", p.getEndpointUrlPay() != null ? p.getEndpointUrlPay() : "");
                    m.put("endpointUrlPayRepay", p.getEndpointUrlPayRepay() != null ? p.getEndpointUrlPayRepay() : "");
                    m.put("endpointApi", p.getEndpointApi() != null ? p.getEndpointApi() : "");
                    m.put("endpointApiSubscription", p.getEndpointApiSubscription() != null ? p.getEndpointApiSubscription() : "");
                    m.put("integNotiYn", ynPg(p.getIntegNotiYn()) ? "Y" : "N");
                    m.put("integUrlPayYn", ynPg(p.getIntegUrlPayYn()) ? "Y" : "N");
                    m.put("integUrlPayRepayYn", ynPg(p.getIntegUrlPayRepayYn()) ? "Y" : "N");
                    m.put("integWebChatbotYn", ynPg(p.getIntegWebChatbotYn()) ? "Y" : "N");
                    m.put("integApiYn", ynPg(p.getIntegApiYn()) ? "Y" : "N");
                    m.put("integApiSubscriptionYn", ynPg(p.getIntegApiSubscriptionYn()) ? "Y" : "N");
                    String integKind = resolveIntegKind(p);
                    m.put("integKind", integKind);
                    m.put("integKindLabel", integKindLabel(integKind));
                    m.put("integrationScopeLabel", integrationScopeLabel(p));
                    if (ynPg(p.getIntegUrlPayYn())) {
                        String pgKey = p.getPgCd() != null ? p.getPgCd().trim().toUpperCase(Locale.ROOT) : "";
                        String upAm = urlPayAmByPg.getOrDefault(pgKey, "STANDARD");
                        m.put("urlPayAmountMode", upAm);
                        m.put("urlPayAmountModeLabel", urlPayAmountModeListLabel(upAm));
                    } else {
                        m.put("urlPayAmountMode", "");
                        m.put("urlPayAmountModeLabel", "");
                    }
                    m.put("hqOperationalYn", isPgOperationalYes(p) ? "Y" : "N");
                    boolean hasApi = p.getApiKey() != null && !p.getApiKey().isBlank();
                    boolean hasMd5 = p.getMd5SecretKey() != null && !p.getMd5SecretKey().isBlank();
                    m.put("hasApiKey", hasApi ? "Y" : "N");
                    m.put("hasMd5Key", hasMd5 ? "Y" : "N");
                    m.put("apiKeyMasked", hasApi ? maskSecretPreview(p.getApiKey()) : "");
                    m.put("md5KeyMasked", hasMd5 ? maskSecretPreview(p.getMd5SecretKey()) : "");
                    PgAgencyPayFollowCapability.putFlags(m, p);
                    putAgencyCostAndFollowFields(m, p, costById.get(p.getCostPolicyId()));
                    return m;
                })
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    private static void putAgencyCostAndFollowFields(Map<String, Object> m, PgAgency agency,
                                                      PgAgencyCostPolicy costPolicy) {
        boolean linked = agency.getCostPolicyId() != null && costPolicy != null;
        m.put("costPolicyId", agency.getCostPolicyId() != null ? agency.getCostPolicyId() : "");
        m.put("costNm", linked && costPolicy.getCostNm() != null ? costPolicy.getCostNm() : "");
        m.put("vendorNm", linked && costPolicy.getVendorNm() != null ? costPolicy.getVendorNm() : "");
        m.put("costPgCd", linked && costPolicy.getPgCd() != null ? costPolicy.getPgCd() : "");
        m.put("costLinked", linked);
        Map<String, String> modes = new LinkedHashMap<>();
        for (com.pg.service.PayListActionService.PayFollowAction action
                : com.pg.service.PayListActionService.PayFollowAction.values()) {
            String code = PgAgencyPayFollowCapability.resolveMode(agency, costPolicy, action).code();
            modes.put(action.name(), code);
            switch (action) {
                case AUTO_VOID -> m.put("pfModeAutoVoid", code);
                case EMAIL_VOID -> m.put("pfModeEmailVoid", code);
                case MANUAL_VOID -> m.put("pfModeManualVoid", code);
                case AUTO_REFUND -> m.put("pfModeAutoRefund", code);
                case MANUAL_REFUND -> m.put("pfModeManualRefund", code);
                case FORCE_REFUND -> m.put("pfModeForceRefund", code);
            }
        }
        String sameDay = PgAgencyPayFollowCapability.resolveSameDayVisibility(agency, costPolicy).code();
        modes.put("SAME_DAY_REFUND", sameDay);
        m.put("pfModeSameDay", sameDay);
        m.put("effectivePayFollowModes", modes);
        Integer voidStart = linked ? costPolicy.getPfVoidStartMin() : agency.getPfVoidStartMin();
        Integer voidEnd = linked ? costPolicy.getPfVoidEndMin() : agency.getPfVoidEndMin();
        Integer refundDays = linked ? costPolicy.getPfRefundAfterDays() : agency.getPfRefundAfterDays();
        Integer forceDays = linked ? costPolicy.getPfForceAfterDays() : agency.getPfForceAfterDays();
        Integer refundStart = linked ? costPolicy.getPfRefundWindowStartMin() : agency.getPfRefundWindowStartMin();
        m.put("pfVoidStartMin", voidStart);
        m.put("pfVoidEndMin", voidEnd);
        m.put("pfRefundAfterDays", refundDays);
        m.put("pfForceAfterDays", forceDays);
        m.put("pfRefundWindowStartMin", refundStart);
        String followZone = linked ? costPolicy.getPfFollowRefZone() : agency.getPfFollowRefZone();
        m.put("pfFollowRefZone", followZone != null ? followZone : "");
        m.put("pfFollowGlobal", voidStart == null && voidEnd == null && refundDays == null
                && forceDays == null && refundStart == null);
    }

    /** 결제대행사 운영 지정 저장: 전체를 N 후, 요청한 코드(사용 Y인 것만)를 Y */
    @PostMapping("/pgApiMng/operational")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> pgApiMngOperationalSave(@RequestBody Map<String, Object> body) {
        try {
            @SuppressWarnings("unchecked")
            List<Object> raw = body != null ? (List<Object>) body.get("operationalPgCds") : null;
            List<String> want = new ArrayList<>();
            if (raw != null) {
                for (Object o : raw) {
                    if (o == null) continue;
                    String s = o.toString().trim().toUpperCase();
                    if (!s.isEmpty()) want.add(s);
                }
            }
            List<PgAgency> all = pgAgencyRepository.findAllByOrderByPgCdAsc();
            for (PgAgency a : all) {
                a.setOperationalYn("N");
            }
            Set<String> wantSet = new HashSet<>(want);
            for (PgAgency a : all) {
                if (!wantSet.contains(a.getPgCd())) {
                    continue;
                }
                if (a.getUseYn() != null && "Y".equalsIgnoreCase(a.getUseYn().trim())) {
                    a.setOperationalYn("Y");
                }
            }
            pgAgencyRepository.saveAll(all);
            ensureSingleUseAgencyOperational();
            Map<String, Object> data = new HashMap<>();
            data.put("message", "운영 설정이 저장되었습니다.");
            return ResponseEntity.ok(ApiResponse.ok(data));
        } catch (ClassCastException e) {
            return ResponseEntity.ok(ApiResponse.fail("operationalPgCds 형식이 올바르지 않습니다.", "VALIDATION"));
        }
    }

    @PostMapping("/pgApiMng/save")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> pgApiMngSave(@RequestBody Map<String, Object> body) {
        try {
            String pgNm = hqStr(body, "pgNm");
            String pgCdRaw = hqStr(body, "pgCd");
            if (pgNm == null || pgNm.isBlank() || pgCdRaw == null || pgCdRaw.isBlank()) {
                return ResponseEntity.ok(ApiResponse.fail("결제코드와 결제대행사는 필수입니다.", "VALIDATION"));
            }
            String pgCd = pgCdRaw.trim().toUpperCase(Locale.ROOT);
            String useYn = "N".equalsIgnoreCase(hqStr(body, "useYn")) ? "N" : "Y";

            PgAgency entity;
            Object idObj = body.get("id");
            boolean isNew = idObj == null || idObj.toString().isBlank();
            if (isNew) {
                List<String> newKinds = parseIntegKindsFromBody(body);
                String ik = hqStr(body, "integKind");
                if (newKinds.isEmpty() && (ik == null || ik.isBlank())) {
                    return ResponseEntity.ok(ApiResponse.fail("신규 PG 연동은 연동용도를 한 가지 이상 선택해야 합니다.", "VALIDATION"));
                }
            }
            if (idObj != null && !idObj.toString().isBlank()) {
                long id = Long.parseLong(idObj.toString().trim());
                entity = pgAgencyRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("결제대행사 정보를 찾을 수 없습니다."));
                entity.setPgNm(pgNm.trim());
                if (body.containsKey("apiEndpoint")) {
                    String ep = hqStr(body, "apiEndpoint");
                    entity.setApiEndpoint(ep != null && !ep.isBlank() ? ep.trim() : null);
                }
                entity.setUseYn(useYn);
                applyPgAgencyCredentialFields(entity, body, true);
                applyPgAgencyIntegrationScope(entity, body, true);
            } else {
                if (pgAgencyRepository.findByPgCd(pgCd).isPresent()) {
                    return ResponseEntity.ok(ApiResponse.fail("이미 등록된 결제코드입니다.", "DUPLICATE"));
                }
                entity = new PgAgency();
                entity.setPgCd(pgCd);
                entity.setPgNm(pgNm.trim());
                String endpointNew = hqStr(body, "apiEndpoint");
                entity.setApiEndpoint(endpointNew != null && !endpointNew.isBlank() ? endpointNew.trim() : null);
                entity.setUseYn(useYn);
                applyPgAgencyCredentialFields(entity, body, false);
                applyPgAgencyIntegrationScope(entity, body, false);
            }
            applyPgAgencyExtSettlementFields(entity, body, !isNew);
            applyPgAgencyPayFollowFields(entity, body, !isNew);
            Long costPolicyId = null;
            Object cpObj = body.get("costPolicyId");
            if (cpObj != null && !cpObj.toString().isBlank()) {
                try {
                    costPolicyId = Long.parseLong(cpObj.toString().trim());
                } catch (NumberFormatException nfe) {
                    return ResponseEntity.ok(ApiResponse.fail("대행사원가 ID가 올바르지 않습니다.", "VALIDATION"));
                }
            }
            if (costPolicyId == null || costPolicyId <= 0) {
                return ResponseEntity.ok(ApiResponse.fail("대행사원가는 필수입니다. 결제대행사 등록에서 근원원가를 먼저 만드세요.", "VALIDATION"));
            }
            if (pgAgencyCostPolicyRepository.findById(costPolicyId).isEmpty()) {
                return ResponseEntity.ok(ApiResponse.fail("선택한 대행사원가가 없습니다.", "VALIDATION"));
            }
            entity.setCostPolicyId(costPolicyId);
            if ("Y".equalsIgnoreCase(entity.getUseYn())) {
                if (!ynPg(entity.getIntegNotiYn()) && !ynPg(entity.getIntegUrlPayYn())
                        && !ynPg(entity.getIntegUrlPayRepayYn())
                        && !ynPg(entity.getIntegWebChatbotYn()) && !ynPg(entity.getIntegApiYn())
                        && !ynPg(entity.getIntegApiSubscriptionYn())) {
                    return ResponseEntity.ok(ApiResponse.fail("사용(Y)인 경우 연동 용도를 한 가지 이상 지정하세요.", "VALIDATION"));
                }
            }
            pgAgencyRepository.save(entity);
            if (ynPg(entity.getIntegUrlPayYn()) && body.containsKey("urlPayAmountMode")) {
                mergeUrlPayAmountModeIntoDisplayFxJson(entity.getPgCd(), hqStr(body, "urlPayAmountMode"));
            }
            ensureSingleUseAgencyOperational();
            Map<String, Object> data = new HashMap<>();
            data.put("message", "저장되었습니다.");
            data.put("id", entity.getId());
            data.put("pgCd", entity.getPgCd());
            data.put("costPolicyId", entity.getCostPolicyId() != null ? entity.getCostPolicyId() : "");
            data.put("acquirerUseYn", entity.getAcquirerUseYn() != null ? entity.getAcquirerUseYn() : "N");
            data.put("acquirerNm", entity.getAcquirerNm() != null ? entity.getAcquirerNm() : "");
            data.put("acquirerTel", entity.getAcquirerTel() != null ? entity.getAcquirerTel() : "");
            data.put("acquirerEmail", entity.getAcquirerEmail() != null ? entity.getAcquirerEmail() : "");
            data.put("paymentSwitcherUseYn", entity.getPaymentSwitcherUseYn() != null ? entity.getPaymentSwitcherUseYn() : "N");
            data.put("paymentSwitcherNm", entity.getPaymentSwitcherNm() != null ? entity.getPaymentSwitcherNm() : "");
            data.put("paymentSwitcherTel", entity.getPaymentSwitcherTel() != null ? entity.getPaymentSwitcherTel() : "");
            data.put("paymentSwitcherEmail", entity.getPaymentSwitcherEmail() != null ? entity.getPaymentSwitcherEmail() : "");
            boolean hasApiSaved = entity.getApiKey() != null && !entity.getApiKey().isBlank();
            boolean hasMd5Saved = entity.getMd5SecretKey() != null && !entity.getMd5SecretKey().isBlank();
            data.put("hasApiKey", hasApiSaved ? "Y" : "N");
            data.put("hasMd5Key", hasMd5Saved ? "Y" : "N");
            data.put("apiKeyMasked", hasApiSaved ? maskSecretPreview(entity.getApiKey()) : "");
            data.put("md5KeyMasked", hasMd5Saved ? maskSecretPreview(entity.getMd5SecretKey()) : "");
            return ResponseEntity.ok(ApiResponse.ok(data));
        } catch (NumberFormatException e) {
            return ResponseEntity.ok(ApiResponse.fail("ID 형식이 올바르지 않습니다.", "VALIDATION"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "VALIDATION"));
        }
    }

    /** PG사 연동 삭제 — 가맹점 결제대행사(tb_merchant_pg_binding)에서 해당 pg_cd를 쓰는 행이 있으면 거부 */
    @PostMapping("/pgApiMng/delete")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> pgApiMngDelete(@RequestBody Map<String, Object> body) {
        try {
            Object idObj = body != null ? body.get("id") : null;
            if (idObj == null || idObj.toString().isBlank()) {
                return ResponseEntity.ok(ApiResponse.fail("삭제할 결제대행사 ID가 필요합니다.", "VALIDATION"));
            }
            long id = Long.parseLong(idObj.toString().trim());
            PgAgency entity = pgAgencyRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("결제대행사 정보를 찾을 수 없습니다."));
            String pgCd = entity.getPgCd();
            if (pgCd != null && merchantPgBindingRepository.existsByPgCd(pgCd.trim())) {
                return ResponseEntity.ok(ApiResponse.fail(
                        "가맹점 등록의 결제대행사 설정에서 이 PG(" + pgCd + ")를 사용 중입니다. 먼저 해당 연동을 제거한 뒤 삭제하세요.",
                        "IN_USE"));
            }
            pgAgencyRepository.delete(entity);
            ensureSingleUseAgencyOperational();
            Map<String, Object> data = new HashMap<>();
            data.put("message", "삭제되었습니다.");
            return ResponseEntity.ok(ApiResponse.ok(data));
        } catch (NumberFormatException e) {
            return ResponseEntity.ok(ApiResponse.fail("ID 형식이 올바르지 않습니다.", "VALIDATION"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "VALIDATION"));
        }
    }

    private static String hqStr(Map<String, Object> body, String key) {
        Object v = body.get(key);
        return v == null ? null : v.toString();
    }

    /**
     * 대행사별 ICOPAY 후속조치 허용. 신규이거나 본문에 플래그가 없으면 계열 기본값.
     * 불가능한 계열 조합(예: JPAY 무효처리)은 저장 시 N으로 내린다.
     */
    private static void applyPgAgencyPayFollowFields(PgAgency entity, Map<String, Object> body, boolean isUpdate) {
        boolean anyFlag = body.containsKey("payFollowAutoVoidYn")
                || body.containsKey("payFollowEmailVoidYn")
                || body.containsKey("payFollowManualVoidYn")
                || body.containsKey("payFollowAutoRefundYn")
                || body.containsKey("payFollowManualRefundYn")
                || body.containsKey("payFollowForceRefundYn")
                || body.containsKey("payFollowSameDayRefundYn")
                || body.containsKey("pfVoidStartMin")
                || body.containsKey("pfVoidEndMin")
                || body.containsKey("pfRefundAfterDays")
                || body.containsKey("pfForceAfterDays")
                || body.containsKey("pfRefundWindowStartMin");
        if (!anyFlag) {
            if (!isUpdate) {
                PgAgencyPayFollowCapability.applyFamilyDefaults(entity);
            }
            return;
        }
        if (body.containsKey("payFollowAutoVoidYn")) {
            entity.setPayFollowAutoVoidYn(pgFollowYnFromBody(body, "payFollowAutoVoidYn"));
        }
        if (body.containsKey("payFollowEmailVoidYn")) {
            entity.setPayFollowEmailVoidYn(pgFollowYnFromBody(body, "payFollowEmailVoidYn"));
        }
        if (body.containsKey("payFollowManualVoidYn")) {
            entity.setPayFollowManualVoidYn(pgFollowYnFromBody(body, "payFollowManualVoidYn"));
        }
        if (body.containsKey("payFollowAutoRefundYn")) {
            entity.setPayFollowAutoRefundYn(pgFollowYnFromBody(body, "payFollowAutoRefundYn"));
        }
        if (body.containsKey("payFollowManualRefundYn")) {
            entity.setPayFollowManualRefundYn(pgFollowYnFromBody(body, "payFollowManualRefundYn"));
        }
        if (body.containsKey("payFollowForceRefundYn")) {
            entity.setPayFollowForceRefundYn(pgFollowYnFromBody(body, "payFollowForceRefundYn"));
        }
        if (body.containsKey("payFollowSameDayRefundYn")) {
            entity.setPayFollowSameDayRefundYn(pgFollowYnFromBody(body, "payFollowSameDayRefundYn"));
        }
        if (body.containsKey("pfVoidStartMin")) {
            entity.setPfVoidStartMin(hqParseNullableInt(body.get("pfVoidStartMin")));
        }
        if (body.containsKey("pfVoidEndMin")) {
            entity.setPfVoidEndMin(hqParseNullableInt(body.get("pfVoidEndMin")));
        }
        if (body.containsKey("pfRefundAfterDays")) {
            entity.setPfRefundAfterDays(hqParseNullableInt(body.get("pfRefundAfterDays")));
        }
        if (body.containsKey("pfForceAfterDays")) {
            entity.setPfForceAfterDays(hqParseNullableInt(body.get("pfForceAfterDays")));
        }
        if (body.containsKey("pfRefundWindowStartMin")) {
            entity.setPfRefundWindowStartMin(hqParseNullableInt(body.get("pfRefundWindowStartMin")));
        }
        if (body.containsKey("pfFollowRefZone")) {
            String zone = hqStr(body, "pfFollowRefZone");
            zone = zone == null ? "" : zone.trim();
            if (!zone.isEmpty()) {
                try {
                    java.time.ZoneId.of(zone);
                } catch (Exception ex) {
                    throw new IllegalArgumentException("후속조치 기준 국가가 올바르지 않습니다.");
                }
            }
            entity.setPfFollowRefZone(zone.isEmpty() ? null : zone);
        }
        String cd = entity.getPgCd();
        if (!PgAgencyPayFollowCapability.familyApiAllows(cd, com.pg.service.PayListActionService.PayFollowAction.AUTO_VOID)) {
            entity.setPayFollowAutoVoidYn("N");
        }
        if (!PgAgencyPayFollowCapability.familyApiAllows(cd, com.pg.service.PayListActionService.PayFollowAction.EMAIL_VOID)) {
            entity.setPayFollowEmailVoidYn("N");
        }
        if (!PgAgencyPayFollowCapability.familyApiAllows(cd, com.pg.service.PayListActionService.PayFollowAction.MANUAL_VOID)) {
            entity.setPayFollowManualVoidYn("N");
        }
        if (!PgAgencyPayFollowCapability.familyApiAllows(cd, com.pg.service.PayListActionService.PayFollowAction.MANUAL_REFUND)) {
            entity.setPayFollowManualRefundYn("N");
        }
        if (!PgAgencyPayFollowCapability.familyAllowsSameDayRefund(cd)) {
            entity.setPayFollowSameDayRefundYn("N");
        }
    }

    private static Integer hqParseNullableInt(Object v) {
        if (v == null) {
            return null;
        }
        String s = String.valueOf(v).trim();
        if (s.isEmpty() || "-".equals(s) || "null".equalsIgnoreCase(s)) {
            return null;
        }
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String pgFollowYnFromBody(Map<String, Object> body, String key) {
        return ynPg(hqStr(body, key)) ? "Y" : "N";
    }

    private static LocalTime hqParseHm(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            String t = s.trim();
            if (t.matches("\\d{1,2}:\\d{2}")) {
                return LocalTime.parse(t, DateTimeFormatter.ofPattern("H:mm"));
            }
            if (t.matches("\\d{1,2}:\\d{2}:\\d{2}")) {
                return LocalTime.parse(t, DateTimeFormatter.ofPattern("H:mm:ss"));
            }
            return LocalTime.parse(t);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * 통합정산 예정일: OFF(미사용) / T+N(영업일·결제 동일 시각) / D+N(달력+N일·일괄 시각). 수정 시 본문에 extSettleMode 가 없으면 기존 값 유지.
     */
    private static void applyPgAgencyExtSettlementFields(PgAgency entity, Map<String, Object> body, boolean isUpdate) {
        if (isUpdate && !body.containsKey("extSettleMode")) {
            return;
        }
        String mode = hqStr(body, "extSettleMode");
        if (mode == null || mode.isBlank()) {
            mode = "OFF";
        }
        mode = mode.trim().toUpperCase(Locale.ROOT);
        if (!"OFF".equals(mode) && !"T".equals(mode) && !"D".equals(mode)) {
            throw new IllegalArgumentException("통합정산 예정일: 모드는 OFF, T, D 중 하나입니다.");
        }
        Integer lag = null;
        String lagStr = hqStr(body, "extSettleLag");
        if (lagStr != null && !lagStr.isBlank()) {
            try {
                lag = Integer.parseInt(lagStr.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("통합정산 예정일 N은 정수입니다.");
            }
        }
        LocalTime batch = hqParseHm(hqStr(body, "extSettleBatchTime"));
        if ("OFF".equals(mode)) {
            entity.setExtSettleMode("OFF");
            entity.setExtSettleLag(null);
            entity.setExtSettleBatchTime(null);
            return;
        }
        if (lag == null || lag < 1 || lag > 10) {
            throw new IllegalArgumentException("T/D 모드일 때 N(1~10)이 필요합니다.");
        }
        if ("D".equals(mode) && batch == null) {
            throw new IllegalArgumentException("D 모드는 정산 일괄 시각(HH:mm)이 필요합니다.");
        }
        entity.setExtSettleMode(mode);
        entity.setExtSettleLag(lag);
        entity.setExtSettleBatchTime("D".equals(mode) ? batch : null);
    }

    /**
     * PG사 자격 필드 반영. 수정 시 apiKey·md5Key는 비어 있으면 기존 값 유지(화면에 비밀 미표시).
     */
    private static void applyPgAgencyCredentialFields(PgAgency entity, Map<String, Object> body, boolean isUpdate) {
        if (body.containsKey("mid")) {
            String mid = hqStr(body, "mid");
            entity.setMerchantMid(mid != null && !mid.isBlank() ? mid.trim() : null);
        } else if (!isUpdate) {
            entity.setMerchantMid(null);
        }
        String ak = hqStr(body, "apiKey");
        if (ak != null && !ak.isBlank()) {
            entity.setApiKey(ak.trim());
        } else if (!isUpdate) {
            entity.setApiKey(null);
        }
        String mk = hqStr(body, "md5Key");
        if (mk != null && !mk.isBlank()) {
            entity.setMd5SecretKey(mk.trim());
        } else if (!isUpdate) {
            entity.setMd5SecretKey(null);
        }
        if (body.containsKey("routeNo")) {
            Object r = body.get("routeNo");
            if (r == null || r.toString().isBlank()) {
                entity.setRouteNo(null);
            } else {
                try {
                    entity.setRouteNo(Integer.parseInt(r.toString().trim()));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Route No는 정수여야 합니다.");
                }
            }
        } else if (!isUpdate) {
            entity.setRouteNo(null);
        }
        if (body.containsKey("sandboxYn")) {
            entity.setSandboxYn("N".equalsIgnoreCase(hqStr(body, "sandboxYn")) ? "N" : "Y");
        } else if (!isUpdate) {
            entity.setSandboxYn("Y");
        }
        if (body.containsKey("credentialsExtraJson")) {
            String j = hqStr(body, "credentialsExtraJson");
            entity.setCredentialsExtraJson(j != null && !j.isBlank() ? j.trim() : null);
        } else if (!isUpdate) {
            entity.setCredentialsExtraJson(null);
        }
        applyPgAgencyReceiptContactFields(entity, body, isUpdate);
    }

    private static void applyPgAgencyReceiptContactFields(PgAgency entity, Map<String, Object> body, boolean isUpdate) {
        applyYnField(entity::setAcquirerUseYn, body, "acquirerUseYn", isUpdate, "N");
        applyOptionalTrimmedField(entity::setAcquirerNm, body, "acquirerNm", isUpdate);
        applyOptionalTrimmedField(entity::setAcquirerTel, body, "acquirerTel", isUpdate);
        applyOptionalTrimmedField(entity::setAcquirerEmail, body, "acquirerEmail", isUpdate);
        applyYnField(entity::setPaymentSwitcherUseYn, body, "paymentSwitcherUseYn", isUpdate, "N");
        applyOptionalTrimmedField(entity::setPaymentSwitcherNm, body, "paymentSwitcherNm", isUpdate);
        applyOptionalTrimmedField(entity::setPaymentSwitcherTel, body, "paymentSwitcherTel", isUpdate);
        applyOptionalTrimmedField(entity::setPaymentSwitcherEmail, body, "paymentSwitcherEmail", isUpdate);
    }

    private static void applyYnField(java.util.function.Consumer<String> setter,
                                     Map<String, Object> body,
                                     String key,
                                     boolean isUpdate,
                                     String defaultYn) {
        if (!body.containsKey(key)) {
            if (!isUpdate) {
                setter.accept(defaultYn);
            }
            return;
        }
        String v = hqStr(body, key);
        setter.accept(v != null && "Y".equalsIgnoreCase(v.trim()) ? "Y" : "N");
    }

    private static void applyOptionalTrimmedField(java.util.function.Consumer<String> setter,
                                                  Map<String, Object> body,
                                                  String key,
                                                  boolean isUpdate) {
        if (!body.containsKey(key)) {
            if (!isUpdate) {
                setter.accept(null);
            }
            return;
        }
        String v = hqStr(body, key);
        setter.accept(v != null && !v.isBlank() ? v.trim() : null);
    }

    /**
     * 연동 범위·엔드포인트.
     * <ul>
     *   <li>{@code integKinds}(배열/콤마문자열) — 복수 용도 + 용도별 엔드포인트</li>
     *   <li>{@code integKind} — 단일 용도(하위 호환) + {@code integrationEndpoint}</li>
     *   <li>없으면 레거시(개별 YN·엔드포인트 필드)</li>
     * </ul>
     */
    private static void applyPgAgencyIntegrationScope(PgAgency entity, Map<String, Object> body, boolean isUpdate) {
        List<String> kinds = parseIntegKindsFromBody(body);
        if (!kinds.isEmpty()) {
            applyMultiIntegrationKinds(entity, kinds, body);
            return;
        }
        String integKind = hqStr(body, "integKind");
        if (integKind != null && !integKind.isBlank()) {
            applySingleIntegrationKind(entity, integKind.trim().toUpperCase(Locale.ROOT), body);
            return;
        }
        if (body.containsKey("integNotiYn")) {
            entity.setIntegNotiYn("Y".equalsIgnoreCase(hqStr(body, "integNotiYn")) ? "Y" : "N");
        } else if (!isUpdate) {
            entity.setIntegNotiYn("N");
        }
        if (body.containsKey("integUrlPayYn")) {
            entity.setIntegUrlPayYn("Y".equalsIgnoreCase(hqStr(body, "integUrlPayYn")) ? "Y" : "N");
        } else if (!isUpdate) {
            entity.setIntegUrlPayYn("N");
        }
        if (body.containsKey("integUrlPayRepayYn")) {
            entity.setIntegUrlPayRepayYn("Y".equalsIgnoreCase(hqStr(body, "integUrlPayRepayYn")) ? "Y" : "N");
        } else if (!isUpdate) {
            entity.setIntegUrlPayRepayYn("N");
        }
        if (body.containsKey("integWebChatbotYn")) {
            entity.setIntegWebChatbotYn("Y".equalsIgnoreCase(hqStr(body, "integWebChatbotYn")) ? "Y" : "N");
        } else if (!isUpdate) {
            entity.setIntegWebChatbotYn("N");
        }
        if (body.containsKey("integApiYn")) {
            entity.setIntegApiYn("Y".equalsIgnoreCase(hqStr(body, "integApiYn")) ? "Y" : "N");
        } else if (!isUpdate) {
            entity.setIntegApiYn("N");
        }
        if (body.containsKey("integApiSubscriptionYn")) {
            entity.setIntegApiSubscriptionYn("Y".equalsIgnoreCase(hqStr(body, "integApiSubscriptionYn")) ? "Y" : "N");
        } else if (!isUpdate) {
            entity.setIntegApiSubscriptionYn("N");
        }
        if (body.containsKey("endpointNoti")) {
            String s = hqStr(body, "endpointNoti");
            entity.setEndpointNoti(s != null && !s.isBlank() ? s.trim() : null);
        } else if (!isUpdate) {
            entity.setEndpointNoti(null);
        }
        if (body.containsKey("endpointUrlPay")) {
            String s = hqStr(body, "endpointUrlPay");
            entity.setEndpointUrlPay(s != null && !s.isBlank() ? s.trim() : null);
        } else if (!isUpdate) {
            entity.setEndpointUrlPay(null);
        }
        if (body.containsKey("endpointUrlPayRepay")) {
            String s = hqStr(body, "endpointUrlPayRepay");
            entity.setEndpointUrlPayRepay(s != null && !s.isBlank() ? s.trim() : null);
        } else if (!isUpdate) {
            entity.setEndpointUrlPayRepay(null);
        }
        if (body.containsKey("endpointApi")) {
            String s = hqStr(body, "endpointApi");
            entity.setEndpointApi(s != null && !s.isBlank() ? s.trim() : null);
        } else if (!isUpdate) {
            entity.setEndpointApi(null);
        }
        if (body.containsKey("endpointApiSubscription")) {
            String s = hqStr(body, "endpointApiSubscription");
            entity.setEndpointApiSubscription(s != null && !s.isBlank() ? s.trim() : null);
        } else if (!isUpdate) {
            entity.setEndpointApiSubscription(null);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<String> parseIntegKindsFromBody(Map<String, Object> body) {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        Object raw = body != null ? body.get("integKinds") : null;
        if (raw instanceof Collection<?> col) {
            for (Object o : col) {
                if (o == null) {
                    continue;
                }
                String k = o.toString().trim().toUpperCase(Locale.ROOT);
                if (!k.isEmpty()) {
                    out.add(k);
                }
            }
        } else if (raw instanceof String s && !s.isBlank()) {
            for (String part : s.split("[,|/]")) {
                String k = part.trim().toUpperCase(Locale.ROOT);
                if (!k.isEmpty()) {
                    out.add(k);
                }
            }
        }
        return new ArrayList<>(out);
    }

    private static String blankToNull(String s) {
        return s != null && !s.isBlank() ? s.trim() : null;
    }

    /** 복수 용도 플래그·용도별 엔드포인트 반영(미선택 용도는 N·URL null) */
    private static void applyMultiIntegrationKinds(PgAgency entity, List<String> kinds, Map<String, Object> body) {
        Set<String> set = new LinkedHashSet<>();
        for (String k : kinds) {
            if (k == null || k.isBlank()) {
                continue;
            }
            String u = k.trim().toUpperCase(Locale.ROOT);
            if (!Set.of("NOTI", "URL_PAY", "URL_PAY_REPAY", "WEB_CHATBOT", "API", "API_SUBSCRIPTION").contains(u)) {
                throw new IllegalArgumentException("연동용도는 NOTI, URL_PAY, URL_PAY_REPAY, WEB_CHATBOT, API, API_SUBSCRIPTION 중 하나여야 합니다.");
            }
            set.add(u);
        }
        if (set.isEmpty()) {
            throw new IllegalArgumentException("연동 용도를 한 가지 이상 선택하세요.");
        }
        entity.setIntegNotiYn(set.contains("NOTI") ? "Y" : "N");
        entity.setIntegUrlPayYn(set.contains("URL_PAY") ? "Y" : "N");
        entity.setIntegUrlPayRepayYn(set.contains("URL_PAY_REPAY") ? "Y" : "N");
        entity.setIntegWebChatbotYn(set.contains("WEB_CHATBOT") ? "Y" : "N");
        entity.setIntegApiYn(set.contains("API") ? "Y" : "N");
        entity.setIntegApiSubscriptionYn(set.contains("API_SUBSCRIPTION") ? "Y" : "N");

        String fallback = blankToNull(hqStr(body, "integrationEndpoint"));
        entity.setEndpointNoti(set.contains("NOTI")
                ? blankToNull(firstNonBlank(hqStr(body, "endpointNoti"), fallback))
                : null);
        entity.setEndpointUrlPay(set.contains("URL_PAY")
                ? blankToNull(firstNonBlank(hqStr(body, "endpointUrlPay"), fallback))
                : null);
        entity.setEndpointUrlPayRepay(set.contains("URL_PAY_REPAY")
                ? blankToNull(firstNonBlank(hqStr(body, "endpointUrlPayRepay"), fallback))
                : null);
        boolean apiFamily = set.contains("API") || set.contains("WEB_CHATBOT");
        entity.setEndpointApi(apiFamily
                ? blankToNull(firstNonBlank(hqStr(body, "endpointApi"), fallback))
                : null);
        entity.setEndpointApiSubscription(set.contains("API_SUBSCRIPTION")
                ? blankToNull(firstNonBlank(hqStr(body, "endpointApiSubscription"), fallback))
                : null);
    }

    /** 용도 1개만 Y, 해당 용도 엔드포인트만 설정(다른 용도 URL·플래그 제거) */
    private static void applySingleIntegrationKind(PgAgency entity, String kind, Map<String, Object> body) {
        applyMultiIntegrationKinds(entity, List.of(kind), body);
    }

    /** 2. 기본정책 (건당/이용/실패/취소/환불/결제/정산/USDT/FX/롤링%) */
    @GetMapping("/defaultCommission")
    public ResponseEntity<ApiResponse<Map<String, Object>>> defaultCommission(
            @RequestParam(required = false) String feeChannel) {
        String ch = CommissionFeeChannel.normalize(feeChannel);
        String defaultScope = CommissionFeeChannel.defaultScope(ch);
        Map<String, Object> data = new HashMap<>();
        data.put("feeChannel", ch);
        commissionPolicyRepository.findByScope(defaultScope).ifPresent(p -> {
            putPolicyScalarsOnMap(data, p);
            putExtraFeeScalarsOnMap(data, p);
            data.put("tierCommission", tierMapForPolicy(p));
            CommissionTierJsonHelper.applyTierJsonSumsToDisplayMap(data, p);
        });
        if (!data.containsKey("payRate")) {
            data.put("perTxFee", "0.0"); data.put("usageRate", "0.0"); data.put("failFee", "0.0");
            data.put("cancelRate", "0.0"); data.put("voidFeePerTx", "0.0"); data.put("handVoidFeePerTx", "0.0"); data.put("manualVoidFeePerTx", "0.0"); data.put("handRefundFeePerTx", "0.0");
            data.put("refundRate", "0.0"); data.put("payRate", CommissionFeeChannel.isCrypto(ch) ? "0" : "2.5");
            data.put("feeSettlementPerTx", "0.0"); data.put("remittanceTransferFee", "0.0"); data.put("usdtTransferFeeUsd", "0.0"); data.put("feeUsdt", "0"); data.put("feeFx", "0");
            if (CommissionFeeChannel.isCrypto(ch)) {
                data.put("rollingPct", "0");
                data.put("rollingDays", 0);
            } else if (CommissionFeeChannel.isQr(ch)) {
                data.put("rollingPct", "10");
                data.put("rollingDays", 180);
            } else {
                data.put("rollingPct", "5");
                data.put("rollingDays", 180);
            }
            data.put("currencyCode", CommissionFeeChannel.isCrypto(ch) ? "USDT"
                    : (CommissionFeeChannel.isQr(ch) ? QrCommissionCurrency.DEFAULT : "KRW"));
            data.put("policyRemark", "");
            data.put("fee3dsRate", "0.0");
            data.put("chargebackFeePerTx", "0.0");
            data.put("chargebackPolicyId", "");
            data.put("splitPayFeePct", "0");
            data.put("splitPayFixedFeePerInst", "0.0");
            data.put("acquisitionOpsFeePct", "0");
            data.put("escrowOpsFeePct", "0");
            data.put("authFeePerTx", "0.0");
            data.put("volumeCommitmentMode", "UNUSED"); data.put("volumeCommitmentAmount", "0");
            data.put("volumePenaltyPct", "0"); data.put("volumePenaltyFixed", "0");
            data.put("volumeBillingCcy", "KRW"); data.put("volumeExemptMonths", "");
            data.put("voidSettlementMode", VoidRefundSettlementModeUtil.GENERAL);
            data.put("manualVoidSettlementMode", VoidRefundSettlementModeUtil.GENERAL);
            data.put("refundSettlementMode", VoidRefundSettlementModeUtil.GENERAL);
            data.put("forceRefundSettlementMode", VoidRefundSettlementModeUtil.GENERAL);
            putExtraFeeScalarsOnMap(data, null);
            data.put("tierCommission", Map.of("rows", Map.of(), "extras", List.of()));
        }
        Map<Long, String> chargebackNames = chargebackFeePolicyRepository.findAllByOrderByNameAsc().stream()
                .collect(Collectors.toMap(ChargebackFeePolicy::getId, ChargebackFeePolicy::getName, (a, b) -> a));
        List<Map<String, Object>> cbOpts = chargebackFeePolicyRepository.findAllByOrderByNameAsc().stream()
                .map(p -> {
                    Map<String, Object> o = new LinkedHashMap<>();
                    o.put("id", p.getId());
                    o.put("name", p.getName() != null ? p.getName() : "");
                    o.put("currencyCode", p.getCurrencyCode() != null ? p.getCurrencyCode() : "KRW");
                    return o;
                })
                .toList();
        data.put("chargebackPolicyOptions", cbOpts);
        Object cpidObj = data.get("chargebackPolicyId");
        if (cpidObj != null && !cpidObj.toString().isBlank()) {
            try {
                long cid = Long.parseLong(cpidObj.toString().trim());
                data.put("chargebackPolicyName", chargebackNames.getOrDefault(cid, ""));
            } catch (NumberFormatException e) {
                data.put("chargebackPolicyName", "");
            }
        } else {
            data.put("chargebackPolicyName", "");
        }
        List<Map<String, Object>> templates = listAllTemplatePolicies(ch)
                .stream()
                .map(p -> enrichPolicyMapWithChargebackName(policyToMap(p), p.getChargebackPolicyId(), chargebackNames))
                .toList();
        data.put("templates", templates);
        List<String> deployedScopes = templates.stream()
                .filter(m -> "Y".equalsIgnoreCase(String.valueOf(m.getOrDefault("deployYn", "N"))))
                .map(m -> String.valueOf(m.getOrDefault("scope", "")))
                .filter(s -> !s.isBlank())
                .toList();
        data.put("deployedTemplateScopes", deployedScopes);
        String deployedScope = deployedScopes.isEmpty() ? "" : deployedScopes.get(0);
        data.put("deployedTemplateScope", deployedScope);
        data.put("memo", CommissionFeeChannel.isCrypto(ch)
                ? "CRYPTO 채널: 매입·에스크로 운영수수료(%)·인증 수수료(건)를 사용합니다. USDT 송금·USDT%·3DS는 FIAT 전용입니다. 확정 입금 시 과금됩니다."
                : (CommissionFeeChannel.isQr(ch)
                ? "QR 채널: 카드와 같은 수수료 항목입니다. QR 승인에만 적용되고, 카드 승인 수수료와 따로 둡니다. 가맹이 QR 정책을 고르기 전에는 카드 정책을 그대로 사용합니다."
                : "조직별 격자: 총본사~영업점은 배분(결제율·건당)에 반영됩니다. 가맹 열은 위 6단계 합계(가맹점 적용분)로 표시·저장됩니다. 가맹점이 본사설정을 따르면 이 합계가 기준이 되고, 업체관리 수수료에서 수정 시 그 값이 우선합니다. 결제·USDT·FX는 승인금액 기준 %, 3DS는 정책통화 기준 건당 고정(건). 건당·고정액은 통화 단위(소수 첫째 자리). 차지백 구간정책·롤링은 격자 외 필드입니다."));
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    @PostMapping("/defaultCommission/save")
    @SuppressWarnings("null")
    public ResponseEntity<ApiResponse<Map<String, Object>>> defaultCommissionSave(@RequestBody Map<String, Object> body) {
        String ch = CommissionFeeChannel.normalize(hqStr(body, "feeChannel"));
        String templateScope = hqStr(body, "templateScope");
        String scope;
        if (templateScope != null && !templateScope.trim().isEmpty()) {
            scope = templateScope.trim();
        } else {
            scope = CommissionFeeChannel.defaultScope(ch);
        }
        CommissionPolicy p = commissionPolicyRepository.findByScope(scope).orElseGet(() -> {
            CommissionPolicy def = new CommissionPolicy();
            def.setScope(scope);
            def.setFeeChannel(ch);
            return def;
        });
        p.setFeeChannel(ch);
        if (scope.startsWith(TEMPLATE_SCOPE_PREFIX)) {
            String policyName = hqStr(body, "policyName");
            p.setPolicyName(policyName != null && !policyName.trim().isEmpty() ? policyName.trim() : scope.substring(TEMPLATE_SCOPE_PREFIX.length()));
            p.setDeployYn("Y".equalsIgnoreCase(hqStr(body, "deployYn")) ? "Y" : "N");
        }
        boolean fromTier = false;
        try {
            String tj = tierCommissionJsonFromBody(body);
            if (tj != null) {
                String normalized = CommissionTierJsonHelper.normalizeTierJsonMerchantSums(tj);
                p.setTierCommissionJson(normalized);
                CommissionTierJsonHelper.applyTierJsonToPolicy(p, normalized);
                fromTier = true;
            }
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.fail("조직별 수수료(tierCommission) 형식이 올바르지 않습니다.", "VALIDATION"));
        }
        if (!fromTier) {
            p.setPerTxFee(PercentDecimalHelper.parseAmountOneDecimal(body.get("perTxFee")));
            p.setUsageRate(PercentDecimalHelper.parseAmountOneDecimal(body.get("usageRate")));
            p.setFailFee(PercentDecimalHelper.parseAmountOneDecimal(body.get("failFee")));
            p.setCancelRate(PercentDecimalHelper.parseAmountOneDecimal(body.get("cancelRate")));
            p.setVoidFeePerTx(PercentDecimalHelper.parseAmountOneDecimal(body.get("voidFeePerTx")));
            p.setHandVoidFeePerTx(PercentDecimalHelper.parseAmountOneDecimal(body.get("handVoidFeePerTx")));
            p.setManualVoidFeePerTx(PercentDecimalHelper.parseAmountOneDecimal(body.get("manualVoidFeePerTx")));
            p.setHandRefundFeePerTx(PercentDecimalHelper.parseAmountOneDecimal(body.get("handRefundFeePerTx")));
            p.setRefundRate(PercentDecimalHelper.parseAmountOneDecimal(body.get("refundRate")));
            p.setPayRate(PercentDecimalHelper.parsePercentOneDecimal(body.get("payRate")));
            p.setFeeSettlementPerTx(PercentDecimalHelper.parseAmountOneDecimal(body.get("feeSettlementPerTx")));
            p.setRemittanceTransferFee(PercentDecimalHelper.parseAmountOneDecimal(body.get("remittanceTransferFee")));
            if (CommissionFeeChannel.isCrypto(ch)) {
                p.setUsdtTransferFeeUsd(BigDecimal.ZERO);
                p.setFeeUsdt(BigDecimal.ZERO);
                p.setFee3dsRate(BigDecimal.ZERO);
            } else {
                p.setUsdtTransferFeeUsd(PercentDecimalHelper.parseAmountOneDecimal(body.get("usdtTransferFeeUsd")));
                p.setFeeUsdt(PercentDecimalHelper.parsePercentOneDecimal(body.get("feeUsdt")));
                p.setFee3dsRate(PercentDecimalHelper.parseAmountOneDecimal(body.get("fee3dsRate")));
            }
            p.setFeeFx(PercentDecimalHelper.parsePercentOneDecimal(body.get("feeFx")));
            p.setChargebackFeePerTx(PercentDecimalHelper.parseAmountOneDecimal(body.get("chargebackFeePerTx")));
            p.setSplitPayFeePct(PercentDecimalHelper.parsePercentOneDecimal(body.get("splitPayFeePct")));
            p.setSplitPayFixedFeePerInst(PercentDecimalHelper.parseAmountOneDecimal(body.get("splitPayFixedFeePerInst")));
            p.setAcquisitionOpsFeePct(PercentDecimalHelper.parsePercentOneDecimal(body.get("acquisitionOpsFeePct")));
            p.setEscrowOpsFeePct(PercentDecimalHelper.parsePercentOneDecimal(body.get("escrowOpsFeePct")));
            p.setAuthFeePerTx(PercentDecimalHelper.parseAmountOneDecimal(body.get("authFeePerTx")));
            applyExtraFeesFromBody(p, body);
            p.setTierCommissionJson(CommissionTierJsonHelper.buildTierJsonFromPolicyScalars(p));
        } else {
            p.setAcquisitionOpsFeePct(PercentDecimalHelper.parsePercentOneDecimal(body.get("acquisitionOpsFeePct")));
            p.setEscrowOpsFeePct(PercentDecimalHelper.parsePercentOneDecimal(body.get("escrowOpsFeePct")));
            p.setAuthFeePerTx(PercentDecimalHelper.parseAmountOneDecimal(body.get("authFeePerTx")));
            if (CommissionFeeChannel.isCrypto(ch)) {
                p.setUsdtTransferFeeUsd(BigDecimal.ZERO);
                p.setFeeUsdt(BigDecimal.ZERO);
                p.setFee3dsRate(BigDecimal.ZERO);
            }
        }
        p.setRollingPct(PercentDecimalHelper.parsePercentOneDecimal(body.get("rollingPct")));
        Object rd = body.get("rollingDays");
        p.setRollingDays(rd != null && !rd.toString().isEmpty() ? Integer.parseInt(rd.toString()) : (CommissionFeeChannel.isCrypto(ch) ? 0 : 180));
        String cc = hqStr(body, "currencyCode");
        if (cc != null && !cc.isBlank()) {
            if (CommissionFeeChannel.isQr(ch)) {
                p.setCurrencyCode(QrCommissionCurrency.normalize(cc));
            } else {
                p.setCurrencyCode(cc.trim().toUpperCase(Locale.ROOT));
            }
        } else {
            p.setCurrencyCode(CommissionFeeChannel.isCrypto(ch) ? "USDT"
                    : (CommissionFeeChannel.isQr(ch) ? QrCommissionCurrency.DEFAULT : "KRW"));
        }
        p.setPolicyRemark(hqStr(body, "policyRemark"));
        String volumeMode = hqStr(body, "volumeCommitmentMode");
        p.setVolumeCommitmentMode("USE".equalsIgnoreCase(volumeMode) ? "USE" : "UNUSED");
        p.setVolumeCommitmentAmount(parseNonNegativeVolume(body.get("volumeCommitmentAmount")));
        p.setVolumePenaltyPct(parseNonNegativeVolume(body.get("volumePenaltyPct")));
        p.setVolumePenaltyFixed(parseNonNegativeVolume(body.get("volumePenaltyFixed")));
        String volumeCcy = hqStr(body, "volumeBillingCcy");
        p.setVolumeBillingCcy(volumeCcy != null && volumeCcy.trim().matches("[A-Za-z]{3}") ? volumeCcy.trim().toUpperCase(Locale.ROOT) : "KRW");
        try {
            p.setVolumeExemptMonths(validateVolumeExemptMonths(hqStr(body, "volumeExemptMonths")));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "VALIDATION"));
        }
        p.setChargebackPolicyId(parseOptionalPolicyLong(body.get("chargebackPolicyId")));
        if (body.containsKey("voidSettlementMode")) {
            p.setVoidSettlementMode(parseSettlementModeFromCommissionBody(body.get("voidSettlementMode")));
        }
        if (body.containsKey("manualVoidSettlementMode")) {
            p.setManualVoidSettlementMode(parseSettlementModeFromCommissionBody(body.get("manualVoidSettlementMode")));
        }
        if (body.containsKey("refundSettlementMode")) {
            p.setRefundSettlementMode(parseSettlementModeFromCommissionBody(body.get("refundSettlementMode")));
        }
        if (body.containsKey("forceRefundSettlementMode")) {
            p.setForceRefundSettlementMode(parseSettlementModeFromCommissionBody(body.get("forceRefundSettlementMode")));
        }
        commissionPolicyRepository.save(p);
        /* 배포(Y): 가맹점 등록 시 동일 통화 기준으로 선택 가능한 정책으로 취급. 여러 템플릿을 동시에 배포할 수 있으며,
           다른 템플릿을 자동 미배포로 바꾸지 않고 DEFAULT에 덮어쓰지도 않는다. */
        return ResponseEntity.ok(ApiResponse.ok(Map.of("success", true, "message", "저장되었습니다.")));
    }

    @GetMapping("/defaultCommission/templateOptions")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> defaultCommissionTemplateOptions(
            @RequestParam(required = false) String feeChannel) {
        String ch = CommissionFeeChannel.normalize(feeChannel);
        Map<Long, String> chargebackNames = chargebackFeePolicyRepository.findAllByOrderByNameAsc().stream()
                .collect(Collectors.toMap(ChargebackFeePolicy::getId, ChargebackFeePolicy::getName, (a, b) -> a));
        List<Map<String, Object>> list = listAllTemplatePolicies(ch)
                .stream()
                .map(po -> enrichPolicyMapWithChargebackName(policyToMap(po), po.getChargebackPolicyId(), chargebackNames))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    private List<CommissionPolicy> listAllTemplatePolicies() {
        return listAllTemplatePolicies(CommissionFeeChannel.FIAT);
    }

    private List<CommissionPolicy> listAllTemplatePolicies(String feeChannel) {
        String ch = CommissionFeeChannel.normalize(feeChannel);
        return commissionPolicyRepository.findAll().stream()
                .filter(p -> {
                    String scope = p.getScope() != null ? p.getScope().trim() : "";
                    if (scope.isBlank()) return false;
                    if (CommissionFeeChannel.DEFAULT_SCOPE_FIAT.equalsIgnoreCase(scope)
                            || CommissionFeeChannel.DEFAULT_SCOPE_QR.equalsIgnoreCase(scope)
                            || CommissionFeeChannel.DEFAULT_SCOPE_CRYPTO.equalsIgnoreCase(scope)) {
                        return false;
                    }
                    String pch = CommissionFeeChannel.normalize(p.getFeeChannel());
                    if (!ch.equals(pch)) {
                        /* 레거시 템플릿(fee_channel 없음·FIAT 기본)은 FIAT 탭에만 */
                        if (!(CommissionFeeChannel.FIAT.equals(ch) && CommissionFeeChannel.FIAT.equals(pch))) {
                            return false;
                        }
                    }
                    if (scope.startsWith(TEMPLATE_SCOPE_PREFIX)) return true;
                    String policyName = p.getPolicyName() != null ? p.getPolicyName().trim() : "";
                    return !policyName.isBlank() && !scope.matches("\\d{6,}")
                            && !CommissionFeeChannel.isMerchantCryptoScope(scope)
                            && !CommissionFeeChannel.isMerchantQrScope(scope);
                })
                .sorted(Comparator.comparing(CommissionPolicy::getScope, Comparator.nullsLast(String::compareTo)))
                .toList();
    }

    @PostMapping("/defaultCommission/template/add")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addDefaultCommissionTemplate(@RequestBody Map<String, Object> body) {
        String ch = CommissionFeeChannel.normalize(hqStr(body, "feeChannel"));
        String codeRaw = hqStr(body, "templateCode");
        String code = (codeRaw == null || codeRaw.isBlank()) ? null : codeRaw.trim().toUpperCase(Locale.ROOT);
        String codePrefix = CommissionFeeChannel.isCrypto(ch) ? "CRYPTO_"
                : (CommissionFeeChannel.isQr(ch) ? "QR_" : "");
        if (code == null) {
            for (char c = 'A'; c <= 'Z'; c++) {
                String s = codePrefix + c;
                if (commissionPolicyRepository.findByScope(TEMPLATE_SCOPE_PREFIX + s).isEmpty()) {
                    code = s;
                    break;
                }
            }
        } else if (CommissionFeeChannel.isCrypto(ch) && !code.startsWith("CRYPTO_")) {
            code = "CRYPTO_" + code;
        } else if (CommissionFeeChannel.isQr(ch) && !code.startsWith("QR_")) {
            code = "QR_" + code;
        }
        if (code == null || !code.matches("[A-Z0-9_\\-]{1,20}")) {
            return ResponseEntity.ok(ApiResponse.fail("정책코드는 영문 대문자/숫자(1~20자)로 입력하세요.", "VALIDATION"));
        }
        String scope = TEMPLATE_SCOPE_PREFIX + code;
        if (commissionPolicyRepository.findByScope(scope).isPresent()) {
            return ResponseEntity.ok(ApiResponse.fail("이미 존재하는 정책코드입니다.", "DUPLICATE"));
        }
        CommissionPolicy src = commissionPolicyRepository.findByScope(CommissionFeeChannel.defaultScope(ch))
                .orElseGet(CommissionPolicy::new);
        CommissionPolicy n = new CommissionPolicy();
        n.setScope(scope);
        n.setPolicyName(code);
        n.setDeployYn("N");
        n.setFeeChannel(ch);
        copyPolicyValues(src, n);
        n.setFeeChannel(ch);
        if (CommissionFeeChannel.isCrypto(ch)) {
            n.setUsdtTransferFeeUsd(BigDecimal.ZERO);
            n.setFeeUsdt(BigDecimal.ZERO);
            n.setFee3dsRate(BigDecimal.ZERO);
            if (n.getCurrencyCode() == null || n.getCurrencyCode().isBlank()
                    || Set.of("KRW", "JPY", "THB", "CNY", "VND", "GBP", "TWD", "HKD", "EUR", "USD").contains(n.getCurrencyCode())) {
                n.setCurrencyCode("USDT");
            }
        }
        commissionPolicyRepository.save(n);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("scope", scope, "policyName", code, "feeChannel", ch, "message", "정책 템플릿이 추가되었습니다.")));
    }

    @PostMapping("/defaultCommission/template/delete")
    @SuppressWarnings("null")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteDefaultCommissionTemplate(@RequestBody Map<String, Object> body) {
        String scope = hqStr(body, "scope");
        if (scope == null || scope.isBlank() || !scope.startsWith(TEMPLATE_SCOPE_PREFIX)) {
            return ResponseEntity.ok(ApiResponse.fail("삭제할 정책 scope가 올바르지 않습니다.", "VALIDATION"));
        }
        Optional<CommissionPolicy> opt = commissionPolicyRepository.findByScope(scope.trim());
        if (opt.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.fail("정책을 찾을 수 없습니다.", "NOT_FOUND"));
        }
        commissionPolicyRepository.delete(opt.get());
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "정책 템플릿이 삭제되었습니다.")));
    }

    private void putPolicyScalarsOnMap(Map<String, Object> data, CommissionPolicy p) {
        if (data == null || p == null) {
            return;
        }
        data.put("feeChannel", CommissionFeeChannel.normalize(p.getFeeChannel()));
        data.put("perTxFee", p.getPerTxFee() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getPerTxFee()) : "0.0");
        data.put("usageRate", p.getUsageRate() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getUsageRate()) : "0.0");
        data.put("failFee", p.getFailFee() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getFailFee()) : "0.0");
        data.put("cancelRate", p.getCancelRate() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getCancelRate()) : "0.0");
        data.put("voidFeePerTx", p.getVoidFeePerTx() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getVoidFeePerTx()) : "0.0");
        data.put("handVoidFeePerTx", p.getHandVoidFeePerTx() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getHandVoidFeePerTx()) : "0.0");
        data.put("manualVoidFeePerTx", p.getManualVoidFeePerTx() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getManualVoidFeePerTx()) : "0.0");
        data.put("handRefundFeePerTx", p.getHandRefundFeePerTx() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getHandRefundFeePerTx()) : "0.0");
        data.put("refundRate", p.getRefundRate() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getRefundRate()) : "0.0");
        data.put("payRate", p.getPayRate() != null ? PercentDecimalHelper.toPlainOneDecimal(p.getPayRate()) : "0");
        data.put("feeSettlementPerTx", p.getFeeSettlementPerTx() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getFeeSettlementPerTx()) : "0.0");
        data.put("remittanceTransferFee", p.getRemittanceTransferFee() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getRemittanceTransferFee()) : "0.0");
        data.put("usdtTransferFeeUsd", p.getUsdtTransferFeeUsd() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getUsdtTransferFeeUsd()) : "0.0");
        data.put("feeUsdt", p.getFeeUsdt() != null ? PercentDecimalHelper.toPlainOneDecimal(p.getFeeUsdt()) : "0");
        data.put("feeFx", p.getFeeFx() != null ? PercentDecimalHelper.toPlainOneDecimal(p.getFeeFx()) : "0");
        data.put("rollingPct", p.getRollingPct() != null ? PercentDecimalHelper.toPlainOneDecimal(p.getRollingPct()) : "0");
        data.put("rollingDays", p.getRollingDays() != null ? p.getRollingDays() : 180);
        data.put("currencyCode", p.getCurrencyCode() != null && !p.getCurrencyCode().isBlank() ? p.getCurrencyCode() : "KRW");
        data.put("policyRemark", p.getPolicyRemark() != null ? p.getPolicyRemark() : "");
        data.put("fee3dsRate", p.getFee3dsRate() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getFee3dsRate()) : "0.0");
        data.put("chargebackFeePerTx", p.getChargebackFeePerTx() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getChargebackFeePerTx()) : "0.0");
        data.put("chargebackPolicyId", p.getChargebackPolicyId() != null ? p.getChargebackPolicyId() : "");
        data.put("splitPayFeePct", p.getSplitPayFeePct() != null ? PercentDecimalHelper.toPlainOneDecimal(p.getSplitPayFeePct()) : "0");
        data.put("splitPayFixedFeePerInst", p.getSplitPayFixedFeePerInst() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getSplitPayFixedFeePerInst()) : "0.0");
        data.put("acquisitionOpsFeePct", p.getAcquisitionOpsFeePct() != null ? PercentDecimalHelper.toPlainOneDecimal(p.getAcquisitionOpsFeePct()) : "0");
        data.put("escrowOpsFeePct", p.getEscrowOpsFeePct() != null ? PercentDecimalHelper.toPlainOneDecimal(p.getEscrowOpsFeePct()) : "0");
        data.put("authFeePerTx", p.getAuthFeePerTx() != null ? PercentDecimalHelper.toPlainAmountOneDecimal(p.getAuthFeePerTx()) : "0.0");
        data.put("volumeCommitmentMode", "USE".equalsIgnoreCase(p.getVolumeCommitmentMode()) ? "USE" : "UNUSED");
        data.put("volumeCommitmentAmount", p.getVolumeCommitmentAmount() != null ? p.getVolumeCommitmentAmount().stripTrailingZeros().toPlainString() : "0");
        data.put("volumePenaltyPct", p.getVolumePenaltyPct() != null ? p.getVolumePenaltyPct().stripTrailingZeros().toPlainString() : "0");
        data.put("volumePenaltyFixed", p.getVolumePenaltyFixed() != null ? p.getVolumePenaltyFixed().stripTrailingZeros().toPlainString() : "0");
        data.put("volumeBillingCcy", p.getVolumeBillingCcy() != null ? p.getVolumeBillingCcy() : "KRW");
        data.put("volumeExemptMonths", p.getVolumeExemptMonths() != null ? p.getVolumeExemptMonths() : "");
        data.put("voidSettlementMode", policySettlementModeForApi(p.getVoidSettlementMode()));
        data.put("manualVoidSettlementMode", policySettlementModeForApi(p.getManualVoidSettlementMode()));
        data.put("refundSettlementMode", policySettlementModeForApi(p.getRefundSettlementMode()));
        data.put("forceRefundSettlementMode", policySettlementModeForApi(p.getForceRefundSettlementMode()));
    }

    private static BigDecimal parseNonNegativeVolume(Object raw) {
        try {
            return new BigDecimal(raw != null && !raw.toString().isBlank() ? raw.toString().trim() : "0")
                    .max(BigDecimal.ZERO);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("월 거래액 약정 금액·비율 형식이 올바르지 않습니다.");
        }
    }

    private static String validateVolumeExemptMonths(String raw) {
        if (raw == null || raw.isBlank()) return "";
        for (String month : raw.trim().split("[,\\s]+")) {
            if (!month.matches("\\d{4}-(0[1-9]|1[0-2])")) {
                throw new IllegalArgumentException("면제월은 YYYY-MM 형식입니다.");
            }
        }
        return raw.trim();
    }

    private Map<String, Object> policyToMap(CommissionPolicy p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("scope", p.getScope());
        m.put("policyName", p.getPolicyName() != null ? p.getPolicyName() : "");
        m.put("deployYn", p.getDeployYn() != null ? p.getDeployYn() : "N");
        putPolicyScalarsOnMap(m, p);
        putExtraFeeScalarsOnMap(m, p);
        m.put("tierCommission", tierMapForPolicy(p));
        CommissionTierJsonHelper.applyTierJsonSumsToDisplayMap(m, p);
        m.put("updatedAt", p.getUpdatedAt() != null ? p.getUpdatedAt().toString() : "");
        return m;
    }

    private static Map<String, Object> tierMapForPolicy(CommissionPolicy p) {
        String j = CommissionTierJsonHelper.hasTierJson(p.getTierCommissionJson())
                ? p.getTierCommissionJson()
                : CommissionTierJsonHelper.buildTierJsonFromPolicyScalars(p);
        if (CommissionTierJsonHelper.hasTierJson(p.getTierCommissionJson())) {
            j = CommissionTierJsonHelper.normalizeTierJsonMerchantSums(j);
        }
        return CommissionTierJsonHelper.parseTierJsonToMap(j);
    }

    private static String tierCommissionJsonFromBody(Map<String, Object> body) throws Exception {
        Object t = body.get("tierCommission");
        if (t == null) {
            return null;
        }
        if (t instanceof String s) {
            return s.isBlank() ? null : s.trim();
        }
        if (t instanceof Map<?, ?> m && !m.isEmpty()) {
            return HQ_OBJECT_MAPPER.writeValueAsString(t);
        }
        return null;
    }

    private static Map<String, Object> enrichPolicyMapWithChargebackName(Map<String, Object> m, Long chargebackPolicyId,
                                                                          Map<Long, String> names) {
        if (chargebackPolicyId != null && names != null && names.containsKey(chargebackPolicyId)) {
            m.put("chargebackPolicyName", names.get(chargebackPolicyId));
        } else {
            m.put("chargebackPolicyName", "");
        }
        return m;
    }

    private static Long parseOptionalPolicyLong(Object o) {
        if (o == null) {
            return null;
        }
        String s = o.toString().trim();
        if (s.isEmpty() || "null".equalsIgnoreCase(s)) {
            return null;
        }
        try {
            long v = Long.parseLong(s);
            return v > 0 ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void putExtraFeeScalarsOnMap(Map<String, Object> data, CommissionPolicy p) {
        for (int i = 1; i <= 4; i++) {
            String name = "";
            String mode = "";
            String val = "0";
            if (p != null) {
                switch (i) {
                    case 1 -> {
                        name = nzStr(p.getExtraFee1Name());
                        mode = nzStr(p.getExtraFee1Mode());
                        val = extraValStr(p.getExtraFee1Value(), mode);
                    }
                    case 2 -> {
                        name = nzStr(p.getExtraFee2Name());
                        mode = nzStr(p.getExtraFee2Mode());
                        val = extraValStr(p.getExtraFee2Value(), mode);
                    }
                    case 3 -> {
                        name = nzStr(p.getExtraFee3Name());
                        mode = nzStr(p.getExtraFee3Mode());
                        val = extraValStr(p.getExtraFee3Value(), mode);
                    }
                    case 4 -> {
                        name = nzStr(p.getExtraFee4Name());
                        mode = nzStr(p.getExtraFee4Mode());
                        val = extraValStr(p.getExtraFee4Value(), mode);
                    }
                    default -> {
                    }
                }
            }
            data.put("extraFee" + i + "Name", name);
            data.put("extraFee" + i + "Mode", mode);
            data.put("extraFee" + i + "Value", val);
        }
    }

    private static String nzStr(String s) {
        return s != null ? s : "";
    }

    private static String extraValStr(BigDecimal b, String mode) {
        if (b == null) {
            return "0";
        }
        if ("PCT".equalsIgnoreCase(mode)) {
            return PercentDecimalHelper.toPlainOneDecimal(b);
        }
        return b.stripTrailingZeros().toPlainString();
    }

    private void applyExtraFeesFromBody(CommissionPolicy p, Map<String, Object> body) {
        for (int i = 1; i <= 4; i++) {
            applyExtraFeeSlot(p, i, body);
        }
    }

    private void applyExtraFeeSlot(CommissionPolicy p, int slot, Map<String, Object> body) {
        String nk = "extraFee" + slot + "Name";
        String mk = "extraFee" + slot + "Mode";
        String vk = "extraFee" + slot + "Value";
        String name = hqStr(body, nk);
        String modeNorm = normalizeExtraMode(hqStr(body, mk));
        BigDecimal val = "PCT".equals(modeNorm)
                ? PercentDecimalHelper.parsePercentOneDecimal(body.get(vk))
                : toBigDecimal(body.get(vk));
        if (name == null || name.isBlank() || modeNorm == null) {
            clearExtraFeeSlot(p, slot);
            return;
        }
        String trimmed = name.trim();
        if (trimmed.length() > 64) {
            trimmed = trimmed.substring(0, 64);
        }
        setExtraFeeSlot(p, slot, trimmed, modeNorm, val);
    }

    private static String normalizeExtraMode(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String u = raw.trim().toUpperCase(Locale.ROOT);
        if ("PCT".equals(u) || "%".equals(u)) {
            return "PCT";
        }
        if ("FIX".equals(u) || "고정".equals(u)) {
            return "FIX";
        }
        return null;
    }

    private static void clearExtraFeeSlot(CommissionPolicy p, int slot) {
        switch (slot) {
            case 1 -> {
                p.setExtraFee1Name(null);
                p.setExtraFee1Mode(null);
                p.setExtraFee1Value(null);
            }
            case 2 -> {
                p.setExtraFee2Name(null);
                p.setExtraFee2Mode(null);
                p.setExtraFee2Value(null);
            }
            case 3 -> {
                p.setExtraFee3Name(null);
                p.setExtraFee3Mode(null);
                p.setExtraFee3Value(null);
            }
            case 4 -> {
                p.setExtraFee4Name(null);
                p.setExtraFee4Mode(null);
                p.setExtraFee4Value(null);
            }
            default -> {
            }
        }
    }

    private static void setExtraFeeSlot(CommissionPolicy p, int slot, String name, String mode, BigDecimal val) {
        switch (slot) {
            case 1 -> {
                p.setExtraFee1Name(name);
                p.setExtraFee1Mode(mode);
                p.setExtraFee1Value(val);
            }
            case 2 -> {
                p.setExtraFee2Name(name);
                p.setExtraFee2Mode(mode);
                p.setExtraFee2Value(val);
            }
            case 3 -> {
                p.setExtraFee3Name(name);
                p.setExtraFee3Mode(mode);
                p.setExtraFee3Value(val);
            }
            case 4 -> {
                p.setExtraFee4Name(name);
                p.setExtraFee4Mode(mode);
                p.setExtraFee4Value(val);
            }
            default -> {
            }
        }
    }

    private static String policySettlementModeForApi(String v) {
        if (v == null || v.isBlank()) {
            return VoidRefundSettlementModeUtil.GENERAL;
        }
        return VoidRefundSettlementModeUtil.normalize(v.trim());
    }

    private static String parseSettlementModeFromCommissionBody(Object o) {
        if (o == null) {
            return null;
        }
        String s = o.toString().trim();
        if (s.isEmpty() || "FOLLOW".equalsIgnoreCase(s)) {
            return null;
        }
        return VoidRefundSettlementModeUtil.normalize(s);
    }

    private static void copyPolicyValues(CommissionPolicy src, CommissionPolicy dst) {
        dst.setPerTxFee(src.getPerTxFee());
        dst.setUsageRate(src.getUsageRate());
        dst.setFailFee(src.getFailFee());
        dst.setCancelRate(src.getCancelRate());
        dst.setVoidFeePerTx(src.getVoidFeePerTx());
        dst.setManualVoidFeePerTx(src.getManualVoidFeePerTx());
        dst.setRefundRate(src.getRefundRate());
        dst.setPayRate(src.getPayRate());
        dst.setFeeSettlementPerTx(src.getFeeSettlementPerTx());
        dst.setRemittanceTransferFee(src.getRemittanceTransferFee());
        dst.setUsdtTransferFeeUsd(src.getUsdtTransferFeeUsd());
        dst.setFeeUsdt(src.getFeeUsdt());
        dst.setFeeFx(src.getFeeFx());
        dst.setRollingPct(src.getRollingPct());
        dst.setRollingDays(src.getRollingDays());
        dst.setCurrencyCode(src.getCurrencyCode());
        dst.setPolicyRemark(src.getPolicyRemark());
        dst.setFee3dsRate(src.getFee3dsRate());
        dst.setChargebackFeePerTx(src.getChargebackFeePerTx());
        dst.setChargebackPolicyId(src.getChargebackPolicyId());
        dst.setVoidSettlementMode(src.getVoidSettlementMode());
        dst.setManualVoidSettlementMode(src.getManualVoidSettlementMode());
        dst.setRefundSettlementMode(src.getRefundSettlementMode());
        dst.setForceRefundSettlementMode(src.getForceRefundSettlementMode());
        dst.setExtraFee1Name(src.getExtraFee1Name());
        dst.setExtraFee1Mode(src.getExtraFee1Mode());
        dst.setExtraFee1Value(src.getExtraFee1Value());
        dst.setExtraFee2Name(src.getExtraFee2Name());
        dst.setExtraFee2Mode(src.getExtraFee2Mode());
        dst.setExtraFee2Value(src.getExtraFee2Value());
        dst.setExtraFee3Name(src.getExtraFee3Name());
        dst.setExtraFee3Mode(src.getExtraFee3Mode());
        dst.setExtraFee3Value(src.getExtraFee3Value());
        dst.setExtraFee4Name(src.getExtraFee4Name());
        dst.setExtraFee4Mode(src.getExtraFee4Mode());
        dst.setExtraFee4Value(src.getExtraFee4Value());
        dst.setTierCommissionJson(src.getTierCommissionJson());
        dst.setFeeChannel(src.getFeeChannel());
        dst.setAcquisitionOpsFeePct(src.getAcquisitionOpsFeePct());
        dst.setEscrowOpsFeePct(src.getEscrowOpsFeePct());
        dst.setAuthFeePerTx(src.getAuthFeePerTx());
        if (src.getSplitPayFeePct() != null) {
            dst.setSplitPayFeePct(src.getSplitPayFeePct());
        }
        if (src.getSplitPayFixedFeePerInst() != null) {
            dst.setSplitPayFixedFeePerInst(src.getSplitPayFixedFeePerInst());
        }
    }

    private static BigDecimal toBigDecimal(Object o) {
        if (o == null || o.toString().isEmpty()) return BigDecimal.ZERO;
        try {
            return new BigDecimal(o.toString().trim());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    /** 차지백(정산 후 환불·강제환불) 월간 건수 구간 정책 — 수수료 정책에서 선택해 연결 */
    @GetMapping("/chargebackPolicy/list")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> chargebackPolicyList() {
        List<Map<String, Object>> list = chargebackFeePolicyRepository.findAllByOrderByNameAsc().stream()
                .map(p -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", p.getId());
                    m.put("name", p.getName() != null ? p.getName() : "");
                    m.put("currencyCode", p.getCurrencyCode() != null ? p.getCurrencyCode() : "KRW");
                    m.put("remark", p.getRemark() != null ? p.getRemark() : "");
                    m.put("updatedAt", p.getUpdatedAt() != null ? p.getUpdatedAt().toString() : "");
                    return m;
                })
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/chargebackPolicy/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> chargebackPolicyDetail(@PathVariable("id") long id) {
        return chargebackFeePolicyRepository.findByIdWithTiers(id)
                .map(p -> ResponseEntity.ok(ApiResponse.ok(chargebackPolicyToDetailMap(p))))
                .orElseGet(() -> ResponseEntity.ok(ApiResponse.fail("차지백 정책을 찾을 수 없습니다.", "NOT_FOUND")));
    }

    @PostMapping("/chargebackPolicy/save")
    public ResponseEntity<ApiResponse<Map<String, Object>>> chargebackPolicySave(@RequestBody Map<String, Object> body) {
        try {
            ChargebackFeePolicy policy;
            Object idObj = body.get("id");
            if (idObj != null && !idObj.toString().isBlank()) {
                long pid = Long.parseLong(idObj.toString().trim());
                policy = chargebackFeePolicyRepository.findByIdWithTiers(pid)
                        .orElseThrow(() -> new IllegalArgumentException("차지백 정책을 찾을 수 없습니다."));
            } else {
                policy = new ChargebackFeePolicy();
            }
            String name = hqStr(body, "name");
            if (name == null || name.isBlank()) {
                return ResponseEntity.ok(ApiResponse.fail("이름은 필수입니다.", "VALIDATION"));
            }
            policy.setName(name.trim());
            policy.setRemark(hqStr(body, "remark"));
            String cur = hqStr(body, "currencyCode");
            if (cur == null || cur.isBlank()) {
                policy.setCurrencyCode("KRW");
            } else {
                policy.setCurrencyCode(cur.trim().toUpperCase(Locale.ROOT));
            }
            policy.getTiers().clear();
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> tierRows = (List<Map<String, Object>>) body.get("tiers");
            if (tierRows != null) {
                int idx = 0;
                for (Map<String, Object> row : tierRows) {
                    if (row == null) {
                        continue;
                    }
                    ChargebackFeeTier t = new ChargebackFeeTier();
                    t.setPolicy(policy);
                    t.setSortOrder(parseTierInt(row.get("sortOrder"), idx));
                    t.setCountMin(Math.max(0, parseTierInt(row.get("countMin"), 0)));
                    t.setCountMax(parseTierNullableInt(row.get("countMax")));
                    t.setFeePerCase(toBigDecimal(row.get("feePerCase")));
                    policy.getTiers().add(t);
                    idx++;
                }
            }
            chargebackFeePolicyRepository.save(policy);
            return ResponseEntity.ok(ApiResponse.ok(Map.of("id", policy.getId(), "message", "저장되었습니다.")));
        } catch (NumberFormatException e) {
            return ResponseEntity.ok(ApiResponse.fail("ID 형식이 올바르지 않습니다.", "VALIDATION"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "VALIDATION"));
        }
    }

    @PostMapping("/chargebackPolicy/delete")
    public ResponseEntity<ApiResponse<Map<String, Object>>> chargebackPolicyDelete(@RequestBody Map<String, Object> body) {
        Object idObj = body.get("id");
        if (idObj == null || idObj.toString().isBlank()) {
            return ResponseEntity.ok(ApiResponse.fail("삭제할 ID가 없습니다.", "VALIDATION"));
        }
        try {
            long id = Long.parseLong(idObj.toString().trim());
            if (commissionPolicyRepository.countByChargebackPolicyId(id) > 0) {
                return ResponseEntity.ok(ApiResponse.fail("이 차지백 정책을 사용 중인 수수료 템플릿이 있어 삭제할 수 없습니다.", "IN_USE"));
            }
            chargebackFeePolicyRepository.deleteById(id);
            return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "삭제되었습니다.")));
        } catch (NumberFormatException e) {
            return ResponseEntity.ok(ApiResponse.fail("ID 형식이 올바르지 않습니다.", "VALIDATION"));
        }
    }

    private Map<String, Object> chargebackPolicyToDetailMap(ChargebackFeePolicy p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("name", p.getName() != null ? p.getName() : "");
        m.put("currencyCode", p.getCurrencyCode() != null ? p.getCurrencyCode() : "KRW");
        m.put("remark", p.getRemark() != null ? p.getRemark() : "");
        List<Map<String, Object>> tiers = new ArrayList<>();
        for (ChargebackFeeTier t : p.getTiers()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", t.getId());
            row.put("sortOrder", t.getSortOrder());
            row.put("countMin", t.getCountMin());
            row.put("countMax", t.getCountMax());
            row.put("feePerCase", t.getFeePerCase() != null ? t.getFeePerCase().toPlainString() : "0");
            tiers.add(row);
        }
        m.put("tiers", tiers);
        return m;
    }

    private static int parseTierInt(Object o, int defaultVal) {
        if (o == null || o.toString().isBlank()) {
            return defaultVal;
        }
        try {
            return Integer.parseInt(o.toString().trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private static Integer parseTierNullableInt(Object o) {
        if (o == null || o.toString().isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(o.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * URL결제설정 — 표시통화 마진·BOT 환율 미리보기(실결제·설정 저장 없음).
     */
    @PostMapping("/urlPayDisplayFx/simulate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> urlPayDisplayFxSimulate(
            @RequestBody(required = false) Map<String, Object> body) {
        try {
            if (body == null) {
                body = Map.of();
            }
            BigDecimal amount = toBd(body.get("displayAmount"));
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.ok(ApiResponse.fail("표시 금액을 입력하세요.", "DISPLAY_AMOUNT_REQUIRED"));
            }
            String settle = body.get("settlementCurrency") != null
                    ? body.get("settlementCurrency").toString().trim() : "THB";
            String botAsOf = body.get("botRateAsOf") != null
                    ? body.get("botRateAsOf").toString().trim() : "";
            Map<String, BigDecimal> margins = new LinkedHashMap<>();
            Object rawM = body.get("marginByCurrency");
            if (rawM instanceof Map<?, ?> mm) {
                for (Map.Entry<?, ?> e : mm.entrySet()) {
                    if (e.getKey() == null) {
                        continue;
                    }
                    BigDecimal mv = toBd(e.getValue());
                    if (mv != null) {
                        margins.put(e.getKey().toString().trim().toUpperCase(Locale.ROOT), mv);
                    }
                }
            }
            UrlPayDisplayFxService.MarginSimResult sim =
                    urlPayDisplayFxService.simulateMargins(settle, amount, botAsOf, margins);
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("simulationOnly", true);
            out.put("botRateAsOf", sim.botRateAsOf());
            out.put("botPeriod", sim.botPeriod());
            out.put("settlementCurrency", sim.settlementCurrency());
            out.put("displayAmount", sim.displayAmount());
            out.put("note", sim.note());
            List<Map<String, Object>> rows = new ArrayList<>();
            for (UrlPayDisplayFxService.MarginSimRow r : sim.rows()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("displayCurrency", r.displayCurrency());
                row.put("displayAmount", r.displayAmount());
                row.put("marginRate", r.marginRate());
                row.put("settlementPerUnit", r.settlementPerUnit());
                row.put("settlementAmount", r.settlementAmount());
                row.put("settlementCurrency", r.settlementCurrency());
                row.put("ok", r.ok());
                row.put("message", r.message());
                rows.add(row);
            }
            out.put("rows", rows);
            return ResponseEntity.ok(ApiResponse.ok(out));
        } catch (IllegalArgumentException e) {
            String code = e.getMessage() != null ? e.getMessage() : "SIMULATE_FAILED";
            String msg = switch (code) {
                case "DISPLAY_AMOUNT_REQUIRED" -> "표시 금액을 입력하세요.";
                case "SETTLEMENT_CURRENCY_INVALID" -> "실결제 통화가 올바르지 않습니다.";
                case "BOT_RATE_UNAVAILABLE" -> "BOT 환율을 조회하지 못했습니다. API 키·기준일을 확인하세요.";
                default -> "시뮬레이션에 실패했습니다.";
            };
            return ResponseEntity.ok(ApiResponse.fail(msg, code));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.fail(
                    e.getMessage() != null ? e.getMessage() : "시뮬레이션에 실패했습니다.",
                    "SIMULATE_FAILED"));
        }
    }

    private static BigDecimal toBd(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof BigDecimal bd) {
            return bd;
        }
        if (o instanceof Number n) {
            return BigDecimal.valueOf(n.doubleValue());
        }
        String s = o.toString().trim().replace(",", "");
        if (s.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** 3. API 구성 세팅 - 여러 PG사 연동 후 우리 가맹점 발부 API 세팅 + ChillPay(칠리페이) 연동 */
    @GetMapping("/apiConfig")
    public ResponseEntity<ApiResponse<Map<String, Object>>> apiConfig() {
        Map<String, Object> data = new HashMap<>();
        data.put("baseUrl", "");
        data.put("authType", "API_KEY");
        data.put("timeoutSec", 30);
        data.put("memo", "가맹점에게 발급하는 결제/취소/조회 API 기본 구성.");
        data.put("chillpayMerchantCode", "M035594");
        data.put("chillpayApiKey", "");
        data.put("chillpayMd5Key", "");
        data.put("chillpayRouteNo", 4);
        data.put("chillpaySandbox", "Y");
        data.put("recallIncludeFeeYn", "N");
        data.put("settlementVatApplyYn", "Y");
        data.put("sandboxRetainDays", 3);
        data.put("apiBrokerDefaultFlowType", "INLINE");
        data.put("urlPayDefaultFlowType", "REDIRECT");
        data.put("urlPayPathTemplate", "/pay/{compCode}");
        data.put("apiBrokerInlineEnabledYn", "Y");
        data.put("apiBrokerRedirectEnabledYn", "Y");
        data.put("apiWordpressPluginEnabledYn", "Y");
        data.put("urlPayInlineEnabledYn", "Y");
        data.put("urlPayRedirectEnabledYn", "Y");
        data.put("apiPaymentAmountLockYn", "Y");
        data.put("dynamicCheckoutFormYn", "Y");
        data.put("mobileCheckoutModeDefault", "EMBED");
        data.put("urlPayInputModeDefault", "GENERAL");
        data.put("urlPayCardExpiryModeDefault", "DROPDOWN");
        data.put("cardAuthModeDefault", "THREE_DS");
        data.put("urlPayCompanyNameShowDefaultYn", "Y");
        data.put("urlPayLangMenuUseDefaultYn", "Y");
        data.put("checkoutContactRememberDefaultYn", "Y");
        data.put("webPaymentHeaderLogoModeDefault", "DEFAULT");
        data.put("webPaymentHeaderSubtitleModeDefault", "DEFAULT");
        data.put("webPayQrTitleModeDefault", "ACTIVE");
        data.put("webPayQrTitleTextDefault", "");
        data.put("webPayQrFooterModeDefault", "ACTIVE");
        data.put("webPayQrFooterTextDefault", "Provided by ICOPAY");
        data.put("urlPayCheckoutMoveModeDefault", "DISABLED");
        data.put("urlPayCheckoutMoveMessageDefault", com.pg.urlpay.UrlPayCheckoutMoveService.DEFAULT_MESSAGE_KO);
        data.put("redirectCheckoutLeadModeDefault", "ACTIVE");
        data.put("redirectCheckoutLeadTextDefault", com.pg.urlpay.RedirectCheckoutCopyModeUtil.DEFAULT_LEAD_KO);
        data.put("redirectCheckoutHintModeDefault", "ACTIVE");
        data.put("redirectCheckoutHintTextDefault", com.pg.urlpay.RedirectCheckoutCopyModeUtil.DEFAULT_HINT_KO);
        data.put("simplePayCheckoutLeadModeDefault", "ACTIVE");
        data.put("simplePayCheckoutLeadTextDefault", com.pg.urlpay.SimplePayCheckoutCopyModeUtil.DEFAULT_LEAD_KO);
        data.put("simplePayCheckoutHintModeDefault", "ACTIVE");
        data.put("simplePayCheckoutHintTextDefault", com.pg.urlpay.SimplePayCheckoutCopyModeUtil.DEFAULT_HINT_KO);
        data.put("simplePayCheckoutAutoModeDefault", "ACTIVE");
        data.put("simplePayCheckoutAutoTextDefault", com.pg.urlpay.SimplePayCheckoutCopyModeUtil.DEFAULT_AUTO_KO);
        data.put("urlPayShippingAddressUseDefaultYn", "N");
        data.put("urlPayBuyerEmailUseDefaultYn", "Y");
        data.put("urlPayBuyerCountryUseDefaultYn", "Y");
        data.put("urlPayBuyerPhoneUseDefaultYn", "Y");
        data.put("urlPayBuyerNameUseDefaultYn", "Y");
        data.put("apiBuyerNameUseDefaultYn", "Y");
        data.put("urlPayOrderNoShowDefaultYn", "N");
        data.put("urlPayProductNameUseDefaultYn", "Y");
        data.put("urlPayDefaultProductName", "");
        data.put("urlPayDefaultProductCode", "");
        data.put("urlPayDefaultProductAmount", "");
        data.put("urlPayDefaultProductDesc", "");
        data.put("apiUrlPayInputModeDefault", "TYPE_BA");
        data.put("urlPayRepayEnabledYn", "N");
        data.put("urlPayRepayPathTemplate", "/pay-repay/{compCode}");
        data.put("splitPayContractCancelDefaultYn", "N");
        data.put("splitPayContractCancelOrgOpYn", "N");
        data.put("jpaySubscriptionEnabledYn", "N");
        data.put("jpaySubscriptionInlineEnabledYn", "N");
        data.put("jpaySubscriptionPathTemplate", "/jpay-subscribe/{compCode}");
        data.put("jpaySubscriptionConfigJson", "{\"attempts\":\"3\",\"interval_time\":3600,\"total_count\":12}");
        data.put("multiPgRoutingEnabledYn", "Y");
        data.put("multiPgRoutingMode", "BRAND_AND_CURRENCY");
        data.put("eximbayMethodsVisible", com.pg.service.EximbayPaymentMethodCatalog.DEFAULT_VISIBLE_CSV);
        data.put("tazapayMethodsVisible", com.pg.service.TazapayPaymentMethodCatalog.DEFAULT_VISIBLE_CSV);
        data.put("urlPayFormMode", "FULL");
        data.put("jpayCheckoutFieldMode", "FULL");
        data.put("jpayPhoneDialCodeYn", "N");
        data.put("urlPayTabTitleJson", "{}");
        data.put("urlPayFaviconUrl", "");
        data.put("paymentProviderRegistryJson", "{\n  \"version\": 1,\n  \"vendors\": [\n    {\n      \"vendorCode\": \"CHILLPAY\",\n      \"vendorName\": \"칠리페이\",\n      \"integrationTypes\": [\"API_BROKER\", \"URL_PAY\"],\n      \"flowTypes\": [\"INLINE\", \"REDIRECT\"],\n      \"activeYn\": \"Y\"\n    }\n  ]\n}");
        data.put("payCurrencyScaleRulesJson", "{\"rules\":[]}");
        data.put("urlPayCardCopyConfigJson", "{\"entries\":[]}");
        data.put("urlPayDisplayFxJson", "{\"enabled\":false,\"refreshSeconds\":600,\"quoteTtlSeconds\":600,\"botRateAsOf\":\"PREVIOUS_DAY_CLOSE\",\"marginByCurrency\":{\"JPY\":0,\"USD\":0,\"KRW\":0,\"THB\":0,\"SGD\":0,\"HKD\":0,\"CNY\":0},\"pgSettings\":{}}");
        data.put("botThailandApiKey", "");
        data.put("botThailandBaseUrl", "");
        data.put("botThailandDailyAvgPath", "");
        data.put("botThailandApiKeyHeader", "");
        data.put("bokEcosApiKey", "");
        hqApiConfigRepository.findAll().stream().findFirst().ifPresent(c -> {
            if (c.getBaseUrl() != null) data.put("baseUrl", c.getBaseUrl());
            if (c.getAuthType() != null) data.put("authType", c.getAuthType());
            if (c.getTimeoutSec() != null) data.put("timeoutSec", c.getTimeoutSec());
            if (c.getMemo() != null) data.put("memo", c.getMemo());
            if (c.getChillpayMerchantCode() != null) data.put("chillpayMerchantCode", c.getChillpayMerchantCode());
            if (c.getChillpayApiKey() != null) data.put("chillpayApiKey", c.getChillpayApiKey());
            if (c.getChillpayMd5Key() != null) data.put("chillpayMd5Key", c.getChillpayMd5Key());
            if (c.getChillpayRouteNo() != null) data.put("chillpayRouteNo", c.getChillpayRouteNo());
            if (c.getChillpaySandbox() != null) data.put("chillpaySandbox", c.getChillpaySandbox());
            if (c.getRecallIncludeFeeYn() != null) data.put("recallIncludeFeeYn", c.getRecallIncludeFeeYn());
            if (c.getSettlementVatApplyYn() != null) data.put("settlementVatApplyYn", c.getSettlementVatApplyYn());
            data.put("sandboxRetainDays", c.getSandboxRetainDays());
            if (c.getApiBrokerDefaultFlowType() != null) data.put("apiBrokerDefaultFlowType", c.getApiBrokerDefaultFlowType());
            if (c.getUrlPayDefaultFlowType() != null) data.put("urlPayDefaultFlowType", c.getUrlPayDefaultFlowType());
            if (c.getUrlPayPathTemplate() != null) data.put("urlPayPathTemplate", c.getUrlPayPathTemplate());
            if (c.getApiBrokerInlineEnabledYn() != null) data.put("apiBrokerInlineEnabledYn", c.getApiBrokerInlineEnabledYn());
            if (c.getApiBrokerRedirectEnabledYn() != null) data.put("apiBrokerRedirectEnabledYn", c.getApiBrokerRedirectEnabledYn());
            data.put("apiBrokerSimpleQrEnabledYn",
                    c.getApiBrokerSimpleQrEnabledYn() != null ? c.getApiBrokerSimpleQrEnabledYn() : "Y");
            data.put("pgBuyerEmailAttestYn",
                    c.getPgBuyerEmailAttestYn() != null ? c.getPgBuyerEmailAttestYn() : "Y");
            data.put("merchantOutboundWebhookSignYn",
                    c.getMerchantOutboundWebhookSignYn() != null ? c.getMerchantOutboundWebhookSignYn() : "N");
            data.put("simplePayLogoModeDefault",
                    c.getSimplePayLogoModeDefault() != null ? c.getSimplePayLogoModeDefault() : "HTML");
            data.put("simplePayLogoUrlDefault",
                    c.getSimplePayLogoUrlDefault() != null ? c.getSimplePayLogoUrlDefault() : "");
            data.put("simplePayHtmlTitleDefault",
                    c.getSimplePayHtmlTitleDefault() != null ? c.getSimplePayHtmlTitleDefault() : "");
            data.put("simplePayBrandSubModeDefault",
                    c.getSimplePayBrandSubModeDefault() != null ? c.getSimplePayBrandSubModeDefault() : "ACTIVE");
            data.put("simplePayBrandSubTextDefault",
                    c.getSimplePayBrandSubTextDefault() != null ? c.getSimplePayBrandSubTextDefault() : "");
            if (c.getApiWordpressPluginEnabledYn() != null) data.put("apiWordpressPluginEnabledYn", c.getApiWordpressPluginEnabledYn());
            if (c.getUrlPayInlineEnabledYn() != null) data.put("urlPayInlineEnabledYn", c.getUrlPayInlineEnabledYn());
            if (c.getUrlPayRedirectEnabledYn() != null) data.put("urlPayRedirectEnabledYn", c.getUrlPayRedirectEnabledYn());
            if (c.getApiPaymentAmountLockYn() != null) data.put("apiPaymentAmountLockYn", c.getApiPaymentAmountLockYn());
            if (c.getDynamicCheckoutFormYn() != null) {
                data.put("dynamicCheckoutFormYn",
                        "N".equalsIgnoreCase(c.getDynamicCheckoutFormYn().trim()) ? "N" : "Y");
            }
            if (c.getMobileCheckoutModeDefault() != null) {
                data.put("mobileCheckoutModeDefault",
                        com.pg.urlpay.MobileCheckoutModeUtil.normalize(c.getMobileCheckoutModeDefault()));
            }
            if (c.getUrlPayInputModeDefault() != null) {
                data.put("urlPayInputModeDefault",
                        com.pg.urlpay.UrlPayInputModeUtil.normalize(c.getUrlPayInputModeDefault()));
            }
            if (c.getUrlPayCardExpiryModeDefault() != null) {
                data.put("urlPayCardExpiryModeDefault",
                        com.pg.urlpay.UrlPayCardExpiryModeUtil.normalize(c.getUrlPayCardExpiryModeDefault()));
            }
            if (c.getCardAuthModeDefault() != null) {
                data.put("cardAuthModeDefault",
                        com.pg.urlpay.CardAuthModeUtil.normalize(c.getCardAuthModeDefault()));
            }
            if (c.getUrlPayCompanyNameShowDefaultYn() != null) {
                data.put("urlPayCompanyNameShowDefaultYn",
                        com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getUrlPayCompanyNameShowDefaultYn(), "Y"));
            }
            if (c.getUrlPayLangMenuUseDefaultYn() != null) {
                data.put("urlPayLangMenuUseDefaultYn",
                        com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getUrlPayLangMenuUseDefaultYn(), "Y"));
            }
            if (c.getCheckoutContactRememberDefaultYn() != null) {
                data.put("checkoutContactRememberDefaultYn",
                        com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getCheckoutContactRememberDefaultYn(), "Y"));
            }
            if (c.getWebPaymentHeaderLogoModeDefault() != null) {
                data.put("webPaymentHeaderLogoModeDefault",
                        com.pg.urlpay.WebPaymentHeaderLogoModeUtil.normalize(c.getWebPaymentHeaderLogoModeDefault()));
            }
            if (c.getWebPaymentHeaderSubtitleModeDefault() != null) {
                data.put("webPaymentHeaderSubtitleModeDefault",
                        com.pg.urlpay.CheckoutHeaderSubtitleModeUtil.normalize(c.getWebPaymentHeaderSubtitleModeDefault()));
            }
            data.put("webPayQrTitleModeDefault",
                    com.pg.urlpay.WebPayQrBrandLabelModeUtil.normalizeHq(c.getWebPayQrTitleModeDefault()));
            data.put("webPayQrTitleTextDefault",
                    c.getWebPayQrTitleTextDefault() != null ? c.getWebPayQrTitleTextDefault() : "");
            data.put("webPayQrFooterModeDefault",
                    com.pg.urlpay.WebPayQrBrandLabelModeUtil.normalizeHq(c.getWebPayQrFooterModeDefault()));
            data.put("webPayQrFooterTextDefault",
                    c.getWebPayQrFooterTextDefault() != null && !c.getWebPayQrFooterTextDefault().isBlank()
                            ? c.getWebPayQrFooterTextDefault()
                            : com.pg.urlpay.WebPayQrBrandLabelModeUtil.DEFAULT_FOOTER);
            data.put("unifiedPaymentHeaderSubtitleModeDefault",
                    c.getUnifiedPaymentHeaderSubtitleModeDefault() != null
                            ? c.getUnifiedPaymentHeaderSubtitleModeDefault() : "ACTIVE");
            data.put("unifiedPaymentHeaderSubtitleTextDefault",
                    c.getUnifiedPaymentHeaderSubtitleTextDefault() != null
                            && !c.getUnifiedPaymentHeaderSubtitleTextDefault().isBlank()
                            ? c.getUnifiedPaymentHeaderSubtitleTextDefault()
                            : com.pg.urlpay.UnifiedPaymentCopyDefaults.HEADER_KO);
            data.put("cryptoPaymentHeaderLogoModeDefault",
                    c.getCryptoPaymentHeaderLogoModeDefault() != null
                            ? c.getCryptoPaymentHeaderLogoModeDefault() : "FOLLOW_WEB");
            data.put("cryptoPaymentHeaderSubtitleModeDefault",
                    c.getCryptoPaymentHeaderSubtitleModeDefault() != null
                            ? c.getCryptoPaymentHeaderSubtitleModeDefault() : "ACTIVE");
            data.put("cryptoPaymentHeaderSubtitleTextDefault",
                    c.getCryptoPaymentHeaderSubtitleTextDefault() != null
                            && !c.getCryptoPaymentHeaderSubtitleTextDefault().isBlank()
                            ? c.getCryptoPaymentHeaderSubtitleTextDefault()
                            : com.pg.urlpay.CryptoPaymentCopyDefaults.HEADER_KO);
            data.put("qrPaymentUseDefaultYn",
                    c.getQrPaymentUseDefaultYn() != null && !c.getQrPaymentUseDefaultYn().isBlank()
                            ? c.getQrPaymentUseDefaultYn() : "Y");
            data.put("qrPaymentHeaderSubtitleModeDefault",
                    c.getQrPaymentHeaderSubtitleModeDefault() != null
                            ? c.getQrPaymentHeaderSubtitleModeDefault() : "ACTIVE");
            data.put("qrPaymentHeaderSubtitleTextDefault",
                    c.getQrPaymentHeaderSubtitleTextDefault() != null
                            && !c.getQrPaymentHeaderSubtitleTextDefault().isBlank()
                            ? c.getQrPaymentHeaderSubtitleTextDefault()
                            : com.pg.urlpay.QrPaymentCopyDefaults.HEADER_KO);
            data.put("qrPaymentHeaderLogoModeDefault",
                    c.getQrPaymentHeaderLogoModeDefault() != null
                            ? c.getQrPaymentHeaderLogoModeDefault() : "FOLLOW_WEB");
            data.put("qrPaymentBrandTitleModeDefault",
                    c.getQrPaymentBrandTitleModeDefault() != null
                            ? c.getQrPaymentBrandTitleModeDefault() : "ACTIVE");
            data.put("qrPaymentBrandTitleTextDefault",
                    c.getQrPaymentBrandTitleTextDefault() != null
                            && !c.getQrPaymentBrandTitleTextDefault().isBlank()
                            ? c.getQrPaymentBrandTitleTextDefault()
                            : com.pg.urlpay.QrPaymentCopyDefaults.BRAND_TITLE_KO);
            data.put("qrPaymentFooterModeDefault",
                    c.getQrPaymentFooterModeDefault() != null
                            ? c.getQrPaymentFooterModeDefault() : "DISABLED");
            data.put("qrPaymentFooterTextDefault",
                    c.getQrPaymentFooterTextDefault() != null
                            ? c.getQrPaymentFooterTextDefault() : "");
            data.put("unifiedPaymentNoticeModeDefault",
                    c.getUnifiedPaymentNoticeModeDefault() != null
                            ? c.getUnifiedPaymentNoticeModeDefault() : "ACTIVE");
            data.put("unifiedPaymentNoticeTextDefault",
                    c.getUnifiedPaymentNoticeTextDefault() != null
                            && !c.getUnifiedPaymentNoticeTextDefault().isBlank()
                            ? c.getUnifiedPaymentNoticeTextDefault()
                            : com.pg.urlpay.UnifiedPaymentCopyDefaults.NOTICE_KO);
            data.put("unifiedPaymentExtraFooterModeDefault",
                    c.getUnifiedPaymentExtraFooterModeDefault() != null
                            ? c.getUnifiedPaymentExtraFooterModeDefault() : "ACTIVE");
            data.put("unifiedPaymentExtraFooterTextDefault",
                    c.getUnifiedPaymentExtraFooterTextDefault() != null
                            && !c.getUnifiedPaymentExtraFooterTextDefault().isBlank()
                            ? c.getUnifiedPaymentExtraFooterTextDefault()
                            : com.pg.urlpay.UnifiedPaymentCopyDefaults.EXTRA_FOOTER_EN);
            data.put("redirectCheckoutLeadModeDefault",
                    c.getRedirectCheckoutLeadModeDefault() != null
                            ? c.getRedirectCheckoutLeadModeDefault() : "ACTIVE");
            data.put("redirectCheckoutLeadTextDefault",
                    c.getRedirectCheckoutLeadTextDefault() != null
                            && !c.getRedirectCheckoutLeadTextDefault().isBlank()
                            ? c.getRedirectCheckoutLeadTextDefault()
                            : com.pg.urlpay.RedirectCheckoutCopyModeUtil.DEFAULT_LEAD_KO);
            data.put("redirectCheckoutHintModeDefault",
                    c.getRedirectCheckoutHintModeDefault() != null
                            ? c.getRedirectCheckoutHintModeDefault() : "ACTIVE");
            data.put("redirectCheckoutHintTextDefault",
                    c.getRedirectCheckoutHintTextDefault() != null
                            && !c.getRedirectCheckoutHintTextDefault().isBlank()
                            ? c.getRedirectCheckoutHintTextDefault()
                            : com.pg.urlpay.RedirectCheckoutCopyModeUtil.DEFAULT_HINT_KO);
            data.put("simplePayCheckoutLeadModeDefault",
                    c.getSimplePayCheckoutLeadModeDefault() != null
                            ? c.getSimplePayCheckoutLeadModeDefault() : "ACTIVE");
            data.put("simplePayCheckoutLeadTextDefault",
                    c.getSimplePayCheckoutLeadTextDefault() != null
                            && !c.getSimplePayCheckoutLeadTextDefault().isBlank()
                            ? c.getSimplePayCheckoutLeadTextDefault()
                            : com.pg.urlpay.SimplePayCheckoutCopyModeUtil.DEFAULT_LEAD_KO);
            data.put("simplePayCheckoutHintModeDefault",
                    c.getSimplePayCheckoutHintModeDefault() != null
                            ? c.getSimplePayCheckoutHintModeDefault() : "ACTIVE");
            data.put("simplePayCheckoutHintTextDefault",
                    c.getSimplePayCheckoutHintTextDefault() != null
                            && !c.getSimplePayCheckoutHintTextDefault().isBlank()
                            ? c.getSimplePayCheckoutHintTextDefault()
                            : com.pg.urlpay.SimplePayCheckoutCopyModeUtil.DEFAULT_HINT_KO);
            data.put("simplePayCheckoutAutoModeDefault",
                    c.getSimplePayCheckoutAutoModeDefault() != null
                            ? c.getSimplePayCheckoutAutoModeDefault() : "ACTIVE");
            data.put("simplePayCheckoutAutoTextDefault",
                    c.getSimplePayCheckoutAutoTextDefault() != null
                            && !c.getSimplePayCheckoutAutoTextDefault().isBlank()
                            ? c.getSimplePayCheckoutAutoTextDefault()
                            : com.pg.urlpay.SimplePayCheckoutCopyModeUtil.DEFAULT_AUTO_KO);
            if (c.getUrlPayCheckoutMoveModeDefault() != null) {
                data.put("urlPayCheckoutMoveModeDefault",
                        com.pg.urlpay.UrlPayCheckoutMoveModeUtil.normalizeHq(c.getUrlPayCheckoutMoveModeDefault()));
            }
            data.put("urlPayCheckoutMoveMessageDefault",
                    c.getUrlPayCheckoutMoveMessageDefault() != null && !c.getUrlPayCheckoutMoveMessageDefault().isBlank()
                            ? c.getUrlPayCheckoutMoveMessageDefault()
                            : com.pg.urlpay.UrlPayCheckoutMoveService.DEFAULT_MESSAGE_KO);
            if (c.getUrlPayShippingAddressUseDefaultYn() != null) {
                data.put("urlPayShippingAddressUseDefaultYn",
                        com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getUrlPayShippingAddressUseDefaultYn(), "N"));
            }
            if (c.getUrlPayBuyerEmailUseDefaultYn() != null) {
                data.put("urlPayBuyerEmailUseDefaultYn",
                        com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getUrlPayBuyerEmailUseDefaultYn(), "Y"));
            }
            if (c.getUrlPayBuyerCountryUseDefaultYn() != null) {
                data.put("urlPayBuyerCountryUseDefaultYn",
                        com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getUrlPayBuyerCountryUseDefaultYn(), "Y"));
            }
            if (c.getUrlPayBuyerPhoneUseDefaultYn() != null) {
                data.put("urlPayBuyerPhoneUseDefaultYn",
                        com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getUrlPayBuyerPhoneUseDefaultYn(), "Y"));
            }
            if (c.getUrlPayBuyerNameUseDefaultYn() != null) {
                data.put("urlPayBuyerNameUseDefaultYn",
                        com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getUrlPayBuyerNameUseDefaultYn(), "Y"));
            }
            if (c.getApiBuyerNameUseDefaultYn() != null) {
                data.put("apiBuyerNameUseDefaultYn",
                        com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getApiBuyerNameUseDefaultYn(), "Y"));
            }
            data.put("urlPayOrderNoShowDefaultYn",
                    com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getUrlPayOrderNoShowDefaultYn(), "N"));
            try {
                var defPreset = urlPayCheckoutFieldPresetService.getDefault();
                if (defPreset != null) {
                    data.put("urlPayBuyerEmailUseDefaultYn",
                            com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(defPreset.getBuyerEmailUseYn(), "Y"));
                    data.put("urlPayBuyerCountryUseDefaultYn",
                            com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(defPreset.getBuyerCountryUseYn(), "Y"));
                    data.put("urlPayBuyerPhoneUseDefaultYn",
                            com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(defPreset.getBuyerPhoneUseYn(), "Y"));
                    data.put("urlPayShippingAddressUseDefaultYn",
                            com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(defPreset.getShippingAddressUseYn(), "N"));
                }
            } catch (Exception ignored) { }
            if (c.getUrlPayProductNameUseDefaultYn() != null) {
                data.put("urlPayProductNameUseDefaultYn",
                        com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getUrlPayProductNameUseDefaultYn(), "Y"));
            }
            data.put("urlPayDefaultProductName",
                    c.getUrlPayDefaultProductName() != null ? c.getUrlPayDefaultProductName() : "");
            data.put("urlPayDefaultProductCode",
                    c.getUrlPayDefaultProductCode() != null ? c.getUrlPayDefaultProductCode() : "");
            data.put("urlPayDefaultProductAmount",
                    c.getUrlPayDefaultProductAmount() != null ? c.getUrlPayDefaultProductAmount().toPlainString() : "");
            data.put("urlPayDefaultProductDesc",
                    c.getUrlPayDefaultProductDesc() != null ? c.getUrlPayDefaultProductDesc() : "");
            if (c.getApiUrlPayInputModeDefault() != null) {
                data.put("apiUrlPayInputModeDefault",
                        com.pg.urlpay.UrlPayInputModeUtil.normalize(c.getApiUrlPayInputModeDefault()));
            }
            if (c.getUrlPayRepayEnabledYn() != null) data.put("urlPayRepayEnabledYn", c.getUrlPayRepayEnabledYn());
            if (c.getUrlPayRepayPathTemplate() != null) data.put("urlPayRepayPathTemplate", c.getUrlPayRepayPathTemplate());
            if (c.getSplitPayContractCancelDefaultYn() != null) {
                data.put("splitPayContractCancelDefaultYn",
                        com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getSplitPayContractCancelDefaultYn(), "N"));
            }
            if (c.getSplitPayContractCancelOrgOpYn() != null) {
                data.put("splitPayContractCancelOrgOpYn",
                        com.pg.urlpay.UrlPayFollowHqYnUtil.normalizeHqDefault(c.getSplitPayContractCancelOrgOpYn(), "N"));
            }
            if (c.getJpaySubscriptionEnabledYn() != null) data.put("jpaySubscriptionEnabledYn", c.getJpaySubscriptionEnabledYn());
            if (c.getJpaySubscriptionInlineEnabledYn() != null) data.put("jpaySubscriptionInlineEnabledYn", c.getJpaySubscriptionInlineEnabledYn());
            if (c.getJpaySubscriptionPathTemplate() != null) data.put("jpaySubscriptionPathTemplate", c.getJpaySubscriptionPathTemplate());
            if (c.getJpaySubscriptionConfigJson() != null && !c.getJpaySubscriptionConfigJson().isBlank()) {
                data.put("jpaySubscriptionConfigJson", c.getJpaySubscriptionConfigJson());
            }
            if (c.getMultiPgRoutingEnabledYn() != null) {
                data.put("multiPgRoutingEnabledYn", "N".equalsIgnoreCase(c.getMultiPgRoutingEnabledYn().trim()) ? "N" : "Y");
            }
            if (c.getMultiPgRoutingMode() != null) {
                data.put("multiPgRoutingMode", com.pg.util.MultiPgRoutingModeUtil.normalize(c.getMultiPgRoutingMode()));
            }
            if (c.getEximbayMethodsVisible() != null && !c.getEximbayMethodsVisible().isBlank()) {
                data.put("eximbayMethodsVisible",
                        com.pg.service.EximbayPaymentMethodCatalog.toCsv(
                                com.pg.service.EximbayPaymentMethodCatalog.resolveVisible(c.getEximbayMethodsVisible())));
            }
            if (c.getTazapayMethodsVisible() != null && !c.getTazapayMethodsVisible().isBlank()) {
                data.put("tazapayMethodsVisible",
                        com.pg.service.TazapayPaymentMethodCatalog.toCsv(
                                com.pg.service.TazapayPaymentMethodCatalog.resolveVisible(c.getTazapayMethodsVisible())));
            }
            if (c.getUrlPayFormMode() != null) data.put("urlPayFormMode", c.getUrlPayFormMode());
            if (c.getJpayCheckoutFieldMode() != null) {
                data.put("jpayCheckoutFieldMode",
                        com.pg.urlpay.JpayCheckoutFieldModeUtil.normalize(c.getJpayCheckoutFieldMode()));
            }
            if (c.getJpayPhoneDialCodeYn() != null) {
                data.put("jpayPhoneDialCodeYn", com.pg.urlpay.JpayPhoneDialCodeUtil.isYes(c.getJpayPhoneDialCodeYn()) ? "Y" : "N");
            }
            if (c.getUrlPayTabTitleJson() != null && !c.getUrlPayTabTitleJson().isBlank()) {
                data.put("urlPayTabTitleJson", c.getUrlPayTabTitleJson());
            }
            if (c.getUrlPayFaviconUrl() != null && !c.getUrlPayFaviconUrl().isBlank()) {
                data.put("urlPayFaviconUrl", c.getUrlPayFaviconUrl());
            }
            if (c.getPaymentProviderRegistryJson() != null) data.put("paymentProviderRegistryJson", c.getPaymentProviderRegistryJson());
            if (c.getPayCurrencyScaleRulesJson() != null && !c.getPayCurrencyScaleRulesJson().isBlank()) {
                data.put("payCurrencyScaleRulesJson", c.getPayCurrencyScaleRulesJson());
            }
            if (c.getUrlPayCardCopyConfigJson() != null && !c.getUrlPayCardCopyConfigJson().isBlank()) {
                data.put("urlPayCardCopyConfigJson", c.getUrlPayCardCopyConfigJson());
            }
            if (c.getUrlPayDisplayFxJson() != null && !c.getUrlPayDisplayFxJson().isBlank()) {
                data.put("urlPayDisplayFxJson", c.getUrlPayDisplayFxJson());
            }
            if (c.getBotThailandApiKey() != null) {
                data.put("botThailandApiKey", c.getBotThailandApiKey());
            }
            if (c.getBotThailandBaseUrl() != null && !c.getBotThailandBaseUrl().isBlank()) {
                data.put("botThailandBaseUrl", c.getBotThailandBaseUrl());
            }
            if (c.getBotThailandDailyAvgPath() != null && !c.getBotThailandDailyAvgPath().isBlank()) {
                data.put("botThailandDailyAvgPath", c.getBotThailandDailyAvgPath());
            }
            if (c.getBotThailandApiKeyHeader() != null && !c.getBotThailandApiKeyHeader().isBlank()) {
                data.put("botThailandApiKeyHeader", c.getBotThailandApiKeyHeader());
            }
            if (c.getBokEcosApiKey() != null) {
                data.put("bokEcosApiKey", c.getBokEcosApiKey());
            }
            if (c.getPublicAdminSiteUrl() != null) {
                data.put("publicAdminSiteUrl", hqHttpsUrlForDisplay(c.getPublicAdminSiteUrl()));
            }
            if (c.getPublicApiBaseUrl() != null) {
                data.put("publicApiBaseUrl", hqHttpsUrlForDisplay(c.getPublicApiBaseUrl()));
            }
        });
        if (!data.containsKey("publicAdminSiteUrl")) {
            data.put("publicAdminSiteUrl", "");
            data.put("publicApiBaseUrl", "");
        }
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    @PostMapping("/apiConfig/save")
    public ResponseEntity<ApiResponse<Map<String, Object>>> apiConfigSave(@RequestBody Map<String, Object> body) {
        HqApiConfig c = hqApiConfigRepository.findAll().stream().findFirst().orElse(new HqApiConfig());
        c.setBaseUrl(body.get("baseUrl") != null ? body.get("baseUrl").toString().trim() : null);
        c.setAuthType(body.get("authType") != null ? body.get("authType").toString().trim() : null);
        Object to = body.get("timeoutSec");
        c.setTimeoutSec(to != null && !to.toString().isEmpty() ? Integer.parseInt(to.toString()) : 30);
        c.setMemo(body.get("memo") != null ? body.get("memo").toString().trim() : null);
        c.setChillpayMerchantCode(body.get("chillpayMerchantCode") != null ? body.get("chillpayMerchantCode").toString().trim() : null);
        c.setChillpayApiKey(body.get("chillpayApiKey") != null ? body.get("chillpayApiKey").toString().trim() : null);
        c.setChillpayMd5Key(body.get("chillpayMd5Key") != null ? body.get("chillpayMd5Key").toString().trim() : null);
        Object rn = body.get("chillpayRouteNo");
        c.setChillpayRouteNo(rn != null && !rn.toString().isEmpty() ? Integer.parseInt(rn.toString()) : 4);
        c.setChillpaySandbox(body.get("chillpaySandbox") != null ? body.get("chillpaySandbox").toString().trim() : "Y");
        c.setRecallIncludeFeeYn("Y".equalsIgnoreCase(String.valueOf(body.getOrDefault("recallIncludeFeeYn", "N"))) ? "Y" : "N");
        c.setSettlementVatApplyYn("N".equalsIgnoreCase(String.valueOf(body.getOrDefault("settlementVatApplyYn", "Y"))) ? "N" : "Y");
        if (body.get("sandboxRetainDays") != null && !body.get("sandboxRetainDays").toString().isBlank()) {
            try { c.setSandboxRetainDays(Integer.parseInt(body.get("sandboxRetainDays").toString().trim())); } catch (NumberFormatException ignored) {}
        }
        c.setApiBrokerDefaultFlowType("REDIRECT".equalsIgnoreCase(String.valueOf(body.getOrDefault("apiBrokerDefaultFlowType", "INLINE"))) ? "REDIRECT" : "INLINE");
        c.setUrlPayDefaultFlowType("INLINE".equalsIgnoreCase(String.valueOf(body.getOrDefault("urlPayDefaultFlowType", "REDIRECT"))) ? "INLINE" : "REDIRECT");
        String pathTpl = body.get("urlPayPathTemplate") != null ? body.get("urlPayPathTemplate").toString().trim() : "";
        c.setUrlPayPathTemplate(pathTpl.isEmpty() ? "/pay/{compCode}" : pathTpl);
        c.setApiBrokerInlineEnabledYn("N".equalsIgnoreCase(String.valueOf(body.getOrDefault("apiBrokerInlineEnabledYn", "Y"))) ? "N" : "Y");
        c.setApiBrokerRedirectEnabledYn("N".equalsIgnoreCase(String.valueOf(body.getOrDefault("apiBrokerRedirectEnabledYn", "Y"))) ? "N" : "Y");
        c.setApiBrokerSimpleQrEnabledYn(String.valueOf(body.getOrDefault("apiBrokerSimpleQrEnabledYn", "Y")));
        c.setPgBuyerEmailAttestYn(String.valueOf(body.getOrDefault("pgBuyerEmailAttestYn", "Y")));
        c.setMerchantOutboundWebhookSignYn(String.valueOf(body.getOrDefault("merchantOutboundWebhookSignYn", "N")));
        c.setSimplePayLogoModeDefault(String.valueOf(body.getOrDefault("simplePayLogoModeDefault", "HTML")));
        Object splu = body.get("simplePayLogoUrlDefault");
        c.setSimplePayLogoUrlDefault(splu != null && !splu.toString().isBlank() ? splu.toString().trim() : null);
        Object spht = body.get("simplePayHtmlTitleDefault");
        c.setSimplePayHtmlTitleDefault(spht != null && !spht.toString().isBlank() ? spht.toString().trim() : null);
        c.setSimplePayBrandSubModeDefault(String.valueOf(body.getOrDefault("simplePayBrandSubModeDefault", "ACTIVE")));
        Object spbst = body.get("simplePayBrandSubTextDefault");
        c.setSimplePayBrandSubTextDefault(spbst != null && !spbst.toString().isBlank() ? spbst.toString().trim() : null);
        c.setApiWordpressPluginEnabledYn("N".equalsIgnoreCase(String.valueOf(body.getOrDefault("apiWordpressPluginEnabledYn", "Y"))) ? "N" : "Y");
        c.setUrlPayInlineEnabledYn("N".equalsIgnoreCase(String.valueOf(body.getOrDefault("urlPayInlineEnabledYn", "Y"))) ? "N" : "Y");
        c.setUrlPayRedirectEnabledYn("N".equalsIgnoreCase(String.valueOf(body.getOrDefault("urlPayRedirectEnabledYn", "Y"))) ? "N" : "Y");
        c.setApiPaymentAmountLockYn("N".equalsIgnoreCase(String.valueOf(body.getOrDefault("apiPaymentAmountLockYn", "Y"))) ? "N" : "Y");
        c.setMobileCheckoutModeDefault(com.pg.urlpay.MobileCheckoutModeUtil.normalize(
                String.valueOf(body.getOrDefault("mobileCheckoutModeDefault", "EMBED"))));
        c.setUrlPayInputModeDefault(com.pg.urlpay.UrlPayInputModeUtil.normalize(
                String.valueOf(body.getOrDefault("urlPayInputModeDefault", "GENERAL"))));
        c.setUrlPayCardExpiryModeDefault(com.pg.urlpay.UrlPayCardExpiryModeUtil.normalize(
                String.valueOf(body.getOrDefault("urlPayCardExpiryModeDefault", "DROPDOWN"))));
        c.setCardAuthModeDefault(com.pg.urlpay.CardAuthModeUtil.normalize(
                String.valueOf(body.getOrDefault("cardAuthModeDefault", "THREE_DS"))));
        c.setUrlPayCompanyNameShowDefaultYn(String.valueOf(body.getOrDefault("urlPayCompanyNameShowDefaultYn", "Y")));
        c.setUrlPayLangMenuUseDefaultYn(String.valueOf(body.getOrDefault("urlPayLangMenuUseDefaultYn", "Y")));
        c.setCheckoutContactRememberDefaultYn(String.valueOf(body.getOrDefault("checkoutContactRememberDefaultYn", "Y")));
        c.setWebPaymentHeaderLogoModeDefault(String.valueOf(body.getOrDefault("webPaymentHeaderLogoModeDefault", "DEFAULT")));
        c.setWebPaymentHeaderSubtitleModeDefault(String.valueOf(body.getOrDefault("webPaymentHeaderSubtitleModeDefault", "DEFAULT")));
        c.setWebPayQrTitleModeDefault(String.valueOf(body.getOrDefault("webPayQrTitleModeDefault", "ACTIVE")));
        Object wqt = body.get("webPayQrTitleTextDefault");
        c.setWebPayQrTitleTextDefault(wqt != null ? wqt.toString() : "");
        c.setWebPayQrFooterModeDefault(String.valueOf(body.getOrDefault("webPayQrFooterModeDefault", "ACTIVE")));
        Object wqf = body.get("webPayQrFooterTextDefault");
        c.setWebPayQrFooterTextDefault(wqf != null ? wqf.toString() : com.pg.urlpay.WebPayQrBrandLabelModeUtil.DEFAULT_FOOTER);
        c.setUnifiedPaymentHeaderSubtitleModeDefault(String.valueOf(body.getOrDefault("unifiedPaymentHeaderSubtitleModeDefault", "ACTIVE")));
        Object ups = body.get("unifiedPaymentHeaderSubtitleTextDefault");
        String upsStr = ups != null ? ups.toString().trim() : "";
        c.setUnifiedPaymentHeaderSubtitleTextDefault(upsStr.isEmpty()
                ? com.pg.urlpay.UnifiedPaymentCopyDefaults.HEADER_KO : upsStr);
        c.setCryptoPaymentHeaderLogoModeDefault(String.valueOf(body.getOrDefault("cryptoPaymentHeaderLogoModeDefault", "FOLLOW_WEB")));
        c.setCryptoPaymentHeaderSubtitleModeDefault(String.valueOf(body.getOrDefault("cryptoPaymentHeaderSubtitleModeDefault", "ACTIVE")));
        Object cps = body.get("cryptoPaymentHeaderSubtitleTextDefault");
        String cpsStr = cps != null ? cps.toString().trim() : "";
        c.setCryptoPaymentHeaderSubtitleTextDefault(cpsStr.isEmpty()
                ? com.pg.urlpay.CryptoPaymentCopyDefaults.HEADER_KO : cpsStr);
        c.setQrPaymentUseDefaultYn(String.valueOf(body.getOrDefault("qrPaymentUseDefaultYn", "Y")));
        c.setQrPaymentHeaderSubtitleModeDefault(String.valueOf(body.getOrDefault("qrPaymentHeaderSubtitleModeDefault", "ACTIVE")));
        Object qps = body.get("qrPaymentHeaderSubtitleTextDefault");
        String qpsStr = qps != null ? qps.toString().trim() : "";
        c.setQrPaymentHeaderSubtitleTextDefault(qpsStr.isEmpty()
                ? com.pg.urlpay.QrPaymentCopyDefaults.HEADER_KO : qpsStr);
        c.setQrPaymentHeaderLogoModeDefault(String.valueOf(body.getOrDefault("qrPaymentHeaderLogoModeDefault", "FOLLOW_WEB")));
        c.setQrPaymentBrandTitleModeDefault(String.valueOf(body.getOrDefault("qrPaymentBrandTitleModeDefault", "ACTIVE")));
        Object qbt = body.get("qrPaymentBrandTitleTextDefault");
        String qbtStr = qbt != null ? qbt.toString().trim() : "";
        c.setQrPaymentBrandTitleTextDefault(qbtStr.isEmpty()
                ? com.pg.urlpay.QrPaymentCopyDefaults.BRAND_TITLE_KO : qbtStr);
        c.setQrPaymentFooterModeDefault(String.valueOf(body.getOrDefault("qrPaymentFooterModeDefault", "DISABLED")));
        Object qft = body.get("qrPaymentFooterTextDefault");
        c.setQrPaymentFooterTextDefault(qft != null ? qft.toString().trim() : "");
        c.setUnifiedPaymentNoticeModeDefault(String.valueOf(body.getOrDefault("unifiedPaymentNoticeModeDefault", "ACTIVE")));
        Object upn = body.get("unifiedPaymentNoticeTextDefault");
        String upnStr = upn != null ? upn.toString().trim() : "";
        c.setUnifiedPaymentNoticeTextDefault(upnStr.isEmpty()
                ? com.pg.urlpay.UnifiedPaymentCopyDefaults.NOTICE_KO : upnStr);
        c.setUnifiedPaymentExtraFooterModeDefault(String.valueOf(body.getOrDefault("unifiedPaymentExtraFooterModeDefault", "ACTIVE")));
        Object upe = body.get("unifiedPaymentExtraFooterTextDefault");
        String upeStr = upe != null ? upe.toString().trim() : "";
        c.setUnifiedPaymentExtraFooterTextDefault(upeStr.isEmpty()
                ? com.pg.urlpay.UnifiedPaymentCopyDefaults.EXTRA_FOOTER_EN : upeStr);
        c.setRedirectCheckoutLeadModeDefault(String.valueOf(body.getOrDefault("redirectCheckoutLeadModeDefault", "ACTIVE")));
        Object rcl = body.get("redirectCheckoutLeadTextDefault");
        String rclStr = rcl != null ? rcl.toString().trim() : "";
        c.setRedirectCheckoutLeadTextDefault(rclStr.isEmpty()
                ? com.pg.urlpay.RedirectCheckoutCopyModeUtil.DEFAULT_LEAD_KO : rclStr);
        c.setRedirectCheckoutHintModeDefault(String.valueOf(body.getOrDefault("redirectCheckoutHintModeDefault", "ACTIVE")));
        Object rch = body.get("redirectCheckoutHintTextDefault");
        String rchStr = rch != null ? rch.toString().trim() : "";
        c.setRedirectCheckoutHintTextDefault(rchStr.isEmpty()
                ? com.pg.urlpay.RedirectCheckoutCopyModeUtil.DEFAULT_HINT_KO : rchStr);
        c.setSimplePayCheckoutLeadModeDefault(String.valueOf(body.getOrDefault("simplePayCheckoutLeadModeDefault", "ACTIVE")));
        Object spl = body.get("simplePayCheckoutLeadTextDefault");
        String splStr = spl != null ? spl.toString().trim() : "";
        c.setSimplePayCheckoutLeadTextDefault(splStr.isEmpty()
                ? com.pg.urlpay.SimplePayCheckoutCopyModeUtil.DEFAULT_LEAD_KO : splStr);
        c.setSimplePayCheckoutHintModeDefault(String.valueOf(body.getOrDefault("simplePayCheckoutHintModeDefault", "ACTIVE")));
        Object sph = body.get("simplePayCheckoutHintTextDefault");
        String sphStr = sph != null ? sph.toString().trim() : "";
        c.setSimplePayCheckoutHintTextDefault(sphStr.isEmpty()
                ? com.pg.urlpay.SimplePayCheckoutCopyModeUtil.DEFAULT_HINT_KO : sphStr);
        c.setSimplePayCheckoutAutoModeDefault(String.valueOf(body.getOrDefault("simplePayCheckoutAutoModeDefault", "ACTIVE")));
        Object spa = body.get("simplePayCheckoutAutoTextDefault");
        String spaStr = spa != null ? spa.toString().trim() : "";
        c.setSimplePayCheckoutAutoTextDefault(spaStr.isEmpty()
                ? com.pg.urlpay.SimplePayCheckoutCopyModeUtil.DEFAULT_AUTO_KO : spaStr);
        urlPayCheckoutMoveService.applyHqMessage(c,
                String.valueOf(body.getOrDefault("urlPayCheckoutMoveModeDefault", "DISABLED")),
                body.get("urlPayCheckoutMoveMessageDefault") != null
                        ? String.valueOf(body.get("urlPayCheckoutMoveMessageDefault")) : null);
        c.setUrlPayShippingAddressUseDefaultYn(String.valueOf(body.getOrDefault("urlPayShippingAddressUseDefaultYn", "N")));
        c.setUrlPayBuyerEmailUseDefaultYn(String.valueOf(body.getOrDefault("urlPayBuyerEmailUseDefaultYn", "Y")));
        c.setUrlPayBuyerCountryUseDefaultYn(String.valueOf(body.getOrDefault("urlPayBuyerCountryUseDefaultYn", "Y")));
        c.setUrlPayBuyerPhoneUseDefaultYn(String.valueOf(body.getOrDefault("urlPayBuyerPhoneUseDefaultYn", "Y")));
        c.setUrlPayBuyerNameUseDefaultYn(String.valueOf(body.getOrDefault("urlPayBuyerNameUseDefaultYn", "Y")));
        c.setApiBuyerNameUseDefaultYn(String.valueOf(body.getOrDefault("apiBuyerNameUseDefaultYn", "Y")));
        c.setUrlPayOrderNoShowDefaultYn(String.valueOf(body.getOrDefault("urlPayOrderNoShowDefaultYn", "N")));
        urlPayCheckoutFieldPresetService.syncDefaultFromHqYn(
                c.getUrlPayBuyerEmailUseDefaultYn(),
                c.getUrlPayBuyerCountryUseDefaultYn(),
                c.getUrlPayBuyerPhoneUseDefaultYn(),
                c.getUrlPayShippingAddressUseDefaultYn());
        c.setUrlPayProductNameUseDefaultYn(String.valueOf(body.getOrDefault("urlPayProductNameUseDefaultYn", "Y")));
        Object dpn = body.get("urlPayDefaultProductName");
        c.setUrlPayDefaultProductName(dpn != null ? dpn.toString() : null);
        Object dpc = body.get("urlPayDefaultProductCode");
        c.setUrlPayDefaultProductCode(dpc != null ? dpc.toString() : null);
        Object dpa = body.get("urlPayDefaultProductAmount");
        if (dpa != null && !dpa.toString().isBlank()) {
            try {
                c.setUrlPayDefaultProductAmount(new java.math.BigDecimal(dpa.toString().trim().replace(",", "")));
            } catch (NumberFormatException e) {
                c.setUrlPayDefaultProductAmount(null);
            }
        } else {
            c.setUrlPayDefaultProductAmount(null);
        }
        Object dpd = body.get("urlPayDefaultProductDesc");
        c.setUrlPayDefaultProductDesc(dpd != null ? dpd.toString() : null);
        if (!"Y".equalsIgnoreCase(c.getUrlPayProductNameUseDefaultYn())) {
            c.setUrlPayDefaultProductName(null);
            c.setUrlPayDefaultProductCode(null);
            c.setUrlPayDefaultProductAmount(null);
            c.setUrlPayDefaultProductDesc(null);
        }
        c.setApiUrlPayInputModeDefault(com.pg.urlpay.UrlPayInputModeUtil.normalize(
                String.valueOf(body.getOrDefault("apiUrlPayInputModeDefault", "TYPE_BA"))));
        c.setUrlPayRepayEnabledYn("Y".equalsIgnoreCase(String.valueOf(body.getOrDefault("urlPayRepayEnabledYn", "N"))) ? "Y" : "N");
        String repayPathTpl = body.get("urlPayRepayPathTemplate") != null ? body.get("urlPayRepayPathTemplate").toString().trim() : "";
        c.setUrlPayRepayPathTemplate(repayPathTpl.isEmpty() ? "/pay-repay/{compCode}" : repayPathTpl);
        c.setSplitPayContractCancelDefaultYn(String.valueOf(body.getOrDefault("splitPayContractCancelDefaultYn", "N")));
        c.setSplitPayContractCancelOrgOpYn(String.valueOf(body.getOrDefault("splitPayContractCancelOrgOpYn", "N")));
        c.setJpaySubscriptionEnabledYn("Y".equalsIgnoreCase(String.valueOf(body.getOrDefault("jpaySubscriptionEnabledYn", "N"))) ? "Y" : "N");
        c.setMultiPgRoutingEnabledYn("N".equalsIgnoreCase(String.valueOf(body.getOrDefault("multiPgRoutingEnabledYn", "Y"))) ? "N" : "Y");
        c.setMultiPgRoutingMode(com.pg.util.MultiPgRoutingModeUtil.normalize(
                String.valueOf(body.getOrDefault("multiPgRoutingMode", "BRAND_AND_CURRENCY"))));
        if (body.containsKey("eximbayMethodsVisible")) {
            c.setEximbayMethodsVisible(String.valueOf(body.get("eximbayMethodsVisible")));
        }
        if (body.containsKey("tazapayMethodsVisible")) {
            c.setTazapayMethodsVisible(String.valueOf(body.get("tazapayMethodsVisible")));
        }
        c.setJpaySubscriptionInlineEnabledYn("Y".equalsIgnoreCase(String.valueOf(body.getOrDefault("jpaySubscriptionInlineEnabledYn", "N"))) ? "Y" : "N");
        String subPathTpl = body.get("jpaySubscriptionPathTemplate") != null ? body.get("jpaySubscriptionPathTemplate").toString().trim() : "";
        c.setJpaySubscriptionPathTemplate(subPathTpl.isEmpty() ? "/jpay-subscribe/{compCode}" : subPathTpl);
        Object subCfg = body.get("jpaySubscriptionConfigJson");
        if (subCfg != null) {
            String sj = subCfg.toString().trim();
            c.setJpaySubscriptionConfigJson(sj.isEmpty() ? null : sj);
        }
        String upForm = body.get("urlPayFormMode") != null ? body.get("urlPayFormMode").toString().trim() : "FULL";
        c.setUrlPayFormMode("SIMPLE".equalsIgnoreCase(upForm) ? "SIMPLE" : "FULL");
        /* 레거시 JPAY 필드모드 — 공통 구매자 연락처 토글에서 동기화 */
        c.setJpayCheckoutFieldMode(com.pg.urlpay.CheckoutBuyerContactUtil.toLegacyCheckoutFieldMode(
                c.getUrlPayBuyerEmailUseDefaultYn(),
                c.getUrlPayBuyerCountryUseDefaultYn(),
                c.getUrlPayBuyerPhoneUseDefaultYn(),
                c.getUrlPayShippingAddressUseDefaultYn()));
        c.setJpayPhoneDialCodeYn(com.pg.urlpay.JpayPhoneDialCodeUtil.isYes(
                String.valueOf(body.getOrDefault("jpayPhoneDialCodeYn", "N"))) ? "Y" : "N");
        Object tabTitleJson = body.get("urlPayTabTitleJson");
        if (tabTitleJson != null) {
            String tj = tabTitleJson.toString().trim();
            c.setUrlPayTabTitleJson(tj.isEmpty() || "{}".equals(tj) ? null : tj);
        }
        Object favUrl = body.get("urlPayFaviconUrl");
        if (favUrl != null) {
            String fv = favUrl.toString().trim();
            c.setUrlPayFaviconUrl(fv.isEmpty() ? null : fv);
        }
        c.setPaymentProviderRegistryJson(body.get("paymentProviderRegistryJson") != null ? body.get("paymentProviderRegistryJson").toString().trim() : null);
        Object scaleRules = body.get("payCurrencyScaleRulesJson");
        if (scaleRules != null) {
            String sr = scaleRules.toString().trim();
            c.setPayCurrencyScaleRulesJson(sr.isEmpty() ? null : sr);
        }
        Object cardCopy = body.get("urlPayCardCopyConfigJson");
        if (cardCopy != null) {
            String cc = cardCopy.toString().trim();
            c.setUrlPayCardCopyConfigJson(cc.isEmpty() ? null : cc);
        }
        Object displayFx = body.get("urlPayDisplayFxJson");
        if (displayFx != null) {
            String df = displayFx.toString().trim();
            c.setUrlPayDisplayFxJson(df.isEmpty() ? null : df);
        }
        if (body.containsKey("botThailandApiKey")) {
            Object v = body.get("botThailandApiKey");
            String s = v == null ? "" : v.toString().trim();
            c.setBotThailandApiKey(s.isEmpty() ? null : s);
        }
        if (body.containsKey("botThailandBaseUrl")) {
            Object v = body.get("botThailandBaseUrl");
            String s = v == null ? "" : v.toString().trim();
            c.setBotThailandBaseUrl(s.isEmpty() ? null : s.replaceAll("/+$", ""));
        }
        if (body.containsKey("botThailandDailyAvgPath")) {
            Object v = body.get("botThailandDailyAvgPath");
            String s = v == null ? "" : v.toString().trim();
            c.setBotThailandDailyAvgPath(s.isEmpty() ? null : s);
        }
        if (body.containsKey("botThailandApiKeyHeader")) {
            Object v = body.get("botThailandApiKeyHeader");
            String s = v == null ? "" : v.toString().trim();
            c.setBotThailandApiKeyHeader(s.isEmpty() ? null : s);
        }
        if (body.containsKey("bokEcosApiKey")) {
            Object v = body.get("bokEcosApiKey");
            String s = v == null ? "" : v.toString().trim();
            c.setBokEcosApiKey(s.isEmpty() ? null : s);
        }
        if (body.get("publicAdminSiteUrl") != null) {
            c.setPublicAdminSiteUrl(hqHttpsUrlForSave(body.get("publicAdminSiteUrl")));
        }
        if (body.get("publicApiBaseUrl") != null) {
            c.setPublicApiBaseUrl(hqHttpsUrlForSave(body.get("publicApiBaseUrl")));
        }
        checkoutHeaderSubtitleCopyService.applyUnifiedDefaultsToHq(c);
        checkoutHeaderSubtitleCopyService.applyCryptoDefaultsToHq(c);
        checkoutHeaderSubtitleCopyService.applyQrDefaultsToHq(c);
        redirectCheckoutCopyService.applyToHqConfig(c);
        simplePayCheckoutCopyService.applyToHqConfig(c);
        simplePayBrandResolver.applyTranslationOnSave(c);
        hqApiConfigRepository.save(c);
        try {
            if (notiWebhookSignSyncService != null) {
                notiWebhookSignSyncService.syncAllFollowHqMerchantsBestEffort();
            }
        } catch (Exception ignored) {
            /* NOTI 동기 실패는 본사 저장을 막지 않음 */
        }
        return ResponseEntity.ok(ApiResponse.ok(Map.of("success", true, "message", "저장되었습니다.")));
    }

    /**
     * 결제구문설정: 한국어 제목·본문 3개를 MyMemory(서버 프록시)로 ENG·CHN·JPN·THA 초안 채움.
     * 무료 API 한도·품질 제한이 있으며, 운영 정책에 따라 막힐 수 있습니다.
     */
    @PostMapping("/payCopyTranslateFromKo")
    public ResponseEntity<ApiResponse<Map<String, Object>>> payCopyTranslateFromKo(@RequestBody Map<String, Object> body) {
        Map<String, Object> b = body != null ? body : Map.of();
        String titleKo = b.get("titleKo") != null ? b.get("titleKo").toString().trim() : "";
        String body1Ko = b.get("body1Ko") != null ? b.get("body1Ko").toString().trim() : "";
        String body2Ko = b.get("body2Ko") != null ? b.get("body2Ko").toString().trim() : "";
        String body3Ko = b.get("body3Ko") != null ? b.get("body3Ko").toString().trim() : "";
        if (titleKo.isEmpty() || body1Ko.isEmpty() || body2Ko.isEmpty() || body3Ko.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.fail("titleKo·body1Ko·body2Ko·body3Ko는 모두 필요합니다.", "VALIDATION"));
        }
        String resultOk1Ko = b.get("resultOk1Ko") != null ? b.get("resultOk1Ko").toString().trim() : "";
        String resultOk2Ko = b.get("resultOk2Ko") != null ? b.get("resultOk2Ko").toString().trim() : "";
        String resultFail1Ko = b.get("resultFail1Ko") != null ? b.get("resultFail1Ko").toString().trim() : "";
        String resultFail2Ko = b.get("resultFail2Ko") != null ? b.get("resultFail2Ko").toString().trim() : "";
        String amountScaleNoticeKo = b.get("amountScaleNoticeKo") != null ? b.get("amountScaleNoticeKo").toString().trim() : "";
        Map<String, Object> maps = hqPayCopyTranslationService.translatePayCopyFromKo(
                titleKo, body1Ko, body2Ko, body3Ko,
                resultOk1Ko, resultOk2Ko, resultFail1Ko, resultFail2Ko,
                amountScaleNoticeKo);
        return ResponseEntity.ok(ApiResponse.ok(maps));
    }

    /** URL 결제 폼 설정 — 브라우저 탭 제목(한국어) 다국어 초안 */
    @PostMapping("/urlPayTabTitleTranslateFromKo")
    public ResponseEntity<ApiResponse<Map<String, Object>>> urlPayTabTitleTranslateFromKo(@RequestBody Map<String, Object> body) {
        Map<String, Object> b = body != null ? body : Map.of();
        String tabTitleKo = b.get("tabTitleKo") != null ? b.get("tabTitleKo").toString().trim() : "";
        Map<String, Object> maps = hqPayCopyTranslationService.translateUrlPayTabTitleFromKo(tabTitleKo);
        return ResponseEntity.ok(ApiResponse.ok(maps));
    }

    /** 도메인·공개 URL (관리자/API 안내용) + 본사·총판 조직별 도메인 행 */
    @GetMapping("/domainConfig")
    public ResponseEntity<ApiResponse<Map<String, Object>>> domainConfig() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("publicAdminSiteUrl", "");
        data.put("publicApiBaseUrl", "");
        data.put("memo", "가맹점·문서·노티 안내에 사용할 공개 URL입니다.");
        String pubAdmin = "";
        String pubApi = "";
        var cfgRow = hqApiConfigRepository.findAll().stream().findFirst();
        if (cfgRow.isPresent()) {
            HqApiConfig c = cfgRow.get();
            if (c.getPublicAdminSiteUrl() != null) {
                pubAdmin = hqHttpsUrlForDisplay(c.getPublicAdminSiteUrl());
                data.put("publicAdminSiteUrl", pubAdmin);
            }
            if (c.getPublicApiBaseUrl() != null) {
                pubApi = hqHttpsUrlForDisplay(c.getPublicApiBaseUrl());
                data.put("publicApiBaseUrl", pubApi);
            }
        }
        List<Map<String, Object>> orgRows = loadOrgDomainRows();
        data.put("orgDomainRows", orgRows);
        data.put("sslDomainLinkage", hqServerManageService.buildSslDomainLinkage(pubAdmin, pubApi, orgRows));
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    @PostMapping("/domainConfig/save")
    public ResponseEntity<ApiResponse<Map<String, Object>>> domainConfigSave(@RequestBody Map<String, Object> body) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u) || !"ADMIN".equalsIgnoreCase(u.getRole())) {
            return ResponseEntity.ok(ApiResponse.fail("관리자만 저장할 수 있습니다.", "FORBIDDEN"));
        }
        HqApiConfig c = hqApiConfigRepository.findAll().stream().findFirst().orElse(new HqApiConfig());
        c.setPublicAdminSiteUrl(hqHttpsUrlForSave(body != null ? body.get("publicAdminSiteUrl") : null));
        c.setPublicApiBaseUrl(hqHttpsUrlForSave(body != null ? body.get("publicApiBaseUrl") : null));
        hqApiConfigRepository.save(c);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "저장되었습니다.");
        String pa = c.getPublicAdminSiteUrl() != null ? c.getPublicAdminSiteUrl() : "";
        String pap = c.getPublicApiBaseUrl() != null ? c.getPublicApiBaseUrl() : "";
        out.put("sslDomainLinkage", hqServerManageService.buildSslDomainLinkage(pa, pap, loadOrgDomainRows()));
        return ResponseEntity.ok(ApiResponse.ok(out));
    }

    /** 본사·총판(tb_org_unit) 조직별 공개 URL·설정명 저장 */
    @PostMapping("/domainConfig/orgSave")
    public ResponseEntity<ApiResponse<Map<String, Object>>> domainConfigOrgSave(@RequestBody Map<String, Object> body) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u) || !"ADMIN".equalsIgnoreCase(u.getRole())) {
            return ResponseEntity.ok(ApiResponse.fail("관리자만 저장할 수 있습니다.", "FORBIDDEN"));
        }
        if (body == null || body.get("orgUnitId") == null || body.get("orgUnitId").toString().isBlank()) {
            return ResponseEntity.ok(ApiResponse.fail("조직(업체)을 선택하세요.", "VALIDATION"));
        }
        long orgUnitId;
        try {
            orgUnitId = Long.parseLong(body.get("orgUnitId").toString().trim());
        } catch (NumberFormatException e) {
            return ResponseEntity.ok(ApiResponse.fail("조직 ID가 올바르지 않습니다.", "VALIDATION"));
        }
        OrgUnit ou = orgUnitRepository.findById(orgUnitId).orElse(null);
        if (ou == null) {
            return ResponseEntity.ok(ApiResponse.fail("조직을 찾을 수 없습니다.", "NOT_FOUND"));
        }
        if (ou.getOrgLevel() != OrgLevel.REGIONAL && ou.getOrgLevel() != OrgLevel.MASTER_DIST) {
            return ResponseEntity.ok(ApiResponse.fail("본사·총판만 도메인을 설정할 수 있습니다.", "VALIDATION"));
        }
        String oldNm = ou.getDomainSettingName() != null ? ou.getDomainSettingName().trim() : "";
        String oldTitle = ou.getDomainPageTitle() != null ? ou.getDomainPageTitle().trim() : "";
        String oldAdm = ou.getOrgDomainAdminUrl() != null ? ou.getOrgDomainAdminUrl().trim() : "";
        String oldApi = ou.getOrgDomainApiUrl() != null ? ou.getOrgDomainApiUrl().trim() : "";
        ou.setDomainSettingName(hqTrimToNull(body.get("domainSettingName")));
        ou.setDomainPageTitle(hqTrimToNull(body.get("domainPageTitle")));
        ou.setOrgDomainAdminUrl(hqHttpsUrlForSave(body.get("orgDomainAdminUrl")));
        ou.setOrgDomainApiUrl(hqHttpsUrlForSave(body.get("orgDomainApiUrl")));
        ou.setDomainUrlsUpdatedAt(LocalDateTime.now());
        orgUnitRepository.save(ou);
        String compNm = ou.getName() != null ? ou.getName().trim() : "";
        String p = "[도메인구성설정] ";
        orgUnitChangeAuditService.appendIfChanged(ou.getId(), ou.getCode(), compNm, p + "설정표시명",
                oldNm, ou.getDomainSettingName() != null ? ou.getDomainSettingName().trim() : "");
        orgUnitChangeAuditService.appendIfChanged(ou.getId(), ou.getCode(), compNm, p + "타이틀태그",
                oldTitle, ou.getDomainPageTitle() != null ? ou.getDomainPageTitle().trim() : "");
        orgUnitChangeAuditService.appendIfChanged(ou.getId(), ou.getCode(), compNm, p + "관리자 URL",
                oldAdm, ou.getOrgDomainAdminUrl() != null ? ou.getOrgDomainAdminUrl().trim() : "");
        orgUnitChangeAuditService.appendIfChanged(ou.getId(), ou.getCode(), compNm, p + "API URL",
                oldApi, ou.getOrgDomainApiUrl() != null ? ou.getOrgDomainApiUrl().trim() : "");
        List<Map<String, Object>> orgRows = loadOrgDomainRows();
        String pa = "";
        String pap = "";
        Optional<HqApiConfig> cfg = hqApiConfigRepository.findAll().stream().findFirst();
        if (cfg.isPresent()) {
            if (cfg.get().getPublicAdminSiteUrl() != null) {
                pa = cfg.get().getPublicAdminSiteUrl();
            }
            if (cfg.get().getPublicApiBaseUrl() != null) {
                pap = cfg.get().getPublicApiBaseUrl();
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "도메인 설정이 저장되었습니다.");
        out.put("orgDomainRows", orgRows);
        out.put("sslDomainLinkage", hqServerManageService.buildSslDomainLinkage(pa, pap, orgRows));
        return ResponseEntity.ok(ApiResponse.ok(out));
    }

    /** 본사·총판 조직별 도메인 설정 비우기(설정명·관리자 URL·API URL) */
    @PostMapping("/domainConfig/orgDelete")
    public ResponseEntity<ApiResponse<Map<String, Object>>> domainConfigOrgDelete(@RequestBody Map<String, Object> body) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u) || !"ADMIN".equalsIgnoreCase(u.getRole())) {
            return ResponseEntity.ok(ApiResponse.fail("관리자만 삭제할 수 있습니다.", "FORBIDDEN"));
        }
        if (body == null || body.get("orgUnitId") == null || body.get("orgUnitId").toString().isBlank()) {
            return ResponseEntity.ok(ApiResponse.fail("조직(업체)을 지정하세요.", "VALIDATION"));
        }
        long orgUnitId;
        try {
            orgUnitId = Long.parseLong(body.get("orgUnitId").toString().trim());
        } catch (NumberFormatException e) {
            return ResponseEntity.ok(ApiResponse.fail("조직 ID가 올바르지 않습니다.", "VALIDATION"));
        }
        OrgUnit ou = orgUnitRepository.findById(orgUnitId).orElse(null);
        if (ou == null) {
            return ResponseEntity.ok(ApiResponse.fail("조직을 찾을 수 없습니다.", "NOT_FOUND"));
        }
        if (ou.getOrgLevel() != OrgLevel.REGIONAL && ou.getOrgLevel() != OrgLevel.MASTER_DIST) {
            return ResponseEntity.ok(ApiResponse.fail("본사·총판만 도메인 설정 대상입니다.", "VALIDATION"));
        }
        String oldNm = ou.getDomainSettingName() != null ? ou.getDomainSettingName().trim() : "";
        String oldTitle = ou.getDomainPageTitle() != null ? ou.getDomainPageTitle().trim() : "";
        String oldAdm = ou.getOrgDomainAdminUrl() != null ? ou.getOrgDomainAdminUrl().trim() : "";
        String oldApi = ou.getOrgDomainApiUrl() != null ? ou.getOrgDomainApiUrl().trim() : "";
        ou.setDomainSettingName(null);
        ou.setDomainPageTitle(null);
        ou.setOrgDomainAdminUrl(null);
        ou.setOrgDomainApiUrl(null);
        ou.setDomainUrlsUpdatedAt(LocalDateTime.now());
        orgUnitRepository.save(ou);
        String compNm = ou.getName() != null ? ou.getName().trim() : "";
        String p = "[도메인구성설정] ";
        orgUnitChangeAuditService.appendIfChanged(ou.getId(), ou.getCode(), compNm, p + "설정표시명", oldNm, "");
        orgUnitChangeAuditService.appendIfChanged(ou.getId(), ou.getCode(), compNm, p + "타이틀태그", oldTitle, "");
        orgUnitChangeAuditService.appendIfChanged(ou.getId(), ou.getCode(), compNm, p + "관리자 URL", oldAdm, "");
        orgUnitChangeAuditService.appendIfChanged(ou.getId(), ou.getCode(), compNm, p + "API URL", oldApi, "");
        List<Map<String, Object>> orgRows = loadOrgDomainRows();
        String pa = "";
        String pap = "";
        Optional<HqApiConfig> cfg = hqApiConfigRepository.findAll().stream().findFirst();
        if (cfg.isPresent()) {
            if (cfg.get().getPublicAdminSiteUrl() != null) {
                pa = cfg.get().getPublicAdminSiteUrl();
            }
            if (cfg.get().getPublicApiBaseUrl() != null) {
                pap = cfg.get().getPublicApiBaseUrl();
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "도메인 설정을 삭제했습니다.");
        out.put("orgDomainRows", orgRows);
        out.put("sslDomainLinkage", hqServerManageService.buildSslDomainLinkage(pa, pap, orgRows));
        return ResponseEntity.ok(ApiResponse.ok(out));
    }

    private List<Map<String, Object>> loadOrgDomainRows() {
        List<OrgUnit> orgs = orgUnitRepository.findByOrgLevelInOrderByNameAsc(List.of(OrgLevel.REGIONAL, OrgLevel.MASTER_DIST));
        return orgs.stream()
                .filter(o -> o.getStatus() == null || "ACTIVE".equalsIgnoreCase(o.getStatus()))
                .map(this::orgUnitToDomainRow)
                .collect(Collectors.toList());
    }

    private Map<String, Object> orgUnitToDomainRow(OrgUnit o) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("orgUnitId", o.getId());
        m.put("code", o.getCode());
        m.put("name", o.getName());
        m.put("orgLevel", o.getOrgLevel() != null ? o.getOrgLevel().name() : "");
        m.put("orgLevelLabel", o.getOrgLevel() != null ? o.getOrgLevel().getNameKo() : "");
        m.put("domainSettingName", o.getDomainSettingName() != null ? o.getDomainSettingName() : "");
        m.put("domainPageTitle", o.getDomainPageTitle() != null ? o.getDomainPageTitle() : "");
        m.put("orgDomainAdminUrl", hqHttpsUrlForDisplay(o.getOrgDomainAdminUrl()));
        m.put("orgDomainApiUrl", hqHttpsUrlForDisplay(o.getOrgDomainApiUrl()));
        m.put("domainUrlsUpdatedAt", o.getDomainUrlsUpdatedAt() != null ? o.getDomainUrlsUpdatedAt().toString() : "");
        return m;
    }

    /** 서버운영관리 요약(SSL·Certbot·호스트 등) */
    @GetMapping("/serverManage")
    public ResponseEntity<ApiResponse<Map<String, Object>>> serverManage() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u) || !"ADMIN".equalsIgnoreCase(u.getRole())) {
            return ResponseEntity.ok(ApiResponse.fail("관리자만 조회할 수 있습니다.", "FORBIDDEN"));
        }
        return ResponseEntity.ok(ApiResponse.ok(hqServerManageService.buildSummary()));
    }

    /**
     * 일간/주간/월간 트래픽(송수신 합)·메모리 피크 시계열 + 현황 요약 (NOTI 시스템 모니터 유사).
     * grain=daily | weekly | monthly
     */
    @GetMapping("/serverUsage")
    public ResponseEntity<ApiResponse<Map<String, Object>>> serverUsage(
            @RequestParam(name = "grain", defaultValue = "daily") String grain) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u) || !"ADMIN".equalsIgnoreCase(u.getRole())) {
            return ResponseEntity.ok(ApiResponse.fail("관리자만 조회할 수 있습니다.", "FORBIDDEN"));
        }
        return ResponseEntity.ok(ApiResponse.ok(serverUsageService.buildUsageReport(grain)));
    }

    @PostMapping("/serverManage/save")
    public ResponseEntity<ApiResponse<Map<String, Object>>> serverManageSave(@RequestBody Map<String, Object> body) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u) || !"ADMIN".equalsIgnoreCase(u.getRole())) {
            return ResponseEntity.ok(ApiResponse.fail("관리자만 저장할 수 있습니다.", "FORBIDDEN"));
        }
        HqApiConfig c = hqApiConfigRepository.findAll().stream().findFirst().orElse(new HqApiConfig());
        c.setServerManageSslCertPath(hqTrimToNull(body != null ? body.get("serverManageSslCertPath") : null));
        c.setServerManageSslLeDomain(hqTrimToNull(body != null ? body.get("serverManageSslLeDomain") : null));
        c.setServerManageContractDiskMb(hqParsePositiveInt(body != null ? body.get("serverManageContractDiskMb") : null));
        c.setServerManageContractTrafficMb(hqParsePositiveInt(body != null ? body.get("serverManageContractTrafficMb") : null));
        c.setServerManageTrafficUsedMb(hqParseOptionalNonNegativeInt(body != null ? body.get("serverManageTrafficUsedMb") : null));
        c.setServerManageContractStart(hqParseLocalDate(body != null ? body.get("serverManageContractStart") : null));
        c.setServerManageContractEnd(hqParseLocalDate(body != null ? body.get("serverManageContractEnd") : null));
        c.setServerManageUiRefreshSec(hqParseUiRefreshSec(body != null ? body.get("serverManageUiRefreshSec") : null));
        hqApiConfigRepository.save(c);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("success", true, "message", "저장되었습니다.")));
    }

    /** 15~3600 또는 비움(NULL) → yml 기본 사용 (JSON 숫자가 Double 로 올 수 있음) */
    private static Integer hqParseUiRefreshSec(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof Number n) {
            int v = (int) Math.round(n.doubleValue());
            if (v < 15 || v > 3600) {
                return null;
            }
            return v;
        }
        String s = o.toString().trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            int v = Integer.parseInt(s.replace(",", ""));
            if (v < 15 || v > 3600) {
                return null;
            }
            return v;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String hqTrimToNull(Object o) {
        if (o == null) return null;
        String s = o.toString().trim();
        return s.isEmpty() ? null : s;
    }

    /** 저장: 스킴 없으면 https:// 부착. http(s) 명시 시 유지. */
    private static String hqHttpsUrlForSave(Object o) {
        String t = hqTrimToNull(o);
        if (t == null) return null;
        if (t.matches("(?i)https?://.*")) return t;
        return "https://" + t.replaceFirst("^/+", "");
    }

    /** 조회·목록 표시: 비면 "", 스킴 없으면 https:// 부착. */
    private static String hqHttpsUrlForDisplay(String stored) {
        String t = hqTrimToNull(stored);
        if (t == null) return "";
        if (t.matches("(?i)https?://.*")) return t;
        return "https://" + t.replaceFirst("^/+", "");
    }

    private static Integer hqParsePositiveInt(Object o) {
        if (o == null) return null;
        if (o instanceof Number n) {
            int v = (int) Math.round(n.doubleValue());
            return v <= 0 ? null : v;
        }
        String s = o.toString().trim().replace(",", "");
        if (s.isEmpty()) return null;
        try {
            int v = Integer.parseInt(s);
            return v <= 0 ? null : v;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static LocalDate hqParseLocalDate(Object o) {
        if (o == null) return null;
        String s = o.toString().trim();
        if (s.isEmpty()) return null;
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** 비우면 null, 0 이상 정수 (트래픽 누적 등). JSON Number 가 Double 이면 parseInt 실패하던 문제 방지 */
    private static Integer hqParseOptionalNonNegativeInt(Object o) {
        if (o == null) return null;
        if (o instanceof Number n) {
            int v = (int) Math.round(n.doubleValue());
            return Math.max(0, v);
        }
        String s = o.toString().trim().replace(",", "");
        if (s.isEmpty()) return null;
        try {
            int v = Integer.parseInt(s);
            return Math.max(0, v);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** 본사설정 > 영업일설정 목록 조회 */
    @GetMapping("/businessDaySettings")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> businessDaySettings() {
        HqApiConfig c = hqApiConfigRepository.findAll().stream().findFirst().orElse(null);
        String raw = c != null ? c.getBusinessDaySettingsJson() : null;
        List<Map<String, Object>> list = parseBusinessDaySettings(raw);
        enrichBusinessDayHolidayCounts(list);
        enrichBusinessDayHqDefaultFlags(c, list);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    /** 본사설정 영업일 목록에서 총본사 기준(메인 달력·HQ 기본)으로 지정할 프로필 선택 */
    @PostMapping("/businessDaySettings/setHqDefault")
    public ResponseEntity<ApiResponse<Map<String, Object>>> businessDaySettingsSetHqDefault(
            @RequestBody(required = false) Map<String, Object> body) {
        AppUser u = currentAppUser();
        if (!mayManageBusinessDaySettings(u)) {
            return ResponseEntity.ok(ApiResponse.fail("영업일 설정은 총본사(또는 시스템 관리자)만 변경할 수 있습니다.", "FORBIDDEN"));
        }
        String id = Optional.ofNullable(hqStr(body, "id")).orElse("").trim();
        if (id.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.fail("지정할 영업일 설정 ID가 필요합니다.", "VALIDATION"));
        }
        HqApiConfig c = hqApiConfigRepository.findAll().stream().findFirst().orElse(new HqApiConfig());
        List<Map<String, Object>> list = parseBusinessDaySettings(c.getBusinessDaySettingsJson());
        boolean found = list.stream().anyMatch(m -> id.equals(String.valueOf(m.getOrDefault("id", ""))));
        if (!found) {
            return ResponseEntity.ok(ApiResponse.fail("저장된 영업일 설정 목록에 없는 ID입니다.", "NOT_FOUND"));
        }
        c.setHqDefaultBusinessDayProfileId(id);
        hqApiConfigRepository.save(c);
        enrichBusinessDayHolidayCounts(list);
        enrichBusinessDayHqDefaultFlags(c, list);
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "success", true,
                "message", "총본사 기준 영업일로 지정되었습니다.",
                "hqDefaultBusinessDayProfileId", id,
                "list", list)));
    }

    /** 본사설정 > 영업일설정 저장(추가/수정/삭제) */
    @PostMapping("/businessDaySettings/save")
    public ResponseEntity<ApiResponse<Map<String, Object>>> businessDaySettingsSave(@RequestBody Map<String, Object> body) {
        AppUser u = currentAppUser();
        if (!mayManageBusinessDaySettings(u)) {
            return ResponseEntity.ok(ApiResponse.fail("영업일 설정은 총본사(또는 시스템 관리자)만 저장할 수 있습니다.", "FORBIDDEN"));
        }
        HqApiConfig c = hqApiConfigRepository.findAll().stream().findFirst().orElse(new HqApiConfig());
        List<Map<String, Object>> list = parseBusinessDaySettings(c.getBusinessDaySettingsJson());
        String mode = Optional.ofNullable(hqStr(body, "mode")).orElse("UPSERT").trim().toUpperCase(Locale.ROOT);
        String id = Optional.ofNullable(hqStr(body, "id")).orElse("").trim();
        String name = Optional.ofNullable(hqStr(body, "name")).orElse("").trim();
        String countryCode = Optional.ofNullable(hqStr(body, "countryCode")).orElse("KR").trim().toUpperCase(Locale.ROOT);
        String extraDates = Optional.ofNullable(hqStr(body, "businessHolidayExtraDates")).orElse("").trim();
        if (!Set.of("KR", "US", "JP", "TH", "CN", "GLOBAL").contains(countryCode)) {
            return ResponseEntity.ok(ApiResponse.fail("기준국가는 KR/US/JP/TH/CN/GLOBAL만 가능합니다.", "VALIDATION"));
        }
        if ("DELETE".equals(mode)) {
            if (id.isEmpty()) return ResponseEntity.ok(ApiResponse.fail("삭제할 ID가 필요합니다.", "VALIDATION"));
            final String deleteId = id;
            list = list.stream().filter(m -> !Objects.equals(String.valueOf(m.getOrDefault("id", "")), deleteId)).collect(Collectors.toList());
            if (deleteId.equals(String.valueOf(c.getHqDefaultBusinessDayProfileId() != null ? c.getHqDefaultBusinessDayProfileId() : "").trim())) {
                c.setHqDefaultBusinessDayProfileId(list.isEmpty() ? null : String.valueOf(list.get(0).getOrDefault("id", "")));
            }
            c.setBusinessDaySettingsJson(writeBusinessDaySettings(list));
            hqApiConfigRepository.save(c);
            enrichBusinessDayHolidayCounts(list);
            enrichBusinessDayHqDefaultFlags(c, list);
            return ResponseEntity.ok(ApiResponse.ok(Map.of("success", true, "message", "삭제되었습니다.", "list", list)));
        }
        if (name.isEmpty()) return ResponseEntity.ok(ApiResponse.fail("이름은 필수입니다.", "VALIDATION"));
        String originalIdFromClient = id;
        if (id.isEmpty()) id = UUID.randomUUID().toString();
        String finalId = id;
        for (Map<String, Object> m : list) {
            String mid = String.valueOf(m.getOrDefault("id", ""));
            String mn = String.valueOf(m.getOrDefault("name", ""));
            if (!mid.equals(finalId) && mn.equalsIgnoreCase(name)) {
                return ResponseEntity.ok(ApiResponse.fail("동일한 이름이 이미 있습니다.", "DUPLICATE"));
            }
        }
        List<Map<String, Object>> manualEntries = parseHolidayManualEntriesFromBody(body.get("holidayManualEntries"));
        String extraFromEntries = expandHolidayManualEntriesToDates(manualEntries);
        String mergedExtra = mergeHolidayDateLines(extraDates, extraFromEntries);

        String preservedCreatedBy = "";
        String preservedCreatedAt = "";
        String preservedUpdatedAt = "";
        for (Map<String, Object> ex : list) {
            if (Objects.equals(String.valueOf(ex.getOrDefault("id", "")), finalId)) {
                preservedCreatedBy = String.valueOf(ex.getOrDefault("createdBy", ""));
                preservedCreatedAt = String.valueOf(ex.getOrDefault("createdAt", ""));
                preservedUpdatedAt = String.valueOf(ex.getOrDefault("updatedAt", ""));
                break;
            }
        }
        boolean isNewProfile = originalIdFromClient.isEmpty();
        String actor = resolveCurrentLoginId();
        String createdByVal = isNewProfile ? actor : (preservedCreatedBy.isBlank() ? actor : preservedCreatedBy);
        String today = java.time.LocalDate.now().toString();
        String createdAtVal;
        if (isNewProfile) {
            createdAtVal = today;
        } else {
            if (preservedCreatedAt != null && !preservedCreatedAt.isBlank() && !"null".equalsIgnoreCase(preservedCreatedAt)) {
                createdAtVal = preservedCreatedAt;
            } else if (preservedUpdatedAt != null && !preservedUpdatedAt.isBlank() && !"null".equalsIgnoreCase(preservedUpdatedAt)) {
                createdAtVal = preservedUpdatedAt;
            } else {
                createdAtVal = today;
            }
        }

        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", id);
        row.put("name", name);
        row.put("countryCode", countryCode);
        row.put("businessHolidayExtraDates", mergedExtra);
        row.put("holidayManualEntries", manualEntries);
        row.put("createdBy", createdByVal);
        row.put("createdAt", createdAtVal);
        row.put("updatedAt", today);
        boolean updated = false;
        for (int i = 0; i < list.size(); i++) {
            if (Objects.equals(String.valueOf(list.get(i).getOrDefault("id", "")), id)) {
                list.set(i, row);
                updated = true;
                break;
            }
        }
        if (!updated) list.add(row);
        c.setBusinessDaySettingsJson(writeBusinessDaySettings(list));
        if (!StringUtils.hasText(c.getHqDefaultBusinessDayProfileId()) && !list.isEmpty()) {
            c.setHqDefaultBusinessDayProfileId(id);
        }
        hqApiConfigRepository.save(c);
        enrichBusinessDayHolidayCounts(list);
        enrichBusinessDayHqDefaultFlags(c, list);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("success", true, "message", "저장되었습니다.", "id", id, "list", list)));
    }

    private void enrichBusinessDayHqDefaultFlags(HqApiConfig c, List<Map<String, Object>> list) {
        if (list == null) return;
        String defId = c != null && c.getHqDefaultBusinessDayProfileId() != null
                ? c.getHqDefaultBusinessDayProfileId().trim() : "";
        if (defId.isEmpty() && !list.isEmpty()) {
            defId = String.valueOf(list.get(0).getOrDefault("id", "")).trim();
        }
        for (Map<String, Object> row : list) {
            String rid = String.valueOf(row.getOrDefault("id", "")).trim();
            row.put("hqDefaultYn", !defId.isEmpty() && defId.equals(rid) ? "Y" : "N");
        }
    }

    /** 저장된 비영업 일자 중 공식(토·일·해당국 프리셋 법정일) / 추가(그 외) / 총 — API 응답용 (DB JSON에는 넣지 않음) */
    private void enrichBusinessDayHolidayCounts(List<Map<String, Object>> list) {
        if (list == null || holidayPresetService == null) return;
        for (Map<String, Object> row : list) {
            attachHolidayKindCounts(row);
        }
    }

    private void attachHolidayKindCounts(Map<String, Object> row) {
        Set<String> totalSet = parseBizdayHolidayDateSet(String.valueOf(row.getOrDefault("businessHolidayExtraDates", "")));
        int total = totalSet.size();
        String cc = String.valueOf(row.getOrDefault("countryCode", "KR")).trim().toUpperCase(Locale.ROOT);
        Set<Integer> years = new TreeSet<>();
        for (String d : totalSet) {
            if (d == null || d.length() < 4) continue;
            try {
                years.add(Integer.parseInt(d.substring(0, 4)));
            } catch (NumberFormatException ignored) {
            }
        }
        Set<String> officialRef = new TreeSet<>();
        for (int y : years) {
            officialRef.addAll(holidayPresetService.officialHolidayDatesForProfile(y, cc));
        }
        int official = 0;
        for (String d : totalSet) {
            if (officialRef.contains(d)) {
                official++;
            }
        }
        int additional = total - official;
        row.put("holidayCountOfficial", official);
        row.put("holidayCountAdditional", Math.max(0, additional));
        row.put("holidayCountTotal", total);
    }

    private static Set<String> parseBizdayHolidayDateSet(String raw) {
        Set<String> set = new TreeSet<>();
        if (raw == null || raw.isBlank()) {
            return set;
        }
        for (String line : raw.split("\\r?\\n")) {
            String t = line.trim();
            if (t.matches("\\d{4}-\\d{2}-\\d{2}.*")) {
                set.add(t.substring(0, 10));
            }
        }
        return set;
    }

    private static String resolveCurrentLoginId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AppUser u && u.getUsername() != null) {
            return u.getUsername().trim();
        }
        if (auth != null && auth.getName() != null) {
            return auth.getName().trim();
        }
        return "";
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> parseHolidayManualEntriesFromBody(Object raw) {
        if (raw == null) return new ArrayList<>();
        try {
            var om = new com.fasterxml.jackson.databind.ObjectMapper();
            if (raw instanceof String s) {
                s = s.trim();
                if (s.isEmpty()) return new ArrayList<>();
                return om.readValue(s, new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {});
            }
            if (raw instanceof List<?> l) {
                List<Map<String, Object>> out = new ArrayList<>();
                for (Object o : l) {
                    if (o instanceof Map<?, ?> mm) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        mm.forEach((k, v) -> row.put(String.valueOf(k), v));
                        out.add(row);
                    }
                }
                return out;
            }
        } catch (Exception ignored) {
        }
        return new ArrayList<>();
    }

    private static String expandHolidayManualEntriesToDates(List<Map<String, Object>> entries) {
        if (entries == null || entries.isEmpty()) return "";
        Set<String> days = new TreeSet<>();
        for (Map<String, Object> e : entries) {
            String from = String.valueOf(e.getOrDefault("fromDate", "")).trim();
            String to = String.valueOf(e.getOrDefault("toDate", "")).trim();
            if (from.isEmpty()) continue;
            if (to.isEmpty()) to = from;
            try {
                LocalDate a = LocalDate.parse(from);
                LocalDate b = LocalDate.parse(to);
                if (b.isBefore(a)) {
                    LocalDate t = a;
                    a = b;
                    b = t;
                }
                for (LocalDate d = a; !d.isAfter(b); d = d.plusDays(1)) {
                    days.add(d.toString());
                }
            } catch (Exception ignored) {
            }
        }
        return String.join("\n", days);
    }

    private static String mergeHolidayDateLines(String a, String b) {
        Set<String> set = new TreeSet<>();
        for (String part : new String[] { a, b }) {
            if (part == null || part.isBlank()) continue;
            for (String line : part.split("\\r?\\n")) {
                String t = line.trim();
                if (t.matches("\\d{4}-\\d{2}-\\d{2}.*")) {
                    set.add(t.substring(0, 10));
                }
            }
        }
        return String.join("\n", set);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> parseBusinessDaySettings(String raw) {
        if (raw == null || raw.isBlank()) return new ArrayList<>();
        try {
            var om = new com.fasterxml.jackson.databind.ObjectMapper();
            Object parsed = om.readValue(raw, Object.class);
            if (!(parsed instanceof List<?> l)) return new ArrayList<>();
            List<Map<String, Object>> out = new ArrayList<>();
            for (Object it : l) {
                if (!(it instanceof Map<?, ?> mm)) continue;
                Map<String, Object> row = new LinkedHashMap<>();
                Object idVal = mm.get("id");
                Object nameVal = mm.get("name");
                Object ccVal = mm.get("countryCode");
                Object extraVal = mm.get("businessHolidayExtraDates");
                Object updVal = mm.get("updatedAt");
                Object createdByVal = mm.get("createdBy");
                Object createdAtVal = mm.get("createdAt");
                row.put("id", idVal == null ? "" : String.valueOf(idVal));
                row.put("name", nameVal == null ? "" : String.valueOf(nameVal));
                row.put("countryCode", ccVal == null ? "KR" : String.valueOf(ccVal));
                row.put("businessHolidayExtraDates", extraVal == null ? "" : String.valueOf(extraVal));
                row.put("updatedAt", updVal == null ? "" : String.valueOf(updVal));
                row.put("createdBy", createdByVal == null ? "" : String.valueOf(createdByVal));
                row.put("createdAt", createdAtVal == null ? "" : String.valueOf(createdAtVal));
                List<Map<String, Object>> manual = extractHolidayManualEntries(mm.get("holidayManualEntries"));
                if (manual.isEmpty()) {
                    manual = migrateExtraDatesLinesToEntries(String.valueOf(row.get("businessHolidayExtraDates")));
                }
                row.put("holidayManualEntries", manual);
                out.add(row);
            }
            return out;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private String writeBusinessDaySettings(List<Map<String, Object>> list) {
        try {
            var om = new com.fasterxml.jackson.databind.ObjectMapper();
            return om.writeValueAsString(list == null ? List.of() : list);
        } catch (Exception e) {
            return "[]";
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> extractHolidayManualEntries(Object raw) {
        if (raw == null) return new ArrayList<>();
        if (raw instanceof List<?> l) {
            List<Map<String, Object>> out = new ArrayList<>();
            for (Object o : l) {
                if (o instanceof Map<?, ?> mm) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    mm.forEach((k, v) -> row.put(String.valueOf(k), v));
                    out.add(row);
                }
            }
            return out;
        }
        if (raw instanceof String s && !s.isBlank()) {
            try {
                var om = new com.fasterxml.jackson.databind.ObjectMapper();
                return om.readValue(s.trim(), new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {});
            } catch (Exception ignored) {
            }
        }
        return new ArrayList<>();
    }

    private static List<Map<String, Object>> migrateExtraDatesLinesToEntries(String extra) {
        List<Map<String, Object>> out = new ArrayList<>();
        if (extra == null || extra.isBlank()) return out;
        for (String line : extra.split("\\r?\\n")) {
            String t = line.trim();
            if (t.length() >= 10 && t.substring(0, 10).matches("\\d{4}-\\d{2}-\\d{2}")) {
                String day = t.substring(0, 10);
                Map<String, Object> e = new LinkedHashMap<>();
                e.put("fromDate", day);
                e.put("toDate", day);
                e.put("holidayKind", "공휴일");
                e.put("note", "");
                out.add(e);
            }
        }
        return out;
    }

    /** 태블릿설정 — 태블릿 모드에서 조직 단계별로 노출할 태블릿 전용 메뉴(URL) */
    @GetMapping("/opsModeMng")
    public ResponseEntity<ApiResponse<Map<String, Object>>> opsModeMng() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u)) {
            return ResponseEntity.ok(ApiResponse.fail("로그인이 필요합니다.", "FORBIDDEN"));
        }
        if (!orgTabletMenuService.mayOpenOpsModeMng(u)) {
            return ResponseEntity.ok(ApiResponse.fail("이 메뉴를 열 권한이 없습니다.", "FORBIDDEN"));
        }
        Map<String, Object> payload = new java.util.LinkedHashMap<>(orgTabletMenuService.buildOpsModeMngPayload());
        payload.put("canSaveMatrix", orgTabletMenuService.maySaveTabletMatrix(u));
        return ResponseEntity.ok(ApiResponse.ok(payload));
    }

    @PostMapping("/opsModeMng/save")
    @SuppressWarnings("unchecked")
    public ResponseEntity<ApiResponse<Map<String, Object>>> opsModeMngSave(@RequestBody Map<String, Object> body) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u)) {
            return ResponseEntity.ok(ApiResponse.fail("로그인이 필요합니다.", "FORBIDDEN"));
        }
        if (!orgTabletMenuService.maySaveTabletMatrix(u)) {
            return ResponseEntity.ok(ApiResponse.fail("태블릿 메뉴 매트릭스는 총본사(또는 시스템 관리자)만 저장할 수 있습니다.", "FORBIDDEN"));
        }
        try {
            Object raw = body != null ? body.get("matrix") : null;
            if (!(raw instanceof Map)) {
                return ResponseEntity.ok(ApiResponse.fail("matrix 형식이 올바르지 않습니다.", "VALIDATION"));
            }
            Map<String, Map<String, String>> matrix = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : ((Map<?, ?>) raw).entrySet()) {
                String orgLv = e.getKey() != null ? e.getKey().toString() : "";
                if (!(e.getValue() instanceof Map<?, ?> sub)) continue;
                Map<String, String> pages = new LinkedHashMap<>();
                for (Map.Entry<?, ?> pe : sub.entrySet()) {
                    pages.put(String.valueOf(pe.getKey()), pe.getValue() != null ? pe.getValue().toString() : "");
                }
                matrix.put(orgLv, pages);
            }
            orgTabletMenuService.saveTabletMatrix(matrix);
            Map<String, Object> saved = new java.util.LinkedHashMap<>(orgTabletMenuService.buildOpsModeMngPayload());
            saved.put("canSaveMatrix", orgTabletMenuService.maySaveTabletMatrix(u));
            return ResponseEntity.ok(ApiResponse.ok(saved));
        } catch (Exception ex) {
            return ResponseEntity.ok(ApiResponse.fail(ex.getMessage() != null ? ex.getMessage() : "저장 실패", "ERROR"));
        }
    }

    /** 4. 조직별 페이지/기능 접근 권한 세팅 — 총본사(HEADQUARTERS)·ADMIN: 전체, 본사·총판: 담당자 권한그룹만 */
    @GetMapping("/permissionMng")
    public ResponseEntity<ApiResponse<Map<String, Object>>> permissionMng() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u)) {
            return ResponseEntity.ok(ApiResponse.fail("로그인이 필요합니다.", "FORBIDDEN"));
        }
        if (!mayOpenPermissionScreen(u)) {
            return ResponseEntity.ok(ApiResponse.fail("이 메뉴를 열 권한이 없습니다.", "FORBIDDEN"));
        }
        return ResponseEntity.ok(ApiResponse.ok(orgPagePermissionService.buildPermissionMngPayload(u)));
    }

    @PostMapping("/permissionMng/save")
    @SuppressWarnings("unchecked")
    public ResponseEntity<ApiResponse<Map<String, Object>>> permissionMngSave(@RequestBody Map<String, Object> body) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u)) {
            return ResponseEntity.ok(ApiResponse.fail("로그인이 필요합니다.", "FORBIDDEN"));
        }
        if (!maySaveOrgLevelMatrix(u)) {
            return ResponseEntity.ok(ApiResponse.fail("조직 단계별 기본 권한은 총본사(또는 시스템 관리자)만 저장할 수 있습니다.", "FORBIDDEN"));
        }
        try {
            Object raw = body != null ? body.get("matrix") : null;
            if (!(raw instanceof Map)) {
                return ResponseEntity.ok(ApiResponse.fail("matrix 형식이 올바르지 않습니다.", "VALIDATION"));
            }
            Map<String, Map<String, String>> matrix = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : ((Map<?, ?>) raw).entrySet()) {
                String orgLv = e.getKey() != null ? e.getKey().toString() : "";
                if (!(e.getValue() instanceof Map<?, ?> sub)) continue;
                Map<String, String> pages = new LinkedHashMap<>();
                for (Map.Entry<?, ?> pe : sub.entrySet()) {
                    pages.put(String.valueOf(pe.getKey()), pe.getValue() != null ? pe.getValue().toString() : "");
                }
                matrix.put(orgLv, pages);
            }
            orgPagePermissionService.saveMatrix(matrix);
            Object payFollowRaw = body != null ? body.get("payFollowLevelCaps") : null;
            if (payFollowRaw instanceof Map<?, ?> payFollowMap) {
                payFollowPolicyService.saveLevelCapsFromClient(payFollowMap);
            }
            return ResponseEntity.ok(ApiResponse.ok(orgPagePermissionService.buildPermissionMngPayload(u)));
        } catch (Exception ex) {
            return ResponseEntity.ok(ApiResponse.fail(ex.getMessage() != null ? ex.getMessage() : "저장 실패", "ERROR"));
        }
    }

    /** 개별 조직(총본사~가맹점) 권한 조회 — 단계 기본·최종·담당자(권한그룹)별 매트릭스 포함 */
    @GetMapping("/orgUnitPermission")
    public ResponseEntity<ApiResponse<Map<String, Object>>> orgUnitPermission(@RequestParam Long orgUnitId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u)) {
            return ResponseEntity.ok(ApiResponse.fail("로그인이 필요합니다.", "FORBIDDEN"));
        }
        if (!mayInspectOrgUnitPermission(u, orgUnitId)) {
            return ResponseEntity.ok(ApiResponse.fail("해당 조직 권한을 조회할 수 없습니다.", "FORBIDDEN"));
        }
        try {
            return ResponseEntity.ok(ApiResponse.ok(orgPagePermissionService.buildOrgUnitPermissionPayload(orgUnitId)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "VALIDATION"));
        }
    }

    /** 개별 조직 권한 저장 (단계 기본 따름 / 개별 설정) — 총본사·ADMIN만 */
    @PostMapping("/orgUnitPermission/save")
    @SuppressWarnings("unchecked")
    public ResponseEntity<ApiResponse<Map<String, Object>>> orgUnitPermissionSave(@RequestBody Map<String, Object> body) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u)) {
            return ResponseEntity.ok(ApiResponse.fail("로그인이 필요합니다.", "FORBIDDEN"));
        }
        if (!maySaveOrgUnitCustomPermission(u)) {
            return ResponseEntity.ok(ApiResponse.fail("개별 조직 권한은 총본사(또는 시스템 관리자)만 저장할 수 있습니다.", "FORBIDDEN"));
        }
        try {
            Object idObj = body != null ? body.get("orgUnitId") : null;
            if (idObj == null) {
                return ResponseEntity.ok(ApiResponse.fail("orgUnitId가 필요합니다.", "VALIDATION"));
            }
            long orgUnitId = Long.parseLong(idObj.toString().trim());
            String mode = body != null && body.get("mode") != null ? body.get("mode").toString() : OrgPagePermissionService.MODE_LEVEL_DEFAULT;
            Map<String, String> pages = new LinkedHashMap<>();
            Object rawPages = body != null ? body.get("pages") : null;
            if (rawPages instanceof Map<?, ?> rm) {
                for (Map.Entry<?, ?> pe : rm.entrySet()) {
                    pages.put(String.valueOf(pe.getKey()), pe.getValue() != null ? pe.getValue().toString() : "");
                }
            }
            orgPagePermissionService.saveOrgUnitPermission(orgUnitId, mode, pages);
            return ResponseEntity.ok(ApiResponse.ok(orgPagePermissionService.buildOrgUnitPermissionPayload(orgUnitId)));
        } catch (NumberFormatException e) {
            return ResponseEntity.ok(ApiResponse.fail("orgUnitId 형식이 올바르지 않습니다.", "VALIDATION"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "VALIDATION"));
        } catch (Exception ex) {
            return ResponseEntity.ok(ApiResponse.fail(ex.getMessage() != null ? ex.getMessage() : "저장 실패", "ERROR"));
        }
    }

    /**
     * 담당자 권한그룹(관리/운영/정산/기술)별 메뉴 권한 저장 — 본사·총판·총본사는 자기 조직만, ADMIN은 전체.
     */
    @PostMapping("/orgUnitAssistantPermission/save")
    @SuppressWarnings("unchecked")
    public ResponseEntity<ApiResponse<Map<String, Object>>> orgUnitAssistantPermissionSave(@RequestBody Map<String, Object> body) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u)) {
            return ResponseEntity.ok(ApiResponse.fail("로그인이 필요합니다.", "FORBIDDEN"));
        }
        try {
            Object idObj = body != null ? body.get("orgUnitId") : null;
            if (idObj == null) {
                return ResponseEntity.ok(ApiResponse.fail("orgUnitId가 필요합니다.", "VALIDATION"));
            }
            long orgUnitId = Long.parseLong(idObj.toString().trim());
            if (!maySaveAssistantOrgPermission(u, orgUnitId)) {
                return ResponseEntity.ok(ApiResponse.fail("담당자 권한그룹 설정을 저장할 수 없습니다.", "FORBIDDEN"));
            }
            Object rawMatrix = body != null ? body.get("matrix") : null;
            Map<String, Map<String, String>> matrix = new LinkedHashMap<>();
            if (rawMatrix instanceof Map<?, ?> rm) {
                for (Map.Entry<?, ?> e : rm.entrySet()) {
                    String role = e.getKey() != null ? e.getKey().toString() : "";
                    if (!(e.getValue() instanceof Map<?, ?> sub)) {
                        continue;
                    }
                    Map<String, String> pages = new LinkedHashMap<>();
                    for (Map.Entry<?, ?> pe : sub.entrySet()) {
                        pages.put(String.valueOf(pe.getKey()), pe.getValue() != null ? pe.getValue().toString() : "");
                    }
                    matrix.put(role, pages);
                }
            }
            orgPagePermissionService.saveOrgUnitAssistantPermission(orgUnitId, matrix);
            return ResponseEntity.ok(ApiResponse.ok(orgPagePermissionService.buildOrgUnitPermissionPayload(orgUnitId)));
        } catch (NumberFormatException e) {
            return ResponseEntity.ok(ApiResponse.fail("orgUnitId 형식이 올바르지 않습니다.", "VALIDATION"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "VALIDATION"));
        } catch (Exception ex) {
            return ResponseEntity.ok(ApiResponse.fail(ex.getMessage() != null ? ex.getMessage() : "저장 실패", "ERROR"));
        }
    }

    private static AppUser currentAppUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AppUser u) {
            return u;
        }
        return null;
    }

    /** 본사설정 > 영업일설정 화면·저장 — 총본사·ADMIN만 */
    private boolean mayManageBusinessDaySettings(AppUser u) {
        if (u == null) {
            return false;
        }
        if ("ADMIN".equalsIgnoreCase(u.getRole())) {
            return true;
        }
        Map<String, Object> org = authService.getOrgInfo(u.getUsername());
        if (org == null) {
            return false;
        }
        return "HEADQUARTERS".equals(String.valueOf(org.getOrDefault("orgLevel", "")).trim().toUpperCase(Locale.ROOT));
    }

    private boolean mayOpenPermissionScreen(AppUser u) {
        if (u == null) {
            return false;
        }
        if ("ADMIN".equalsIgnoreCase(u.getRole())) {
            return true;
        }
        Map<String, Object> org = authService.getOrgInfo(u.getUsername());
        if (org == null) {
            return false;
        }
        String ol = String.valueOf(org.getOrDefault("orgLevel", "")).trim().toUpperCase(Locale.ROOT);
        return "HEADQUARTERS".equals(ol) || "REGIONAL".equals(ol) || "MASTER_DIST".equals(ol);
    }

    private boolean maySaveOrgLevelMatrix(AppUser u) {
        if (u == null) {
            return false;
        }
        if ("ADMIN".equalsIgnoreCase(u.getRole())) {
            return true;
        }
        Map<String, Object> org = authService.getOrgInfo(u.getUsername());
        if (org == null) {
            return false;
        }
        return "HEADQUARTERS".equals(String.valueOf(org.getOrDefault("orgLevel", "")).trim().toUpperCase(Locale.ROOT));
    }

    private boolean maySaveOrgUnitCustomPermission(AppUser u) {
        return maySaveOrgLevelMatrix(u);
    }

    private boolean mayInspectOrgUnitPermission(AppUser u, long orgUnitId) {
        if (u == null) {
            return false;
        }
        if ("ADMIN".equalsIgnoreCase(u.getRole())) {
            return true;
        }
        Map<String, Object> org = authService.getOrgInfo(u.getUsername());
        if (org == null) {
            return false;
        }
        String ol = String.valueOf(org.getOrDefault("orgLevel", "")).trim().toUpperCase(Locale.ROOT);
        if ("HEADQUARTERS".equals(ol)) {
            return true;
        }
        if ("REGIONAL".equals(ol) || "MASTER_DIST".equals(ol)) {
            Object idObj = org.get("orgUnitId");
            if (idObj == null) {
                return false;
            }
            try {
                return orgUnitId == Long.parseLong(idObj.toString().trim());
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return false;
    }

    private boolean maySaveAssistantOrgPermission(AppUser u, long orgUnitId) {
        if (u == null) {
            return false;
        }
        if ("ADMIN".equalsIgnoreCase(u.getRole())) {
            return true;
        }
        Map<String, Object> org = authService.getOrgInfo(u.getUsername());
        if (org == null) {
            return false;
        }
        String ol = String.valueOf(org.getOrDefault("orgLevel", "")).trim().toUpperCase(Locale.ROOT);
        if (!"HEADQUARTERS".equals(ol) && !"REGIONAL".equals(ol) && !"MASTER_DIST".equals(ol)) {
            return false;
        }
        Object idObj = org.get("orgUnitId");
        if (idObj == null) {
            return false;
        }
        try {
            return orgUnitId == Long.parseLong(idObj.toString().trim());
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
