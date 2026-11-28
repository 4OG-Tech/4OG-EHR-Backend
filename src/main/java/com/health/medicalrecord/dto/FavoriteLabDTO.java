package com.health.medicalrecord.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class FavoriteLabDTO {
	private List<String> labAssignIds;
	private String labAssignId;
	private String labId;
    private String description;
    private String notes;
    private String codeId;
    private String codeType;
    private String price;
    private String dataFrom;
    private List<String> labels;
}
