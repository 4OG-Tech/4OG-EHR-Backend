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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.health.calendar.service.CalendarService;
import com.health.common.repository.HealthCareVisitReasonRepository;
import com.health.common.repository.ModuleLabelRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareSymptomAssignDTO;
import com.health.medicalrecord.dto.HealthCareSymptomRequestDTO;
import com.health.medicalrecord.dto.HealthCareSymptomResponseDTO;
import com.health.medicalrecord.repository.HealthCareSymptomAssignRepository;
import com.health.medicalrecord.repository.HealthCareSymptomRepository;
import com.health.model.entity.HealthCareSymptom;
import com.health.model.entity.HealthCareSymptomAssign;
import com.health.model.entity.HealthCareVisit;
import com.health.model.entity.HealthCareVisitReason;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class HealthCareSymptomService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final CalendarService calendarService;
	private final HealthCareVisitService visitService;
	private final HealthCareAuditService auditService;
	
	private final HealthCareSymptomRepository healthCareSymptomRepository;
	private final HealthCareVisitReasonRepository healthCareVisitReasonRepository;
	private final HealthCareSymptomAssignRepository healthCareSymptomAssignRepository;
	private final MedicalrecordLabelService medicalrecordLabelService;
	private final ModuleLabelRepository moduleLabelRepository;
	
	private static final String MODULE_NAME="Symptom";
	
	public List<HealthCareSymptomResponseDTO> getHealthCareSymptom(String visitId) {
		
		if(Utils.isEmpty(visitId)) {
    		throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Visit ID is missing or invalid.");
    	}
		
		List<Object[]> rows = healthCareSymptomRepository.findRawSymptomData(visitId);
        List<HealthCareSymptomResponseDTO> result = new ArrayList<>();
        
        for (Object[] row : rows) {
            HealthCareSymptomResponseDTO dto = new HealthCareSymptomResponseDTO();
            dto.setHealthCareVisitId((String) row[0]);
            dto.setHealthCareSymptomId((String) row[1]);
            dto.setPatientPartyId((String) row[2]);
            dto.setIcd10Code((String) row[3]);
            dto.setNotes((String) row[4]);
            dto.setDescription((String) row[5]);
            dto.setDurationDays((String) row[6]);
            dto.setFromDate(calendarService.formatTimestamp(row[7]));
            dto.setThruDate(calendarService.formatTimestamp(row[8]));
            dto.setCreatedStamp((String) row[9]);
            dto.setLastUpdatedStamp((String) row[10]);
            dto.setUserFullName((String) row[11]);
            result.add(dto);
            
            Set<String> labLabels = moduleLabelRepository.findLabelsByModuleAssignId(dto.getHealthCareSymptomId(), "SYMPTOM");
            dto.setLabels(labLabels);

        }
        return result;
	}
	@Transactional
    public ResponseEntity<Object> saveSymptoms(HealthCareSymptomRequestDTO dto) {
    	
    	String visitId = dto.getHealthCareVisitId(); 
    	String symptomId = dto.getHealthCareSymptomId();
    	
    	boolean status = false;
    	if(Utils.isEmpty(visitId)) {
    		visitId = healthCareVisitService.createHealthRecord(dto.getPatientPartyId());
    	}
    	
    	if(dto.getDescription().trim().isEmpty()) {
    	    throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"ICD-10-CM description must not be empty.");
    	}

    	Utils.validateLength(dto.getIcd10Code(), 20, "ICD10_CM_ID");
    	Utils.validateLength(dto.getDescription(), 255, "Description");
    	Utils.validateLength(dto.getNotes(), 3000, "Notes");
    	
    	HealthCareSymptom symptom = new HealthCareSymptom();
    	Optional<HealthCareSymptom> optionalSymptom = healthCareSymptomRepository.findById(symptomId);
        if(optionalSymptom.isPresent()) {
        	symptom = optionalSymptom.get();
        }
        else{
        	if(!Utils.isEmpty(dto.getIcd10Code()) && CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) {
        		 throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
            }
        	symptomId = commonService.getNextSequenceValue("HEALTH_CARE_SYMPTOM");
        	symptom.setHealthCareSymptomId(symptomId);
        	status = true;
        }
    	
        symptom.setIcd10CmId(dto.getIcd10Code());
        symptom.setPatient(commonService.fetchPatient(dto.getPatientPartyId()));
        symptom.setFromDate(dto.getFromDate());
        symptom.setShortDescription(dto.getDescription());
        symptom.setDescription(dto.getNotes());
        symptom.setDurationDays(dto.getDurationDays());
        symptom.setUserFullName(CurrentUserUtils.getFullName());
    	
        healthCareSymptomRepository.save(symptom);
        
        if(dto.isAddFavourites()) {
        	HealthCareSymptomAssignDTO symptomAssignDTO = new HealthCareSymptomAssignDTO();
        	symptomAssignDTO.setIcd10Code(dto.getIcd10Code());
        	symptomAssignDTO.setDescription(dto.getDescription());
        	symptomAssignDTO.setNotes(dto.getNotes());
        	
        	saveFavoriteSymptoms(symptomAssignDTO , (List<String>) dto.getLabels());
        	
//            List<String> labels = dto.getLabels();
//            
//        	medicalrecordLabelService.saveLabels(symptomAssignDTO.getHealthCareSymptomAssignId(), "SYMPTOM", labels);
        }
        
        auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, dto.getPatientPartyId(), symptomId);

        HealthCareSymptomResponseDTO healthCareSymptomResponseDTO = new HealthCareSymptomResponseDTO();
        healthCareSymptomResponseDTO.setHealthCareVisitId(visitId);
        healthCareSymptomResponseDTO.setHealthCareSymptomId(symptomId);
        healthCareSymptomResponseDTO.setIcd10Code(dto.getIcd10Code());
        healthCareSymptomResponseDTO.setFromDate(calendarService.formatTimestamp(symptom.getFromDate()));
        healthCareSymptomResponseDTO.setPatientPartyId(dto.getPatientPartyId());
        healthCareSymptomResponseDTO.setDescription(dto.getDescription());
        healthCareSymptomResponseDTO.setNotes(dto.getNotes());
        healthCareSymptomResponseDTO.setDurationDays(dto.getDurationDays());
        
        visitService.updateVisit(visitId);
    	
        if(status) {
        	HealthCareVisitReason healthCareVisitReason = new HealthCareVisitReason();
        	String healthCareVisitReasonId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_REASON");
        	healthCareVisitReason.setId(healthCareVisitReasonId);	
        	healthCareVisitReason.setSymptom(symptom);
        	HealthCareVisit healthCareVisit = new HealthCareVisit();
        	healthCareVisit.setHealthCareVisitId(visitId);
        	healthCareVisitReason.setVisit(healthCareVisit);
        	healthCareVisitReasonRepository.save(healthCareVisitReason);
        	return ResponseDTO.gsonResponse(ResponseDTO.created(healthCareSymptomResponseDTO, ResponseMessage.SAVE_SUCCESS)); 
        }
        else {
        	return ResponseDTO.gsonResponse(ResponseDTO.success(healthCareSymptomResponseDTO, ResponseMessage.UPDATE_SUCCESS)); 
        }
    	
	}
	
	@Transactional
    public ResponseEntity<Object> saveFavoriteSymptoms(HealthCareSymptomAssignDTO dto , List<String> labels ) {
    	String  symptomAssignId = dto.getHealthCareSymptomAssignId();
    	String doctorPartyId = CurrentUserUtils.getPartyId();
    	boolean status = false;
    	
    	boolean isDuplicate = Utils.isEmpty(symptomAssignId)
    		    ? healthCareSymptomAssignRepository
    		        .existsByIcd10CmIdAndShortDescriptionAndDoctorPartyId(dto.getIcd10Code(), dto.getDescription(), doctorPartyId)
    		    : healthCareSymptomAssignRepository
    		        .existsByIcd10CmIdAndShortDescriptionAndDoctorPartyIdAndHealthCareSymptomAssignIdNot(
    		            dto.getIcd10Code(), dto.getDescription(), doctorPartyId, symptomAssignId);

    	if(isDuplicate)
    		  throw new GlobalException(ResponseMessage.FAVOURITE_ITEM_ALREADY_EXISTS,MODULE_NAME + " already exists in favorites.");
    	
    	if (Utils.isEmpty(symptomAssignId)) {
    		if(!Utils.isEmpty(dto.getIcd10Code()) && CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) {
    			 throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
            }
    		symptomAssignId = commonService.getNextSequenceValue("HEALTH_CARE_SYMPTOM_ASSIGN");
    		status = true;
    	} else {
    		Optional<HealthCareSymptomAssign> optionalSymptomAssign = healthCareSymptomAssignRepository.findById(symptomAssignId);       	
        	if(optionalSymptomAssign.isEmpty()) {
        		throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Data not found with this ID:" + symptomAssignId);
        	}
    	}
    	HealthCareSymptomAssign symptomAssign = new HealthCareSymptomAssign();
    	symptomAssign.setHealthCareSymptomAssignId(symptomAssignId);
    	symptomAssign.setIcd10CmId(dto.getIcd10Code());
    	symptomAssign.setDoctor(commonService.fetchPartyId(doctorPartyId));
    	symptomAssign.setShortDescription(dto.getDescription());
    	symptomAssign.setDescription(dto.getNotes());
    	
    	healthCareSymptomAssignRepository.save(symptomAssign);
    	
    	//List<String> labels = dto.getLabels();
        
    	medicalrecordLabelService.saveLabels(symptomAssign.getHealthCareSymptomAssignId(), "SYMPTOM", labels);

	  
    	if(status) {
    		String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " created.";
    	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
    		return ResponseDTO.gsonResponse(ResponseDTO.created(null, ResponseMessage.SAVE_SUCCESS));
    	}else {
    		String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " edited.";
    	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
    		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
    	}
	}
	
	@Transactional
    public ResponseDTO<Object> deleteSymptom(String symptomId) {
        if (Utils.isEmpty(symptomId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Symptom ID is missing or invalid.");
        }

        HealthCareSymptom symptom = healthCareSymptomRepository.findById(symptomId)
            .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Symptom not found for the provided ID."));

        List<Object[]> results = healthCareVisitReasonRepository.findVisitReasonIdAndVisitIdBySymptomId(symptomId);
        if (Utils.isEmpty(results)) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No visit reason found for the given Symptom ID.");
        }
        Object[] result = results.get(0);

        String visitReasonId = String.valueOf(result[0]);
        String visitId = String.valueOf(result[1]);
        String patientPartyId = symptom.getPatient().getPartyId();

        healthCareVisitReasonRepository.deleteById(visitReasonId);
        healthCareSymptomRepository.delete(symptom);
        
        visitService.updateVisit(visitId);
        
        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, symptomId);

        return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
    }
	
	@Transactional
	public ResponseEntity<Object> deleteFavoriteSymptoms(HealthCareSymptomAssignDTO dto) {
	    if (Utils.isEmpty(dto.getSymptomAssignIds())) 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Symptom Assign IDs is missing");

	    List<HealthCareSymptomAssign> existingRecords = healthCareSymptomAssignRepository.findAllById(dto.getSymptomAssignIds());

	    if (existingRecords.isEmpty()) 
	        throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No matching Symptom Assign records found.");

	    Set<String> foundIds = existingRecords.stream().map(HealthCareSymptomAssign::getHealthCareSymptomAssignId).collect(Collectors.toSet());
	    List<String> invalidIds = dto.getSymptomAssignIds().stream().filter(id -> !foundIds.contains(id)) .toList();

	    healthCareSymptomAssignRepository.deleteAllById(foundIds);

	    Map<String, Object> response = new HashMap<>();
	    response.put("deletedSymptomAssignIds", foundIds);
	    response.put("invalidSymptomAssignIds", invalidIds);

	    String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(foundIds.size() > 1 ? "s" : "")+" deleted.";
	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);
	    return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	}

	
	@Transactional
    public ResponseEntity<Object> updateOldSymptoms(HealthCareSymptomRequestDTO dto) {
        String symptomId = dto.getHealthCareSymptomId();
        String visitId = dto.getHealthCareVisitId();

        if (Utils.isEmpty(symptomId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Symptom ID is required.");
        }
        
        Optional<HealthCareSymptom> optionalSymptom = healthCareSymptomRepository.findById(symptomId);
        if (!optionalSymptom.isPresent()) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Symptom not found for the provided ID.");
        }

        HealthCareSymptom symptom = optionalSymptom.get();
        symptom.setThruDate(Utils.getSQLTimestamp());
        String patientPartyId = optionalSymptom.get().getPatient().getPartyId();
        healthCareSymptomRepository.save(symptom);
        
        // Build audit log
        auditService.ehrAuditLog(MODULE_NAME,"Cured", visitId, patientPartyId, symptomId);

        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
    }
	
	public Page<HealthCareSymptomResponseDTO> getPastSymptoms(String patientPartyId,String visitId, String type, Pageable pageable) {
	    Page<Object[]> page;

	    if ("cured".equalsIgnoreCase(type)) {
	        page = healthCareSymptomRepository.findPastSymptomData(patientPartyId, pageable);
	    } else if ("uncured".equalsIgnoreCase(type)) {
	        page = healthCareSymptomRepository.findUncuredSymptomData(patientPartyId,visitId, pageable);
	    } else {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Type is invalid or Empty");
	    }

	    List<HealthCareSymptomResponseDTO> dtos = page.getContent().stream().map(row -> {
	        HealthCareSymptomResponseDTO dto = new HealthCareSymptomResponseDTO();
	        dto.setHealthCareVisitId((String) row[0]);
	        dto.setHealthCareSymptomId((String) row[1]);
	        dto.setPatientPartyId((String) row[2]);
	        dto.setIcd10Code((String) row[3]);
	        dto.setDescription((String) row[4]);
	        dto.setNotes((String) row[5]);
	        dto.setDurationDays((String) row[6]);
	        dto.setFromDate(calendarService.formatTimestamp(row[7]));
	        dto.setThruDate(calendarService.formatTimestamp(row[8]));
	        return dto;
	    }).toList();

	    return new PageImpl<>(dtos, pageable, page.getTotalElements());
	}

	public List<HealthCareSymptomAssignDTO> getSymptomsByDoctorPartyId(String search,String labels) {
	    String role = CurrentUserUtils.getRole();
	    String partyId = CurrentUserUtils.getPartyId();
	    String parentPartyId = CurrentUserUtils.getGrandParentId();
	    
	    List<String> doctorPartyIds = 
	    	    List.of("HOSPITAL-OWNER", "HOSPITAL").contains(role.toUpperCase())
	    	        ? List.of(partyId)
	    	        : List.of(parentPartyId, partyId);

	    if(Utils.isEmpty(labels)) {
	    	List<Object[]> rows = healthCareSymptomAssignRepository.findSymptomAssignsWithoutPagination(doctorPartyIds,search);
	    	return rows.stream().map(row -> {
	            HealthCareSymptomAssignDTO dto = new HealthCareSymptomAssignDTO();
	            dto.setHealthCareSymptomAssignId((String) row[0]);
	            dto.setIcd10Code((String) row[1]);
	            dto.setDescription((String) row[2]);
	            dto.setNotes((String) row[3]);
	            String doctorPartyIdInRow = (String) row[4];

	            if (!AppConstants.OWNER_ROLES.contains(role)) {
		            dto.setDataFrom(doctorPartyIdInRow.equals(parentPartyId) ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE);
		        }
	            return dto;
	        }).collect(Collectors.toList());
        }else {
        	List<Object[]> rows = healthCareSymptomAssignRepository.findSymptomAssignsLabelsWithoutPagination(doctorPartyIds,labels);        
        	return rows.stream().map(row -> {
                HealthCareSymptomAssignDTO dto = new HealthCareSymptomAssignDTO();
                dto.setHealthCareSymptomAssignId((String) row[0]);
                dto.setIcd10Code((String) row[1]);
                dto.setDescription((String) row[2]);
                dto.setNotes((String) row[3]);
                String doctorPartyIdInRow = (String) row[4];

                if (!AppConstants.OWNER_ROLES.contains(role)) {
    	            dto.setDataFrom(doctorPartyIdInRow.equals(parentPartyId) ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE);
    	        }
                return dto;
            }).collect(Collectors.toList());
        }
    }
		

}
