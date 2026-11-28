package com.health.model.entity;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the HealthCareResults entity which maps to the "health_care_results" table in the database.
 * This entity stores details about healthcare test results, including test codes, descriptions, results, and related metadata.
 * It extends the Auditable class to inherit common auditing fields like created and updated timestamps.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_RESULTS") // Maps this class to the database table "health_care_results"
@EqualsAndHashCode(callSuper = true)
public class HealthCareResults extends Auditable {

    /**
     * Primary key for the health_care_results table.
     * Represents the unique identifier for a healthcare test result.
     */
    @Id
    @Column(name = "HEALTH_CARE_RESULT_ID", nullable = false)
    private String healthCareResultId;

    // Relationships (if applicable)
    /**
     * Many-to-one relationship with the HealthCareLaboratory entity.
     * Maps the "HEALTH_CARE_LABORATORY_ID" in this table to the "HEALTH_CARE_LABORATORY_ID" in the HealthCareLaboratory table.
     * This relationship is non-insertable and non-updatable from this side.
     */

    @ManyToOne
    @JoinColumn(
        name = "HEALTH_CARE_LABORATORY_ID",
        referencedColumnName = "HEALTH_CARE_LABORATORY_ID", insertable = false, updatable = false
    )
    private HealthCareLaboratory healthCareLaboratory;
    
    @Column(name = "HEALTH_CARE_LABORATORY_ID", insertable = true, updatable = true)
    private String healthCareLaboratoryId;

    /**
     * Foreign key referring to the associated healthcare visit ID.
     * Links the result to a specific healthcare visit.
     */
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 10)
    private String healthCareVisitId;

    /**
     * Foreign key referring to the associated party ID.
     * Links the result to a specific patient or party.
     */
    @Column(name = "PARTY_ID", length = 10)
    private String partyId;

    /**
     * LOINC (Logical Observation Identifiers Names and Codes) number for the result.
     * Used for standardized identification of laboratory and clinical observations.
     */
    @Column(name = "RESULT_LOINC_NUM", length = 20)
    private String resultLoincNum;

    /**
     * Code for the test associated with the result.
     * Represents a standardized or custom code for the test.
     */
    @Column(name = "TEST_CODE", length = 20)
    private String testCode;

    /**
     * Short description of the test result.
     * Provides a brief summary of the result.
     */
    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription;

    /**
     * Price of the test result.
     * Represents the cost associated with the test.
     */
    @Column(name = "PRICE", length = 10)
    private String price;

    /**
     * Detailed description of the test result.
     * Provides comprehensive information about the result.
     */
    @Column(name = "DESCRIPTION", length = 3000)
    private String description;

    /**
     * Result of the test.
     * Represents the outcome or value of the test.
     */
    @Column(name = "RESULT", length = 255)
    private String result;

    /**
     * Identifier for the test code.
     * Represents a unique code associated with the test.
     */
    @Column(name = "TEST_CODE_ID", length = 10)
    private String testCodeId;

    /**
     * Indicates whether the result is abnormal.
     * Uses a single character to represent abnormality (e.g., 'Y' for yes, 'N' for no).
     */
    @Column(name = "ABNORMAL", length = 1)
    private String abnormal;

    /**
     * Unit of measurement for the result.
     * Represents the unit in which the result is measured (e.g., mg/dL, mmol/L).
     */
    @Column(name = "RESULT_UNIT", length = 20)
    private String resultUnit;

    /**
     * Reference range for the test result.
     * Provides the normal range for the result.
     */
    @Column(name = "REFERENCE_RANGE", length = 255)
    private String referenceRange;

    /**
     * Order of the test.
     * Represents the sequence or priority of the test.
     */
    @Column(name = "TEST_ORDER", length = 10)
    private String testOrder;

    /**
     * Start date of the result's validity.
     * Indicates when the result becomes active.
     */
    @Column(name = "FROM_DATE")
    private Timestamp fromDate;

    /**
     * Timestamp of the last update to the result.
     * Used for tracking changes to the result.
     */
    @Column(name = "UPDATED_TIMESTAMP")
    private Timestamp updatedTimestamp;

    /**
     * Type of user associated with the result.
     * Represents the role or category of the user (e.g., 'A' for admin, 'D' for doctor).
     */
    @Column(name = "USER_TYPE", length = 1)
    private String userType;

    /**
     * Full name of the user associated with the result.
     * Provides the name of the user who created or updated the result.
     */
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;

    /**
     * Identifier for a related entity or record.
     * Represents a link to another related healthcare record.
     */
    @Column(name = "RELATED_TO", length = 10)
    private String relatedTo;
}
