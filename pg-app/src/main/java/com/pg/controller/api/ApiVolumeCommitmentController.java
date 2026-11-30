package com.pg.controller.api;

import com.pg.api.ApiResponse;
import com.pg.entity.AppUser;
import com.pg.service.VolumeCommitmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;

@RestController
@RequestMapping(value="/api/volumeCommitment", produces="application/json")
public class ApiVolumeCommitmentController {
    private final VolumeCommitmentService service;
    public ApiVolumeCommitmentController(VolumeCommitmentService service){this.service=service;}

    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<ApiResponse<Map<String,Object>>> merchant(@PathVariable String merchantId){
        return ResponseEntity.ok(ApiResponse.ok(service.merchantPolicy(merchantId)));
    }
    @PostMapping("/merchant/save")
    public ResponseEntity<ApiResponse<Map<String,Object>>> save(@RequestBody Map<String,Object> body, Authentication auth){
        if(!admin(auth)) return ResponseEntity.ok(ApiResponse.fail("관리자만 월 거래액 약정을 수정할 수 있습니다.","FORBIDDEN"));
        try{return ResponseEntity.ok(ApiResponse.ok(service.saveMerchantPolicy(body)));}
        catch(IllegalArgumentException e){return ResponseEntity.ok(ApiResponse.fail(e.getMessage(),"VALIDATION"));}
    }
    @GetMapping("/penalties")
    public ResponseEntity<ApiResponse<List<Map<String,Object>>>> penalties(Authentication auth){
        if(!admin(auth)) return ResponseEntity.ok(ApiResponse.fail("관리자 전용 화면입니다.","FORBIDDEN"));
        return ResponseEntity.ok(ApiResponse.ok(service.merchantResults()));
    }
    @GetMapping("/costs")
    public ResponseEntity<ApiResponse<List<Map<String,Object>>>> costs(@RequestParam(required=false) String month,Authentication auth){
        if(!admin(auth)) return ResponseEntity.ok(ApiResponse.fail("관리자 전용 화면입니다.","FORBIDDEN"));
        try{return ResponseEntity.ok(ApiResponse.ok(service.costResults(month==null||month.isBlank()?null:YearMonth.parse(month))));}
        catch(Exception e){return ResponseEntity.ok(ApiResponse.fail("월은 YYYY-MM 형식입니다.","VALIDATION"));}
    }
    @PostMapping("/costs/{id}/pay")
    public ResponseEntity<ApiResponse<Map<String,Object>>> pay(@PathVariable long id,@RequestBody Map<String,Object> body,Authentication auth){
        if(!admin(auth)) return ResponseEntity.ok(ApiResponse.fail("관리자만 지급처리할 수 있습니다.","FORBIDDEN"));
        try{service.markCostPaid(id,new BigDecimal(String.valueOf(body.getOrDefault("amount","0"))));return ResponseEntity.ok(ApiResponse.ok(Map.of("success",true)));}
        catch(Exception e){return ResponseEntity.ok(ApiResponse.fail(e.getMessage(),"VALIDATION"));}
    }
    /** ADMIN 역할만 약정 수정·패널티 목록. 가맹점 로그인은 불가(프론트 잠금 + API 거부). */
    private static boolean admin(Authentication a) {
        return a != null && a.getPrincipal() instanceof AppUser u && "ADMIN".equalsIgnoreCase(u.getRole());
    }
}
