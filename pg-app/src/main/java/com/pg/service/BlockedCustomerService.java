package com.pg.service;

import com.pg.entity.BlockedCustomer;
import com.pg.entity.BlockedCustomerFailEvent;
import com.pg.entity.OrgUnit;
import com.pg.entity.PgTrnsctn;
import com.pg.entity.MerchantProfile;
import com.pg.repository.BlockedCustomerFailEventRepository;
import com.pg.repository.BlockedCustomerRepository;
import com.pg.repository.MerchantProfileRepository;
import com.pg.repository.OrgUnitRepository;
import com.pg.repository.PgTrnsctnRepository;
import com.pg.util.CardRiskTrackPeriod;
import com.pg.util.PayCardFailOutcomeRules;
import com.pg.util.PayCardMaskKeyUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 카드번호가 없는 반복 실패 고객을 이름+이메일로 집계·차단한다.
 * 같은 이름·이메일에 서로 다른 카드번호가 있으면 고객 등록에서 제외한다.
 * 카드번호가 있으면 카드 차단을 우선한다.
 */
@Service
public class BlockedCustomerService {

    private static final Logger log = LoggerFactory.getLogger(BlockedCustomerService.class);

    private final HqBlockedCustomerPolicyService policyService;
    private final BlockedCustomerRepository customerRepository;
    private final BlockedCustomerFailEventRepository eventRepository;
    private final PgTrnsctnRepository pgTrnsctnRepository;
    private final OrgUnitRepository orgUnitRepository;
    private final MerchantProfileRepository merchantProfileRepository;
    private final PayCardPolicyService payCardPolicyService;
    private final HqRiskCardPolicyService hqRiskCardPolicyService;

    public BlockedCustomerService(HqBlockedCustomerPolicyService policyService,
                                  BlockedCustomerRepository customerRepository,
                                  BlockedCustomerFailEventRepository eventRepository,
                                  PgTrnsctnRepository pgTrnsctnRepository,
                                  OrgUnitRepository orgUnitRepository,
                                  MerchantProfileRepository merchantProfileRepository,
                                  PayCardPolicyService payCardPolicyService,
                                  HqRiskCardPolicyService hqRiskCardPolicyService) {
        this.policyService = policyService;
        this.customerRepository = customerRepository;
        this.eventRepository = eventRepository;
        this.pgTrnsctnRepository = pgTrnsctnRepository;
        this.orgUnitRepository = orgUnitRepository;
        this.merchantProfileRepository = merchantProfileRepository;
        this.payCardPolicyService = payCardPolicyService;
        this.hqRiskCardPolicyService = hqRiskCardPolicyService;
    }

