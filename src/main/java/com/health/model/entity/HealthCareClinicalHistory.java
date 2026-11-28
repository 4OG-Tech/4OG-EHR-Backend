package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entity class representing the health_care_clinical_history table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_CLINICAL_HISTORY")
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class HealthCareClinicalHistory extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_CLINICAL_HISTORY_ID", length = 20, nullable = false)
    private String healthCareClinicalHistoryId; // Primary key

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId; // Health care visit ID

    @Column(name = "PARTY_ID", length = 20)
    private String partyId; // Patient's party ID

    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId; // Doctor's party ID

    @Column(name = "HISTORY_OF_PRESENT_ILLNESS", length = 3000)
    private String historyOfPresentIllness; // Description of the present illness history

    @Column(name = "PAST_CLINICAL_HISTORY", length = 3000)
    private String pastClinicalHistory; // Details of past clinical history

    @Column(name = "SURGICAL_HISTORY", length = 3000)
    private String surgicalHistory; // Information about past surgeries

    @Column(name = "MEDICATION_HISTORY", length = 3000)
    private String medicationHistory; // Medication history details
    
    @Column(name = "PROBLEM_HISTORY", length = 3000)
    private String problemHistory; // Description of the present illness history

    @Column(name = "HOSPITALIZATION", length = 3000)
    private String hospitalization; // Details of past clinical history

    @Column(name = "USER_TYPE", length = 1)
    private String userType; // Type of user (e.g., doctor, nurse, admin)

    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName; // Full name of the user
    
    @Column(name = "UPDATED_TIMESTAMP")
    private LocalDateTime updatedTimestamp; // Last updated timestamp
}
