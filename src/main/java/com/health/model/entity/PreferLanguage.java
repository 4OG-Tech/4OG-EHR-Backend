package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "prefer_language" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@Entity
@Table(name = "PREFER_LANGUAGE")
public class PreferLanguage {

    /** Language code */
    @Id
    @Column(name = "LANG_CODE", length = 16)
    private String langCode;

    /** Abbreviation */
    @Column(name = "ABBREVIATION", length = 6)
    private String abbreviation;

    /** Language name */
    @Column(name = "LANGUAGES", length = 100, nullable = false)
    private String languages;

    /** French name */
    @Column(name = "FRENCH_NAME", length = 100)
    private String frenchName;

    /** German name */
    @Column(name = "GERMAN_NAME", length = 100)
    private String germanName;
}
