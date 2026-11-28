package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Represents the HealthCareLaboratory entity, which maps to the "health_care_laboratory" table.
 * This entity stores details about laboratory tests, including test codes, pricing, results, and statuses.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_LABORATORY")
@EqualsAndHashCode(callSuper = true)
public class HealthCareLaboratory extends Auditable {

    /**
     * Primary key for the health_care_laboratory table.
     * Represents the unique identifier for each laboratory test record.
     */
    @Id
    @Column(name = "HEALTH_CARE_LABORATORY_ID", nullable = false, length = 20)
    private String healthCareLaboratoryId;
    
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    /**
     * Many-to-one relationship with the HealthCareVisit entity.
     * Maps the healthCareVisitId to the HEALTH_CARE_VISIT_ID column in the HealthCareVisit table.
     */
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private HealthCareVisit healthCareVisit;
 

    /**
     * Many-to-one relationship with the Patient entity.
     * Maps the partyId to the PARTY_ID column in the Patient table.
     */
    @Column(name = "PARTY_ID", length = 20)
    private String partyId;
    
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patient;

    /**
     * Foreign key referencing the doctor who ordered the test.
     */
    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;

    /**
     * Logical Observation Identifiers Names and Codes (LOINC) number.
     */
    @Column(name = "LOINC_NUM", length = 20)
    private String loincNum;

    /**
     * Code representing the type of laboratory test performed.
     */
    @Column(name = "TEST_CODE", length = 20)
    private String testCode;

    /**
     * Short description of the test.
     */
    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription;

    /**
     * Price of the laboratory test.
     */
    @Column(name = "PRICE", precision = 18, scale = 2)
    private BigDecimal price;

    /**
     * The date from which the test record is valid.
     */
    @Column(name = "FROM_DATE")
    private Timestamp fromDate;

    /**
     * The date until which the test record is valid.
     */
    @Column(name = "THRU_DATE")
    private Timestamp thruDate;

    /**
     * Detailed description of the test.
     */
    @Column(name = "DESCRIPTION", length = 3000)
    private String description;

    /**
     * Completion status of the laboratory test.
     */
    @Column(name = "COMPLETED", length = 255)
    private String completed;

    /**
     * Result of the laboratory test.
     */
    @Column(name = "RESULT", length = 255)
    private String result;

    /**
     * Unique identifier for the test code.
     */
    @Column(name = "TEST_CODE_ID", length = 20)
    private String testCodeId;

    /**
     * Order of the test.
     */
    @Column(name = "TEST_ORDER", length = 255)
    private String testOrder;

    /**
     * Reference range for the test result.
     */
    @Column(name = "REFERENCE_RANGE", length = 255)
    private String referenceRange;

    /**
     * Indicator of abnormal results ('Y' or 'N').
     */
    @Column(name = "ABNORMAL", length = 1)
    private String abnormal;

    /**
     * Unit of measurement for the test result.
     */
    @Column(name = "RESULT_UNIT", length = 20)
    private String resultUnit;

    /**
     * Diagnostic image availability indicator.
     */
    @Column(name = "DIAGNOSTIC_IMAGE", length = 5)
    private String diagnosticImage;

    /**
     * Timestamp of the last update.
     */
    @Column(name = "UPDATED_TIMESTAMP")
    private Timestamp updatedTimestamp;

    /**
     * Type of user who updated the record.
     */
    @Column(name = "USER_TYPE", length = 1)
    private String userType;

    /**
     * Full name of the user who performed the update.
     */
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullname;

    /**
     * ID of the user assigned to the test.
     */
    @Column(name = "ASSIGNE_ID", length = 255)
    private String assigneeId;

    /**
     * Current status of the laboratory test.
     */
    @Column(name = "STATUS", length = 255)
    private String status;

    /**
     * Amount related to the test.
     */
    @Column(name = "AMOUNT", length = 255)
    private String amount;

    /**
     * Test order associated with this record.
     */
    @Column(name = "HEALTH_CARE_LAB_TEST_ORDER_ID", length = 20)
    private String healthCareLabTestOrderId;
}