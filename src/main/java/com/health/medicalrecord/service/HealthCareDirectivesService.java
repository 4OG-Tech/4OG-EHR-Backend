package com.health.medicalrecord.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareDirectivesAssignDTO;
import com.health.medicalrecord.dto.HealthCareDirectivesDTO;
import com.health.medicalrecord.repository.HealthCareDirectivesAssignRepository;
import com.health.medicalrecord.repository.HealthCareDirectivesRepository;
import com.health.model.entity.HealthCareDirectives;
import com.health.model.entity.HealthCareDirectivesAssign;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import com.health.common.repository.ModuleLabelRepository;

@Service
@RequiredArgsConstructor
public class HealthCareDirectivesService {
	
	private final CommonService commonService;
	private final HealthCareVisitService healthCareVisitService;
	private final HealthCareAuditService auditService;
	private final HealthCareVisitService visitService;
	
	
	private final HealthCareDirectivesRepository healthCareDirectivesRepository;
	private final HealthCareDirectivesAssignRepository healthCareDirectivesAssignRepository;
	private final MedicalrecordLabelService medicalrecordLabelService;
	private final ModuleLabelRepository moduleLabelRepository;

	private static final String MODULE_NAME = "Treatment plan";
	
    public List<HealthCareDirectivesDTO> getDirectives(String patientPartyId, String healthCareVisitId) {
        List<Object[]> rows = healthCareDirectivesRepository.findDirectivesByPatientPartyIdAndVisitId(patientPartyId,healthCareVisitId);
        List<HealthCareDirectivesDTO> result = new ArrayList<>();

        for (Object[] row : rows) {
            HealthCareDirectivesDTO dto = new HealthCareDirectivesDTO();
            dto.setHealthCareDirectiveId(String.valueOf(row[0]));
            dto.setHealthCareVisitId(String.valueOf(row[1]));
            dto.setPatientPartyId(String.valueOf(row[2]));
            dto.setModuleType(String.valueOf(row[3]));
            dto.setDescription(String.valueOf(row[4]));
            dto.setCreatedStamp(String.valueOf(row[5]));
            dto.setLastUpdatedStamp(String.valueOf(row[6]));
            dto.setUserFullName(String.valueOf(row[7]));
            Set<String> labLabels = moduleLabelRepository.findLabelsByModuleAssignId(dto.getHealthCareDirectiveId(), "DIRECTIVES");
            dto.setLabels(labLabels);
            result.add(dto);
        }
        return result;
    }
	
