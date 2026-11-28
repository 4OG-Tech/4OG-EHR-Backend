package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "INVOICE")
@Data
public class Invoice extends Auditable {

    @Id
    @Column(name = "INVOICE_ID", nullable = false, length = 20)
    private String invoiceId;
    
    @Column(name = "INVOICE_TYPE_ID")
    private String invoiceTypeId;
   
    @Column(name = "PARTY_ID_FROM", nullable = false, length = 20)
    private String partyIdFrom;

    @Column(name = "PARTY_ID")
    private String partyId;
    
    @Column(name = "ROLE_TYPE_ID")
    private String roleTypeId;
    
    @Column(name = "STATUS_ID")
    private String statusId;

    @Column(name = "BILLING_ACCOUNT_ID", length = 20)
    private String billingAccountId;

    @Column(name = "CONTACT_MECH_ID")
    private String contactMechId;

    @Column(name = "INVOICE_DATE")
    private LocalDateTime invoiceDate;

    @Column(name = "DUE_DATE")
    private LocalDateTime dueDate;

    @Column(name = "PAID_DATE")
    private LocalDateTime paidDate;

    @Column(name = "INVOICE_MESSAGE", length = 255)
    private String invoiceMessage;

    @Column(name = "REFERENCE_NUMBER", length = 60)
    private String referenceNumber;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    @Column(name = "CURRENCY_UOM_ID", length = 20)
    private String currencyUomId; // Just a simple field instead of a foreign key relationship

    @Column(name = "RECURRENCE_INFO_ID", length = 20)
    private String recurrenceInfoId;

    @Column(name = "FINALIZE_BILL", length = 5)
    private String finalizeBill;
}
