package com.health.auth.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TokenRequestDto {

	private String userLoginId;
    private String platform;
	
}
