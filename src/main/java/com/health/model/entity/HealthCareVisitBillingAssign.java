package com.health.model.entity;


import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_VISIT_BILLING_ASSIGN") // Maps to the database table
@Data // Generates getters, setters, toString, equals, and hashCode
public class HealthCareVisitBillingAssign extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_VISIT_BILLING_ASSIGN_ID", nullable = false, length = 20)
    private String healthCareVisitBillingAssignId; // Primary key column
    
    @Column(name = "DOCTOR_PARTY_ID")
    private String doctorPartyId;
    // ManyToOne relationship for referenced foreign keys
    @ManyToOne
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party doctorParty; // Maps the DOCTOR_PARTY_ID to the Party entity

    @Column(name = "DESCRIPTION", length = 3000)
    private String description; // Detailed description of the billing assignment

    @Column(name = "QUANTITY", precision = 20, scale = 0)
    private BigDecimal quantity; // Quantity associated with billing

    @Column(name = "AMOUNT", precision = 18, scale = 2)
    private BigDecimal amount; // Amount charged for the billing assignment

    @Column(name = "ITEM_CODE_ID", length = 20)
    private String itemCodeId; // Foreign key reference for the item code identifier

    @Column(name = "ITEM_CODE", length = 20)
    private String itemCode; // Item code associated with the billing assignment

    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription; // Short description of the billing item

   
}
