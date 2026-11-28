package com.health.model.entity;

import java.sql.Timestamp;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the HealthCarePhysicalExamination entity, which maps to the "health_care_physical_examination" table.
 * This entity stores physical examination data for healthcare visits.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_PHYSICAL_EXAMINATION")
@EqualsAndHashCode(callSuper = true)
public class HealthCarePhysicalExamination extends Auditable {

    /**
     * Primary key for the health_care_physical_examination table.
     * Represents the unique identifier for each physical examination image record.
     */
    @Id
    @Column(name = "IMAGE_ID", nullable = false, length = 20)
    private String imageId;

    /**
     * Foreign key referencing the patient initiating the examination.
     */
    @Column(name = "PARTY_ID_FROM", length = 20)
    private String partyIdFrom;

    /**
     * Foreign key referencing the data resource associated with the physical examination.
     */
    @Column(name = "DATA_RESOURCE_ID", length = 20)
    private String dataResourceId;

    @Column(name = "PARTY_ID", length = 20)
    private String patientPartyId;
    
    /**
     * Many-to-one relationship with the Patient entity.
     */
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patient;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;
    
    /**
     * Many-to-one relationship with the HealthCareVisit entity.
     */
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private HealthCareVisit healthCareVisit;

    /**
     * Name of the file associated with the physical examination image.
     */
    @Column(name = "FILE_NAME", length = 255)
    private String fileName;

    /**
     * Type of the physical examination image.
     */
    @Column(name = "TYPE", length = 255)
    private String type;

    /**
     * Body part examined in the physical examination.
     */
    @Column(name = "BODY_PART", length = 100)
    private String bodyPart;

    /**
     * Physical finding from the examination.
     */
    @Column(name = "PHYSICAL_FINDING", length = 255)
    private String physicalFinding;

    /**
     * Additional notes related to the physical examination.
     */
    @Column(name = "PHYSICAL_NOTES", length = 3000)
    private String physicalNotes;

    /**
     * Hash value associated with the physical examination image.
     */
    @Column(name = "HASH_VALUE", length = 3000)
    private String hashValue;

    /**
     * Date from which the physical examination record is valid.
     */
    @Column(name = "FROM_DATE")
    private Timestamp fromDate;

    /**
     * File size of the associated physical examination image.
     */
    @Column(name = "FILE_SIZE")
    private Long fileSize;
    
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;
}