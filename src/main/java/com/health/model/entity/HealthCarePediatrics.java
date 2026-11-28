package com.health.model.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_PEDIATRICS")
@EqualsAndHashCode(callSuper = true)
public class HealthCarePediatrics extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_PEDIATRICS_ID", nullable = false, length = 20)
    private String healthCarePediatricsId;

    @Column(name = "HEALTH_CARE_VISIT_ID", nullable = false, length = 20)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", nullable = false, length = 20)
    private String partyId;

    @Column(name = "DOCTOR_PARTY_ID", nullable = false, length = 20)
    private String doctorPartyId;

    @Column(name = "SKIN", nullable = false, length = 20)
    private String skin;

    @Column(name = "HEART_SOUNDS", nullable = false, length = 20)
    private String heartSounds;

    @Column(name = "BREATH_SOUNDS", nullable = false, length = 20)
    private String breathSounds;

    @Column(name = "ABDOMEN", nullable = false, length = 20)
    private String abdomen;

    @Column(name = "COMPLICATIONS", nullable = false, length = 500)
    private String complications;

    @Column(name = "CHRONIC_CONDITIONS", nullable = false, length = 500)
    private String chronicConditions;

    @Column(name = "NUTRITION_CONCERNS", nullable = false, length = 500)
    private String nutritionConcerns;

    @Column(name = "INFECTIONS", nullable = false, length = 500)
    private String infections;
}
