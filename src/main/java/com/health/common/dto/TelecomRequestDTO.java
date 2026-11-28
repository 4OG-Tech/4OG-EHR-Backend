package com.health.common.dto;

import lombok.Data;

@Data
public class TelecomRequestDTO {
    private String partyId;
    private String countryCode;
    private String mobileNumber;
    private String contactNumber;
}