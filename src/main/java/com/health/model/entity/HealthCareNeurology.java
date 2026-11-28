package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_NEUROLOGY")
public class HealthCareNeurology extends Auditable { // Neurology

    @Id
    @Column(name = "HEALTH_CARE_NEUROLOGY_ID", length = 20)
    private String healthCareNeurologyId;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", length = 20)
    private String partyId;

    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;

    @Column(name = "MUSCLE_STRENGTH", length = 20)
    private String muscleStrength;

    @Column(name = "SENSORY_CHECK", length = 20)
    private String sensoryCheck;
    
    @Column(name = "SENSORY_CHECK_DESC", length = 3000)
    private String basicSensoryCheckText;

    @Column(name = "DEEP_TENDON_REFLEXES", length = 20)
    private String deepTendonReflexes;

    @Column(name = "CRANIAL_NERVE_SCREENING", length = 20)
    private String cranialNerveScreening;

    @Column(name = "GAIT_BALANCE", length = 20)
    private String gaitBalance;

    @Column(name = "MENTAL_STATUS", length = 20)
    private String mentalStatus;

    @Column(name = "CONSCIOUSNESS_LEVEL", length = 20)
    private String consciousnessLevel;
}