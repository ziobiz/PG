package com.pg.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Tazapay 결제수단(ICOPAY UI 키) → Tazapay {@code payment_methods} / {@code payment_method_details.type} 매핑.
 *
 * <p>1차 오픈: 카드 + 한국 APM(카카오·네이버·페이코·삼성). 토스 제외.
 * 가맹·구매자에는 ICOPAY 중립 키만 노출하고, Tazapay method code는 서버만 사용한다.
 */
public final class TazapayPaymentMethodCatalog {

    public static final String KEY_CARD = "CARD";
    public static final String KEY_KAKAOPAY = "KAKAOPAY";
    public static final String KEY_NAVERPAY = "NAVERPAY";
    public static final String KEY_PAYCO = "PAYCO";
    public static final String KEY_SAMSUNGPAY = "SAMSUNGPAY";

    private static final Map<String, String> DEFAULT_CODES = new LinkedHashMap<>();

    static {
        DEFAULT_CODES.put(KEY_CARD, "card");
        DEFAULT_CODES.put(KEY_KAKAOPAY, "kakaopay_krw");
        DEFAULT_CODES.put(KEY_NAVERPAY, "naverpay_krw");
        DEFAULT_CODES.put(KEY_PAYCO, "payco_krw");
        DEFAULT_CODES.put(KEY_SAMSUNGPAY, "samsungpay_krw");
    }

    private TazapayPaymentMethodCatalog() {
    }

