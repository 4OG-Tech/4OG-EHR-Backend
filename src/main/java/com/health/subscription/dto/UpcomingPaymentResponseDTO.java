package com.health.subscription.dto;

import java.util.List;

import lombok.Data;

@Data
public class UpcomingPaymentResponseDTO {
    private boolean status;
    private String errorMessage;
    private List<UpcomingPaymentDTO> upcomingPayments;
}
