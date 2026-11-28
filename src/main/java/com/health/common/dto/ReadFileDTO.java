package com.health.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReadFileDTO {
    private byte[] fileContent;
    private String fileName;
    private String contentType;
    private long fileSize;
    private String resourceId;
}