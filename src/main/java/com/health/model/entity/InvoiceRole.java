package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "INVOICE_ROLE")
@IdClass(InvoiceRoleIdCK.class)  // Correctly define composite key
public class InvoiceRole extends Auditable{

    @Id
    @Column(name = "INVOICE_ID")
    private String invoiceId;

    @Id
    @Column(name = "PARTY_ID")
    private String partyId;

    @Id
    @Column(name = "ROLE_TYPE_ID")
    private String roleTypeId;

    @Column(name = "DATETIME_PERFORMED")
    private LocalDateTime datetimePerformed;

    @Column(name = "PERCENTAGE", precision = 18, scale = 6)
    private BigDecimal percentage;
}
