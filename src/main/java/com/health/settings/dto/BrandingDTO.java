package com.health.settings.dto;

import lombok.Data;

@Data
public class BrandingDTO {
	private String orgName;
	private Boolean showOrgNameToggle;
	private Boolean showOrgLogoToggle;
	private Boolean showLogoPrint;
}
