package com.health.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;

/**
 * Represents the Cvx entity which maps to the "cvx" table in the database.
 * This entity stores information about vaccine codes, descriptions, and statuses.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "CVX") // Maps this class to the database table "cvx"
@EqualsAndHashCode(callSuper = true)
public class Cvx extends Auditable {

    /**
     * Primary key for the cvx table.
     * Represents the unique CVX code for a vaccine.
     */
    @Id
    @Column(name = "CVX_CODE", nullable = false, length = 20)
    private String cvxCode;

    /**
     * Short description of the vaccine.
     */
    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription;

    /**
     * Full name of the vaccine.
     */
    @Column(name = "FULL_VACCINE_NAME", length = 255)
    private String fullVaccineName;

    /**
     * Additional notes related to the vaccine.
     * Stored as a long text field.
     */
    @Lob
    @Column(name = "NOTES", columnDefinition = "LONGTEXT")
    private String notes;

    /**
     * Status of the vaccine.
     */
    @Column(name = "STATUS", length = 255)
    private String status;

    /**
     * Internal identifier for the vaccine record.
     */
    @Column(name = "INTERNAL_ID", length = 255)
    private String internalId;

    /**
     * Indicates whether the record represents a non-vaccine.
     */
    @Column(name = "NON_VACCINE", length = 255)
    private String nonVaccine;

    /**
     * Last updated timestamp as a string representation.
     */
    @Column(name = "LAST_UPDATED", length = 255)
    private String lastUpdated;
}