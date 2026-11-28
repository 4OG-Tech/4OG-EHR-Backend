package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;

/**
 * Entity class representing the health_care_diagnosis table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_DIAGNOSIS")
@Data // Lombok annotation to automatically generate getters, setters, equals, hashCode, and toString
public class HealthCareDiagnosis extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_DIAGNOSIS_ID", length = 20, nullable = false)
    private String healthCareDiagnosisId; // Primary key

    @Column(name = "ICD10_CM_ID", length = 20)
    private String icd10CmId; // ICD-10-CM code

    @Column(name = "SNOMED_CT", length = 30)
    private String snomedCt; // SNOMED CT code

    @Column(name = "MAPPING_CODE", length = 30)
    private String mappingCode; // Mapping code for the diagnosis

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID")
    private Patient patient;


    @Column(name = "DESCRIPTION", length = 3000)
    private String description; // Full description of the diagnosis

    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription; // Short description of the diagnosis

    @Column(name = "PENDING", length = 10)
    private String pending; // Pending status for the diagnosis

    @Column(name = "DUMMY_DESC", length = 255)
    private String dummyDesc; // Dummy description (if any)

    @Column(name = "STATUS", length = 10)
    private String status; // Status of the diagnosis

    @Column(name = "FROM_DATE")
    private Timestamp fromDate; // Start date for the diagnosis validity

    @Column(name = "THRU_DATE")
    private Timestamp thruDate; // End date for the diagnosis validity

    @Column(name = "UPDATED_TIMESTAMP")
    private Timestamp updatedTimestamp; // Timestamp for the last update

    @Column(name = "USER_TYPE", length = 1)
    private String userType; // Type of user who created the record (e.g., 'A' for Admin, 'U' for User)

    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullname; // Full name of the user who created/updated the record

    @Column(name = "HEALTH_CARE_DRUG_ID", length = 10)
    private String healthCareDrugId; // Associated health care drug ID, if any

}
