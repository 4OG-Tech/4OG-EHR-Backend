package com.health.settings.service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.health.auth.service.UserCacheService;
import com.health.common.dto.ReadFileDTO;
import com.health.common.repository.DataResourceRepository;
import com.health.common.repository.PartyImageDataResourceRepository;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.common.repository.PartyRoleRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.repository.UserSettingRepository;
import com.health.common.service.AsyncMongoService;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.MongoDBService;
import com.health.common.service.UserSettingService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.messages.dto.SendMessageDTO;
import com.health.messages.service.MessagesService;
import com.health.model.entity.DataResource;
import com.health.model.entity.PartyImageDataResource;
import com.health.model.entity.PartyImageDataResourceIdCK;
import com.health.model.entity.Person;
import com.health.model.entity.UserSetting;
import com.health.model.entity.UserSettingIdCK;
import com.health.settings.dto.BrandingDTO;
import com.health.settings.dto.NotificationDTO;
import com.health.settings.dto.PreferencesDTO;
import com.health.users.repository.PartyGroupRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettingsService {

    private final UserSettingService userSettingService;
    private final CommonService commonService;
    private final MongoDBService mongoDBService;
    private final AsyncMongoService asyncMongoService;
    private final UserCacheService userCacheService;
    private final HealthCareAuditService auditService;
    private final MessagesService messagesService;
   
    private final PersonRepository personRepository;
    private final PartyRelationshipRepository partyRelationshipRepository;
    private final PartyImageDataResourceRepository partyImageDataResourceRepository;
    private final DataResourceRepository dataResourceRepository;
    private final UserSettingRepository userSettingRepository;
    private final PartyGroupRepository partyGroupRepository;
    private final PartyRoleRepository partyRoleRepository;
    
    private static final Set<Integer> ALLOWED_LOGOUT_VALUES = Set.of(0, 30, 60, 120, 240, 480, 1440);
    private static final Set<String> ALLOWED_DATE_FORMATS = Set.of(
    		"yyyy/MM/dd", "dd/MM/yyyy", "MM/dd/yyyy",    		
    		"yyyy-MM-dd", "dd-MM-yyyy", "MM-dd-yyyy",
    		"yyyy.MM.dd", "dd.MM.yyyy", "MM.dd.yyyy"
    		
    		);
	private static final String MODULE_NAME = "Settings";
	private static final String CAPTION_ENABLE = "caption_enable";
	private static final String SHOW_LOGO_PRINT = "show_logo_print";

    public PreferencesDTO getPreferences() {
    	PreferencesDTO preferencesDTO = new PreferencesDTO();
    	
    	String partyId = CurrentUserUtils.getPartyId();
    	
    	String  patientFileUpload = userSettingRepository.findByPartyIdAndSettingTypeId(partyId,"patient_fileUpload");
    	preferencesDTO.setPatientFileUpload("1".equals(patientFileUpload));
    	String  dateFormat = userSettingRepository.findByPartyIdAndSettingTypeId(partyId,"date-format");
    	preferencesDTO.setDateFormat(Utils.isEmpty(dateFormat)? AppConstants.DATE_FORMAT : dateFormat);
    	String  autoLogOut = userSettingRepository.findByPartyIdAndSettingTypeId(partyId,"auto-logout-time");
    	preferencesDTO.setAutoLogout(autoLogOut);
    	String language =personRepository.findLanguage(partyId);
    	preferencesDTO.setLanguage(language);
    	String medicationHistoryPrefill = userSettingRepository.findByPartyIdAndSettingTypeId(partyId,"medication-history-prefill");
    	String showSymptomsHistoryList = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, "show-symptoms-history-list");
    	String showProblemsHistoryList = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, "show-problems-history-list");
    	preferencesDTO.setMedicationHistoryPrefill("1".equals(medicationHistoryPrefill));  
    	preferencesDTO.setShowSymptomsHistoryList("1".equals(showSymptomsHistoryList));
    	preferencesDTO.setShowProblemsHistoryList("1".equals(showProblemsHistoryList));
    	
    	return preferencesDTO;
    }
    
    @Transactional
    public ResponseEntity<Object> savePreferences(PreferencesDTO preferencesDTO) {
        if (preferencesDTO == null) {
            throw new IllegalArgumentException("Preferences data must not be null");
        }

        if (preferencesDTO.isPatientFileUpload()) {
            patientFileUploadAccess(preferencesDTO.isPatientFileUpload());
        }

        if (!Utils.isEmpty(preferencesDTO.getAutoLogout())) {
            setAutoLogOutTime(preferencesDTO.getAutoLogout());
        }

        if (!Utils.isEmpty(preferencesDTO.getDateFormat())) {
            setDateFormat(preferencesDTO.getDateFormat());
        }

        if (!Utils.isEmpty(preferencesDTO.getLanguage())) {
            setLanguage(preferencesDTO.getLanguage());
        }
        
        if(!Utils.isEmpty(preferencesDTO.isMedicationHistoryPrefill())) {
        	setMedicationHistoryPrefil(preferencesDTO.isMedicationHistoryPrefill());
        }
        
        if(!Utils.isEmpty(preferencesDTO.isShowSymptomsHistoryList())) {
        	setSymptomsHistoryList(preferencesDTO.isShowSymptomsHistoryList());
        }
        
        if(!Utils.isEmpty(preferencesDTO.isShowProblemsHistoryList())) {
        	setProblemsHistoryList(preferencesDTO.isShowProblemsHistoryList());
        }

        String partyId = CurrentUserUtils.getPartyId();
        String description = CurrentUserUtils.getFullName() +" edited their settings preferences. KDID("+ partyId + ")" ;
        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Update", partyId,partyId, description);

        return ResponseDTO.gsonResponse(ResponseDTO.success(preferencesDTO, ResponseMessage.UPDATE_SUCCESS));
    }

    @Transactional
    public ResponseEntity<Object> resetAllSettings() {
        setDateFormat(AppConstants.DATE_FORMAT);
        setAutoLogOutTime("30");
        patientFileUploadAccess(false);
        setLanguage("English");
        resetEhrModule();
        PreferencesDTO preferencesDTO = new PreferencesDTO();
        preferencesDTO.setDateFormat(AppConstants.DATE_FORMAT);
        preferencesDTO.setAutoLogout("30");
        preferencesDTO.setLanguage("English");
        preferencesDTO.setPatientFileUpload(false);
        preferencesDTO.setUserSetting(userSettingRepository.findSettingTypeIdAndValue1ByPatientPartyId(CurrentUserUtils.getPartyId()));
        
        resetAllUserSettings();
        
        //Audit Log
        String partyId = CurrentUserUtils.getPartyId();
        String description = CurrentUserUtils.getFullName() +" reseted their settings. KDID("+ partyId + ")" ;
        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Update", partyId,partyId, description);
        return ResponseDTO.gsonResponse(ResponseDTO.success(preferencesDTO, ResponseMessage.UPDATE_SUCCESS));
    }
    
    private void setDateFormat(String dateFormat) {
        if (Utils.isEmpty(dateFormat) || !ALLOWED_DATE_FORMATS.contains(dateFormat)) {
            throw new IllegalArgumentException("Invalid date format: " + dateFormat);
        }
        userSettingService.saveOrUpdateSettings(Map.of("date-format", dateFormat));
        userCacheService.updateUserCacheData(CurrentUserUtils.getUserLoginId(), data -> data.setDateFormat(dateFormat));
    }

    private void setAutoLogOutTime(String logoutTime) {
        if (Utils.isEmpty(logoutTime)) {
            throw new IllegalArgumentException("Logout time cannot be empty.");
        }

        Integer logoutTimeValue;
        try {
            logoutTimeValue = Integer.parseInt(logoutTime);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Logout time must be a valid number.");
        }

        if (!ALLOWED_LOGOUT_VALUES.contains(logoutTimeValue)) {
            throw new IllegalArgumentException("Invalid logout time: " + logoutTime);
        }

        userSettingService.saveOrUpdateSettings(Map.of("auto-logout-time", logoutTimeValue.toString()));
    }
    
    private void setMedicationHistoryPrefil(boolean medicationHistoryPrefil) {
        if (Utils.isEmpty(medicationHistoryPrefil)) {
            throw new IllegalArgumentException("Medication History Prefil cannot be empty.");
        }
        
        userSettingService.saveOrUpdateSettings(Map.of("medication-history-prefill", medicationHistoryPrefil ? "1" : "0"));
    }
    
    private void setSymptomsHistoryList(boolean showSymptomsHistoryList) {
		if (Utils.isEmpty(showSymptomsHistoryList)) {
			throw new IllegalArgumentException("Symptoms History List cannot be empty.");
		}

		userSettingService.saveOrUpdateSettings(Map.of("show-symptoms-history-list", showSymptomsHistoryList ? "1" : "0"));
	}

    private void setProblemsHistoryList(boolean showProblemsHistoryList) {
    	if (Utils.isEmpty(showProblemsHistoryList)) {
    		throw new IllegalArgumentException("Problems History List cannot be empty.");
    	}
    	userSettingService.saveOrUpdateSettings(Map.of("show-problems-history-list", showProblemsHistoryList ? "1" : "0"));
    }
    
    private void patientFileUploadAccess(boolean status) {
        userSettingService.saveOrUpdateSettings(Map.of("patient_fileUpload", status ? "1" : "0"));
    }

    private void setLanguage(String language) {
        if (Utils.isEmpty(language)) {
            throw new IllegalArgumentException("Language must not be null or empty");
        }

        Optional<Person> optionalPerson = personRepository.findById(CurrentUserUtils.getPartyId());
        optionalPerson.ifPresent(person -> {
            person.setPreferLanguage(language);
            personRepository.save(person);
        });
    }
    
    private void resetEhrModule() {
    	Set<String> enabledKeys = new HashSet<>(Arrays.asList(
        		"vital", "allergy", "social-history", "family-health",
                "visit-reason", "diagnosis", "test-order", "drug", "symptom",
                "procedure", "delivery-note", "physical-examination", "custom-form",
                "vaccine", "attachFile", "inpatient","directives", "amendment",
                "diabetes", "dermatology", "cardiology", "alert",
                "physiotherapy", "orthopedics", "neurology", "ophthalmology",
                "dental", "pastClinicalHistory", "otolaryngology", "urology",
                "gynecology", "pulmonology", "pediatrics", "oncology",
                "gastroenterology","ros"
            ));

            List<String> allKeys = Arrays.asList(
                "vital", "allergy", "social-history", "family-health",
                "visit-reason", "diagnosis", "test-order", "drug", "symptom",
                "procedure", "delivery-note", "physical-examination", "custom-form",
                "vaccine", "attachFile", "inpatient", "refer", "goals",
                "implantable-devices", "directives", "amendment", "alert",
                "status-module", "diabetes", "dermatology", "cardiology",
                "physiotherapy", "orthopedics", "neurology", "ophthalmology",
                "dental", "pastClinicalHistory", "otolaryngology", "urology",
                "gynecology", "pulmonology", "pediatrics", "oncology",
                "gastroenterology","ros"
            );

            Map<String, String> defaultSettings = new HashMap<>();
            for (String key : allKeys) {
                defaultSettings.put(key, enabledKeys.contains(key) ? "1" : "0");
            }

            userSettingService.saveOrUpdateSettings(defaultSettings);

    }
    
    @Transactional
    public ResponseEntity<Object> saveNotification(NotificationDTO notificationDTO) {
    	
    	settingNotificationUpdated(notificationDTO);
    	setEmailNotification(notificationDTO.isEmailNotificationEnabled(), notificationDTO.getEmailNotifications());
    	setSMSNotification(notificationDTO.isSmsNotificationEnabled(), notificationDTO);
    	setMessNotification(notificationDTO.isMessageNotificationEnabled(),notificationDTO.getMessageNotifications());
    	isPreferenceEditableByUser(notificationDTO.isEditUserPermission());
    	setPushNotificationEnabled(notificationDTO.isPushNotificationEnabled());
    	setPatientCreationNotification(notificationDTO.isEmailNotificationEnabled(),notificationDTO.isPatientCreation());
    	setEhrCompletedUserNotification(notificationDTO.isOnEhrCompleteNotify(),notificationDTO.getOnEhrCompleteNotifyPartyId());
    	
    	 //Audit Log
        String partyId = CurrentUserUtils.getPartyId();
        String description = CurrentUserUtils.getFullName() +" edited their notifications settings. KDID("+ partyId + ")" ;
        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Update", partyId,partyId, description);
    	return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
    }
   

	public NotificationDTO getNotification() {
        String partyId = CurrentUserUtils.getPartyId();

        // Fetching user settings
        String emailPref = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, "EmailPref:");
        String smsPref = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, "smsPref:");
        String messPref = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, "messPref:");
        String editUserPermission = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, "edit_user_permission");
        String pushNotification = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, "to_push_notify");
        String patientCreation = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, "patient-create");
        String onEhrCompleteNotify = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, "on-ehr-complete-notify");
        String onEhrCompleteNotifyPartyId = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, "on-ehr-complete-notify-party-id");

        // Initialize DTO
        NotificationDTO dto = new NotificationDTO();

        // Handle person retrieval safely
        Optional<Person> optionalPerson = personRepository.findById(partyId);
        if (optionalPerson.isPresent()) {
            Person person = optionalPerson.get();
            dto.setEmailNotificationEnabled("Y".equalsIgnoreCase(person.getEmailNotifications()));
            dto.setSmsNotificationEnabled("Y".equalsIgnoreCase(person.getTextNotifications()));
            dto.setMessageNotificationEnabled("Y".equalsIgnoreCase(person.getMessNotifications()));
            dto.setSmsReminder(person.getReminderSmsInterval());
            dto.setOnEhrCompleteNotify(Boolean.parseBoolean(onEhrCompleteNotify));
            dto.setOnEhrCompleteNotifyPartyId(onEhrCompleteNotifyPartyId);
        } else {
            // Optional: Log warning or handle the case when Person is not found
            dto.setEmailNotificationEnabled(false);
            dto.setSmsNotificationEnabled(false);
            dto.setMessageNotificationEnabled(false);
            dto.setSmsReminder(null); // Or default value
            dto.setOnEhrCompleteNotify(false);
            dto.setOnEhrCompleteNotifyPartyId(null);
        }

        // Set preferences from user settings
        dto.setEmailNotifications(emailPref);
        dto.setSmsNotifications(smsPref);
        dto.setMessageNotifications(messPref);
        dto.setPatientCreation(Boolean.parseBoolean(patientCreation));

        // Handle Boolean parsing safely
        dto.setEditUserPermission(Boolean.parseBoolean(editUserPermission));
        dto.setPushNotificationEnabled(Boolean.parseBoolean(pushNotification));
        dto.setSmsLimit(commonService.getSMSUsage());

        return dto;
    }
    
