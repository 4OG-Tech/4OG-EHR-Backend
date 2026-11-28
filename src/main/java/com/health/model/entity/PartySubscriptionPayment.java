package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "party_subscription_payment" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@EqualsAndHashCode(callSuper = true) 
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_SUBSCRIPTION_PAYMENT")
public class PartySubscriptionPayment extends Auditable {

    /** Primary key representing the subscription payment ID */
    @Id
    @Column(name = "PARTY_SUBSCRIPTION_PAYMENT_ID", length = 20, nullable = false)
    private String partySubscriptionPaymentId;

    /** ID of the party making the payment */
    @Column(name = "PARTY_ID_FROM", length = 20)
    private String partyIdFrom;

    /** ID of the party receiving the payment */
    @Column(name = "PARTY_ID_TO", length = 20)
    private String partyIdTo;

    /** Name of the subscription plan */
    @Column(name = "PLAN_NAME", length = 50)
    private String planName;

    /** Payment identifier */
    @Column(name = "PAYMENT_ID", length = 100)
    private String paymentId;

    /** Amount paid */
    @Column(name = "AMOUNT", length = 50)
    private String amount;

    /** Status of the payment */
    @Column(name = "PAYMENT_STATUS", length = 20)
    private String paymentStatus;

    /** Date of payment */
    @Column(name = "PAYMENT_DATE", length = 45)
    private String paymentDate;

    /** Subscription start date */
    @Column(name = "START_DATE", length = 45)
    private String startDate;

    /** Subscription end date */
    @Column(name = "END_DATE", length = 45)
    private String endDate;

    /** Currency type used for the payment */
    @Column(name = "CURRENCY_TYPE", length = 10)
    private String currencyType;

    /** Payment method used */
    @Column(name = "PAYMENT_METHOD", length = 100)
    private String paymentMethod;

    /** Transaction identifier */
    @Column(name = "TRANSACTION_ID", length = 50)
    private String transactionId;

    /** Invoice number associated with the payment */
    @Column(name = "INVOICE_NUMBER", length = 50)
    private String invoiceNumber;

    /** Receipt number for the transaction */
    @Column(name = "RECEPT_NUMBER", length = 50)
    private String receiptNumber;

}
