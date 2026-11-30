package com.pg.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_volume_commitment", uniqueConstraints = @UniqueConstraint(columnNames = "merchant_id"))
public class VolumeCommitment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "merchant_id", nullable = false, length = 50)
    private String merchantId;
    @Column(name = "mode", nullable = false, length = 16)
    private String mode = "FOLLOW";
    @Column(name = "monthly_amount", nullable = false, precision = 21, scale = 8)
    private BigDecimal monthlyAmount = BigDecimal.ZERO;
    @Column(name = "penalty_pct", nullable = false, precision = 7, scale = 4)
    private BigDecimal penaltyPct = BigDecimal.ZERO;
    @Column(name = "penalty_fixed", nullable = false, precision = 21, scale = 8)
    private BigDecimal penaltyFixed = BigDecimal.ZERO;
    @Column(name = "billing_ccy", nullable = false, length = 3)
    private String billingCcy = "KRW";
    @Column(name = "exempt_months", columnDefinition = "TEXT")
    private String exemptMonths;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist void create() { createdAt = updatedAt = LocalDateTime.now(); }
    @PreUpdate void update() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String v) { merchantId = v; }
    public String getMode() { return mode; }
    public void setMode(String v) { mode = v; }
    public BigDecimal getMonthlyAmount() { return monthlyAmount; }
    public void setMonthlyAmount(BigDecimal v) { monthlyAmount = v; }
    public BigDecimal getPenaltyPct() { return penaltyPct; }
    public void setPenaltyPct(BigDecimal v) { penaltyPct = v; }
    public BigDecimal getPenaltyFixed() { return penaltyFixed; }
    public void setPenaltyFixed(BigDecimal v) { penaltyFixed = v; }
    public String getBillingCcy() { return billingCcy; }
    public void setBillingCcy(String v) { billingCcy = v; }
    public String getExemptMonths() { return exemptMonths; }
    public void setExemptMonths(String v) { exemptMonths = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
