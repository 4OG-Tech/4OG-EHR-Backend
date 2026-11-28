package com.health.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.sql.Blob;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfileImgDTO {
    private Blob imageData;
    private String contentType;
    private String fileName;
    private long size;
}
