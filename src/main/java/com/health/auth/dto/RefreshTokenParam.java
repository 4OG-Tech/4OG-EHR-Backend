package com.health.auth.dto;

import java.io.Serializable;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

@Getter
@Builder
@Jacksonized
@SuppressWarnings("serial")
public class RefreshTokenParam implements Serializable {
private final Long partyId;
	
	@NotBlank(message = "Refresh token must not be empty")
	private final String refreshToken;
}

