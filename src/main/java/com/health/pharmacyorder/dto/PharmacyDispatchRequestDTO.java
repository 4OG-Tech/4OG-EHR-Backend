package com.health.pharmacyorder.dto;

import lombok.Data;
import java.util.List;

@Data
public class PharmacyDispatchRequestDTO {
    private String amount;
    private String orderId;
    private String status;
    private List<Long> deliveryIds;
}
