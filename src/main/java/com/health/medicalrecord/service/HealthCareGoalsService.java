package com.health.medicalrecord.service;

import java.sql.Date;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareGoalsAssignDTO;
import com.health.medicalrecord.dto.HealthCareGoalsDTO;
import com.health.medicalrecord.repository.HealthCareGoalsAssignRepository;
import com.health.medicalrecord.repository.HealthCareGoalsRepository;
import com.health.model.entity.HealthCareGoals;
import com.health.model.entity.HealthCareGoalsAssign;
import com.health.patient.repository.PatientRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;
import com.health.common.repository.ModuleLabelRepository;

@Service
@RequiredArgsConstructor
public class HealthCareGoalsService {

    private final HealthCareGoalsRepository healthCareGoalsRepo;
    private final CommonService commonService;
    private final PatientRepository patientRepository;
	private final HealthCareVisitService healthCareVisitService;
	private final HealthCareGoalsAssignRepository healthCareGoalsAssignRepo;
	private final HealthCareAuditService auditService;
	private final MedicalrecordLabelService medicalrecordLabelService;
	private final ModuleLabelRepository moduleLabelRepository;

    private static final String MODULE_NAME = "Goals";

    public ResponseEntity<Object> saveHealthCareGoal(HealthCareGoalsDTO dto) {
        HealthCareGoals entity = new HealthCareGoals();
        String doctorName = CurrentUserUtils.getFullName();
        Boolean isNewGoals = false;
		String dateFormat = CurrentUserUtils.getDateFormat();
        Date endDate = null;
        Date fromDate = null;
		String action = "";
        
        if (Utils.isEmpty(dto.getPartyId())) 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is missing.");
	    else if (!patientRepository.existsById(dto.getPartyId())) 
	        throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Patient not found.");
        
        if (Utils.isEmpty(dto.getHealthCareGoalId())) {
            dto.setHealthCareGoalId(commonService.getNextSequenceValue("health_care_goals"));
            isNewGoals = true;
            action = "Create";
        } else if(!healthCareGoalsRepo.existsById(dto.getHealthCareGoalId())){
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Goals Id Not Found."); 
        } else {
            action = "Update";
            String existingVisitId = healthCareGoalsRepo.findHealthCareVisitIdByHealthCareGoalId(dto.getHealthCareGoalId());
            if (Utils.isEmpty(dto.getHealthCareVisitId())) {
                dto.setHealthCareVisitId(existingVisitId);
            } 
        }
        
        String visitId = Utils.isEmpty(dto.getHealthCareVisitId())
				? healthCareVisitService.createHealthRecord(dto.getPartyId())
				:healthCareVisitService.updateHealthRecord(dto.getHealthCareVisitId());
        
        dto.setHealthCareVisitId(visitId);
        
//        if (!Utils.isEmpty(dto.getDescription()) && dto.getDescription().length() > 3000) 
//            throw new GlobalException(ResponseMessage.INVALID_INPUT, "Description must not exceed 3000 characters"); 
        
        if(Utils.isEmpty(dto.getDescription())) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Description is missing."); 
        }
        String goalsNote = dto.getDescription();
        goalsNote = goalsNote.length() > 3000 ? goalsNote.substring(0, 3000) : goalsNote;
        
