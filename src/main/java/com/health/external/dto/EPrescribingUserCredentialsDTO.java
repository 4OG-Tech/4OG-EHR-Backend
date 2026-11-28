package com.health.external.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EPrescribingUserCredentialsDTO {
    private String userName;
    private String pw;
    private String objectId;
}
