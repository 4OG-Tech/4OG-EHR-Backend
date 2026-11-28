package com.health.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class PaymentResponseDTO {	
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
    private String stripeAmount;
    private String stripeCommission;
    private String payAndFinalize;
    private String partyIdTo;   
    private LocalDateTime fromDate;
    private String visitId;

}