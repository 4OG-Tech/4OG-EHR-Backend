package com.health.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GeoCountryTeleDTO {
	
	private String geoCode;
    private String geoName;
    private String geoTypeId;
    private String countryCode;
    private String teleCode;
    private String geoId;

}
