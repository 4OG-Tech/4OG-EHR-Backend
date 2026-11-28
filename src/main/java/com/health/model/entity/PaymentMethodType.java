package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the payment_method_type table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "PAYMENT_METHOD_TYPE")
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class PaymentMethodType extends Auditable{

    @Id
    @Column(name = "PAYMENT_METHOD_TYPE_ID", length = 20, nullable = false)
    private String paymentMethodTypeId; // Primary key

    @Column(name = "DESCRIPTION", length = 255)
    private String description; // Description of the payment method type

    @Column(name = "DEFAULT_GL_ACCOUNT_ID", length = 20)
    private String defaultGlAccountId; // Foreign key referencing gl_account
}
