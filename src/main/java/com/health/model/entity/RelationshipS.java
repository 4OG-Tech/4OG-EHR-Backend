package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Represents the Relationship entity which maps to the "relationship_s" table in the database.
 * This entity stores details about relationships between various entities, including attributes like 
 * source, destination, and relationship type.
 */
@Data
@Entity
@Table(name = "RELATIONSHIP_S") // Maps this class to the "relationship_s" table in the database
public class RelationshipS {

    /**
     * Primary key for the "relationship_s" table.
     * Represents the unique identifier for a relationship.
     */
    @Id
    @Column(name = "id", length = 18, nullable = false)
    private String id;

    /**
     * The effective time for the relationship.
     * Stored as a string with a fixed length of 8 characters.
     */
    @Column(name = "effectivetime", length = 8, nullable = false)
    private String effectiveTime;

    /**
     * The active status of the relationship.
     * Stored as a single character indicating whether the relationship is active or not.
     */
    @Column(name = "active", length = 1, nullable = false)
    private String active;

    /**
     * The module ID related to this relationship.
     * Represents a specific module associated with the relationship.
     */
    @Column(name = "moduleid", length = 18, nullable = false)
    private String moduleId;

    /**
     * The source ID of the relationship.
     * Represents the source entity of the relationship.
     */
    @Column(name = "sourceid", length = 18, nullable = false)
    private String sourceId;

    /**
     * The destination ID of the relationship.
     * Represents the destination entity of the relationship.
     */
    @Column(name = "destinationid", length = 18, nullable = false)
    private String destinationId;

    /**
     * The relationship group to which this relationship belongs.
     * Stored as a string identifier.
     */
    @Column(name = "relationshipgroup", length = 18, nullable = false)
    private String relationshipGroup;

    /**
     * The type ID of the relationship.
     * Represents the specific type of relationship.
     */
    @Column(name = "typeid", length = 18, nullable = false)
    private String typeId;

    /**
     * The characteristic type ID related to the relationship.
     * Represents the characteristic type that this relationship describes.
     */
    @Column(name = "characteristictypeid", length = 18, nullable = false)
    private String characteristicTypeId;

    /**
     * The modifier ID associated with the relationship.
     * Represents the entity that modifies this relationship.
     */
    @Column(name = "modifierid", length = 18, nullable = false)
    private String modifierId;

}