//        personRepository.findById(CurrentUserUtils.getPartyId()).ifPresent(person -> {
//            person.setEmailNotifications(status ? "Y" : "N");
//            personRepository.save(person);
//        });
    private void setEmailNotification(boolean status, String emailPref) {
        // Update all related persons' email settings
        List<String> partyList = partyRelationshipRepository.findByPartyIdFrom(CurrentUserUtils.getParentId());
        for (String partyIdTo : partyList) {
            personRepository.findById(partyIdTo).ifPresent(person -> {
                person.setEmailNotifications(status ? "Y" : "N");
                personRepository.save(person);
            });
         // Save user setting
         userSettingService.saveOrUpdateSettings(Map.of("EmailPref:", emailPref),partyIdTo);
        }
    }
    
    private void setPatientCreationNotification(boolean status, boolean emailPref) {
        // Update all related persons' email settings
        List<String> partyList = partyRelationshipRepository.findByPartyIdFrom(CurrentUserUtils.getParentId());
        for (String partyIdTo : partyList) {
            personRepository.findById(partyIdTo).ifPresent(person -> {
                person.setEmailNotifications(status ? "Y" : "N");
                personRepository.save(person);
            });
         // Save user setting
         userSettingService.saveOrUpdateSettings(Map.of("patient-create", emailPref ? "true" : "false" ),partyIdTo);
        }
    }


    private void setSMSNotification(boolean status, NotificationDTO notificationDTO) {
        //String currentPartyId = CurrentUserUtils.getPartyId();

        // Update all related persons' SMS settings
        List<String> partyList = partyRelationshipRepository.findByPartyIdFrom(CurrentUserUtils.getParentId());
        for (String partyIdTo : partyList) {
            personRepository.findById(partyIdTo).ifPresent(person -> {
                person.setTextNotifications(status ? "Y" : "N");
                person.setReminderSmsInterval(notificationDTO.getSmsReminder());
                personRepository.save(person);
            });
         // Save user setting
          userSettingService.saveOrUpdateSettings(Map.of("smsPref:", notificationDTO.getSmsNotifications()),partyIdTo);
        }

		/*
		 * // Prepare internal message String role =
		 * partyRoleRepository.findRoleByPartyId(currentPartyId); String partyIdFrom =
		 * currentPartyId;
		 * 
		 * String description = ""; if (AppConstants.OWNER_ROLE.equals(role)) {
		 * description += "Owner "; } else if (AppConstants.ADMIN_ROLE.equals(role)) {
		 * description += "Admin "; } else { description += "User "; }
		 * 
		 * description += "has updated the SMS notification to " + (status ? "ON" :
		 * "OFF");
		 * 
		 * // Send message to relevant admins (exclude self if needed) List<String>
		 * adminUserIds =
		 * partyRelationshipRepository.findPartyIdsByOwnerAndAdmin(CurrentUserUtils.
		 * getGrandParentId()); Set<String> notifiedAdmins = new HashSet<>();
		 * 
		 * for (String adminId : adminUserIds) { // Avoid sending to self unless the
		 * current user is also the parent if (!adminId.equals(currentPartyId) ||
		 * CurrentUserUtils.getParentId().equals(currentPartyId)) { if
		 * (!notifiedAdmins.contains(adminId)) { SendMessageDTO message = new
		 * SendMessageDTO(); message.setPartyIdFrom(partyIdFrom);
		 * message.setPartyIdTo(adminId);
		 * message.setSubject("SMS Notification Setting Updated");
		 * message.setMessage(description); messagesService.saveMessage(message);
		 * 
		 * notifiedAdmins.add(adminId); // Prevent sending twice } } }
		 */
    }

    
    private void setMessNotification(boolean status,String messPref) {
    	
    	List <String> partyIdtoList =   partyRelationshipRepository.findPartyIdToByPartyIdAndRoleTypeNot(CurrentUserUtils.getParentId(), AppConstants.PATIENT_ROLE);
    	
    	for(String partyIdTo : partyIdtoList) {
    		Optional <Person> optionPerson = personRepository.findById(partyIdTo);
    		if(optionPerson.isPresent()) {
    			Person person = optionPerson.get();
    			person.setMessNotifications( status ? "Y" : "N");
    			personRepository.save(person);
    		}
    		userSettingService.saveOrUpdateSettings(Map.of("messPref:", messPref),partyIdTo);
    	}

    }
    
    private void settingNotificationUpdated(NotificationDTO notificationDTO) {
        String currentPartyId = CurrentUserUtils.getPartyId();
        String role = partyRoleRepository.findRoleByPartyId(currentPartyId);
        //String partyIdFrom = currentPartyId;

        String roleDesc = "";
        if (AppConstants.OWNER_ROLES.contains(role)) {
            roleDesc = "owner";
        } else if (AppConstants.ADMIN_ROLE.equals(role)) {
            roleDesc = "admin";
        } else {
            roleDesc = "user";
        }

        StringBuilder descriptionBuilder = new StringBuilder();
        descriptionBuilder.append("Notification settings have been updated by the ")
                          .append(roleDesc)
                          .append(".</br>");

        String emailStatus = notificationDTO.isEmailNotificationEnabled() ? "Y" : "N";
        String smsStatus = notificationDTO.isSmsNotificationEnabled() ? "Y" : "N";

        boolean statusChanged = false;

        Optional<Person> optionalPerson = personRepository.findById(CurrentUserUtils.getGrandParentId());
        if (optionalPerson.isPresent()) {
            Person person = optionalPerson.get();

            if (!Objects.equals(person.getEmailNotifications(), emailStatus)) {
                descriptionBuilder.append("<b>Email: </b>").append( notificationDTO.isEmailNotificationEnabled() ? "ON" : "OFF").append("</br>");
                statusChanged = true;
            }

            if (!Objects.equals(person.getTextNotifications(), smsStatus)) {
                descriptionBuilder.append("<b>SMS: </b>").append( notificationDTO.isSmsNotificationEnabled() ? "ON" : "OFF").append("</br>");
                statusChanged = true;
            }
        }

        if (statusChanged) {
            List<String> adminUserIds = partyRelationshipRepository.findPartyIdsByOwnerAndAdmin(CurrentUserUtils.getGrandParentId());
            
            for (String adminId : adminUserIds) {
                if (!adminId.equals(currentPartyId)) {
                    SendMessageDTO message = new SendMessageDTO();
                    message.setPartyIdFrom(currentPartyId);
                    message.setPartyIdTo(adminId);
                    message.setSubject("Notification Setting Updated");
                    message.setMessage(descriptionBuilder.toString());
                    messagesService.saveMessage(message);
                }
            }
        }
    }
    
    private void isPreferenceEditableByUser(boolean status) {
    	
    	userSettingService.saveOrUpdateSettings(Map.of("edit_user_permission", status ? "true" : "false"));
    }
    
    
    private void setPushNotificationEnabled(boolean status) {
    	userSettingService.saveOrUpdateSettings(Map.of("to_push_notify", status ? "true" : "false"));
    }
    
    @Transactional
    private void setEhrCompletedUserNotification(boolean onEhrCompleteNotify, String onEhrCompleteNotifyPartyId) {
    	userSettingService.saveOrUpdateSettings(Map.of("on-ehr-complete-notify", onEhrCompleteNotify ? "true" : "false"),CurrentUserUtils.getParentId());
    	
    	if(!Utils.isEmpty(onEhrCompleteNotifyPartyId)) {
    		userSettingService.saveOrUpdateSettings(Map.of("on-ehr-complete-notify-party-id", onEhrCompleteNotifyPartyId),CurrentUserUtils.getParentId());	
    	}else {
    		userSettingService.deleteNotificationUsersSettings(Map.of("on-ehr-complete-notify-party-id", onEhrCompleteNotifyPartyId),CurrentUserUtils.getParentId());
    	}
		
	}
    
   @Transactional
   public ResponseEntity<Object> saveImage(MultipartFile file, String type) {
	   
	   return saveImage(file, type,null);
   }
    
  @Transactional
  public ResponseEntity<Object> saveImage(MultipartFile file, String type,String partyId) {
      String fileName = file.getOriginalFilename();
      if (Utils.isEmpty(fileName) || !fileName.toLowerCase().matches(".*\\.(jpe?g|png)$")) {
          throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
                  "Invalid file type. Allowed types: .jpg, .jpeg, .png");
      }

      String oldDataResourceId = null;
      MultipartFile oldFile = null;
      
      partyId =Utils.isEmpty(partyId)? CurrentUserUtils.getPartyId() : partyId;

      try {
          PartyImageDataResource existingResource = partyImageDataResourceRepository.findByIdPartyIdAndType(partyId, type);

          if (existingResource != null) {
              oldDataResourceId = existingResource.getId().getDataResourceId();

              ReadFileDTO oldFileDTO = mongoDBService.getFile(AppConstants.MONGO_DB_PROFILE, oldDataResourceId);
              if (oldFileDTO == null) {
                  throw new GlobalException(ResponseMessage.NOT_FOUND,
                          "File not found for dataResourceId: " + oldDataResourceId);
              }
              oldFile = mongoDBService.convertToMultipartFile(oldFileDTO);

              mongoDBService.deleteFile(AppConstants.MONGO_DB_PROFILE, oldDataResourceId);
              //mongoDBService.uploadFileOptimized(AppConstants.MONGO_DB_PROFILE, oldDataResourceId, file);
              asyncMongoService.uploadAsync(AppConstants.MONGO_DB_PROFILE, oldDataResourceId, file);
              partyImageDataResourceRepository.save(existingResource);
              
          }
          else {
        	// Step 2: Upload new signature
              String newDataResourceId = commonService.getNextSequenceValue("DATA_RESOURCE_ID");

              //FileUploadResponse uploadResponse = mongoDBService.uploadFile(AppConstants.MONGO_DB_PROFILE, newDataResourceId, file);
              asyncMongoService.uploadAsync(AppConstants.MONGO_DB_PROFILE, newDataResourceId, file);

              DataResource newDataResource = new DataResource();
              newDataResource.setDataResourceId(newDataResourceId);
              newDataResource.setDataResourceTypeId("IMAGE_OBJECT");
              newDataResource.setCreatedDate(Utils.getSQLTimestamp());
              dataResourceRepository.save(newDataResource);

              PartyImageDataResource newPartyImageData = new PartyImageDataResource();
              PartyImageDataResourceIdCK idCK = new PartyImageDataResourceIdCK(partyId, newDataResourceId);

              newPartyImageData.setId(idCK);
              newPartyImageData.setType(type);
              //newPartyImageData.setFileSize(uploadResponse.getFileSize());

              partyImageDataResourceRepository.save(newPartyImageData);
          }

          //Audit Log
         // String partyId = CurrentUserUtils.getPartyId();
         // String description = CurrentUserUtils.getFullName() +" edited their "+ type.toLowerCase() +". KDID("+ partyId + ")" ;
         // auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Update", partyId,partyId, description);

          return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.FILE_UPLOAD_SUCCESS));

      } catch (Exception ex) {
          // Rollback if something went wrong and old file was removed
          if (oldFile != null && !Utils.isEmpty(oldDataResourceId)) {
              try {
            	  mongoDBService.uploadFile(AppConstants.MONGO_DB_PROFILE, oldDataResourceId, oldFile);
                  log.warn("Rollback succeeded: restored old signature file with ID: {}", oldDataResourceId);
              } catch (Exception rollbackEx) {
                  log.error("Rollback failed: could not restore previous file.", rollbackEx);
              }
          }
          log.error("Saving image failed", ex);
          throw ex;
      }
      
  }

	  public ResponseEntity<byte[]> getImage(String type, String partyId) {
		ReadFileDTO file = new ReadFileDTO();
		String resourceId = null;
		partyId =Utils.isEmpty(partyId)? CurrentUserUtils.getPartyId() : partyId;

		resourceId = partyImageDataResourceRepository.findDataResourceIdByPartyIdAndType(partyId, type);
		if (!Utils.isEmpty(resourceId)) {
		    file = mongoDBService.getFile(AppConstants.MONGO_DB_PROFILE, resourceId);
		}

		HttpHeaders headers = new HttpHeaders();

		if (file == null || file.getFileContent() == null) {
	        return new ResponseEntity<>(file.getFileContent(), headers, HttpStatus.OK);
	    }
	    headers.setContentType(MediaType.IMAGE_PNG);
	    headers.setContentLength(file.getFileContent().length);
	    headers.setContentDisposition(ContentDisposition.inline().filename(file.getFileName()).build());

	    return new ResponseEntity<>(file.getFileContent(), headers, HttpStatus.OK);
	  }

	  public ResponseEntity<byte[]> getLogoWithFallback(String partyId) {
	      if (Utils.isEmpty(partyId)) {
	          partyId = CurrentUserUtils.getPartyId();
	      }

	      // Get user's role
	      String role = partyRoleRepository.findRoleByPartyId(partyId);

	      // For DOCTOR and HOSPITAL-USER: Check if user has configured own branding
	      if (AppConstants.DOCTOR_ROLE.equals(role) || AppConstants.USER_ROLE.equals(role)) {

	          if (hasUserConfiguredOwnBranding(partyId)) {
	              // User HAS configured own branding - use ONLY user's logo
	              String userResourceId = partyImageDataResourceRepository.findDataResourceIdByPartyIdAndType(partyId, AppConstants.BRAND_USER_LOGO);

	              if (!Utils.isEmpty(userResourceId)) {
	                  // User has their own logo, return it
	                  ReadFileDTO userFile = mongoDBService.getFile(AppConstants.MONGO_DB_PROFILE, userResourceId);
	                  if (userFile != null && userFile.getFileContent() != null && userFile.getFileContent().length > 0) {
	                      HttpHeaders headers = new HttpHeaders();
	                      headers.setContentType(MediaType.IMAGE_PNG);
	                      headers.setContentLength(userFile.getFileContent().length);
	                      headers.setContentDisposition(ContentDisposition.inline().filename(userFile.getFileName()).build());
	                      return new ResponseEntity<>(userFile.getFileContent(), headers, HttpStatus.OK);
	                  }
	              }

	              // User configured but no logo uploaded - return empty (will use 75health default)
	              HttpHeaders headers = new HttpHeaders();
	              return new ResponseEntity<>(null, headers, HttpStatus.OK);
	          } else {
	              // User has NOT configured own branding - use Owner's logo
	              String parentId = commonService.getParentIdByPartyId(partyId);
	              if (!Utils.isEmpty(parentId)) {
	                  return getImage(AppConstants.BRANDLOGO, parentId);
	              }
	          }
	      }

	      // For ADMIN: Check if admin has their own logo, if not fallback to Owner's logo
	      if (AppConstants.ADMIN_ROLE.equals(role)) {
	          // Check if Admin has uploaded their own logo
	          String adminResourceId = partyImageDataResourceRepository.findDataResourceIdByPartyIdAndType(partyId, AppConstants.BRANDLOGO);
	          if (Utils.isEmpty(adminResourceId)) {
	              // Admin has NOT uploaded their own logo - use Owner's logo
	              String ownerId = CurrentUserUtils.getGrandParentId();
	              if (!Utils.isEmpty(ownerId) && !ownerId.equals(partyId)) {
	                  return getImage(AppConstants.BRANDLOGO, ownerId);
	              }
	          }
	      }

	      // Owner - use their own logo
	      return getImage(AppConstants.BRANDLOGO, partyId);
	  }

	  /**
	   * Check if User/Doctor has configured their own branding.
	   * User has own branding if ANY of these exists:
	   * 1. Logo uploaded (BRAND_USER_LOGO)
	   * 2. Show Logo toggle setting (brand_enable)
	   * 3. Show Logo While Printing toggle setting (show_logo_print)
	   */
	  public boolean hasUserConfiguredOwnBranding(String partyId) {
	      // Check if user has uploaded their own logo
	      String userResourceId = partyImageDataResourceRepository.findDataResourceIdByPartyIdAndType(partyId, AppConstants.BRAND_USER_LOGO);
	      boolean hasOwnLogo = !Utils.isEmpty(userResourceId);

	      // Check if user has their own brand_enable (show logo) setting
	      String userBrandEnable = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, AppConstants.BRAND_ENABLE);
	      boolean hasOwnBrandEnable = !Utils.isEmpty(userBrandEnable);

	      // Check if user has their own show_logo_print setting
	      String userShowLogoPrint = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, SHOW_LOGO_PRINT);
	      boolean hasOwnShowLogoPrint = !Utils.isEmpty(userShowLogoPrint);

	      boolean result = hasOwnLogo || hasOwnBrandEnable || hasOwnShowLogoPrint;
	      return result;
	  }

	  /**
	   * Get the show_logo_print setting based on hierarchy:
	   * - If User/Doctor has configured own branding: use their setting
	   * - If not: use Owner's setting
	   * - Default is true (ON) if no setting found
	   */
	  public boolean getShowLogoPrintForReport(String partyId) {
	      if (Utils.isEmpty(partyId)) {
	          partyId = CurrentUserUtils.getPartyId();
	      }

	      String role = partyRoleRepository.findRoleByPartyId(partyId);

	      if (AppConstants.DOCTOR_ROLE.equals(role) || AppConstants.USER_ROLE.equals(role)) {
	          if (hasUserConfiguredOwnBranding(partyId)) {
	              // User HAS configured own branding - use their setting
	              String userShowLogoPrint = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, SHOW_LOGO_PRINT);
	              return Utils.isEmpty(userShowLogoPrint) || "true".equals(userShowLogoPrint);
	          } else {
	              // User has NOT configured - use Owner's setting
	              String parentId = commonService.getParentIdByPartyId(partyId);
	              if (!Utils.isEmpty(parentId)) {
	                  String ownerShowLogoPrint = userSettingRepository.findByPartyIdAndSettingTypeId(parentId, SHOW_LOGO_PRINT);
	                  return Utils.isEmpty(ownerShowLogoPrint) || "true".equals(ownerShowLogoPrint);
	              }
	              return true; // Default ON
	          }
	      }

	      // For ADMIN: Check own setting first, if not configured fallback to Owner's setting
	      if (AppConstants.ADMIN_ROLE.equals(role)) {
	          String adminShowLogoPrint = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, SHOW_LOGO_PRINT);
	          if (Utils.isEmpty(adminShowLogoPrint)) {
	              // Admin has NOT configured - use Owner's setting
	              String ownerId = CurrentUserUtils.getGrandParentId();
	              if (!Utils.isEmpty(ownerId) && !ownerId.equals(partyId)) {
	                  String ownerShowLogoPrint = userSettingRepository.findByPartyIdAndSettingTypeId(ownerId, SHOW_LOGO_PRINT);
	                  return Utils.isEmpty(ownerShowLogoPrint) || "true".equals(ownerShowLogoPrint);
	              }
	          }
	          return Utils.isEmpty(adminShowLogoPrint) || "true".equals(adminShowLogoPrint);
	      }

	      // Owner - use their own setting
	      String showLogoPrint = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, SHOW_LOGO_PRINT);
	      return Utils.isEmpty(showLogoPrint) || "true".equals(showLogoPrint);
	  }

	  @Transactional
	  public ResponseEntity<Object> deleteImage(String type) {
		  return deleteImage(type,CurrentUserUtils.getPartyId());
	  }
  
	  @Transactional
	  public ResponseEntity<Object> deleteImage(String type,String partyId) {
	      PartyImageDataResource existingResource = partyImageDataResourceRepository
	              .findByIdPartyIdAndType(CurrentUserUtils.getPartyId(), type);
	
	      if (existingResource != null) {
	          String dataResourceId = existingResource.getId().getDataResourceId();
	          // Delete DB records
	          partyImageDataResourceRepository.delete(existingResource);
	          dataResourceRepository.deleteById(dataResourceId);
	          // Delete file from MongoDB
	          mongoDBService.deleteFile(AppConstants.MONGO_DB_PROFILE, dataResourceId);
	      }
	      
	      return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.FILE_DELETE_SUCCESS));
	  }
	  
	  public BrandingDTO getBranding() {
		  BrandingDTO brand = new BrandingDTO();
		  boolean isDoctorOrUser = false;
		  if(Set.of(AppConstants.DOCTOR_ROLE, AppConstants.USER_ROLE).contains(CurrentUserUtils.getRole())) {
			  isDoctorOrUser = true;
		  }
		  String partyId = isDoctorOrUser ? CurrentUserUtils.getPartyId() : CurrentUserUtils.getGrandParentId();
		  String logoToggle = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, AppConstants.BRAND_ENABLE);
		  if(!Utils.isEmpty(logoToggle)) {
			  brand.setShowOrgLogoToggle(logoToggle.equals("true") ? Boolean.TRUE : Boolean.FALSE);
		  }
		  if(!isDoctorOrUser) {
			  String nameToggle = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, CAPTION_ENABLE);
			  if(!Utils.isEmpty(nameToggle)) {
				  brand.setShowOrgNameToggle(nameToggle.equals("true") ? Boolean.TRUE : Boolean.FALSE);
			  }
		  }
		  String showLogoPrint = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, SHOW_LOGO_PRINT);
		  if(!Utils.isEmpty(showLogoPrint)) {
			  brand.setShowLogoPrint(showLogoPrint.equals("true") ? Boolean.TRUE : Boolean.FALSE);
		  }else {
			  brand.setShowLogoPrint(Boolean.TRUE);
		  }

		  String orgName = partyGroupRepository.findGroupNameByPartyId(partyId);
		  if(!Utils.isEmpty(orgName)) {
			  brand.setOrgName(orgName);
		  }
		  return brand;
	  }
	  
	  @Transactional
	  public ResponseEntity<Object> saveBranding(BrandingDTO brand) {
		  boolean isDoctorOrUser = false;
		  if(Set.of(AppConstants.DOCTOR_ROLE, AppConstants.USER_ROLE).contains(CurrentUserUtils.getRole())) {
			  isDoctorOrUser = true;
		  }
		  String loginPartyId = CurrentUserUtils.getPartyId();
	      String partyId = isDoctorOrUser ? loginPartyId : CurrentUserUtils.getGrandParentId();
	      String orgName = brand.getOrgName();
	      Boolean logoToggle = brand.getShowOrgLogoToggle();
	      Boolean nameToggle = brand.getShowOrgNameToggle();
	      Boolean showLogoPrint = brand.getShowLogoPrint();

	      boolean isLogoTogglePresent = logoToggle != null;
	      boolean isNameTogglePresent = nameToggle != null;
	      boolean isOrgNamePresent = !Utils.isEmpty(orgName);
	      boolean isShowLogoPrintPresent = showLogoPrint != null;

	      if (!isLogoTogglePresent && !isNameTogglePresent && !isOrgNamePresent) {
	          return ResponseDTO.gsonResponse(ResponseDTO.success("Nothing to update", ResponseMessage.SAVE_SUCCESS));
	      }

	      if (isLogoTogglePresent) {
	          saveOrUpdateSetting(partyId, AppConstants.BRAND_ENABLE, logoToggle);
	      }

	      if (isNameTogglePresent && !isDoctorOrUser) {
	          saveOrUpdateSetting(partyId, CAPTION_ENABLE, nameToggle);
	      }
	      if( isShowLogoPrintPresent) {
	    	  saveOrUpdateSetting(partyId, SHOW_LOGO_PRINT, showLogoPrint);
	      }

	      if (isOrgNamePresent && !isDoctorOrUser) {
	          if (orgName.length() > 50) {
	              throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
	          }

	          partyGroupRepository.findById(partyId).ifPresentOrElse(group -> {
	              group.setGroupName(orgName);
	              partyGroupRepository.save(group);
	          }, () -> {
	              throw new GlobalException(ResponseMessage.CONTACT_ADMIN);
	          });
	      }

	      //Audit Log
//          String loginPartyId = CurrentUserUtils.getPartyId();
          String description = CurrentUserUtils.getFullName() +" edited branding details. KDID("+ loginPartyId + ")" ;
          auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Update", partyId,partyId, description);
	      return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.SAVE_SUCCESS));
	  }

	  private void saveOrUpdateSetting(String partyId, String key, Boolean value) {
		  String email = null;
		  if(Set.of(AppConstants.DOCTOR_ROLE, AppConstants.USER_ROLE).contains(CurrentUserUtils.getRole())) {
			  email = CurrentUserUtils.getUserLoginId();
		  } else {
			  email = commonService.getParentEmailByPartyId(partyId);
		  }
	      UserSettingIdCK settingId = new UserSettingIdCK(email, key);
	      String valueStr = Boolean.toString(value);

	      userSettingRepository.findById(settingId).ifPresentOrElse(setting -> {
	    	  setting.setValue1(valueStr);
	    	  setting.setValue2("");
	          userSettingRepository.save(setting);
	      }, () -> {
	          UserSetting newSetting = new UserSetting();
	          newSetting.setId(settingId);
	          newSetting.setPartyId(partyId);
	          newSetting.setValue1(valueStr);
	          newSetting.setValue2("");
	          userSettingRepository.save(newSetting);
	      });
	  }
	  
	  private void resetAllUserSettings() {
		  saveOrUpdateSetting(CurrentUserUtils.getPartyId(),AppConstants.BRAND_ENABLE, false);
		  saveOrUpdateSetting(CurrentUserUtils.getPartyId(), CAPTION_ENABLE, false);
		  saveOrUpdateSetting(CurrentUserUtils.getPartyId(), SHOW_LOGO_PRINT, true);
		  saveOrUpdateSetting(CurrentUserUtils.getPartyId(), "to_push_notify", false);
		  saveOrUpdateSetting(CurrentUserUtils.getPartyId(), "patient-create", true);
		  userSettingService.saveOrUpdateSettings(Map.of("EmailPref:", "0:true 1:true"),CurrentUserUtils.getPartyId());
		  userSettingService.saveOrUpdateSettings(Map.of("smsPref:", "0:false 1:false 2:false 3:false"),CurrentUserUtils.getPartyId());
		  userSettingService.saveOrUpdateSettings(Map.of("messPref:", "0:true 1:true 2:true"),CurrentUserUtils.getPartyId());
		  saveOrUpdateSetting(CurrentUserUtils.getPartyId(), "on-ehr-complete-notify", false);
		  String onEhrCompleteNotifyPartyId = userSettingRepository.findByPartyIdAndSettingTypeId(CurrentUserUtils.getPartyId(), "on-ehr-complete-notify-party-id");
		  if(onEhrCompleteNotifyPartyId != null) {
			  userSettingService.deleteNotificationUsersSettings(Map.of("on-ehr-complete-notify-party-id", onEhrCompleteNotifyPartyId),CurrentUserUtils.getParentId());
		  }
	  }
}