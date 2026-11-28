package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_UROLOGY")
@Data
public class HealthCareUrology extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_UROLOGY_ID", length = 20, nullable = false)
    private String healthCareUrologyId;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20, nullable = false)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @Column(name = "DOCTOR_PARTY_ID", length = 20, nullable = false)
    private String doctorPartyId;

    @Column(name = "PRESENTING_COMPLAINT", length = 500, nullable = false)
    private String presentingComplaint;

    @Column(name = "PAIN_LOCATION", length = 30, nullable = false)
    private String painLocation;

    @Column(name = "PAIN_SEVERITY", length = 20, nullable = false)
    private String painSeverity;

    @Column(name = "PAIN_CHARACTER", length = 500, nullable = false)
    private String painCharacter;

    @Column(name = "AGGRAVATING_FACTORS", length = 500, nullable = false)
    private String aggravatingFactors;

    @Column(name = "VOIDING_PATTERN", length = 50, nullable = false)
    private String voidingPattern;

    @Column(name = "NOCTURIA", length = 5, nullable = false)
    private String nocturia;

    @Column(name = "URINE_COLOUR", length = 20, nullable = false)
    private String urineColour;

    @Column(name = "URINE_ODOUR", length = 20, nullable = false)
    private String urineOdour;

    @Column(name = "URINE_SEDIMENT", length = 10, nullable = false)
    private String urineSediment;

    @Column(name = "URINE_BLOOD", length = 10, nullable = false)
    private String urineBlood;

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private HealthCareVisit healthCareVisit;
}