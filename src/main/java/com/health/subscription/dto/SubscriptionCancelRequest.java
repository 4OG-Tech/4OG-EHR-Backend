package com.health.subscription.dto;

import java.util.List;

import lombok.Data;

@Data
public class SubscriptionCancelRequest {
	
	  private String partyId;
	  private String partyIdTo;
	  private String status;
	   private String name;
	    private String orgName;
	    private String userLoginId;
	    private String currentPlan;
	    private String planStatus;
	    private String expansiveReports;
	    private String userCount;
	    private String accountCreation;
	    private String extraReason;
	    private String reasonExpensive;
	    private String reasonProductExpectation;
	    private String reasonLackOfNewFeatures;
	    private String reasonSlowPerformance;
	    private String reasonPoorUserInterface;
	    private String reasonSecurityConcerns;
	    private String reasonLackOfSupport;
	    private List<String> partyIdList;

}
