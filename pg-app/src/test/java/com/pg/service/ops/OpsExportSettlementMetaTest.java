package com.pg.service.ops;

import com.pg.controller.api.ops.ApiOpsExportController;
import com.pg.entity.HqApiConfig;
import com.pg.entity.MerchantProfile;
import com.pg.entity.OrgLevel;
import com.pg.entity.OrgUnit;
import com.pg.entity.SettlementSetting;
import com.pg.repository.HqApiConfigRepository;
import com.pg.repository.MasterDistSettlementCycleConfigRepository;
import com.pg.repository.MerchantProfileRepository;
import com.pg.repository.OrgUnitRepository;
import com.pg.repository.SettlementSettingRepository;
import com.pg.service.HqIssuedApiService;
import com.pg.service.MasterDistSettlementCronZoneService;
import com.pg.service.settlement.SettlementBusinessHolidayService;
import com.pg.service.settlement.SettlementExpectedDateResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OpsExportSettlementMetaTest {

    private final Map<Long, OrgUnit> orgs = new LinkedHashMap<>();
    private final Map<Long, MerchantProfile> profiles = new HashMap<>();
    private final List<SettlementSetting> settings = new ArrayList<>();
    private SettlementBusinessHolidayService holidayService;
    private OpsExportService service;

    @BeforeEach
    void setUp() {
        OrgUnitRepository orgRepo = mock(OrgUnitRepository.class);
        MerchantProfileRepository mpRepo = mock(MerchantProfileRepository.class);
        HqApiConfigRepository hqRepo = mock(HqApiConfigRepository.class);
        SettlementSettingRepository ssRepo = mock(SettlementSettingRepository.class);

        when(orgRepo.findAll()).thenAnswer(i -> new ArrayList<>(orgs.values()));
        when(orgRepo.findById(anyLong())).thenAnswer(i -> Optional.ofNullable(orgs.get(i.<Long>getArgument(0))));
        when(orgRepo.findByCode(anyString())).thenAnswer(i -> orgs.values().stream()
                .filter(o -> o.getCode().equals(i.getArgument(0))).findFirst());
        when(orgRepo.findByCodeIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(mpRepo.findByOrgUnitId(anyLong())).thenAnswer(i -> Optional.ofNullable(profiles.get(i.<Long>getArgument(0))));
        when(ssRepo.findByOrgUnitIdIn(any())).thenAnswer(i -> settings);

        HqApiConfig hq = new HqApiConfig();
        hq.setBusinessDaySettingsJson("""
                [{"id":"p1","name":"HQ-KR","countryCode":"KR","businessHolidayExtraDates":"2026-12-28\\n2027-01-01","createdBy":"admin"},
                 {"id":"p2","name":"MD-TH","countryCode":"TH","businessHolidayExtraDates":"2026-12-29"}]
                """);
        hq.setHqDefaultBusinessDayProfileId("p1");
        when(hqRepo.findAll()).thenReturn(List.of(hq));

        MasterDistSettlementCronZoneService cron = new MasterDistSettlementCronZoneService(
                mock(MasterDistSettlementCycleConfigRepository.class), orgRepo, mpRepo);
        holidayService = new SettlementBusinessHolidayService(orgRepo, mpRepo, hqRepo, cron);
        service = new OpsExportService(null, orgRepo, mpRepo, null, null, null, null, null, null,
                ssRepo, holidayService, cron, null, hqRepo, mock(com.pg.service.CommissionService.class));

        org(1, OrgLevel.HEADQUARTERS, null, "HQ");
        org(2, OrgLevel.REGIONAL, 1L, "R1");
        rs(2, "{\"holidayProfileName\":\"HQ-KR\",\"holidayCountryCode\":\"KR\",\"holidayManagedByHeadquartersYn\":\"Y\"}");
        org(3, OrgLevel.MASTER_DIST, 2L, "MD1");
        rs(3, "{\"holidayProfileName\":\"MD-TH\",\"holidayCountryCode\":\"TH\"}");
        org(4, OrgLevel.MERCHANT, 3L, "M1");
        cycle(4, "W7");

        org(5, OrgLevel.REGIONAL, 1L, "R2");
        rs(5, "{\"holidayProfileName\":\"HQ-KR\",\"holidayCountryCode\":\"KR\"}");
        org(6, OrgLevel.MASTER_DIST, 5L, "MD2");
        rs(6, "{\"holidayProfileName\":\"MD-TH\",\"holidayCountryCode\":\"TH\"}");
        org(7, OrgLevel.MERCHANT, 6L, "M2");
        org(8, OrgLevel.MASTER_DIST, 5L, "MD3");
        org(9, OrgLevel.MERCHANT, 8L, "M3");

        org(10, OrgLevel.MASTER_DIST, 1L, "MD4");
        org(11, OrgLevel.MERCHANT, 10L, "M4");
        org(12, OrgLevel.MERCHANT, 1L, "M5");
    }

    @Test
    void settlementMetaMatchesHolidayService() {
        Map<String, Map<String, Object>> byCode = index(service.listMerchantSettlementMeta());
        assertEquals(5, byCode.size());

        Map<String, Object> m1 = byCode.get("M1");
        assertEquals("MD1", m1.get("masterDistCode"));
        assertEquals("W7", m1.get("calcCycle"));
        assertEquals("HQ-KR", m1.get("holidayProfileName"));
        assertEquals("KR", m1.get("holidayCountryCode"));
        assertEquals("HQ_LOCKED_REGIONAL", m1.get("holidaySource"));
        assertEquals("Y", m1.get("holidayManagedByHeadquartersYn"));

        assertEquals("MASTER_DIST_OWN", byCode.get("M2").get("holidaySource"));
        assertEquals("MD-TH", byCode.get("M2").get("holidayProfileName"));
        assertEquals("N", byCode.get("M2").get("holidayManagedByHeadquartersYn"));
        assertNull(byCode.get("M2").get("calcCycle"));
        assertEquals("INHERITED_REGIONAL", byCode.get("M3").get("holidaySource"));
        assertEquals("NONE", byCode.get("M4").get("holidaySource"));
        assertEquals("NONE", byCode.get("M5").get("holidaySource"));
        assertNull(byCode.get("M5").get("masterDistCode"));

        for (OrgUnit o : orgs.values()) {
            if (o.getOrgLevel() == OrgLevel.MERCHANT) {
                assertEquals(holidayService.resolveHolidayProfileMetaForOrgUnitId(o.getId()).get("profileName"),
                        byCode.get(o.getCode()).get("holidayProfileName"));
            }
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void nonBusinessDatesFilterRangeAndGiveSameExpectedDate() {
        List<Map<String, Object>> dec = service.listMerchantNonBusinessDates("2026-12-01", "2026-12-31", "M1", null);
        assertEquals(1, dec.size());
        assertEquals(List.of("2026-12-28"), dec.get(0).get("dates"));

        assertEquals(5, service.listMerchantNonBusinessDates("2026-12-01", "2027-01-31", null, null).size());
        assertEquals(1, service.listMerchantNonBusinessDates("2026-12-01", "2027-01-31", null, "MD2").size());

        Map<String, Object> row = service.listMerchantNonBusinessDates("2026-12-01", "2027-02-28", "M1", null).get(0);
        Set<LocalDate> exported = ((List<String>) row.get("dates")).stream().map(LocalDate::parse).collect(Collectors.toSet());
        LocalDate pay = LocalDate.of(2026, 12, 22);
        assertEquals(
                SettlementExpectedDateResolver.resolveExpectedSettlementDate(pay, null, "W7",
                        holidayService.resolveNonBusinessDatesForMerchantCode("M1")),
                SettlementExpectedDateResolver.resolveExpectedSettlementDate(pay, null, "W7", exported));
    }

    @Test
    void businessDayProfilesExposeOnlyReferenceFields() {
        List<Map<String, Object>> items = service.listBusinessDayProfiles();
        assertEquals(2, items.size());
        assertEquals(Set.of("id", "name", "countryCode", "hqDefaultYn"), items.get(0).keySet());
        assertEquals("Y", items.get(0).get("hqDefaultYn"));
        assertEquals("N", items.get(1).get("hqDefaultYn"));
    }

    @Test
    void controllerRequiresTokenAndValidRange() {
        HqIssuedApiService auth = mock(HqIssuedApiService.class);
        when(auth.matchesOpsExportToken("tok")).thenReturn(true);
        ApiOpsExportController c = new ApiOpsExportController(service, auth);
        assertEquals(401, c.merchantSettlementMeta(null).getStatusCode().value());
        assertEquals(401, c.businessDayProfiles("Bearer bad").getStatusCode().value());
        assertEquals(401, c.merchantNonBusinessDates(null, "2026-12-01", "2026-12-31", null, null).getStatusCode().value());
        assertEquals(400, c.merchantNonBusinessDates("Bearer tok", "2026-12-31", "2026-12-01", null, null).getStatusCode().value());
        assertEquals(200, c.merchantSettlementMeta("Bearer tok").getStatusCode().value());
    }

    private static Map<String, Map<String, Object>> index(List<Map<String, Object>> items) {
        return items.stream().collect(Collectors.toMap(r -> (String) r.get("merchantCode"), r -> r));
    }

    private void org(long id, OrgLevel level, Long parent, String code) {
        OrgUnit o = new OrgUnit();
        o.setId(id);
        o.setOrgLevel(level);
        o.setParentId(parent);
        o.setCode(code);
        o.setName(code + "-name");
        orgs.put(id, o);
    }

    private void rs(long id, String json) {
        MerchantProfile mp = new MerchantProfile();
        mp.setOrgUnitId(id);
        mp.setRegionalSettings(json);
        profiles.put(id, mp);
    }

    private void cycle(long id, String c) {
        SettlementSetting s = new SettlementSetting();
        s.setOrgUnitId(id);
        s.setCalcCycle(c);
        settings.add(s);
    }
}
