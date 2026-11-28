package com.health.model.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Represents the Loinc entity which maps to the "loinc" table in the database.
 * This entity stores details about medical laboratory tests and codes.
 */
@Data
@Entity
@Table(name = "LOINC") // Maps this class to the database table "loinc"
public class Loinc {

    /**
     * Unique identifier for each LOINC (Logical Observation Identifiers Names and Codes).
     * This is the primary key of the table.
     */
    @Id
    @Column(name = "LOINC_NUM", nullable = false, length = 10)
    private String loincNum;

    /**
     * Describes the component of the LOINC code.
     */
    @Column(name = "COMPONENT", length = 255)
    private String component;

    /**
     * Describes the property of the LOINC code.
     */
    @Column(name = "PROPERTY", length = 255)
    private String property;

    /**
     * Describes the time aspect of the LOINC code.
     */
    @Column(name = "TIME_ASPCT", length = 255)
    private String timeAspct;

    /**
     * Describes the system (e.g., body fluid, tissue) in which the measurement is made.
     */
    @Column(name = "SYSTEM", length = 255)
    private String system;

    /**
     * Describes the scale type for the LOINC code.
     */
    @Column(name = "SCALE_TYP", length = 255)
    private String scaleTyp;

    /**
     * Describes the method used to determine the measurement.
     */
    @Column(name = "METHOD_TYP", length = 255)
    private String methodTyp;

    /**
     * Describes the class/category of the LOINC code (e.g., laboratory, clinical).
     */
    @Column(name = "CLASS", length = 255)
    private String classType;

    /**
     * Represents the version of the LOINC code at the time it was last updated.
     */
    @Column(name = "VERSIONLASTCHANGED", length = 255)
    private String versionLastChanged;

    /**
     * Describes the type of change made to the LOINC code.
     */
    @Column(name = "CHNG_TYPE", length = 255)
    private String chngType;

    /**
     * Provides a definition or description of the LOINC code.
     */
    @Column(name = "DEFINITIONDESCRIPTION", columnDefinition = "TEXT")
    private String definitionDescription;

    /**
     * Represents the current status of the LOINC code (e.g., active, retired).
     */
    @Column(name = "STATUS", length = 255)
    private String status;

    /**
     * Name of the consumer who uses this LOINC code.
     */
    @Column(name = "CONSUMER_NAME", length = 255)
    private String consumerName;

    /**
     * Type of class associated with the LOINC code.
     */
    @Column(name = "CLASSTYPE")
    private Integer classTypeId;

    /**
     * Formula associated with the LOINC code.
     */
    @Column(name = "FORMULA", columnDefinition = "TEXT")
    private String formula;

    /**
     * Represents the species for which the LOINC code is applicable (e.g., human, animal).
     */
    @Column(name = "SPECIES", length = 20)
    private String species;

    /**
     * Example answers for a test or measurement associated with this LOINC code.
     */
    @Column(name = "EXMPL_ANSWERS", columnDefinition = "TEXT")
    private String exampleAnswers;

    /**
     * Text describing survey questions related to this LOINC code.
     */
    @Column(name = "SURVEY_QUEST_TEXT", columnDefinition = "TEXT")
    private String surveyQuestionText;

    /**
     * Source for the survey question associated with this LOINC code.
     */
    @Column(name = "SURVEY_QUEST_SRC", length = 50)
    private String surveyQuestionSource;

    /**
     * Whether units are required for this test or measurement.
     */
    @Column(name = "UNITSREQUIRED", length = 1)
    private String unitsRequired;

    /**
     * Submitted units for this test or measurement.
     */
    @Column(name = "SUBMITTED_UNITS", length = 30)
    private String submittedUnits;

    /**
     * Related names for the LOINC code.
     */
    @Column(name = "RELATEDNAMES2", columnDefinition = "TEXT")
    private String relatedNames2;

    /**
     * Short name or abbreviation for the LOINC code.
     */
    @Column(name = "SHORTNAME", length = 255)
    private String shortName;

    /**
     * Order observation associated with this LOINC code.
     */
    @Column(name = "ORDER_OBS", length = 15)
    private String orderObs;

