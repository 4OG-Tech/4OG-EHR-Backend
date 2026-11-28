package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/**
 * Entity class representing the HEALTH_CARE_FAMILY table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_FAMILY")
@Data // Generates getters, setters, equals, hashCode, and toString
public class HealthCareFamily extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "HEALTH_CARE_FAMILY_ID", length = 20, nullable = false)
    private String healthCareFamilyId; // Primary key
    
    @Column(name = "PARTY_ID", length = 20)
    private String patientPartyId;

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", insertable = false, updatable = false)
    private transient Patient patient; // Maps the PARTY_ID to the Patient entity
    
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private transient HealthCareVisit healthCareVisit; // Maps the HEALTH_CARE_VISIT_ID to the HealthCareVisit entity


    @Column(name = "RELATIONSHIP", length = 20)
    private String relationship; // Relationship type

    @Column(name = "ICD10_CM_ID", length = 20)
    private String icd10CmId; // ICD10-CM identifier

    @Column(name = "SNOMED_CT", length = 30)
    private String snomedCt; // SNOMED CT identifier

    @Column(name = "MAPPING_CODE", length = 30)
    private String mappingCode; // Mapping code

    @Column(name = "DESCRIPTION", length = 3000)
    private String description; // Detailed description

    @Column(name = "DUMMY_DESC", length = 255)
    private String dummyDesc; // Dummy description field

    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription; // Short description field
    
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;
}
