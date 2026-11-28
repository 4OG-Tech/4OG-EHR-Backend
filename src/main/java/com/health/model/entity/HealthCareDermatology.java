package com.health.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_DERMATOLOGY")
@Data
@EqualsAndHashCode(callSuper = true)
public class HealthCareDermatology extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Id
    @Column(name = "HEALTH_CARE_DERMATOLOGY_ID", length = 20, nullable = false)
    private String healthCareDermatologyId;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20, nullable = false)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @Column(name = "DOCTOR_PARTY_ID", length = 20, nullable = false)
    private String doctorPartyId;

    @Column(name = "SKIN_COLOUR", length = 30, nullable = false)
    private String skinColour;

    @Column(name = "SKIN_TYPE", length = 30, nullable = false)
    private String skinType;

    @Column(name = "SKIN_FINDINGS_TYPE", length = 30, nullable = false)
    private String skinFindingsType;

    @Column(name = "SKIN_FINDINGS_COLOUR", length = 30, nullable = false)
    private String skinFindingsColour;

    @Column(name = "SKIN_FINDINGS_SHAPE", length = 30, nullable = false)
    private String skinFindingsShape;

    @Column(name = "SKIN_FINDINGS_TEXTURE", length = 30, nullable = false)
    private String skinFindingsTexture;

    @Column(name = "SKIN_DESCRIPTION", length = 500, nullable = false)
    private String skinDescription;

    @Column(name = "HAIR_SCALP_CONDITION", length = 30, nullable = false)
    private String hairScalpCondition;

    @Column(name = "HAIR_TYPE", length = 20, nullable = false)
    private String hairType;

    @Column(name = "HAIR_DENSITY", length = 20, nullable = false)
    private String hairDensity;

    @Column(name = "HAIR_BREAKAGE", length = 20, nullable = false)
    private String hairBreakage;

    @Column(name = "PATTERN_OF_HAIR_LOSS", length = 30, nullable = false)
    private String patternOfHairLoss;

    @Column(name = "HAIR_CONDITIONS", length = 500, nullable = false)
    private String hairConditions;

    @Column(name = "HAIR_DESCRIPTION", length = 500, nullable = false)
    private String hairDescription;

    @Column(name = "NAIL_SHAPE", length = 30, nullable = false)
    private String nailShape;

    @Column(name = "NAIL_COLOUR", length = 30, nullable = false)
    private String nailColour;

    @Column(name = "NAIL_TEXTURE", length = 30, nullable = false)
    private String nailTexture;

    @Column(name = "NAIL_INVOLVEMENT", length = 30, nullable = false)
    private String nailInvolvement;

    @Column(name = "NAIL_SURFACE_CHANGES", length = 30, nullable = false)
    private String nailSurfaceChanges;

    @Column(name = "NAIL_DESCRIPTION", length = 500, nullable = false)
    private String nailDescription;
}
