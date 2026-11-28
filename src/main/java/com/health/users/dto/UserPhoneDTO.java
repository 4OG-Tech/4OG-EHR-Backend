package com.health.users.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserPhoneDTO {
    private String primaryPhone;
    private String mobileCountryCode;
}
