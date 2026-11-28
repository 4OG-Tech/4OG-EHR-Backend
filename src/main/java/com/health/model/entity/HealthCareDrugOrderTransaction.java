package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * Entity class representing the HEALTH_CARE_DRUG_ORDER_TRANSACTION table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_DRUG_ORDER_TRANSACTION")
@Data // Generates getters, setters, equals, hashCode, and toString
public class HealthCareDrugOrderTransaction extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "HEALTH_CARE_DRUG_ORDER_TRANSACTIONS_ID", length = 20, nullable = false)
    private String healthCareDrugOrderTransactionsId; // Primary key

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_DRUG_ORDER_ID", referencedColumnName = "HEALTH_CARE_DRUG_ORDER_ID", insertable = false, updatable = false)
    private HealthCareDrugOrder healthCareDrugOrder;


    @Column(name = "HEALTH_CARE_DELIVERY_ID", length = 50)
    private String healthCareDeliveryId; // Foreign key referencing health care delivery

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "TRANSACTION_DATE")
    private Date transactionDate; // Date of the transaction

    @Column(name = "AMOUNT", length = 20)
    private String amount; // Transaction amount
}
