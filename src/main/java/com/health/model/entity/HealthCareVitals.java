package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Entity class representing healthcare vitals.
 * This entity maps to the health_care_vitals table.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_VITALS")
public class HealthCareVitals extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_VITALS_ID", length = 20, nullable = false)
    private String id;

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VITALS_TYPE_ID", referencedColumnName = "HEALTH_CARE_VITALS_TYPE_ID")
    private HealthCareVitalsType vitalsType;

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID")
    private HealthCareVisit healthCareVisit;

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID")
    private Patient patient;

    @Column(name = "FROM_DATE")
    private LocalDateTime fromDate;

    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate;

    @Column(name = "VALUE1", length = 20)
    private String value1;

    @Column(name = "VALUE2", length = 20)
    private String value2;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;
}
