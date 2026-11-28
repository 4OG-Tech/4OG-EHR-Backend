package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the PARTY_SPECIALTY table.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_SPECIALTY")
@EqualsAndHashCode(callSuper = true)
public class PartySpecialty extends Auditable{

    @EmbeddedId
    private PartySpecialtyIdCK id; // Composite key reference

    // Define relationships with Party and Specialty if needed

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party party; // Reference to Party entity

    @ManyToOne
    @JoinColumn(name = "SPECIALTY_ID", referencedColumnName = "SPECIALTY_ID", insertable = false, updatable = false)
    private Specialty specialty; // Reference to Specialty entity
}
