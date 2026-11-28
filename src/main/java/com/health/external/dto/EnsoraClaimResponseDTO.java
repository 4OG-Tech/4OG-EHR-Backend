package com.health.external.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class EnsoraClaimResponseDTO {
    
    // Payment Details
    private BigDecimal totalActualProviderPayment;
    private String paymentMethod;
    private String transactionEffectiveDate;
    private String paymentReferenceNumber;
    
    // Payer Information
    private String payerName;
    private String payerId;
    private String payerTaxId;
    
    // Payee Information
    private String payeeName;
    
    // Claim Information
    private String claimType;
    private BigDecimal totalClaimCharges;
    private BigDecimal paymentAmount;
    private BigDecimal patientResponsibility;
    private String claimReceivedDate;
    private String claimProcessDate;
    private String clearinghouseControlNumber;
    
    // Service Payments
    private List<ServicePaymentDTO> servicePayments;
    
    @Data
    public static class ServicePaymentDTO {
        private String procedureCode;
        private String description;
        private BigDecimal lineItemChargeAmount;
        private BigDecimal lineItemProviderPaymentAmount;
    }
}