package com.health.model.entity;

import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the HealthCareStatus entity which maps to the "health_care_status" table in the database.
 * This entity stores information related to the status of a healthcare visit, including physical and mental assessments.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_STATUS") // Maps this class to the "health_care_status" table
@EqualsAndHashCode(callSuper = true)
public class HealthCareStatus extends Auditable {

    /**
     * Primary key for the health_care_status table.
     * Represents the unique identifier for a healthcare status record.
     */
    @Id
    @Column(name = "HEALTH_CARE_STATUS_ID", nullable = false, length = 20)
    private String healthCareStatusId;

    /**
     * Foreign key referring to the associated healthcare visit.
     * Establishes a relationship with the "HealthCareVisit" entity.
     */
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    /**
     * Foreign key referring to the associated party (patient).
     * Establishes a relationship with the "Patient" entity.
     */
    @Column(name = "PARTY_ID", length = 20)
    private String partyId;

    /**
     * The start date of the healthcare status observation.
     * Represents when the healthcare status was first recorded or started.
     */
    @Column(name = "FROM_DATE")
    private Date fromDate;

    /**
     * The end date of the healthcare status observation.
     * Represents when the healthcare status observation ended.
     */
    @Column(name = "THRU_DATE")
    private Date thruDate;

    /**
     * The module type of the healthcare status record.
     * This represents the category of the healthcare status (e.g., physical, mental).
     */
    @Column(name = "MODULE_TYPE", length = 50)
    private String moduleType;

    /**
     * SNOMED CT code related to the healthcare status.
     * Represents the standardized code for the patient's health condition or status.
     */
    @Column(name = "SNOMED_CT", length = 30)
    private String snomedCt;

    /**
     * Description of the healthcare status.
     * Provides additional details regarding the patient's condition.
     */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    /**
     * Timestamp of the last update to the status.
     * Used for tracking changes to the status.
     */
    @Column(name = "UPDATED_TIMESTAMP")
    private Date updatedTimestamp;

    /**
     * Type of user associated with the status.
     * Represents the role or category of the user (e.g., 'A' for admin, 'D' for doctor).
     */
    @Column(name = "USER_TYPE", length = 1)
    private String userType;

    /**
     * Full name of the user associated with the status.
     * Provides the name of the user who created or updated the status.
     */
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;

    /**
     * The Barthel score, used to assess a patient's physical disability.
     * A higher score indicates a higher level of physical independence.
     */
    @Column(name = "BARTHEL_SCORE", length = 40)
    private String barthelScore;

    /**
     * Physical notes associated with the healthcare status.
     * These notes provide more detailed information about the patient's physical condition.
     */
    @Column(name = "PHYSICAL_NOTES", length = 3000)
    private String physicalNotes;

    /**
     * The MMSE score, used to assess cognitive function and detect mental decline.
     * A lower score typically indicates higher levels of cognitive impairment.
     */
    @Column(name = "MMSE_SCORE", length = 40)
    private String mmseScore;

    /**
     * Mental notes associated with the healthcare status.
     * These notes provide more detailed information about the patient's mental condition.
     */
    @Column(name = "MENTAL_NOTES", length = 3000)
    private String mentalNotes;

}