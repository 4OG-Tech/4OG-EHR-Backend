package com.health.model.entity;

import lombok.*;
import java.io.Serializable;
import jakarta.persistence.*;

/**
 * Composite key class for HospitalItemCode entity.
 * Represents the unique association of an item code within a hospital.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Embeddable
public class HospitalItemCodeIdCK implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Identifier for the item code.
     */
    @Column(name = "ITEM_CODE", length = 20, nullable = false)
    private String itemCode;

    /**
     * Identifier for the hospital party.
     */
    @Column(name = "HOSPITAL_PARTY_ID", length = 20, nullable = false)
    private String hospitalPartyId;
}
