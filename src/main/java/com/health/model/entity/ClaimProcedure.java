package com.health.model.entity;

import java.time.LocalDate;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "CLAIM_PROCEDURES")
@EntityListeners(AuditingEntityListener.class)
@Data
public class ClaimProcedure extends Auditable{

    @Id
    @Column(name = "CLAIM_PROC_ID")
    private String claimProcId;

    @ManyToOne
    @JoinColumn(name = "CLAIM_ID")
    private ClaimHeader claimHeader;
    
    @Column(name = "HEALTH_CARE_VISIT_ID")
    private String healthCareVisitId;

    @Column(name = "PROCEDURE_CODE")
    private String procedureCode;

    @Column(name = "PROCEDURE_DESCRIPTION")
    private String procedureDescription;

    @Column(name = "MEASUREMENT_UNIT")
    private String measurementUnit;

    @Column(name = "SERVICE_UNIT_COUNT")
    private String serviceUnitCount;
    
    @Column(name = "CHARGES")
    private BigDecimal charges;

    @Column(name = "DIAGNOSIS_POINTERS")
    private String diagnosisPointers;

    @Column(name = "PLACE_OF_SERVICE_CODE")
    private String placeOfServiceCode;
    
    @Column(name = "VISIT_START_DATE")
    private LocalDate visitStartDate;
    
    @Column(name = "VISIT_END_DATE")
    private LocalDate visitEndDate;

    @Column(name = "SERVICE_START_DATE")
    private LocalDate serviceStartDate;
    
    @Column(name = "SERVICE_END_DATE")
    private LocalDate serviceEndDate;
    
}