    public static String normName(String raw) {
        if (raw == null) return "";
        return raw.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    public static String normEmail(String raw) {
        if (raw == null) return "";
        return raw.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean identifiable(String name, String email) {
        String n = normName(name);
        String e = normEmail(email);
        if (n.isBlank() || e.isBlank() || !e.contains("@")) return false;
        return !"guest".equals(e) && !"noreply@icopay.co.kr".equals(e);
    }

    public static boolean hasCard(PgTrnsctn t) {
        return !cardKey(t).isBlank();
    }

    public static String cardKey(PgTrnsctn t) {
        if (t == null) return "";
        String d = t.getCardPanDisplay();
        if (d == null) return "";
        d = d.trim();
        if (d.isEmpty() || "-".equals(d)) return "";
        String mk = PayCardMaskKeyUtil.normalizeMaskInput(d);
        if (!mk.isEmpty()) return mk;
        String compact = d.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        return compact.length() >= 4 ? compact : "";
    }

    @Transactional
    public Optional<Map<String, Object>> checkBlocked(String name, String email, String lang) {
        if (!policyService.enabled() || !identifiable(name, email)) {
            return Optional.empty();
        }
        String nn = normName(name);
        String en = normEmail(email);
        Optional<BlockedCustomer> active = customerRepository.findFirstByNameNormAndEmailNormAndActiveYn(nn, en, "Y");
        if (active.isPresent()) {
            return Optional.of(blockMessage(lang, "BLOCKED_CUSTOMER", 0));
        }
        Optional<BlockedCustomer> counting = customerRepository
                .findFirstByNameNormAndEmailNormAndActiveYnOrderByIdDesc(nn, en, "C");
        if (counting.isEmpty() || counting.get().getBlockedUntil() == null) {
            return Optional.empty();
        }
        if (customerRepository.findFirstByNameNormAndEmailNormAndActiveYnInOrderByIdDesc(
                nn, en, java.util.List.of("P", "H")).isPresent()) {
            return Optional.empty();
        }
        LocalDateTime until = counting.get().getBlockedUntil();
        LocalDateTime now = LocalDateTime.now();
        if (!now.isBefore(until)) {
            return Optional.empty();
        }
        long remain = Math.max(1, ChronoUnit.MINUTES.between(now, until)
                + (ChronoUnit.SECONDS.between(now, until) % 60 > 0 ? 1 : 0));
        return Optional.of(blockMessage(lang, "BLOCKED_CUSTOMER_COOLDOWN", remain));
    }

    public Optional<Map<String, Object>> checkBlockedFromBody(Map<String, Object> body, String lang) {
        if (body == null) return Optional.empty();
        String name = first(body, "customerNm", "buyerName", "payName");
        if (name.isBlank()) {
            String joined = (str(body.get("payFirstname")) + " " + str(body.get("payLastname"))).trim();
            if (joined.isBlank()) {
                joined = (str(body.get("firstName")) + " " + str(body.get("lastName"))).trim();
            }
            name = joined;
        }
        String email = first(body, "payEmailAddress", "buyerEmail", "email", "customerId", "customerEmail", "custEmail");
        return checkBlocked(name, email, lang);
    }

    public String[] identityFromBody(Map<String, Object> body) {
        if (body == null) return new String[] {"", ""};
        String name = first(body, "customerNm", "buyerName", "payName");
        if (name.isBlank()) {
            String joined = (str(body.get("payFirstname")) + " " + str(body.get("payLastname"))).trim();
            if (joined.isBlank()) {
                joined = (str(body.get("firstName")) + " " + str(body.get("lastName"))).trim();
            }
            name = joined;
        }
        String email = first(body, "payEmailAddress", "buyerEmail", "email", "customerId", "customerEmail", "custEmail");
        return new String[] {name, email};
    }

    @Transactional
    public Optional<Map<String, Object>> pendingNoticeFromBody(Map<String, Object> body, String lang, boolean consume) {
        if (body == null || !policyService.enabled() || !noticeEnabledFor(body)) {
            return Optional.empty();
        }
        String[] id = identityFromBody(body);
        if (!identifiable(id[0], id[1])) {
            return Optional.empty();
        }
        String nn = normName(id[0]);
        String en = normEmail(id[1]);
        Optional<BlockedCustomer> waiting = customerRepository.findFirstByNameNormAndEmailNormAndActiveYnInOrderByIdDesc(
                nn, en, java.util.List.of("P", "H"));
        if (waiting.isEmpty()) {
            return Optional.empty();
        }
        BlockedCustomer row = waiting.get();
        boolean ack = ackNotice(body.get("blockNoticeAck"));
        LocalDateTime shown = row.getNoticeShownAt();
        boolean recent = shown != null && shown.isAfter(LocalDateTime.now().minusMinutes(15));
        if (ack || (consume && recent)) {
            if (consume) {
                row.setNoticeShownAt(null);
                customerRepository.save(row);
            }
            return Optional.empty();
        }
        if (consume) {
            row.setNoticeShownAt(LocalDateTime.now());
            customerRepository.save(row);
        }
        String checkoutLang = first(body, "checkoutLang");
        if (!checkoutLang.isBlank()) {
            lang = checkoutLang;
        }
        return Optional.of(noticeMessage(lang, row.getFailCount() != null ? row.getFailCount() : policyService.triggerTier()));
    }

    private boolean noticeEnabledFor(Map<String, Object> body) {
        String mode = "FOLLOW_HQ";
        String compId = first(body, "compId", "merchantId", "merchant_id");
        if (!compId.isBlank()) {
            Optional<OrgUnit> ou = orgUnitRepository.findByCode(compId.trim());
            if (ou.isEmpty()) {
                ou = orgUnitRepository.findByCodeIgnoreCase(compId.trim());
            }
            if (ou.isPresent()) {
                Optional<MerchantProfile> mp = merchantProfileRepository.findByOrgUnitId(ou.get().getId());
                if (mp.isPresent() && mp.get().getBlockedCustomerNoticeMode() != null
                        && !mp.get().getBlockedCustomerNoticeMode().isBlank()) {
                    mode = mp.get().getBlockedCustomerNoticeMode().trim().toUpperCase(Locale.ROOT);
                }
            }
        }
        if ("Y".equals(mode)) {
            return true;
        }
        if ("N".equals(mode)) {
            return false;
        }
        return policyService.noticeEnabled();
    }

    private static boolean ackNotice(Object raw) {
        if (raw == null) return false;
        String s = String.valueOf(raw).trim();
        return "Y".equalsIgnoreCase(s) || "1".equals(s) || "true".equalsIgnoreCase(s);
    }

    @Transactional
    public int moveAutoRegistrationsToPending() {
        int n = 0;
        for (BlockedCustomer row : customerRepository.findByActiveYnAndSourceAndRegisteredBy("Y", "AUTO", "AUTO")) {
            row.setActiveYn("P");
            row.setBlockedUntil(null);
            row.setRegisteredBy(null);
            customerRepository.save(row);
            n++;
        }
        if (n > 0) {
            log.info("차단관리 자동 등록 {}건을 대기 목록으로 옮겼습니다.", n);
        }
        return n;
    }

    @Transactional
    public void applyFromTxn(PgTrnsctn t, String prevStatus, String prevOutcomeReasonCode) {
        if (t == null || !policyService.enabled()) {
            return;
        }
        try {
            String status = t.getStatus() != null ? t.getStatus().trim() : "";
            if ("10".equals(status)) {
                clearOnSuccess(t);
                return;
            }
            if (!"99".equals(status) && !"20".equals(status)) {
                return;
            }
            if (hasCard(t)) {
                return;
            }
            if (!PayCardFailOutcomeRules.shouldRecordNewRiskFailure(
                    prevStatus, prevOutcomeReasonCode, status, t.getOutcomeReasonCode())) {
                return;
            }
            if (!identifiable(t.getCustomerNm(), t.getCustomerId())) {
                return;
            }
            recordCardlessFailure(t, false);
        } catch (Exception e) {
            log.warn("차단고객 집계 실패 orderNo={}: {}", t.getOrderNo(), e.getMessage());
        }
    }

    private void clearOnSuccess(PgTrnsctn t) {
        if (!identifiable(t.getCustomerNm(), t.getCustomerId())) {
            return;
        }
        String nn = normName(t.getCustomerNm());
        String en = normEmail(t.getCustomerId());
        eventRepository.deleteIdentity(nn, en);
        customerRepository.findFirstByNameNormAndEmailNormAndActiveYnOrderByIdDesc(nn, en, "C").ifPresent(row -> {
            row.setFailCount(0);
            row.setBlockedUntil(null);
            customerRepository.save(row);
        });
        customerRepository.findFirstByNameNormAndEmailNormAndActiveYnInOrderByIdDesc(
                nn, en, java.util.List.of("P", "H")).ifPresent(row -> {
            row.setActiveYn("N");
            row.setBlockedUntil(null);
            row.setNoticeShownAt(null);
            row.setReleasedAt(LocalDateTime.now());
            row.setReleasedReason("결제 성공으로 대기 해제");
            customerRepository.save(row);
        });
    }

    private void recordCardlessFailure(PgTrnsctn t, boolean backfill) {
        String nn = normName(t.getCustomerNm());
        String en = normEmail(t.getCustomerId());
        if (t.getTrnId() != null && eventRepository.existsByTrnId(t.getTrnId())) {
            return;
        }
        BlockedCustomerFailEvent ev = new BlockedCustomerFailEvent();
        ev.setNameNorm(nn);
        ev.setEmailNorm(en);
        ev.setOrgUnitId(orgId(t));
        ev.setTrnId(t.getTrnId());
        ev.setOutcomeCode(t.getStatus());
        ev.setOccurredAt(t.getCreatedAt() != null ? t.getCreatedAt() : LocalDateTime.now());
        eventRepository.save(ev);

        LocalDateTime start = CardRiskTrackPeriod.windowStart(policyService.trackMode(), policyService.trackValue(), LocalDateTime.now());
        if (start != null) {
            eventRepository.deleteOlderThan(nn, en, start);
        }
        int count = start == null
                ? (int) eventRepository.countByNameNormAndEmailNorm(nn, en)
                : (int) eventRepository.countByNameNormAndEmailNormAndOccurredAtGreaterThanEqual(nn, en, start);

        BlockedCustomer row = customerRepository
                .findFirstByNameNormAndEmailNormAndActiveYnOrderByIdDesc(nn, en, "C")
                .orElseGet(BlockedCustomer::new);
        if (customerRepository.findFirstByNameNormAndEmailNormAndActiveYn(nn, en, "Y").isPresent()) {
            row.setFailCount(count);
            if (row.getId() != null) customerRepository.save(row);
            return;
        }
        fillIdentity(row, t, count);
        row.setActiveYn("C");
        row.setSource("AUTO");
        int minutes = policyService.tierMinutes(Math.min(Math.max(count, 1), 4));
        if (minutes > 0) {
            row.setBlockedUntil(LocalDateTime.now().plusMinutes(minutes));
        }
        customerRepository.save(row);

        if (count >= policyService.triggerTier()) {
            decideRegistration(nn, en, t, count, backfill);
        }
    }

    /**
     * 카드번호가 서로 다르면 제외.
     * 카드번호가 있으면 카드 차단을 우선 등록하고 고객은 등록하지 않는다.
     */
    private void decideRegistration(String nn, String en, PgTrnsctn sample, int count, boolean backfill) {
        CardObservation obs = observeCards(nn, en, sample.getCustomerId());
        if (obs.distinct.size() > 1) {
            return;
        }
        if (obs.distinct.size() == 1) {
            preferCardRegistration(obs, sample);
            return;
        }
        if (customerRepository.findFirstByNameNormAndEmailNormAndActiveYn(nn, en, "Y").isPresent()) {
            return;
        }
        Optional<BlockedCustomer> waiting = customerRepository.findFirstByNameNormAndEmailNormAndActiveYnInOrderByIdDesc(
                nn, en, java.util.List.of("P", "H"));
        if (waiting.isPresent()) {
            if (!backfill) {
                BlockedCustomer held = waiting.get();
                held.setActiveYn("Y");
                held.setSource("AUTO");
                held.setRegisteredBy("AUTO");
                held.setFailCount(count);
                held.setReason("AUTO_BLOCKED_CUSTOMER(대기·보류 후 재발생, " + count + "회)");
                held.setBlockedUntil(LocalDateTime.now().plusYears(10));
                held.setNoticeShownAt(null);
                customerRepository.save(held);
            }
            return;
        }
        BlockedCustomer row = new BlockedCustomer();
        fillIdentity(row, sample, count);
        row.setActiveYn("P");
        row.setSource("AUTO");
        row.setReason(backfill
                ? "AUTO_BLOCKED_CUSTOMER(기존 실패 분석, 카드번호 없음, 대기)"
                : "AUTO_BLOCKED_CUSTOMER(" + policyService.triggerTier() + "차, 대기)");
        row.setBlockedUntil(null);
        customerRepository.save(row);
        customerRepository.findFirstByNameNormAndEmailNormAndActiveYnOrderByIdDesc(nn, en, "C").ifPresent(counting -> {
            counting.setBlockedUntil(null);
            customerRepository.save(counting);
        });
    }

    private void preferCardRegistration(CardObservation obs, PgTrnsctn sample) {
        if (obs.sampleWithCard == null) {
            return;
        }
        String mask = PayCardMaskKeyUtil.normalizeMaskInput(obs.sampleWithCard.getCardPanDisplay());
        if (mask.isEmpty()) {
            return;
        }
        CardRiskPolicyEffective cardPolicy = hqRiskCardPolicyService.resolveForOrgUnit(orgId(sample));
        if (cardPolicy == null || !cardPolicy.enabled()) {
            return;
        }
        if (obs.sameCardFailCount < cardPolicy.autoBlacklistTriggerTier()) {
            return;
        }
        String pg = obs.sampleWithCard.getVan() != null ? obs.sampleWithCard.getVan() : sample.getVan();
        payCardPolicyService.addBlacklistAutoMask(pg, mask,
                "AUTO_FAIL_COOLDOWN(카드차단 우선)",
                orgId(sample), sample.getCustomerNm());
    }

    private CardObservation observeCards(String nn, String en, String emailRaw) {
        CardObservation obs = new CardObservation();
        if (emailRaw == null || emailRaw.isBlank()) {
            return obs;
        }
        List<PgTrnsctn> rows = pgTrnsctnRepository.findByCustomerIdIgnoreCase(emailRaw.trim());
        for (PgTrnsctn t : rows) {
            if (!nn.equals(normName(t.getCustomerNm())) || !en.equals(normEmail(t.getCustomerId()))) {
                continue;
            }
            String key = cardKey(t);
            if (key.isBlank()) {
                continue;
            }
            obs.distinct.add(key);
            if (obs.sampleWithCard == null) {
                obs.sampleWithCard = t;
            }
            String st = t.getStatus() != null ? t.getStatus().trim() : "";
            if ("99".equals(st) || "20".equals(st)) {
                obs.sameCardFailCount++;
            }
        }
        return obs;
    }

    private void fillIdentity(BlockedCustomer row, PgTrnsctn t, int count) {
        row.setCustomerName(t.getCustomerNm() != null ? t.getCustomerNm().trim() : "");
        row.setCustomerEmail(t.getCustomerId() != null ? t.getCustomerId().trim() : "");
        row.setNameNorm(normName(t.getCustomerNm()));
        row.setEmailNorm(normEmail(t.getCustomerId()));
        row.setFailCount(count);
        row.setPgVendor(t.getVan());
        Long oid = orgId(t);
        row.setRegisteredOrgUnitId(oid);
        if (t.getMerchantId() != null) {
            row.setRegisteredCompId(t.getMerchantId().trim());
            orgUnitRepository.findByCode(t.getMerchantId().trim()).map(OrgUnit::getName)
                    .ifPresent(row::setRegisteredCompNm);
        }
    }

    private Long orgId(PgTrnsctn t) {
        if (t.getMerchantId() == null || t.getMerchantId().isBlank()) return null;
        return orgUnitRepository.findByCode(t.getMerchantId().trim()).map(OrgUnit::getId).orElse(null);
    }

    /** 기존 실패를 분석해 조건에 맞는 고객을 등록한다. 이미 등록·해지 이력이 있으면 다시 만들지 않는다. */
    @Transactional
    public Map<String, Object> backfillFromHistory() {
        Map<String, List<PgTrnsctn>> groups = new LinkedHashMap<>();
        int page = 0;
        while (true) {
            Page<PgTrnsctn> chunk = pgTrnsctnRepository.findByStatus("99", PageRequest.of(page, 500));
            for (PgTrnsctn t : chunk.getContent()) {
                if (!identifiable(t.getCustomerNm(), t.getCustomerId())) continue;
                if (hasCard(t)) continue;
                String key = normName(t.getCustomerNm()) + "\n" + normEmail(t.getCustomerId());
                groups.computeIfAbsent(key, k -> new ArrayList<>()).add(t);
            }
            if (!chunk.hasNext()) break;
            page++;
            if (page > 400) break;
        }
        int scanned = groups.size();
        int registered = 0;
        int excludedDifferentCards = 0;
        int preferredCard = 0;
        int skippedExisting = 0;
        int below = 0;
        LocalDateTime start = CardRiskTrackPeriod.windowStart(
                policyService.trackMode(), policyService.trackValue(), LocalDateTime.now());
        for (List<PgTrnsctn> list : groups.values()) {
            if (list.isEmpty()) continue;
            PgTrnsctn sample = list.get(0);
            String nn = normName(sample.getCustomerNm());
            String en = normEmail(sample.getCustomerId());
            if (customerRepository.existsByNameNormAndEmailNorm(nn, en)) {
                skippedExisting++;
                queueExistingCounting(nn, en, list, start);
                continue;
            }
            int count = 0;
            for (PgTrnsctn t : list) {
                if (start != null && t.getCreatedAt() != null && t.getCreatedAt().isBefore(start)) {
                    continue;
                }
                count++;
                if (t.getTrnId() != null && !eventRepository.existsByTrnId(t.getTrnId())) {
                    BlockedCustomerFailEvent ev = new BlockedCustomerFailEvent();
                    ev.setNameNorm(nn);
                    ev.setEmailNorm(en);
                    ev.setOrgUnitId(orgId(t));
                    ev.setTrnId(t.getTrnId());
                    ev.setOutcomeCode(t.getStatus());
                    ev.setOccurredAt(t.getCreatedAt() != null ? t.getCreatedAt() : LocalDateTime.now());
                    eventRepository.save(ev);
                }
            }
            if (count < policyService.triggerTier()) {
                below++;
                if (count > 0) {
                    BlockedCustomer row = new BlockedCustomer();
                    fillIdentity(row, sample, count);
                    row.setActiveYn("C");
                    row.setSource("AUTO");
                    customerRepository.save(row);
                }
                continue;
            }
            CardObservation obs = observeCards(nn, en, sample.getCustomerId());
            if (obs.distinct.size() > 1) {
                excludedDifferentCards++;
                continue;
            }
            if (obs.distinct.size() == 1) {
                preferCardRegistration(obs, sample);
                preferredCard++;
                continue;
            }
            BlockedCustomer row = new BlockedCustomer();
            fillIdentity(row, sample, count);
            row.setActiveYn("P");
            row.setSource("AUTO");
            row.setReason("AUTO_BLOCKED_CUSTOMER(기존 실패 분석, 카드번호 없음, 대기, " + count + "회)");
            row.setBlockedUntil(null);
            customerRepository.save(row);
            registered++;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("scannedGroups", scanned);
        out.put("registered", registered);
        out.put("excludedDifferentCards", excludedDifferentCards);
        out.put("preferredCard", preferredCard);
        out.put("skippedExisting", skippedExisting);
        out.put("belowThreshold", below);
        log.info("차단고객 기존 분석 scanned={} registered={} excludedDifferentCards={} preferredCard={} skippedExisting={} below={}",
                scanned, registered, excludedDifferentCards, preferredCard, skippedExisting, below);
        return out;
    }

    private void queueExistingCounting(String nn, String en, List<PgTrnsctn> list, LocalDateTime start) {
        if (customerRepository.findFirstByNameNormAndEmailNormAndActiveYn(nn, en, "Y").isPresent()) return;
        if (customerRepository.findFirstByNameNormAndEmailNormAndActiveYnInOrderByIdDesc(
                nn, en, java.util.List.of("P", "H")).isPresent()) return;
        if (list == null || list.isEmpty()) return;
        PgTrnsctn sample = list.get(0);
        int count = 0;
        for (PgTrnsctn t : list) {
            if (start != null && t.getCreatedAt() != null && t.getCreatedAt().isBefore(start)) continue;
            count++;
        }
        if (count < policyService.triggerTier()) return;
        decideRegistration(nn, en, sample, count, true);
    }

    private static Map<String, Object> noticeMessage(String lang, int count) {
        String langNorm = lang != null ? lang.trim().toUpperCase(Locale.ROOT) : "KO";
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("success", false);
        m.put("valid", false);
        m.put("noticeRequired", true);
        m.put("errorCode", "BLOCKED_CUSTOMER_NOTICE");
        m.put("messageKey", "BLOCKED_CUSTOMER_NOTICE");
        m.put("failCount", count);
        m.put("message", noticeText(langNorm, count));
        Map<String, String> messages = new LinkedHashMap<>();
        messages.put("KO", noticeText("KO", count));
        messages.put("EN", noticeText("EN", count));
        messages.put("JP", noticeText("JP", count));
        messages.put("CH", noticeText("CH", count));
        messages.put("TH", noticeText("TH", count));
        m.put("messages", messages);
        m.put("skipPaymentListRecord", true);
        return m;
    }

    private static String noticeText(String lang, int count) {
        return switch (lang) {
            case "EN", "ENG" -> "Payment was declined " + count
                    + " or more times. This is the final attempt. Complete 3DS accurately. If it fails, use will be restricted. To continue, click Pay again.";
            case "JP", "JA", "JPN" -> "決済拒否が" + count
                    + "回以上です。今回が最後の決済です。3DS認証を正確に行ってください。失敗すると利用が制限されます。続ける場合は決済をもう一度押してください。";
            case "CH", "ZH", "CN", "CHN" -> "支付已被拒绝" + count
                    + "次或以上。本次为最后一次支付。请准确完成3DS认证。若失败将限制使用。如需继续，请再次点击支付。";
            case "TH", "THA" -> "การชำระเงินถูกปฏิเสธแล้ว " + count
                    + " ครั้งขึ้นไป ครั้งนี้เป็นการชำระครั้งสุดท้าย โปรดยืนยัน 3DS ให้ถูกต้อง หากล้มเหลวจะถูกจำกัดการใช้งาน หากต้องการต่อ โปรดกดชำระเงินอีกครั้ง";
            default -> "결제 거절이 " + count
                    + "회 이상입니다. 이번이 마지막 결제입니다. 3DS 인증을 정확히 진행해 주세요. 실패하면 이용이 제한됩니다. 계속하려면 결제를 다시 눌러 주세요.";
        };
    }

    @Transactional
    public void clearIdentityState(String nameNorm, String emailNorm) {
        eventRepository.deleteIdentity(nameNorm, emailNorm);
        customerRepository.findFirstByNameNormAndEmailNormAndActiveYnOrderByIdDesc(nameNorm, emailNorm, "C")
                .ifPresent(row -> {
                    row.setFailCount(0);
                    row.setBlockedUntil(null);
                    customerRepository.save(row);
                });
    }

    private static Map<String, Object> blockMessage(String lang, String code, long remainMin) {
        String langNorm = lang != null ? lang.trim().toUpperCase(Locale.ROOT) : "KO";
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("success", false);
        m.put("valid", false);
        m.put("errorCode", code);
        m.put("messageKey", code);
        m.put("message", messageFor(langNorm, code, remainMin));
        Map<String, String> messages = new LinkedHashMap<>();
        messages.put("KO", messageFor("KO", code, remainMin));
        messages.put("EN", messageFor("EN", code, remainMin));
        messages.put("JP", messageFor("JP", code, remainMin));
        messages.put("CH", messageFor("CH", code, remainMin));
        messages.put("TH", messageFor("TH", code, remainMin));
        m.put("messages", messages);
        m.put("skipPaymentListRecord", true);
        if (remainMin > 0) m.put("remainingMinutes", remainMin);
        return m;
    }

    private static String messageFor(String lang, String code, long remainMin) {
        boolean cooldown = "BLOCKED_CUSTOMER_COOLDOWN".equals(code);
        return switch (lang) {
            case "EN", "ENG" -> cooldown
                    ? "This customer is temporarily restricted after repeated payment failures. Try again in " + remainMin + " minutes."
                    : "This customer cannot use payment because repeated failures were registered.";
            case "JP", "JA", "JPN" -> cooldown
                    ? "繰り返しの決済失敗により、このお客様は一時的に制限されています。" + remainMin + "分後に再度お試しください。"
                    : "繰り返しの失敗が登録されたため、このお客様は決済を利用できません。";
            case "CH", "ZH", "CN" -> cooldown
                    ? "由于连续支付失败，该客户暂时受限。请在 " + remainMin + " 分钟后重试。"
                    : "由于连续失败已被登记，该客户无法使用支付。";
            case "TH" -> cooldown
                    ? "ลูกค้ารายนี้ถูกจำกัดชั่วคราวเนื่องจากชำระเงินไม่สำเร็จซ้ำ โปรดลองอีกครั้งใน " + remainMin + " นาที"
                    : "ลูกค้ารายนี้ไม่สามารถชำระเงินได้ เนื่องจากมีการลงทะเบียนความล้มเหลวซ้ำ";
            default -> cooldown
                    ? "반복 결제 실패로 이 고객은 잠시 제한됩니다. " + remainMin + "분 후 다시 시도해 주세요."
                    : "반복 실패가 등록되어 이 고객은 결제를 이용할 수 없습니다.";
        };
    }

    private static String first(Map<String, Object> body, String... keys) {
        for (String k : keys) {
            String v = str(body.get(k));
            if (!v.isBlank()) return v;
        }
        return "";
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }

    private static final class CardObservation {
        final Set<String> distinct = new LinkedHashSet<>();
        PgTrnsctn sampleWithCard;
        int sameCardFailCount;
    }
}
