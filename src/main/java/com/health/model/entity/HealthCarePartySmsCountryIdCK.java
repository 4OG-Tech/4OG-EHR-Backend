package com.health.model.entity;

import java.io.Serializable;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HealthCarePartySmsCountryIdCK implements Serializable {
    private String countryCode;
    private String subscriptionPlan;
}