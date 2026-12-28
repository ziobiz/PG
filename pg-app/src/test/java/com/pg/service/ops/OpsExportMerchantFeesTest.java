package com.pg.service.ops;

import com.pg.entity.CommissionPolicy;
import com.pg.entity.MerchantProfile;
import com.pg.entity.OrgLevel;
import com.pg.entity.OrgUnit;
import com.pg.repository.ChargebackFeePolicyRepository;
import com.pg.repository.CommissionPolicyRepository;
import com.pg.repository.MerchantProfileRepository;
import com.pg.repository.OrgUnitRepository;
import com.pg.service.CommissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OpsExportMerchantFeesTest {

    private static final String HQ_SCOPE = "HQPOL:SELL-A";
    private static final String MERCHANT_FOLLOW = "M-FOLLOW";
    private static final String MERCHANT_CUSTOM = "M-CUSTOM";

    private final List<CommissionPolicy> policies = new ArrayList<>();
    private final Map<Long, MerchantProfile> profiles = new HashMap<>();
    private OpsExportService service;

    @BeforeEach
    void setUp() {
        OrgUnitRepository orgRepo = mock(OrgUnitRepository.class);
        MerchantProfileRepository mpRepo = mock(MerchantProfileRepository.class);
        CommissionPolicyRepository cpRepo = mock(CommissionPolicyRepository.class);
        ChargebackFeePolicyRepository cbRepo = mock(ChargebackFeePolicyRepository.class);

        when(orgRepo.findAll()).thenAnswer(i -> List.of(merchant(1, MERCHANT_FOLLOW), merchant(2, MERCHANT_CUSTOM)));
        when(mpRepo.findByOrgUnitIdIn(any())).thenAnswer(i -> {
            List<Long> ids = i.getArgument(0);
            List<MerchantProfile> out = new ArrayList<>();
            for (Long id : ids) {
                MerchantProfile mp = profiles.get(id);
                if (mp != null) {
                    out.add(mp);
                }
            }
            return out;
        });
        when(cpRepo.findAll()).thenAnswer(i -> policies);
        when(cbRepo.findAll()).thenReturn(List.of());

        CommissionService commissionService = mock(CommissionService.class);
        when(commissionService.merchantFeeRateColumnsForOpsExport(eq(MERCHANT_FOLLOW), any()))
                .thenReturn(Map.of("hqPayRatePct", 3.6d, "hqPerTxFee", 120.0d, "payRatePct", 3.6d, "perTxFee", 120.0d));
        when(commissionService.merchantFeeRateColumnsForOpsExport(eq(MERCHANT_CUSTOM), any()))
                .thenReturn(Map.of("hqPayRatePct", 3.6d, "hqPerTxFee", 120.0d, "payRatePct", 2.5d, "perTxFee", 50.0d));

        service = new OpsExportService(null, orgRepo, mpRepo, null, null, null, cpRepo, cbRepo, null,
                null, null, null, null, null, commissionService);

        policies.add(policy(HQ_SCOPE, "Sell Template A", bd("3.60"), bd("120.0")));
        policies.add(policy(MERCHANT_CUSTOM, "Merchant override", bd("2.50"), bd("50.0")));

        profile(1, "{\"commissionFollowHq\":\"Y\",\"hqPolicyScope\":\"" + HQ_SCOPE + "\"}");
        profile(2, "{\"commissionFollowHq\":\"N\",\"hqPolicyScope\":\"" + HQ_SCOPE + "\"}");
    }

    @Test
    void followHqY_rateColumnsFromCommissionService() {
        Map<String, Object> row = byCode(service.listMerchantFees()).get(MERCHANT_FOLLOW);
        assertEquals("Y", row.get("followHq"));
        assertEquals(HQ_SCOPE, row.get("selectedPolicyScope"));
        assertEquals(HQ_SCOPE, row.get("hqPolicyScope"));
        assertEquals("Sell Template A", row.get("hqPolicyName"));
        assertEquals(3.6d, row.get("hqPayRatePct"));
        assertEquals(120.0d, row.get("hqPerTxFee"));
        assertEquals(3.6d, row.get("payRatePct"));
        assertEquals(120.0d, row.get("perTxFee"));
    }

    @Test
    void followHqN_appliedDiffersFromHqTemplate() {
        Map<String, Object> row = byCode(service.listMerchantFees()).get(MERCHANT_CUSTOM);
        assertEquals("N", row.get("followHq"));
        assertEquals(MERCHANT_CUSTOM, row.get("selectedPolicyScope"));
        assertEquals(HQ_SCOPE, row.get("hqPolicyScope"));
        assertNotEquals(row.get("selectedPolicyScope"), row.get("hqPolicyScope"));
        assertEquals(120.0d, row.get("hqPerTxFee"));
        assertEquals(50.0d, row.get("perTxFee"));
        assertEquals(3.6d, row.get("hqPayRatePct"));
        assertEquals(2.5d, row.get("payRatePct"));
        assertEquals("직접입력", row.get("selectedPolicyName"));
    }

    @Test
    void blankHqPolicyScopeDefaultsAndStillFilledForCustom() {
        profile(2, "{\"commissionFollowHq\":\"N\"}");
        Map<String, Object> row = byCode(service.listMerchantFees()).get(MERCHANT_CUSTOM);
        assertEquals("DEFAULT", row.get("hqPolicyScope"));
    }

    private static Map<String, Map<String, Object>> byCode(List<Map<String, Object>> items) {
        return items.stream().collect(Collectors.toMap(r -> (String) r.get("merchantCode"), r -> r));
    }

    private static OrgUnit merchant(long id, String code) {
        OrgUnit o = new OrgUnit();
        o.setId(id);
        o.setOrgLevel(OrgLevel.MERCHANT);
        o.setCode(code);
        o.setName(code);
        o.setStatus("ACTIVE");
        return o;
    }

    private void profile(long orgId, String regionalSettingsJson) {
        MerchantProfile mp = new MerchantProfile();
        mp.setOrgUnitId(orgId);
        mp.setRegionalSettings(regionalSettingsJson);
        profiles.put(orgId, mp);
    }

    private static CommissionPolicy policy(String scope, String name, BigDecimal payRate, BigDecimal perTx) {
        CommissionPolicy c = new CommissionPolicy();
        c.setScope(scope);
        c.setPolicyName(name);
        c.setPayRate(payRate);
        c.setPerTxFee(perTx);
        c.setFeeChannel("FIAT");
        return c;
    }

    private static BigDecimal bd(String s) {
        return new BigDecimal(s);
    }
}