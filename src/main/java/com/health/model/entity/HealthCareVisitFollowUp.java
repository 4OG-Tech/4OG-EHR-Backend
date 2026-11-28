package com.health.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents the HealthCareVisitFollowUp entity, mapping to the "health_care_visit_follow_up" table.
 * Tracks follow-up appointments related to healthcare visits.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_VISIT_FOLLOW_UP")
@EqualsAndHashCode(callSuper = true)
public class HealthCareVisitFollowUp extends Auditable {

    /**
     * Unique identifier for the follow-up record.
     */
    @Id
    @Column(name = "FOLLOW_UP_ID", nullable = false, length = 20)
    private String followUpId;

    /**
     * Identifier for the associated party (e.g., patient or doctor).
     */
    @Column(name = "PARTY_ID", length = 20)
    private String partyId;

    /**
     * Identifier for the calendar entry associated with the follow-up.
     */
    @Column(name = "CALENDAR_ID", length = 20)
    private String calendarId;

    /**
     * Identifier for the related healthcare visit.
     */
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    /**
     * Date and time of the follow-up appointment.
     */
    @Column(name = "FOLLOW_UP_DATE")
    private LocalDateTime followUpDate;
}