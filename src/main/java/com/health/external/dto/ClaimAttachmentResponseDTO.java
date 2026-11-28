package com.health.external.dto;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClaimAttachmentResponseDTO {
    private String claimAttachmentId;
    private String claimId;
    private String dataSourceId;
    private String partyIdFrom;
    private String partyIdTo;
    private String traceId;
    private String attachmentName;
    private String attachmentStatus;
    private Timestamp createdStamp;
    private Timestamp updatedStamp;

    // File content from MongoDB
    private byte[] fileContent;
    private String contentType;
    private long fileSize;
}
