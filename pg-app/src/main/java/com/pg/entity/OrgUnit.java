package com.pg.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * 영업 조직 단위 (총본사/지역본사/총판/지사/대리점/가맹점)
 */
@Entity
@Table(name = "tb_org_unit")
public class OrgUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "org_level", nullable = false, length = 20)
    private OrgLevel orgLevel;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 20)
    private String status = "ACTIVE";

    /**
     * LEVEL_DEFAULT: 조직 단계(orgLevel)별 기본 매트릭스만 사용.
     * CUSTOM: tb_org_unit_page_permission 오버라이드를 병합.
     * <p>운영 DB는 V33 SQL로 NOT NULL+DEFAULT를 줄 수 있다. dev H2는 ddl-auto가 NOT NULL 컬럼만 추가할 때
     * 테이블 복사 INSERT가 실패하므로 JPA 매핑은 nullable로 두고 저장 시 기본값으로 맞춘다.</p>
     */
    @Column(name = "page_permission_mode", length = 20)
    private String pagePermissionMode = "LEVEL_DEFAULT";

    /** 관리자 웹 태블릿 UI 사용 Y/N — N이면 해당 조직 소속은 태블릿 메뉴 URL이 적용되지 않습니다. */
    @Column(name = "tablet_feature_use_yn", length = 1)
    private String tabletFeatureUseYn = "Y";

    /** 다른 총판으로 이동한 가맹점 Y/N. 업체관리 트리에서 아이콘 색으로 구분합니다. */
    @Column(name = "merchant_moved_yn", length = 1)
    private String merchantMovedYn = "N";

    /** 이동을 복원한 가맹점 Y/N. 업체관리 트리에서 빨강 파스텔 아이콘으로 구분합니다. */
    @Column(name = "merchant_restored_yn", length = 1)
    private String merchantRestoredYn = "N";

    /** 본사·총판 도메인 설정 화면용 표시 이름 */
    @Column(name = "domain_setting_name", length = 200)
    private String domainSettingName;

    /** 본사·총판 도메인 설정 — 브라우저 &lt;title&gt; (설정 이름·브랜딩 siteName 과 별도) */
    @Column(name = "domain_page_title", length = 200)
    private String domainPageTitle;

    @Column(name = "org_domain_admin_url", length = 500)
    private String orgDomainAdminUrl;

    @Column(name = "org_domain_api_url", length = 500)
    private String orgDomainApiUrl;

    @Column(name = "domain_urls_updated_at")
    private LocalDateTime domainUrlsUpdatedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    private void normalizePagePermissionMode() {
        if (pagePermissionMode == null || pagePermissionMode.isBlank()) {
            pagePermissionMode = "LEVEL_DEFAULT";
        }
    }

    private void normalizeTabletFeatureUseYn() {
        if (tabletFeatureUseYn == null || tabletFeatureUseYn.isBlank()) {
            tabletFeatureUseYn = "Y";
        } else {
            tabletFeatureUseYn = "Y".equalsIgnoreCase(tabletFeatureUseYn.trim()) ? "Y" : "N";
        }
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        normalizePagePermissionMode();
        normalizeTabletFeatureUseYn();
    }

    @PreUpdate
    protected void onUpdate() {
        normalizePagePermissionMode();
        normalizeTabletFeatureUseYn();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public OrgLevel getOrgLevel() { return orgLevel; }
    public void setOrgLevel(OrgLevel orgLevel) { this.orgLevel = orgLevel; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPagePermissionMode() {
        return (pagePermissionMode != null && !pagePermissionMode.isBlank()) ? pagePermissionMode : "LEVEL_DEFAULT";
    }
    public void setPagePermissionMode(String pagePermissionMode) { this.pagePermissionMode = pagePermissionMode; }
    public String getTabletFeatureUseYn() { return tabletFeatureUseYn; }
    public void setTabletFeatureUseYn(String tabletFeatureUseYn) { this.tabletFeatureUseYn = tabletFeatureUseYn; }
    public String getMerchantMovedYn() { return merchantMovedYn; }
    public void setMerchantMovedYn(String merchantMovedYn) { this.merchantMovedYn = merchantMovedYn; }
    public String getMerchantRestoredYn() { return merchantRestoredYn; }
    public void setMerchantRestoredYn(String merchantRestoredYn) { this.merchantRestoredYn = merchantRestoredYn; }
    public String getDomainSettingName() { return domainSettingName; }
    public void setDomainSettingName(String domainSettingName) { this.domainSettingName = domainSettingName; }
    public String getDomainPageTitle() { return domainPageTitle; }
    public void setDomainPageTitle(String domainPageTitle) { this.domainPageTitle = domainPageTitle; }
    public String getOrgDomainAdminUrl() { return orgDomainAdminUrl; }
    public void setOrgDomainAdminUrl(String orgDomainAdminUrl) { this.orgDomainAdminUrl = orgDomainAdminUrl; }
    public String getOrgDomainApiUrl() { return orgDomainApiUrl; }
    public void setOrgDomainApiUrl(String orgDomainApiUrl) { this.orgDomainApiUrl = orgDomainApiUrl; }
    public LocalDateTime getDomainUrlsUpdatedAt() { return domainUrlsUpdatedAt; }
    public void setDomainUrlsUpdatedAt(LocalDateTime domainUrlsUpdatedAt) { this.domainUrlsUpdatedAt = domainUrlsUpdatedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
