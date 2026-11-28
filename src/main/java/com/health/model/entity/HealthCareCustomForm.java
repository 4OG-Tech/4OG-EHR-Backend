package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entity class representing the health_care_custom_form table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_CUSTOM_FORM")
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class HealthCareCustomForm extends Auditable{

    @Id
    @Column(name = "FORM_ID", length = 20, nullable = false)
    private String formId; // Primary key

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId; // Associated health care visit ID

    @Column(name = "PARTY_ID", length = 20)
    private String partyId; // Patient's party ID

    @Column(name = "PARENT_ID", length = 20)
    private String parentId; // Parent form ID (if applicable)

    @Column(name = "FORM_TITLE", length = 255)
    private String formTitle; // Title of the custom form

    @Lob
    @Column(name = "FORM_CODE", columnDefinition = "MEDIUMTEXT")
    private String formCode; // The actual form data/code (could be JSON, XML, or HTML)

    @Column(name = "FROM_DATE")
    private LocalDateTime fromDate; // Start date of the form

    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate; // End date of the form

    @Column(name = "UPDATED_TIMESTAMP")
    private LocalDateTime updatedTimestamp; // Last updated timestamp
}
