package com.health.billing.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class HealthCareVisitBillingAssignDTO {
    private String healthCareVisitBillingAssignId;
    private String description;
    private BigDecimal quantity;
    private BigDecimal amount;
    private String dataFrom;
}
