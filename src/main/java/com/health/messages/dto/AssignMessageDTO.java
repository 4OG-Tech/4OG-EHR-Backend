package com.health.messages.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignMessageDTO {
	private String messageAssignId;
    private String doctorPartyId; // PARTY_ID of the doctor
    private String notes;
    private String dataFrom;
}
