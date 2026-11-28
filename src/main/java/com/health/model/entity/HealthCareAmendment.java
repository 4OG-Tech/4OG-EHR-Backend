package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entity class representing the health_care_amendment table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true) 
@Table(name = "HEALTH_CARE_AMENDMENT")
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class HealthCareAmendment extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_AMENDMENT_ID", length = 20, nullable = false)
    private String healthCareAmendmentId; // Primary key

    @Column(name = "PARTY_ID", length = 20)
    private String partyId; // Patient's party ID

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId; // Health care visit ID

    @Column(name = "SOURCE", length = 50)
    private String source; // Source of the amendment

    @Column(name = "NOTES", length = 3000)
    private String notes; // Notes regarding the amendment

    @Column(name = "STATUS", length = 10)
    private String status; // Status of the amendment (Pending, Approved, etc.)

    @Column(name = "REASON", length = 3000)
    private String reason; // Reason for the amendment

    @Column(name = "USER_TYPE", length = 1)
    private String userType; // Type of user who made the amendment

    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullname; // Full name of the user who made the amendment

    @Column(name = "UPDATED_TIMESTAMP")
    private LocalDateTime updatedTimestamp; // Last updated timestamp
}
