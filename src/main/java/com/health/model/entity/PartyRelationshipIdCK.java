package com.health.model.entity;

import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Composite primary key class for PartyRelationship entity.
 */
@Embeddable
@Data // Generates getters, setters, toString, equals, and hashCode
@NoArgsConstructor // Default constructor
@AllArgsConstructor // Constructor with all fields
public class PartyRelationshipIdCK implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private String partyIdFrom;
    private String partyIdTo;
    private String roleTypeIdFrom;
    private String roleTypeIdTo;
    private Timestamp fromDate; 
    
}
