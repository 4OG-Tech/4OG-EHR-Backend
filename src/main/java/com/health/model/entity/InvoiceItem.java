package com.health.model.entity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "INVOICE_ITEM")

@Data
public class InvoiceItem extends Auditable {

    @Column(name = "INVOICE_ID", nullable = false, length = 20)
    private String invoiceId;

    @Id
    @Column(name = "INVOICE_ITEM_SEQ_ID", nullable = false, length = 20)
    private String invoiceItemSeqId;

    @Column(name = "INVOICE_ITEM_TYPE_ID", length = 20)
    private String invoiceItemTypeId;

    @Column(name = "OVERRIDE_GL_ACCOUNT_ID", length = 20)
    private String overrideGlAccountId;

    @Column(name = "OVERRIDE_ORG_PARTY_ID", length = 20)
    private String overrideOrgPartyId;

    @Column(name = "INVENTORY_ITEM_ID", length = 20)
    private String inventoryItemId;

    @Column(name = "PRODUCT_ID", length = 20)
    private String productId;

    @Column(name = "PRODUCT_FEATURE_ID", length = 20)
    private String productFeatureId;

    @Column(name = "PARENT_INVOICE_ID", length = 20)
    private String parentInvoiceId;

    @Column(name = "PARENT_INVOICE_ITEM_SEQ_ID", length = 20)
    private String parentInvoiceItemSeqId;

    @Column(name = "UOM_ID", length = 20)
    private String uomId;

    @Column(name = "TAXABLE_FLAG", length = 1)
    private String taxableFlag;

    @Column(name = "QUANTITY", precision = 18, scale = 6)
    private BigDecimal quantity;

    @Column(name = "AMOUNT", precision = 18, scale = 3)
    private BigDecimal amount;

    @Column(name = "DESCRIPTION", length = 3000)
    private String description;

    @Column(name = "INVOICE_ITEM_CODE_POINT_ID", length = 20)
    private String invoiceItemCodePointId;

    @Column(name = "INVOICE_ITEM_CODE_ID", length = 20)
    private String invoiceItemCodeId;

    @Column(name = "INVOICE_ITEM_CODE_TYPE", length = 20)
    private String invoiceItemCodeType;

    @Column(name = "TAX_AUTH_PARTY_ID", length = 20)
    private String taxAuthPartyId;

    @Column(name = "TAX_AUTH_GEO_ID", length = 20)
    private String taxAuthGeoId;

    @Column(name = "TAX_AUTHORITY_RATE_SEQ_ID", length = 20)
    private String taxAuthorityRateSeqId;

    @Column(name = "SALES_OPPORTUNITY_ID", length = 20)
    private String salesOpportunityId;

    @Column(name = "DISCOUNT", length = 10)
    private String discount;

    @Column(name = "FIXED_AMOUNT", precision = 18, scale = 2)
    private BigDecimal fixedAmount;

    @Column(name = "PRODUCT_LIST_ID", length = 10)
    private String productListId;

    @Column(name = "STRIPE_PLATFORM_AMOUNT", precision = 18, scale = 2)
    private BigDecimal stripePlatformAmount;

    @Column(name = "PATIENT_TYPE", length = 10)
    private String patientType;

    @Column(name = "REMARKS", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "CATEGORY", length = 50)
    private String category;
}
