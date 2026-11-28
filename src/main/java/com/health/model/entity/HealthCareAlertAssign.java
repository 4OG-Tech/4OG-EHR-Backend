package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the health_care_alert_assign table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_ALERT_ASSIGN")
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class HealthCareAlertAssign  extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_ALERT_ASSIGN_ID", length = 20, nullable = false)
    private String healthCareAlertAssignId; // Primary key

    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId; // Doctor's party ID

    @Column(name = "ALERT", length = 3000)
    private String alert; // Alert message assigned to the doctor
}
