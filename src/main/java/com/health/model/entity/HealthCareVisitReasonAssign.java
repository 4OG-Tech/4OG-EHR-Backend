package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_VISIT_REASON_ASSIGN")
@Data
public class HealthCareVisitReasonAssign extends Auditable{

    // Unique identifier for the visit reason assignment
    @Id
    @Column(name = "HEALTH_CARE_VISIT_REASON_ASSIGN_ID", length = 20, nullable = false)
    private String id;
    
    @Column(name = "DOCTOR_PARTY_ID")
    private String doctorPartyId;

    // Doctor assigned to the visit reason
    @ManyToOne
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID")
    private transient Party doctor;

    // Details of the visit reason
    @Column(name = "VISIT_REASON", columnDefinition = "MEDIUMTEXT")
    private String visitReason;

    // Triage category for the assigned visit reason
    @Column(name = "TRIAGE", length = 255)
    private String triage;

    // Description of the triage category
    @Column(name = "TRIAGE_DESC", length = 255)
    private String triageDesc;
}
