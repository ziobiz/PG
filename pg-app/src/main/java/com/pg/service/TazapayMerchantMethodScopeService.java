package com.pg.service;

import com.pg.entity.HqApiConfig;
import com.pg.entity.MerchantPgBinding;
import com.pg.integration.pg.PgVendor;
import com.pg.repository.HqApiConfigRepository;
import com.pg.repository.MerchantPgBindingRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * tp(Tazapay) 가맹 실효 결제수단 = 본사 허용 ∩ 가맹 바인딩 {@code tazapayMethodScope}.
 */
@Service
public class TazapayMerchantMethodScopeService {

    private final HqApiConfigRepository hqApiConfigRepository;
    private final MerchantPgBindingRepository merchantPgBindingRepository;
    private final ChillPayService chillPayService;

    public TazapayMerchantMethodScopeService(HqApiConfigRepository hqApiConfigRepository,
                                            MerchantPgBindingRepository merchantPgBindingRepository,
                                            ChillPayService chillPayService) {
        this.hqApiConfigRepository = hqApiConfigRepository;
        this.merchantPgBindingRepository = merchantPgBindingRepository;
        this.chillPayService = chillPayService;
    }

    public String hqMethodsCsv() {
        return hqApiConfigRepository.findAll().stream().findFirst()
                .map(HqApiConfig::getTazapayMethodsVisible)
                .filter(s -> s != null && !s.isBlank())
                .orElse(TazapayPaymentMethodCatalog.DEFAULT_VISIBLE_CSV);
    }

    public List<String> resolveVisibleForOrg(Long orgUnitId) {
        String hq = hqMethodsCsv();
        MerchantPgBinding binding = resolveMerchantBinding(orgUnitId);
        String scope = binding != null ? nz(binding.getTazapayMethodScope()) : "";
        String brand = binding != null ? binding.getCardBrandScope() : "ALL";
        return TazapayPaymentMethodCatalog.resolveMerchantVisible(hq, scope, brand);
    }

    public String resolveMerchantScopeCsv(Long orgUnitId) {
        MerchantPgBinding binding = resolveMerchantBinding(orgUnitId);
        return binding != null ? nz(binding.getTazapayMethodScope()) : "";
    }

    private MerchantPgBinding resolveMerchantBinding(Long orgUnitId) {
        if (orgUnitId == null) {
            return null;
        }
        Optional<MerchantPgBinding> op = chillPayService.findOperationalWebBindingForUrlPay(orgUnitId);
        if (op.isPresent() && isTazapayBinding(op.get())) {
            return op.get();
        }
        /* 운영 WEB이 다른 PG여도 tp 바인딩이 있으면 그 스코프 사용 */
        List<MerchantPgBinding> all = merchantPgBindingRepository.findByOrgUnitIdOrderBySortOrderAsc(orgUnitId);
        for (MerchantPgBinding b : all) {
            if (!isActiveOperational(b) || !isTazapayBinding(b)) {
                continue;
            }
            String pm = b.getPayMethod();
            if (pm == null || pm.isBlank() || "WEB".equalsIgnoreCase(pm.trim())
                    || "APM".equalsIgnoreCase(pm.trim())) {
                return b;
            }
        }
        return null;
    }

    public boolean isAllowed(Long orgUnitId, String methodKey) {
        return TazapayPaymentMethodCatalog.isMethodAllowed(resolveVisibleForOrg(orgUnitId), methodKey);
    }

    public static String normalizeScopeForPersist(String pgCd, String scope) {
        if (pgCd == null || !PgVendor.isTazapayFamily(pgCd.trim().toUpperCase(Locale.ROOT))) {
            return "";
        }
        return TazapayPaymentMethodCatalog.normalizeScopeForPersist(scope);
    }

    private static boolean isTazapayBinding(MerchantPgBinding b) {
        return b != null && b.getPgCd() != null && PgVendor.isTazapayFamily(b.getPgCd());
    }

    private static boolean isActiveOperational(MerchantPgBinding b) {
        if (b == null) {
            return false;
        }
        if (b.getOperationalYn() == null || !"Y".equalsIgnoreCase(b.getOperationalYn().trim())) {
            return false;
        }
        return b.getActivationYn() == null || "Y".equalsIgnoreCase(b.getActivationYn().trim());
    }

    private static String nz(String s) {
        return s == null ? "" : s.trim();
    }

    public List<String> resolveOrEmpty(Long orgUnitId) {
        List<String> v = resolveVisibleForOrg(orgUnitId);
        return v != null ? v : new ArrayList<>();
    }
}
