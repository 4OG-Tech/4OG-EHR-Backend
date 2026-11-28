package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Represents the ExtendedMapRefSet entity which maps to the "extendedmaprefset_s" table in the database.
 * This entity stores extended mapping reference set data.
 */
@Data
@Entity
@Table(name = "EXTENDEDMAPREFSET_S") // Maps this class to the database table "extendedmaprefset_s"
public class ExtendedMapRefSet {

    /**
     * Primary key for the extendedmaprefset_s table.
     * Represents the unique identifier for each mapping record.
     */
    @Id
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    /**
     * Effective time of the mapping reference set.
     */
    @Column(name = "effectivetime", nullable = false, length = 8)
    private String effectiveTime;

    /**
     * Indicates whether the mapping record is active.
     */
    @Column(name = "active", nullable = false, length = 1)
    private String active;

    /**
     * Foreign key referencing the module associated with this mapping.
     */
    @Column(name = "moduleid", nullable = false, length = 18)
    private String moduleId;

    /**
     * Foreign key referencing the reference set to which this mapping belongs.
     */
    @Column(name = "refsetid", nullable = false, length = 18)
    private String refSetId;

    /**
     * Foreign key referencing the component being mapped.
     */
    @Column(name = "referencedcomponentid", nullable = false, length = 18)
    private String referencedComponentId;

    /**
     * Mapping group identifier.
     */
    @Column(name = "mapGroup", nullable = false)
    private Short mapGroup;

    /**
     * Mapping priority within the group.
     */
    @Column(name = "mapPriority", nullable = false)
    private Short mapPriority;

    /**
     * Rule defining when this mapping applies.
     */
    @Column(name = "mapRule", columnDefinition = "TEXT")
    private String mapRule;

    /**
     * Additional mapping advice.
     */
    @Column(name = "mapAdvice", columnDefinition = "TEXT")
    private String mapAdvice;

    /**
     * Target component of the mapping.
     */
    @Column(name = "mapTarget", length = 18)
    private String mapTarget;

    /**
     * Foreign key referencing the correlation ID for the mapping.
     */
    @Column(name = "correlationId", nullable = false, length = 18)
    private String correlationId;

    /**
     * Foreign key referencing the mapping category ID.
     */
    @Column(name = "mapCategoryId", length = 18)
    private String mapCategoryId;
}