    public static String normalizeKey(String uiKey) {
        if (uiKey == null) {
            return "";
        }
        String k = uiKey.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z]", "");
        return switch (k) {
            case "KAKAO", "KAKAOPAYKRW", "KAKAOPAYKR" -> KEY_KAKAOPAY;
            case "NAVER", "NAVERPAYKRW", "NAVERPAYKR" -> KEY_NAVERPAY;
            case "PAYCOKRW", "PAYCOKR" -> KEY_PAYCO;
            case "SAMSUNG", "SAMSUNGPAYKRW", "SAMSUNGPAYKR", "SSPAY" -> KEY_SAMSUNGPAY;
            case "CREDIT", "CREDITCARD", "CARD" -> KEY_CARD;
            default -> k;
        };
    }

    public static String resolveCode(String uiKey) {
        String key = normalizeKey(uiKey);
        if (key.isEmpty()) {
            return DEFAULT_CODES.getOrDefault(KEY_CARD, "card");
        }
        return DEFAULT_CODES.getOrDefault(key, "");
    }

    public static boolean isApm(String uiKey) {
        String key = normalizeKey(uiKey);
        return KEY_KAKAOPAY.equals(key)
                || KEY_NAVERPAY.equals(key)
                || KEY_PAYCO.equals(key)
                || KEY_SAMSUNGPAY.equals(key);
    }

    public static boolean isCard(String uiKey) {
        String key = normalizeKey(uiKey);
        return key.isEmpty() || KEY_CARD.equals(key);
    }

    public static Map<String, String> defaultCodes() {
        return new LinkedHashMap<>(DEFAULT_CODES);
    }

    /** 결제창 기본 노출 순서 (토스 없음). */
    public static List<String> displayOrder() {
        return Arrays.asList(KEY_CARD, KEY_KAKAOPAY, KEY_NAVERPAY, KEY_PAYCO, KEY_SAMSUNGPAY);
    }

    public static final String DEFAULT_VISIBLE_CSV = "CARD,KAKAOPAY,NAVERPAY,PAYCO,SAMSUNGPAY";

    /**
     * 본사 CSV → 노출 키. 비어 있으면 기본 전체. 알 수 없는 키·토스는 무시.
     * 하나도 안 남으면 카드만.
     */
    public static List<String> resolveVisible(String csv) {
        List<String> order = displayOrder();
        if (csv == null || csv.isBlank()) {
            return new ArrayList<>(order);
        }
        Set<String> wanted = parseWantedKeys(csv);
        List<String> out = new ArrayList<>();
        for (String key : order) {
            if (wanted.contains(key)) {
                out.add(key);
            }
        }
        if (out.isEmpty()) {
            out.add(KEY_CARD);
        }
        return out;
    }

    /**
     * 가맹 실효 노출 = 본사 허용 ∩ 가맹 스코프.
     * 가맹 스코프 빈값 / FOLLOW_HQ / ALL → 본사 목록 그대로.
     * {@code APM} = 본사에 있는 간편결제만(카드 제외).
     * 교집합이 비면 빈 목록(카드 폴백 없음) — 가맹이 의도적으로 막은 경우.
     */
    public static List<String> resolveMerchantVisible(String hqCsv, String merchantScopeCsv) {
        List<String> hq = resolveVisible(hqCsv);
        if (merchantScopeCsv == null || merchantScopeCsv.isBlank()) {
            return new ArrayList<>(hq);
        }
        String raw = merchantScopeCsv.trim();
        String upper = raw.toUpperCase(Locale.ROOT).replaceAll("[^A-Z,_]", "");
        if (upper.isEmpty() || "FOLLOWHQ".equals(upper.replace(",", ""))
                || "ALL".equals(upper.replace(",", ""))
                || "FOLLOW_HQ".equalsIgnoreCase(raw.trim())) {
            return new ArrayList<>(hq);
        }
        Set<String> wanted = parseWantedKeys(raw);
        if (wanted.isEmpty()) {
            return new ArrayList<>(hq);
        }
        List<String> out = new ArrayList<>();
        for (String key : displayOrder()) {
            if (wanted.contains(key) && hq.contains(key)) {
                out.add(key);
            }
        }
        return out;
    }

    /** 가맹 스코프 CSV 정규화 저장용. FOLLOW_HQ·빈값 → "". */
    public static String normalizeScopeForPersist(String merchantScopeCsv) {
        if (merchantScopeCsv == null || merchantScopeCsv.isBlank()) {
            return "";
        }
        String raw = merchantScopeCsv.trim();
        String compact = raw.toUpperCase(Locale.ROOT).replaceAll("[^A-Z,]", "");
        if (compact.isEmpty() || "FOLLOWHQ".equals(compact.replace(",", ""))
                || "ALL".equals(compact.replace(",", ""))) {
            return "";
        }
        Set<String> wanted = parseWantedKeys(raw);
        if (wanted.isEmpty()) {
            return "";
        }
        List<String> ordered = new ArrayList<>();
        for (String key : displayOrder()) {
            if (wanted.contains(key)) {
                ordered.add(key);
            }
        }
        return String.join(",", ordered);
    }

    public static boolean isMethodAllowed(List<String> visible, String uiKey) {
        if (visible == null || visible.isEmpty()) {
            return false;
        }
        String key = normalizeKey(uiKey);
        if (key.isEmpty()) {
            key = KEY_CARD;
        }
        return visible.contains(key);
    }

    private static Set<String> parseWantedKeys(String csv) {
        Set<String> wanted = new LinkedHashSet<>();
        if (csv == null || csv.isBlank()) {
            return wanted;
        }
        for (String part : csv.split("[,;\\s]+")) {
            String k = normalizeKey(part);
            if (k.isEmpty()) {
                continue;
            }
            if ("APM".equals(k) || "APMONLY".equals(k) || "WALLET".equals(k)) {
                wanted.add(KEY_KAKAOPAY);
                wanted.add(KEY_NAVERPAY);
                wanted.add(KEY_PAYCO);
                wanted.add(KEY_SAMSUNGPAY);
                continue;
            }
            if (DEFAULT_CODES.containsKey(k)) {
                wanted.add(k);
            }
        }
        return wanted;
    }

    public static String toCsv(List<String> keys) {
        List<String> vis = keys == null || keys.isEmpty()
                ? resolveVisible(null)
                : resolveVisible(String.join(",", keys));
        return String.join(",", vis);
    }

    public static boolean isCardOnly(List<String> visible) {
        return visible != null && visible.size() == 1 && KEY_CARD.equals(visible.get(0));
    }

    /** 가맹 prepare 공개 목록 (ICOPAY 키만). */
    public static List<Map<String, Object>> toPublicMethodList(List<String> visible) {
        List<String> keys = visible == null || visible.isEmpty() ? resolveVisible(null) : visible;
        List<Map<String, Object>> out = new ArrayList<>();
        for (String key : keys) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("key", key);
            m.put("redirect", isApm(key));
            out.add(m);
        }
        return out;
    }
}
