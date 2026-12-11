package com.pg.controller.api;

import com.pg.api.ApiResponse;
import com.pg.service.BlockedCustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/pay/url")
public class ApiPayBlockNoticeController {

    private final BlockedCustomerService blockedCustomerService;

    public ApiPayBlockNoticeController(BlockedCustomerService blockedCustomerService) {
        this.blockedCustomerService = blockedCustomerService;
    }

    @PostMapping("/block-notice")
    public ResponseEntity<ApiResponse<Map<String, Object>>> blockNotice(@RequestBody Map<String, Object> body) {
        String lang = "";
        if (body != null) {
            Object raw = body.get("checkoutLang");
            if (raw == null) raw = body.get("lang");
            if (raw == null) raw = body.get("langCode");
            if (raw == null) raw = body.get("language");
            if (raw != null) lang = String.valueOf(raw);
        }
        var notice = blockedCustomerService.pendingNoticeFromBody(body, lang, false);
        if (notice.isPresent()) {
            return ResponseEntity.ok(ApiResponse.ok(notice.get()));
        }
        Map<String, Object> none = new LinkedHashMap<>();
        none.put("noticeRequired", false);
        return ResponseEntity.ok(ApiResponse.ok(none));
    }
}
