package com.health.users.dto;

import lombok.Data;

@Data
public class PrivilegesDTO {

	private String action;
	private boolean patient;
	private boolean healthRecords;
	private boolean appointments;
	private boolean billing;
	private boolean messages;
	private boolean manageSettings;
	
}
