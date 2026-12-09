package com.pg.urlpay;

import com.pg.entity.HqApiConfig;
import com.pg.entity.MerchantDefaultProduct;
import com.pg.entity.MerchantProfile;
import com.pg.entity.UrlPayCheckoutFieldPreset;
import com.pg.repository.HqApiConfigRepository;
import com.pg.repository.MerchantProfileRepository;
import com.pg.service.UrlPayCheckoutFieldPresetService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * 결제창 표시 항목 — 본사 기본 × 가맹 FOLLOW_HQ/개별 설정(가맹 우선).
 * 구매자 이메일·국가·전화·배송:
 * - 가맹에 프리셋 FK가 있으면 해당 프리셋(기본형·N형) 값 적용
 * - FK NULL(프리셋 비활성)이면 가맹 Y/N 우선, FOLLOW_HQ 이면 본사 기본값
 */
@Service
public class UrlPayCheckoutDisplayPolicyService {

    /** 상품명 미사용(N) 시 PG로 보내는 중립 상품명 */
    public static final String NEUTRAL_PG_PRODUCT_NAME = "Online Payment";

    private final HqApiConfigRepository hqApiConfigRepository;
    private final MerchantProfileRepository merchantProfileRepository;
    private final UrlPayCheckoutFieldPresetService checkoutFieldPresetService;
    private final RedirectCheckoutCopyService redirectCheckoutCopyService;

    public UrlPayCheckoutDisplayPolicyService(HqApiConfigRepository hqApiConfigRepository,
                                              MerchantProfileRepository merchantProfileRepository,
                                              UrlPayCheckoutFieldPresetService checkoutFieldPresetService,
                                              RedirectCheckoutCopyService redirectCheckoutCopyService) {
        this.hqApiConfigRepository = hqApiConfigRepository;
        this.merchantProfileRepository = merchantProfileRepository;
        this.checkoutFieldPresetService = checkoutFieldPresetService;
        this.redirectCheckoutCopyService = redirectCheckoutCopyService;
    }

    public HqApiConfig hqOrEmpty() {
        return hqApiConfigRepository.findAll().stream().findFirst().orElseGet(HqApiConfig::new);
    }

    public String effectiveProductNameUseYn(Long orgUnitId) {
        return UrlPayFollowHqYnUtil.resolveEffective(
                merchantField(orgUnitId, MerchantProfile::getUrlPayProductNameUseYn),
                hqOrEmpty().getUrlPayProductNameUseDefaultYn(), "Y");
    }

    /**
     * PG(KSNET 등)로 보낼 상품명.
     * N(미사용)=중립명만. Y·MERCHANT=가맹/입력 실명(없으면 중립).
     * ICOPAY DB·결제내역용 상품명과 분리해 호출측에서 실명은 별도 저장한다.
     */
    public String resolvePgOutboundProductName(Long orgUnitId, String merchantOrFormProductName) {
        String mode = effectiveProductNameUseYn(orgUnitId);
        String raw = merchantOrFormProductName != null ? merchantOrFormProductName.trim() : "";
        if (!UrlPayFollowHqYnUtil.sendRealProductNameToPg(mode)) {
            return NEUTRAL_PG_PRODUCT_NAME;
        }
        return raw.isEmpty() ? NEUTRAL_PG_PRODUCT_NAME : raw;
    }

    public String effectiveCompanyNameShowYn(Long orgUnitId) {
        return UrlPayFollowHqYnUtil.resolveEffective(
                merchantField(orgUnitId, MerchantProfile::getUrlPayCompanyNameShowYn),
                hqOrEmpty().getUrlPayCompanyNameShowDefaultYn(), "Y");
    }

    public String effectiveLangMenuUseYn(Long orgUnitId) {
        return UrlPayFollowHqYnUtil.resolveEffective(
                merchantField(orgUnitId, MerchantProfile::getUrlPayLangMenuUseYn),
                hqOrEmpty().getUrlPayLangMenuUseDefaultYn(), "Y");
    }

