package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Entity class representing the HEALTH_CARE_DRUG_ASSIGN table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_DRUG_ASSIGN")
@Data // Generates getters, setters, equals, hashCode, and toString
public class HealthCareDrugAssign extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "HEALTH_CARE_DRUG_ASSIGN_ID", length = 20, nullable = false)
    private String healthCareDrugAssignId; // Primary key

    @Column(name = "DOCTOR_PARTY_ID")
    private String doctorPartyId;
    
    @ManyToOne
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private transient Party doctor;

    @Column(name = "DRUG_NAME", length = 100)
    private String drugName; // Name of the drug

    @Column(name = "RXNORM", length = 30)
    private String rxNorm; // RxNorm identifier for drug standardization

    @Column(name = "STRENGTH", length = 3000)
    private String strength; // Strength of the drug

    @Column(name = "DIRECTION", length = 3000)
    private String direction; // Prescription directions

    @Column(name = "QUANTITY", precision = 20, scale = 0)
    private BigDecimal quantity; // Quantity of the drug prescribed

    @Column(name = "REFILLS", precision = 20, scale = 0)
    private BigDecimal refills; // Number of refills allowed

    @Column(name = "COMPANY", length = 3000)
    private String company; // Company manufacturing the drug

    @Column(name = "DRUG_CODE_ID", length = 20)
    private String drugCodeId; // Drug code identifier

    @Column(name = "DRUG_CODE", length = 20)
    private String drugCode; // Drug code

    @Column(name = "SHORT_DESCRIPTION", length = 3000)
    private String shortDescription; // Short description of the drug

    @Column(name = "NOTES", length = 255)
    private String notes; // Additional notes about the drug prescription

    @Column(name = "PRICE", precision = 18, scale = 2)
    private BigDecimal price; // Price of the drug
}
