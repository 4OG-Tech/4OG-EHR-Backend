package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * Entity class representing hospital drug codes.
 * This entity maps to the hospital_drug_code table.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HOSPITAL_DRUG_CODE")
public class HospitalDrugCode extends Auditable {

    @Id
    @Column(name = "DRUG_CODE_ID", length = 20, nullable = false, unique = true)
    private String drugCodeId;

    @ManyToOne
    @JoinColumn(name = "PRODUCT_ID", referencedColumnName = "PRODUCT_ID")
    private Product product;
    
    @Column(name = "HOSPITAL_PARTY_ID")
    private String hospitalPartyId;

    @ManyToOne
    @JoinColumn(name = "HOSPITAL_PARTY_ID", referencedColumnName = "PARTY_ID", nullable = false,insertable = false, updatable = false)
    private Party hospital;

    @Column(name = "DOCTOR_PARTY_ID", length = 10)
    private String doctorPartyId;

    @Column(name = "PATIENT_PARTY_ID", length = 10)
    private String patientPartyId;

    @Column(name = "MESSAGE_ID", length = 10)
    private String messageId;

    @Column(name = "EIR_PID", length = 10)
    private String eirPid;

    @Column(name = "VISIT_ID", length = 10)
    private String visitId;

    @Column(name = "DRUG_CODE", length = 20, nullable = false)
    private String drugCode;

    @Column(name = "NDC_CODE", length = 15)
    private String ndcCode;

    @Column(name = "GENERIC_SUBSTITUTION", length = 5)
    private String genericSubstitution;

    @Column(name = "E_PRESCRIBING_DRUGCODE", length = 10)
    private String ePrescribingDrugCode;

    @Column(name = "EIR_ICD_10", length = 10)
    private String eirIcd10;

    @Column(name = "ICD_10", length = 10)
    private String icd10;

    @Column(name = "ICD10_SHORT_DESCRIPTION", length = 255)
    private String icd10ShortDescription;

    @Column(name = "DAYS_SUPPLIED", length = 4)
    private String daysSupplied;

    @Column(name = "SIG_DIRECTIONS", length = 3000)
    private String sigDirections;

    @Column(name = "DISP_QUANTITY", precision = 20, scale = 0)
    private BigDecimal dispQuantity;

    @Column(name = "REFILLS", length = 10)
    private String refills;

    @Column(name = "DOSAGE", length = 3000)
    private String dosage;

    @Column(name = "STRENGTH", length = 255)
    private String strength;

    @Column(name = "COMPANY", length = 255)
    private String company;

    @Column(name = "PRESCRIPTION_ID", length = 10)
    private String prescriptionId;

    @Column(name = "CHANGE_REQ_ID", length = 10)
    private String changeReqId;

    @Column(name = "REQUEST_STATUS", length = 35)
    private String requestStatus;

    @Column(name = "PRESCRIPTION_STATUS", length = 50)
    private String prescriptionStatus;

    @Column(name = "DEA", length = 10)
    private String dea;

    @Column(name = "DRUG_NAME", length = 255)
    private String drugName;

    @Column(name = "NOTES", length = 3000)
    private String notes;

    @Column(name = "HEALTH_CARE_DRUG_ASSIGN_ID", length = 10)
    private String healthCareDrugAssignId;

    @Column(name = "PHARMACY_ID", length = 10)
    private String pharmacyId;

    @Column(name = "EFFECTIVE_DATE", length = 10)
    private String effectiveDate;

    @Column(name = "EXPIRATION_DATE", length = 10)
    private String expirationDate;
}
