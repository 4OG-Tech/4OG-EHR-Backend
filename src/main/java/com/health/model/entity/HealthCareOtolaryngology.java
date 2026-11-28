package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_OTOLARYNGOLOGY")
public class HealthCareOtolaryngology extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_OTOLARYNGOLOGY_ID", length = 20)
    private String healthCareOtolaryngologyId;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", length = 20)
    private String partyId;

    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;

    @Column(name = "EAR_COLOUR", length = 20)
    private String earColour;

    @Column(name = "EAR_PERFORATION", length = 20)
    private String earPerforation;

    @Column(name = "EAR_DISCHARGE", length = 20)
    private String earDischarge;

    @Column(name = "EAR_TENDERNESS", length = 20)
    private String earTenderness;

    @Column(name = "EAR_FINDINGS", length = 300)
    private String earFindings;

    @Column(name = "NASAL_SEPTUM", length = 20)
    private String nasalSeptum;

    @Column(name = "NASAL_TURBINATES_HYPERTROPHY", length = 20)
    private String nasalTurbinatesHypertrophy;

    @Column(name = "NASAL_DISCHARGE", length = 20)
    private String nasalDischarge;

    @Column(name = "NASAL_EPISTAXIS", length = 20)
    private String nasalEpistaxis;

    @Column(name = "NASAL_FINDINGS", length = 300)
    private String nasalFindings;

    @Column(name = "THROAT_TONSILS_SIZE", length = 20)
    private String throatTonsilsSize;

    @Column(name = "THROAT_SWALLOWING_DIFFICULTY", length = 20)
    private String throatSwallowingDifficulty;

    @Column(name = "THROAT_ULCERS", length = 20)
    private String throatUlcer;

    @Column(name = "THROAT_PHARYNAX_APPEARANCE", length = 20)
    private String throatPharynaxAppearance;

    @Column(name = "THROAL_FINDING", length = 300)
    private String throalFinding;
}