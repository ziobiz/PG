package com.pg.service;

import com.pg.entity.HqApiConfig;
import com.pg.merchantdeploy.MerchantApiIntegrationChannelService;
import com.pg.repository.HqApiConfigRepository;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Tazapay 카드 결제 UX 분기.
 * <ul>
 *   <li>{@code INLINE} — ICOPAY 카드 입력 → payin confirm (merchant-hosted, 계정 승인 필요)</li>
 *   <li>{@code HOSTED} — Tazapay 호스티드 checkout 리다이렉트 (계정 기본 허용 경로)</li>
 * </ul>
 * APM(카카오·네이버 등)은 항상 리다이렉트이며 본 해석과 무관하다.
 */
@Component
public class TazapayCardCheckoutModeResolver {

    public static final String INLINE = "INLINE";
    public static final String HOSTED = "HOSTED";

    private final MerchantApiIntegrationChannelService integrationChannelService;
    private final HqApiConfigRepository hqApiConfigRepository;

    public TazapayCardCheckoutModeResolver(MerchantApiIntegrationChannelService integrationChannelService,
                                           HqApiConfigRepository hqApiConfigRepository) {
        this.integrationChannelService = integrationChannelService;
        this.hqApiConfigRepository = hqApiConfigRepository;
    }

    /** body·쿼리·가맹 채널·본사 URL 결제 기본방식으로 카드 모드 확정. */
    public String resolve(Long orgUnitId, Map<String, Object> body) {
        String explicit = firstNonBlank(
                str(body, "integrationMode"),
                str(body, "tzFlow"),
                str(body, "tazapayFlow"),
                str(body, "checkoutChannel"),
                str(body, "preferredIntegrationMode"));
        String fromExplicit = normalize(explicit);
        if (fromExplicit != null) {
            return fromExplicit;
        }
        if ("1".equals(str(body, "hostedCheckout")) || "true".equalsIgnoreCase(str(body, "hostedCheckout"))) {
            return HOSTED;
        }
        return resolveForMerchant(orgUnitId);
    }

    /**
     * URL/공개 결제창 — 가맹 API 채널(인라인만/리다이렉트만) 우선, 둘 다 또는 없음이면 본사 URL 결제 기본방식.
     */
    public String resolveForMerchant(Long orgUnitId) {
        if (orgUnitId == null) {
            return INLINE;
        }
        boolean inlineOk = integrationChannelService.isInlineEffective(orgUnitId);
        boolean redirectOk = integrationChannelService.isRedirectEffective(orgUnitId);
        if (redirectOk && !inlineOk) {
            return HOSTED;
        }
        if (inlineOk && !redirectOk) {
            return INLINE;
        }
        Optional<HqApiConfig> hq = hqApiConfigRepository.findAll().stream().findFirst();
        if (hq.isEmpty()) {
            return INLINE;
        }
        String flow = ChillPayService.effectiveUrlPayFlow(hq.get());
        return "REDIRECT".equalsIgnoreCase(flow) ? HOSTED : INLINE;
    }

    public static boolean isHosted(String mode) {
        String m = mode != null ? mode.trim().toUpperCase(Locale.ROOT) : "";
        return HOSTED.equals(m) || "REDIRECT".equals(m) || "REDIRECT_UNIFIED".equals(m);
    }

    private static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String u = raw.trim().toUpperCase(Locale.ROOT);
        if (HOSTED.equals(u) || "REDIRECT".equals(u) || "REDIRECT_UNIFIED".equals(u) || "TZ_HOSTED".equals(u)) {
            return HOSTED;
        }
        if (INLINE.equals(u) || "INLINE_UNIFIED".equals(u) || "EMBED".equals(u)) {
            return INLINE;
        }
        return null;
    }

    private static String str(Map<String, Object> body, String key) {
        if (body == null || key == null) {
            return "";
        }
        Object v = body.get(key);
        return v != null ? String.valueOf(v).trim() : "";
    }

    private static String firstNonBlank(String... vals) {
        if (vals == null) {
            return "";
        }
        for (String v : vals) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return "";
    }
}
