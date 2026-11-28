package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "feature_price" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@Entity
@Table(name = "FEATURE_PRICE")
public class FeaturePrice {

    /** Primary key referencing the feature */
    @Id
    @Column(name = "FEATURE_ID", length = 25, nullable = false)
    private String featureId;

    /** Primary key representing the geographic region */
    @Id
    @Column(name = "COUNTRY_GEO_ID", length = 5, nullable = false)
    private String countryGeoId;

    /** Price of the feature */
    @Column(name = "FEATURE_PRICE", length = 10, nullable = false)
    private String featurePricing;

    /** Currency symbol for the price */
    @Column(name = "CURRENCY_SYMBOL", length = 3, nullable = false)
    private String currencySymbol;

}
