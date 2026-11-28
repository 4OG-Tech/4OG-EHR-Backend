package com.health.model.entity;

import java.util.Date;
import jakarta.persistence.*;
import lombok.Data;

/**
 * Entity class representing an inpatient admission.
 */
@Data
@Entity
@Table(name = "INPATIENT_ADMISSION")
public class InpatientAdmission {

    /**
     * Unique identifier for the admission.
     */
    @Id
    @Column(name = "ADMISSION_ID", length = 10, nullable = false)
    private String admissionId;

    /**
     * Invoice ID associated with the admission.
     */
    @Column(name = "INVOICE_ID", length = 20)
    private String invoiceId;

    /**
     * Patient associated with the admission.
     */
    @ManyToOne
    @JoinColumn(name = "PARTY_ID")
    private Patient patient;

    /**
     * Admission date and time.
     */
    @Column(name = "ADMISSION_DATE", nullable = false)
    private Date admissionDate;

    /**
     * Discharge date and time.
     */
    @Column(name = "DISCHARGE_DATE")
    private Date dischargeDate;

    /**
     * Type of admission (e.g., URGENT, EMERGENCY, ELECTIVE, etc.).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "ADMISSION_TYPE")
    private AdmissionType admissionType;

    /**
     * Bed assigned to the patient during the admission.
     */
    @ManyToOne
    @JoinColumn(name = "BED_ID")
    private HospitalBed hospitalBed;

    /**
     * Discharge summary of the patient.
     */
    @Column(name = "DISCHARGE_SUMMARY", columnDefinition = "TEXT")
    private String dischargeSummary;

    /**
     * Status of the admission (e.g., ADMITTED, DISCHARGED, etc.).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS")
    private AdmissionStatus status;

    /**
     * Timestamp when the admission entry was last updated.
     */
    @Column(name = "UPDATED_TIMESTAMP", nullable = true)
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedTimestamp;

    /**
     * Timestamp when the admission entry was created.
     */
    @Column(name = "CREATED_TIMESTAMP", nullable = true, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdTimestamp;

    /**
     * Enum representing the admission type.
     */
    public enum AdmissionType {
        URGENT, EMERGENCY, ELECTIVE, NEW_BORN, TRAUMA_CENTER, MEDICAL_LEGAL_CASE
    }

    /**
     * Enum representing the admission status.
     */
    public enum AdmissionStatus {
        ADMITTED, BILL_GENERATED, BILL_PAID, DISCHARGED
    }
}

