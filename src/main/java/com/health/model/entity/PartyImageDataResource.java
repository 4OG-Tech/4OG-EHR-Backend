package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the PartyImageDataResource entity which maps to the "PARTY_IMAGE_DATA_RESOURCE" table in the database.
 * This entity stores details about image data resources linked to parties, including metadata such as file size and timestamps.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_IMAGE_DATA_RESOURCE") // Maps this class to the database table "PARTY_IMAGE_DATA_RESOURCE"
@EqualsAndHashCode(callSuper = true)
public class PartyImageDataResource extends Auditable {

	 /**
     * Composite key consisting of partyId and dataResourceId.
     */
    @EmbeddedId
    private PartyImageDataResourceIdCK id;

    /**
     * The type of the image or data resource.
     * Provides additional categorization for the resource (e.g., profile image, document, etc.).
     */
    @Column(name = "TYPE", length = 20)
    private String type;

    /**
     * The size of the data resource file.
     * Stores the size of the image or file in bytes.
     */
    @Column(name = "FILE_SIZE")
    private Long fileSize;

    /**
     * Many-to-one relationship with the Party entity.
     * Maps the "PARTY_ID" in this table to the "PARTY_ID" in the Party table.
     * This relationship is non-insertable and non-updatable from this side.
     */
    @ManyToOne
    @JoinColumn(
        name = "PARTY_ID",
        referencedColumnName = "PARTY_ID",
        insertable = false,
        updatable = false
    )
    private Party party;
}
