package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the health_care_diagnosis_assign table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_DIAGNOSIS_ASSIGN")
@Data // Lombok annotation to automatically generate getters, setters, equals, hashCode, and toString
public class HealthCareDiagnosisAssign extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_DIAGNOSIS_ASSIGN_ID", length = 20, nullable = false)
    private String healthCareDiagnosisAssignId; // Primary key

    @Column(name = "ICD10_CM_ID", length = 20)
    private String icd10CmId; // ICD-10-CM code

    @Column(name = "SNOMED_CT", length = 30)
    private String snomedCt; // SNOMED CT code

    @Column(name = "MAPPING_CODE", length = 30)
    private String mappingCode; // Mapping code for the diagnosis

    @ManyToOne
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID")
    private Party doctor;


    @Column(name = "DESCRIPTION", length = 3000)
    private String description; // Full description of the diagnosis

    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription; // Short description of the diagnosis

    @Column(name = "DUMMY_DESC", length = 255)
    private String dummyDesc; // Dummy description (if any)

    @Column(name = "STATUS", length = 10)
    private String status; // Status of the diagnosis assignment
}
