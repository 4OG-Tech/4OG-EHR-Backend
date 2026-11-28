package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PHARMACY_EMAIL_ASSIGN")
@Data
@EqualsAndHashCode(callSuper = true)
public class PharmacyEmailAssign extends Auditable {

    /** Unique identifier for the pharmacy email assignment. */
    @Id
    @Column(name = "PHARMACY_ASSIGN_ID", length = 20, nullable = false)
    private String pharmacyAssignId;

    /** Identifier for the pharmacy associated with the assignment. */
    @Column(name = "PHARMACY_ID", length = 20)
    private String pharmacyId;

    /** Party ID of the sender. */
    @Column(name = "PARTY_ID_FROM", length = 20)
    private String partyIdFrom;

    /** Party ID of the recipient. */
    @Column(name = "PARTY_ID_TO", length = 20)
    private String partyIdTo;

    /** Associated health care visit ID. */
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

}