    /**
     * Indicates whether the test is a common test in CDISC standards.
     */
    @Column(name = "CDISC_COMMON_TESTS", length = 1)
    private String cdiscCommonTests;

    /**
     * The field and subfield ID used in HL7 for this LOINC code.
     */
    @Column(name = "HL7_FIELD_SUBFIELD_ID", length = 50)
    private String hl7FieldSubfieldId;

    /**
     * External copyright notice for this LOINC code.
     */
    @Column(name = "EXTERNAL_COPYRIGHT_NOTICE", columnDefinition = "TEXT")
    private String externalCopyrightNotice;

    /**
     * Example units for this LOINC code.
     */
    @Column(name = "EXAMPLE_UNITS", length = 255)
    private String exampleUnits;

    /**
     * Long common name for the LOINC code.
     */
    @Column(name = "LONG_COMMON_NAME", length = 255)
    private String longCommonName;

    /**
     * Curated range and units for the LOINC code.
     */
    @Column(name = "CURATED_RANGE_AND_UNITS", length = 255)
    private String curatedRangeAndUnits;

    /**
     * Units and range for the LOINC code.
     */
    @Column(name = "UNITS_AND_RANGE", columnDefinition = "TEXT")
    private String unitsAndRange;

    /**
     * Document section for the LOINC code.
     */
    @Column(name = "DOCUMENT_SECTION", length = 255)
    private String documentSection;

    /**
     * Example UCUM units for the LOINC code.
     */
    @Column(name = "EXAMPLE_UCUM_UNITS", length = 255)
    private String exampleUcumUnits;

    /**
     * Example SI UCUM units for the LOINC code.
     */
    @Column(name = "EXAMPLE_SI_UCUM_UNITS", length = 255)
    private String exampleSiUcumUnits;

    /**
     * Reason for the status of this LOINC code.
     */
    @Column(name = "STATUS_REASON", length = 9)
    private String statusReason;

    /**
     * Status text for this LOINC code.
     */
    @Column(name = "STATUS_TEXT", columnDefinition = "TEXT")
    private String statusText;

    /**
     * Reason for the change in the LOINC code, visible to the public.
     */
    @Column(name = "CHANGE_REASON_PUBLIC", columnDefinition = "TEXT")
    private String changeReasonPublic;

    /**
     * Common test rank for this LOINC code.
     */
    @Column(name = "COMMON_TEST_RANK")
    private Integer commonTestRank;

    /**
     * Common order rank for this LOINC code.
     */
    @Column(name = "COMMON_ORDER_RANK")
    private Integer commonOrderRank;

    /**
     * Common SI test rank for this LOINC code.
     */
    @Column(name = "COMMON_SI_TEST_RANK")
    private Integer commonSiTestRank;

    /**
     * HL7 attachment structure for this LOINC code.
     */
    @Column(name = "HL7_ATTACHMENT_STRUCTURE", length = 15)
    private String hl7AttachmentStructure;

    /**
     * Link to the external copyright for this LOINC code.
     */
    @Column(name = "EXTERNALCOPYRIGHTLINK", length = 255)
    private String externalCopyrightLink;

    /**
     * Type of panel for this LOINC code.
     */
    @Column(name = "PANELTYPE", length = 50)
    private String panelType;

    /**
     * Whether this LOINC code is asked at order entry.
     */
    @Column(name = "ASKATORDERENTRY", length = 255)
    private String askAtOrderEntry;

    /**
     * Associated observations for this LOINC code.
     */
    @Column(name = "ASSOCIATEDOBSERVATIONS", length = 255)
    private String associatedObservations;

    /**
     * Version when the LOINC code was first released.
     */
    @Column(name = "VERSIONFIRSTRELEASED", length = 255)
    private String versionFirstReleased;

    /**
     * Valid HL7 attachment request for this LOINC code.
     */
    @Column(name = "VALIDHL7ATTACHMENTREQUEST", length = 50)
    private String validHl7AttachmentRequest;

    /**
     * Display name for this LOINC code.
     */
    @Column(name = "DISPLAYNAME", length = 255)
    private String displayName;
}

