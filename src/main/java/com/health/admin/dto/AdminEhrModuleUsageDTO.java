package com.health.admin.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminEhrModuleUsageDTO {

    private String module;
    private Long totalUsage;
    private Long favs;
    private Long past;
    private Long unCoded;
    private Long icd10;
    private Long cvx;
    private Long snomed;
    private Long rxnorm;
    private Long cpt;
    private Long hcpcs;
    private Long loinc;
    private Long icd10Pcs;
    private Long hospCode;
}
