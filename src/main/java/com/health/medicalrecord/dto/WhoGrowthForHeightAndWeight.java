package com.health.medicalrecord.dto;

import java.math.BigDecimal;

public interface WhoGrowthForHeightAndWeight {
	BigDecimal getHeightCm();
    BigDecimal getPatientWeightKg();
    BigDecimal getWhoMedianWeightKg();
}
