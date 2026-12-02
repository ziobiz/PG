package com.pg.controller.api;

import com.pg.api.ApiResponse;
import com.pg.entity.AppUser;
import com.pg.service.KsnetCardEnrichService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 관리자 진단 전용 — KSNET 대사(거래조회) 원문 응답 확인. 취소 행 구분 필드 확인용.
 * ADMIN 역할만 호출 가능. 진단 후 제거 또는 유지 여부는 운영 판단.
 */
@RestController
@RequestMapping(value = "/api/admin/ksnet", produces = "application/json")
public class ApiKsnetDiagController {

    private final KsnetCardEnrichService ksnetCardEnrichService;

    public ApiKsnetDiagController(KsnetCardEnrichService ksnetCardEnrichService) {
        this.ksnetCardEnrichService = ksnetCardEnrichService;
    }

    @GetMapping("/trade-raw")
    public ResponseEntity<ApiResponse<Map<String, Object>>> tradeRaw(
            @RequestParam String tid, Authentication auth) {
        if (!admin(auth)) {
            return ResponseEntity.ok(ApiResponse.fail("관리자 전용입니다.", "FORBIDDEN"));
        }
        return ResponseEntity.ok(ApiResponse.ok(ksnetCardEnrichService.diagTradeRaw(tid)));
    }

    private static boolean admin(Authentication a) {
        return a != null && a.getPrincipal() instanceof AppUser u && "ADMIN".equalsIgnoreCase(u.getRole());
    }
}
