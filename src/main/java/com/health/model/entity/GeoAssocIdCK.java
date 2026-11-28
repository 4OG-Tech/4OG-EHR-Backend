package com.health.model.entity;

import lombok.*;
import java.io.Serializable;
import jakarta.persistence.*;

/**
 * Composite key class for GeoAssoc entity.
 * Represents the unique association between two geographical locations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Embeddable
public class GeoAssocIdCK implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Identifier for the primary geographical location.
     */
    @Column(name = "GEO_ID", length = 20, nullable = false)
    private String geoId;

    /**
     * Identifier for the associated geographical location.
     */
    @Column(name = "GEO_ID_TO", length = 20, nullable = false)
    private String geoIdTo;
}
