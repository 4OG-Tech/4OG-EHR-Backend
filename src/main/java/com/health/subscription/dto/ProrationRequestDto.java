package com.health.subscription.dto;

import lombok.Data;

@Data
public class ProrationRequestDto {

	    private String customerId;
	    private long currentPeriodStart;
	    private long currentPeriodEnd;
	    private long currentProrationDate;
	    private String interval;
	    private String plan;
	    private int amount;
	    private String subCountryCode;
	
}
