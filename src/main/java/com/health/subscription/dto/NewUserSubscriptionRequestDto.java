package com.health.subscription.dto;

import java.util.List;

import lombok.Data;

@Data
public class NewUserSubscriptionRequestDto {


	    private String planName;
	    private Long newQuantity;
	    private String partyId;
	    private String partyIdTo;
	    private String priceId;
	    private String oldSubscriptionId;
	    private List<String> partyIdList;
	
}
