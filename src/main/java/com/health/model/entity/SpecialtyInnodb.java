package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the SPECIALTY_INNODB table.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "SPECIALTY_INNODB")
@EqualsAndHashCode(callSuper = true)
public class SpecialtyInnodb extends Auditable {

    @EmbeddedId
    private SpecialtyInnodbIdCK id; // Composite key reference

    @Column(name = "SPECIALTY_NAME", length = 255)
    private String specialtyName; // Name of the specialty

    @Column(name = "DESCRIPTION", length = 255)
    private String description; // Description of the specialty

}
