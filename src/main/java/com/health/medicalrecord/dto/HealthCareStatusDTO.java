package com.health.medicalrecord.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Data;
import java.util.List;

@JsonInclude(Include.NON_NULL)
@Data
public class HealthCareStatusDTO {
    private String partyId;
    private String visitId;
    private String statusId;
    private String moduleType;
    private String codeId;
    private String description;
    private String startDate;
    private String barthelScore;
    private String physicalNotes;
    private String mmseScore;
    private String mentalNotes;
    private String addFavourites; 
    private String statusAssignId;
    private String createdStamp;
    private String lastUpdatedStamp;
    private String userFullName;
    private Set<String> labels; 
    private List<String> stastuslabels;
}
