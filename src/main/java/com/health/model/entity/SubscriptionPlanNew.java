package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "subscription_plan_new" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@EqualsAndHashCode(callSuper = true) 
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "SUBSCRIPTION_PLAN_NEW")
public class SubscriptionPlanNew extends Auditable {

    /** Primary key representing the subscription plan ID */
    @Id
    @Column(name = "SUBSCRIPTION_PLAN_ID", length = 100, nullable = false)
    private String subscriptionPlanId;

    /** Name of the plan */
    @Column(name = "PLAN_NAME", length = 250, nullable = false)
    private String planName;

    /** Geographic country ID associated with the plan */
    @Column(name = "GEO_COUNTRY_ID", length = 250, nullable = false)
    private String geoCountryId;

    /** Amount for the subscription plan */
    @Column(name = "AMOUNT", length = 5, nullable = false)
    private String amount;

    /** Start date of the subscription plan */
    @Column(name = "FROM_DATE", length = 20)
    private String fromDate;

    /** End date of the subscription plan */
    @Column(name = "THRU_DATE", length = 20)
    private String thruDate;

    /** Currency code of the plan */
    @Column(name = "CURRENCY", length = 3, nullable = false)
    private String currency;

    /** Currency symbol of the plan */
    @Column(name = "CURRENCY_SYMBOL", length = 3, nullable = false)
    private String currencySymbol;

    /** Billing interval of the plan */
    @Column(name = "PLAN_INTERVAL", length = 250, nullable = false)
    private String planInterval;
    
    @Column(name = "SUBSCRIPTION_TYPE", length = 50, nullable = false)
    private String subscriptionType;

}