		if(!Utils.isEmpty(dto.getFromDate())) 
	    	fromDate = Utils.convertDateToSQLDateFormat(dto.getFromDate(), dateFormat,java.sql.Date.class);
	    else 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "FromDate is Missing"); 
	    
		if(!Utils.isEmpty(dto.getThruDate())) 
	    	endDate = Utils.convertDateToSQLDateFormat(dto.getThruDate(), dateFormat,java.sql.Date.class);
	    else 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "EndDate is Missing"); 
      
        entity.setHealthCareGoalId(dto.getHealthCareGoalId());
        entity.setHealthCareVisitId(dto.getHealthCareVisitId());
        entity.setPartyId(dto.getPartyId());
        entity.setGoals(goalsNote);
        entity.setUserType("D");
        entity.setUserFullName(doctorName);
        entity.setStatus("ACTIVE");
        entity.setUpdatedTimestamp(LocalDateTime.now());
        entity.setFromDate(fromDate.toLocalDate().atStartOfDay());
        entity.setThruDate(endDate.toLocalDate().atStartOfDay());

        healthCareGoalsRepo.save(entity);
        
        if ("true".equalsIgnoreCase(dto.getAddFavourites())) {
        	HealthCareGoalsAssignDTO favDto = new HealthCareGoalsAssignDTO();
            favDto.setDescription(dto.getDescription());
            
            saveFavoriteGoals(favDto);
            
             List<String> labels = dto.getGoallabels();
	        
            medicalrecordLabelService.saveLabels(favDto.getHealthCareGoalAssignId(), "GOALS", labels);
        }
        auditService.ehrAuditLog(MODULE_NAME, action, visitId,dto.getPartyId(), dto.getHealthCareGoalId());
        if (isNewGoals) {
        	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
        } else {
        	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
        }
    }
    
    public List<HealthCareGoalsDTO> getGoalsByVisitId(String visitId) {
    	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        if (Utils.isEmpty(visitId))
            throw new GlobalException("VisitId is missing or invalid.");

        List<Object[]> results = healthCareGoalsRepo.findByHealthCareVisitId(visitId);
        if (results.isEmpty())
            return Collections.emptyList();

        return results.stream().map(result -> {
            HealthCareGoalsDTO dto = new HealthCareGoalsDTO();
            dto.setHealthCareGoalId((String) result[0]);
            dto.setHealthCareVisitId((String) result[1]);
            dto.setPartyId((String) result[2]);
            LocalDateTime fromDate = (LocalDateTime) result[3];
            LocalDateTime thruDate = (LocalDateTime) result[4];

            dto.setFromDate(fromDate != null ? formatter.format(fromDate) : "");
            dto.setThruDate(thruDate != null ? formatter.format(thruDate) : "");
            dto.setDescription((String) result[5]);
            dto.setCreatedStamp((String) result[6]);
            dto.setLastUpdatedStamp((String) result[7]);
            dto.setUserFullName((String) result[8]);
          //  dto.setAddFavourites((String) result[6]);
            Set<String> labLabels = moduleLabelRepository.findLabelsByModuleAssignId(dto.getHealthCareGoalId(), "GOALS");
            dto.setLabels(labLabels);
            return dto;
        }).collect(Collectors.toList());
    }


	public ResponseDTO<Object> deleteGoals(String goalId) {
	    if (Utils.isEmpty(goalId)) 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "HealthCareGoal ID is required.");
	
	    if (!healthCareGoalsRepo.existsById(goalId)) 
	        throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Goal data not found with ID: " + goalId);

	    Object[] auditInfo = healthCareGoalsRepo.findVisitIdAndPartyIdByGoalId(goalId).get(0);
	    if (auditInfo == null || auditInfo.length != 2)
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Failed to fetch visit or party data for Goal ID: " + goalId);

	    String visitId = Utils.isEmpty(auditInfo[0]) ? null : auditInfo[0].toString();
	    String patientPartyId = Utils.isEmpty(auditInfo[1]) ? null : auditInfo[1].toString();
	    
	    healthCareGoalsRepo.deleteById(goalId);
	    auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, goalId);
	    return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
	}
	
	//Favourite

	 public ResponseEntity<Object> saveFavoriteGoals(HealthCareGoalsAssignDTO dto) {
	        String doctorPartyId = CurrentUserUtils.getPartyId();
	        Boolean isNewFav = false;
	        
	        if(Utils.isEmpty(dto.getHealthCareGoalAssignId())) {
		        dto.setHealthCareGoalAssignId(commonService.getNextSequenceValue("HEALTH_CARE_GOALS_ASSIGN"));
		        isNewFav = true;
	        }
	        else if(!healthCareGoalsAssignRepo.existsById(dto.getHealthCareGoalAssignId())){
	            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Goals Assign ID not found.");
	        }

	        if(Utils.isEmpty(dto.getDescription())) {
	            throw new GlobalException(ResponseMessage.INVALID_INPUT, "Description must required.");
	        }
	        
	        String goalsNote = dto.getDescription();
	        goalsNote = goalsNote.length() > 3000 ? goalsNote.substring(0, 3000) : goalsNote;

	        HealthCareGoalsAssign entity = new HealthCareGoalsAssign();

	        entity.setHealthCareGoalAssignId(dto.getHealthCareGoalAssignId());
	        entity.setDoctorPartyId(doctorPartyId);
	        entity.setGoals(goalsNote);

	        healthCareGoalsAssignRepo.save(entity);
	        
	        if (isNewFav) {
	        	//Audit Log
	        	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " created.";
	        	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);

	        	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
	        } else { 
	        	//Audit Log
	        	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " edited.";
	        	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
	        	
	        	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
	        }
	        
	    }

	 public List<HealthCareGoalsAssignDTO> getFavoritesGoals(String searchString, String labels) {
		    String role = CurrentUserUtils.getRole();
		    String partyId = CurrentUserUtils.getPartyId();
		    String parentPartyId = CurrentUserUtils.getGrandParentId();
		    List<String> doctorPartyIds = AppConstants.OWNER_ROLES.contains(role) ? List.of(partyId) : List.of(parentPartyId, partyId);
		    String search = Utils.isEmpty(searchString) ? "" : searchString.replaceAll("[^a-zA-Z0-9 ]", "").trim();
		    
		    if(Utils.isEmpty(labels)) {
		    	List<HealthCareGoalsAssign> goalsList = healthCareGoalsAssignRepo.getFavGoalsByDoctor(doctorPartyIds, search);

			    return goalsList.stream().map(entity -> {
			        HealthCareGoalsAssignDTO dto = new HealthCareGoalsAssignDTO();
			        dto.setHealthCareGoalAssignId(entity.getHealthCareGoalAssignId());
			        dto.setDoctorPartyId(entity.getDoctorPartyId());
			        dto.setDescription(entity.getGoals());
			        if (!AppConstants.OWNER_ROLES.contains(role)) 
			            dto.setDataFrom(entity.getDoctorPartyId().equals(parentPartyId) ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE);
			        
			        return dto;
			    }).collect(Collectors.toList());
	        }else {
	        	List<HealthCareGoalsAssign> goalsList = healthCareGoalsAssignRepo.getFavGoalsLabelsByDoctor(doctorPartyIds, labels);

			    return goalsList.stream().map(entity -> {
			        HealthCareGoalsAssignDTO dto = new HealthCareGoalsAssignDTO();
			        dto.setHealthCareGoalAssignId(entity.getHealthCareGoalAssignId());
			        dto.setDoctorPartyId(entity.getDoctorPartyId());
			        dto.setDescription(entity.getGoals());
			        if (!AppConstants.OWNER_ROLES.contains(role)) 
			            dto.setDataFrom(entity.getDoctorPartyId().equals(parentPartyId) ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE);
			        
			        return dto;
			    }).collect(Collectors.toList());
	        }
		}	 	

	 @Transactional
	 public ResponseEntity<Object> deleteFavoritesGoals(HealthCareGoalsAssignDTO dto) {
	     if (Utils.isEmpty(dto.getHealthCareGoalAssignIds())) {
	         throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Favorite Goal Assign IDs are missing.");
	     }

	     List<HealthCareGoalsAssign> existingRecords = healthCareGoalsAssignRepo.findAllById(dto.getHealthCareGoalAssignIds());

	     if (existingRecords.isEmpty()) {
	         throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "No matching Favorite Goal Assign records found.");
	     }

	     Set<String> foundIds = existingRecords.stream()
	         .map(HealthCareGoalsAssign::getHealthCareGoalAssignId)
	         .collect(Collectors.toSet());

	     List<String> invalidIds = dto.getHealthCareGoalAssignIds().stream()
	         .filter(id -> !foundIds.contains(id))
	         .toList();

	     healthCareGoalsAssignRepo.deleteAllById(foundIds);

	     Map<String, Object> response = new HashMap<>();
	     response.put("deletedIds", foundIds);
	     response.put("invalidIds", invalidIds);
	     
	   //Audit Log
	     String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(foundIds.size() > 1 ? "s" : "")+" deleted.";
	     auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);
	     
	     return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));

	 }
	
	  public Page<HealthCareGoalsDTO> getPastGoalsByPartyId(String patientId,String visitId,String type, Pageable pageable) {
	        String status = "ACTIVE";
	        
	        if (Utils.isEmpty(patientId)) 
	            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is missing.");
	        else if (!patientRepository.existsById(patientId)) 
	            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Patient not found.");
	        
	        if ("uncured".equalsIgnoreCase(type)) 
	            status = "ACTIVE";
	        else if ("cured".equalsIgnoreCase(type)) 
	            status = "INACTIVE";

	        Page<Object[]> goalsPage;

	        if ("INACTIVE".equalsIgnoreCase(status)) {
	            goalsPage = healthCareGoalsRepo.findCuredGoals(patientId, status, pageable);
	        } else {
	            goalsPage = healthCareGoalsRepo.findUnCuredGoals(patientId, status, visitId, pageable);
	        }
	        return goalsPage.map(obj -> {
	            HealthCareGoalsDTO dto = new HealthCareGoalsDTO();
	            dto.setHealthCareGoalId((String) obj[0]);
	            dto.setHealthCareVisitId((String) obj[1]);
	            dto.setPartyId((String) obj[2]);
	            dto.setFromDate(obj[3] != null ? Utils.convertDateToUserFormat((LocalDateTime) obj[3], CurrentUserUtils.getDateFormat(), String.class) : "");
	            dto.setThruDate(obj[4] != null ? Utils.convertDateToUserFormat((LocalDateTime) obj[4], CurrentUserUtils.getDateFormat(), String.class) : "");
	            dto.setDescription((String) obj[5]);
	            return dto;
	        });
	    }
	  
	  @Transactional
	  public ResponseEntity<Object> updateOldGoals1(String goalId) {
	      if (Utils.isEmpty(goalId)) 
	          throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Goal ID is missing.");
	   
	      HealthCareGoals goal = healthCareGoalsRepo.findById(goalId)
	              .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Goal not found."));

	      if ("INACTIVE".equalsIgnoreCase(goal.getStatus())) 
	          throw new GlobalException(ResponseMessage.UPDATE_FAILED, "Goal is already marked as cured.");

	      goal.setStatus("INACTIVE");
	     //goal.setThruDate(LocalDateTime.now()); 
	      healthCareGoalsRepo.save(goal);
	      return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
	  }
	  
	  @Transactional
	  public ResponseEntity<Object> updateOldGoals(HealthCareGoalsDTO dto) {
	      String goalId = dto.getHealthCareGoalId();
	      String visitId = dto.getHealthCareVisitId();

	      if (Utils.isEmpty(goalId)) 
	          throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Goal ID is missing.");
	      
	      if (Utils.isEmpty(visitId)) 
	          throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "visit ID is missing.");
	      
	      HealthCareGoals goal = healthCareGoalsRepo.findById(goalId)
	          .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Goal not found."));

	      if ("INACTIVE".equalsIgnoreCase(goal.getStatus())) 
	          throw new GlobalException(ResponseMessage.UPDATE_FAILED, "Goal is already marked as cured.");

	      goal.setStatus("INACTIVE");
	      // goal.setThruDate(LocalDateTime.now()); // Optional: Uncomment if needed
	      healthCareGoalsRepo.save(goal);
	      String patientPartyId = goal.getPartyId();
	      auditService.ehrAuditLog(MODULE_NAME, "Cured", visitId, patientPartyId, goalId);

	      return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
	  }
}