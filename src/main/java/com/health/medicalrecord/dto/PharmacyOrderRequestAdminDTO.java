package com.health.medicalrecord.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PharmacyOrderRequestAdminDTO {

    private String drugOrderId;
    private String visitId;
    private String drugId;
    private String deliveryId;
    private String fromDate;
    private String thruDate;
    private String fullName;
    private String userFullName;
    private String title;
    private String partyId;
    private String status;
    private String groupName;
    private String assigneId;
    private String pharmacyName;
    private BigDecimal totalTransactionAmount;  // added field for totalTransactionAmount from query
}


