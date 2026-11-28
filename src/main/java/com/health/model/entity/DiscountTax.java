package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;


@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "DISCOUNT_TAX") // Maps to the database table
@Data // Generates getters, setters, toString, equals, and hashCode
public class DiscountTax extends Auditable{

    @Id
    @Column(name = "DISCOUNT_CODE_ID", nullable = false, length = 20)
    private String discountCodeId; // Primary key column

    // ManyToOne relationship for referenced foreign keys
    @ManyToOne
    @JoinColumn(name = "PRODUCT_ID")
    private Product product; // Maps the PRODUCT_ID to the Product entity

    @Column(name = "HOSPITAL_PARTY_ID", length = 20, nullable = false)
    private String hospitalPartyId;
    
    @ManyToOne
    @JoinColumn(name = "HOSPITAL_PARTY_ID", referencedColumnName = "PARTY_ID", insertable=false, updatable=false)
    private Party hospitalParty;
   

    @Column(name = "DISCOUNT", length = 10, nullable = false)
    private String discount; // Discount value (percentage or fixed amount)

  
}
