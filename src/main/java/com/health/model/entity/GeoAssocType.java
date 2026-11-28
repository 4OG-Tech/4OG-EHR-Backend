package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the GeoAssocType entity, which maps to the "GEO_ASSOC_TYPE" table in the database.
 * This entity stores information about geographic association types.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "GEO_ASSOC_TYPE") // Maps this class to the "GEO_ASSOC_TYPE" table in the database
@EqualsAndHashCode(callSuper = true)
public class GeoAssocType extends Auditable {

    /**
     * The unique ID of the geographic association type.
     * This is the primary key for the geo association type table.
     */
    @Id
    @Column(name = "GEO_ASSOC_TYPE_ID", length = 20, nullable = false)
    private String geoAssocTypeId;

    /**
     * A description of the geo association type.
     */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

}
