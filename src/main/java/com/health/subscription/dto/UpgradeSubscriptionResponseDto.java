package com.health.subscription.dto;

import lombok.Data;

@Data
public class UpgradeSubscriptionResponseDto {

	    private String subscriptionId;
		private String subscriptionStatus;
		private String subscriptionCycleEnd;
		private String plan;
	
	public UpgradeSubscriptionResponseDto(String subscriptionId, String subscriptionStatus, String subscriptionCycleEnd, String plan) {
		this.subscriptionId = subscriptionId;
		this.subscriptionStatus = subscriptionStatus;
		this.subscriptionCycleEnd = subscriptionCycleEnd;
		this.plan = plan;
	}
	
}
