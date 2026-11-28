package com.health.messages.dto;

public interface SentMessagesDTO {
	String getMessageId();
    String getSubject();
    String getPartyId();
    String getFromDate();
    String getFromTime();
    String getDescription();
    String getUserLoginId();
    String getFirstName();
    String getLastName();
}
