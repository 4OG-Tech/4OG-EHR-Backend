package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * Represents the HealthCareInpatient entity, which maps to the "health_care_inpatient" table.
 * This entity stores details about inpatients, including admission and discharge information,
 * room allocation, and patient-provider relationships.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_INPATIENT")
@EqualsAndHashCode(callSuper = true)
public class HealthCareInpatient extends Auditable {

    /**
     * Primary key for the health_care_inpatient table.
     * Represents the unique identifier for each inpatient record.
     */
    @Id
    @Column(name = "HEALTH_CARE_INPATIENT_ID", nullable = false, length = 20)
    private String healthCareInpatientId;

    /**
     * Many-to-one relationship with the HealthCareVisit entity.
     * Maps the healthCareVisitId to the HEALTH_CARE_VISIT_ID column in the HealthCareVisit table.
     * The relationship is non-insertable and non-updatable from this side.
     */
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private HealthCareVisit healthCareVisit;

    /**
     * Many-to-one relationship with the Patient entity.
     * Maps the partyId to the PARTY_ID column in the Patient table.
     * The relationship is non-insertable and non-updatable from this side.
     */
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patient;

    /**
     * Many-to-one relationship with the Party entity (representing the healthcare provider).
     * Maps the partyIdTo to the PARTY_ID column in the Party table.
     * The relationship is non-insertable and non-updatable from this side.
     */
    @ManyToOne
    @JoinColumn(name = "PARTY_ID_TO", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party provider;

    /**
     * Admission date of the inpatient.
     * Represents the date and time when the patient was admitted.
     */
    @Column(name = "ADDMISSION_DATE")
    private LocalDateTime admissionDate;

    /**
     * Discharge date of the inpatient.
     * Represents the date and time when the patient was discharged.
     */
    @Column(name = "DISCHARGE_DATE")
    private LocalDateTime dischargeDate;

    /**
     * Type of admission (e.g., emergency, elective, etc.).
     */
    @Column(name = "ADMISSION_TYPE", length = 20)
    private String admissionType;

    /**
     * Room number assigned to the inpatient.
     */
    @Column(name = "ROOM_NO", length = 20)
    private String roomNo;

    /**
     * Discharge summary containing details about the inpatient's treatment and condition.
     * Stored as a text field with a maximum length of 5120 characters.
     */
    @Column(name = "DISCHARGE_SUMMARY", length = 5120)
    private String dischargeSummary;
}