package com.pg.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_blocked_customer_fail_event")
public class BlockedCustomerFailEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name_norm", nullable = false, length = 200)
    private String nameNorm;

    @Column(name = "email_norm", nullable = false, length = 200)
    private String emailNorm;

    @Column(name = "org_unit_id")
    private Long orgUnitId;

    @Column(name = "trn_id", length = 20)
    private String trnId;

    @Column(name = "outcome_code", length = 32)
    private String outcomeCode;

    @Column(name = "occurred_at")
    private LocalDateTime occurredAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNameNorm() { return nameNorm; }
    public void setNameNorm(String nameNorm) { this.nameNorm = nameNorm; }
    public String getEmailNorm() { return emailNorm; }
    public void setEmailNorm(String emailNorm) { this.emailNorm = emailNorm; }
    public Long getOrgUnitId() { return orgUnitId; }
    public void setOrgUnitId(Long orgUnitId) { this.orgUnitId = orgUnitId; }
    public String getTrnId() { return trnId; }
    public void setTrnId(String trnId) { this.trnId = trnId; }
    public String getOutcomeCode() { return outcomeCode; }
    public void setOutcomeCode(String outcomeCode) { this.outcomeCode = outcomeCode; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
    public void setOccurredAt(LocalDateTime occurredAt) { this.occurredAt = occurredAt; }
}
