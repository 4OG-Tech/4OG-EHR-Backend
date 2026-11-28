package com.health.medicalrecord.service;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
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
import com.health.medicalrecord.dto.HealthCareStatusDTO;
import com.health.medicalrecord.dto.HealthCareStatusFavoriteDTO;
import com.health.medicalrecord.repository.HealthCareStatusAssignRepository;
import com.health.medicalrecord.repository.StatusRepository;
import com.health.model.entity.HealthCareStatus;
import com.health.model.entity.HealthCareStatusAssign;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;
import com.health.common.repository.ModuleLabelRepository;

@Service
@RequiredArgsConstructor
public class HealthCareStatusService {

    private final StatusRepository statusRepository;
    private final CommonService commonService;
    private final HealthCareStatusAssignRepository healthCareStatusAssignRepo;
	private final HealthCareVisitService healthCareVisitService;
    private final HealthCareAuditService auditService;
    private final MedicalrecordLabelService medicalrecordLabelService;
    private final ModuleLabelRepository moduleLabelRepository;

    private static final String MODULE_NAME = "Status";
    
    public ResponseEntity<Object> saveStatus(HealthCareStatusDTO dto) {
		Timestamp currentTime = Utils.getSQLTimestamp();
		String statusId = "";
		String action = "";
		boolean isStatus = false;
        if (Utils.isEmpty(dto.getPartyId()) || Utils.isEmpty(dto.getModuleType())) 
            return ResponseEntity.badRequest().body("Missing required fields");
        
        if (!dto.getModuleType().equals("functional") && !dto.getModuleType().equals("cognitive")) 
            return ResponseEntity.badRequest().body("Invalid moduleType");
        
        
        String visitId = Utils.isEmpty(dto.getVisitId())
				? healthCareVisitService.createHealthRecord(dto.getPartyId())
				:healthCareVisitService.updateHealthRecord(dto.getVisitId()); 
       
        dto.setVisitId(visitId);
        HealthCareStatus status = new HealthCareStatus();
        if (Utils.isEmpty(dto.getStatusId())) {
        	if (!Utils.isEmpty(dto.getCodeId()) && CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) {
        		throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
			}
            statusId = commonService.getNextSequenceValue("HEALTH_CARE_STATUS");
            dto.setStatusId(statusId);
            isStatus = true;
            action = "Create"; 		  
        } else {
        	statusId = dto.getStatusId();
            action = "Update";
        }
      
        status.setHealthCareStatusId(statusId);
        status.setPartyId(dto.getPartyId());
        status.setHealthCareVisitId(visitId);
        status.setBarthelScore(dto.getBarthelScore());
        status.setMmseScore(dto.getMmseScore());
        status.setModuleType(dto.getModuleType());
        status.setSnomedCt(dto.getCodeId());
        status.setDescription(dto.getDescription());
        status.setUserType("D");
        status.setPhysicalNotes(dto.getPhysicalNotes());
        status.setMentalNotes(dto.getMentalNotes());
        status.setUserFullName(CurrentUserUtils.getFullName());

        // Parse and validate date
        if (!Utils.isEmpty(dto.getStartDate())) {
            status.setFromDate(Timestamp.valueOf(dto.getStartDate() + " 00:00:00"));
            status.setUpdatedTimestamp(currentTime);
        }
        if ("true".equalsIgnoreCase(dto.getAddFavourites())) {
            saveStatusFavorite(dto); // reuse your existing method
        }
        statusRepository.save(status);
        auditService.ehrAuditLog(MODULE_NAME, action, visitId, dto.getPartyId(), statusId);
        
        if(isStatus) 
        	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
        else 
        	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
    }
    public ResponseDTO<Object> deleteStatus(String statusId) {
        if (Utils.isEmpty(statusId)) 
        	throw new GlobalException("Status ID is missing or invalid.");
        else if(!statusRepository.existsById(statusId))
            throw new GlobalException("Status data not found with ID:  " + statusId);
     	
        Object[] auditInfo = statusRepository.findAuditInfoById(statusId).get(0);
        if (auditInfo == null || auditInfo.length != 2) 
            throw new GlobalException("Failed to fetch audit data for status.");

        String patientPartyId = Utils.isEmpty(auditInfo[0]) ? null : auditInfo[0].toString(); // partyId
        String visitId = Utils.isEmpty(auditInfo[1]) ? null : auditInfo[1].toString(); // healthCareVisitId
  
        statusRepository.deleteById(statusId);
        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, statusId);

