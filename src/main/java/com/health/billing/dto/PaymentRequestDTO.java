package com.health.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;


@Data
public class PaymentRequestDTO {	
    private String paymentId;
    private String description;
    private BigDecimal amount;
    private BigDecimal quantity;
    private String paymentApplicationId;
    private String partyIdFrom;    
    private String patientPartyId;
    private String roleTypeId;
    private String invoiceId;
    private String paymentMethodTypeId;
    private BigDecimal eligibility;   
    private BigDecimal insuredAmount;
    private String claimStatus;
    private String insurance;
    private BigDecimal stripeAmount;
    private BigDecimal stripeCommission;
    private String payAndFinalize;
    private String stripeEmailSend;
    private String partyIdTo;   
    private LocalDateTime fromDate;
    private String visitId;
    private String claimId;
}