package com.health.model.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "CLAIM_BILLING_SUMMARY")
@Data
public class ClaimBillingSummary {

    @Id
    @Column(name = "CLAIM_ID")
    private String claimId;

    @OneToOne
    @JoinColumn(name = "CLAIM_ID", insertable = false, updatable = false)
    private ClaimHeader claimHeader;

    @Column(name = "PROVIDER_ID")
    private String providerId;

    @Column(name = "COPAY")
    private BigDecimal copay;

    @Column(name = "DEDUCTIBLE")
    private BigDecimal deductible;

    @Column(name = "COINSURANCE")
    private BigDecimal coinsurance;

    @Column(name = "TOTAL_PAID")
    private BigDecimal totalPaid;

    @Column(name = "TOTAL_CHARGES")
    private BigDecimal totalCharges;
    
    @Column(name = "PAYER_AMOUNT")
    private BigDecimal payerAmount;

    @Column(name = "ADJUSTMENTS")
    private BigDecimal adjustments;

    @Column(name = "PATIENT_AMOUNT")
    private BigDecimal patientAmount;

}
