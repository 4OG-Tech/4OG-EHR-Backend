package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing a healthcare patient intake request.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_PATIENT_INTAKE_REQUEST")
public class HealthCarePatientIntakeRequest extends Auditable {

    /**
     * Unique identifier for the healthcare patient intake request.
     */
    @Id
    @Column(name = "HEALTH_CARE_PATIENT_INTAKE_REQUEST_ID", length = 20, nullable = false)
    private String healthCarePatientIntakeRequestId;

    /**
     * Associated healthcare visit.
     */
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID")
    private HealthCareVisit healthCareVisit;

    /**
     * Party ID who initiated the request.
     */
    @Column(name = "PARTY_ID_FROM", length = 20)
    private String partyIdFrom;

    /**
     * Party ID of the doctor handling the request.
     */
    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;

    /**
     * Party ID of the patient.
     */
    @ManyToOne
    @JoinColumn(name = "PATIENT_PARTY_ID", referencedColumnName = "PARTY_ID")
    private Patient patient;

    /**
     * Email associated with the intake request.
     */
    @Column(name = "EMAIL_ID", length = 50)
    private String emailId;

    /**
     * Description of the intake request.
     */
    @Column(name = "DESCRIPTION", length = 3500)
    private String description;
}