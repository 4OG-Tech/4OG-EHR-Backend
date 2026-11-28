package com.health.medicalrecord.service;

import java.sql.Timestamp;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareSocialDTO;
import com.health.medicalrecord.repository.HealthCareSocialRepository;
import com.health.model.entity.HealthCareSocial;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;

@Service
@RequiredArgsConstructor
public class HealthCareSocialService {

	    private final HealthCareSocialRepository healthCareSocialRepository;
		private final HealthCareAuditService auditService;		
		private final CommonService commonService;
		private final HealthCareVisitService healthCareVisitService;
		private static final String MODULE_NAME = "Social History";
		
		public List<HealthCareSocialDTO> getSocialList(String partyId) {

		    if (Utils.isEmpty(partyId))
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"PartyId is missing or invalid.");

		    List<Object[]> results = healthCareSocialRepository.findAllSocialByPartyId(partyId);
		    if (results.isEmpty())
		        return Collections.emptyList();

		    return results.stream().map(result -> {
		        HealthCareSocialDTO dto = new HealthCareSocialDTO();
		        dto.setHealthCareSocialId((String) result[0]);
		        dto.setHabitType((String) result[1]);
		        dto.setDescription((String) result[2]);
		        dto.setSnomedCt((String) result[3]);
		        dto.setFromDate((Timestamp) result[4]);
		        dto.setThruDate((Timestamp) result[5]);
		        dto.setHealthCareVisitId((String) result[6]);
		        dto.setPartyId((String) result[7]);		     
		        return dto;
		    }).collect(Collectors.toList());
		}
	
		public List<HealthCareSocialDTO> getSocialHistoryVisits(String visitId) {

		    if (Utils.isEmpty(visitId))
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Visit ID is missing or invalid.");

		    List<Object[]> results = healthCareSocialRepository.findAllSocialByVisitId(visitId);
		    if (results.isEmpty())
		        return Collections.emptyList();

		    return results.stream().map(result -> {
		        HealthCareSocialDTO dto = new HealthCareSocialDTO();
		        dto.setHealthCareSocialId((String) result[0]);
		        dto.setHabitType((String) result[1]);
		        dto.setDescription((String) result[2]);
		        dto.setSnomedCt((String) result[3]);
		        dto.setFromDate((Timestamp) result[4]);
		        dto.setThruDate((Timestamp) result[5]);
		        dto.setHealthCareVisitId((String) result[6]);
		        dto.setPartyId((String) result[7]);	
		        dto.setCreatedStamp(result[8] != null ? result[8].toString() : null);
		        dto.setLastUpdatedStamp(result[9] != null ? result[9].toString() : null);
		        dto.setUserFullName((String) result[10]);
		        return dto;
		    }).collect(Collectors.toList());
		}
		
		@Transactional
		public ResponseEntity<Object> saveSocial(HealthCareSocialDTO dto) {
		    Timestamp currentTime = Utils.getSQLTimestamp();
		    String action;
		    String healthCareVisitId;
		    String socialId;
		    Map<String, Object> savedData = new HashMap<>();

		    if (Utils.isEmpty(dto.getHealthCareSocialId())) {
		        action = "Create";		       	
		        HealthCareSocial social = new HealthCareSocial();
		        socialId = commonService.getNextSequenceValue("HEALTH_CARE_SOCIAL");		        
		        healthCareVisitId = Utils.isEmpty(dto.getHealthCareVisitId())
		                ? healthCareVisitService.createHealthRecord(dto.getPartyId())
		                : healthCareVisitService.updateHealthRecord(dto.getHealthCareVisitId());

		        social.setCreatedStamp(currentTime.toLocalDateTime());
		        social.setHealthCareSocialId(socialId);
		        String description = dto.getDescription();
		        social.setDescription(description != null && description.length() > 3000 ? description.substring(0, 3000) : description);
		        social.setHabitType(dto.getHabitType());
		        social.setHealthCareVisitId(healthCareVisitId);
		        social.setPartyId(dto.getPartyId());
		        social.setFromDate(dto.getFromDate());
		        social.setThruDate(dto.getThruDate());
		        social.setSnomedCt(Utils.isEmpty(dto.getSnomedCt()) ? null : dto.getSnomedCt());
		        social.setUserFullName(CurrentUserUtils.getFullName());

		        healthCareSocialRepository.save(social);

		        savedData.put("healthCareSocialId", socialId);
		        savedData.put("healthCareVisitId", healthCareVisitId);
		        savedData.put("partyId", dto.getPartyId());
		        savedData.put("habitType", dto.getHabitType());
		        savedData.put("description", social.getDescription());
		        savedData.put("fromDate", dto.getFromDate());
		        savedData.put("thruDate", dto.getThruDate());
		        savedData.put("snomedCt", social.getSnomedCt());
		      //  savedData.put("createdStamp", social.getCreatedStamp());

		    } else {
		        action = "Update";
		        socialId = dto.getHealthCareSocialId();		       

		        healthCareVisitId = healthCareVisitService.updateHealthRecord(dto.getHealthCareVisitId());

		        healthCareSocialRepository.findById(socialId).ifPresentOrElse(social -> {
		            social.setCreatedStamp(currentTime.toLocalDateTime());
		            social.setHealthCareSocialId(socialId);
		            social.setDescription(dto.getDescription());
		            social.setHabitType(dto.getHabitType());
		            social.setHealthCareVisitId(dto.getHealthCareVisitId());
		            social.setPartyId(dto.getPartyId());
		            social.setFromDate(dto.getFromDate());
		            social.setThruDate(dto.getThruDate());
		            social.setSnomedCt(Utils.isEmpty(dto.getSnomedCt()) ? null : dto.getSnomedCt());
		            social.setUserFullName(CurrentUserUtils.getFullName());
		        }, () -> {
		            throw new GlobalException(ResponseMessage.UPDATE_FAILED);
		        });

		        savedData.put("healthCareSocialId", socialId);
		        savedData.put("healthCareVisitId", dto.getHealthCareVisitId());
		        savedData.put("partyId", dto.getPartyId());
		        savedData.put("habitType", dto.getHabitType());
		        savedData.put("description", dto.getDescription());
		        savedData.put("fromDate", dto.getFromDate());
		        savedData.put("thruDate", dto.getThruDate());
		        savedData.put("snomedCt", dto.getSnomedCt());		       
		      
		    }

		    auditService.ehrAuditLog(MODULE_NAME, action, healthCareVisitId, dto.getPartyId(), socialId);
		    
		    if(action.equals("Create")) {
		    	  return ResponseDTO.gsonResponse(ResponseDTO.created(savedData, ResponseMessage.SAVE_SUCCESS));
		    }else {
		    	 return ResponseDTO.gsonResponse(ResponseDTO.success(savedData, ResponseMessage.UPDATE_SUCCESS));
		    }
		    				   
		}

		
		@Transactional
		public ResponseEntity<Object> deleteSocial(String socialId) {
		    healthCareSocialRepository.findById(socialId).ifPresentOrElse(social -> {
		        // Extract required data before deletion
		        String visitId = social.getHealthCareVisitId();
		        String partyId = social.getPartyId();
		        String healthCareSocialId = social.getHealthCareSocialId();		       
		        healthCareSocialRepository.deleteByHealthCareSocialId(healthCareSocialId);  		     
		        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, partyId, socialId);		        
		        healthCareVisitService.updateHealthRecord(visitId);
		    }, () -> {
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
		    });
		    return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
		}

		
		public ResponseEntity<Map<String, Object>> getSocialHistory(String patientPartyId, String search,String visitId, Pageable pageable) {
			
		    Page<Object[]> pageResult = healthCareSocialRepository.findAllSocialByPartyIdAndSearch(patientPartyId, search,visitId, pageable);
		    
		    Page<HealthCareSocialDTO> mappedPage = pageResult.map(obj -> {
		        HealthCareSocialDTO dto = new HealthCareSocialDTO();
		        dto.setHealthCareSocialId((String) obj[0]);
		        dto.setHabitType((String) obj[1]);
		        dto.setDescription((String) obj[2]);
		        dto.setSnomedCt((String) obj[3]);
		        dto.setFromDate((Timestamp) obj[4]);
		        dto.setThruDate((Timestamp) obj[5]);
		        dto.setHealthCareVisitId((String) obj[6]);
		        dto.setPartyId((String) obj[7]);
		        return dto;
		    });


		    return Utils.buildPaginatedResponse("clinicalHistory", mappedPage);
		}

	
	
}
