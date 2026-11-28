package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUrlVerifyResponseDTO {
    private boolean status;
    private String message;
    private int statusCode;
}
