package com.health.model.entity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_GYNECOLOGY")
@EqualsAndHashCode(callSuper = true)
public class HealthCareGynecology extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_GYNECOLOGY_ID", nullable = false, length = 20)
    private String healthCareGynecologyId;

    @Column(name = "HEALTH_CARE_VISIT_ID", nullable = false, length = 20)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", nullable = false, length = 20)
    private String partyId;

    @Column(name = "DOCTOR_PARTY_ID", nullable = false, length = 20)
    private String doctorPartyId;

    @Column(name = "MENARCHE_AGE", nullable = false, length = 20)
    private String menarcheAge;

    @Column(name = "MENOPAUSE_AGE", nullable = false, length = 20)
    private String menopauseAge;

    @Column(name = "CYCLE_REGULARITY", nullable = false, length = 20)
    private String cycleRegularity;

    @Column(name = "CYCLE_DURATION", nullable = false, length = 20)
    private String cycleDuration;

    @Column(name = "DAYS_CYCLE", nullable = false, length = 20)
    private String daysCycle;

    @Column(name = "FLOW", nullable = false, length = 20)
    private String flow;

    @Column(name = "DYSMENORRHEA", nullable = false, length = 20)
    private String dysmenorrhea;

    @Column(name = "SEXUALLY_ACTIVE", nullable = false, length = 20)
    private String sexuallyActive;

    @Column(name = "CONTRACEPTIVE_METHOD", nullable = false, length = 500)
    private String contraceptiveMethod;

    @Column(name = "PRESENTING_COMPLAINT", nullable = false, length = 500)
    private String presentingComplaint;

    @Column(name = "NOTES", nullable = false, length = 500)
    private String notes;

    @Column(name = "GRAVIDA", nullable = false, length = 20)
    private String gravida;

    @Column(name = "PARA", nullable = false, length = 20)
    private String para;

    @Column(name = "ABORTION", nullable = false, length = 20)
    private String abortion;

    @Column(name = "LIVING_CHILDREN", nullable = false, length = 20)
    private String livingChildren;

    @Column(name = "DATE_PREGNANCY_CONFIRMED", nullable = false, length = 20)
    private String datePregnancyConfirmed;

    @Column(name = "GESTATIONAL_AGE", nullable = false, length = 20)
    private String gestationalAge;

    @Column(name = "ESTIMATED_DUE_DATE", nullable = false, length = 20)
    private String estimatedDueDate;

    @Column(name = "URINE_ANALYSIS", nullable = false, length = 20)
    private String urineAnalysis;

    @Column(name = "HEMOGLOBIN", nullable = false, length = 20)
    private String hemoglobin;

    @Column(name = "FETAL_HEART_RATE_PATTERN", nullable = false, length = 20)
    private String fetalHeartRatePattern;

    @Column(name = "FETAL_HEART_RATE", nullable = false, length = 20)
    private String fetalHeartRate;

    @Column(name = "FUNDAL_HEIGHT", nullable = false, length = 20)
    private String fundalHeight;

    @Column(name = "ULTRASOUND_FINDINGS", nullable = false, length = 500)
    private String ultrasoundFindings;

    @Column(name = "PREGNANCY_COMPLICATIONS", nullable = false, length = 500)
    private String pregnancyComplications;

    @Column(name = "HIGH_RISK_PREGNANCY", nullable = false, length = 20)
    private String highRiskPregnancy;
}
