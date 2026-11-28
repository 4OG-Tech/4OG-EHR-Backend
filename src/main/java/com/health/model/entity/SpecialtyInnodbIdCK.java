package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

/**
 * Composite primary key class for SpecialtyInnodb entity.
 */
@Embeddable
@Data // Generates getters, setters, toString, equals, and hashCode
@NoArgsConstructor // Default constructor
@AllArgsConstructor // Constructor with all fields
public class SpecialtyInnodbIdCK implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "SPECIALTY_ID", length = 20, nullable = false)
    private String specialtyId; // Primary key - Unique identifier for specialty

    @Column(name = "SPECIALTY_TYPE_ID", length = 20, nullable = false)
    private String specialtyTypeId; // Primary key - Type of specialty
}