    public String effectiveShippingAddressUseYn(Long orgUnitId) {
        return resolveBuyerContactYn(orgUnitId,
                MerchantProfile::getUrlPayShippingAddressUseYn,
                UrlPayCheckoutFieldPreset::getShippingAddressUseYn,
                hqOrEmpty().getUrlPayShippingAddressUseDefaultYn(),
                "N");
    }

    public String effectiveBuyerEmailUseYn(Long orgUnitId) {
        return resolveBuyerContactYn(orgUnitId,
                MerchantProfile::getUrlPayBuyerEmailUseYn,
                UrlPayCheckoutFieldPreset::getBuyerEmailUseYn,
                hqOrEmpty().getUrlPayBuyerEmailUseDefaultYn(),
                "Y");
    }

    public String effectiveBuyerCountryUseYn(Long orgUnitId) {
        return resolveBuyerContactYn(orgUnitId,
                MerchantProfile::getUrlPayBuyerCountryUseYn,
                UrlPayCheckoutFieldPreset::getBuyerCountryUseYn,
                hqOrEmpty().getUrlPayBuyerCountryUseDefaultYn(),
                "Y");
    }

    public String effectiveBuyerPhoneUseYn(Long orgUnitId) {
        return resolveBuyerContactYn(orgUnitId,
                MerchantProfile::getUrlPayBuyerPhoneUseYn,
                UrlPayCheckoutFieldPreset::getBuyerPhoneUseYn,
                hqOrEmpty().getUrlPayBuyerPhoneUseDefaultYn(),
                "Y");
    }

    /** 성명(리다이렉트·URL) — 프리셋 잠금 없이 가맹 FOLLOW_HQ|Y|N → 본사 기본 */
    public String effectiveBuyerNameUseYn(Long orgUnitId) {
        return UrlPayFollowHqYnUtil.resolveEffective(
                merchantField(orgUnitId, MerchantProfile::getUrlPayBuyerNameUseYn),
                hqOrEmpty().getUrlPayBuyerNameUseDefaultYn(),
                "Y");
    }

    /** 가맹 API 결제창 성명 — URL 성명과 분리 */
    public String effectiveApiBuyerNameUseYn(Long orgUnitId) {
        return UrlPayFollowHqYnUtil.resolveEffective(
                merchantField(orgUnitId, MerchantProfile::getApiBuyerNameUseYn),
                hqOrEmpty().getApiBuyerNameUseDefaultYn(),
                "Y");
    }

    /** 채널별 실효 성명 노출 (URL·챗봇 vs merchant_api) */
    public String effectiveBuyerNameUseYnForChannel(Long orgUnitId, UrlPayInputModeUtil.Channel channel) {
        if (channel == UrlPayInputModeUtil.Channel.API) {
            return effectiveApiBuyerNameUseYn(orgUnitId);
        }
        return effectiveBuyerNameUseYn(orgUnitId);
    }

    /** 전화 국가번호(+82 등) 드롭다운 — 가맹 오버라이드 → 본사 */
    public String effectivePhoneDialCodeYn(Long orgUnitId, String urlPhoneDialParam) {
        String merchantOv = merchantField(orgUnitId, MerchantProfile::getJpayPhoneDialCodeYn);
        String hq = hqOrEmpty().getJpayPhoneDialCodeYn();
        return JpayPhoneDialCodeUtil.resolveEnabled(merchantOv, hq, urlPhoneDialParam) ? "Y" : "N";
    }

    public String effectiveRememberMode(Long orgUnitId) {
        return UrlPayFollowHqYnUtil.normalizeStored(
                merchantField(orgUnitId, MerchantProfile::getCheckoutContactRememberMode));
    }

    /** 가맹이 상품명 사용을 본사설정 따름인지 */
    public boolean isProductNameUseFollowHq(Long orgUnitId) {
        return UrlPayFollowHqYnUtil.isFollowHq(merchantField(orgUnitId, MerchantProfile::getUrlPayProductNameUseYn));
    }

