package com.health.laborder.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LabFileResponseDTO {
    private String fileName;        // filename
    private String fileType;        // contentType
    private String date;     // fromDate
    private byte[] fileContent;     // fileContent (64)
    private String resourceId;
    private String status; 

}

