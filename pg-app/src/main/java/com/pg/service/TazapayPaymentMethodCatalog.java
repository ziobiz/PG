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
     * 가맹 실효 노출.
     * 카드는 본사 카드 허용이고 가맹 카드브랜드가 NONE(사용안함)이 아닐 때 포함한다.
     * APM 스코프는 간편결제만 고른다. 빈값·FOLLOW_HQ는 본사 간편결제를 따른다.
     */
    public static List<String> resolveMerchantVisible(String hqCsv, String merchantScopeCsv) {
        return resolveMerchantVisible(hqCsv, merchantScopeCsv, "ALL");
    }

    public static List<String> resolveMerchantVisible(String hqCsv, String merchantScopeCsv, String cardBrandScope) {
        List<String> hq = resolveVisible(hqCsv);
        List<String> out = new ArrayList<>();
        boolean cardOn = hq.contains(KEY_CARD)
                && !com.pg.util.CardBrandScopeUtil.isNone(cardBrandScope);
        if (cardOn) {
            out.add(KEY_CARD);
        }
        for (String key : walletsForMerchant(hq, merchantScopeCsv)) {
            if (!out.contains(key)) {
                out.add(key);
            }
        }
        return out;
    }

    private static List<String> walletsForMerchant(List<String> hq, String merchantScopeCsv) {
        List<String> hqWallets = new ArrayList<>();
        for (String key : displayOrder()) {
            if (isApm(key) && hq.contains(key)) {
                hqWallets.add(key);
            }
        }
        if (merchantScopeCsv == null || merchantScopeCsv.isBlank()) {
            return hqWallets;
        }
        String raw = merchantScopeCsv.trim();
        String compact = raw.toUpperCase(Locale.ROOT).replaceAll("[^A-Z]", "");
        if (compact.isEmpty() || "FOLLOWHQ".equals(compact) || "FOLLOW_HQ".equalsIgnoreCase(raw)) {
            return hqWallets;
        }
        if ("NONE".equals(compact) || "CARD".equals(compact) || "OFF".equals(compact) || "UNUSED".equals(compact)) {
            return new ArrayList<>();
        }
        String letters = apmLetters(raw);
        if (letters == null) {
            return hqWallets;
        }
        List<String> out = new ArrayList<>();
        for (String key : hqWallets) {
            if (letters.contains(letterOf(key))) {
                out.add(key);
            }
        }
        return out;
    }

    private static String letterOf(String key) {
        if (KEY_KAKAOPAY.equals(key)) {
            return "K";
        }
        if (KEY_NAVERPAY.equals(key)) {
            return "N";
        }
        if (KEY_PAYCO.equals(key)) {
            return "P";
        }
        if (KEY_SAMSUNGPAY.equals(key)) {
            return "S";
        }
        return "";
    }

    /** APM 코드 → 사용 문자. 알 수 없으면 null. */
    private static String apmLetters(String raw) {
        String compact = raw.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z,]", "");
        String plain = compact.replace(",", "");
        if ("APM".equals(plain) || "APMONLY".equals(plain) || "WALLET".equals(plain) || "ALL".equals(plain)
                || "KNPS".equals(plain)) {
            return "KNPS";
        }
        if (plain.matches("[KNPS]+") && plain.length() <= 4) {
            return canonicalLetters(plain);
        }
        Set<String> wanted = parseWantedKeys(raw);
        wanted.remove(KEY_CARD);
        StringBuilder sb = new StringBuilder();
        if (wanted.contains(KEY_KAKAOPAY)) {
            sb.append('K');
        }
        if (wanted.contains(KEY_NAVERPAY)) {
            sb.append('N');
        }
        if (wanted.contains(KEY_PAYCO)) {
            sb.append('P');
        }
        if (wanted.contains(KEY_SAMSUNGPAY)) {
            sb.append('S');
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private static String canonicalLetters(String letters) {
        if (letters == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        if (letters.indexOf('K') >= 0) {
            sb.append('K');
        }
        if (letters.indexOf('N') >= 0) {
            sb.append('N');
        }
        if (letters.indexOf('P') >= 0) {
            sb.append('P');
        }
        if (letters.indexOf('S') >= 0) {
            sb.append('S');
        }
        return sb.toString();
    }

    /** 가맹 APM 스코프 정규화 저장용. FOLLOW_HQ·빈값 → "". ALL은 간편결제 전체. */
    public static String normalizeScopeForPersist(String merchantScopeCsv) {
        if (merchantScopeCsv == null || merchantScopeCsv.isBlank()) {
            return "";
        }
        String raw = merchantScopeCsv.trim();
        String compact = raw.toUpperCase(Locale.ROOT).replaceAll("[^A-Z,]", "");
        String plain = compact.replace(",", "");
        if (plain.isEmpty() || "FOLLOWHQ".equals(plain)) {
            return "";
        }
        if ("NONE".equals(plain) || "CARD".equals(plain) || "OFF".equals(plain) || "UNUSED".equals(plain)) {
            return "NONE";
        }
        String letters = apmLetters(raw);
        if (letters == null || letters.isBlank()) {
            return "NONE";
        }
        letters = canonicalLetters(letters);
        if ("KNPS".equals(letters) || "ALL".equals(plain)) {
            return "ALL";
        }
        return letters;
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
        if (keys == null) {
            return String.join(",", resolveVisible(null));
        }
        if (keys.isEmpty()) {
            return "";
        }
        List<String> vis = resolveVisible(String.join(",", keys));
        return String.join(",", vis);
    }

    public static boolean isCardOnly(List<String> visible) {
        return visible != null && visible.size() == 1 && KEY_CARD.equals(visible.get(0));
    }

    /** 가맹 prepare 공개 목록 (ICOPAY 키만). */
    public static List<Map<String, Object>> toPublicMethodList(List<String> visible) {
        List<String> keys = visible == null ? resolveVisible(null) : visible;
        List<Map<String, Object>> out = new ArrayList<>();
        if (keys.isEmpty()) {
            return out;
        }
        for (String key : keys) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("key", key);
            m.put("redirect", isApm(key));
            out.add(m);
        }
        return out;
    }
}
