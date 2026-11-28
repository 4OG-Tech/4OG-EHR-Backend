package com.health.model.entity;



import java.math.BigDecimal;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PRODUCT")
@EqualsAndHashCode(callSuper = true)
public class Product extends Auditable {

    @Id
    @Column(name = "PRODUCT_ID", nullable = false, length = 20)
    private String productId;

    @ManyToOne
    @JoinColumn(name = "MANUFACTURER_PARTY_ID", referencedColumnName = "PARTY_ID")
    private Party manufacturerParty;

    @Column(name = "INTRODUCTION_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date introductionDate;

    @Column(name = "RELEASE_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date releaseDate;

    @Column(name = "SUPPORT_DISCONTINUATION_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date supportDiscontinuationDate;

    @Column(name = "SALES_DISCONTINUATION_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date salesDiscontinuationDate;

    @Column(name = "SALES_DISC_WHEN_NOT_AVAIL", length = 1)
    private String salesDiscWhenNotAvail;

    @Column(name = "INTERNAL_NAME", length = 255)
    private String internalName;

    @Column(name = "BRAND_NAME", length = 100)
    private String brandName;

    @Column(name = "COMMENTS", length = 255)
    private String comments;

    @Column(name = "PRODUCT_NAME", length = 100)
    private String productName;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    @Lob
    @Column(name = "LONG_DESCRIPTION")
    private String longDescription;

    @Column(name = "PRICE_DETAIL_TEXT", length = 255)
    private String priceDetailText;

    @Column(name = "SMALL_IMAGE_URL", length = 255)
    private String smallImageUrl;

    @Column(name = "MEDIUM_IMAGE_URL", length = 255)
    private String mediumImageUrl;

    @Column(name = "LARGE_IMAGE_URL", length = 255)
    private String largeImageUrl;

    @Column(name = "DETAIL_IMAGE_URL", length = 255)
    private String detailImageUrl;

    @Column(name = "ORIGINAL_IMAGE_URL", length = 255)
    private String originalImageUrl;

    @Column(name = "DETAIL_SCREEN", length = 255)
    private String detailScreen;

    @Column(name = "INVENTORY_MESSAGE", length = 255)
    private String inventoryMessage;

    @Column(name = "REQUIRE_INVENTORY", length = 1)
    private String requireInventory;

    @Column(name = "QUANTITY_UOM_ID")
    private String quantityUomId;

    @Column(name = "QUANTITY_INCLUDED", precision = 18, scale = 6)
    private BigDecimal quantityIncluded;

    @Column(name = "PIECES_INCLUDED", precision = 20, scale = 0)
    private BigDecimal piecesIncluded;

    @Column(name = "REQUIRE_AMOUNT", length = 1)
    private String requireAmount;

    @Column(name = "FIXED_AMOUNT", precision = 18, scale = 2)
    private BigDecimal fixedAmount;  
    
    @Column(name = "AMOUNT_UOM_TYPE_ID")
    private String amountUomTypeID;
    
    @Column(name = "WEIGHT_UOM_ID")
    private String weightUomId;

    @Column(name = "WEIGHT", precision = 18, scale = 6)
    private BigDecimal weight;

    @Column(name = "PRODUCT_WEIGHT", precision = 18, scale = 6)
    private BigDecimal productWeight;

    @Column(name = "HEIGHT_UOM_ID")
    private String heightUomId;

    @Column(name = "PRODUCT_HEIGHT", precision = 18, scale = 6)
    private BigDecimal productHeight;

    @Column(name = "SHIPPING_HEIGHT", precision = 18, scale = 6)
    private BigDecimal shippingHeight;

    @Column(name = "WIDTH_UOM_ID")
    private String widthUomId;

    @Column(name = "PRODUCT_WIDTH", precision = 18, scale = 6)
    private BigDecimal productWidth;

    @Column(name = "SHIPPING_WIDTH", precision = 18, scale = 6)
    private BigDecimal shippingWidth;
    
    @Column(name = "DEPTH_UOM_ID")
    private String depthUomId;


    @Column(name = "PRODUCT_DEPTH", precision = 18, scale = 6)
    private BigDecimal productDepth;

    @Column(name = "SHIPPING_DEPTH", precision = 18, scale = 6)
    private BigDecimal shippingDepth;

    @Column(name = "DIAMETER_UOM_ID")
    private String diameterUomId;

    @Column(name = "PRODUCT_DIAMETER", precision = 18, scale = 6)
    private BigDecimal productDiameter;

    @Column(name = "PRODUCT_RATING", precision = 18, scale = 6)
    private BigDecimal productRating;

    @Column(name = "RETURNABLE", length = 1)
    private String returnable;

    @Column(name = "TAXABLE", length = 1)
    private String taxable;

    @Column(name = "CHARGE_SHIPPING", length = 1)
    private String chargeShipping;

    @Column(name = "AUTO_CREATE_KEYWORDS", length = 1)
    private String autoCreateKeywords;

    @Column(name = "INCLUDE_IN_PROMOTIONS", length = 1)
    private String includeInPromotions;

    @Column(name = "IS_VIRTUAL", length = 1)
    private String isVirtual;

    @Column(name = "IS_VARIANT", length = 1)
    private String isVariant;


    @ManyToOne
    @JoinColumn(name = "ORIGIN_GEO_ID", referencedColumnName ="GEO_ID")
    private Geo originGeo;


    @Column(name = "BILL_OF_MATERIAL_LEVEL", precision = 20, scale = 0)
    private BigDecimal billOfMaterialLevel;

    @Column(name = "RESERV_MAX_PERSONS", precision = 18, scale = 6)
    private BigDecimal reservMaxPersons;

    @Column(name = "RESERV2ND_P_P_PERC", precision = 18, scale = 6)
    private BigDecimal reserv2ndPPPerc;

    @Column(name = "RESERV_NTH_P_P_PERC", precision = 18, scale = 6)
    private BigDecimal reservNthPPPerc;

    @Column(name = "CONFIG_ID", length = 20)
    private String configId;

    @Column(name = "CREATED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdDate;
    
    @ManyToOne
    @JoinColumn(name = "CREATED_BY_USER_LOGIN", referencedColumnName = "USER_LOGIN_ID")
    private UserLogin createdByUserLogin;

    @Column(name = "LAST_MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastModifiedDate;

    @ManyToOne
    @JoinColumn(name = "LAST_MODIFIED_BY_USER_LOGIN", referencedColumnName = "USER_LOGIN_ID")
    private UserLogin lastModifiedByUserLogin;

    @Column(name = "IN_SHIPPING_BOX", length = 1)
    private String inShippingBox;


}