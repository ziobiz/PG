package com.pg.controller.api;

import com.pg.api.ApiResponse;
import com.pg.repository.OrgUnitRepository;
import com.pg.service.OmisePaymentService;
import com.pg.service.OmiseSaleRecordService;
import com.pg.service.OrgServiceUseService;
import com.pg.urlpay.UrlPaySaleDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Omise 공개 결제 API — sale·checkout-context·3DS 복귀. */
@RestController
@RequestMapping("/api/pay/omise")
public class ApiOmisePayController {

    private final OmisePaymentService omisePaymentService;
    private final OmiseSaleRecordService omiseSaleRecordService;
    private final UrlPaySaleDispatcher urlPaySaleDispatcher;
    private final OrgUnitRepository orgUnitRepository;
    private final OrgServiceUseService orgServiceUseService;

    public ApiOmisePayController(OmisePaymentService omisePaymentService,
                                 OmiseSaleRecordService omiseSaleRecordService,
                                 UrlPaySaleDispatcher urlPaySaleDispatcher,
                                 OrgUnitRepository orgUnitRepository,
                                 OrgServiceUseService orgServiceUseService) {
        this.omisePaymentService = omisePaymentService;
        this.omiseSaleRecordService = omiseSaleRecordService;
        this.urlPaySaleDispatcher = urlPaySaleDispatcher;
        this.orgUnitRepository = orgUnitRepository;
        this.orgServiceUseService = orgServiceUseService;
    }

