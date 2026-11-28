package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * Represents the HealthCareLabDataResource entity, which maps to the "health_care_lab_data_resources" table.
 * This entity stores file-related information associated with laboratory test data.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_LAB_DATA_RESOURCES")
@EqualsAndHashCode(callSuper = true)
public class HealthCareLabDataResource extends Auditable {

    /**
     * Primary key for the health_care_lab_data_resources table.
     * Represents the unique identifier for each laboratory data resource.
     */
    @Id
    @Column(name = "HEALTH_CARE_LAB_DATA_RESOURCE_ID", nullable = false, length = 20)
    private String healthCareLabDataResourceId;

    
    @Column(name = "HEALTH_CARE_LABORATORY_ID")
    private String healthCareLabId;
    /**
     * Many-to-one relationship with the HealthCareLaboratory entity.
     * Maps the healthCareLaboratoryId to the HEALTH_CARE_LABORATORY_ID column in the HealthCareLaboratory table.
     */
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_LABORATORY_ID", referencedColumnName = "HEALTH_CARE_LABORATORY_ID", insertable = false, updatable = false)
    private HealthCareLaboratory healthCareLaboratory;

    /**
     * Name of the file associated with the laboratory data.
     */
    @Column(name = "FILE_NAME", length = 255)
    private String fileName;

    /**
     * Type of file (e.g., PDF, image, document).
     */
    @Column(name = "TYPE", length = 255)
    private String type;

    /**
     * Hash value for file integrity verification.
     */
    @Column(name = "HASH_VALUE", length = 3000)
    private String hashValue;

    /**
     * The date from which the resource is valid.
     */
    @Column(name = "FROM_DATE")
    private LocalDateTime fromDate;

    /**
     * Foreign key referencing the healthcare visit associated with this resource.
     */
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 50)
    private String healthCareVisitId;
}