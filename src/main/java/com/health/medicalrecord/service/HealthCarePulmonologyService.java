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
import com.health.medicalrecord.dto.HealthCarePulmonologyDTO;
import com.health.medicalrecord.repository.HealthCarePulmonologyRepository;
import com.health.model.entity.HealthCarePulmonology;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCarePulmonologyService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	
	
	private final HealthCarePulmonologyRepository healthCarePulmonologyRepository;
	
	private static final String MODULE_NAME = "Pulmonology";
	
	
	public HealthCarePulmonologyDTO getPulmonology(String visitId) {
		
		if(Utils.isEmpty(visitId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Visit Id is missing or invalid.");
		}
		
		HealthCarePulmonology pulmonology = healthCarePulmonologyRepository.findByHealthCareVisitId(visitId).orElse(null);	
	    if (pulmonology == null) {
	        return null; 
	    }

		
		HealthCarePulmonologyDTO dto = new HealthCarePulmonologyDTO();
		dto.setHealthCarePulmonologyId(pulmonology.getHealthCarePulmonologyId());
		dto.setHealthCareVisitId(pulmonology.getHealthCareVisitId());
		dto.setMainConcern(Utils.convertStringToArray(pulmonology.getMainConcerns()));
		if(!Utils.isEmpty(pulmonology.getConcernDuration())) {
			String[] durationArr =  pulmonology.getConcernDuration().split(" ");
			dto.setConcernDuration(durationArr[0]);
			dto.setConcernDurationUnit(durationArr[1]);
		}
		dto.setOnset(pulmonology.getOnset());
		dto.setProgression(pulmonology.getProgression());
		dto.setCoughType(pulmonology.getCoughType());
		dto.setFrequencyType(pulmonology.getCoughFrequency());
		dto.setSputumType(pulmonology.getSputum());
		dto.setDyspneaSeverity(pulmonology.getDyspneaSeverity());
		dto.setDyspneaType(pulmonology.getDyspneaType());
		dto.setWheezing(pulmonology.getWheezing());
		dto.setHemoptysis(pulmonology.getHemoptysis());
		dto.setCreateDated(pulmonology.getCreatedStamp().toString());
 	    dto.setLastUpdated(pulmonology.getLastUpdatedStamp().toString());
 	    dto.setCreatedBy(commonService.getFullNameByPartyId(pulmonology.getDoctorPartyId()));
		return dto;
	}
	
	@Transactional
	public ResponseEntity<Object> saveAndUpdatePulmonology(HealthCarePulmonologyDTO dto) {
		
		String visitId = dto.getHealthCareVisitId();
		String patientPartyId = dto.getPartyId();
		String pulmonologyId = dto.getHealthCarePulmonologyId();
		
		if (Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient PartyId is invalid ");
		}
		
		String mainConcerns = Utils.validateMultiSelectField(1000, dto.getMainConcern(), "Main concerns");
		
		boolean status = false;
		
		visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
		
		HealthCarePulmonology pulmonology;
		
		if(Utils.isEmpty(pulmonologyId)) {
			
			Optional<HealthCarePulmonology> existingPulmonology = healthCarePulmonologyRepository.findByHealthCareVisitId(visitId);
			
			if (existingPulmonology.isPresent()) {
		        throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS,"Pulmonology record already exists for visit ID: " + visitId);
		    }
			
			pulmonologyId = commonService.getNextSequenceValue("HEALTH_CARE_PULMONOLOGY_ID");
			pulmonology = new HealthCarePulmonology();
			pulmonology.setHealthCarePulmonologyId(pulmonologyId);
			status = true;
			
		}
		else {
			pulmonology = healthCarePulmonologyRepository.findById(pulmonologyId)
					      .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Pulmonology record not found!"));
		}
		
		pulmonology.setHealthCareVisitId(visitId);
		pulmonology.setPartyId(patientPartyId);
		pulmonology.setDoctorPartyId(CurrentUserUtils.getPartyId());
		pulmonology.setMainConcerns(mainConcerns);
		String duration = dto.getConcernDuration() +" "+ dto.getConcernDurationUnit();
		pulmonology.setConcernDuration(duration);
		pulmonology.setOnset(dto.getOnset());
		pulmonology.setProgression(dto.getProgression());
		pulmonology.setCoughType(dto.getCoughType());
		pulmonology.setCoughFrequency(dto.getFrequencyType());
		pulmonology.setSputum(dto.getSputumType());
		pulmonology.setDyspneaSeverity(dto.getDyspneaSeverity());
		pulmonology.setDyspneaType(dto.getDyspneaType());
		pulmonology.setWheezing(dto.getWheezing());
		pulmonology.setHemoptysis(dto.getHemoptysis());
		
		healthCarePulmonologyRepository.save(pulmonology);
		
		dto.setHealthCarePulmonologyId(pulmonologyId);
		dto.setHealthCareVisitId(visitId);
		
		auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId, pulmonologyId);
		
		if (status) {
			return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
		} else {
			return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
		}
		
	}
	
	@Transactional
	public ResponseEntity<Object> deletePulmonology(String pulmonologyId) {
		
		if(Utils.isEmpty(pulmonologyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Pulmonology Id is missing or invalid.");
		}
		Optional<HealthCarePulmonology> pulmonologyOptional = healthCarePulmonologyRepository.findById(pulmonologyId);
		
		if(pulmonologyOptional.isEmpty()) {
			throw new GlobalException(ResponseMessage.NOT_FOUND, "The Pulmonology record not found for the given ID.");
		}
		
		HealthCarePulmonology pulmonology = pulmonologyOptional.get();
		String visitId = pulmonology.getHealthCareVisitId();
		String patientPartyId = pulmonology.getPartyId();
		
		healthCarePulmonologyRepository.delete(pulmonology);
		healthCareVisitService.updateHealthRecord(visitId);
		
		auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, pulmonologyId);
		
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	}

}