    @GetMapping(value = "/checkout-context", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkoutContext(
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) String compId,
            HttpServletRequest request) {
        Long orgUnitId = resolveOrg(merchantId, compId);
        if (orgUnitId == null) {
            return ResponseEntity.ok(ApiResponse.fail("가맹점을 찾을 수 없습니다.", "NOT_FOUND"));
        }
        if (!orgServiceUseService.isOrgServiceActive(orgUnitId)) {
            return ResponseEntity.ok(ApiResponse.fail(OrgServiceUseService.MSG_ORG_SERVICE_DISABLED, "ORG_DISABLED"));
        }
        try {
            return ResponseEntity.ok(ApiResponse.ok(omisePaymentService.checkoutContext(orgUnitId, request)));
        } catch (IllegalStateException e) {
            if ("OMISE_URL_NOT_CONFIGURED".equals(e.getMessage())) {
                return ResponseEntity.ok(ApiResponse.fail(
                        "이 가맹점은 Omise URL 결제 운영 바인딩이 없습니다.", "URL_PAY_ROUTE_NOT_CONFIGURED"));
            }
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "URL_PAY_ROUTE_NOT_CONFIGURED"));
        }
    }

    @PostMapping(value = "/sale", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Map<String, Object>>> sale(
            @RequestBody Map<String, Object> body,
            HttpServletRequest request) {
        Long orgUnitId = resolveOrg(null, body != null ? str(body.get("compId")) : null);
        if (orgUnitId == null && body != null && body.get("merchantId") != null) {
            try {
                orgUnitId = Long.parseLong(String.valueOf(body.get("merchantId")).trim());
            } catch (NumberFormatException ignored) {
            }
        }
        if (orgUnitId == null) {
            return ResponseEntity.ok(ApiResponse.fail("가맹점을 찾을 수 없습니다.", "NOT_FOUND"));
        }
        String clientIp = request.getRemoteAddr();
        Map<String, Object> result = urlPaySaleDispatcher.executeSale(orgUnitId, body, request, clientIp);
        boolean ok = Boolean.TRUE.equals(result.get("success"));
        if (ok) {
            @SuppressWarnings("unchecked")
            Map<String, Object> data = result.get("data") instanceof Map<?, ?> m
                    ? (Map<String, Object>) m
                    : result;
            return ResponseEntity.ok(ApiResponse.ok(data));
        }
        return ResponseEntity.ok(ApiResponse.fail(
                String.valueOf(result.getOrDefault("message", "결제 실패")),
                String.valueOf(result.getOrDefault("errorCode", "SALE_FAILED"))));
    }

    @GetMapping(value = "/resolve-return", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Map<String, Object>>> resolveReturn(
            @RequestParam(required = false) String rt) {
        Map<String, Object> result = omisePaymentService.resolveHostedReturn(rt);
        if (!Boolean.TRUE.equals(result.get("success"))) {
            return ResponseEntity.ok(ApiResponse.fail(
                    String.valueOf(result.getOrDefault("message", "복귀 정보를 확인할 수 없습니다.")),
                    String.valueOf(result.getOrDefault("errorCode", "INVALID_RETURN_TOKEN"))));
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> data = result.get("data") instanceof Map<?, ?> map
                ? (Map<String, Object>) map
                : result;
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    @PostMapping(value = "/complete-return", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Map<String, Object>>> completeReturn(
            @RequestBody Map<String, Object> body) {
        String compId = body != null ? str(body.get("compId")) : "";
        String orderNo = body != null ? str(body.get("orderNo")) : "";
        String chargeId = body != null ? str(body.get("chargeId")) : "";
        Long orgUnitId = resolveOrg(null, compId);
        if (orgUnitId == null) {
            return ResponseEntity.ok(ApiResponse.fail("가맹점을 찾을 수 없습니다.", "NOT_FOUND"));
        }
        Map<String, Object> result = omisePaymentService.completeReturn(orgUnitId, orderNo, chargeId);
        if (Boolean.TRUE.equals(result.get("success"))) {
            @SuppressWarnings("unchecked")
            Map<String, Object> data = result.get("data") instanceof Map<?, ?> m
                    ? (Map<String, Object>) m
                    : result;
            return ResponseEntity.ok(ApiResponse.ok(data));
        }
        return ResponseEntity.ok(ApiResponse.fail(
                String.valueOf(result.getOrDefault("message", "복귀 처리 실패")),
                String.valueOf(result.getOrDefault("errorCode", "OMISE_RETURN"))));
    }

    @GetMapping(value = "/order-lookup", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> orderLookup(
            @RequestParam(required = false) String order,
            @RequestParam(required = false) String orderNo) {
        String q = order != null && !order.isBlank() ? order.trim() : (orderNo != null ? orderNo.trim() : "");
        Map<String, Object> m = omiseSaleRecordService.lookupCompIdForNoti(q);
        HttpHeaders headers = new HttpHeaders();
        String compId = m.get("compId") != null ? String.valueOf(m.get("compId")).trim() : "";
        String on = m.get("orderNo") != null ? String.valueOf(m.get("orderNo")).trim() : "";
        if (!compId.isBlank()) {
            headers.add("X-Icopay-Comp-Id", compId);
        }
        if (!on.isBlank()) {
            headers.add("X-Icopay-Order-No", on);
        }
        if (!Boolean.TRUE.equals(m.get("success"))) {
            String code = m.get("errorCode") != null ? String.valueOf(m.get("errorCode")) : "NOT_FOUND";
            String msg = m.get("message") != null ? String.valueOf(m.get("message")) : "not found";
            return ResponseEntity.ok().headers(headers).body(ApiResponse.fail(msg, code));
        }
        return ResponseEntity.ok().headers(headers).body(ApiResponse.ok(m));
    }

    @GetMapping(value = "/noti-urls", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Map<String, String>>> notiUrls() {
        return ResponseEntity.ok(ApiResponse.ok(omisePaymentService.publicNotiIngressUrls()));
    }

    private Long resolveOrg(Long merchantId, String compId) {
        if (merchantId != null) {
            return merchantId;
        }
        if (compId != null && !compId.isBlank()) {
            return orgUnitRepository.findByCode(compId.trim()).map(o -> o.getId()).orElse(null);
        }
        return null;
    }

    private static String str(Object v) {
        return v == null ? "" : String.valueOf(v).trim();
    }
}
