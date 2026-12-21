package com.pg.service;

import com.pg.entity.OrgUnit;
import com.pg.entity.PgTrnsctn;
import com.pg.integration.pg.PgVendor;
import com.pg.receipt.TransactionReceiptEmailService;
import com.pg.repository.OrgUnitRepository;
import com.pg.repository.PgTrnsctnRepository;
import com.pg.util.LedgerPaidAtClock;
import com.pg.util.PgTrnsctnOrderLookup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Omise 승인 전후 {@code pg_trnsctn} 대기·확정. */
@Service
public class OmiseSaleRecordService {

    private static final Logger log = LoggerFactory.getLogger(OmiseSaleRecordService.class);

    private final PgTrnsctnRepository pgTrnsctnRepository;
    private final OrgUnitRepository orgUnitRepository;
    private final TransactionReceiptEmailService transactionReceiptEmailService;
    private final MerchantOutboundNotifyService merchantOutboundNotifyService;
    private final PayCardFailCooldownService payCardFailCooldownService;

    public OmiseSaleRecordService(PgTrnsctnRepository pgTrnsctnRepository,
                                  OrgUnitRepository orgUnitRepository,
                                  @Lazy TransactionReceiptEmailService transactionReceiptEmailService,
                                  @Lazy MerchantOutboundNotifyService merchantOutboundNotifyService,
                                  PayCardFailCooldownService payCardFailCooldownService) {
        this.pgTrnsctnRepository = pgTrnsctnRepository;
        this.orgUnitRepository = orgUnitRepository;
        this.transactionReceiptEmailService = transactionReceiptEmailService;
        this.merchantOutboundNotifyService = merchantOutboundNotifyService;
        this.payCardFailCooldownService = payCardFailCooldownService;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordOrTouchPending(Long orgUnitId, String orderNo, BigDecimal amount, String currency,
                                     String productName, String chargeId, String txnOrigin,
                                     BigDecimal shopperDisplayAmount, String shopperDisplayCurrency,
                                     String pgOrderRef, Map<String, Object> saleBody) {
        try {
            Optional<OrgUnit> ouOpt = orgUnitRepository.findById(orgUnitId);
            if (ouOpt.isEmpty() || orderNo == null || orderNo.isBlank()) {
                return;
            }
            String mid = ouOpt.get().getCode();
            Optional<PgTrnsctn> existing = PgTrnsctnOrderLookup.findPreferredByMerchantAndOrder(
                    pgTrnsctnRepository, mid, orderNo.trim());
            PgTrnsctn t = existing.filter(x -> PgVendor.isOmiseFamily(x.getVan())).orElse(null);
            if (t == null) {
                t = new PgTrnsctn();
                t.setTrnId("OM" + UUID.randomUUID().toString().replace("-", "").substring(0, 18));
                t.setMerchantId(mid);
                t.setOrderNo(orderNo.trim());
                t.setCreatedAt(LocalDateTime.now(PendingTxnExpireService.TXN_WALL_ZONE));
            }
            t.setVan(PgVendor.OMISE);
            t.setStatus("08");
            if (amount != null) {
                t.setAmtKrw(amount);
                t.setTotalAmt(amount);
            }
            if (currency != null && !currency.isBlank()) {
                t.setCurType(currency.trim().toUpperCase());
            }
            if (productName != null && !productName.isBlank()) {
                String pn = productName.length() > 100 ? productName.substring(0, 100) : productName;
                t.setCustomerNm(pn);
            }
            if (pgOrderRef != null && !pgOrderRef.isBlank()) {
                String pr = pgOrderRef.trim();
                t.setPayNo(pr.length() > 50 ? pr.substring(0, 50) : pr);
            } else if (t.getPayNo() == null || t.getPayNo().isBlank()) {
                t.setPayNo(orderNo.trim().length() > 50 ? orderNo.trim().substring(0, 50) : orderNo.trim());
            }
            if (chargeId != null && !chargeId.isBlank()) {
                t.setChillTransactionId(chargeId.trim());
            }
            if (txnOrigin != null && !txnOrigin.isBlank()) {
                t.setOrigin(txnOrigin);
            }
            if (shopperDisplayAmount != null) {
                t.setDisplayAmt(shopperDisplayAmount);
            }
            if (shopperDisplayCurrency != null && !shopperDisplayCurrency.isBlank()) {
                t.setDisplayCurType(shopperDisplayCurrency.trim().toUpperCase());
            }
            t.setPaymentChannel("CARD");
            if (saleBody != null && !saleBody.isEmpty()) {
                com.pg.util.UrlPaySaleTxnFieldApplier.apply(t, saleBody);
                com.pg.util.UrlPaySaleTxnFieldApplier.ensureUrlWebDevice(t, txnOrigin);
            } else {
                com.pg.util.UrlPaySaleTxnFieldApplier.ensureUrlWebDevice(t, txnOrigin);
            }
            pgTrnsctnRepository.save(t);
        } catch (Exception e) {
            log.warn("OMISE pending txn 실패: {}", e.getMessage());
        }
    }

    public Optional<PgTrnsctn> findByMerchantAndOrder(String merchantId, String orderNo) {
        if (merchantId == null || merchantId.isBlank() || orderNo == null || orderNo.isBlank()) {
            return Optional.empty();
        }
        Optional<PgTrnsctn> txn = PgTrnsctnOrderLookup.findPreferredByMerchantAndOrder(
                pgTrnsctnRepository, merchantId.trim(), orderNo.trim());
        if (txn.isEmpty() || !PgVendor.isOmiseFamily(txn.get().getVan())) {
            return Optional.empty();
        }
        return txn;
    }

    public Map<String, Object> lookupCompIdForNoti(String orderOrRef) {
        Map<String, Object> m = new java.util.LinkedHashMap<>();
        String q = orderOrRef != null ? orderOrRef.trim() : "";
        if (q.isBlank()) {
            m.put("success", false);
            m.put("errorCode", "NOT_FOUND");
            m.put("message", "order required");
            return m;
        }
        Optional<PgTrnsctn> byPay = pgTrnsctnRepository.findFirstByPayNoOrderByCreatedAtDesc(q);
        if (byPay.isPresent() && PgVendor.isOmiseFamily(byPay.get().getVan())) {
            return okLookup(byPay.get());
        }
        Optional<PgTrnsctn> byChill = pgTrnsctnRepository.findFirstByChillTransactionIdOrderByCreatedAtDesc(q);
        if (byChill.isPresent() && PgVendor.isOmiseFamily(byChill.get().getVan())) {
            return okLookup(byChill.get());
        }
        for (PgTrnsctn t : pgTrnsctnRepository.findByOrderNoOrderByCreatedAtDesc(q)) {
            if (PgVendor.isOmiseFamily(t.getVan())) {
                return okLookup(t);
            }
        }
        m.put("success", false);
        m.put("errorCode", "NOT_FOUND");
        m.put("message", "not found");
        return m;
    }

    private static Map<String, Object> okLookup(PgTrnsctn t) {
        Map<String, Object> m = new java.util.LinkedHashMap<>();
        m.put("success", true);
        m.put("compId", t.getMerchantId());
        m.put("orderNo", t.getOrderNo());
        m.put("payNo", t.getPayNo());
        m.put("chargeId", t.getChillTransactionId());
        return m;
    }

    @Transactional
    public Optional<PgTrnsctn> applyChargeOutcome(String orderNo, String compId, String chargeId,
                                                  String status, String approvalNo) {
        if (orderNo == null || orderNo.isBlank() || compId == null || compId.isBlank()) {
            return Optional.empty();
        }
        Optional<PgTrnsctn> txn = PgTrnsctnOrderLookup.findByMerchantOrderOrPayNo(
                pgTrnsctnRepository, compId.trim(), orderNo.trim());
        if (txn.isEmpty() || !PgVendor.isOmiseFamily(txn.get().getVan())) {
            return Optional.empty();
        }
        PgTrnsctn t = txn.get();
        String prevStatus = t.getStatus();
        String prevReason = t.getOutcomeReasonCode();
        String st = status != null ? status.trim().toLowerCase() : "";
        String stNow = t.getStatus() != null ? t.getStatus().trim() : "";
        if (("successful".equals(st) || "paid".equals(st) || "success".equals(st))
                && ("10".equals(stNow) || "00".equals(stNow))) {
            return Optional.of(t);
        }
        if ("successful".equals(st) || "paid".equals(st) || "success".equals(st)) {
            t.setStatus("10");
            t.setPaidAt(LedgerPaidAtClock.now());
            t.setChillPaymentStatus("Paid");
        } else if ("failed".equals(st) || "expired".equals(st) || "reversed".equals(st)) {
            t.setStatus("99");
        } else if ("pending".equals(st)) {
            t.setStatus("08");
        }
        if (chargeId != null && !chargeId.isBlank()) {
            t.setChillTransactionId(chargeId.trim());
        }
        if (approvalNo != null && !approvalNo.isBlank()) {
            t.setApprovalNo(approvalNo.trim().length() > 50
                    ? approvalNo.trim().substring(0, 50) : approvalNo.trim());
        }
        t.setVan(PgVendor.OMISE);
        PgTrnsctn saved = pgTrnsctnRepository.save(t);
        payCardFailCooldownService.applyFromTxn(PgVendor.OMISE, saved, prevStatus, prevReason);
        try {
            transactionReceiptEmailService.scheduleIfDue(saved);
        } catch (Exception ex) {
            log.warn("OMISE 거래 영수증 메일 실패 trnId={}: {}", saved.getTrnId(), ex.getMessage());
        }
        if ("10".equals(saved.getStatus()) || "99".equals(saved.getStatus())) {
            try {
                merchantOutboundNotifyService.scheduleAfterTxnCommit(saved, null, "OMISE_WEBHOOK");
            } catch (Exception e) {
                log.warn("OMISE merchant notify: {}", e.getMessage());
            }
        }
        return Optional.of(saved);
    }
}
