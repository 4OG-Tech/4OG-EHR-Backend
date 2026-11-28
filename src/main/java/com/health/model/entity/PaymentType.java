package com.health.model.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity representing the Payment Type table.
 * This table stores different types of payments and their relationships.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "PAYMENT_TYPE")
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class PaymentType extends Auditable {
    
    @Id
    @Column(name = "PAYMENT_TYPE_ID", length = 20, nullable = false)
    private String paymentTypeId;
    
    @ManyToOne
    @JoinColumn(name = "PARENT_TYPE_ID" , referencedColumnName = "PAYMENT_TYPE_ID", insertable = false, updatable = false)
    private PaymentType parentType;
    
    @Column(name = "HAS_TABLE", length = 1)
    private String hasTable;
    
    @Column(name = "DESCRIPTION", length = 255)
    private String description;
}

