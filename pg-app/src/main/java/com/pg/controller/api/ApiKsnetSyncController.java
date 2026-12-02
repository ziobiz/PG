package com.pg.controller.api;

import com.pg.api.ApiResponse;
import com.pg.entity.AppUser;
import com.pg.service.KsnetExternalCancelSyncService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 관리자 전용 — KSNET 관리자에서 이미 취소된 거래를 ICOPAY 상태(무효 40)에 동기화.
 * KSNET 취소 API 는 호출하지 않는다. ADMIN 역할만 호출 가능.
 */
@RestController
@RequestMapping(value = "/api/admin/ksnet", produces = "application/json")
public class ApiKsnetSyncController {

    private final KsnetExternalCancelSyncService ksnetExternalCancelSyncService;

    public ApiKsnetSyncController(KsnetExternalCancelSyncService ksnetExternalCancelSyncService) {
        this.ksnetExternalCancelSyncService = ksnetExternalCancelSyncService;
    }

    @PostMapping(value = "/sync-void", consumes = "application/json")
    public ResponseEntity<ApiResponse<Map<String, Object>>> syncVoid(
            @RequestBody Map<String, String> body, Authentication auth) {
        if (!admin(auth)) {
            return ResponseEntity.ok(ApiResponse.fail("관리자 전용입니다.", "FORBIDDEN"));
        }
        try {
            String trnId = body != null ? body.get("trnId") : null;
            String reason = body != null ? body.get("reason") : null;
            AppUser user = (AppUser) auth.getPrincipal();
            return ResponseEntity.ok(ApiResponse.ok(
                    ksnetExternalCancelSyncService.syncVoid(user, trnId, reason)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "VALIDATION"));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "FORBIDDEN"));
        }
    }

    private static boolean admin(Authentication a) {
        return a != null && a.getPrincipal() instanceof AppUser u && "ADMIN".equalsIgnoreCase(u.getRole());
    }
}
