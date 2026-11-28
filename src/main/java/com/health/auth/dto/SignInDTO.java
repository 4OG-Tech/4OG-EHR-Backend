package com.health.auth.dto;

import lombok.Data;

@Data
public class SignInDTO {
	
	private String userLoginId; //email id
	private String password;
	private String timeZone;
	private String ip;
	private String geoLocation;
}
