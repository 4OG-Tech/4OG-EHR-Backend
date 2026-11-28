package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the HealthCarePhysicalExaminationAssign entity, which maps to the "health_care_physical_examination_assign" table.
 * This entity stores assigned physical examination data for healthcare providers.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_PHYSICAL_EXAMINATION_ASSIGN")
@EqualsAndHashCode(callSuper = true)
public class HealthCarePhysicalExaminationAssign extends Auditable {

    /**
     * Primary key for the health_care_physical_examination_assign table.
     * Represents the unique identifier for each physical examination assignment.
     */
    @Id
    @Column(name = "HEALTH_CARE_PHYSICAL_EXAMINATION_ASSIGN_ID", nullable = false, length = 20)
    private String healthCarePhysicalExaminationAssignId;

    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;
    
    /**
     * Many-to-one relationship with the Party entity (doctor).
     */
    @ManyToOne
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party doctorParty;

    /**
     * Foreign key referencing the data resource associated with the physical examination.
     */
    @Column(name = "DATA_RESOURCE_ID", length = 20)
    private String dataResourceId;

    /**
     * Name of the file associated with the physical examination image.
     */
    @Column(name = "FILE_NAME", length = 255)
    private String fileName;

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
     * File size of the associated physical examination image.
     */
    @Column(name = "FILE_SIZE")
    private Long fileSize;
}