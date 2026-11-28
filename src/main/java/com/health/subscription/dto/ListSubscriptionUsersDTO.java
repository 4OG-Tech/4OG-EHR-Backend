package com.health.subscription.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ListSubscriptionUsersDTO {
    private String partyId;
	private String name;
    private String email;
    private String createdOn;

}
