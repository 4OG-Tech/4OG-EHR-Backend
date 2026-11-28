package com.health.external.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EprescribingUserUpdateRequestDTO {
	private String partyId;
	private LocalDate birthDate;
	private String ssn;
    private String dea;
    private String npi;
    private String epcs;
}
