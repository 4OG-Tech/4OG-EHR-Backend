package com.health.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_ORTHOPEDICS")
@Data
@EqualsAndHashCode(callSuper = true)
public class HealthCareOrthopedics extends Auditable implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
    @Column(name = "HEALTH_CARE_ORTHOPEDICS_ID", length = 20, nullable = false)
    private String healthCareOrthopedicsId;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20, nullable = false)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @Column(name = "DOCTOR_PARTY_ID", length = 20, nullable = false)
    private String doctorPartyId;

    @Column(name = "LOCATION", length = 100, nullable = false)
    private String location;

    @Column(name = "SEVERITY", length = 10, nullable = false)
    private String severity;

    @Column(name = "PAIN_CHARACTER", length = 300, nullable = false)
    private String painCharacter;

    @Column(name = "AGGRAVATING_FACTORS", length = 300, nullable = false)
    private String aggravatingFactors;

    @Column(name = "STRENGTH", length = 10, nullable = false)
    private String strength;

    @Column(name = "RANGE_OF_MOTION", length = 10, nullable = false)
    private String rangeOfMotion;

    @Column(name = "GAIT", length = 20, nullable = false)
    private String gait;
}
