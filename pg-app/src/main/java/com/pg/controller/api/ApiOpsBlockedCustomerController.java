package com.pg.controller.api;

import com.pg.api.ApiResponse;
import com.pg.api.dto.PageResult;
import com.pg.service.ops.OpsBlockedCustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping(value = "/api/ops/blockedCustomer", produces = "application/json")
public class ApiOpsBlockedCustomerController {

    private final OpsBlockedCustomerService service;

    public ApiOpsBlockedCustomerController(OpsBlockedCustomerService service) {
        this.service = service;
    }

    @GetMapping("/access")
    public ResponseEntity<ApiResponse<Map<String, Object>>> access(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok(service.accessMeta(authentication)));
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<PageResult<Map<String, Object>>>> list(
            Authentication authentication,
            @RequestParam(required = false) String searchActiveYn,
            @RequestParam(required = false) String searchKeyword,
            @RequestParam(required = false) String searchFromDate,
            @RequestParam(required = false) String searchToDate,
            @RequestParam(required = false) String searchOrderDir,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(service.list(authentication, searchActiveYn, searchKeyword,
                    searchFromDate, searchToDate, searchOrderDir, page, size)));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "FORBIDDEN"));
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<PageResult<Map<String, Object>>>> pending(
            Authentication authentication,
            @RequestParam(required = false) String searchKeyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(service.listPending(authentication, searchKeyword, page, size)));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "FORBIDDEN"));
        }
    }

    @PostMapping("/pending/register")
    public ResponseEntity<ApiResponse<Map<String, Object>>> registerPending(Authentication authentication,
                                                                           @RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(service.registerPending(authentication, body != null ? body : Map.of())));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "FORBIDDEN"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "ERROR"));
        }
    }

    @PostMapping("/pending/hold")
    public ResponseEntity<ApiResponse<Map<String, Object>>> holdPending(Authentication authentication,
                                                                      @RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(service.holdPending(authentication, body != null ? body : Map.of())));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "FORBIDDEN"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "ERROR"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Map<String, Object>>> register(Authentication authentication,
                                                                    @RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(service.register(authentication, body != null ? body : Map.of())));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "FORBIDDEN"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "ERROR"));
        }
    }

    @PostMapping("/update")
    public ResponseEntity<ApiResponse<Map<String, Object>>> update(Authentication authentication,
                                                                  @RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(service.update(authentication, body != null ? body : Map.of())));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "FORBIDDEN"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "ERROR"));
        }
    }

    @PostMapping("/release")
    public ResponseEntity<ApiResponse<Map<String, Object>>> release(Authentication authentication,
                                                                   @RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(service.release(authentication, body != null ? body : Map.of())));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "FORBIDDEN"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "ERROR"));
        }
    }

    @PostMapping("/releaseBulk")
    public ResponseEntity<ApiResponse<Map<String, Object>>> releaseBulk(Authentication authentication,
                                                                       @RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(service.releaseBulk(authentication, body != null ? body : Map.of())));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "FORBIDDEN"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "ERROR"));
        }
    }

    @PostMapping("/backfill")
    public ResponseEntity<ApiResponse<Map<String, Object>>> backfill(Authentication authentication) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(service.backfill(authentication)));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "FORBIDDEN"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.fail(e.getMessage(), "ERROR"));
        }
    }
}
