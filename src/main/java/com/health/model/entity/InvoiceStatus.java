package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "INVOICE_STATUS")
@Data
public class InvoiceStatus extends Auditable {
	
    @Id
    @Column(name = "INVOICE_ID", nullable = false, length = 20)
    private String invoiceId;
    
    @Column(name = "STATUS_ID")
    private String statusId;
   
    @Column(name = "STATUS_DATE")
    private LocalDateTime statusDate;

}
