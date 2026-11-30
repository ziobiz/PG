package com.pg.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_volume_commitment_result",
        uniqueConstraints = @UniqueConstraint(columnNames = {"result_type", "target_key", "channel", "target_month"}))
public class VolumeCommitmentResult {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="result_type", nullable=false, length=16) private String resultType = "MERCHANT";
    @Column(name="target_key", nullable=false, length=50) private String targetKey;
    @Column(name="channel", nullable=false, length=16) private String channel = "ALL";
    @Column(name="target_month", nullable=false, length=7) private String targetMonth;
    @Column(name="billing_ccy", nullable=false, length=3) private String billingCcy;
    @Column(name="committed_amount", nullable=false, precision=21, scale=8) private BigDecimal committedAmount = BigDecimal.ZERO;
    @Column(name="approved_amount", nullable=false, precision=21, scale=8) private BigDecimal approvedAmount = BigDecimal.ZERO;
    @Column(name="shortfall_amount", nullable=false, precision=21, scale=8) private BigDecimal shortfallAmount = BigDecimal.ZERO;
    @Column(name="penalty_pct", nullable=false, precision=7, scale=4) private BigDecimal penaltyPct = BigDecimal.ZERO;
    @Column(name="penalty_fixed", nullable=false, precision=21, scale=8) private BigDecimal penaltyFixed = BigDecimal.ZERO;
    @Column(name="payable_amount", nullable=false, precision=21, scale=8) private BigDecimal payableAmount = BigDecimal.ZERO;
    @Column(name="applied_amount", nullable=false, precision=21, scale=8) private BigDecimal appliedAmount = BigDecimal.ZERO;
    @Column(name="status", nullable=false, length=20) private String status = "PENDING";
    @Column(name="receivable_id") private Long receivableId;
    @Column(name="evaluated_at", nullable=false) private LocalDateTime evaluatedAt;
    @Column(name="applied_at") private LocalDateTime appliedAt;
    @PrePersist void create() { if (evaluatedAt == null) evaluatedAt = LocalDateTime.now(); }
    public Long getId(){return id;} public String getResultType(){return resultType;} public void setResultType(String v){resultType=v;}
    public String getTargetKey(){return targetKey;} public void setTargetKey(String v){targetKey=v;}
    public String getChannel(){return channel;} public void setChannel(String v){channel=v;}
    public String getTargetMonth(){return targetMonth;} public void setTargetMonth(String v){targetMonth=v;}
    public String getBillingCcy(){return billingCcy;} public void setBillingCcy(String v){billingCcy=v;}
    public BigDecimal getCommittedAmount(){return committedAmount;} public void setCommittedAmount(BigDecimal v){committedAmount=v;}
    public BigDecimal getApprovedAmount(){return approvedAmount;} public void setApprovedAmount(BigDecimal v){approvedAmount=v;}
    public BigDecimal getShortfallAmount(){return shortfallAmount;} public void setShortfallAmount(BigDecimal v){shortfallAmount=v;}
    public BigDecimal getPenaltyPct(){return penaltyPct;} public void setPenaltyPct(BigDecimal v){penaltyPct=v;}
    public BigDecimal getPenaltyFixed(){return penaltyFixed;} public void setPenaltyFixed(BigDecimal v){penaltyFixed=v;}
    public BigDecimal getPayableAmount(){return payableAmount;} public void setPayableAmount(BigDecimal v){payableAmount=v;}
    public BigDecimal getAppliedAmount(){return appliedAmount;} public void setAppliedAmount(BigDecimal v){appliedAmount=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Long getReceivableId(){return receivableId;} public void setReceivableId(Long v){receivableId=v;}
    public LocalDateTime getEvaluatedAt(){return evaluatedAt;} public LocalDateTime getAppliedAt(){return appliedAt;}
    public void setAppliedAt(LocalDateTime v){appliedAt=v;}
}
