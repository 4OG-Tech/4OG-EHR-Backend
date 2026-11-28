package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;


/**
 * Represents the RXNSAT entity, which maps to the "rxnsat" table in the database.
 * This entity stores details about concept assertions and their associated metadata.
 */

@Data
@Entity
@Table(name = "RXNSAT") // Maps this class to the "rxnsat" table
public class Rxnsat {

	  @EmbeddedId
	    private RxnsatIdCK id;
	
    /**
     * RXCUI is the unique identifier for a concept in the RxNorm database.
     */
    @Column(name = "RXCUI", length = 8, insertable = false, updatable = false)
    private String rxcui;

    /**
     * LUI is a unique identifier for the concept in the LUI system.
     */
    @Column(name = "LUI", length = 8)
    private String lui;

    /**
     * SUI represents the semantic type identifier for the concept.
     */
    @Column(name = "SUI", length = 8)
    private String sui;

    /**
     * RXAUI is the unique identifier for a concept in the RxNorm database.
     */
    @Column(name = "RXAUI", length = 9)
    private String rxaui;

    /**
     * STYPE represents the type of the concept assertion.
     */
    @Column(name = "STYPE", length = 50)
    private String stype;

    /**
     * CODE represents a specific code for the concept.
     */
    @Column(name = "CODE", length = 50)
    private String code;

    /**
     * ATUI is the identifier for the assertion type of the concept.
     */
    @Column(name = "ATUI", length = 11)
    private String atui;

    /**
     * SATUI is the identifier for the semantic assertion type.
     */
    @Column(name = "SATUI", length = 50)
    private String satui;

    /**
     * ATN contains the assertion name for the concept.
     * Stored as a large text field to handle long descriptions.
     */
    @Column(name = "ATN", nullable = false, length = 1000,  insertable = false, updatable = false)
    private String atn;

    /**
     * SAB represents the source abbreviation for the concept.
     */
    @Column(name = "SAB", nullable = false, length = 20, insertable = false, updatable = false)
    private String sab;

    /**
     * ATV contains additional text or value for the concept.
     * Stored as a large text field to handle long values.
     */
    @Column(name = "ATV", length = 4000)
    private String atv;

    /**
     * SUPPRESS indicates if the concept assertion is suppressed.
     */
    @Column(name = "SUPPRESS", length = 1)
    private String suppress;

    /**
     * CVF is a value field associated with the concept.
     */
    @Column(name = "CVF", length = 50)
    private String cvf;
}

