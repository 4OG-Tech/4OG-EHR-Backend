package com.health.medicalrecord.dto;

import lombok.Data;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class HealthCareGoalsDTO {
    private String healthCareGoalId; 
    private String healthCareVisitId;
    private String partyId;
    private String fromDate;
    private String thruDate;
    private String description;
    private String addFavourites;
    private String isNew;
    private String createdStamp;
    private String lastUpdatedStamp;
    private String userFullName;
    private Set<String> labels;
    private List<String> goallabels;
}
