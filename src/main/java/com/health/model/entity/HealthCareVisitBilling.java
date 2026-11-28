package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_VISIT_BILLING") // Maps to the table name in the database
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class HealthCareVisitBilling extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_BILLING_ID", nullable = false, length = 20)
    private String healthCareBillingId; // Primary key column

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    @Column(name = "INVOICE_ID")
    private String invoiceId;

    @Column(name = "PAYMENT_ID")
    private String paymentId; 
    
}
