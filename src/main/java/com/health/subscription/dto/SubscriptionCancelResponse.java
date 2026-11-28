package com.health.subscription.dto;

import lombok.Data;

@Data
public class SubscriptionCancelResponse {
	
	private boolean status;
    private String message;
    
    public SubscriptionCancelResponse(boolean status, String message) {
        this.status = status;
        this.message = message;
    }

}
