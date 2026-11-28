package com.health.subscription.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
@AllArgsConstructor
@Data
public class PaymentResponseDTO {
    private boolean status;
    private String clientSecret;
    private String paymentIntentId;
    private String paymentMethodId;
    private String errorMessage;
}