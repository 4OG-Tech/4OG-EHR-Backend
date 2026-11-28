package com.health.messages.dto;

import lombok.Data;

@Data
public class ClearMessagesRequestDTO {
    private String partyId;
    private String messageType; // "inbox" or "sent"
}
