package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity class representing the tracking of invoices for inpatient admissions.
 * Maps admission ID with invoice ID to track billing flow from admit to discharge.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "INPATIENT_INVOICE_TRACK")
public class InpatientInvoiceTrack extends Auditable {

    @Id
    @Column(name = "INPATIENT_INVOICE_TRACK_ID", length = 20, nullable = false)
    private String inpatientInvoiceTrackId;

    @ManyToOne
    @JoinColumn(name = "ADMISSION_ID", nullable = false)
    private InpatientAdmission inpatientAdmission;

    @Column(name = "INVOICE_ID", length = 20, nullable = false)
    private String invoiceId;
    
}
