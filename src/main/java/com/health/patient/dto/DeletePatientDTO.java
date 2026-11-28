package com.health.patient.dto;

import java.util.List;
import lombok.Data;

@Data
public class DeletePatientDTO {
	private String partyId;
    private List<String> patientPartyIds;
}
