package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminPaymentHistoryDTO {
    private String invoiceId;
    private Long amountDue;
    private String currency;
    private Long amountPaid;
    private String description;
    private String planName;
    private String status;
    private String date;
    private Boolean paid;
    private String invoicePdf;
}
