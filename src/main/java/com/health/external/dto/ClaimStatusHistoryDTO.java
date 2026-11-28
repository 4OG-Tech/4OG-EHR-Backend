package com.health.external.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClaimStatusHistoryDTO {
    private String claimStatusHistoryId;
    private String controlNumber;
    private String tradingPartnerClaimNumber;
    private String statusCodeValue;
    private LocalDate effectiveDate;
    private BigDecimal submittedAmount;
    private BigDecimal amountPaid;
}
