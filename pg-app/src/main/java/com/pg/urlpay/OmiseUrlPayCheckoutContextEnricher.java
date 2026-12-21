package com.pg.urlpay;

import com.pg.entity.MerchantProfile;
import com.pg.entity.PgAgency;
import com.pg.integration.pg.PgVendor;
import com.pg.integration.pg.omise.OmiseCredentials;
import com.pg.repository.PgAgencyRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Omise checkout-context — THB 신용카드 INLINE + Omise.js publicKey. */
@Component
public class OmiseUrlPayCheckoutContextEnricher implements UrlPayCheckoutContextEnricher {

    private final PgAgencyRepository pgAgencyRepository;

    public OmiseUrlPayCheckoutContextEnricher(PgAgencyRepository pgAgencyRepository) {
        this.pgAgencyRepository = pgAgencyRepository;
    }

    @Override
    public boolean supports(UrlPayVendorCapability capability) {
        return capability != null
                && PgVendor.OMISE.equals(capability.vendorFamily())
                && UrlPayInlineWidgetKind.OMISE_INLINE.equals(capability.inlineWidgetKind());
    }

    @Override
    public void enrich(Map<String, Object> data,
                       Long orgUnitId,
                       Optional<MerchantProfile> profile,
                       HttpServletRequest request) {
        data.put("pgVendor", "ICOPAY");
        data.put("integrationMode", "INLINE");
        data.put("paymentUiMode", "INLINE");
        data.put("omiseCardOnly", true);
        List<Map<String, Object>> methods = new ArrayList<>();
        Map<String, Object> card = new LinkedHashMap<>();
        card.put("key", "CARD");
        card.put("label", "Credit Card");
        methods.add(card);
        data.put("omisePaymentMethods", methods);
        data.put("paymentMethods", methods);

        String opPg = String.valueOf(data.getOrDefault("urlPayOperationalPgCd", "")).trim();
        Optional<PgAgency> agency = opPg.isEmpty() ? Optional.empty() : pgAgencyRepository.findByPgCd(opPg);
        OmiseCredentials creds = agency.map(OmiseCredentials::fromAgency)
                .orElseGet(() -> OmiseCredentials.fromAgency(null));
        data.put("omiseSandbox", creds.sandbox());
        if (!creds.publicKey().isBlank()) {
            data.put("omisePublicKey", creds.publicKey());
        }
        data.put("omiseJsUrl", creds.jsSdkUrl());
    }
}
