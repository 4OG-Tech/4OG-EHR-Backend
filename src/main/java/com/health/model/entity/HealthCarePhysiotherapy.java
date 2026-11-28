package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Entity class representing the HEALTH_CARE_PHYSIOTHERAPY table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_PHYSIOTHERAPY")
@Data // Generates getters, setters, equals, hashCode, and toString methods
public class HealthCarePhysiotherapy extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_PHYSIOTHERAPY_ID", length = 20, nullable = false)
    private String healthCarePhysiotherapyId; // Primary key

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20, nullable = false)
    private String healthCareVisitId; // Foreign key referencing health_care_visit

    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId; // Foreign key referencing patient

    @Column(name = "DOCTOR_PARTY_ID", length = 20, nullable = false)
    private String doctorPartyId; // Doctor's party ID

    // Presenting Complaint
    @Column(name = "PRIMARY_CONCERNS", length = 500, nullable = false)
    private String primaryConcerns;

    @Column(name = "DURATION_VALUE")
    private Integer durationValue;

    @Column(name = "DURATION_UNIT", length = 10)
    private String durationUnit;

    @Column(name = "AFFECTED_AREA", length = 200)
    private String affectedArea;

    // Pain Assessment
    @Column(name = "PRESENCE_OF_PAIN", length = 1)
    private String presenceOfPain; // Y/N

    @Column(name = "PAIN_INTENSITY", length = 10)
    private String painIntensity; // Mild/Moderate/Severe

    @Column(name = "PAIN_CHARACTER", length = 500)
    private String painCharacter;

    @Column(name = "TRIGGERS_MODIFIERS", length = 500)
    private String triggersModifiers;

    // Functional Limitations
    @Column(name = "ACTIVITIES_AFFECTED", length = 500)
    private String activitiesAffected;

    @Column(name = "IMPACT_ON_DAILY_LIFE", length = 10)
    private String impactOnDailyLife; // Mild/Moderate/Severe

    // Physical Assessment
    @Column(name = "RANGE_OF_MOTION", length = 10)
    private String rangeOfMotion; // Normal/Limited

    @Column(name = "MUSCLE_STRENGTH", length = 10)
    private String muscleStrength; // Normal/Weak/Very Weak

    @Column(name = "POSTURE_GAIT", length = 20)
    private String postureGait; // Normal/Slouched/Antalgic/Asymmetry

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private HealthCareVisit healthCareVisit;
}