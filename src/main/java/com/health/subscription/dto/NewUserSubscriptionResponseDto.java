package com.health.subscription.dto;

import lombok.Data;

@Data
public class NewUserSubscriptionResponseDto {

	private boolean status;
    private String message;
	

	    public NewUserSubscriptionResponseDto(boolean status, String message) {
	        this.status = status;
	        this.message = message;
	    }

	

	
}
