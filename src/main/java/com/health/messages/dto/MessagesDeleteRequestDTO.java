package com.health.messages.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for handling message deletion requests.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessagesDeleteRequestDTO {
    private String action; // "delete" or "clear"
    private String partyId;
    private String messageType; // "inbox" or "sent"
    private List<String> messageIds;
}



