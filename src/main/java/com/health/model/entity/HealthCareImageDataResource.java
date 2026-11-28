package com.health.model.entity;


import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;


@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_IMAGE_DATA_RESOURCE") // Maps to the table name in the database
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class HealthCareImageDataResource extends Auditable {

    @Id
    @Column(name = "IMAGE_ID", nullable = false, length = 20) // Primary key column
    private String imageId;

    @Column(name = "DATA_RESOURCE_ID", length = 20) // Foreign key column
    private String dataResourceId;

    @Lob // Annotation for large object (BLOB)
    @Column(name = "IMAGE_DATA") // Column for storing image data
    private byte[] imageData;
}