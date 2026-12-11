package com.pg.controller.api;

import com.pg.api.ApiResponse;
import com.pg.entity.HqBlockedCustomerPolicy;
import com.pg.service.HqBlockedCustomerPolicyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping(value = "/api/hq/blockedCustomerPolicy", produces = "application/json")
public class ApiHqBlockedCustomerPolicyController {

    private final HqBlockedCustomerPolicyService service;

    public ApiHqBlockedCustomerPolicyController(HqBlockedCustomerPolicyService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> get() {
        HqBlockedCustomerPolicy row = service.getOrCreate();
        return ResponseEntity.ok(ApiResponse.ok(service.toMap(row)));
    }

    @PostMapping("/save")
    public ResponseEntity<ApiResponse<Map<String, Object>>> save(@RequestBody Map<String, Object> body) {
        HqBlockedCustomerPolicy row = service.save(body != null ? body : Map.of());
        return ResponseEntity.ok(ApiResponse.ok(service.toMap(row)));
    }
}
