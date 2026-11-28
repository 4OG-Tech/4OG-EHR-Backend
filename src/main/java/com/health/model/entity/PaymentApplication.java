package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity class representing the payment_application table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "PAYMENT_APPLICATION")
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class PaymentApplication extends Auditable{

    @Id
    @Column(name = "PAYMENT_APPLICATION_ID", length = 20, nullable = false)
    private String paymentApplicationId; // Primary key
       
    @Column(name = "PAYMENT_ID")
    private String paymentId; 
       
    @Column(name = "INVOICE_ID")
    private String invoiceId;

    @Column(name = "INVOICE_ITEM_SEQ_ID", length = 20)
    private String invoiceItemSeqId; // Invoice item sequence ID

	@Column(name = "BILLING_ACCOUNT_ID", length = 20) 
	private String billingAccountId; // Foreign key referencing billingAccount
	 
    @Column(name = "OVERRIDE_GL_ACCOUNT_ID", length = 20)
    private String overrideGlAccountId; // Foreign key referencing gl_account

    @Column(name = "TO_PAYMENT_ID")
    private String toPaymentId;
      
    @Column(name = "TAX_AUTH_GEO_ID")
    private String taxAuthGeo; 

    @Column(name = "AMOUNT_APPLIED", precision = 18, scale = 2)
    private BigDecimal amountApplied; 
}
