package com.health.subscription.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubscriptionDetailsResponseDTO {

    private String planName;
    private Long subscribedOn;
    private Long planValidUpto;
    private String currencySymbol;
    private String amount;
    private String planInterval;
    private String subscriptionStatus;

}
