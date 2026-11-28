package com.health.settings.dto;

import java.util.List;
import lombok.Data;

@Data
public class DeletePatientConsumptionDTO {
    private List<String> patientPartyIds;
}
