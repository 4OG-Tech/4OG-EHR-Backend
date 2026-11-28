package com.health.model.entity;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the CustomForm entity which maps to the "custom_form" table in the database.
 * This entity stores information about customizable forms, including metadata and associated data.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "CUSTOM_FORM") // Maps this class to the database table "custom_form"
@EqualsAndHashCode(callSuper = true)
public class CustomForm extends Auditable {

    /**
     * Primary key for the custom_form table.
     * Represents the unique identifier for a form.
     */
    @Id
    @Column(name = "FORM_ID", nullable = false, length = 20)
    private String formId;

    /**
     * Foreign key referring to the associated party ID.
     * Establishes a relationship with the "Party" entity.
     */
    @Column(name = "PARTY_ID", length = 20)
    private String partyId;

    /**
     * The starting date from which this form is valid.
     * Stored as a LocalDateTime object.
     */
    @Column(name = "FROM_DATE")
    private LocalDateTime fromDate;

    /**
     * The end date until which this form is valid.
     * Stored as a LocalDateTime object.
     */
    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate;

    /**
     * Title of the form.
     * Provides a human-readable name for the form.
     */
    @Column(name = "FORM_TITLE", length = 255)
    private String formTitle;

    /**
     * The code representation of the form.
     * Stored as a large text field to accommodate complex structures.
     */
    @Lob
    @Column(name = "FORM_CODE", columnDefinition = "TEXT")
    private String formCode;

    /**
     * The actual data of the form.
     * Stored as a large text field to hold structured content.
     */
    @Lob
    @Column(name = "FORM_DATA", columnDefinition = "TEXT")
    private String formData;
}