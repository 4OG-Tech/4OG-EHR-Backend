package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminEprescribingCredentialsRequestDTO {
    private String partyId;
    private String userName;
    private String pw;
    private String objectId;
    private String epcsPin;
}
