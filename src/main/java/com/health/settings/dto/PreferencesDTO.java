package com.health.settings.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.health.users.dto.UserSettingDTO;

import lombok.Data;

@Data
public class PreferencesDTO {
	@JsonProperty("patientFileUpload")
    private boolean patientFileUpload;
    private String autoLogout;
    private String dateFormat;
    private String language;
    private boolean medicationHistoryPrefill;
    private boolean showSymptomsHistoryList;
    private boolean showProblemsHistoryList;
    List<UserSettingDTO> userSetting;
}
