package com.health.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SignupResponseDTO {
    private String userLoginId;
    private String message;
    private String applicationId;
}
