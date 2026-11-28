package com.health.messages.dto;


import lombok.Data;

@Data
public class MessagesDTO{
	    private String messageId;
	    private String subject;
	    private String description;
	    private String fromDate;
	    private String requestStatus;
	    private String importStatus;
	    private String importVisitId;
	    private String prescriptionId;
	    private String oldPartyId;

	    private String userLoginId;
	    private String firstName;
	    private String lastName;
	    private String partyId;
	    private String isRead;
	    private String allowReply;
}


