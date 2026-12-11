package com.pg.service;

import com.pg.entity.PgTrnsctn;
import com.pg.integration.pg.PgVendor;
import com.pg.repository.PgTrnsctnRepository;
import com.pg.util.TxnOutcomeReasonApplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BlockedCustomerStartupService {

    private static final Logger log = LoggerFactory.getLogger(BlockedCustomerStartupService.class);

    private final BlockedCustomerService blockedCustomerService;
    private final PgTrnsctnRepository pgTrnsctnRepository;
    private final KsnetFailureReasonService ksnetFailureReasonService;
    private final HqBlockedCustomerPolicyService policyService;

    public BlockedCustomerStartupService(BlockedCustomerService blockedCustomerService,
                                         PgTrnsctnRepository pgTrnsctnRepository,
                                         KsnetFailureReasonService ksnetFailureReasonService,
                                         HqBlockedCustomerPolicyService policyService) {
        this.blockedCustomerService = blockedCustomerService;
        this.pgTrnsctnRepository = pgTrnsctnRepository;
        this.ksnetFailureReasonService = ksnetFailureReasonService;
        this.policyService = policyService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        Thread t = new Thread(this::runQuietly, "blocked-customer-backfill");
        t.setDaemon(true);
        t.start();
    }

    private void runQuietly() {
        try {
            policyService.getOrCreate();
            rewriteHistoricalKsnetTimeouts();
            blockedCustomerService.moveAutoRegistrationsToPending();
            blockedCustomerService.backfillFromHistory();
        } catch (Exception e) {
            log.warn("차단고객 기존 분석 실패: {}", e.getMessage());
        }
    }

    @Transactional
    public void rewriteHistoricalKsnetTimeouts() {
        List<PgTrnsctn> rows = pgTrnsctnRepository.findByOutcomeReasonCodeOrReasonContaining(
                "KSNET_PENDING_EXPIRED", "결제 시간 초과(미완료)");
        int n = 0;
        for (PgTrnsctn t : rows) {
            if (t.getVan() == null || !PgVendor.isKsnetFamily(t.getVan())) {
                continue;
            }
            String reason = t.getOutcomeReason() != null ? t.getOutcomeReason() : "";
            if (!reason.contains("결제 시간 초과(미완료)") && !"KSNET_PENDING_EXPIRED".equals(t.getOutcomeReasonCode())) {
                continue;
            }
            if (!reason.contains("결제 시간 초과(미완료)")) {
                continue;
            }
            var analyzed = ksnetFailureReasonService.analyzeExpired(t, 30);
            String message = analyzed.message() != null ? analyzed.message().trim() : "";
            if (message.isBlank()) {
                continue;
            }
            if (message.length() > 2000) {
                message = message.substring(0, 2000);
            }
            t.setOutcomeReason(message);
            t.setOutcomeReasonCode(analyzed.code());
            t.setOutcomeReasonSource(TxnOutcomeReasonApplier.SOURCE_ICOPAY);
            t.setOutcomeReasonAt(java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Bangkok")));
            if (analyzed.cardMasked() != null && !analyzed.cardMasked().isBlank()
                    && (t.getCardPanDisplay() == null || t.getCardPanDisplay().isBlank() || "-".equals(t.getCardPanDisplay().trim()))) {
                String display = KsnetSaleRecordService.normalizeCardPanDisplay(analyzed.cardMasked());
                if (!display.isBlank()) {
                    t.setCardPanDisplay(display.length() > 32 ? display.substring(0, 32) : display);
                }
            }
            pgTrnsctnRepository.save(t);
            n++;
        }
        if (n > 0) {
            log.info("KSNET 시간초과 실패사유 보강 {}건", n);
        }
    }
}
