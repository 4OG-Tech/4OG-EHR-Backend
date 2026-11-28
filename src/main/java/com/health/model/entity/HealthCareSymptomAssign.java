package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "health_care_symptom_assign" table in the database.
 * Maps each column to a corresponding field in the class.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_SYMPTOM_ASSIGN")
@Data
public class HealthCareSymptomAssign extends Auditable {

    /** Health Care Symptom Assign ID */
    @Id
    @Column(name = "HEALTH_CARE_SYMPTOM_ASSIGN_ID", length = 20, nullable = false)
    private String healthCareSymptomAssignId;

    /** ICD10 CM ID */
    @Column(name = "ICD10_CM_ID", length = 20)
    private String icd10CmId;

    /** Short Description */
    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription;

    /** Description */
    @Column(name = "DESCRIPTION", length = 3000)
    private String description;

    /** Relationship to doctor (Party entity) */
    @ManyToOne
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID")
    private Party doctor;
}

