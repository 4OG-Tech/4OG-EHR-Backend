package com.health.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Represents the DoctorDateSchedule entity, mapping to the "doctor_date_schedule" table.
 * This entity tracks the detailed schedules of doctors for specific dates, including time slots and facilities.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "DOCTOR_DATE_SCHEDULE")
@EqualsAndHashCode(callSuper = true)
public class DoctorDateSchedule extends Auditable {

    /**
     * Composite primary key for DoctorDateSchedule.
     */
    @EmbeddedId
    private DoctorDateScheduleIdCK id;

    /**
     * The end time of the doctor's schedule for the specified date.
     */
    @Column(name = "THRU_TIME")
    private LocalDateTime thruTime;

    /**
     * The facility ID where the doctor will be present.
     */
    @Column(name = "FACILITY_ID", length = 20)
    private String facilityId;

    /**
     * Indicates whether web appointments are allowed for the schedule.
     * Typically 'Y' for yes and 'N' for no.
     */
    @Column(name = "ALLOW_WEB_APPOINTMENT", length = 1)
    private String allowWebAppointment;

    /**
     * Indicates if confirmation is required for the appointment.
     * Expected values: 'YES', 'NO', or similar.
     */
    @Column(name = "CONFIRMATION_REQUIRE", length = 3)
    private String confirmationRequire;

    /**
     * The default time slot duration for appointments, in minutes.
     */
    @Column(name = "DEFAULT_TIME_SLOT", precision = 20, scale = 0)
    private int defaultTimeSlot;

    /**
     * Reference to the DoctorDate entity associated with this schedule.
     * Uses PARTY_ID and DATE as composite foreign keys.
     */
    @ManyToOne
    @JoinColumns({
        @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false),
        @JoinColumn(name = "DATE", referencedColumnName = "DATE", insertable = false, updatable = false)
    })
    private DoctorDate doctorDate;
}