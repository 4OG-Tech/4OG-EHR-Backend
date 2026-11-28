package com.health.auth.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

@SuppressWarnings("serial")
@Getter
@Builder
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class JwtBusinessModelDto implements Serializable {

	 @Schema(example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
	private final String accessToken;
	private final String refreshToken;
	private final LocalDateTime expiresAt;
}
