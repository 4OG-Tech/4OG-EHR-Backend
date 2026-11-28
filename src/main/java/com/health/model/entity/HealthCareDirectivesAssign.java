package com.health.model.entity;


import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the HEALTH_CARE_DIRECTIVES_ASSIGN table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_DIRECTIVES_ASSIGN")
@Data // Lombok annotation to automatically generate getters, setters, equals, hashCode, and toString
public class HealthCareDirectivesAssign extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_DIRECTIVE_ASSIGN_ID", length = 20, nullable = false)
    private String healthCareDirectiveAssignId; // Primary key

    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId; // Foreign key for the assigned doctor

    @Lob
    @Column(name = "DESCRIPTION", columnDefinition = "MEDIUMTEXT")
    private String description; // Full description of the assigned directive

    @Column(name = "MODULETYPE", length = 50)
    private String moduleType; // Type of module for the directive assignment

}
