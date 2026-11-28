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
 * Represents the UomType entity, which maps to the "UOM_TYPE" table in the database.
 * This entity stores information about types of units of measurement and their hierarchical relationships.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "UOM_TYPE") // Maps this class to the "UOM_TYPE" table in the database
@EqualsAndHashCode(callSuper = true)
public class UomType extends Auditable {

    /**
     * The unique ID of the unit of measurement type.
     * This is the primary key for the UOM_TYPE table.
     */
    @Id
    @Column(name = "UOM_TYPE_ID", length = 20, nullable = false)
    private String uomTypeId;

    /**
     * The parent type ID, if any, establishing a hierarchical relationship between UOM types.
     */
    @ManyToOne
    @JoinColumn(name = "PARENT_TYPE_ID", referencedColumnName = "UOM_TYPE_ID", insertable = false, updatable = false)
    private UomType parentType;

    /**
     * Indicates whether this unit of measurement type has an associated table.
     */
    @Column(name = "HAS_TABLE", length = 1)
    private String hasTable;

    /**
     * A description of the unit of measurement type.
     */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

}
