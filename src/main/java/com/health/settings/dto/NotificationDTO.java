package com.health.settings.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.health.common.dto.SmsLimitDTO;

import lombok.Data;

@Data
public class NotificationDTO {
	
	@JsonProperty("isEmailNotificationEnabled")
	private boolean isEmailNotificationEnabled;
	private String emailNotifications;
	private boolean patientCreation;
	
	@JsonProperty("isSmsNotificationEnabled")
	private boolean isSmsNotificationEnabled;
	private String smsNotifications;
	
	private String smsReminder;
	
	@JsonProperty("isMessageNotificationEnabled")
	private boolean isMessageNotificationEnabled;
	private String messageNotifications;
	
	@JsonProperty("pushNotificationEnabled")
	private boolean pushNotificationEnabled;
	
	@JsonProperty("editUserPermission")
	private boolean editUserPermission;
	
	private SmsLimitDTO smsLimit;
	
	@JsonProperty("onEhrCompleteNotify")
    private boolean onEhrCompleteNotify;
    
    @JsonProperty("onEhrCompleteNotifyPartyId")
    private String onEhrCompleteNotifyPartyId;
	
}
