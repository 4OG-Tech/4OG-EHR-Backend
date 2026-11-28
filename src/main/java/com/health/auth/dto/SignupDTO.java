package com.health.auth.dto;

import lombok.Data;

@Data
public class SignupDTO {
	
	private String partyId;
	private String firstName;
    private String lastName;
    private String userLoginId;
    private String mobileNumber;
    private String continentName;
    private String continentCode; // country code
    private String countryCode; // mobile country code
    private String city;
    private String postalCode; // STATE_PROVINCE_GEO_ID
    private GeoLocation geoLocation;
    private String termsLink;
    private String termsVersion;

    @Data
    public static class GeoLocation {
        private String zip;
        private String country_code;
        private String city;
        private String ip;
        private String country_name;
        private String region_name;
        private TimeZone time_zone;
        private String region_code;

        @Data
        public static class TimeZone {
            private String id;
        }
    }

}