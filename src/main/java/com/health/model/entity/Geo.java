package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the Geo entity which maps to the "GEO" table in the database.
 * This entity stores geographical information, including geo type, name, code, and other metadata.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "GEO") // Maps this class to the database table "GEO"
@EqualsAndHashCode(callSuper = true)
public class Geo extends Auditable {

    /**
     * Primary key for the "GEO" table.
     * Represents the unique identifier for a geographic entry.
     */
    @Id
    @Column(name = "GEO_ID", nullable = false, length = 20)
    private String geoId;

    /**
     * The name of the geographic location.
     * Stores the common name associated with this geographical entry.
     */
    @Column(name = "GEO_NAME", length = 100)
    private String geoName;

    /**
     * A unique code representing the geographic location.
     * Used for easier identification and referencing.
     */
    @Column(name = "GEO_CODE", length = 60)
    private String geoCode;

    /**
     * A secondary code representing the geographic location.
     * Provides an alternative code for referencing.
     */
    @Column(name = "GEO_SEC_CODE", length = 60)
    private String geoSecCode;

    /**
     * Abbreviation for the geographic location.
     * A short form of the geographical name (e.g., NY for New York).
     */
    @Column(name = "ABBREVIATION", length = 60)
    private String abbreviation;

    /**
     * Well-known text (WKT) representation of the geographic location.
     * Used for storing geographic data in a textual format.
     */
    @Lob
    @Column(name = "WELL_KNOWN_TEXT", columnDefinition = "LONGTEXT")
    private String wellKnownText;

    /**
     * Many-to-one relationship with the GeoType entity.
     * Maps the "GEO_TYPE_ID" in this table to the "GEO_TYPE_ID" in the GeoType table.
     * This relationship is non-insertable and non-updatable from this side.
     */
    @ManyToOne
    @JoinColumn(
        name = "GEO_TYPE_ID",
        referencedColumnName = "GEO_TYPE_ID",
        insertable = false,
        updatable = false
    )
    private GeoType geoType;
}
