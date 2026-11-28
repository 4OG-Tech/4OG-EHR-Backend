package com.health.users.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ListUserDTO {
    private String partyId;
	private String name;
    private String role;
    private String eprescribingFormStatus;
    private String eLabFormStatus;
}