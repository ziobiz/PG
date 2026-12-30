package com.pg.receipt;

import com.pg.entity.MerchantPgBinding;
import com.pg.entity.MerchantProfile;
import com.pg.entity.OrgUnit;
import com.pg.entity.PgAgency;
import com.pg.entity.PgTrnsctn;
import com.pg.merchantdeploy.MerchantCheckoutLangUtil;
import com.pg.repository.MerchantPgBindingRepository;
import com.pg.repository.MerchantProfileRepository;
import com.pg.repository.OrgUnitRepository;
import com.pg.repository.PgAgencyRepository;
import com.pg.repository.PgTrnsctnRepository;
import com.pg.service.HqLedgerSysSettingsService;
import com.pg.service.LedgerSmtpMailService;
import com.pg.service.MailSendLogService;
import com.pg.splitpay.SplitPayMailLocaleUtil;
import com.pg.urlpay.PhoneDialCodeCatalog;
import com.pg.util.PayerContactDisplayUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class TransactionReceiptEmailService {

    private static final Logger log = LoggerFactory.getLogger(TransactionReceiptEmailService.class);
    private static final String STATUS_PAID = "10";
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s<>]+@[^@\\s<>]+\\.[^@\\s<>]+$");

    public static final String MAIL_KIND = "RECEIPT_TXN";

    private final PgTrnsctnRepository pgTrnsctnRepository;
    private final OrgUnitRepository orgUnitRepository;
    private final MerchantProfileRepository merchantProfileRepository;
    private final MerchantPgBindingRepository merchantPgBindingRepository;
    private final PgAgencyRepository pgAgencyRepository;
    private final TransactionReceiptEmailPolicyService policyService;
    private final HqLedgerSysSettingsService hqLedgerSysSettingsService;
    private final LedgerSmtpMailService ledgerSmtpMailService;
    private final MailSendLogService mailSendLogService;

    public TransactionReceiptEmailService(PgTrnsctnRepository pgTrnsctnRepository,
                                            OrgUnitRepository orgUnitRepository,
                                            MerchantProfileRepository merchantProfileRepository,
                                            MerchantPgBindingRepository merchantPgBindingRepository,
                                            PgAgencyRepository pgAgencyRepository,
                                            TransactionReceiptEmailPolicyService policyService,
                                            HqLedgerSysSettingsService hqLedgerSysSettingsService,
                                            LedgerSmtpMailService ledgerSmtpMailService,
                                            MailSendLogService mailSendLogService) {
        this.pgTrnsctnRepository = pgTrnsctnRepository;
        this.orgUnitRepository = orgUnitRepository;
        this.merchantProfileRepository = merchantProfileRepository;
        this.merchantPgBindingRepository = merchantPgBindingRepository;
        this.pgAgencyRepository = pgAgencyRepository;
        this.policyService = policyService;
        this.hqLedgerSysSettingsService = hqLedgerSysSettingsService;
        this.ledgerSmtpMailService = ledgerSmtpMailService;
        this.mailSendLogService = mailSendLogService;
    }

    /**
     * 전산설정 — 샘플 HTML 거래명세서 테스트 발송.
     * @param body toEmail(필수), lang, acquirer, paymentSwitcher, paymentProvider, merchant
     */
    public void sendTestReceipt(Map<String, Object> body) {
        if (body == null) {
            throw new IllegalArgumentException("요청 본문이 없습니다.");
        }
        String to = str(body.get("toEmail"));
        if (to.isBlank()) {
            to = str(body.get("testRecipientEmail"));
        }
        if (to.isBlank() || !EMAIL.matcher(to).matches()) {
            throw new IllegalArgumentException("받는사람 이메일을 올바르게 입력하세요.");
        }
        String acquirer = str(body.get("acquirer"));
        String switcher = str(body.get("paymentSwitcher"));
        String provider = str(body.get("paymentProvider"));
        String merchant = str(body.get("merchant"));
        if (acquirer.isBlank() && switcher.isBlank() && provider.isBlank() && merchant.isBlank()) {
            throw new IllegalArgumentException("Acquirer·Payment Switcher·Payment Provider·Merchant 중 하나 이상 입력하세요.");
        }
        String lang = MerchantCheckoutLangUtil.normalize(str(body.get("lang")));
        if (lang.isEmpty()) {
            lang = MerchantCheckoutLangUtil.normalize(str(body.get("langCode")));
        }
        if (lang.isEmpty()) {
            lang = "ENG";
        }
        lang = SplitPayMailLocaleUtil.normalize(lang);

        String sampleEmail = to;
        TransactionReceiptHtmlRenderer.TransactionReceiptViewModel vm =
                TransactionReceiptHtmlRenderer.TransactionReceiptViewModel.builder()
                        .lang(lang)
                        .currency(nzOr(str(body.get("currency")), "JPY"))
                        .amount(parseAmount(body.get("amount"), "1000"))
                        .acquirer(acquirer)
                        .paymentSwitcher(switcher)
                        .paymentProvider(provider)
                        .merchant(merchant)
                        .transactionId("TEST-" + System.currentTimeMillis())
                        .customerEmail(sampleEmail)
                        .customerTel(nzOr(str(body.get("customerTel")), "+81-90-1234-5678"))
                        .serviceItem(nzOr(str(body.get("serviceItem")), "ICOPAY Test Receipt"))
                        .orderNumber(nzOr(str(body.get("orderNumber")), "ORD-TEST-001"))
                        .cardholder(nzOr(str(body.get("cardholder")), "TEST CARDHOLDER"))
                        .authorizedDateTime(java.time.LocalDateTime.now()
                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                        .approvalCode("TESTOK")
                        .paymentMethod("Credit/Debit Card")
                        .outcomeKind(TransactionReceiptOutcome.PAID)
                        .build();
        String subject = "[TEST] " + TransactionReceiptEmailI18n.subject(lang);
        String html = TransactionReceiptHtmlRenderer.render(vm);
        String plain = TransactionReceiptHtmlRenderer.renderPlainText(vm);
        var smtp = hqLedgerSysSettingsService.getOrCreate();
        try {
            ledgerSmtpMailService.sendHtml(smtp, to, subject, html, plain);
            mailSendLogService.append(MailSendLogService.KIND_RECEIPT_TEST, MailSendLogService.STATUS_SUCCESS,
                    to, subject, plain, html, null, null, null);
        } catch (Exception ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            mailSendLogService.append(MailSendLogService.KIND_RECEIPT_TEST, MailSendLogService.STATUS_FAIL,
                    to, subject, plain, html, msg, null, null);
            throw new IllegalStateException("테스트 메일 발송 실패: " + msg, ex);
        }
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }

    private static String nzOr(String v, String fallback) {
        return v != null && !v.isBlank() ? v : fallback;
    }

    private static java.math.BigDecimal parseAmount(Object raw, String fallback) {
        try {
            if (raw != null && !String.valueOf(raw).isBlank()) {
                return new java.math.BigDecimal(String.valueOf(raw).trim());
            }
        } catch (Exception ignored) {
        }
        try {
            return new java.math.BigDecimal(fallback);
        } catch (Exception e) {
            return java.math.BigDecimal.ZERO;
        }
    }

    public void scheduleAfterPaid(PgTrnsctn txn) {
        scheduleReceipt(txn, TransactionReceiptOutcome.PAID);
    }

    /** 환불·무효 등 후속 상태의 고객 거래명세서 */
    public void scheduleAfterFollowUp(PgTrnsctn txn) {
        if (txn == null) {
            return;
        }
        TransactionReceiptOutcome outcome = TransactionReceiptOutcome.fromTxnStatus(txn.getStatus());
        if (outcome == null || !outcome.isFollowUp()) {
            return;
        }
        scheduleReceipt(txn, outcome);
    }

    /** 승인·환불·무효 중 해당되는 명세서를 예약 */
    public void scheduleIfDue(PgTrnsctn txn) {
        if (txn == null) {
            return;
        }
        TransactionReceiptOutcome outcome = TransactionReceiptOutcome.fromTxnStatus(txn.getStatus());
        if (outcome == null) {
            return;
        }
        scheduleReceipt(txn, outcome);
    }

    /** 사전 리스크 취소 등 거래번호만 있는 실패 건 */
    public void scheduleIfDueByTrnId(String trnId) {
        if (trnId == null || trnId.isBlank()) {
            return;
        }
        pgTrnsctnRepository.findById(trnId.trim()).ifPresent(this::scheduleIfDue);
    }

    private void scheduleReceipt(PgTrnsctn txn, TransactionReceiptOutcome outcome) {
        if (txn == null || txn.getTrnId() == null || txn.getTrnId().isBlank() || outcome == null) {
            return;
        }
        if (outcome.isPaid() && !STATUS_PAID.equals(txn.getStatus()) && !"00".equals(trimStatus(txn.getStatus()))) {
            return;
        }
        if (outcome.isPaid() && suppressPaidReceiptWhileRefundPending(txn.getOutcomeReason())) {
            return;
        }
        if (outcome.isFollowUp()) {
            TransactionReceiptOutcome actual = TransactionReceiptOutcome.fromTxnStatus(txn.getStatus());
            if (actual != outcome) {
                return;
            }
        }
        final String trnId = txn.getTrnId().trim();
        final TransactionReceiptOutcome expected = outcome;
        Runnable job = () -> sendIfDue(trnId, expected);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    job.run();
                }
            });
        } else {
            job.run();
        }
    }

    private static String trimStatus(String status) {
        return status == null ? "" : status.trim();
    }

    private void sendIfDue(String trnId) {
        sendIfDue(trnId, TransactionReceiptOutcome.PAID);
    }

    private void sendIfDue(String trnId, TransactionReceiptOutcome expected) {
        try {
            Optional<PgTrnsctn> opt = pgTrnsctnRepository.findById(trnId);
            if (opt.isEmpty()) {
                return;
            }
            PgTrnsctn t = opt.get();
            TransactionReceiptOutcome actual = expected != null && expected.isFollowUp()
                    ? TransactionReceiptOutcome.fromTxnStatus(t.getStatus())
                    : TransactionReceiptOutcome.PAID;
            if (expected != null && expected.isPaid()) {
                if (!STATUS_PAID.equals(t.getStatus()) && !"00".equals(trimStatus(t.getStatus()))) {
                    return;
                }
                if (t.getReceiptMailSentAt() != null) {
                    return;
                }
                if (suppressPaidReceiptWhileRefundPending(t.getOutcomeReason())) {
                    return;
                }
                if (mailSendLogService.hasSuccessfulDelivery(trnId, MAIL_KIND)) {
                    markSent(trnId);
                    return;
                }
                actual = TransactionReceiptOutcome.PAID;
            } else {
                if (actual == null || !actual.isFollowUp() || actual != expected) {
                    return;
                }
                if (t.getReceiptFollowupMailSentAt() != null) {
                    return;
                }
            }
            String merchantCode = t.getMerchantId();
            if (merchantCode == null || merchantCode.isBlank()) {
                return;
            }
            if (!policyService.isEnabledForMerchantCode(merchantCode)) {
                log.debug("거래명세서 스킵 — 가맹 정책 미사용 trnId={} kind={}", trnId, actual);
                return;
            }
            String to = resolveCustomerEmail(t);
            if (to == null || to.isBlank()) {
                log.info("거래명세서 스킵 — 고객 이메일 없음 trnId={} kind={}", trnId, actual);
                return;
            }
            Optional<OrgUnit> merchantOu = orgUnitRepository.findByCode(merchantCode.trim());
            if (merchantOu.isEmpty()) {
                merchantOu = orgUnitRepository.findByCodeIgnoreCase(merchantCode.trim());
            }
            if (merchantOu.isEmpty()) {
                return;
            }
            TransactionReceiptHtmlRenderer.TransactionReceiptViewModel vm =
                    buildViewModel(t, merchantOu.get(), actual);
            String lang = vm.lang();
            String subject = TransactionReceiptEmailI18n.subject(lang, actual);
            String html = TransactionReceiptHtmlRenderer.render(vm);
            String plain = TransactionReceiptHtmlRenderer.renderPlainText(vm);
            String mailKind = mailKind(actual);
            var smtp = hqLedgerSysSettingsService.getOrCreate();
            try {
                ledgerSmtpMailService.sendHtml(smtp, to, subject, html, plain);
                if (actual.isPaid()) {
                    markSent(trnId);
                } else {
                    markFollowupSent(trnId);
                }
                mailSendLogService.append(mailKind, MailSendLogService.STATUS_SUCCESS, to, subject, plain, html,
                        null, trnId, null);
            } catch (Exception ex) {
                String msg = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
                mailSendLogService.append(mailKind, MailSendLogService.STATUS_FAIL, to, subject, plain, html,
                        msg, trnId, null);
                log.warn("거래명세서 메일 실패 trnId={} kind={}: {}", trnId, actual, msg);
            }
        } catch (Exception e) {
            log.warn("거래명세서 처리 오류 trnId={}: {}", trnId, e.getMessage());
        }
    }

    private static String mailKind(TransactionReceiptOutcome outcome) {
        if (outcome == TransactionReceiptOutcome.FAILED) {
            return MailSendLogService.KIND_RECEIPT_FAIL;
        }
        if (outcome == TransactionReceiptOutcome.CANCELLED) {
            return MailSendLogService.KIND_RECEIPT_CANCEL;
        }
        if (outcome == TransactionReceiptOutcome.REFUNDED) {
            return MailSendLogService.KIND_RECEIPT_REFUND;
        }
        if (outcome == TransactionReceiptOutcome.VOIDED) {
            return MailSendLogService.KIND_RECEIPT_VOID;
        }
        return MAIL_KIND;
    }

    /** 메일로그 미리보기·PDF용 — 거래번호로 고객에게 보낸 영수증 HTML을 재생성합니다. */
    @Transactional(readOnly = true)
    public Optional<String> renderHtmlForMailLog(String trnId, String mailKind) {
        if (trnId == null || trnId.isBlank()) {
            return Optional.empty();
        }
        Optional<PgTrnsctn> opt = pgTrnsctnRepository.findById(trnId.trim());
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        PgTrnsctn t = opt.get();
        TransactionReceiptOutcome outcome = outcomeForReceiptPreview(t.getStatus(), mailKind);
        String merchantCode = t.getMerchantId();
        if (merchantCode == null || merchantCode.isBlank()) {
            return Optional.empty();
        }
        Optional<OrgUnit> merchantOu = orgUnitRepository.findByCode(merchantCode.trim());
        if (merchantOu.isEmpty()) {
            merchantOu = orgUnitRepository.findByCodeIgnoreCase(merchantCode.trim());
        }
        if (merchantOu.isEmpty()) {
            return Optional.empty();
        }
        try {
            TransactionReceiptHtmlRenderer.TransactionReceiptViewModel vm =
                    buildViewModel(t, merchantOu.get(), outcome);
            String html = TransactionReceiptHtmlRenderer.render(vm);
            if (html == null || html.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(html);
        } catch (Exception e) {
            log.warn("영수증 HTML 재생성 실패 trnId={}: {}", trnId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * 미리보기·재발송 배지는 현재 거래 상태가 우선이다.
     * 승인 메일 종류(RECEIPT_TXN)여도 거래가 실패·취소면 성공으로 그리지 않는다.
     */
    /**
     * 환불 요청만 접수되고 완료 전(WAITING)이면 결제성공 메일을 다시 보내지 않는다.
     * 환불 완료 상태의 환불 메일은 이 조건에 걸리지 않는다.
     */
    static boolean suppressPaidReceiptWhileRefundPending(String outcomeReason) {
        if (outcomeReason == null || outcomeReason.isBlank()) {
            return false;
        }
        String u = outcomeReason.trim().toUpperCase(Locale.ROOT);
        return u.contains("REFUND_CREATED") || u.contains("REFUND IN PROGRESS");
    }

    /** 관리자 재발송이 고객에게 도달하면, 이후 승인 콜백이 결제성공 메일을 다시 보내지 않게 기록한다. */
    public void acknowledgeDeliveredReceipt(String trnId, String mailKind) {
        if (trnId == null || trnId.isBlank() || mailKind == null || mailKind.isBlank()) {
            return;
        }
        String kind = mailKind.trim().toUpperCase(Locale.ROOT);
        if ("RECEIPT_TEST".equals(kind)) {
            return;
        }
        TransactionReceiptOutcome outcome = outcomeFromMailKind(kind);
        if (outcome != null && outcome.isFollowUp()) {
            markFollowupSent(trnId.trim());
            return;
        }
        markSent(trnId.trim());
    }

    static TransactionReceiptOutcome outcomeForReceiptPreview(String txnStatus, String mailKind) {
        if (mailKind != null && "RECEIPT_TEST".equalsIgnoreCase(mailKind.trim())) {
            return TransactionReceiptOutcome.PAID;
        }
        TransactionReceiptOutcome fromStatus = TransactionReceiptOutcome.fromTxnStatus(txnStatus);
        if (fromStatus != null) {
            return fromStatus;
        }
        TransactionReceiptOutcome fromKind = outcomeFromMailKind(mailKind);
        if (fromKind != null) {
            return fromKind;
        }
        return TransactionReceiptOutcome.PAID;
    }

    private static TransactionReceiptOutcome outcomeFromMailKind(String mailKind) {
        if (mailKind == null || mailKind.isBlank()) {
            return null;
        }
        String k = mailKind.trim().toUpperCase(Locale.ROOT);
        if ("RECEIPT_FAIL".equals(k)) {
            return TransactionReceiptOutcome.FAILED;
        }
        if ("RECEIPT_CANCEL".equals(k)) {
            return TransactionReceiptOutcome.CANCELLED;
        }
        if ("RECEIPT_REFUND".equals(k)) {
            return TransactionReceiptOutcome.REFUNDED;
        }
        if ("RECEIPT_VOID".equals(k)) {
            return TransactionReceiptOutcome.VOIDED;
        }
        if ("RECEIPT_TXN".equals(k) || "RECEIPT_TEST".equals(k) || MAIL_KIND.equals(k)) {
            return TransactionReceiptOutcome.PAID;
        }
        return null;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markSent(String trnId) {
        pgTrnsctnRepository.findById(trnId).ifPresent(t -> {
            t.setReceiptMailSentAt(LocalDateTime.now());
            pgTrnsctnRepository.save(t);
        });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFollowupSent(String trnId) {
        pgTrnsctnRepository.findById(trnId).ifPresent(t -> {
            t.setReceiptFollowupMailSentAt(LocalDateTime.now());
            pgTrnsctnRepository.save(t);
        });
    }

    private TransactionReceiptHtmlRenderer.TransactionReceiptViewModel buildViewModel(PgTrnsctn t, OrgUnit merchantOu) {
        return buildViewModel(t, merchantOu, TransactionReceiptOutcome.PAID);
    }

    private TransactionReceiptHtmlRenderer.TransactionReceiptViewModel buildViewModel(
            PgTrnsctn t, OrgUnit merchantOu, TransactionReceiptOutcome outcome) {
        TransactionReceiptOutcome kind = outcome != null ? outcome : TransactionReceiptOutcome.PAID;
        String lang = resolveLang(t);
        PgAgency agency = resolvePgAgencyForReceipt(t, merchantOu);
        MerchantProfile mp = merchantProfileRepository.findByOrgUnitId(merchantOu.getId()).orElse(null);
        OrgUnit providerOu = policyService.findPaymentProviderOrgForMerchantOrgUnitId(merchantOu.getId()).orElse(null);
        MerchantProfile providerProfile = providerOu != null
                ? merchantProfileRepository.findByOrgUnitId(providerOu.getId()).orElse(null) : null;

        String acquirer = "";
        if (agency != null && isYn(agency.getAcquirerUseYn())) {
            acquirer = TransactionReceiptContactBlock.of(
                    agency.getAcquirerNm(), agency.getAcquirerTel(), agency.getAcquirerEmail()).displayLine();
        }
        String switcher = "";
        if (agency != null && isYn(agency.getPaymentSwitcherUseYn())) {
            switcher = TransactionReceiptContactBlock.of(
                    agency.getPaymentSwitcherNm(), agency.getPaymentSwitcherTel(),
                    agency.getPaymentSwitcherEmail()).displayLine();
        }
        /* 결제대행사: 총판 상호명 우선, 총판 없으면 본사(또는 총본사) 상호명. 전화·이메일은 해당 조직 업체정보 유지 */
        String provider = "";
        if (providerOu != null) {
            String providerNm = firstNonBlank(
                    providerProfile != null ? providerProfile.getTradeNm() : null,
                    providerOu.getName());
            String mdTel = formatProfileTelWithDial(providerProfile);
            String mdEmail = providerProfile != null ? firstNonBlank(providerProfile.getEmail()) : "";
            provider = TransactionReceiptContactBlock.of(providerNm, mdTel, mdEmail).displayLine();
        }
        String merchant = TransactionReceiptContactBlock.ofMerchant(
                merchantOu.getName(),
                formatProfileTelWithDial(mp),
                mp != null ? firstNonBlank(mp.getEmail()) : null).displayLine();

        String chargeCurrency = t.getCurType() != null ? t.getCurType().trim().toUpperCase(Locale.ROOT) : "";
        String displayCurrency = t.getDisplayCurType() != null && !t.getDisplayCurType().isBlank()
                ? t.getDisplayCurType().trim().toUpperCase(Locale.ROOT)
                : chargeCurrency;
        var displayAmount = t.getDisplayAmt() != null ? t.getDisplayAmt() : t.getAmtKrw();

        return TransactionReceiptHtmlRenderer.TransactionReceiptViewModel.builder()
                .lang(lang)
                .currency(displayCurrency)
                .amount(displayAmount)
                .chargeCurrency(chargeCurrency)
                .chargeAmount(t.getAmtKrw())
                .acquirer(acquirer)
                .paymentSwitcher(switcher)
                .paymentProvider(provider)
                .merchant(merchant)
                .transactionId(firstNonBlank(t.getChillTransactionId(), t.getTrnId()))
                .customerEmail(resolveCustomerEmail(t))
                .customerTel(t.getCustomerTel())
                .serviceItem(resolveServiceItem(t))
                .orderNumber(t.getOrderNo())
                .cardholder(firstNonBlank(t.getCustomerNm(), t.getCustomerId()))
                .authorizedDateTime(formatEventAt(t, kind))
                .approvalCode(t.getApprovalNo())
                .paymentMethod(resolvePaymentMethod(t))
                .outcomeKind(kind)
                .build();
    }

    /**
     * 결제대행사(총판·본사)·가맹점 업체전화.
     * 업체등록에 저장된 국가번호(+81 등)+전화번호를 그대로 표시한다.
     * 레거시(선행 + 없음)만 주소국가 → 은행국가 순으로 보완하며, 은행국가(KR)로 덮어쓰지 않는다.
     */
    private static String formatProfileTelWithDial(MerchantProfile p) {
        if (p == null) {
            return "";
        }
        return resolveProfileTelForReceipt(
                firstNonBlank(p.getCompTel(), p.getContactTel(), p.getCeoMobile()),
                p.getAddrCountryCd(),
                p.getCountryCd());
    }

    /** 패키지 테스트·영수증 공통: 등록 전화 그대로, 없으면 주소국가→은행국가. */
    static String resolveProfileTelForReceipt(String rawTel, String addrCountryCd, String bankCountryCd) {
        if (rawTel == null || rawTel.isBlank()) {
            return "";
        }
        String t = rawTel.trim().replaceAll("\\s+", " ");
        if (t.startsWith("+")) {
            return t;
        }
        String country = firstNonBlank(iso2OrEmpty(addrCountryCd), iso2OrEmpty(bankCountryCd));
        return ensureIntlDialPrefix(t, country);
    }

    private static String iso2OrEmpty(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String n = PhoneDialCodeCatalog.canonicalIso2(raw.trim());
        return n != null ? n : "";
    }

    /** 패키지 테스트용: 등록 전화에 +국가번호가 있으면 유지, 없을 때만 ISO2로 보완. */
    static String ensureIntlDialPrefix(String tel, String countryCd) {
        if (tel == null || tel.isBlank()) {
            return "";
        }
        String t = tel.trim().replaceAll("\\s+", " ");
        if (t.startsWith("+")) {
            return t;
        }
        String dial = PhoneDialCodeCatalog.dialForIso2(countryCd);
        if (dial == null || dial.isBlank()) {
            return t;
        }
        return dial + " " + t;
    }

    /**
     * 영수증 언어: 결제창 선택 → 단말 → DP 표시통화 → 청구통화.
     */
    private String resolveLang(PgTrnsctn t) {
        if (t == null) {
            return SplitPayMailLocaleUtil.ENG;
        }
        String fromCheckout = MerchantCheckoutLangUtil.normalize(t.getCheckoutLang());
        if (!fromCheckout.isEmpty()) {
            return SplitPayMailLocaleUtil.normalize(fromCheckout);
        }
        String fromDevice = MerchantCheckoutLangUtil.normalize(t.getDeviceLang());
        if (!fromDevice.isEmpty()) {
            return SplitPayMailLocaleUtil.normalize(fromDevice);
        }
        String displayCur = t.getDisplayCurType() != null ? t.getDisplayCurType().trim() : "";
        String chargeCur = t.getCurType() != null ? t.getCurType().trim() : "";
        if (!displayCur.isEmpty()) {
            return TransactionReceiptEmailI18n.resolveLangFromCurrency(displayCur);
        }
        if (!chargeCur.isEmpty()) {
            return TransactionReceiptEmailI18n.resolveLangFromCurrency(chargeCur);
        }
        return SplitPayMailLocaleUtil.ENG;
    }

    /**
     * 거래명세서 Acquirer/Switcher용 결제대행사 행 (전 PG 공통).
     * <ol>
     *   <li>가맹점 운영(operational) PG 바인딩의 pg_cd → tb_pg_agency</li>
     *   <li>동일 가맹의 다른 바인딩(거래 van 과 같은 패밀리)</li>
     *   <li>거래 van 직접 매칭</li>
     * </ol>
     * 활성/비활성({@code acquirer_use_yn}·{@code payment_switcher_use_yn})은
     * 선택된 agency 행 기준으로 모든 결제대행사에 동일 적용한다.
     */
    private PgAgency resolvePgAgencyForReceipt(PgTrnsctn t, OrgUnit merchantOu) {
        String van = t != null ? t.getVan() : null;
        if (merchantOu != null && merchantOu.getId() != null) {
            List<MerchantPgBinding> bindings =
                    merchantPgBindingRepository.findByOrgUnitIdOrderBySortOrderAsc(merchantOu.getId());
            PgAgency fromOp = firstAgencyFromBindings(bindings, van, true);
            if (fromOp != null) {
                return fromOp;
            }
            PgAgency fromAny = firstAgencyFromBindings(bindings, van, false);
            if (fromAny != null) {
                return fromAny;
            }
        }
        return resolvePgAgency(van);
    }

    private PgAgency firstAgencyFromBindings(List<MerchantPgBinding> bindings, String van, boolean operationalOnly) {
        if (bindings == null || bindings.isEmpty()) {
            return null;
        }
        for (MerchantPgBinding b : bindings) {
            if (b == null || b.getPgCd() == null || b.getPgCd().isBlank()) {
                continue;
            }
            if (operationalOnly && !isYn(b.getOperationalYn())) {
                continue;
            }
            String pgCd = b.getPgCd().trim();
            if (van != null && !van.isBlank() && !ReceiptPgAgencyMatch.sameVanFamily(van, pgCd)) {
                continue;
            }
            Optional<PgAgency> a = pgAgencyRepository.findByPgCd(pgCd);
            if (a.isPresent()) {
                return a.get();
            }
            a = pgAgencyRepository.findAllByOrderByPgCdAsc().stream()
                    .filter(x -> x.getPgCd() != null
                            && x.getPgCd().trim().equalsIgnoreCase(pgCd))
                    .findFirst();
            if (a.isPresent()) {
                return a.get();
            }
        }
        return null;
    }

    private PgAgency resolvePgAgency(String van) {
        if (van == null || van.isBlank()) {
            return null;
        }
        String v = van.trim().toUpperCase(Locale.ROOT);
        Optional<PgAgency> direct = pgAgencyRepository.findByPgCd(v);
        if (direct.isPresent()) {
            return direct.get();
        }
        Optional<PgAgency> ci = pgAgencyRepository.findAllByOrderByPgCdAsc().stream()
                .filter(a -> a.getPgCd() != null && a.getPgCd().trim().equalsIgnoreCase(v))
                .findFirst();
        if (ci.isPresent()) {
            return ci.get();
        }
        return pgAgencyRepository.findAllByOrderByPgCdAsc().stream()
                .filter(a -> a.getPgCd() != null
                        && ReceiptPgAgencyMatch.sameVanFamily(v, a.getPgCd()))
                .findFirst()
                .orElse(null);
    }

    private static String resolveCustomerEmail(PgTrnsctn t) {
        if (t == null) {
            return null;
        }
        String cid = PayerContactDisplayUtil.resolvePayerEmail(t);
        if (cid == null || cid.isBlank() || PayerContactDisplayUtil.isPlaceholderReceiptEmail(cid)) {
            return null;
        }
        if (!looksLikeEmail(cid)) {
            return null;
        }
        return cid.trim();
    }

    private static boolean looksLikeEmail(String s) {
        if (s == null || s.isBlank()) {
            return false;
        }
        return EMAIL.matcher(s.trim()).matches();
    }

    private static boolean isYn(String yn) {
        return yn != null && "Y".equalsIgnoreCase(yn.trim());
    }

    private static String resolveServiceItem(PgTrnsctn t) {
        if (t == null) {
            return "";
        }
        if (com.pg.crypto.CryptoCommissionChargeService.ORIGIN_CRYPTO.equalsIgnoreCase(
                t.getOrigin() != null ? t.getOrigin().trim() : "")) {
            String product = t.getPayNo() != null ? t.getPayNo().trim() : "";
            if (!product.isBlank()) {
                return product;
            }
        }
        return firstNonBlank(t.getOrderNo(), t.getPayNo());
    }

    private static String resolvePaymentMethod(PgTrnsctn t) {
        if (t != null && com.pg.crypto.CryptoCommissionChargeService.ORIGIN_CRYPTO.equalsIgnoreCase(
                t.getOrigin() != null ? t.getOrigin().trim() : "")) {
            if (t.getPaymentChannel() != null && !t.getPaymentChannel().isBlank()) {
                return t.getPaymentChannel().trim();
            }
            return "Cryptocurrency";
        }
        if (t.getPaymentChannel() != null && !t.getPaymentChannel().isBlank()) {
            return t.getPaymentChannel().trim();
        }
        return "Credit/Debit Card";
    }

    private static String formatEventAt(PgTrnsctn t, TransactionReceiptOutcome outcome) {
        LocalDateTime at = null;
        if (outcome == null || outcome.isPaid()) {
            at = t.getPaidAt();
        }
        if (at == null) {
            at = t.getOutcomeReasonAt();
        }
        if (at == null) {
            at = t.getPaidAt();
        }
        if (at == null) {
            at = t.getCreatedAt();
        }
        return formatPaidAt(at);
    }

    private static String formatPaidAt(LocalDateTime paidAt) {
        if (paidAt == null) {
            return "";
        }
        ZoneId zone = ZoneId.of("Asia/Tokyo");
        return paidAt.atZone(ZoneId.systemDefault()).withZoneSameInstant(zone)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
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
