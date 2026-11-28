package com.health.dashboard.dto;

public interface PatientDrugPrescriptionProjection {

	String getHealthCareDrugId();
    String getRxnorm();
    String getStrength();
    String getShortDescription();
    String getDrugName();
    String getDispQuantity();
    String getSigDirections();
}
