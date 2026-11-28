package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entity class representing the health_care_directives table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_DIRECTIVES")
@Data // Lombok annotation to automatically generate getters, setters, equals, hashCode, and toString
public class HealthCareDirectives extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_DIRECTIVE_ID", length = 20, nullable = false)
    private String healthCareDirectiveId; // Primary key

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId; // Foreign key for visit ID

    @Column(name = "PARTY_ID", length = 20)
    private String partyId; // Foreign key for party (patient) ID

    @Column(name = "FROM_DATE")
    private LocalDateTime fromDate; // Date the directive starts

    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate; // Date the directive ends

    @Column(name = "DESCRIPTION", length = 5120)
    private String description; // Full description of the directive

    @Column(name = "UPDATED_TIMESTAMP")
    private LocalDateTime updatedTimestamp; // Last updated timestamp

    @Column(name = "USER_TYPE", length = 1)
    private String userType; // User type (e.g., admin, doctor)

    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullname; // Full name of the user who created/updated the directive

    @Column(name = "MODULETYPE", length = 50)
    private String moduleType; // Type of module for the directive
}
