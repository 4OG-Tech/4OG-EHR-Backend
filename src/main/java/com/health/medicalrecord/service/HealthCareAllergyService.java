package com.health.medicalrecord.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.common.repository.DescriptionSRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareAllergyRequestDTO;
import com.health.medicalrecord.dto.HealthCareAllergyResponseDTO;
import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.medicalrecord.repository.HealthCareAllergyRepository;
import com.health.model.entity.HealthCareAllergy;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareAllergyService {

	private final CommonService commonService;
	private final HealthCareVisitService healthCareVisitService;
	private final HealthCareAuditService auditService;
	private final HealthCareVisitService visitService;
	
    private final HealthCareAllergyRepository healthCareAllergyRepository;
    private final DescriptionSRepository descriptionSRepository;
    
    private static final String MODULE_NAME ="Allergy";
    private static final String DRUG_ALLERGY="drug allergy";
    private static final String FOOD_ALLERGY="food allergy";
    private static final String OTHER_ALLERGY="other allergy";
    
    
    public List<HealthCareAllergyResponseDTO> getAllergiesByPatientPartyId(String patientPartyId) {
    	
    	if(Utils.isEmpty(patientPartyId)) {
    		throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Patient ID is missing or invalid.");
    	}
    	
        List<Object[]> rows = healthCareAllergyRepository.findAllergiesByPatientPartyId(patientPartyId);
        return mapAllergyRows(rows);
    }
    
    public List<HealthCareAllergyResponseDTO> getAllergiesByVisitId(String visitId) {
    	
    	if(Utils.isEmpty(visitId)) {
    		throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Visit ID is missing or invalid.");
    	}
    	
        List<Object[]> rows = healthCareAllergyRepository.findAllergiesByVisitId(visitId);
        return mapAllergyRows(rows);

    }
    
    private List<HealthCareAllergyResponseDTO> mapAllergyRows(List<Object[]> rows) {
        List<HealthCareAllergyResponseDTO> result = new ArrayList<>();
        for (Object[] row : rows) {
            HealthCareAllergyResponseDTO dto = new HealthCareAllergyResponseDTO();
            dto.setHealthCareAllergyId((String) row[0]);
            dto.setPatientPartyId((String) row[1]);
            dto.setHealthCareVisitId((String) row[2]);
            dto.setAllergyType((String) row[3]);
            dto.setAllergen((String) row[4]);
            dto.setReaction((String) row[5]);
            dto.setDescription((String) row[6]);
            dto.setSnomedCt((String) row[7]);
            dto.setRxnorm((String) row[8]);
            dto.setShortDescription((String) row[9]);
            dto.setStatus((String) row[10]);
            dto.setSeverity((String) row[11]);
            dto.setOnSet((String) row[12]);
            dto.setCreatedStamp(row[13] != null ? row[13].toString() : null);
            dto.setLastUpdatedStamp(row[14] != null ? row[14].toString() : null);
            dto.setUserFullName((String) row[15]);
            result.add(dto);
        }
        return result;
    }
    
    public ResponseEntity<Map<String, Object>> getAllergiesByPatientPartyId(String patientPartyId, String search,String visitId, Pageable pageable) {

        if (Utils.isEmpty(patientPartyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Patient ID is missing or invalid.");
        }

        Page<Object[]> pageData = healthCareAllergyRepository.searchAllergiesByPatientPartyId(patientPartyId, search,visitId, pageable);
        Page<HealthCareAllergyResponseDTO> mappedPage = pageData.map(this::convertToDTO);

        return Utils.buildPaginatedResponse("allergies", mappedPage);
    }

    private HealthCareAllergyResponseDTO convertToDTO(Object[] row) {
        HealthCareAllergyResponseDTO dto = new HealthCareAllergyResponseDTO();
        dto.setHealthCareAllergyId((String) row[0]);
        dto.setPatientPartyId((String) row[1]);
        dto.setHealthCareVisitId((String) row[2]);
        dto.setAllergyType((String) row[3]);
        dto.setAllergen((String) row[4]);
        dto.setReaction((String) row[5]);
        dto.setDescription((String) row[6]);
        dto.setSnomedCt((String) row[7]);
        dto.setRxnorm((String) row[8]);
        dto.setShortDescription((String) row[9]);
        dto.setStatus((String) row[10]);
        dto.setSeverity((String) row[11]);
        dto.setOnSet((String) row[12]);
        return dto;
    }
    
    public List<MedicalCodeDTO> searchAllergyReactions(String searchString) {
        return descriptionSRepository.findAllergyReaction(searchString);
    }

    @Transactional
    public ResponseEntity<Object> saveAllergy(HealthCareAllergyRequestDTO dto) {
    	
    	String visitId = dto.getHealthCareVisitId();
    	String healthCareAllergyId = dto.getHealthCareAllergyId();
    	boolean status = false;
    	
    	if(Utils.isEmpty(visitId)) {
    		visitId = healthCareVisitService.createHealthRecord(dto.getPatientPartyId());
    	}
    	
        HealthCareAllergy allergy = new HealthCareAllergy();
        
        Optional<HealthCareAllergy> optionalAllergy = healthCareAllergyRepository.findById(healthCareAllergyId);
        if(optionalAllergy.isPresent()) {
        	allergy = optionalAllergy.get();
        }
        else{
        	healthCareAllergyId = commonService.getNextSequenceValue("HEALTH_CARE_ALLERGY");
        	allergy.setHealthCareAllergyId(healthCareAllergyId);
        	status = true;
        }
        
        allergy.setAllergyType(dto.getAllergyType());
        
        if(dto.getAllergyType().equals(DRUG_ALLERGY)){
        	if(Utils.isEmpty(dto.getAllergencodeId())) {
        		allergy.setAllergen(dto.getAllergen());
        		allergy.setSnomedCt(null);
        		allergy.setRxnorm(null);
        		allergy.setShortDescription(null);
        	} else {
        		allergy.setRxnorm(dto.getAllergencodeId());
        		allergy.setAllergen(null);
        		allergy.setSnomedCt(null);
        	}
        }
        else if(dto.getAllergyType().equals(FOOD_ALLERGY)){
        	if(Utils.isEmpty(dto.getAllergencodeId())) {
        		allergy.setAllergen(dto.getAllergen());
        		allergy.setSnomedCt(null);
        		allergy.setRxnorm(null);
        		allergy.setShortDescription(null);
        	} else {
        		allergy.setSnomedCt(dto.getAllergencodeId());
        		allergy.setAllergen(null);
        		allergy.setRxnorm(null);
        	}
        }
        else if(dto.getAllergyType().equals(OTHER_ALLERGY)) {
        	allergy.setAllergen(dto.getAllergen());
    		allergy.setSnomedCt(null);
    		allergy.setRxnorm(null);
    		allergy.setShortDescription(null);
        }
        allergy.setPatient(commonService.fetchPatient(dto.getPatientPartyId()));
        allergy.setHealthCareVisit(commonService.fetchHealthCareVisit(visitId));
        
        allergy.setReaction(dto.getReaction());
        allergy.setSeverity(dto.getSeverity());
        allergy.setOnSet(!Utils.isEmpty(dto.getFromDate()) ? dto.getFromDate().toString() : null);
        allergy.setDescription(dto.getNotes());
        allergy.setShortDescription(dto.getDescription());
        allergy.setStatus(dto.getStatus());
        allergy.setUpdatedTimestamp(Utils.getSQLTimestamp());
        allergy.setUserType(commonService.getUserType(CurrentUserUtils.getRole()));
        allergy.setUserFullName(CurrentUserUtils.getFullName());

        healthCareAllergyRepository.save(allergy);
        
        HealthCareAllergyResponseDTO allergyResponseDTO = new HealthCareAllergyResponseDTO();

        allergyResponseDTO.setHealthCareAllergyId(healthCareAllergyId);
        allergyResponseDTO.setPatientPartyId(dto.getPatientPartyId());
        allergyResponseDTO.setHealthCareVisitId(visitId);
        allergyResponseDTO.setAllergen(allergy.getAllergen());
        allergyResponseDTO.setRxnorm(allergy.getRxnorm());
        allergyResponseDTO.setSnomedCt(allergy.getSnomedCt());
        allergyResponseDTO.setAllergyType(dto.getAllergyType());
        allergyResponseDTO.setPatientPartyId(dto.getPatientPartyId());
        allergyResponseDTO.setReaction(dto.getReaction());
        allergyResponseDTO.setDescription(allergy.getDescription());
        allergyResponseDTO.setShortDescription(allergy.getShortDescription());
        allergyResponseDTO.setStatus(allergy.getStatus());
        allergyResponseDTO.setOnSet( !Utils.isEmpty(dto.getFromDate()) ? dto.getFromDate().toString() : null);
        
        visitService.updateVisit(visitId);
        
        // Build audit log
        auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, dto.getPatientPartyId(), healthCareAllergyId);

        if(status) {
        	return ResponseDTO.gsonResponse(ResponseDTO.created(allergyResponseDTO, ResponseMessage.SAVE_SUCCESS)); 
        }
        else {
        	return ResponseDTO.gsonResponse(ResponseDTO.success(allergyResponseDTO, ResponseMessage.UPDATE_SUCCESS)); 
        }
    }
    
    @Transactional
    public ResponseDTO<Object> deleteAllergy(String allergyId) {

    	// Check if healthCareAllergyId is missing or invalid
        if (Utils.isEmpty(allergyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Allergy ID is missing or invalid.");
        }
        
        Optional<HealthCareAllergy> optionalAllergy = healthCareAllergyRepository.findById(allergyId);
        
        if(!optionalAllergy.isPresent()) {
        	throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Allergy not found for the provided ID.");
        }
        
        HealthCareAllergy allergy = optionalAllergy.get();
        String visitId = allergy.getHealthCareVisit().getHealthCareVisitId();
        String patientPartyId = allergy.getPatient().getPartyId();
        healthCareAllergyRepository.delete(allergy);
        
        visitService.updateVisit(visitId);
        // Log audit
        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, allergyId);

    	
        return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
    	
    }
    
}
