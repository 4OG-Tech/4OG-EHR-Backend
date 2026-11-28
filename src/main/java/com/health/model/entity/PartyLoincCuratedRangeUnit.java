package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/**
 * Entity class representing the PARTY_LOINC_CURATED_RANGE_UNIT table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "PARTY_LOINC_CURATED_RANGE_UNIT")
@Data // Lombok annotation to generate getters, setters, equals, hashCode, and toString
public class PartyLoincCuratedRangeUnit extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    @EmbeddedId
    private PartyLoincCuratedRangeUnitIdCK id; // Composite primary key

    @Column(name = "CURATED_RANGE", length = 255)
    private String curatedRange; // Curated range value

    @Column(name = "UNIT", length = 255)
    private String unit; // Measurement unit
    
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private transient Party party;

}
