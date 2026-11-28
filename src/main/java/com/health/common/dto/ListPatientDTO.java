package com.health.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ListPatientDTO {
    private String uhid;
	private String name;
    private String email;
}
