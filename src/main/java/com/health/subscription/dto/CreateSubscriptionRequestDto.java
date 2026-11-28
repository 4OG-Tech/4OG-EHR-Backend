package com.health.subscription.dto;

import lombok.Data;

@Data
public class CreateSubscriptionRequestDto {
    private String userLoginId;
    private String partyId;
    private String planInterval;
}

