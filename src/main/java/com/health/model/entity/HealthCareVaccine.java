package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity class representing the "health_care_vaccine" table in the database.
 * Maps each column to a corresponding field in the class.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_VACCINE")
@Data
public class HealthCareVaccine extends Auditable {

    /** Unique identifier for the vaccine record */
    @Id
    @Column(name = "HEALTH_CARE_VACCINE_ID", length = 20, nullable = false)
    private String healthCareVaccineId;

    /** Foreign key to health care visit */
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    /** Foreign key to patient party */
    @Column(name = "PARTY_ID", length = 20)
    private String partyId;

    /** Foreign key to doctor party */
    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;

    /** CVX code of the vaccine */
    @Column(name = "CVX_CODE", length = 20)
    private String cvxCode;

    /** Date of vaccine administration */
    @Column(name = "VACCINE_DATE")
    private LocalDateTime vaccineDate;

    /** Name of the vaccine */
    @Column(name = "VACCINE_NAME", length = 3000)
    private String vaccineName;

    /** Description of the vaccine */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    /** Status of the vaccine administration */
    @Column(name = "STATUS", length = 20)
    private String status;

    /** Reminder date for the next dose */
    @Column(name = "REMINDER_DATE")
    private LocalDateTime reminderDate;

    /** Expiry date of the vaccine */
    @Column(name = "EXPIRY_DATE")
    private LocalDate expiryDate;

    /** Through date indicating validity */
    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate;

    /** Dosage of the vaccine */
    @Column(name = "DOSAGE", length = 50)
    private String dosage;

    /** Route of administration */
    @Column(name = "ADMINISTRATION_ROUTE", length = 30)
    private String administrationRoute;

    /** Manufacturing date of the vaccine */
    @Column(name = "MANUFACTURING_DATE")
    private LocalDate manufacturingDate;

    /** Batch number of the vaccine */
    @Column(name = "BATCH_NO", length = 50)
    private String batchNo;

    /** Additional notes */
    @Column(name = "NOTES", length = 3000)
    private String notes;

    /** Relationship to health care visit */
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private HealthCareVisit healthCareVisit;

    /** Relationship to patient */
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patient;
    
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;
}

