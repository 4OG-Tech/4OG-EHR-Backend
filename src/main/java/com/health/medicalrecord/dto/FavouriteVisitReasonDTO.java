package com.health.medicalrecord.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FavouriteVisitReasonDTO {
	private List<String> visitReasonAssignIds;
	private String visitReasonAssignId;
    private String visitReason;
    private String visitType;
    private String visitTypeDesc;
    private String dataFrom;
    private List<String> labels;
}
