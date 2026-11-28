package com.health.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeoResponseDTO {
    
    private String geoId;
    private String geoName;
    private String geoCode;
    private String geoTypeId;
    private String description;
}
