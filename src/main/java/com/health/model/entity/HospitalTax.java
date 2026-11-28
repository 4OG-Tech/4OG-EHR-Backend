package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HOSPITAL_TAX") // Maps to the "hospital_tax" table in the database
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class HospitalTax extends Auditable {

    @Id
    @Column(name = "TAX_CODE_ID", nullable = false, length = 20)
    private String taxCodeId; // Primary key for the hospital tax table
 
    @Column(name = "PRODUCT_ID")
    private String productId;
    
    // ManyToOne relationship for referenced foreign keys
    @ManyToOne
    @JoinColumn(name = "PRODUCT_ID", insertable = false, updatable = false)
    private Product product; // Maps PRODUCT_ID to the Product entity

    @Column(name = "HOSPITAL_PARTY_ID")
    private String hospitalPartyId;
    
    @ManyToOne
    @JoinColumn(name = "HOSPITAL_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party hospitalParty;
    
    @Column(name = "SET_AS_DEFAULT", length = 1)
    private String setAsDefault = "N"; // Default is 'N'

  
}
