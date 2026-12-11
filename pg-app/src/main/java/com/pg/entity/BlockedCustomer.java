package com.pg.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_blocked_customer")
public class BlockedCustomer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_name", nullable = false, length = 200)
    private String customerName;

    @Column(name = "customer_email", nullable = false, length = 200)
    private String customerEmail;

    @Column(name = "name_norm", nullable = false, length = 200)
    private String nameNorm;

    @Column(name = "email_norm", nullable = false, length = 200)
    private String emailNorm;

    @Column(name = "fail_count", nullable = false)
    private Integer failCount = 0;

    @Column(name = "blocked_until")
    private LocalDateTime blockedUntil;

    @Column(name = "source", nullable = false, length = 16)
    private String source = "MANUAL";

    @Column(name = "reason", length = 500)
    private String reason;

    /** Y 등록, N 해지, C 집계 중(목록 비표시), P 대기, H 보류 */
    @Column(name = "active_yn", nullable = false, length = 1)
    private String activeYn = "Y";

    @Column(name = "notice_shown_at")
    private LocalDateTime noticeShownAt;

    @Column(name = "registered_by", length = 64)
    private String registeredBy;

    @Column(name = "registered_org_unit_id")
    private Long registeredOrgUnitId;

    @Column(name = "registered_comp_id", length = 32)
    private String registeredCompId;

    @Column(name = "registered_comp_nm", length = 200)
    private String registeredCompNm;

    @Column(name = "pg_vendor", length = 32)
    private String pgVendor;

    @Column(name = "released_at")
    private LocalDateTime releasedAt;

    @Column(name = "released_by", length = 64)
    private String releasedBy;

    @Column(name = "released_reason", length = 500)
    private String releasedReason;

    @Column(name = "content_updated_at")
    private LocalDateTime contentUpdatedAt;

    @Column(name = "content_updated_by", length = 64)
    private String contentUpdatedBy;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime n = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = n;
        }
        updatedAt = n;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public String getNameNorm() { return nameNorm; }
    public void setNameNorm(String nameNorm) { this.nameNorm = nameNorm; }
    public String getEmailNorm() { return emailNorm; }
    public void setEmailNorm(String emailNorm) { this.emailNorm = emailNorm; }
    public Integer getFailCount() { return failCount; }
    public void setFailCount(Integer failCount) { this.failCount = failCount; }
    public LocalDateTime getBlockedUntil() { return blockedUntil; }
    public void setBlockedUntil(LocalDateTime blockedUntil) { this.blockedUntil = blockedUntil; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getActiveYn() { return activeYn; }
    public void setActiveYn(String activeYn) { this.activeYn = activeYn; }
    public String getRegisteredBy() { return registeredBy; }
    public void setRegisteredBy(String registeredBy) { this.registeredBy = registeredBy; }
    public Long getRegisteredOrgUnitId() { return registeredOrgUnitId; }
    public void setRegisteredOrgUnitId(Long registeredOrgUnitId) { this.registeredOrgUnitId = registeredOrgUnitId; }
    public String getRegisteredCompId() { return registeredCompId; }
    public void setRegisteredCompId(String registeredCompId) { this.registeredCompId = registeredCompId; }
    public String getRegisteredCompNm() { return registeredCompNm; }
    public void setRegisteredCompNm(String registeredCompNm) { this.registeredCompNm = registeredCompNm; }
    public String getPgVendor() { return pgVendor; }
    public void setPgVendor(String pgVendor) { this.pgVendor = pgVendor; }
    public LocalDateTime getReleasedAt() { return releasedAt; }
    public void setReleasedAt(LocalDateTime releasedAt) { this.releasedAt = releasedAt; }
    public String getReleasedBy() { return releasedBy; }
    public void setReleasedBy(String releasedBy) { this.releasedBy = releasedBy; }
    public String getReleasedReason() { return releasedReason; }
    public void setReleasedReason(String releasedReason) { this.releasedReason = releasedReason; }
    public LocalDateTime getContentUpdatedAt() { return contentUpdatedAt; }
    public void setContentUpdatedAt(LocalDateTime contentUpdatedAt) { this.contentUpdatedAt = contentUpdatedAt; }
    public String getContentUpdatedBy() { return contentUpdatedBy; }
    public void setContentUpdatedBy(String contentUpdatedBy) { this.contentUpdatedBy = contentUpdatedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public LocalDateTime getNoticeShownAt() { return noticeShownAt; }
    public void setNoticeShownAt(LocalDateTime noticeShownAt) { this.noticeShownAt = noticeShownAt; }
}
