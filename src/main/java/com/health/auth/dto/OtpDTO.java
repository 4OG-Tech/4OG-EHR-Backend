package com.health.auth.dto;

import lombok.Data;

@Data
public class OtpDTO {
	
	private String mobileNumber;
	private String otp;
	private String mobileCountryCode;
	private String userLoginId;
	private String countryCode;
	private String geoLocation;

}
