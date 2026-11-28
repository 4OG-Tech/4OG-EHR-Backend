package com.health.external.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LabOrderUserDetailsResponseDTO {
    private String partyId;
    private String firstName;
    private String lastName;
    private String userLoginId;
    private String npi;
}
