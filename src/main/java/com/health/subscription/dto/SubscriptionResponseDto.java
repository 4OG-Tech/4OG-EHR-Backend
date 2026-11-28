package com.health.subscription.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubscriptionResponseDto {
    private boolean success;
    private String customerId;
    private String subscriptionId;
    private String errorMessage;

    public boolean isSuccess() {
        return success;
    }
}
