package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "race_assoc" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@Entity
@Table(name = "RACE_ASSOC")
public class RaceAssoc {

    @EmbeddedId
    private RaceAssocIdCK id;
    
    @Column(name = "HIERARCHICAL_CODE", nullable = false, length = 25)
    private String hierarchicalCode;
    
    @Column(name = "RE_TYPE_ID", length = 20)
    private String reTypeId;
}
