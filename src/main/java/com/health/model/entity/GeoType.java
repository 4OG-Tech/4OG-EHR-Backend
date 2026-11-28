package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the GeoType entity, which maps to the "GEO_TYPE" table in the database.
 * This entity stores information about geographic types and their relationships.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "GEO_TYPE") // Maps this class to the "GEO_TYPE" table in the database
@EqualsAndHashCode(callSuper = true)
public class GeoType extends Auditable {

    /**
     * The unique ID of the geographic type.
     * This is the primary key for the geo type table.
     */
    @Id
    @Column(name = "GEO_TYPE_ID", length = 20,nullable = false)
    private String geoTypeId;

    /**
     * The parent geographic type ID, if any.
     * This represents a hierarchical relationship where a geo type can have a parent geo type.
     */
    @ManyToOne
    @JoinColumn(name = "PARENT_TYPE_ID", referencedColumnName = "GEO_TYPE_ID", insertable = false, updatable = false)
    private GeoType parentGeoType;

    /**
     * Indicates whether this geo type has an associated table.
     */
    @Column(name = "HAS_TABLE", length = 1)
    private String hasTable;

    /**
     * A description of the geo type.
     */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

}
