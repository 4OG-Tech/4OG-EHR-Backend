package com.health.medicalrecord.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DiabetesTrendDTO {

    private String month;
    private double fastingGlucose;
    private double postPrandialGlucose;
    private double hba1c;

}
