package com.health.medicalrecord.service;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareDermatologyDTO;
import com.health.medicalrecord.repository.HealthCareDermatologyRepository;
import com.health.model.entity.HealthCareDermatology;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareDermatologyService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	
	
	private final HealthCareDermatologyRepository healthCareDermatologyRepository;
	
	private static final String MODULE_NAME = "Dermatology";
	
	
	public HealthCareDermatologyDTO getDermatology(String visitId) {
		
		if(Utils.isEmpty(visitId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Visit Id is missing or invalid.");
		}
		
		HealthCareDermatology dermatology = healthCareDermatologyRepository.findByHealthCareVisitId(visitId).orElse(null);	
	    if (dermatology == null) {
	        return null; 
	    }
	
		
		HealthCareDermatologyDTO dto = new HealthCareDermatologyDTO();
		dto.setHealthCareDermatologyId(dermatology.getHealthCareDermatologyId());
		dto.setHealthCareVisitId(dermatology.getHealthCareVisitId());
		dto.setSkinColour(dermatology.getSkinColour());
		dto.setSkinType(dermatology.getSkinType());
		dto.setSkinFindingsType(dermatology.getSkinFindingsType());
		dto.setSkinFindingsColour(dermatology.getSkinFindingsColour());
		dto.setSkinFindingsShape(dermatology.getSkinFindingsShape());
		dto.setSkinFindingsTexture(dermatology.getSkinFindingsTexture());
		dto.setSkinDescription(dermatology.getSkinDescription());
		dto.setHairScalpCondition(dermatology.getHairScalpCondition());
		dto.setHairType(dermatology.getHairType());
		dto.setHairDensity(dermatology.getHairDensity());
		dto.setHairDescription(dermatology.getHairDescription());
		dto.setHairBreakage(dermatology.getHairBreakage());
		dto.setPatternOfHairLoss(dermatology.getPatternOfHairLoss());
		dto.setHairConditions(Utils.convertStringToArray(dermatology.getHairConditions()));
		dto.setNailShape(dermatology.getNailShape());
		dto.setNailColour(dermatology.getNailColour());
		dto.setNailTexture(dermatology.getNailTexture());
		dto.setNailInvolvement(dermatology.getNailInvolvement());
		dto.setNailSurfaceChanges(dermatology.getNailSurfaceChanges());
		dto.setNailDescription(dermatology.getNailDescription());
		dto.setCreateDated(dermatology.getCreatedStamp().toString());
	    dto.setLastUpdated(dermatology.getLastUpdatedStamp().toString());
	    dto.setCreatedBy(commonService.getFullNameByPartyId(dermatology.getDoctorPartyId()));
		return dto;
	}
	
	@Transactional
	public ResponseEntity<Object> saveAndUpdateDermatology(HealthCareDermatologyDTO dto) {
		
		String visitId = dto.getHealthCareVisitId();
		String patientPartyId = dto.getPartyId();
		String dermatologyId = dto.getHealthCareDermatologyId();
		
		if (Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient PartyId is invalid ");
		}
		
		String hairConditions = Utils.validateMultiSelectField(500, dto.getHairConditions(), "Hair conditions");
		
		boolean status = false;
		
		//create and update health record visit Status	
		visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
		
		HealthCareDermatology dermatology;
		
		if(Utils.isEmpty(dermatologyId)) {
			
			Optional<HealthCareDermatology> existingDermatology = healthCareDermatologyRepository.findByHealthCareVisitId(visitId);
			
			if (existingDermatology.isPresent()) {
		        throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS,"Dermatology record already exists for visit ID: " + visitId);
		    }
			
			dermatologyId = commonService.getNextSequenceValue("HEALTH_CARE_DERMATOLOGY_ID");
			dermatology = new HealthCareDermatology();
			dermatology.setHealthCareDermatologyId(dermatologyId);
			status = true;
			
		}
		else {
			// Fetch existing record (or throw exception if not found)
			dermatology = healthCareDermatologyRepository.findById(dermatologyId)
					      .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Dermatology record not found!"));
		}
		
		dermatology.setHealthCareVisitId(visitId);
		dermatology.setPartyId(patientPartyId);
		dermatology.setDoctorPartyId(CurrentUserUtils.getPartyId());
		dermatology.setSkinColour(dto.getSkinColour());
		dermatology.setSkinType(dto.getSkinType());
		dermatology.setSkinFindingsType(dto.getSkinFindingsType());
		dermatology.setSkinFindingsColour(dto.getSkinFindingsColour());
		dermatology.setSkinFindingsShape(dto.getSkinFindingsShape());
		dermatology.setSkinFindingsTexture(dto.getSkinFindingsTexture());
		dermatology.setSkinDescription(dto.getSkinDescription());
		dermatology.setHairScalpCondition(dto.getHairScalpCondition());
		dermatology.setHairType(dto.getHairType());
		dermatology.setHairDensity(dto.getHairDensity());
		dermatology.setHairDescription(dto.getHairDescription());
		dermatology.setHairBreakage(dto.getHairBreakage());
		dermatology.setPatternOfHairLoss(dto.getPatternOfHairLoss());
		dermatology.setHairConditions(hairConditions);
		dermatology.setNailShape(dto.getNailShape());
		dermatology.setNailColour(dto.getNailColour());
		dermatology.setNailTexture(dto.getNailTexture());
		dermatology.setNailInvolvement(dto.getNailInvolvement());
		dermatology.setNailSurfaceChanges(dto.getNailSurfaceChanges());
		dermatology.setNailDescription(dto.getNailDescription());
		// Save the dermatology record
		
		healthCareDermatologyRepository.save(dermatology);
		
		dto.setHealthCareDermatologyId(dermatologyId);
		dto.setHealthCareVisitId(visitId);
		
		// Log the audit trail
		auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId,dermatologyId);
		
		if (status) {
			return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
		} else {
			return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
		}
		
	}
	
	@Transactional
	public ResponseEntity<Object> deleteDermatology(String dermatologyId) {
		
		if(Utils.isEmpty(dermatologyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Dermatology Id is missing or invalid.");
		}
		Optional<HealthCareDermatology> dermatologyOptional = healthCareDermatologyRepository.findById(dermatologyId);
		
		if(dermatologyOptional.isEmpty()) {
			throw new GlobalException(ResponseMessage.NOT_FOUND, "The Dermatology record not found for the given ID.");
		}
		
		HealthCareDermatology dermatology = dermatologyOptional.get();
		String visitId = dermatology.getHealthCareVisitId();
		String patientPartyId = dermatology.getPartyId();
		
		healthCareDermatologyRepository.delete(dermatology);
		healthCareVisitService.updateHealthRecord(visitId);
		
		// Log the audit trail
		auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, dermatologyId);
		
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	}

}
