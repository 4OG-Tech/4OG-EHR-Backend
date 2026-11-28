package com.health.model.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the HealthCareProcedureAssign entity which maps to the "health_care_procedure_assign" table in the database.
 * This entity stores details about the assignment of healthcare procedures to doctors, including procedure codes, descriptions, prices, and timestamps.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_PROCEDURE_ASSIGN") // Maps this class to the "health_care_procedure_assign" table
@EqualsAndHashCode(callSuper = true)
public class HealthCareProcedureAssign extends Auditable {

    /**
     * Primary key for the health_care_procedure_assign table.
     * Represents the unique identifier for a healthcare procedure assignment.
     */
    @Id
    @Column(name = "HEALTH_CARE_PROCEDURE_ASSIGN_ID", nullable = false, length = 20)
    private String healthCareProcedureAssignId;

    /**
     * ICD10 PCS identifier associated with the procedure.
     * Stores the code for the procedure used in the ICD10 system.
     */
    @Column(name = "ICD10_PCS_ID", length = 20)
    private String icd10PcsId;

    /**
     * CPT identifier associated with the procedure.
     * Stores the code for the procedure used in the CPT system.
     */
    @Column(name = "CPT_ID", length = 20)
    private String cptId;

    /**
     * HCPCS identifier associated with the procedure.
     * Stores the code for the procedure used in the HCPCS system.
     */
    @Column(name = "HCPCS_ID", length = 20)
    private String hcpcsId;

    /**
     * SNOMED CT identifier associated with the procedure.
     * Stores the code for the procedure used in the SNOMED CT system.
     */
    @Column(name = "SNOMED_CT", length = 30)
    private String snomedCt;

    /**
     * Identifier for the procedure code.
     * Represents the unique code identifying the healthcare procedure.
     */
    @Column(name = "PROCEDURE_CODE_ID", length = 20)
    private String procedureCodeId;

    /**
     * The procedure code itself.
     * Stores the code for the healthcare procedure.
     */
    @Column(name = "PROCEDURE_CODE", length = 20)
    private String procedureCode;

    /**
     * Short description of the healthcare procedure.
     * Provides a brief summary of the procedure.
     */
    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription;

    /**
     * Price associated with the healthcare procedure.
     * Represents the cost of performing the procedure.
     */
    @Column(name = "PRICE")
    private BigDecimal price;

    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorId;
    
    /**
     * Many-to-one relationship with the Party entity.
     * Maps the doctorPartyId in this table to the PARTY_ID in the Party table.
     * This relationship is non-insertable and non-updatable from this side.
     */
    @ManyToOne
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID", insertable=false, updatable=false)
    private Party doctorPartyId;

    /**
     * Detailed description of the healthcare procedure.
     * Stores a comprehensive explanation of the procedure.
     */
    @Lob
    @Column(name = "DESCRIPTION", columnDefinition = "TEXT")
    private String description;
}