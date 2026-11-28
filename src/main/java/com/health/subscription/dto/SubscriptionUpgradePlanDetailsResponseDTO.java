package com.health.subscription.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubscriptionUpgradePlanDetailsResponseDTO {
	
	private String orgName;
	private String orgDoctorName;
	private String orgUserCount;
	private String email;
	private List<SubscriptionPlanResponseDTO> allPlanList;

}
