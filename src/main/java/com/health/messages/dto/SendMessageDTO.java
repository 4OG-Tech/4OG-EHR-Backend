package com.health.messages.dto;

import lombok.Data;

@Data
public class SendMessageDTO {

	private String email;
	private String message; // message description
	private String messageNotification;
	private String subject; // subject
	private String isRead;
	private String partyId;
	private String partyIdFrom; //sender
	private String partyIdTo; //receiver
	private String addFavourites; 
}
