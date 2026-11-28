package com.health.auth.dto;

import lombok.Data;

@Data
public class PasswordDTO {
	
	private String partyId;
	private String userLoginId;
	private String password;
	private String passwordType;
	

}
