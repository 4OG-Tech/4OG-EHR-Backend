package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "PAYMENT")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment extends Auditable{

    @Id
    @Column(name = "PAYMENT_ID", nullable = false, length = 20)
    private String paymentId;

    @Column(name = "PAYMENT_TYPE_ID", length = 20)
    private String paymentTypeId;

    @Column(name = "PAYMENT_METHOD_TYPE_ID", length = 20)
    private String paymentMethodTypeId;

    @Column(name = "PAYMENT_METHOD_ID", length = 20)
    private String paymentMethodId;

    @Column(name = "PAYMENT_GATEWAY_RESPONSE_ID", length = 20)
    private String paymentGatewayResponseId;

    @Column(name = "PAYMENT_PREFERENCE_ID", length = 20)
    private String paymentPreferenceId;

    @Column(name = "PARTY_ID_FROM", length = 20)
    private String partyIdFrom;

    @Column(name = "PARTY_ID_TO", length = 20)
    private String partyIdTo;

    @Column(name = "ROLE_TYPE_ID_TO", length = 20)
    private String roleTypeIdTo;

    @Column(name = "STATUS_ID", length = 20)
    private String statusId;

    @Column(name = "EFFECTIVE_DATE")
    private LocalDateTime effectiveDate;

    @Column(name = "PAYMENT_REF_NUM", length = 60)
    private String paymentRefNum;

    @Column(name = "AMOUNT", precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "CURRENCY_UOM_ID", length = 20)
    private String currencyUomId;

    @Column(name = "COMMENTS", length = 255)
    private String comments;

    @Column(name = "FIN_ACCOUNT_TRANS_ID", length = 20)
    private String finAccountTransId;

    @Column(name = "OVERRIDE_GL_ACCOUNT_ID", length = 20)
    private String overrideGlAccountId;

    @Column(name = "ACTUAL_CURRENCY_AMOUNT", precision = 18, scale = 2)
    private BigDecimal actualCurrencyAmount;

    @Column(name = "ACTUAL_CURRENCY_UOM_ID", length = 20)
    private String actualCurrencyUomId;

    @Column(name = "LAST_UPDATED_STAMP")
    private LocalDateTime lastUpdatedStamp;

    @Column(name = "LAST_UPDATED_TX_STAMP")
    private LocalDateTime lastUpdatedTxStamp;

    @Column(name = "CREATED_STAMP")
    private LocalDateTime createdStamp;

    @Column(name = "CREATED_TX_STAMP")
    private LocalDateTime createdTxStamp;

    @Column(name = "ELIGIBILITY", precision = 18, scale = 2)
    private BigDecimal eligibility;

    @Column(name = "INSURED_AMOUNT", precision = 18, scale = 2)
    private BigDecimal insuredAmount;

    @Column(name = "CLAIM_STATUS", length = 25)
    private String claimStatus;

    @Column(name = "INSURANCE", length = 200)
    private String insurance;

    @Column(name = "STRIPE_PAYMENT_URL", length = 1000)
    private String stripePaymentUrl;

    @Column(name = "STRIPE_AMOUNT", precision = 18, scale = 2)
    private BigDecimal stripeAmount;

    @Column(name = "STRIPE_PLATFORM_FEE", precision = 18, scale = 2)
    private BigDecimal stripePlatformFee;

    @Column(name = "STRIPE_RECEIPT_URL", length = 1000)
    private String stripeReceiptUrl;

    @Column(name = "STRIPE_EMAIL_NOITFY", length = 255)
    private String stripeEmailNotify;

    @Column(name = "STRIPE_LINK_CREATE_TIME", length = 255)
    private String stripeLinkCreateTime;

    @Column(name = "STRIPE_LINK_ID", length = 255)
    private String stripeLinkId;

    @Column(name = "PAYMENT_PAID", length = 255)
    private String paymentPaid;

    @Column(name = "STRIPE_ITEM_SEQ_ID", length = 255)
    private String stripeItemSeqId;
}
