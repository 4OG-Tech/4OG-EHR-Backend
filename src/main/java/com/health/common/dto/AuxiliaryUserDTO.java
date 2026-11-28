package com.health.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuxiliaryUserDTO {
    private String partyId;
    private String name;
    private String mail;
    private String primaryPhone;
    private String countryCode;
    private String mobileCountry;
}
