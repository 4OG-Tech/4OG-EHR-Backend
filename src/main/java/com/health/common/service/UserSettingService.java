package com.health.common.service;

import com.health.model.entity.UserSetting;
import com.health.model.entity.UserSettingIdCK;
import com.health.users.repository.UserLoginRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.repository.UserSettingRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserSettingService {

    private final UserSettingRepository repository;
    private final UserLoginRepository userLoginRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ResponseEntity<Map<String, String>> saveOrUpdateSettings(Map<String, String> settings) {
        return saveOrUpdateSettings(settings, null);
    }

    @Transactional
    public ResponseEntity<Map<String, String>> saveOrUpdateSettings(Map<String, String> settings, String partyId) {        
        if (settings == null || settings.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Settings cannot be empty"
            ));
        }
      
        String userLoginId = getUserLoginId(partyId);
        String doctorPartyId = getPartyId(partyId);

        if (doctorPartyId == null || doctorPartyId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "partyId is required"
            ));
        }

        try {
            settings.forEach((settingTypeId, settingValue) -> {
                UserSettingIdCK IdWithUserLoginId = new UserSettingIdCK(userLoginId, settingTypeId);
                UserSettingIdCK IdWithPartyId = new UserSettingIdCK(doctorPartyId, settingTypeId);

                boolean userLoginIdExists = repository.existsById(IdWithUserLoginId);
                boolean partyIdExists = repository.existsById(IdWithPartyId);

                if("doctor-schedule".equalsIgnoreCase(settingTypeId)) {
                    updateDoctorScheduleSetting(IdWithUserLoginId, settingValue, doctorPartyId);
                }else {
                    if (userLoginIdExists && partyIdExists) {                    
                        repository.deleteById(IdWithPartyId);
                        updateSetting(IdWithUserLoginId, settingValue, doctorPartyId);
                    } else if (userLoginIdExists) {                    
                        updateSetting(IdWithUserLoginId, settingValue, doctorPartyId);
                    } else if (partyIdExists) {                   
                        migrateSetting(IdWithPartyId, IdWithUserLoginId, settingValue, doctorPartyId);
                    } else {                  
                        createSetting(IdWithUserLoginId, settingValue, doctorPartyId);
                    }
                }
            });

            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Settings saved successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "status", "error",
                "message", "Failed to save settings: " + e.getMessage()
            ));
        }
    }
    
//    private void updateDoctorScheduleSetting(UserSettingIdCK id, String newValueJson, String partyId) {
//        
//        repository.findById(id).ifPresent(setting -> {
//            try {
//
//                // Add existing JSON into map from the column
//                Map<String, Object> existingValueMap = objectMapper.readValue(
//                    setting.getValue1(), new TypeReference<Map<String, Object>>() {}
//                );
//
//                // Add new JSON into map
//                Map<String, Object> newValueMap = objectMapper.readValue(
//                    newValueJson, new TypeReference<Map<String, Object>>() {}
//                );
//
//                // Merge both JSON into one map
//                existingValueMap.putAll(newValueMap);
//
//                //Convert back to string and save
//                String mergedJson = objectMapper.writeValueAsString(existingValueMap);
//                setting.setValue1(mergedJson);
//                setting.setPartyId(partyId);
//                repository.save(setting);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        });
//    }
    
   
    private void updateDoctorScheduleSetting(UserSettingIdCK id, String newValueJson, String partyId) {
        try {
            Optional<UserSetting> settingOpt = repository.findById(id);

            if (settingOpt.isPresent()) {
                UserSetting setting = settingOpt.get();

                // Parse existing JSON into map
                Map<String, Object> existingValueMap = objectMapper.readValue(
                    Optional.ofNullable(setting.getValue1()).orElse("{}"),
                    new TypeReference<Map<String, Object>>() {}
                );

                // Parse new JSON into map
                Map<String, Object> newValueMap = objectMapper.readValue(
                    newValueJson, new TypeReference<Map<String, Object>>() {}
                );

                // Remove keys from existing map if present in new map
//                for (String key : newValueMap.keySet()) {
//                    existingValueMap.remove(key);
//                }

                // Merge new values
                existingValueMap.putAll(newValueMap);

                // Convert to JSON and save
                String mergedJson = objectMapper.writeValueAsString(existingValueMap);
                setting.setValue1(mergedJson);
                setting.setPartyId(partyId);
                repository.save(setting);

            } else {
                // Insert new setting
                UserSetting newSetting = new UserSetting();
                newSetting.setId(id);
                newSetting.setValue1(newValueJson);
                newSetting.setPartyId(partyId);
                repository.save(newSetting);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    private void updateSetting(UserSettingIdCK id, String value, String partyId) {
        repository.findById(id).ifPresent(setting -> {
            setting.setValue1(value);
            setting.setPartyId(partyId);
            repository.save(setting);
        });
    }

    private void migrateSetting(UserSettingIdCK legacyId, UserSettingIdCK correctId, 
                              String value, String partyId) {
        repository.deleteById(legacyId);
        createSetting(correctId, value, partyId);
    }

    private void createSetting(UserSettingIdCK id, String value, String partyId) {
        UserSetting setting = new UserSetting();
        setting.setId(id);
        setting.setValue1(value);
        setting.setPartyId(partyId);
        repository.save(setting);
    }

    private String getUserLoginId(String partyId) {
        return Utils.isEmpty(partyId) 
            ? CurrentUserUtils.getUserLoginId() 
            : userLoginRepository.findOnlyUserLoginId(partyId);
    }

    private String getPartyId(String partyId) {
        return Utils.isEmpty(partyId) 
            ? CurrentUserUtils.getPartyId() 
            : partyId;
    }
    
    @Transactional
    public ResponseEntity<Map<String, String>> deleteNotificationUsersSettings(Map<String, String> settings, String partyId) {
        if (settings == null || settings.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Settings cannot be empty"
            ));
        }
        
        String userLoginId = getUserLoginId(partyId);
        String doctorPartyId = getPartyId(partyId);

        if (doctorPartyId == null || doctorPartyId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "partyId is required"
            ));
        }

        try {
            settings.forEach((settingTypeId, settingValue) -> {
                // Only process the specific notification party ID setting
                if ("on-ehr-complete-notify-party-id".equalsIgnoreCase(settingTypeId)) {
                    UserSettingIdCK idWithUserLoginId = new UserSettingIdCK(userLoginId, settingTypeId);
                    UserSettingIdCK idWithPartyId = new UserSettingIdCK(doctorPartyId, settingTypeId);
                    
                    // Delete both possible versions of the setting
                    if (repository.existsById(idWithUserLoginId)) {
                        repository.deleteById(idWithUserLoginId);
                    }
                    if (repository.existsById(idWithPartyId)) {
                        repository.deleteById(idWithPartyId);
                    }
                }
            });

            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Notification settings deleted successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "status", "error",
                "message", "Failed to delete notification settings: " + e.getMessage()
            ));
        }
    }
}