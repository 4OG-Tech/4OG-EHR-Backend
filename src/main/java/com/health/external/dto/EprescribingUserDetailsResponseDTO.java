package com.health.external.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EprescribingUserDetailsResponseDTO {
	private String partyId;
    private String firstName;
    private String lastName;
    private String birthDate;
	private String countryCode;
    private String mobileNumber;
    private String userLoginId;
}
