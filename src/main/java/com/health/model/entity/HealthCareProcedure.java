package com.health.model.entity;

import java.math.BigDecimal;
import java.sql.Timestamp;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the HealthCareProcedure entity, which maps to the "health_care_procedure" table.
 * This entity stores the details of healthcare procedures.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_PROCEDURE")
@EqualsAndHashCode(callSuper = true)
public class HealthCareProcedure extends Auditable {

    /**
     * Primary key for the health_care_procedure table.
     * Represents the unique identifier for each healthcare procedure.
     */
    @Id
    @Column(name = "HEALTH_CARE_PROCEDURE_ID", nullable = false, length = 20)
    private String healthCareProcedureId;

    /**
     * Foreign key referencing the healthcare delivery associated with the procedure.
     */
    @Column(name = "HEALTH_CARE_DELIVERY_ID", length = 20)
    private String healthCareDeliveryId;

    /**
     * Foreign key referencing the ICD10 PCS code for the procedure.
     */
    @Column(name = "ICD10_PCS_ID", length = 20)
    private String icd10PcsId;

    /**
     * Foreign key referencing the CPT code for the procedure.
     */
    @Column(name = "CPT_ID", length = 20)
    private String cptId;

    /**
     * Foreign key referencing the HCPCS code for the procedure.
     */
    @Column(name = "HCPCS_ID", length = 20)
    private String hcpcsId;

    /**
     * SNOMED CT code for the procedure.
     */
    @Column(name = "SNOMED_CT", length = 30)
    private String snomedCt;

    /**
     * Foreign key referencing the procedure code identifier.
     */
    @Column(name = "PROCEDURE_CODE_ID", length = 20)
    private String procedureCodeId;

    /**
     * The code for the healthcare procedure.
     */
    @Column(name = "PROCEDURE_CODE", length = 20)
    private String procedureCode;

    /**
     * Short description of the healthcare procedure.
     */
    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription;

    /**
     * Price associated with the procedure.
     */
    @Column(name = "PRICE", precision = 18, scale = 2)
    private BigDecimal price;

    /**
     * The starting date of the procedure's validity.
     */
    @Column(name = "FROM_DATE")
    private Timestamp fromDate;

    /**
     * The ending date of the procedure's validity.
     */
    @Column(name = "THRU_DATE")
    private Timestamp thruDate;

    /**
     * Detailed description of the procedure.
     */
    @Column(name = "DESCRIPTION", columnDefinition = "MEDIUMTEXT")
    private String description;

    /**
     * Status of the procedure (e.g., active, inactive).
     */
    @Column(name = "STATUS", length = 50)
    private String status;

    /**
     * Completion status of the procedure (e.g., 'Y' for completed, 'N' for not completed).
     */
    @Column(name = "COMPLETED", length = 1)
    private String completed;

    /**
     * Result of the procedure.
     */
    @Column(name = "RESULT", length = 255)
    private String result;

    /**
     * Last updated timestamp of the procedure.
     */
    @Column(name = "UPDATED_TIMESTAMP")
    private Timestamp updatedTimestamp;

    /**
     * Type of user associated with the procedure.
     */
    @Column(name = "USER_TYPE", length = 1)
    private String userType;

    /**
     * Full name of the user associated with the procedure.
     */
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullname;
}