        return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
    }
    public List<HealthCareStatusDTO> getStatusByVisitId(String visitId) {
        if (Utils.isEmpty(visitId)) 
            throw new GlobalException("VisitId is missing or invalid.");
        List<Object[]> results = statusRepository.findByHealthCareVisitId(visitId);
        if (results.isEmpty()) 
            return Collections.emptyList();
        List<HealthCareStatusDTO> dtoList = results.stream().map(result -> {
            HealthCareStatusDTO dto = new HealthCareStatusDTO();
            dto.setStatusId((String) result[0]);
            dto.setPartyId((String) result[1]);
            dto.setVisitId((String) result[2]);
            dto.setModuleType((String) result[3]);
            dto.setCodeId((String) result[4]);
            String value = (String) result[5];
            String descriptionOnly = value.replaceFirst("^\\d+:\\s*", "");
            dto.setDescription(descriptionOnly);
            dto.setBarthelScore((String) result[6]);
            dto.setPhysicalNotes((String) result[7]);
            dto.setMmseScore((String) result[8]);
            dto.setMentalNotes((String) result[9]);
            dto.setStartDate(new java.text.SimpleDateFormat("yyyy-MM-dd").format((Timestamp) result[10]));
            dto.setCreatedStamp((String) result[11]);
            dto.setLastUpdatedStamp((String) result[12]);
            dto.setUserFullName((String) result[13]);
            Set<String> labLabels = moduleLabelRepository.findLabelsByModuleAssignId(dto.getStatusId(), "STATUS");
            dto.setLabels(labLabels);
            return dto;
        }).collect(Collectors.toList());

        return dtoList;
    }

	public ResponseEntity<Object> saveStatusFavorite(HealthCareStatusDTO dto) {
		  String doctorPartyId = CurrentUserUtils.getPartyId();
		  String assignId;
		  boolean isNew = false;
		  if (Utils.isEmpty(dto.getModuleType()) || Utils.isEmpty(dto.getDescription())) {
			  throw new GlobalException(ResponseMessage.NOT_FOUND, "Module type and description are required.");
		  }
		  if (!dto.getModuleType().equals("functional") && !dto.getModuleType().equals("cognitive")) 
	            return ResponseEntity.badRequest().body("Invalid moduleType"); 
		  
		  assignId = Utils.isEmpty(dto.getStatusAssignId()) ? "" : dto.getStatusAssignId();
		  isNew = Utils.isEmpty(assignId);
	      if (!isNew && !healthCareStatusAssignRepo.existsById(assignId)) {
	          throw new GlobalException(ResponseMessage.NOT_FOUND, "Status Assign ID not found.");
	       }
	      if (isDuplicateStatusFavorite(doctorPartyId, dto.getCodeId(), dto.getDescription(), assignId)) {
	          throw new GlobalException(ResponseMessage.SAVE_FAILED, "This status is already added as favorite.");
	      }
   
	      if (isNew) {
	    	  if (!Utils.isEmpty(dto.getCodeId()) && CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) {
	    		  throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
				}
	          assignId = commonService.getNextSequenceValue("HEALTH_CARE_STATUS_ASSIGN");
	          dto.setStatusAssignId(assignId);
	      }
	    
	      HealthCareStatusAssign fav = new HealthCareStatusAssign();
	      fav.setHealthCareStatusAssignId(assignId);
	      dto.setStatusAssignId(assignId); 
	      fav.setDoctorPartyId(CurrentUserUtils.getPartyId());
	      fav.setModuleType(dto.getModuleType());
	      fav.setSnomedCt(dto.getCodeId());
	      fav.setDescription(dto.getDescription());
	      if (!Utils.isEmpty(dto.getStartDate())) {
	    	  fav.setFromDate(Timestamp.valueOf(dto.getStartDate() + " 00:00:00"));
	      }
	      healthCareStatusAssignRepo.save(fav);
	      List<String> labels = dto.getStastuslabels();
	        
      	  medicalrecordLabelService.saveLabels(fav.getHealthCareStatusAssignId(), "STATUS", labels);
	
	      if(isNew) {
	    	//Audit Log
	    	  String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " created.";
	    	  auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
	    	  return  ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
	      } else {
	    	//Audit Log
	    	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " edited.";
	    	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
	    	  return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));	
	      }
	    }
	
	private boolean isDuplicateStatusFavorite(String doctorPartyId, String codeId, String description, String excludeId) {
	    if (!Utils.isEmpty(codeId)) {
	        return healthCareStatusAssignRepo.existsDuplicateByCode(doctorPartyId, codeId, excludeId);
	    } else {
	        return healthCareStatusAssignRepo.existsDuplicateByDescription(doctorPartyId, description, excludeId);
	    }
	}
	
	public List<HealthCareStatusFavoriteDTO> getStatusFavorites(String search,String labels) {
		String role = CurrentUserUtils.getRole();
		String partyId = CurrentUserUtils.getPartyId();
		String parentPartyId = CurrentUserUtils.getGrandParentId();
		List<String> doctorPartyIds = AppConstants.OWNER_ROLES.contains(role)? List.of(partyId) : List.of(parentPartyId, partyId);
		
		if(Utils.isEmpty(labels)) {
			List<HealthCareStatusAssign> favorites = healthCareStatusAssignRepo.findFavorites(doctorPartyIds, Utils.isEmpty(search) ? null : search);
		    return favorites.stream().map(fav -> {
		        HealthCareStatusFavoriteDTO dto = new HealthCareStatusFavoriteDTO();
		        dto.setStatusAssignId(fav.getHealthCareStatusAssignId());
		        dto.setModuleType(fav.getModuleType());
		        dto.setCodeId(fav.getSnomedCt());
		        dto.setDescription(fav.getDescription());
		        if (fav.getFromDate() != null) {
		            dto.setStartDate(new SimpleDateFormat("yyyy-MM-dd").format(fav.getFromDate()));
		        }
		        if (!AppConstants.OWNER_ROLES.contains(role)) {
		            dto.setDataFrom( fav.getDoctorPartyId().equals(parentPartyId) ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE );
		        }
		        return dto;
		    }).collect(Collectors.toList());

        }else {
        	List<HealthCareStatusAssign> favorites = healthCareStatusAssignRepo.findLabelsFavorites(doctorPartyIds,labels);
		    return favorites.stream().map(fav -> {
		        HealthCareStatusFavoriteDTO dto = new HealthCareStatusFavoriteDTO();
		        dto.setStatusAssignId(fav.getHealthCareStatusAssignId());
		        dto.setModuleType(fav.getModuleType());
		        dto.setCodeId(fav.getSnomedCt());
		        dto.setDescription(fav.getDescription());
		        if (fav.getFromDate() != null) {
		            dto.setStartDate(new SimpleDateFormat("yyyy-MM-dd").format(fav.getFromDate()));
		        }
		        if (!AppConstants.OWNER_ROLES.contains(role)) {
		            dto.setDataFrom( fav.getDoctorPartyId().equals(parentPartyId) ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE );
		        }
		        return dto;
		    }).collect(Collectors.toList());
            
        }
	}
	
	public ResponseEntity<Object> updateStatusFavorite(HealthCareStatusFavoriteDTO dto) {
	    Optional<HealthCareStatusAssign> favData = healthCareStatusAssignRepo.findById(dto.getStatusAssignId());
	    if (favData.isEmpty()) 
    	   throw new GlobalException("No favourite found with ID: " + dto.getStatusAssignId());
	    HealthCareStatusAssign fav = favData.get();
	    // Only update fields
	    fav.setModuleType(dto.getModuleType());
	    fav.setSnomedCt(dto.getCodeId());
	    fav.setDescription(dto.getDescription());
	    if (!Utils.isEmpty(dto.getStartDate())) 
	        fav.setFromDate(Timestamp.valueOf(dto.getStartDate() + " 00:00:00"));
	    healthCareStatusAssignRepo.save(fav);
	    return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.UPDATE_SUCCESS));
	}
	
	@Transactional
	public ResponseEntity<Object> deleteStatusFavorites(List<String> statusAssignIds) {
	    if (Utils.isEmpty(statusAssignIds)) {
	        throw new GlobalException("Status Assign IDs are missing.");
	    }
	    List<HealthCareStatusAssign> existingRecords = healthCareStatusAssignRepo.findAllById(statusAssignIds);
	    if (existingRecords.isEmpty()) {
	        throw new GlobalException("No matching status assignments found.");
	    }
	    Set<String> foundIds = existingRecords.stream().map(HealthCareStatusAssign::getHealthCareStatusAssignId).collect(Collectors.toSet());
	    List<String> invalidIds = statusAssignIds.stream().filter(id -> !foundIds.contains(id)).toList();
	    healthCareStatusAssignRepo.deleteAllById(foundIds);
	    Map<String, Object> response = new HashMap<>();
	    response.put("deletedStatusAssignIds", foundIds);
	    response.put("invalidStatusAssignIds", invalidIds);
	    
	  //Audit Log
	    String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(foundIds.size() > 1 ? "s" : "")+" deleted.";
	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);

	    return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	}

}

