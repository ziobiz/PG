package com.pg.service;

import com.pg.entity.HqBlockedCustomerPolicy;
import com.pg.repository.HqBlockedCustomerPolicyRepository;
import com.pg.util.CardRiskTrackPeriod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class HqBlockedCustomerPolicyService {

    private final HqBlockedCustomerPolicyRepository repository;

    public HqBlockedCustomerPolicyService(HqBlockedCustomerPolicyRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public HqBlockedCustomerPolicy getOrCreate() {
        return repository.findById(1L).orElseGet(() -> {
            HqBlockedCustomerPolicy row = new HqBlockedCustomerPolicy();
            row.setId(1L);
            return repository.save(row);
        });
    }

    public Map<String, Object> toMap(HqBlockedCustomerPolicy s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("blockedCustomerEnabledYn", yn(s.getEnabledYn()));
        m.put("blockedCustomerTier1Hours", intOr(s.getTier1Hours(), 0));
        m.put("blockedCustomerTier1Min", intOr(s.getTier1Min(), 5));
        m.put("blockedCustomerTier2Hours", intOr(s.getTier2Hours(), 0));
        m.put("blockedCustomerTier2Min", intOr(s.getTier2Min(), 10));
        m.put("blockedCustomerTier3Hours", intOr(s.getTier3Hours(), 1));
        m.put("blockedCustomerTier3Min", intOr(s.getTier3Min(), 0));
        m.put("blockedCustomerTier4Hours", intOr(s.getTier4Hours(), 0));
        m.put("blockedCustomerTier4Min", intOr(s.getTier4Min(), 0));
        m.put("blockedCustomerAutoRegisterTier", clampTier(s.getAutoRegisterTriggerTier(), 2));
        m.put("blockedCustomerTrackPeriodMode", CardRiskTrackPeriod.normalizeMode(s.getTrackPeriodMode()));
        m.put("blockedCustomerTrackPeriodValue", intOr(s.getTrackPeriodValue(), 0));
        m.put("blockedCustomerNoticeYn", noticeYn(s.getNoticeYn()));
        return m;
    }

    @Transactional
    public HqBlockedCustomerPolicy save(Map<String, Object> body) {
        HqBlockedCustomerPolicy s = getOrCreate();
        if (body == null) {
            return s;
        }
        if (body.containsKey("blockedCustomerEnabledYn")) {
            s.setEnabledYn(parseYn(body.get("blockedCustomerEnabledYn"), s.getEnabledYn()));
        }
        if (body.containsKey("blockedCustomerTier1Hours")) s.setTier1Hours(clampHour(parseInt(body.get("blockedCustomerTier1Hours"))));
        if (body.containsKey("blockedCustomerTier1Min")) s.setTier1Min(clampMin(parseInt(body.get("blockedCustomerTier1Min"))));
        if (body.containsKey("blockedCustomerTier2Hours")) s.setTier2Hours(clampHour(parseInt(body.get("blockedCustomerTier2Hours"))));
        if (body.containsKey("blockedCustomerTier2Min")) s.setTier2Min(clampMin(parseInt(body.get("blockedCustomerTier2Min"))));
        if (body.containsKey("blockedCustomerTier3Hours")) s.setTier3Hours(clampHour(parseInt(body.get("blockedCustomerTier3Hours"))));
        if (body.containsKey("blockedCustomerTier3Min")) s.setTier3Min(clampMin(parseInt(body.get("blockedCustomerTier3Min"))));
        if (body.containsKey("blockedCustomerTier4Hours")) s.setTier4Hours(clampHour(parseInt(body.get("blockedCustomerTier4Hours"))));
        if (body.containsKey("blockedCustomerTier4Min")) s.setTier4Min(clampMin(parseInt(body.get("blockedCustomerTier4Min"))));
        if (body.containsKey("blockedCustomerAutoRegisterTier")) {
            s.setAutoRegisterTriggerTier(clampTier(parseInt(body.get("blockedCustomerAutoRegisterTier")), 2));
        }
        if (body.containsKey("blockedCustomerTrackPeriodMode")) {
            s.setTrackPeriodMode(CardRiskTrackPeriod.normalizeMode(String.valueOf(body.get("blockedCustomerTrackPeriodMode"))));
        }
        if (body.containsKey("blockedCustomerTrackPeriodValue")) {
            s.setTrackPeriodValue(Math.max(0, Math.min(parseInt(body.get("blockedCustomerTrackPeriodValue")), 9999)));
        }
        if (body.containsKey("blockedCustomerNoticeYn")) {
            s.setNoticeYn(noticeYn(body.get("blockedCustomerNoticeYn") != null
                    ? String.valueOf(body.get("blockedCustomerNoticeYn")) : "N"));
        }
        return repository.save(s);
    }

    public boolean noticeEnabled() {
        return "Y".equalsIgnoreCase(noticeYn(getOrCreate().getNoticeYn()));
    }

    private static String noticeYn(String v) {
        return v != null && "Y".equalsIgnoreCase(v.trim()) ? "Y" : "N";
    }

    public boolean enabled() {
        return "Y".equalsIgnoreCase(yn(getOrCreate().getEnabledYn()));
    }

    public int triggerTier() {
        return clampTier(getOrCreate().getAutoRegisterTriggerTier(), 2);
    }

    public int tierMinutes(int tier) {
        HqBlockedCustomerPolicy s = getOrCreate();
        int n = Math.min(Math.max(tier, 1), 4);
        return switch (n) {
            case 1 -> toTotal(s.getTier1Hours(), s.getTier1Min(), 5);
            case 2 -> toTotal(s.getTier2Hours(), s.getTier2Min(), 10);
            case 3 -> toTotal(s.getTier3Hours(), s.getTier3Min(), 60);
            default -> toTotal(s.getTier4Hours(), s.getTier4Min(), 0);
        };
    }

    public String trackMode() {
        return CardRiskTrackPeriod.normalizeMode(getOrCreate().getTrackPeriodMode());
    }

    public int trackValue() {
        Integer v = getOrCreate().getTrackPeriodValue();
        return v != null ? v : 0;
    }

    private static int toTotal(Integer hours, Integer minutes, int defaultMin) {
        int h = hours != null ? Math.max(0, Math.min(hours, 168)) : 0;
        int m = minutes != null ? Math.max(0, Math.min(minutes, 59)) : defaultMin;
        if (hours == null && minutes == null) {
            return defaultMin;
        }
        return h * 60 + m;
    }

    private static int clampTier(Integer v, int def) {
        int n = v != null ? v : def;
        if (n < 1) return 1;
        return Math.min(n, 4);
    }

    private static int clampHour(int v) { return Math.max(0, Math.min(v, 168)); }
    private static int clampMin(int v) { return Math.max(0, Math.min(v, 59)); }

    private static int parseInt(Object o) {
        if (o == null) return 0;
        try { return Integer.parseInt(o.toString().trim()); } catch (Exception e) { return 0; }
    }

    private static int intOr(Integer v, int def) { return v != null ? v : def; }

    private static String yn(String v) {
        return v != null && "N".equalsIgnoreCase(v.trim()) ? "N" : "Y";
    }

    private static String parseYn(Object o, String def) {
        if (o == null) return def;
        return "N".equalsIgnoreCase(o.toString().trim()) ? "N" : "Y";
    }
}
