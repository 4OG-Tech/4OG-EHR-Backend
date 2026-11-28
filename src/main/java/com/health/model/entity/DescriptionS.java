package com.health.model.entity;

import lombok.Data;
import jakarta.persistence.*;

/**
 * Represents the Description entity which maps to the "description_s" table in the database.
 * This entity stores descriptions of various medical concepts with language and significance details.
 */
@Data
@Entity
@Table(name = "DESCRIPTION_S") // Maps this class to the database table "description_s"
public class DescriptionS {

    /**
     * Primary key for the description_s table.
     * Represents the unique identifier for each description record.
     */
    @Id
    @Column(name = "id", nullable = false, length = 18)
    private String id;

    /**
     * Effective time of the description record.
     */
    @Column(name = "effectivetime", nullable = false, length = 8)
    private String effectiveTime;

    /**
     * Indicates whether the description record is active.
     */
    @Column(name = "active", nullable = false, length = 1)
    private String active;

    /**
     * Foreign key referencing the module associated with this description.
     */
    @Column(name = "moduleid", nullable = false, length = 18)
    private String moduleId;

    /**
     * Foreign key referencing the concept to which this description belongs.
     */
    @Column(name = "conceptid", nullable = false, length = 18)
    private String conceptId;

    /**
     * Language code of the description (e.g., "en" for English).
     */
    @Column(name = "languagecode", nullable = false, length = 2)
    private String languageCode;

    /**
     * Foreign key referencing the type of description.
     */
    @Column(name = "typeid", nullable = false, length = 18)
    private String typeId;

    /**
     * Text of the description.
     */
    @Column(name = "term", nullable = false, length = 255)
    private String term;

    /**
     * Foreign key referencing the case significance of the description.
     */
    @Column(name = "casesignificanceid", nullable = false, length = 18)
    private String caseSignificanceId;
}