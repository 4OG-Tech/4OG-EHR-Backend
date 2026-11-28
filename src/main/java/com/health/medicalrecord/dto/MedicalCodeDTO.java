package com.health.medicalrecord.dto;

public interface MedicalCodeDTO {
    String getCodeType();
    String getCodeId();
    String getDescription();
    String getPrice();
    String getProcedureCode();
    String getUnits();
    String getCtr();
    //Medication
    String getType();
    String getStrength();
    String getSigCode();
    String getDispQuantity();
    //Vaccine
    String getVaccineFullName();
    
}
