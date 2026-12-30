package com.pg.crypto;

import com.pg.entity.CommissionPolicy;
import com.pg.entity.CryptoDepositTxn;
import com.pg.entity.PgTrnsctn;
import com.pg.integration.pg.PgVendor;
import com.pg.merchantdeploy.MerchantCheckoutLangUtil;
import com.pg.receipt.TransactionReceiptEmailService;
import com.pg.repository.CryptoDepositTxnRepository;
import com.pg.repository.PgTrnsctnRepository;
import com.pg.service.CommissionService;
import com.pg.urlpay.PhoneDialCodeCatalog;
import com.pg.util.CommissionFeeChannel;
import com.pg.util.PercentDecimalHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

/**
 * 크립토 확정 입금 시 CRYPTO 수수료 과금(=카드 승인 성공과 동일 취급).
 * 결제내역({@link PgTrnsctn} status=10) 적재 + deposit.fee_amt 스냅샷.
 */
@Service
public class CryptoCommissionChargeService {

    private static final Logger log = LoggerFactory.getLogger(CryptoCommissionChargeService.class);
    public static final String ORIGIN_CRYPTO = "CRYPTO";

    private final CommissionService commissionService;
    private final PgTrnsctnRepository pgTrnsctnRepository;
    private final CryptoDepositTxnRepository depositTxnRepository;
    private final TransactionReceiptEmailService transactionReceiptEmailService;

    public CryptoCommissionChargeService(CommissionService commissionService,
                                         PgTrnsctnRepository pgTrnsctnRepository,
                                         CryptoDepositTxnRepository depositTxnRepository,
                                         @Lazy TransactionReceiptEmailService transactionReceiptEmailService) {
        this.commissionService = commissionService;
        this.pgTrnsctnRepository = pgTrnsctnRepository;
        this.depositTxnRepository = depositTxnRepository;
        this.transactionReceiptEmailService = transactionReceiptEmailService;
    }

    /**
     * 확정 입금 후 1회 과금. 이미 fee_charged_yn=Y 이면 스킵(거래명세서 미발송 시 재시도).
     * @return 산정된 수수료(없으면 0)
     */
    @Transactional
    public BigDecimal chargeOnConfirmedDeposit(CryptoDepositTxn deposit) {
        if (deposit == null || deposit.getId() == null) {
            return BigDecimal.ZERO;
        }
        if ("Y".equalsIgnoreCase(deposit.getFeeChargedYn())) {
            scheduleReceiptEmail(deposit);
            return deposit.getFeeAmt() != null ? deposit.getFeeAmt() : BigDecimal.ZERO;
        }
        String mid = deposit.getCompId() != null ? deposit.getCompId().trim() : "";
        BigDecimal amount = deposit.getAmount() != null ? deposit.getAmount() : BigDecimal.ZERO;
        CommissionPolicy pol = commissionService.resolveCommissionPolicyForSettlement(mid, CommissionFeeChannel.CRYPTO);
        BigDecimal fee = computeCryptoFee(amount, pol);

        String trnId = deposit.getPayTrnId();
        PgTrnsctn t;
        if (trnId == null || trnId.isBlank()) {
            trnId = newTrnId();
            t = new PgTrnsctn();
            t.setTrnId(trnId);
            deposit.setPayTrnId(trnId);
        } else {
            final String existingTrnId = trnId.trim();
            t = pgTrnsctnRepository.findById(existingTrnId).orElseGet(() -> {
                PgTrnsctn n = new PgTrnsctn();
                n.setTrnId(existingTrnId);
                return n;
            });
        }
        populatePgTrnsctnFromDeposit(t, deposit, fee);
        pgTrnsctnRepository.save(t);

        deposit.setFeeAmt(fee);
        deposit.setFeeChargedYn("Y");
        depositTxnRepository.save(deposit);
        log.info("crypto fee charged depositId={} mid={} fee={} trnId={}",
                deposit.getId(), mid, PercentDecimalHelper.toPlainAmountOneDecimal(fee), trnId);
        transactionReceiptEmailService.scheduleIfDue(t);
        return fee;
    }

    private void scheduleReceiptEmail(CryptoDepositTxn deposit) {
        String trnId = deposit.getPayTrnId();
        if (trnId != null && !trnId.isBlank()) {
            transactionReceiptEmailService.scheduleIfDueByTrnId(trnId.trim());
        }
    }

