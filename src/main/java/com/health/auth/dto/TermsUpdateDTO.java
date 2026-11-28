package com.health.auth.dto;

import lombok.Data;

@Data
public class TermsUpdateDTO {
    private String termsVersion;
    private String termsLink;
    private String city;
    private String postalcode;
    private SignupDTO.GeoLocation geoLocation;
}
