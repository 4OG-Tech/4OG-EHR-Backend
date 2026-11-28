package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class PediatricsBasicInfoDTO {

	private String height;
	private String weight;
	private String headCircumference;
	private String bmi;
	private String age;
	
	// Additional fields can be added as needed
	private Double weightForAgeZScore;
	private Double heightForAgeZScore;
	private Double bmiForAgeZScore;
	private Double headCircumferenceForAgeZScore;
	private Double weightForHeightZscore;
}
