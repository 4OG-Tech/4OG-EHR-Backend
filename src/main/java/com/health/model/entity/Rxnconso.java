package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;



/**
 * Represents the RXNCONSO entity, which maps to the "rxnconso" table in the database.
 * This entity stores details about concept names, codes, and other associated metadata.
 */
@Data
@Entity
@Table(name = "RXNCONSO") // Maps this class to the "rxnconso" table
public class Rxnconso {

    /**
     * Primary key for the "rxnconso" table.
     * Represents the unique identifier for a concept in the RxNorm database.
     */
    @Id
    @Column(name = "RXCUI", nullable = false, length = 8)
    private String rxcui;

    /**
     * Language code for the concept.
     * Defaults to 'ENG' if not specified.
     */
    @Column(name = "LAT", nullable = false, length = 3)
    private String lat;

    /**
     * Status of the concept.
     * Represents the type of the concept.
     */
    @Column(name = "TS", length = 1)
    private String ts;

    /**
     * Unique identifier for the concept in the LUI system.
     * May be null if not applicable.
     */
    @Column(name = "LUI", length = 8)
    private String lui;

    /**
     * Status type of the concept.
     */
    @Column(name = "STT", length = 3)
    private String stt;

    /**
     * Semantic type identifier for the concept.
     */
    @Column(name = "SUI", length = 8)
    private String sui;

    /**
     * Indicates if the concept is preferred in its respective system.
     */
    @Column(name = "ISPREF", length = 1)
    private String ispref;

    /**
     * RXAUI identifier for the concept.
     */
    @Column(name = "RXAUI", nullable = false, length = 8)
    private String rxaui;

    /**
     * Source assertion UI for the concept.
     */
    @Column(name = "SAUI", length = 50)
    private String saui;

    /**
     * Semantic type concept UI for the concept.
     */
    @Column(name = "SCUI", length = 50)
    private String scui;

    /**
     * Source drug UI for the concept.
     */
    @Column(name = "SDUI", length = 50)
    private String sdui;

    /**
     * Source abbreviation for the concept.
     */
    @Column(name = "SAB", nullable = false, length = 20)
    private String sab;

    /**
     * Term type of the concept.
     */
    @Column(name = "TTY", nullable = false, length = 20)
    private String tty;

    /**
     * Code representing the concept.
     */
    @Column(name = "CODE", nullable = false, length = 50)
    private String code;

    /**
     * String description of the concept.
     * Can store large amounts of text for concept description.
     */
    @Column(name = "STR", nullable = false, length = 3000)
    private String str;

    /**
     * Serial number of the concept.
     */
    @Column(name = "SRL", length = 10)
    private String srl;

    /**
     * Suppression flag for the concept.
     */
    @Column(name = "SUPPRESS", length = 1)
    private String suppress;

    /**
     * CVF value for the concept.
     */
    @Column(name = "CVF", length = 50)
    private String cvf;
}

