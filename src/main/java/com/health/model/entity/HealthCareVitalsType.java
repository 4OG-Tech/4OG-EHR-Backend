package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity class representing health care vitals types.
 * This entity maps to the HEALTH_CARE_VITALS_TYPE table.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_VITALS_TYPE")
public class HealthCareVitalsType extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_VITALS_TYPE_ID", length = 20, nullable = false)
    private String healthCareVitalsTypeId;

    @Column(name = "DESCRIPTION1", length = 255)
    private String description1;

    @Column(name = "DESCRIPTION2", length = 255)
    private String description2;
}
