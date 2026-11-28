package com.health.model.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "CLAIM_DIAGNOSIS")
@EntityListeners(AuditingEntityListener.class)
@Data
public class ClaimDiagnosis extends Auditable{

    @Id
    @Column(name = "CLAIM_DIAG_ID")
    private String claimDiagId;

    @ManyToOne
    @JoinColumn(name = "CLAIM_ID")
    private ClaimHeader claimHeader;

    @Column(name = "HEALTH_CARE_VISIT_ID")
    private String healthCareVisitId;
    
    @Column(name = "DIAGNOSIS_CODE")
    private String diagnosisCode;
    
    @Column(name = "DIAGNOSIS_TYPE_CODE")
    private String diagnosisTypeCode;

    @Column(name = "DIAGNOSIS_DESCRIPTION")
    private String diagnosisDescription;

    @Column(name = "POSITION")
    private String position;
    
    @Column(name = "VISIT_START_DATE")
    private LocalDate visitStartDate;
    
    @Column(name = "VISIT_END_DATE")
    private LocalDate visitEndDate;
}
