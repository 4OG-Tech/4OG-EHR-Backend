package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "CLAIM_HEADER")
@Data
@EntityListeners(AuditingEntityListener.class)
public class ClaimHeader extends Auditable{
    
    @Id
    @Column(name = "CLAIM_ID")
    private String claimId;

    @Column(name = "PATIENT_ID")
    private String patientId;
    
    @Column(name = "PATIENT_CONTROL_NUMBER")
    private String patientControlNumber;
    
    @Column(name = "PROVIDER_ID")
    private String providerId;
    
    @Column(name = "PAYER_ID")
    private String payerId;
    
    @Column(name = "PAYER_NAME")
    private String payerName;

    @Column(name = "HEALTH_PROGRAM")
    private String healthProgram;

    @Column(name = "INSURANCE_ID_NUMBER")
    private String insuranceIdNumber;

    @Column(name = "RELATIONSHIP_TO_INSURED")
    private String relationshipToInsured;

    @Column(name = "CLAIM_STATUS")
    private String claimStatus;
    
    @Column(name = "PAYMENT_RESPONSIBILITY_LEVEL_CODE")
    private String paymentResponsibilityLevelCode;
    
    @Column(name = "CLAIM_FILING_CODE")
    private String claimFilingCode;
    
    @Column(name = "BENEFIT_ASSIGNMENT_CERTIFICATION_INDICATOR")
    private String benefitsAssignmentCertificationIndicator;
    
    @Column(name = "PLAN_PARTICIPATION_CODE")
    private String planParticipationCode;
    
    @Column(name = "RELEASE_INFORMATION_CODE")
    private String releaseInformationCode;

}

