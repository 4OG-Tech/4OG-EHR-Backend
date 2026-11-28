package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

/**
 * Composite primary key class for PartyCustomSpecialty entity.
 */
@Embeddable
@Data // Generates getters, setters, toString, equals, and hashCode
@NoArgsConstructor // Default constructor
@AllArgsConstructor // Constructor with all fields
public class PartyCustomSpecialtyIdCK implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId; // Primary key - Foreign key reference to party

    @Column(name = "SPECIALTY_ID", length = 20, nullable = false)
    private String specialtyId; // Primary key - Specialty identifier
}