	@Transactional
    public ResponseEntity<Object> saveDirectives(HealthCareDirectivesDTO dto) {
    	
    	String visitId = dto.getHealthCareVisitId();
    	String directivesId = dto.getHealthCareDirectiveId();
    	String patientPartyId = dto.getPatientPartyId();
    	boolean status = false;
    	
    	
		if(Utils.isEmpty(directivesId)) {
			directivesId="";
		}
    	
    	if(Utils.isEmpty(visitId)) {
    		visitId = healthCareVisitService.createHealthRecord(dto.getPatientPartyId());
    	}
    	
    	HealthCareDirectives directives = new HealthCareDirectives();
    	
    	 Optional<HealthCareDirectives> optionalDirectives = healthCareDirectivesRepository.findById(directivesId);
         if(optionalDirectives.isPresent()) {
        	 directives = optionalDirectives.get();
         }
         else{
        	 directivesId = commonService.getNextSequenceValue("HEALTH_CARE_DIRECTIVES");
        	 directives.setHealthCareDirectiveId(directivesId);
         	status = true;
         }
         
         directives.setHealthCareVisitId(visitId);
         directives.setPartyId(patientPartyId);
         directives.setModuleType(dto.getModuleType());
         directives.setDescription(dto.getDescription());
         directives.setUserType(commonService.getUserType(CurrentUserUtils.getRole()));
         directives.setUserFullname(CurrentUserUtils.getFullName());
         
         healthCareDirectivesRepository.save(directives);
         
         visitService.updateVisit(visitId);
         
         dto.setHealthCareVisitId(visitId);
         dto.setHealthCareDirectiveId(directivesId);
         
         //favourites for directives
         
         if(dto.isAddFavourites()) {
        	 HealthCareDirectivesAssignDTO healthCareDirectivesAssignDTO = new HealthCareDirectivesAssignDTO();
        	 healthCareDirectivesAssignDTO.setModuleType(dto.getModuleType());
        	 healthCareDirectivesAssignDTO.setDescription(dto.getDescription());
        	 
        	 boolean isDuplicate = healthCareDirectivesAssignRepository.existsByDoctorPartyIdAndDescription(CurrentUserUtils.getPartyId(), dto.getDescription());
        	 if(isDuplicate) {
                 throw new GlobalException(ResponseMessage.SAVE_FAILED, "This treatment plan already exists as a favourite.");
        	 }
         	 saveFavouriteDirectives(healthCareDirectivesAssignDTO);
         	 
         	List<String> labels = dto.getDirectivelabels();
 	        
       	 medicalrecordLabelService.saveLabels(healthCareDirectivesAssignDTO.getHealthCareDirectiveAssignId(), "DIRECTIVES", labels);
         }
         
         //audit report
         auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, dto.getPatientPartyId(), directivesId);

    	
         if(status) {
         	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
         }
         else {
         	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
         }
	}

	@Transactional
	public ResponseEntity<Object> saveFavouriteDirectives(HealthCareDirectivesAssignDTO dto) {
	    String doctorPartyId = CurrentUserUtils.getPartyId();
		String directivesAssignId = dto.getHealthCareDirectiveAssignId();
		boolean status = false;
		if (Utils.isEmpty(dto.getDescription())){
		       throw new GlobalException(ResponseMessage.SAVE_FAILED, "Description are required.");
		}		 
		boolean isDuplicate = healthCareDirectivesAssignRepository.existsDuplicate(doctorPartyId,dto.getModuleType(),dto.getDescription(), directivesAssignId ) > 0;
		if (isDuplicate) {
			throw new GlobalException(ResponseMessage.SAVE_FAILED, "This treatment plan already exists as a favourite.");
		 }
		
		HealthCareDirectivesAssign directivesAssign = new HealthCareDirectivesAssign();
		if(Utils.isEmpty(directivesAssignId)) {
		    directivesAssignId = commonService.getNextSequenceValue("HEALTH_CARE_DIRECTIVES_ASSIGN");
            directivesAssign.setHealthCareDirectiveAssignId(directivesAssignId);
            status = true;
		}else {
		    Optional<HealthCareDirectivesAssign> optionalDirectivesAssign = healthCareDirectivesAssignRepository.findById(directivesAssignId);
	        if(optionalDirectivesAssign.isPresent()) {
	            directivesAssign = optionalDirectivesAssign.get();
	        }
		}
		
//		Optional<HealthCareDirectivesAssign> optionalDirectivesAssign = healthCareDirectivesAssignRepository.findById(directivesAssignId);
//        if(optionalDirectivesAssign.isPresent()) {
//        	directivesAssign = optionalDirectivesAssign.get();
//        }
//        else{
//        	directivesAssignId = commonService.getNextSequenceValue("HEALTH_CARE_DIRECTIVES_ASSIGN");
//        	directivesAssign.setHealthCareDirectiveAssignId(directivesAssignId);
//        	status = true;
//        }   
		
        directivesAssign.setDoctorPartyId(doctorPartyId);
        directivesAssign.setDescription(dto.getDescription());		
        healthCareDirectivesAssignRepository.save(directivesAssign);
        dto.setHealthCareDirectiveAssignId(directivesAssignId);
		
        if(status) {
        	//Audit Log
        	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " created.";
        	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
         	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
         }
         else {
        	//Audit Log
        	 String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " edited.";
        	 auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
         	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
         }
		
	}
	
	@Transactional
    public ResponseDTO<Object> deleteDirectives(String  directiveId) {
	
		if (Utils.isEmpty(directiveId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Directives ID is missing or invalid.");
        }
		
		HealthCareDirectives directives = healthCareDirectivesRepository.findById(directiveId)
	            .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Diagnosis not found for the provided ID."));

		String visitId = directives.getHealthCareVisitId();
		String patientPartyId = directives.getPartyId();
		
		healthCareDirectivesRepository.delete(directives);
		
		visitService.updateVisit(visitId);
        
        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, directiveId);

		return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
		
	}
	
	@Transactional
	public ResponseEntity<Object> deleteFavouriteDirectives(List<String> directiveAssignIds) {
	    if (Utils.isEmpty(directiveAssignIds)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Directive Assign IDs are missing.");
	    }
	    List<HealthCareDirectivesAssign> existingRecords = healthCareDirectivesAssignRepository.findAllById(directiveAssignIds);
	    if (existingRecords.isEmpty()) {
	        throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No matching Directive Assign records found.");
	    }
	    Set<String> foundIds = existingRecords.stream() .map(HealthCareDirectivesAssign::getHealthCareDirectiveAssignId) .collect(Collectors.toSet());
	    List<String> invalidIds = directiveAssignIds.stream().filter(id -> !foundIds.contains(id)) .toList();
	    healthCareDirectivesAssignRepository.deleteAllById(foundIds);
	    Map<String, Object> response = new HashMap<>();
	    response.put("deletedDirectiveAssignIds", foundIds);
	    response.put("invalidDirectiveAssignIds", invalidIds);
	    
	  //Audit Log
	    String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(foundIds.size() > 1 ? "s" : "")+" deleted.";
	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);

	    return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	}

	
	
	public List<HealthCareDirectivesAssignDTO> getDirectiveAssigns(String search,String labels) {
		 String role = CurrentUserUtils.getRole();
		 String partyId = CurrentUserUtils.getPartyId();
		 String parentPartyId = CurrentUserUtils.getGrandParentId();
		 List<String> doctorPartyIds = AppConstants.OWNER_ROLES.contains(role) ? List.of(partyId) : List.of(parentPartyId, partyId);
		 
		 if(Utils.isEmpty(labels)) {
			 List<Object[]> rows = healthCareDirectivesAssignRepository.findDirectivesWithSearch(doctorPartyIds, search);

		     return rows.stream().map(row -> mapToDTO(row, role, parentPartyId)).collect(Collectors.toList());	
	        }else {
	        	 List<Object[]> rows = healthCareDirectivesAssignRepository.findDirectivesLabelsWithSearch(doctorPartyIds, labels);

	    	     return rows.stream().map(row -> mapToDTO(row, role, parentPartyId)).collect(Collectors.toList());	
	        }
	 }

	private HealthCareDirectivesAssignDTO mapToDTO(Object[] row, String role, String parentPartyId) {
	    HealthCareDirectivesAssignDTO dto = new HealthCareDirectivesAssignDTO();
	    dto.setHealthCareDirectiveAssignId((String) row[0]);
	    dto.setModuleType((String) row[1]);
	    dto.setDescription((String) row[2]);

	    String doctorPartyId = (String) row[3];
	    if (!AppConstants.OWNER_ROLES.contains(role)) {
	        dto.setDataFrom(doctorPartyId.equals(parentPartyId)
	                ? AppConstants.OWNER_ROLE
	                : AppConstants.DOCTOR_ROLE);
	    }

	    return dto;
	}

}
