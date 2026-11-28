package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entity class representing the health_care_custom_form_data table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_CUSTOM_FORM_DATA")
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class HealthCareCustomFormData extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_FORM_ID", length = 20, nullable = false)
    private String healthCareFormId; // Primary key for the form data

    @Column(name = "FORM_ID", length = 20, nullable = false)
    private String formId; // Foreign key referencing the custom form

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId; // Associated health care visit ID

    @Column(name = "PARTY_ID", length = 20)
    private String partyId; // Patient's party ID

    @Lob
    @Column(name = "FORM_DATA", columnDefinition = "MEDIUMTEXT")
    private String formData; // The stored form data (could be JSON, XML, or HTML)

    @Column(name = "FORM_TITLE", length = 255)
    private String formTitle; // Title of the custom form

    @Column(name = "FROM_DATE")
    private LocalDateTime fromDate; // Start date of the form

    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate; // End date of the form

    @Column(name = "UPDATED_TIMESTAMP")
    private LocalDateTime updatedTimestamp; // Last updated timestamp

    @Column(name = "USER_TYPE", length = 1)
    private String userType; // User type identifier

    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName; // Full name of the user who created the record
}
