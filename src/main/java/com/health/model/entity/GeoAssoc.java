package com.health.model.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the GeoAssoc entity which maps to the "GEO_ASSOC" table in the database.
 * This entity stores associations between geographical locations, including the type of association.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "GEO_ASSOC") // Maps this class to the database table "GEO_ASSOC"
@EqualsAndHashCode(callSuper = true)
public class GeoAssoc extends Auditable {

	/**
     * Composite primary key consisting of geoId and geoIdTo.
     */
    @EmbeddedId
    private GeoAssocIdCK id;


    /**
     * Many-to-one relationship with the Geo entity (main geo location).
     * Maps the "GEO_ID" in this table to the "GEO_ID" in the Geo table.
     * This relationship is non-insertable and non-updatable from this side.
     */
    @ManyToOne
    @JoinColumn(
        name = "GEO_ID",
        referencedColumnName = "GEO_ID",
        insertable = false,
        updatable = false
    )
    private Geo geo;

    /**
     * Many-to-one relationship with the Geo entity (associated geo location).
     * Maps the "GEO_ID_TO" in this table to the "GEO_ID" in the Geo table.
     * This relationship is non-insertable and non-updatable from this side.
     */
    @ManyToOne
    @JoinColumn(
        name = "GEO_ID_TO",
        referencedColumnName = "GEO_ID",
        insertable = false,
        updatable = false
    )
    private Geo geoTo;

    /**
     * Many-to-one relationship with the GeoAssocType entity.
     * Maps the "GEO_ASSOC_TYPE_ID" in this table to the "GEO_ASSOC_TYPE_ID" in the GeoAssocType table.
     * This relationship is non-insertable and non-updatable from this side.
     */
    @ManyToOne
    @JoinColumn(
        name = "GEO_ASSOC_TYPE_ID",
        referencedColumnName = "GEO_ASSOC_TYPE_ID",
        insertable = false,
        updatable = false
    )
    private GeoAssocType geoAssocType;
}
