package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "LAB_EMAIL_ASSIGN")
@Data
public class LabEmailAssign extends Auditable{

    @Id
    @Column(name = "LAB_ASSIGN_ID", length = 20, nullable = false)
    private String labAssignId;

    @Column(name = "LAB_ID", length = 20)
    private String labId;

    @Column(name = "PARTY_ID_FROM", length = 20)
    private String partyIdFrom;

    @Column(name = "PARTY_ID_TO", length = 20)
    private String partyIdTo;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

}

