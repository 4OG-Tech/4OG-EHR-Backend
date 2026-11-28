package com.health.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class FileUploadResponse {
    private String dataResourceId;
    private String fileName;
    private long fileSize;
    private String contentType;
    private String sha256Hash;
}