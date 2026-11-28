package com.health.subscription.dto;

import lombok.Data;

@Data
public class RegisteredCardResponseDTO {

	  private boolean status;
	    private String errorMessage;
	    private String customerId;
	    private String brand;
	    private String last4;
	    private Long expMonth;
	    private Long expYear;
	    private String checkStatus;
	
}
