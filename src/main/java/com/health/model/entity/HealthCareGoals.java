package com.health.model.entity;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the HealthCareGoals entity, mapping to the "health_care_goals" table.
 * This entity tracks healthcare goals assigned during a patient's visit.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_GOALS")
@EqualsAndHashCode(callSuper = true)
public class HealthCareGoals extends Auditable {

    /**
     * Unique identifier for the healthcare goal.
     */
    @Id
    @Column(name = "HEALTH_CARE_GOAL_ID", nullable = false, length = 20)
    private String healthCareGoalId;

    /**
     * Identifier of the healthcare visit related to this goal.
     */
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    /**
     * The ID of the patient associated with this goal.
     */
    @Column(name = "PARTY_ID", length = 20)
    private String partyId;

    /**
     * The date from which the goal is active.
     */
    @Column(name = "FROM_DATE")
    private LocalDateTime fromDate;

    /**
     * The date until which the goal is active.
     */
    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate;

    /**
     * The healthcare goals assigned.
     */
    @Column(name = "GOALS")
    private String goals;

    /**
     * The type of user who created the goal (e.g., Doctor, Nurse, Patient).
     */
    @Column(name = "USER_TYPE", length = 1)
    private String userType;

    /**
     * The full name of the user who created the goal.
     */
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;

    /**
     * The status of the goal (e.g., ACTIVE, INACTIVE).
     */
    @Column(name = "STATUS", length = 20)
    private String status;

    /**
     * Timestamp of the last update.
     */
    @Column(name = "UPDATED_TIMESTAMP")
    private LocalDateTime updatedTimestamp;
}