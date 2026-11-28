package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity representing pulmonology-related healthcare data.
 * This entity stores detailed information about a patient's respiratory conditions,
 * symptoms, and diagnostic findings recorded during healthcare visits.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_PULMONOLOGY")
@Data
@EqualsAndHashCode(callSuper = true)
public class HealthCarePulmonology extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_PULMONOLOGY_ID", length = 20, nullable = false)
    private String healthCarePulmonologyId;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;

    @Column(name = "MAIN_CONCERNS", length = 1000)
    private String mainConcerns;

    @Column(name = "CONCERN_DURATION", length = 50)
    private String concernDuration;

    @Column(name = "ONSET", length = 20)
    private String onset;

    @Column(name = "PROGRESSION", length = 20)
    private String progression;

    @Column(name = "COUGH_TYPE", length = 20)
    private String coughType;

    @Column(name = "COUGH_FREQUENCY", length = 20)
    private String coughFrequency;

    @Column(name = "SPUTUM", length = 20)
    private String sputum;

    @Column(name = "DYSPNEA_SEVERITY", length = 20)
    private String dyspneaSeverity;

    @Column(name = "DYSPNEA_TYPE", length = 20)
    private String dyspneaType;

    @Column(name = "WHEEZING", length = 20)
    private String wheezing;

    @Column(name = "HEMOPTYSIS", length = 20)
    private String hemoptysis;

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private HealthCareVisit healthCareVisit;
}
