package com.health.model.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Composite key class for PartyImageDataResource entity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Embeddable
public class PartyImageDataResourceIdCK implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Identifier for the party.
     */
    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    /**
     * Identifier for the data resource.
     */
    @Column(name = "DATA_RESOURCE_ID", length = 20, nullable = false)
    private String dataResourceId;
}
