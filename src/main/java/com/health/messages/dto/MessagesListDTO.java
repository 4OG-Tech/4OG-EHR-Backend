package com.health.messages.dto;

import lombok.Data;

@Data
public class MessagesListDTO {
    private String messageId;
    private String subject;
    private String partyId;
    private String fromDate;
    private String fromTime;
    private String description;
    private String importStatus;
    private String importVisitId;
    private String oldPartyId;
    private String userLoginId;
    private String isRead;
    private String firstName;
    private String lastName;
    private String allowReply;
    private String requestStatus;
    private String prescriptionId;
}
