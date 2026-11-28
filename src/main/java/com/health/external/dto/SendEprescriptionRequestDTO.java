package com.health.external.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SendEprescriptionRequestDTO {
    
    private String patientPartyId;
    private String address1;
    private LocalDate birthDate;
    private String city;
    private String firstName;
    private String gender;
    private String lastName;
    private String postalCode;
    private String primaryPhone;
    private String state;

}
