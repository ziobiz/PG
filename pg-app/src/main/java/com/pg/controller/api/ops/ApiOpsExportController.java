package com.pg.controller.api.ops;

import com.pg.service.HqIssuedApiService;
import com.pg.service.ops.OpsExportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ON(on.icopay.net) 본사정산 사이트용 읽기 전용 Export API.
 * 세션 HQ API와 분리. Bearer 토큰은 본사 발급 API(DB) 우선, 없으면 {@code OPS_SYNC_TOKEN}.
 * additive — NOTI 무관.
 */
@RestController
@RequestMapping(value = "/api/ops/export/v1", produces = "application/json")
public class ApiOpsExportController {

    private final OpsExportService opsExportService;
    private final HqIssuedApiService hqIssuedApiService;

    public ApiOpsExportController(OpsExportService opsExportService, HqIssuedApiService hqIssuedApiService) {
        this.opsExportService = opsExportService;
        this.hqIssuedApiService = hqIssuedApiService;
    }

    private boolean authorized(String authorization) {
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            return false;
        }
        String token = authorization.substring("Bearer ".length()).trim();
        return hqIssuedApiService.matchesOpsExportToken(token);
    }

    private ResponseEntity<Map<String, Object>> unauthorized() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", false);
        body.put("error", "unauthorized");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    private ResponseEntity<Map<String, Object>> badRequest(String code) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", false);
        body.put("error", code);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    private Map<String, Object> envelope(List<?> items) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("exportedAt", Instant.now().toString());
        body.put("cursor", null);
        body.put("items", items);
        return body;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("service", "icopay-ops-export");
        body.put("exportedAt", Instant.now().toString());
        return ResponseEntity.ok(body);
    }

    @GetMapping("/psps")
    public ResponseEntity<Map<String, Object>> psps(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        return ResponseEntity.ok(envelope(opsExportService.listPsps()));
    }

    @GetMapping("/orgs")
    public ResponseEntity<Map<String, Object>> orgs(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "updatedSince", required = false) String updatedSince) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        return ResponseEntity.ok(envelope(opsExportService.listOrgs(updatedSince)));
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> users(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "updatedSince", required = false) String updatedSince) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        return ResponseEntity.ok(envelope(opsExportService.listUsers(updatedSince)));
    }

    @GetMapping("/transactions/daily")
    public ResponseEntity<Map<String, Object>> dailyTxns(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam("from") String from,
            @RequestParam("to") String to,
            @RequestParam(value = "psp", required = false) String psp,
            @RequestParam(value = "currency", required = false) String currency,
            @RequestParam(value = "customerNames", required = false) String customerNames) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        return ResponseEntity.ok(envelope(
                opsExportService.listDailyTransactions(from, to, psp, currency, customerNames)));
    }

    /**
     * 결제일·PSP 등 조건의 건별 결제 내역(읽기 전용). ON 정산내역 더블클릭 상세용.
     * {@code totalCount}는 필터 적용 후 전체 건수, {@code items}는 page·size 페이지.
     */
    @GetMapping("/transactions/payments")
    public ResponseEntity<Map<String, Object>> paymentTxns(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam("paymentDate") String paymentDate,
            @RequestParam("psp") String psp,
            @RequestParam(value = "remittanceCode", required = false) String remittanceCode,
            @RequestParam(value = "merchantCode", required = false) String merchantCode,
            @RequestParam(value = "currency", required = false) String currency,
            @RequestParam(value = "customerNames", required = false) String customerNames,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "500") int size) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        LocalDate day = OpsExportService.parseDateOrNull(paymentDate);
        if (day == null) {
            return badRequest("invalid_payment_date");
        }
        if (!StringUtils.hasText(psp)) {
            return badRequest("psp_required");
        }
        OpsExportService.PaymentTxnPage result = opsExportService.listPaymentTransactions(
                day, psp, remittanceCode, merchantCode, currency, customerNames, page, size);
        Map<String, Object> body = envelope(result.items());
        body.put("totalCount", result.totalCount());
        return ResponseEntity.ok(body);
    }

    /** 샌드박스·테스트 고객명 거래. 정산 집계에서 제외하고 ON 예외 거래 등록에 쓴다. */
    @GetMapping("/transactions/excluded")
    public ResponseEntity<Map<String, Object>> excludedTxns(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam("from") String from,
            @RequestParam("to") String to,
            @RequestParam(value = "customerNames", required = false) String customerNames) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        return ResponseEntity.ok(envelope(
                opsExportService.listExcludedTransactions(from, to, customerNames)));
    }

    @GetMapping("/fee-schedules")
    public ResponseEntity<Map<String, Object>> feeSchedules(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "psp", required = false) String psp,
            @RequestParam(value = "asOf", required = false) String asOf) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        return ResponseEntity.ok(envelope(opsExportService.listFeeSchedules(psp, asOf)));
    }

    /** 가맹점별 적용 수수료(선택 본사정책명·차지백·전체 요율) */
    @GetMapping("/merchant-fees")
    public ResponseEntity<Map<String, Object>> merchantFees(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        return ResponseEntity.ok(envelope(opsExportService.listMerchantFees()));
    }

    /** 본사 가맹점수수료 정책 템플릿(DEFAULT / HQPOL) */
    @GetMapping("/hq-fee-policies")
    public ResponseEntity<Map<String, Object>> hqFeePolicies(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        return ResponseEntity.ok(envelope(opsExportService.listHqFeePolicies()));
    }

    /** 가맹별 정산주기·영업일 프로필 메타 */
    @GetMapping("/merchant-settlement-meta")
    public ResponseEntity<Map<String, Object>> merchantSettlementMeta(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        return ResponseEntity.ok(envelope(opsExportService.listMerchantSettlementMeta()));
    }

    /** 기간별 가맹 비영업일(공휴·추가휴일, 주말 제외) */
    @GetMapping("/merchant-non-business-dates")
    public ResponseEntity<Map<String, Object>> merchantNonBusinessDates(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "from", required = false) String from,
            @RequestParam(value = "to", required = false) String to,
            @RequestParam(value = "merchantCode", required = false) String merchantCode,
            @RequestParam(value = "masterDistCode", required = false) String masterDistCode) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        if (!OpsExportService.isValidDateRange(from, to)) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("ok", false);
            body.put("error", "invalid_date_range");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }
        return ResponseEntity.ok(envelope(
                opsExportService.listMerchantNonBusinessDates(from, to, merchantCode, masterDistCode)));
    }

    /** 본사 영업일 프로필 참조 목록 */
    @GetMapping("/business-day-profiles")
    public ResponseEntity<Map<String, Object>> businessDayProfiles(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (!authorized(authorization)) {
            return unauthorized();
        }
        return ResponseEntity.ok(envelope(opsExportService.listBusinessDayProfiles()));
    }
}
