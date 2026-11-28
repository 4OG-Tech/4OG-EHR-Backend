package com.health.model.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Represents the composite primary key for the DoctorDateSchedule entity.
 */
@SuppressWarnings("serial")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class DoctorDateScheduleIdCK implements Serializable {

    /**
     * The ID of the doctor, linked to the Party entity.
     */
    @Column(name = "PARTY_ID", nullable = false, length = 20)
    private String partyId;

    /**
     * The specific date associated with the schedule.
     */
    @Column(name = "DATE", nullable = false)
    private LocalDate date;

    /**
     * The start time of the doctor's schedule for the specified date.
     */
    @Column(name = "FROM_TIME", nullable = false)
    private LocalDateTime fromTime;
}