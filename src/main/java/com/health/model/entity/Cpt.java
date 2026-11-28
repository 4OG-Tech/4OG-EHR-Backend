package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "cpt" table in the database.
 * Maps each column to a corresponding field in the class.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "CPT")
@Data
public class Cpt extends Auditable{

    /** CPT ID */
    @Id
    @Column(name = "CPT_ID", length = 20, nullable = false)
    private String cptId;

    /** Short Description */
    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription;

    /** Long Description */
    @Column(name = "LONG_DESCRIPTION", columnDefinition = "LONGTEXT")
    private String longDescription;

}

