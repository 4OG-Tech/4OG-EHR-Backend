package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "INVOICE_TYPE") // Maps the entity to the "invoice_type" table
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class InvoiceType extends Auditable {

    @Id
    @Column(name = "INVOICE_TYPE_ID", nullable = false, length = 20)
    private String invoiceTypeId; // Primary key for the invoice type table

    @Column(name = "HAS_TABLE", length = 1)
    private String hasTable; // Indicates whether this type has an associated table (Y/N)

    @Column(name = "DESCRIPTION", length = 255)
    private String description; // Description of the invoice type
    
    @ManyToOne
    @JoinColumn(name = "PARENT_TYPE_ID", referencedColumnName = "INVOICE_TYPE_ID", insertable = false, updatable = false)
    private InvoiceType parentInvoiceType;
}
