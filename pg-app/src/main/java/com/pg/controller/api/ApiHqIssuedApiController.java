package com.pg.controller.api;

import com.pg.api.ApiResponse;
import com.pg.entity.AppUser;
import com.pg.entity.OrgLevel;
import com.pg.service.AuthService;
import com.pg.service.CompService;
import com.pg.service.HqIssuedApiService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 연동·배포 — 본사 발급 API (총본사·본사·ADMIN).
 */
@RestController
@RequestMapping(value = "/api/hq/issuedApi", produces = "application/json")
public class ApiHqIssuedApiController {

    private final HqIssuedApiService service;
    private final AuthService authService;
    private final CompService compService;

    public ApiHqIssuedApiController(HqIssuedApiService service, AuthService authService, CompService compService) {
        this.service = service;
        this.authService = authService;
        this.compService = compService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> bootstrap() {
        try {
            assertHqViewer();
            return ResponseEntity.ok(ApiResponse.ok(service.bootstrap()));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "FORBIDDEN"));
        }
    }

    @PostMapping("/reveal")
    public ResponseEntity<ApiResponse<Map<String, Object>>> reveal(@RequestBody(required = false) Map<String, Object> body) {
        try {
            assertHqEditor();
            String apiCd = body != null && body.get("apiCd") != null ? body.get("apiCd").toString() : HqIssuedApiService.API_OPS_EXPORT;
            return ResponseEntity.ok(ApiResponse.ok(service.reveal(apiCd)));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "VALIDATION"));
        }
    }

    @PostMapping("/issue")
    public ResponseEntity<ApiResponse<Map<String, Object>>> issue(@RequestBody(required = false) Map<String, Object> body) {
        try {
            assertHqEditor();
            String apiCd = body != null && body.get("apiCd") != null ? body.get("apiCd").toString() : HqIssuedApiService.API_OPS_EXPORT;
            return ResponseEntity.ok(ApiResponse.ok(service.issueOrRotate(apiCd, currentUsername())));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "VALIDATION"));
        }
    }

    @PostMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        try {
            assertHqViewer();
            return ResponseEntity.ok(ApiResponse.ok(service.healthCheck()));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "FORBIDDEN"));
        }
    }

    private void assertHqViewer() {
        if (!isHqAdmin()) {
            throw new IllegalStateException("본사 발급 API는 총본사·본사만 볼 수 있습니다.");
        }
    }

    private void assertHqEditor() {
        if (!isHqAdmin()) {
            throw new IllegalStateException("본사 발급 API는 총본사·본사만 관리할 수 있습니다.");
        }
    }

    private boolean isHqAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUser u)) {
            return false;
        }
        if (u.getRole() != null && "ADMIN".equalsIgnoreCase(u.getRole().trim())) {
            return true;
        }
        String orgLevel = resolveOrgLevel(u);
        return OrgLevel.HEADQUARTERS.name().equalsIgnoreCase(orgLevel)
                || OrgLevel.REGIONAL.name().equalsIgnoreCase(orgLevel)
                || "총본사".equals(orgLevel)
                || "본사".equals(orgLevel);
    }

    private String resolveOrgLevel(AppUser u) {
        if (u.getOrgUnitCode() != null && !u.getOrgUnitCode().isBlank()) {
            String n = compService.findOrgLevelNameByCompCode(u.getOrgUnitCode().trim());
            if (n != null && !n.isBlank()) {
                return n;
            }
        }
        Map<String, Object> org = authService.getOrgInfo(u.getUsername());
        if (org != null && org.get("orgLevel") != null) {
            return org.get("orgLevel").toString();
        }
        return "";
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AppUser u && u.getUsername() != null) {
            return u.getUsername();
        }
        return "";
    }
}
