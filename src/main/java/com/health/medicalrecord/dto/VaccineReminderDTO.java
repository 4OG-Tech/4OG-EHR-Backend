package com.health.medicalrecord.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VaccineReminderDTO {

    private String firstName;
    private String lastName;
    private String partyId;
    private String doctorPartyId;
    private LocalDateTime reminderDate;

}
