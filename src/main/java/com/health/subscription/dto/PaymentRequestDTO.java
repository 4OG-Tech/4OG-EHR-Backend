package com.health.subscription.dto;

import lombok.Data;

@Data
public class PaymentRequestDTO {
    

    private Long amount;
    private String currency;
    private String customer;
}
