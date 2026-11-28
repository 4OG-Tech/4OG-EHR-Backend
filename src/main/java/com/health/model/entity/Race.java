package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity class representing the "race" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@Entity
@Table(name = "RACE")
public class Race {

    /** Concept code */
    @Id
    @Column(name = "CONCEPT_CODE", length = 10, nullable = false)
    private String conceptCode;

    /** Race type ID */
    @Column(name = "RE_TYPE_ID", length = 20)
    private String reTypeId;

    /** Hierarchical code */
    @Column(name = "HIERARCHICAL_CODE", length = 25)
    private String hierarchicalCode;

    /** Concept name */
    @Column(name = "CONCEPT_NAME", length = 60)
    private String conceptName;

    /** Preferred concept name */
    @Column(name = "PREFER_CONCEPT_NAME", length = 60)
    private String preferConceptName;

    /** Concept status */
    @Column(name = "SDO_CONCEPT_STATUS", length = 11)
    private String sdoConceptStatus;

    /** Creation date */
    @Column(name = "SDO_CREATE_DATE")
    private LocalDateTime sdoCreateDate;

    /** Code system ODI */
    @Column(name = "CODE_SYSTEM_ODI", length = 60)
    private String codeSystemOdi;
}
