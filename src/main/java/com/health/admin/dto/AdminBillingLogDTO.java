package com.health.admin.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminBillingLogDTO {

    private String id;
    private String createdOn;
    private String billId;
    private String doctor;
    private String patient;
    private Double total;
    private Double paid;
}
