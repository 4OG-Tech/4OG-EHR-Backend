package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;


/**
 * Entity class representing the PARTY_CUSTOM_SPECIALTY table.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_CUSTOM_SPECIALTY")
@EqualsAndHashCode(callSuper = true)
public class PartyCustomSpecialty extends Auditable{

    @EmbeddedId
    private PartyCustomSpecialtyIdCK id; // Composite key reference

    @Column(name = "SPECIALTY_TYPE_ID", length = 20, nullable = false)
    private String specialtyTypeId;

    @Column(name = "SPECIALTY_NAME", length = 255)
    private String specialtyName;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    // Define relationships if necessary

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party party; // Reference to Party entity

    @ManyToOne
    @JoinColumn(name = "SPECIALTY_ID", referencedColumnName = "SPECIALTY_ID", insertable = false, updatable = false)
    private Specialty specialty;
}
