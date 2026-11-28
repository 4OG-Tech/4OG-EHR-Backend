package com.health.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.sql.Timestamp;
import jakarta.persistence.*;

/**
 * Represents the HealthCarePartyImageDataResource entity which maps to the "health_care_party_image_data_resource" table in the database.
 * This entity stores image data related to healthcare visits, patients, and associated data resources.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_PARTY_IMAGE_DATA_RESOURCE") // Maps this class to the database table "health_care_party_image_data_resource"
@EqualsAndHashCode(callSuper = true)
public class HealthCarePartyImageDataResource extends Auditable {

    /**
     * Primary key for the health_care_party_image_data_resource table.
     * Represents the unique identifier for an image.
     */
    @Id
    @Column(name = "IMAGE_ID", nullable = false, length = 20)
    private String imageId;

    @Column(name = "PARTY_ID", length = 20)
    private String patientId;
    
    /**
     * Many-to-one relationship with the Patient entity.
     */
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patient;

    @Column(name = "DATA_RESOURCE_ID", length = 20)
    private String dataResourceId;
    
    /**
     * Many-to-one relationship with the DataResource entity.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "DATA_RESOURCE_ID", referencedColumnName = "DATA_RESOURCE_ID", insertable = false, updatable = false)
    private DataResource dataResource;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;
    
    /**
     * Many-to-one relationship with the HealthCareVisit entity.
     */
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private HealthCareVisit healthCareVisit;
    
    /**
     * Name of the file associated with the image data.
     */
    @Column(name = "FILE_NAME", length = 255)
    private String fileName;

    /**
     * Type of the file.
     */
    @Column(name = "TYPE", length = 255)
    private String type;

    /**
     * Description of the file.
     */
    @Column(name = "FILE_DESC", length = 2000)
    private String fileDesc;

    /**
     * Type of report associated with the image.
     */
    @Column(name = "REPORT_TYPE", length = 20)
    private String reportType;

    /**
     * Source of the image data.
     */
    @Column(name = "SOURCE", length = 2000)
    private String source;

    /**
     * Hash value for the image file to ensure data integrity.
     */
    @Column(name = "HASH_VALUE", length = 3000)
    private String hashValue;

    /**
     * The starting date of the image record.
     */
    @Column(name = "FROM_DATE")
    private Timestamp fromDate;

    /**
     * File size in bytes.
     */
    @Column(name = "FILE_SIZE")
    private Long fileSize;
    
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;
}