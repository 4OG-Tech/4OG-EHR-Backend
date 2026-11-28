package com.health.laborder.dto;

import java.util.List;

import lombok.Data;

@Data
public class LabOrderListForAdminAndLabTechnicianDTO {
	private String labId;
    private String orderId;
    private String orderDate;
    private String deliveryDate;
    private String organizationName;
    private String doctorName;
    private String patientName;
    private String ehrId;
    private String loincNum;
    private String description;
    private String status;
    private String labName;
    private boolean isFile;
    private List<String> labels;
}
