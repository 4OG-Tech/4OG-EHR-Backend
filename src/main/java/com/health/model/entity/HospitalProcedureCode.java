package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HOSPITAL_PROCEDURE_CODE")
@Data
public class HospitalProcedureCode extends Auditable{

    // Unique identifier for the procedure code
    @Id
    @Column(name = "PROCEDURE_CODE_ID", length = 20, nullable = false, unique = true)
    private String id;

    // Code representing the procedure
    @Column(name = "PROCEDURE_CODE", length = 20, nullable = false)
    private String procedureCode;
    
    @Column(name = "HOSPITAL_PARTY_ID")
    private String hospitalPartyId;

    // ID of the hospital associated with this procedure
    @ManyToOne
    @JoinColumn(name = "HOSPITAL_PARTY_ID", referencedColumnName = "PARTY_ID", nullable = false, insertable = false, updatable = false)
    private Party hospital;

    // Short description of the procedure
    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription;

    // Price of the procedure
    @Column(name = "PRICE", precision = 18, scale = 2)
    private BigDecimal price;

}

