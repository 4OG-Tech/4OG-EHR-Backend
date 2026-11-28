package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_MEDICAL_ISSUES")
@EqualsAndHashCode(callSuper = true)
public class HealthCareMedicalIssues extends Auditable {

   
    @Id
    @Column(name = "MEDICAL_ISSUE_ID", nullable = false, length = 20)
    private String medicalIssueId;
    
    @Column(name = "HEALTH_CARE_VISIT_ID", nullable = false, length = 20)
    private String healthCareVisitId;
    
    @Column(name = "PARTY_ID_FROM", nullable = false, length = 20)
    private String  doctorPartyId;
    
    @Column(name = "PARTY_ID_TO", nullable = false, length = 20)
    private String patientPartyId;

    /**
     * General medical issues.
     */
    @Column(name = "GENERAL_ISSUES", columnDefinition = "TEXT")
    private String generalIssues;

    /**
     * Skin-related medical issues.
     */
    @Column(name = "SKIN_ISSUES", columnDefinition = "TEXT")
    private String skinIssues;

    /**
     * Head, Eyes, Ears, Nose, and Throat (HEENT) related medical issues.
     */
    @Column(name = "HEENT_ISSUES", columnDefinition = "TEXT")
    private String heentIssues;

    /**
     * Cardiovascular system related medical issues.
     */
    @Column(name = "CARDIOVASCULAR_ISSUES", columnDefinition = "TEXT")
    private String cardiovascularIssues;

    /**
     * Respiratory system related medical issues.
     */
    @Column(name = "RESPIRATORY_ISSUES", columnDefinition = "TEXT")
    private String respiratoryIssues;

    /**
     * Gastrointestinal system related medical issues.
     */
    @Column(name = "GASTROINTESTINAL_ISSUES", columnDefinition = "TEXT")
    private String gastrointestinalIssues;

    /**
     * Genitourinary system related medical issues.
     */
    @Column(name = "GENITOURINARY_ISSUES", columnDefinition = "TEXT")
    private String genitourinaryIssues;

    /**
     * Musculoskeletal system related medical issues.
     */
    @Column(name = "MUSCULOSKELETAL_ISSUES", columnDefinition = "TEXT")
    private String musculoskeletalIssues;

    /**
     * Neurological system related medical issues.
     */
    @Column(name = "NEUROLOGICAL_ISSUES", columnDefinition = "TEXT")
    private String neurologicalIssues;

    /**
     * Psychiatric or mental health-related medical issues.
     */
    @Column(name = "PSYCHIATRIC_ISSUES", columnDefinition = "TEXT")
    private String psychiatricIssues;

    /**
     * Endocrine system related medical issues.
     */
    @Column(name = "ENDOCRINE_ISSUES", columnDefinition = "TEXT")
    private String endocrineIssues;

    /**
     * Hematologic or blood-related medical issues.
     */
    @Column(name = "HEMATOLOGIC_ISSUES", columnDefinition = "TEXT")
    private String hematologicIssues;
    
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;
}
