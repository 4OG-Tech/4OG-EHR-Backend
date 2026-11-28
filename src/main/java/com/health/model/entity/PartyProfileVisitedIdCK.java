package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

/**
 * Composite primary key class for PartyProfileVisited entity.
 */
@Embeddable
@Data // Generates getters, setters, toString, equals, and hashCode
@NoArgsConstructor // Default constructor
@AllArgsConstructor // Constructor with all fields
public class PartyProfileVisitedIdCK implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "VISITED_PARTY_ID", length = 20, nullable = false)
    private String visitedPartyId; // Primary key - Foreign key reference to PARTY table

    @Column(name = "VISITED_BY_PARTY_ID", length = 20, nullable = false)
    private String visitedByPartyId; // Primary key - Foreign key reference to PARTY table
}
