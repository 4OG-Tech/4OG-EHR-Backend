package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;

/**
 * Represents the HealthCareStatusAssign entity which maps to the "health_care_status_assign" table in the database.
 * This entity stores information related to the assignment of healthcare status to a doctor.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_STATUS_ASSIGN") // Maps this class to the "health_care_status_assign" table
@EqualsAndHashCode(callSuper = true)
public class HealthCareStatusAssign extends Auditable {

    /**
     * Primary key for the health_care_status_assign table.
     * Represents the unique identifier for a healthcare status assignment.
     */
    @Id
    @Column(name = "HEALTH_CARE_STATUS_ASSIGN_ID", nullable = false, length = 20)
    private String healthCareStatusAssignId;

    /**
     * Foreign key referring to the associated doctor party (doctor).
     * Establishes a relationship with the "Party" entity representing the doctor.
     */
    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;

    /**
     * The module type of the healthcare status assignment.
     * This represents the category of the healthcare status assignment (e.g., physical, mental).
     */
    @Column(name = "MODULE_TYPE", length = 50)
    private String moduleType;

    /**
     * SNOMED CT code related to the healthcare status assignment.
     * Represents the standardized code for the doctor's assignment.
     */
    @Column(name = "SNOMED_CT", length = 30)
    private String snomedCt;

    /**
     * Description of the healthcare status assignment.
     * Provides additional details regarding the assignment of healthcare status to the doctor.
     */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    /**
     * The start date of the healthcare status assignment.
     * Represents when the healthcare status assignment started.
     */
    @Column(name = "FROM_DATE")
    private Date fromDate;

}