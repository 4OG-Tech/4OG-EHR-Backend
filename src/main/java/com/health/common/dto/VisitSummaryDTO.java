package com.health.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VisitSummaryDTO {
    private String visitId;
    private String createdOn;
    private String updatedOn;
    private String doctorName;
    private String visitDescription;
    private String visitStatus;
}
