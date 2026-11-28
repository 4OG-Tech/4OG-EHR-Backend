package com.health.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;

/**
 * Represents the HealthCareGoalsAssign entity which maps to the "health_care_goals_assign" table in the database.
 * This entity stores healthcare goals assigned to doctors.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_GOALS_ASSIGN") // Maps this class to the database table "health_care_goals_assign"
@EqualsAndHashCode(callSuper = true)
public class HealthCareGoalsAssign extends Auditable {

    /**
     * Primary key for the health_care_goals_assign table.
     * Represents the unique identifier for an assigned healthcare goal.
     */
    @Id
    @Column(name = "HEALTH_CARE_GOAL_ASSIGN_ID", nullable = false, length = 20)
    private String healthCareGoalAssignId;

    /**
     * Foreign key referencing the doctor (party) assigned to this goal.
     */
    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;

    /**
     * Description of the assigned healthcare goals.
     */
    @Column(name = "GOALS")
    private String goals;
}