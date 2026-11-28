package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;



/**
 * Entity class representing the Party Feature Price.
 * This entity maps to the PARTY_FEATURE_PRICE table.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_FEATURE_PRICE")
public class PartyFeaturePrice extends Auditable {

    @EmbeddedId
    private PartyFeaturePriceIdCK id;

    @Column(name = "FEATURE_SERVICE", length = 15, nullable = false)
    private String featureService;

    @Column(name = "FEATURE_STATUS", length = 10, nullable = false)
    private String featureStatus;

    @Column(name = "CURRENCY_CODE", length = 255)
    private String currencyCode;

    @Column(name = "CONNECT_ACCOUNT_ID", length = 255)
    private String connectAccountId;

    @ManyToOne
    @JoinColumns({
        @JoinColumn(name = "FEATURE_ID", referencedColumnName = "FEATURE_ID", insertable = false, updatable = false),
        @JoinColumn(name = "COUNTRY_GEO_ID", referencedColumnName = "COUNTRY_GEO_ID", insertable = false, updatable = false)
    })
    private FeaturePrice featurePrice;
}
