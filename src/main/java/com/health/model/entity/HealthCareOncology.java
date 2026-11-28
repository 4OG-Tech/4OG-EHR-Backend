package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

/**
 * Entity class representing oncology-related health care records.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_ONCOLOGY")
public class HealthCareOncology extends Auditable implements Serializable {
	
	private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "HEALTH_CARE_ONCOLOGY_ID", length = 20, nullable = false)
    private String healthCareOncologyId;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;

    @Column(name = "CANCER_TYPE", length = 20)
    private String cancerType;

    @Column(name = "CANCER_SITE_ORGAN", length = 300)
    private String cancerSiteOrgan;

    @Column(name = "HISTOLOGICAL_TYPE", length = 300)
    private String histologicalType;

    @Column(name = "GRADE", length = 20)
    private String grade;

    @Column(name = "TNM_TUMOR", length = 20)
    private String tnmTumor;

    @Column(name = "TNM_NODE", length = 20)
    private String tnmNode;

    @Column(name = "TNM_METASTASIS", length = 10)
    private String tnmMetastasis;

    @Column(name = "OVERALL_STAGE", length = 10)
    private String overallStage;

    @Column(name = "PERFORMANCE_STATUS", length = 50)
    private String performanceStatus;

    @Column(name = "PAIN_SEVERITY", length = 20)
    private String painSeverity;

    @Column(name = "PAIN_SITE", length = 100)
    private String painSite;

    @Column(name = "PAIN_NATURE", length = 100)
    private String painNature;

    @Column(name = "PAIN_DURATION", length = 20)
    private String painDuration;

    @Column(name = "THERAPIES_RECEIVED", length = 1000)
    private String therapiesReceived;

    @Column(name = "TREATMENT_DATE_START", length = 100)
    private String treatmentDateStart;

    @Column(name = "TREATMENT_DATE_END", length = 100)
    private String treatmentDateEnd;

    @Column(name = "TREATMENT_RESPONSE", length = 20)
    private String treatmentResponse;

    @Column(name = "TOXICITIES_SIDE_EFFECTS", length = 3000)
    private String toxicitiesSideEffects;

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private transient Patient patient;

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private transient HealthCareVisit healthCareVisit;
}
