package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * Entity class representing Gastroenterology-related healthcare information.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_GASTROENTEROLOGY")
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class HealthCareGastroenterology extends Auditable implements Serializable {

	private static final long serialVersionUID = 1L;
	
    @Id
    @Column(name = "HEALTH_CARE_GASTROENTEROLOGY_ID", length = 20, nullable = false)
    private String healthCareGastroenterologyId; 

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20, nullable = false)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @Column(name = "DOCTOR_PARTY_ID", length = 20, nullable = false)
    private String doctorPartyId; 

    // Clinical Data
    @Column(name = "PRIMARY_CONCERNS", length = 500)
    private String primaryConcerns;

    @Column(name = "CONCERN_DURATION_VALUE")
    private Integer concernDurationValue;

    @Column(name = "CONCERN_DURATION_UNIT", length = 10)
    private String concernDurationUnit;

    @Column(name = "PROGRESSION", length = 15)
    private String progression;

    @Column(name = "PRESENCE_OF_PAIN", length = 1)
    private String presenceOfPain;

    @Column(name = "AFFECTED_LOCATION", length = 200)
    private String affectedLocation;

    @Column(name = "PAIN_QUALITY", length = 100)
    private String painQuality;

    @Column(name = "SEVERITY", length = 10)
    private String severity;

    @Column(name = "ONSET", length = 10)
    private String onset;

    @Column(name = "PATTERN", length = 15)
    private String pattern;

    // Stool-related
    @Column(name = "STOOL_FREQUENCY_PER_DAY")
    private Integer stoolFrequencyPerDay;

    @Column(name = "STOOL_CONSISTENCY", length = 50)
    private String stoolConsistency;

    @Column(name = "STOOL_COLOUR", length = 10)
    private String stoolColour;

    @Column(name = "BLOOD_IN_STOOL", length = 10)
    private String bloodInStool;

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private transient Patient patient;

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private transient HealthCareVisit healthCareVisit;
}