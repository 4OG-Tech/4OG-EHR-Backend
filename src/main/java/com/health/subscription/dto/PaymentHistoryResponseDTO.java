package com.health.subscription.dto;

import org.springframework.data.domain.Page;

import lombok.Data;

@Data
public class PaymentHistoryResponseDTO {
    private boolean status;
    private String errorMessage;
    private Page<InvoiceDTO> invoices;
    private int totalRecords;
}
