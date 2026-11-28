package com.health.model.entity;


import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * Entity class representing the APPOINTMENT_QUEUE table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "APPOINTMENT_QUEUE")
@EqualsAndHashCode(callSuper = true)
@Data // Generates getters, setters, equals, hashCode, and toString methods
public class AppointmentQueue extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "APPOINTMENT_QUEUE_ID", length = 20, nullable = false)
    private String appointmentQueueId; // Primary Key

    @Column(name = "CALENDAR_ID", length = 20, nullable = false)
    private String calendarId; // Calendar reference ID

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20, nullable = false)
    private String healthCareVisitId; // Foreign Key to Health Care Visit

    @Column(name = "PARENT_PARTY_ID", length = 10)
    private String parentPartyId; // Parent party reference

    @Column(name = "PARTY_ID_FROM", length = 10)
    private String partyIdFrom; // Party ID initiating the appointment

    @Column(name = "PARTY_ID_TO", length = 255)
    private String partyIdTo; // Party ID receiving the appointment

    @Column(name = "TOKEN_NUMBER", length = 10)
    private String tokenNumber; // Token number for queueing

    @Column(name = "PATIENT_NAME", length = 300)
    private String patientName; // Name of the patient

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPOINTMENT_TIME")
    private Date appointmentTime; // Scheduled appointment time

    @Column(name = "WAIT_TIME", length = 50)
    private String waitTime; // Estimated wait time

    @Column(name = "APPOINTMENT_STATUS", length = 50)
    private String appointmentStatus; // Status of the appointment

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "STATUS_DATE")
    private Date statusDate; // Date when the status was last updated

    @Column(name = "PRIORITY_LEVEL", length = 50)
    private String priorityLevel; // Priority level of the appointment

}
