package com.health.medicalrecord.service;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareNeurologyDTO;
import com.health.medicalrecord.repository.HealthCareNeurologyRepository;
import com.health.model.entity.HealthCareNeurology;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareNeurologyService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	
	private final HealthCareNeurologyRepository healthcareNeurologyRepository;
	
	private static final String MODULE_NAME = "Neurology";
	
	
	// get API for Neurology details
	public HealthCareNeurologyDTO getNeurology(String visitId) {
		
		if(Utils.isEmpty(visitId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Visit Id is missing or invalid.");
		}
		
		HealthCareNeurology neurology = healthcareNeurologyRepository.findByHealthCareVisitId(visitId).orElse(null);	
	    if (neurology == null) {
	        return null; // or use: return ResponseEntity.noContent().build();
	    }
	
		HealthCareNeurologyDTO dto = new HealthCareNeurologyDTO();
		dto.setHealthCareNeurologyId(neurology.getHealthCareNeurologyId());
		dto.setHealthCareVisitId(neurology.getHealthCareVisitId());
		dto.setPatientPartyId(neurology.getPartyId());
		dto.setMuscleStrength(neurology.getMuscleStrength());
		dto.setSensoryCheck(neurology.getSensoryCheck());
		dto.setBasicSensoryCheckText(neurology.getBasicSensoryCheckText());
		dto.setDeepTendonReflexes(neurology.getDeepTendonReflexes());
		dto.setCranialNerveScreening(neurology.getCranialNerveScreening());
		dto.setGaitBalance(neurology.getGaitBalance());
		dto.setMentalStatus(neurology.getMentalStatus());
		dto.setConsciousnessLevel(neurology.getConsciousnessLevel());
	    dto.setCreateDated(neurology.getCreatedStamp().toString());
	    dto.setLastUpdated(neurology.getLastUpdatedStamp().toString());
	    dto.setCreatedBy(commonService.getFullNameByPartyId(neurology.getDoctorPartyId()));
		return dto;
	}
	
	// save API for Neurology details
	@Transactional
	public ResponseEntity<Object> saveAndUpdateNeurology(HealthCareNeurologyDTO dto) {
		
		String visitId = dto.getHealthCareVisitId();
		String patientPartyId = dto.getPatientPartyId();
		String neurologyId = dto.getHealthCareNeurologyId();
		
		if(Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient Party Id is missing or invalid.");
		}
		
		boolean status = false;
		//create and update health record visit Status	
		visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
		
		HealthCareNeurology neurology;
		
		if(Utils.isEmpty(neurologyId)) {
			Optional<HealthCareNeurology> existingNeurology = healthcareNeurologyRepository.findByHealthCareVisitId(visitId);
			
			if (existingNeurology.isPresent()) {
		        throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS,"Neurology record already exists for visit ID: " + visitId);
		    }
			
			neurologyId = commonService.getNextSequenceValue("HEALTH_CARE_NEUROLOGY_ID");
			neurology = new HealthCareNeurology();
			neurology.setHealthCareNeurologyId(neurologyId);
			status = true;
			
		}
		else {
			// Fetch existing record (or throw exception if not found)
			neurology = healthcareNeurologyRepository.findById(neurologyId)
		        .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Neurology record not found!"));
		}
		
		neurology.setHealthCareVisitId(visitId);
		neurology.setPartyId(patientPartyId);
		neurology.setDoctorPartyId(CurrentUserUtils.getPartyId());
		neurology.setMuscleStrength(dto.getMuscleStrength());
		neurology.setSensoryCheck(dto.getSensoryCheck());
		neurology.setBasicSensoryCheckText(dto.getBasicSensoryCheckText());
		neurology.setDeepTendonReflexes(dto.getDeepTendonReflexes());
		neurology.setCranialNerveScreening(dto.getCranialNerveScreening());
		neurology.setGaitBalance(dto.getGaitBalance());
		neurology.setMentalStatus(dto.getMentalStatus());
		neurology.setConsciousnessLevel(dto.getConsciousnessLevel());
		healthcareNeurologyRepository.save(neurology);
		
		dto.setHealthCareNeurologyId(neurologyId);
		dto.setHealthCareVisitId(visitId);
		
		// Log the audit trail
		auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId,neurologyId);
		
		if (status) {
			return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
		} else {
			return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
		}
	}
	
	//delete API for Neurology details
	@Transactional
	public ResponseEntity<Object> deleteNeurology(String neurologyId) {
		
		if(Utils.isEmpty(neurologyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Neurology Id is missing or invalid.");
		}
		
		Optional<HealthCareNeurology> optionalNeurology = healthcareNeurologyRepository.findById(neurologyId);
		if(optionalNeurology.isEmpty()) {
			throw new GlobalException(ResponseMessage.NOT_FOUND,"The Neurology details not found for the given ID.");
		}
		
		HealthCareNeurology neurology = optionalNeurology.get();
		String visitId = neurology.getHealthCareVisitId();
		String patientPartyId = neurology.getPartyId();
		healthcareNeurologyRepository.deleteById(neurologyId);
		healthCareVisitService.updateHealthRecord(visitId);
		
		// Log the audit trail
		auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, neurologyId);
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	}

}
