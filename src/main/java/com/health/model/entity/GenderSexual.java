package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "gender_sexual" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@Entity
@Table(name = "GENDER_SEXUAL")
public class GenderSexual {

    /** Primary key representing the code type ID */
    @Id
    @Column(name = "CODE_TYPE_ID", length = 18, nullable = false)
    private String codeTypeId;

    /** Concept code associated with the gender or sexual identity */
    @Column(name = "CONCEPT_CODE", length = 40, nullable = false)
    private String conceptCode;

    /** Display name for the gender or sexual identity */
    @Column(name = "DISPLAY_NAME", length = 26, nullable = false)
    private String displayName;
}
