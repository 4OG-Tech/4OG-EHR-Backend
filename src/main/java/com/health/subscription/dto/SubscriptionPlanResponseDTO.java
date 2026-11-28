package com.health.subscription.dto;

public interface SubscriptionPlanResponseDTO {
    String getSubscriptionPlanId();
    String getPlanName();
    String getAmount();
    String getCurrency();
    String getPlanInterval();
    String getSubscriptionType();
}

