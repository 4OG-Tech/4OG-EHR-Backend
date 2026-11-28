package com.health.subscription.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubscriptionPlanDetailsDTO {
    private String currencySymbol;
    private String amount;
    private String planInterval;
    private String subscriptionType;
    
}