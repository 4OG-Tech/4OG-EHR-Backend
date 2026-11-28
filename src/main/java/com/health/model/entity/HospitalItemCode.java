package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HOSPITAL_ITEM_CODE")
@Data
public class HospitalItemCode extends Auditable {

    @Id
    @Column(name = "ITEM_CODE_ID", nullable = false, length = 20, unique = true)
    private String itemCodeId; // This is the real primary key

    @Column(name = "PRODUCT_ID")
    private String productID;

    @ManyToOne
    @JoinColumn(name = "PRODUCT_ID", nullable = false, insertable = false, updatable = false)
    private Product product;

    @Column(name = "ITEM_CODE", length = 20, nullable = false)
    private String itemCode; // Just a field, not part of ID

    @Column(name = "HOSPITAL_PARTY_ID", length = 20, nullable = false)
    private String hospitalPartyId;

    @ManyToOne
    @JoinColumn(name = "HOSPITAL_PARTY_ID", referencedColumnName = "PARTY_ID", nullable = false, insertable = false, updatable = false)
    private Party hospitalParty;
}