    public void putEffectiveDefaultProductIntoMap(Map<String, Object> data, Long orgUnitId,
                                                  Optional<MerchantDefaultProduct> merchantProduct) {
        if (data == null || orgUnitId == null) {
            return;
        }
        String useYn = effectiveProductNameUseYn(orgUnitId);
        data.put("urlPayProductNameUseYn", useYn);
        if (!"Y".equalsIgnoreCase(useYn)) {
            return;
        }
        if (isProductNameUseFollowHq(orgUnitId)) {
            HqApiConfig hq = hqOrEmpty();
            if (hq.getUrlPayDefaultProductName() != null && !hq.getUrlPayDefaultProductName().isBlank()) {
                data.put("defaultProductName", hq.getUrlPayDefaultProductName().trim());
            }
            if (hq.getUrlPayDefaultProductCode() != null && !hq.getUrlPayDefaultProductCode().isBlank()) {
                data.put("defaultProductCode", hq.getUrlPayDefaultProductCode().trim());
            }
            if (hq.getUrlPayDefaultProductDesc() != null && !hq.getUrlPayDefaultProductDesc().isBlank()) {
                data.put("defaultProductDesc", hq.getUrlPayDefaultProductDesc().trim());
            }
            /* 기본금액 — 결제창 프리필 없음(기존과 동일) */
            return;
        }
        if (merchantProduct != null && merchantProduct.isPresent()) {
            MerchantDefaultProduct p = merchantProduct.get();
            if (p.getProductName() != null && !p.getProductName().isBlank()) {
                data.put("defaultProductName", p.getProductName().trim());
            }
            if (p.getProductCode() != null && !p.getProductCode().isBlank()) {
                data.put("defaultProductCode", p.getProductCode().trim());
            }
            if (p.getProductDesc() != null && !p.getProductDesc().isBlank()) {
                data.put("defaultProductDesc", p.getProductDesc().trim());
            }
        }
    }

    public String effectiveLogoMode(Long orgUnitId) {
        return WebPaymentHeaderLogoModeUtil.resolveEffective(
                merchantField(orgUnitId, MerchantProfile::getWebPaymentHeaderLogoMode),
                hqOrEmpty().getWebPaymentHeaderLogoModeDefault());
    }

    public String effectiveSubtitleMode(Long orgUnitId) {
        return CheckoutHeaderSubtitleModeUtil.resolveEffective(
                merchantField(orgUnitId, MerchantProfile::getWebPaymentHeaderSubtitleMode),
                hqOrEmpty().getWebPaymentHeaderSubtitleModeDefault());
    }

    public void putEffectiveYnIntoMap(Map<String, Object> data, Long orgUnitId) {
        putEffectiveYnIntoMap(data, orgUnitId, UrlPayInputModeUtil.Channel.URL, null);
    }

