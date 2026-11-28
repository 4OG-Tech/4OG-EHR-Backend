package com.health.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PasswordResult {
	
	private String partyId;
	private String partyIdTo;
	private String userLoginId;
	private String message;
	private String passwordType;
	

}
