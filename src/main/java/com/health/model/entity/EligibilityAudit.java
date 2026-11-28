package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "ELIGIBILITY_AUDIT")
@Data
public class EligibilityAudit extends Auditable {

    @Id
    @Column(name = "ELIGIBILITY_AUDIT_ID", length = 20, nullable = false)
    private String eligibilityAuditId;

    @Column(name = "PROVIDER_PARTY_ID", length = 20, nullable = false)
    private String providerPartyId;

    @Column(name = "PATIENT_PARTY_ID", length = 20, nullable = false)
    private String patientPartyId;

    @Column(name = "PATIENT_FIRST_NAME", length = 100, nullable = false)
    private String patientFirstName;

    @Column(name = "PATIENT_LAST_NAME", length = 100, nullable = false)
    private String patientLastName;

    @Column(name = "PATIENT_DOB")
    private LocalDate patientDob;

    @Column(name = "PAYER_NAME")
    private String payerName;
    
    @Column(name = "PLAN_DATE_INFORMATION")
    private String planDateInformation;
    
    @Column(name = "SERVICE_TYPES")
    private String serviceTypes;

    @Lob
    @Column(name = "RESPONSE_JSON")
    private String responseJson;

    @Column(name = "STATUS_CODE", length = 100, nullable = false)
    private String statusCode;

    @Column(name = "STATUS", length = 50, nullable = false)
    private String status;

}