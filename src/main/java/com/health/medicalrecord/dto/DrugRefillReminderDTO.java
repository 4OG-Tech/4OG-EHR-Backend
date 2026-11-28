package com.health.medicalrecord.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DrugRefillReminderDTO {
    private String firstName;
    private String lastName;
    private String healthCareDeliveryId;
    private String healthCareVisitId;
    private String partyId;
    private String refillsReminderDate1;
    private String refillsReminderDate2;
    private String refillsReminderDate3;
    private String refillsReminderDate4;
    private String refillsReminderDate5;
}
