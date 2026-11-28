package com.health.medicalrecord.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PharmacyOrderRequestPharmacistDTO {
	private String drugOrderId;
    private String visitId;
    private String drugId;
    private String partyId;
    private String deliveryId;
    private String fromDate;
    private String thruDate;
    private String patientName;
    private String userFullname;
    private String title;
    private String status;
    private String groupName;
    private String assigneId;
}
