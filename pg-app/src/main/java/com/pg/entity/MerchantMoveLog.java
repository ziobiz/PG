package com.pg.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 가맹점 총판 이동 내역.
 */
@Entity
@Table(name = "tb_merchant_move_log")
public class MerchantMoveLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "org_unit_id", nullable = false)
    private Long orgUnitId;

    @Column(name = "comp_id", nullable = false, length = 50)
    private String compId;

    @Column(name = "comp_nm", length = 200)
    private String compNm;

    @Column(name = "from_parent_id")
    private Long fromParentId;

    @Column(name = "from_parent_code", length = 50)
    private String fromParentCode;

    @Column(name = "from_parent_name", length = 200)
    private String fromParentName;

    @Column(name = "to_parent_id")
    private Long toParentId;

    @Column(name = "to_parent_code", length = 50)
    private String toParentCode;

    @Column(name = "to_parent_name", length = 200)
    private String toParentName;

    @Column(name = "from_master_dist_id")
    private Long fromMasterDistId;

    @Column(name = "from_master_dist_code", length = 50)
    private String fromMasterDistCode;

    @Column(name = "from_master_dist_name", length = 200)
    private String fromMasterDistName;

    @Column(name = "to_master_dist_id")
    private Long toMasterDistId;

    @Column(name = "to_master_dist_code", length = 50)
    private String toMasterDistCode;

    @Column(name = "to_master_dist_name", length = 200)
    private String toMasterDistName;

    @Column(name = "base_currency", length = 40)
    private String baseCurrency;

    @Column(name = "moved_by", length = 100)
    private String movedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "settings_snapshot", columnDefinition = "TEXT")
    private String settingsSnapshot;

    @Column(name = "restored_yn", length = 1)
    private String restoredYn = "N";

    @Column(name = "restored_at")
    private LocalDateTime restoredAt;

    @Column(name = "restored_by", length = 100)
    private String restoredBy;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now(java.time.ZoneId.of("Asia/Bangkok"));
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrgUnitId() { return orgUnitId; }
    public void setOrgUnitId(Long orgUnitId) { this.orgUnitId = orgUnitId; }
    public String getCompId() { return compId; }
    public void setCompId(String compId) { this.compId = compId; }
    public String getCompNm() { return compNm; }
    public void setCompNm(String compNm) { this.compNm = compNm; }
    public Long getFromParentId() { return fromParentId; }
    public void setFromParentId(Long fromParentId) { this.fromParentId = fromParentId; }
    public String getFromParentCode() { return fromParentCode; }
    public void setFromParentCode(String fromParentCode) { this.fromParentCode = fromParentCode; }
    public String getFromParentName() { return fromParentName; }
    public void setFromParentName(String fromParentName) { this.fromParentName = fromParentName; }
    public Long getToParentId() { return toParentId; }
    public void setToParentId(Long toParentId) { this.toParentId = toParentId; }
    public String getToParentCode() { return toParentCode; }
    public void setToParentCode(String toParentCode) { this.toParentCode = toParentCode; }
    public String getToParentName() { return toParentName; }
    public void setToParentName(String toParentName) { this.toParentName = toParentName; }
    public Long getFromMasterDistId() { return fromMasterDistId; }
    public void setFromMasterDistId(Long fromMasterDistId) { this.fromMasterDistId = fromMasterDistId; }
    public String getFromMasterDistCode() { return fromMasterDistCode; }
    public void setFromMasterDistCode(String fromMasterDistCode) { this.fromMasterDistCode = fromMasterDistCode; }
    public String getFromMasterDistName() { return fromMasterDistName; }
    public void setFromMasterDistName(String fromMasterDistName) { this.fromMasterDistName = fromMasterDistName; }
    public Long getToMasterDistId() { return toMasterDistId; }
    public void setToMasterDistId(Long toMasterDistId) { this.toMasterDistId = toMasterDistId; }
    public String getToMasterDistCode() { return toMasterDistCode; }
    public void setToMasterDistCode(String toMasterDistCode) { this.toMasterDistCode = toMasterDistCode; }
    public String getToMasterDistName() { return toMasterDistName; }
    public void setToMasterDistName(String toMasterDistName) { this.toMasterDistName = toMasterDistName; }
    public String getBaseCurrency() { return baseCurrency; }
    public void setBaseCurrency(String baseCurrency) { this.baseCurrency = baseCurrency; }
    public String getMovedBy() { return movedBy; }
    public void setMovedBy(String movedBy) { this.movedBy = movedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getSettingsSnapshot() { return settingsSnapshot; }
    public void setSettingsSnapshot(String settingsSnapshot) { this.settingsSnapshot = settingsSnapshot; }
    public String getRestoredYn() { return restoredYn; }
    public void setRestoredYn(String restoredYn) { this.restoredYn = restoredYn; }
    public LocalDateTime getRestoredAt() { return restoredAt; }
    public void setRestoredAt(LocalDateTime restoredAt) { this.restoredAt = restoredAt; }
    public String getRestoredBy() { return restoredBy; }
    public void setRestoredBy(String restoredBy) { this.restoredBy = restoredBy; }
}
