package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * Entity class representing the HEALTH_CARE_DRUG_ORDER table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_DRUG_ORDER")
@Data // Generates getters, setters, equals, hashCode, and toString
public class HealthCareDrugOrder extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "HEALTH_CARE_DRUG_ORDER_ID", length = 20, nullable = false)
    private String healthCareDrugOrderId; // Primary key
    
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID")
    private HealthCareVisit healthCareVisit;

    @Column(name = "STATUS", length = 50)
    private String status; // Status of the drug order

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "FROM_DATE")
    private Date fromDate; // Start date of drug order validity

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "THRU_DATE")
    private Date thruDate; // End date of drug order validity
}

