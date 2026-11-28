package com.health.messages.dto;

import com.health.common.dto.ProfileImgDTO;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.Transient;

@Data
@NoArgsConstructor // No-args constructor is required for JPA projections
public class MessageViewDTO {
    private String messageId;
    private String partyId;
    private String subject;
    private String description;
    private String fromDate;
    private String userLoginId;
    private String firstName;
    private String lastName;

    @Transient // Exclude from database queries
    private ProfileImgDTO profileImage;

    // Constructor matching the query result
    public MessageViewDTO(String messageId, String partyId, String subject, String description,
                          String fromDate, String userLoginId, String firstName, String lastName) {
        this.messageId = messageId;
        this.partyId = partyId;
        this.subject = subject;
        this.description = description;
        this.fromDate = fromDate;
        this.userLoginId = userLoginId;
        this.firstName = firstName;
        this.lastName = lastName;
    }
}
