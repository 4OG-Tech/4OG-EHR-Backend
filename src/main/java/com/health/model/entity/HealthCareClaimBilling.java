package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_CLAIM_BILLING") 
@Data 
public class HealthCareClaimBilling extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_CLAIM_BILLING_ID", nullable = false, length = 20)
    private String healthCareClaimId;

    @Column(name = "CLAIM_ID", length = 20)
    private String claimId;

    @Column(name = "INVOICE_ID")
    private String invoiceId;

    @Column(name = "PAYMENT_ID")
    private String paymentId; 
    
}
