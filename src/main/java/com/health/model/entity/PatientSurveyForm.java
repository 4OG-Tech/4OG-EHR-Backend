package com.health.model.entity;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class representing the Patient Survey Form.
 * Captures feedback and satisfaction metrics from patients.
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "PATIENT_SURVEY_FORM")
public class PatientSurveyForm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SURVEY_ID", nullable = false, updatable = false)
    private Long surveyId;

    @ManyToOne
    @JoinColumns({
        @JoinColumn(name = "PARTY_ID_FROM", referencedColumnName = "PARTY_ID_FROM"),
        @JoinColumn(name = "PARTY_ID_TO", referencedColumnName = "PARTY_ID_TO")
    })
    private PartyRelationship partyRelationship;

    @Column(name = "OVERALL_EXPERIENCE", length = 255)
    private String overallExperience;

    @Column(name = "QUALITY_OF_CARE", length = 255)
    private String qualityOfCare;

    @Column(name = "PROVIDER_COMMUNICATION", length = 255)
    private String providerCommunication;

    @Column(name = "PORTAL_COMMUNICATION", length = 255)
    private String portalCommunication;

    @Column(name = "WAIT_TIME_SATISFACTION", length = 255)
    private String waitTimeSatisfaction;

    @Column(name = "APPOINTMENT_SCHEDULING", length = 255)
    private String appointmentScheduling;

    @Column(name = "IMPROVEMENT_SUGGESTIONS", columnDefinition = "TEXT")
    private String improvementSuggestions;
    
    @Column(name = "CREATED_TIME", nullable = false, updatable = false)
    private LocalDateTime createdTime;

    @Column(name = "UPDATED_TIME")
    private LocalDateTime updatedTime;
}