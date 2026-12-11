package com.pg.service.ops;

import com.pg.api.dto.PageResult;
import com.pg.entity.AppUser;
import com.pg.entity.BlockedCustomer;
import com.pg.entity.OrgLevel;
import com.pg.entity.OrgUnit;
import com.pg.repository.BlockedCustomerRepository;
import com.pg.repository.OrgUnitRepository;
import com.pg.service.AuthService;
import com.pg.service.BlockedCustomerService;
import com.pg.service.OrgPagePermissionService;
import com.pg.util.PagePermissionCodes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class OpsBlockedCustomerService {

    public static final String PAGE_URL = "/ops/blockedCustomer";

    private final BlockedCustomerRepository repository;
    private final BlockedCustomerService blockedCustomerService;
    private final AuthService authService;
    private final OrgPagePermissionService orgPagePermissionService;
    private final OrgUnitRepository orgUnitRepository;

    public OpsBlockedCustomerService(BlockedCustomerRepository repository,
                                     BlockedCustomerService blockedCustomerService,
                                     AuthService authService,
                                     OrgPagePermissionService orgPagePermissionService,
                                     OrgUnitRepository orgUnitRepository) {
        this.repository = repository;
        this.blockedCustomerService = blockedCustomerService;
        this.authService = authService;
        this.orgPagePermissionService = orgPagePermissionService;
        this.orgUnitRepository = orgUnitRepository;
    }

    public Map<String, Object> accessMeta(Authentication authentication) {
        Map<String, Object> m = new LinkedHashMap<>();
        Optional<String> deny = accessDeniedReason(authentication);
        m.put("allowed", deny.isEmpty());
        m.put("denyReason", deny.orElse(null));
        m.put("canWrite", deny.isEmpty() && canWrite(authentication));
        m.put("pageUrl", PAGE_URL);
        return m;
    }

    public Optional<String> accessDeniedReason(Authentication authentication) {
        AppUser user = resolveUser(authentication);
        if (user == null) return Optional.of("로그인이 필요합니다.");
        if ("ADMIN".equalsIgnoreCase(user.getRole())) return Optional.empty();
        Map<String, Object> org = authService.getOrgInfo(user.getUsername());
        if (org == null) return Optional.of("조직 정보를 확인할 수 없습니다.");
        String level = String.valueOf(org.getOrDefault("orgLevel", "")).trim().toUpperCase(Locale.ROOT);
        if (!"HEADQUARTERS".equals(level) && !"REGIONAL".equals(level) && !"MASTER_DIST".equals(level)) {
            return Optional.of("총본사·본사·총판 운영자만 사용할 수 있습니다.");
        }
        Map<String, String> perms = orgPagePermissionService.resolvePagePermissionsForUser(user);
        if (perms != null) {
            String p = perms.get(PAGE_URL);
            if (p == null) p = perms.get("/ops/inactiveCard");
            if (p != null) {
                String b = PagePermissionCodes.base(p);
                if (PagePermissionCodes.P_NONE.equals(b) || PagePermissionCodes.P_OBSERVER.equals(b)) {
                    return Optional.of("본사권한설정에서 이 메뉴 권한이 없습니다.");
                }
            }
        }
        return Optional.empty();
    }

    public boolean canWrite(Authentication authentication) {
        AppUser user = resolveUser(authentication);
        if (user == null) return false;
        if ("ADMIN".equalsIgnoreCase(user.getRole())) return true;
        if (accessDeniedReason(authentication).isPresent()) return false;
        Map<String, String> perms = orgPagePermissionService.resolvePagePermissionsForUser(user);
        if (perms == null) return true;
        String p = perms.get(PAGE_URL);
        if (p == null) p = perms.get("/ops/inactiveCard");
        if (p == null) return true;
        return PagePermissionCodes.canWriteLike(p);
    }

    public PageResult<Map<String, Object>> list(Authentication authentication, String searchActiveYn,
                                                String searchKeyword, String searchFromDate, String searchToDate,
                                                String searchOrderDir, int page, int size) {
        assertAccess(authentication);
        int p = Math.max(1, page);
        int s = Math.min(Math.max(size, 1), 200);
        String active = normalizeActive(searchActiveYn);
        String kw = searchKeyword != null ? searchKeyword.trim() : "";
        LocalDateTime fromAt = startOfDay(searchFromDate);
        if (fromAt == null) fromAt = LocalDateTime.of(1970, 1, 1, 0, 0);
        LocalDateTime toAt = endOfDay(searchToDate);
        if (toAt == null) toAt = LocalDateTime.of(9999, 12, 31, 23, 59, 59);
        boolean asc = searchOrderDir != null && "ASC".equalsIgnoreCase(searchOrderDir.trim());
        Page<BlockedCustomer> pg = asc
                ? repository.searchAsc(active, kw, fromAt, toAt, PageRequest.of(p - 1, s))
                : repository.searchDesc(active, kw, fromAt, toAt, PageRequest.of(p - 1, s));
        List<Map<String, Object>> rows = new ArrayList<>();
        int base = (p - 1) * s;
        int i = 0;
        for (BlockedCustomer row : pg.getContent()) {
            Map<String, Object> m = toRow(row);
            m.put("rowNo", asc ? base + i + 1 : (int) pg.getTotalElements() - base - i);
            rows.add(m);
            i++;
        }
        PageResult<Map<String, Object>> pr = new PageResult<>();
        pr.setList(rows);
        pr.setPage(p);
        pr.setSize(s);
        pr.setTotalElements(pg.getTotalElements());
        pr.setTotalPages(pg.getTotalPages());
        return pr;
    }

    @Transactional
    public Map<String, Object> register(Authentication authentication, Map<String, Object> body) {
        assertWrite(authentication);
        AppUser user = resolveUser(authentication);
        String name = str(body.get("customerName"));
        String email = str(body.get("customerEmail"));
        if (!BlockedCustomerService.identifiable(name, email)) {
            throw new IllegalArgumentException("이름과 이메일을 입력하세요.");
        }
        String nn = BlockedCustomerService.normName(name);
        String en = BlockedCustomerService.normEmail(email);
        if (repository.findFirstByNameNormAndEmailNormAndActiveYn(nn, en, "Y").isPresent()) {
            throw new IllegalArgumentException("이미 등록된 차단관리 대상입니다.");
        }
        var waiting = repository.findFirstByNameNormAndEmailNormAndActiveYnInOrderByIdDesc(
                nn, en, java.util.List.of("P", "H"));
        if (waiting.isPresent()) {
            BlockedCustomer pending = waiting.get();
            pending.setActiveYn("Y");
            pending.setRegisteredBy(user != null ? user.getUsername() : null);
            if (!str(body.get("reason")).isBlank()) pending.setReason(str(body.get("reason")));
            pending.setBlockedUntil(LocalDateTime.now().plusYears(10));
            pending.setNoticeShownAt(null);
            pending.setContentUpdatedAt(LocalDateTime.now());
            pending.setContentUpdatedBy(user != null ? user.getUsername() : null);
            return toRow(repository.save(pending));
        }
        BlockedCustomer row = new BlockedCustomer();
        row.setCustomerName(name);
        row.setCustomerEmail(email);
        row.setNameNorm(nn);
        row.setEmailNorm(en);
        row.setFailCount(0);
        row.setSource("MANUAL");
        row.setReason(str(body.get("reason")));
        row.setActiveYn("Y");
        row.setRegisteredBy(user != null ? user.getUsername() : null);
        row.setPgVendor(str(body.get("pgVendor")));
        String compId = str(body.get("compId"));
        String compNm = str(body.get("compNm"));
        if (!compId.isBlank()) {
            OrgUnit ou = orgUnitRepository.findByCodeIgnoreCase(compId)
                    .orElseThrow(() -> new IllegalArgumentException("유효한 가맹점 업체코드가 아닙니다."));
            if (ou.getOrgLevel() != OrgLevel.MERCHANT) {
                throw new IllegalArgumentException("유효한 가맹점 업체코드가 아닙니다.");
            }
            row.setRegisteredOrgUnitId(ou.getId());
            row.setRegisteredCompId(ou.getCode());
            row.setRegisteredCompNm(compNm.isBlank() ? ou.getName() : compNm);
        } else if (!compNm.isBlank()) {
            row.setRegisteredCompNm(compNm);
        }
        row.setBlockedUntil(LocalDateTime.now().plusYears(10));
        return toRow(repository.save(row));
    }

    @Transactional
    public Map<String, Object> update(Authentication authentication, Map<String, Object> body) {
        assertWrite(authentication);
        AppUser user = resolveUser(authentication);
        long id = Long.parseLong(str(body.get("id")));
        BlockedCustomer row = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("대상을 찾을 수 없습니다."));
        if (!"Y".equalsIgnoreCase(row.getActiveYn())) {
            throw new IllegalStateException("등록 상태만 수정할 수 있습니다.");
        }
        if (body.get("customerName") != null) row.setCustomerName(str(body.get("customerName")));
        if (body.get("customerEmail") != null) row.setCustomerEmail(str(body.get("customerEmail")));
        row.setNameNorm(BlockedCustomerService.normName(row.getCustomerName()));
        row.setEmailNorm(BlockedCustomerService.normEmail(row.getCustomerEmail()));
        if (body.get("reason") != null) row.setReason(str(body.get("reason")));
        if (body.get("compId") != null) row.setRegisteredCompId(str(body.get("compId")));
        if (body.get("compNm") != null) row.setRegisteredCompNm(str(body.get("compNm")));
        if (body.get("pgVendor") != null) row.setPgVendor(str(body.get("pgVendor")));
        row.setContentUpdatedAt(LocalDateTime.now());
        row.setContentUpdatedBy(user != null ? user.getUsername() : null);
        return toRow(repository.save(row));
    }

    @Transactional
    public Map<String, Object> release(Authentication authentication, Map<String, Object> body) {
        assertWrite(authentication);
        AppUser user = resolveUser(authentication);
        String totp = str(body.get("totpCode"));
        if (totp.isBlank()) totp = str(body.get("otp"));
        authService.verifyTotpOrThrow(user, totp);
        long id = Long.parseLong(str(body.get("id")));
        String reason = str(body.get("releaseReason"));
        if (reason.isBlank()) throw new IllegalArgumentException("해지 사유를 입력하세요.");
        BlockedCustomer row = releaseOne(id, user != null ? user.getUsername() : null, reason);
        return toRow(row);
    }

    @Transactional
    public Map<String, Object> releaseBulk(Authentication authentication, Map<String, Object> body) {
        assertWrite(authentication);
        AppUser user = resolveUser(authentication);
        String totp = str(body.get("totpCode"));
        if (totp.isBlank()) totp = str(body.get("otp"));
        authService.verifyTotpOrThrow(user, totp);
        String reason = str(body.get("releaseReason"));
        if (reason.isBlank()) throw new IllegalArgumentException("해지 사유를 입력하세요.");
        List<Long> ids = new ArrayList<>();
        Object raw = body.get("ids");
        if (raw instanceof List<?> list) {
            for (Object o : list) {
                try { ids.add(Long.parseLong(String.valueOf(o))); } catch (Exception ignored) { }
            }
        }
        if ("ALL".equalsIgnoreCase(str(body.get("mode")))) {
            String active = normalizeActive(str(body.get("searchActiveYn")));
            LocalDateTime bulkFrom = startOfDay(str(body.get("searchFromDate")));
            if (bulkFrom == null) bulkFrom = LocalDateTime.of(1970, 1, 1, 0, 0);
            LocalDateTime bulkTo = endOfDay(str(body.get("searchToDate")));
            if (bulkTo == null) bulkTo = LocalDateTime.of(9999, 12, 31, 23, 59, 59);
            for (BlockedCustomer row : repository.findActiveForBulk(active,
                    str(body.get("searchKeyword")), bulkFrom, bulkTo)) {
                ids.add(row.getId());
            }
        }
        int released = 0;
        int skipped = 0;
        String username = user != null ? user.getUsername() : null;
        for (Long id : ids) {
            try {
                releaseOne(id, username, reason);
                released++;
            } catch (Exception e) {
                skipped++;
            }
        }
        if (released == 0) throw new IllegalStateException("해지할 등록 고객이 없습니다.");
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("releasedCount", released);
        out.put("skippedCount", skipped);
        return out;
    }

    public PageResult<Map<String, Object>> listPending(Authentication authentication, String searchKeyword, int page, int size) {
        assertAccess(authentication);
        int p = Math.max(1, page);
        int s = Math.min(Math.max(size, 1), 200);
        String kw = searchKeyword != null ? searchKeyword.trim() : "";
        Page<BlockedCustomer> pg = repository.searchPending(kw, PageRequest.of(p - 1, s));
        List<Map<String, Object>> rows = new ArrayList<>();
        int base = (p - 1) * s;
        int i = 0;
        for (BlockedCustomer row : pg.getContent()) {
            Map<String, Object> m = toRow(row);
            m.put("rowNo", base + i + 1);
            m.put("statusLabel", "H".equalsIgnoreCase(row.getActiveYn()) ? "보류" : "대기");
            rows.add(m);
            i++;
        }
        PageResult<Map<String, Object>> pr = new PageResult<>();
        pr.setList(rows);
        pr.setPage(p);
        pr.setSize(s);
        pr.setTotalElements(pg.getTotalElements());
        pr.setTotalPages(pg.getTotalPages());
        return pr;
    }

    @Transactional
    public Map<String, Object> registerPending(Authentication authentication, Map<String, Object> body) {
        assertWrite(authentication);
        AppUser user = resolveUser(authentication);
        long id = Long.parseLong(str(body.get("id")));
        BlockedCustomer row = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("대상을 찾을 수 없습니다."));
        String st = row.getActiveYn() != null ? row.getActiveYn().trim().toUpperCase(Locale.ROOT) : "";
        if (!"P".equals(st) && !"H".equals(st)) {
            throw new IllegalStateException("대기 또는 보류 상태만 등록할 수 있습니다.");
        }
        if (repository.findFirstByNameNormAndEmailNormAndActiveYn(row.getNameNorm(), row.getEmailNorm(), "Y").isPresent()) {
            throw new IllegalArgumentException("이미 등록된 차단관리 대상입니다.");
        }
        row.setActiveYn("Y");
        row.setRegisteredBy(user != null ? user.getUsername() : null);
        row.setBlockedUntil(LocalDateTime.now().plusYears(10));
        row.setNoticeShownAt(null);
        row.setContentUpdatedAt(LocalDateTime.now());
        row.setContentUpdatedBy(user != null ? user.getUsername() : null);
        if (row.getReason() == null || row.getReason().isBlank()) {
            row.setReason("관리자 등록");
        }
        return toRow(repository.save(row));
    }

    @Transactional
    public Map<String, Object> holdPending(Authentication authentication, Map<String, Object> body) {
        assertWrite(authentication);
        AppUser user = resolveUser(authentication);
        long id = Long.parseLong(str(body.get("id")));
        BlockedCustomer row = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("대상을 찾을 수 없습니다."));
        String st = row.getActiveYn() != null ? row.getActiveYn().trim().toUpperCase(Locale.ROOT) : "";
        if (!"P".equals(st) && !"H".equals(st)) {
            throw new IllegalStateException("대기 상태만 보류할 수 있습니다.");
        }
        row.setActiveYn("H");
        row.setContentUpdatedAt(LocalDateTime.now());
        row.setContentUpdatedBy(user != null ? user.getUsername() : null);
        return toRow(repository.save(row));
    }

    public Map<String, Object> backfill(Authentication authentication) {
        assertWrite(authentication);
        return blockedCustomerService.backfillFromHistory();
    }

    private BlockedCustomer releaseOne(long id, String username, String reason) {
        BlockedCustomer row = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("대상을 찾을 수 없습니다."));
        if (!"Y".equalsIgnoreCase(row.getActiveYn())) {
            throw new IllegalStateException("이미 해지된 건입니다.");
        }
        row.setActiveYn("N");
        row.setReleasedAt(LocalDateTime.now());
        row.setReleasedBy(username);
        row.setReleasedReason(reason);
        row.setBlockedUntil(null);
        repository.save(row);
        blockedCustomerService.clearIdentityState(row.getNameNorm(), row.getEmailNorm());
        return row;
    }

    private Map<String, Object> toRow(BlockedCustomer row) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", row.getId());
        m.put("customerName", row.getCustomerName());
        m.put("customerEmail", row.getCustomerEmail());
        m.put("failCount", row.getFailCount());
        m.put("source", row.getSource());
        m.put("regTypeLabel", "AUTO".equalsIgnoreCase(row.getSource()) ? "자동" : "수동");
        m.put("compId", row.getRegisteredCompId());
        m.put("compNm", row.getRegisteredCompNm());
        m.put("pgVendor", row.getPgVendor());
        m.put("reason", row.getReason());
        m.put("activeYn", row.getActiveYn());
        m.put("registeredBy", row.getRegisteredBy());
        m.put("registeredAt", row.getCreatedAt() != null ? row.getCreatedAt().toString() : null);
        m.put("lastModifiedAt", row.getContentUpdatedAt() != null ? row.getContentUpdatedAt().toString() : null);
        m.put("releasedAt", row.getReleasedAt() != null ? row.getReleasedAt().toString() : null);
        m.put("releasedBy", row.getReleasedBy());
        m.put("releasedReason", row.getReleasedReason());
        return m;
    }

    private void assertAccess(Authentication authentication) {
        accessDeniedReason(authentication).ifPresent(msg -> { throw new IllegalStateException(msg); });
    }

    private void assertWrite(Authentication authentication) {
        assertAccess(authentication);
        if (!canWrite(authentication)) {
            throw new IllegalStateException("등록·해지 권한이 없습니다(본사권한설정).");
        }
    }

    private AppUser resolveUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AppUser u)) {
            return null;
        }
        return u;
    }

    private static String normalizeActive(String raw) {
        if (raw == null || raw.isBlank() || "ALL".equalsIgnoreCase(raw.trim())) return "ALL";
        return "N".equalsIgnoreCase(raw.trim()) ? "N" : "Y";
    }

    private static LocalDateTime startOfDay(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (!s.matches("\\d{4}-\\d{2}-\\d{2}")) return null;
        return java.time.LocalDate.parse(s).atStartOfDay();
    }

    private static LocalDateTime endOfDay(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (!s.matches("\\d{4}-\\d{2}-\\d{2}")) return null;
        return java.time.LocalDate.parse(s).atTime(23, 59, 59);
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }
}
