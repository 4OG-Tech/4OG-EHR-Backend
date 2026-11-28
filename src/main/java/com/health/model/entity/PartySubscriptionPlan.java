package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "party_subscription_plan" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@EqualsAndHashCode(callSuper = true) 
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_SUBSCRIPTION_PLAN")
public class PartySubscriptionPlan extends Auditable{

    /** Primary key representing the subscription plan ID */
    @Id
    @Column(name = "PARTY_SUBSCRIPTION_PLAN_ID", length = 20, nullable = false)
    private String partySubscriptionPlanId;

    /** ID of the party associated with the subscription */
    @Column(name = "PARTY_ID", length = 20, nullable = false, unique = true)
    private String partyId;

    /** Subscription plan ID */
    @Column(name = "SUBSCRIPTION_PLAN_ID", length = 250, nullable = false)
    private String subscriptionPlanId;

    /** Customer ID for USA users */
    @Column(name = "USA_USER_CUSTOMER_ID", length = 250)
    private String usaUserCustomerId;

    /** Payment subscription ID */
    @Column(name = "PAYMENT_SUBSCRIPTION_ID", length = 250, nullable = false)
    private String paymentSubscriptionId;

    /** Indicates if the user is new */
    @Column(name = "NEW_USER", length = 1, nullable = false)
    private String newUser;

    /** Subscription creation date */
    @Column(name = "CREATED_DATE", length = 20)
    private Long createdDate;

    /** Subscription start date */
    @Column(name = "FROM_DATE", length = 20)
    private Long fromDate;

    /** End date of the current cycle */
    @Column(name = "CURRENT_CYCLE_END", length = 20)
    private Long currentCycleEnd;

    /** Card ID for USA users */
    @Column(name = "USA_USER_CARD_ID", length = 250, nullable = false)
    private String usaUserCardId;

    /** Status of the subscription */
    @Column(name = "SUBSCRIPTION_STATUS", length = 250, nullable = false)
    private String subscriptionStatus;

    /** Billing information for the subscription */
    @Column(name = "SUBSCRIPTION_BILLING", length = 250, nullable = false)
    private String subscriptionBilling;

    /** Subscription data in text format */
    @Column(name = "SUBSCRIPTION_DATA", columnDefinition = "MEDIUMTEXT")
    private String subscriptionData;

    /** Webhooks time stamp for subscription updates */
    @Column(name = "WEB_HOOKS_TIME_STAMP", length = 255)
    private String webHooksTimeStamp;

    /** Count of lite actions performed */
    @Column(name = "LITE_ACTIONS_COUNT", length = 255)
    private String liteActionsCount;

    /** Indicates if payment due notifications are enabled */
    @Column(name = "PAYMENT_DUE_NOTIFICATION", length = 5)
    private String paymentDueNotification;

    /** Indicates if the user is privileged */
    @Column(name = "PRIVILEGED_USER", length = 2)
    private String privilegedUser;
}