    public void putEffectiveYnIntoMap(Map<String, Object> data, Long orgUnitId,
                                      UrlPayInputModeUtil.Channel channel, String urlPhoneDialParam) {
        if (data == null || orgUnitId == null) {
            return;
        }
        UrlPayInputModeUtil.Channel ch = channel != null ? channel : UrlPayInputModeUtil.Channel.URL;
        data.put("urlPayProductNameUseYn", effectiveProductNameUseYn(orgUnitId));
        data.put("urlPayCompanyNameShowYn", effectiveCompanyNameShowYn(orgUnitId));
        data.put("urlPayLangMenuUseYn", effectiveLangMenuUseYn(orgUnitId));
        data.put("urlPayShippingAddressUseYn", effectiveShippingAddressUseYn(orgUnitId));
        String urlNameYn = effectiveBuyerNameUseYn(orgUnitId);
        String apiNameYn = effectiveApiBuyerNameUseYn(orgUnitId);
        String effectiveNameYn = effectiveBuyerNameUseYnForChannel(orgUnitId, ch);
        /* 채널 실효값 — 결제창은 이 키로 성명 표시. URL/API 저장값은 별도 보관 */
        data.put("urlPayBuyerNameUseYn", effectiveNameYn);
        data.put("urlPayBuyerNameUseYnUrl", urlNameYn);
        data.put("apiBuyerNameUseYn", apiNameYn);
        data.put("urlPayBuyerNameUseYnChannel", ch.name());
        String emailYn = effectiveBuyerEmailUseYn(orgUnitId);
        String countryYn = effectiveBuyerCountryUseYn(orgUnitId);
        String phoneYn = effectiveBuyerPhoneUseYn(orgUnitId);
        String shipYn = effectiveShippingAddressUseYn(orgUnitId);
        data.put("urlPayBuyerEmailUseYn", emailYn);
        data.put("urlPayBuyerCountryUseYn", countryYn);
        data.put("urlPayBuyerPhoneUseYn", phoneYn);
        data.put("urlPayOrderNoShowYn", effectiveOrderNoShowYn(orgUnitId));
        String dialYn = effectivePhoneDialCodeYn(orgUnitId, urlPhoneDialParam);
        data.put("phoneDialCodeYn", dialYn);
        data.put("jpayPhoneDialCodeYn", dialYn);
        /* 전 PG 공통 — 레거시 JPAY checkoutFieldMode 호환(개별 토글 우선) */
        if (!data.containsKey("checkoutFieldMode")) {
            data.put("checkoutFieldMode",
                    CheckoutBuyerContactUtil.toLegacyCheckoutFieldMode(emailYn, countryYn, phoneYn, shipYn));
        }
        data.put("checkoutContactRememberMode", effectiveRememberMode(orgUnitId));
        redirectCheckoutCopyService.putIntoCheckoutMap(data, orgUnitId);
    }

    /** 결제창 주문번호 행 — 가맹 FOLLOW_HQ|Y|N → 본사 기본(기본 N). 백단 orderNo 는 유지. */
    public String effectiveOrderNoShowYn(Long orgUnitId) {
        return UrlPayFollowHqYnUtil.resolveEffective(
                merchantField(orgUnitId, MerchantProfile::getUrlPayOrderNoShowYn),
                hqOrEmpty().getUrlPayOrderNoShowDefaultYn(),
                "N");
    }

    private String resolveBuyerContactYn(Long orgUnitId,
                                         java.util.function.Function<MerchantProfile, String> merchantGetter,
                                         java.util.function.Function<UrlPayCheckoutFieldPreset, String> presetGetter,
                                         String hqDefaultYn,
                                         String fallbackYn) {
        Optional<MerchantProfile> mpOpt = orgUnitId == null
                ? Optional.empty()
                : merchantProfileRepository.findByOrgUnitId(orgUnitId);
        Long presetId = mpOpt.map(MerchantProfile::getUrlPayCheckoutFieldPresetId).orElse(null);
        if (presetId != null) {
            try {
                Optional<UrlPayCheckoutFieldPreset> preset = checkoutFieldPresetService.findById(presetId);
                if (preset.isPresent()) {
                    return UrlPayFollowHqYnUtil.normalizeHqDefault(presetGetter.apply(preset.get()), fallbackYn);
                }
            } catch (Exception ignored) {
                /* fall through */
            }
        }
        /* 프리셋 비활성(NULL) — 가맹 Y/N 우선, FOLLOW_HQ 이면 본사 기본 */
        String stored = UrlPayFollowHqYnUtil.normalizeStored(mpOpt.map(merchantGetter).orElse(null));
        if (!UrlPayFollowHqYnUtil.FOLLOW_HQ.equals(stored)) {
            return stored;
        }
        return UrlPayFollowHqYnUtil.normalizeHqDefault(hqDefaultYn, fallbackYn);
    }

    private String merchantField(Long orgUnitId, java.util.function.Function<MerchantProfile, String> getter) {
        Optional<MerchantProfile> mp = merchantProfileRepository.findByOrgUnitId(orgUnitId);
        return mp.map(getter).orElse(null);
    }
}
