package com.health.external.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ClaimBillingSummaryGetDTO {

    private String claimId;
    private String providerId;
    private BigDecimal copay;
    private BigDecimal deductible;
    private BigDecimal coinsurance;
    private BigDecimal totalPaid;
    private BigDecimal totalCharges;
}
