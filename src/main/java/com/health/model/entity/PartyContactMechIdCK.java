package com.health.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Composite key class for PartyContactMech entity.
 * Represents the combination of PARTY_ID, CONTACT_MECH_ID, and FROM_DATE.
 */
@SuppressWarnings("serial")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class PartyContactMechIdCK implements Serializable {

    /**
     * Identifier for the Party entity.
     */
    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    /**
     * Identifier for the ContactMech entity.
     */
    @Column(name = "CONTACT_MECH_ID", length = 20, nullable = false)
    private String contactMechId;

    /**
     * Start date for the contact mechanism association.
     */
    @Column(name = "FROM_DATE", nullable = false)
    private Timestamp fromDate;
}