    private static void populatePgTrnsctnFromDeposit(PgTrnsctn t, CryptoDepositTxn deposit, BigDecimal fee) {
        String mid = deposit.getCompId() != null ? deposit.getCompId().trim() : "";
        t.setMerchantId(mid.length() > 20 ? mid.substring(0, 20) : mid);
        t.setServiceType("CRYPTO");
        t.setStatus("10");
        t.setOrigin(ORIGIN_CRYPTO);
        t.setVan(PgVendor.CRYPTO.length() > 10 ? PgVendor.CRYPTO.substring(0, 10) : PgVendor.CRYPTO);
        String on = deposit.getOrderNo() != null ? deposit.getOrderNo().trim() : "";
        t.setOrderNo(on.length() > 64 ? on.substring(0, 64) : on);
        String product = deposit.getProductName() != null ? deposit.getProductName().trim() : "";
        if (!product.isBlank()) {
            t.setPayNo(product.length() > 50 ? product.substring(0, 50) : product);
        }
        BigDecimal quoteAmt = deposit.getAmount() != null ? deposit.getAmount() : BigDecimal.ZERO;
        t.setAmtKrw(quoteAmt);
        t.setCurType(CryptoCheckoutService.QUOTE_CURRENCY.length() > 3
                ? CryptoCheckoutService.QUOTE_CURRENCY.substring(0, 3)
                : CryptoCheckoutService.QUOTE_CURRENCY);
        if (deposit.getDisplayCurrency() != null && !deposit.getDisplayCurrency().isBlank()) {
            String dc = deposit.getDisplayCurrency().trim().toUpperCase(Locale.ROOT);
            t.setDisplayCurType(dc.length() > 10 ? dc.substring(0, 10) : dc);
        }
        if (deposit.getDisplayAmount() != null) {
            t.setDisplayAmt(deposit.getDisplayAmount());
        }
        t.setCustomerNm(truncate(deposit.getBuyerName(), 200));
        String email = deposit.getBuyerEmail() != null ? deposit.getBuyerEmail().trim() : "";
        t.setCustomerId(truncate(!email.isBlank() ? email : "guest", 100));
        t.setCustomerTel(formatBuyerTel(deposit));
        String asset = deposit.getAssetCode() != null ? deposit.getAssetCode().trim().toUpperCase(Locale.ROOT) : "";
        String network = deposit.getNetworkCode() != null ? deposit.getNetworkCode().trim().toUpperCase(Locale.ROOT) : "";
        if (!asset.isBlank() && !network.isBlank()) {
            t.setPaymentChannel(truncate(asset + " / " + network, 80));
        } else if (!network.isBlank()) {
            t.setPaymentChannel(truncate(network, 80));
        }
        t.setChillPaymentStatus("CRYPTO_CONFIRMED");
        t.setChillTransactionId(truncate(deposit.getDepositTxHash(), 64));
        t.setPaidAt(deposit.getConfirmedAt() != null ? deposit.getConfirmedAt() : LocalDateTime.now());
        t.setSettledYn("N");
        if (fee != null && fee.compareTo(BigDecimal.ZERO) > 0) {
            t.setChillFeeAmt(fee);
        }
        MerchantCheckoutLangUtil.applyToTxn(t, deposit.getCheckoutLang());
    }

    private static String formatBuyerTel(CryptoDepositTxn deposit) {
        if (deposit == null) {
            return null;
        }
        String phone = deposit.getBuyerPhone() != null ? deposit.getBuyerPhone().trim() : "";
        if (phone.isBlank()) {
            return null;
        }
        String country = deposit.getBuyerCountryIso2() != null ? deposit.getBuyerCountryIso2().trim() : "";
        String dial = PhoneDialCodeCatalog.dialForIso2(country);
        String formatted;
        if (dial != null && !dial.isBlank() && !phone.startsWith("+")) {
            formatted = dial + " " + phone;
        } else {
            formatted = phone;
        }
        return formatted.length() > 50 ? formatted.substring(0, 50) : formatted;
    }

    /** 매입% + 에스크로% + 인증(건) + 결제% + 건당 */
    public static BigDecimal computeCryptoFee(BigDecimal amount, CommissionPolicy pol) {
        if (amount == null || amount.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        if (pol == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal pct = nz(pol.getPayRate())
                .add(nz(pol.getAcquisitionOpsFeePct()))
                .add(nz(pol.getEscrowOpsFeePct()));
        BigDecimal pctAmt = amount.multiply(pct).divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP);
        BigDecimal fixed = nz(pol.getPerTxFee()).add(nz(pol.getAuthFeePerTx()));
        return pctAmt.add(fixed).setScale(8, RoundingMode.HALF_UP);
    }

    private static BigDecimal nz(BigDecimal v) {
        return v != null ? v : BigDecimal.ZERO;
    }

    private static String newTrnId() {
        String u = UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT);
        return "CR" + (u.length() <= 18 ? u : u.substring(0, 18));
    }

    private static String truncate(String s, int max) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.length() <= max ? t : t.substring(0, max);
    }
}