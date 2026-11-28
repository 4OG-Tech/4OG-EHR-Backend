package com.health.model.entity;

import java.io.Serializable;

import jakarta.persistence.*;
import lombok.*;


/**
 * Entity representing the HealthCareCardiology table.
 * This entity stores cardiology-related data for patients.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_CARDIOLOGY")
@Data
@EqualsAndHashCode(callSuper = true)
public class HealthCareCardiology extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "HEALTH_CARE_CARDIOLOGY_ID", length = 20, nullable = false)
    private String healthCareCardiologyId;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", length = 20)
    private String partyId;
    
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID")
    private transient Patient patient;

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID")
    private transient HealthCareVisit healthCareVisit;

    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;

    @Column(name = "HEART_RATE", length = 20)
    private String heartRate;

    @Column(name = "RESPIRATORY_RATE", length = 20)
    private String respiratoryRate;

    @Column(name = "SYSTOLIC_BP", length = 20)
    private String systolicBp;

    @Column(name = "DIASTOLIC_BP", length = 20)
    private String diastolicBp;

    @Column(name = "OXYGEN_SATURATION", length = 20)
    private String oxygenSaturation;

    @Column(name = "CARDIOLOGY_SYMPTOMS", length = 500)
    private String cardiologySymptoms;

    @Column(name = "HEART_RHYTHM", length = 20)
    private String heartRhythm;

    @Column(name = "EJECTION_FRACTION", length = 20)
    private String ejectionFraction;

    @Column(name = "QRS_COMPLEX", length = 20)
    private String qrsComplex;

    @Column(name = "CTNI", length = 20)
    private String ctni;

    @Column(name = "CTNT", length = 20)
    private String ctnt;

    @Column(name = "BNP", length = 20)
    private String bnp;

    @Column(name = "NT_PROBNP", length = 20)
    private String ntProbnp;

    @Column(name = "LDL", length = 20)
    private String ldl;

    @Column(name = "HDL", length = 20)
    private String hdl;

    @Column(name = "TRIGLYCERIDES", length = 20)
    private String triglycerides;

    @Column(name = "TOTAL_CHOLESTEROL", length = 20)
    private String totalCholesterol;
    
    @Column(name = "CARDIAC_OUTPUT_CO", length = 20)
    private String cardiacOutput;
    
    @Column(name = "STROKE_VOLUME_SV", length = 20)
    private String strokeVolume;
    
    @Column(name = "NORMAL_PAP", length = 20)
    private String normalPap;
    
    @Column(name = "SYSTOLIC_PAP", length = 20)
    private String systolicPap;
    
    @Column(name = "DIASTOLIC_PAP", length = 20)
    private String diastolicPap;
}