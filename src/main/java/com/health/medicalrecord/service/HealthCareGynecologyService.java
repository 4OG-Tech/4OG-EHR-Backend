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
import com.health.medicalrecord.dto.HealthCareGynecologyDTO;
import com.health.medicalrecord.repository.HealthCareGynecologyRepository;
import com.health.model.entity.HealthCareGynecology;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareGynecologyService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	
	private static final String MODULE_NAME = "Gynecology";
	
	private final HealthCareGynecologyRepository healthCareGynecologyRepository;
	
	public HealthCareGynecologyDTO getGynecology(String visitId) {
		
		if(Utils.isEmpty(visitId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Visit Id is missing or invalid.");
		}
		
		HealthCareGynecology gynecology = healthCareGynecologyRepository.findByHealthCareVisitId(visitId).orElse(null);	
	    if (gynecology == null) {
	        return null; 
	    }
	    
	    
		HealthCareGynecologyDTO dto = new HealthCareGynecologyDTO();
		dto.setHealthCareGynecologyId(gynecology.getHealthCareGynecologyId());
		dto.setHealthCareVisitId(gynecology.getHealthCareVisitId());
		dto.setPatientPartyId(gynecology.getPartyId());
		dto.setMenarcheAge(gynecology.getMenarcheAge());
		dto.setMenopauseAge(gynecology.getMenopauseAge());
		dto.setCycleRegularity(gynecology.getCycleRegularity());
		dto.setCycleDuration(gynecology.getCycleDuration());
		dto.setDaysCycle(gynecology.getDaysCycle());
		dto.setFlow(gynecology.getFlow());
		dto.setDysmenorrhea(gynecology.getDysmenorrhea());
		dto.setSexuallyActive(gynecology.getSexuallyActive());
		dto.setContraceptiveMethod(Utils.convertStringToArray(gynecology.getContraceptiveMethod()));
		dto.setPresentingComplaint(Utils.convertStringToArray(gynecology.getPresentingComplaint()));
		dto.setNotes(gynecology.getNotes());
		
		dto.setGravida(gynecology.getGravida());
		dto.setPara(gynecology.getPara());
		dto.setAbortion(gynecology.getAbortion());
		dto.setLivingChildren(gynecology.getLivingChildren());
		dto.setDatePregnancyConfirmed(gynecology.getDatePregnancyConfirmed());
		dto.setGestationalAge(gynecology.getGestationalAge());
		dto.setEstimatedDueDate(gynecology.getEstimatedDueDate());
		dto.setUrineAnalysis(gynecology.getUrineAnalysis());
		dto.setHemoglobin(gynecology.getHemoglobin());
		dto.setFetalHeartRatePattern(gynecology.getFetalHeartRatePattern());
		dto.setFetalHeartRate(gynecology.getFetalHeartRate());
		dto.setFundalHeight(gynecology.getFundalHeight());
		dto.setUltrasoundFindings(gynecology.getUltrasoundFindings());
		dto.setPregnancyComplications(Utils.convertStringToArray(gynecology.getPregnancyComplications()));
		dto.setHighRiskPregnancy(gynecology.getHighRiskPregnancy());
		dto.setCreateDated(gynecology.getCreatedStamp().toString());
 	    dto.setLastUpdated(gynecology.getLastUpdatedStamp().toString());
 	    dto.setCreatedBy(commonService.getFullNameByPartyId(gynecology.getDoctorPartyId()));
		
		return dto;
		
	}
	
	@Transactional
	public ResponseEntity<Object> saveAndUpdateGynecology(HealthCareGynecologyDTO dto) {
		
		String visitId = dto.getHealthCareVisitId();
		String patientPartyId = dto.getPatientPartyId();
		String gynecologyId = dto.getHealthCareGynecologyId();
		
		if (Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient PartyId is invalid ");
		}
		
		String contraceptiveMethod = Utils.validateMultiSelectField(500, dto.getContraceptiveMethod(), "Contraceptive Method");
		String presentingComplaint = Utils.validateMultiSelectField(500, dto.getPresentingComplaint(), "Pregnancy Complaint");
		String regnancyComplications = Utils.validateMultiSelectField(500, dto.getPregnancyComplications(), "Pregnancy Complications");
		
		boolean status = false;
		
		visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
		
		HealthCareGynecology gynecology;
		
		if(Utils.isEmpty(gynecologyId)){
			
			Optional<HealthCareGynecology> optionalGynecology = healthCareGynecologyRepository.findByHealthCareVisitId(visitId);
			
			if(optionalGynecology.isPresent()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Gynecology record already exists for this visit.");
			}
			
			gynecologyId = commonService.getNextSequenceValue("HEALTH_CARE_GYNECOLOGY_ID");
			
			gynecology = new HealthCareGynecology();
			gynecology.setHealthCareGynecologyId(gynecologyId);
			status = true;
		}
		else {
			gynecology = healthCareGynecologyRepository.findById(gynecologyId).orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Gynecology record not found!"));
		}
		
		gynecology.setHealthCareVisitId(visitId);
		gynecology.setPartyId(patientPartyId);
		gynecology.setDoctorPartyId(CurrentUserUtils.getPartyId());
		gynecology.setMenarcheAge(dto.getMenarcheAge());
		gynecology.setMenopauseAge(dto.getMenopauseAge());
		gynecology.setCycleRegularity(dto.getCycleRegularity());
		gynecology.setCycleDuration(dto.getCycleDuration());
		gynecology.setDaysCycle(dto.getDaysCycle());
		gynecology.setFlow(dto.getFlow());
		gynecology.setDysmenorrhea(dto.getDysmenorrhea());
		gynecology.setSexuallyActive(dto.getSexuallyActive());
		gynecology.setContraceptiveMethod(contraceptiveMethod);
		gynecology.setPresentingComplaint(presentingComplaint);
		gynecology.setNotes(dto.getNotes());
		
		gynecology.setGravida(dto.getGravida());
		gynecology.setPara(dto.getPara());
		gynecology.setAbortion(dto.getAbortion());
		gynecology.setLivingChildren(dto.getLivingChildren());
		gynecology.setDatePregnancyConfirmed(dto.getDatePregnancyConfirmed());
		gynecology.setGestationalAge(dto.getGestationalAge());
		gynecology.setEstimatedDueDate(dto.getEstimatedDueDate());
		gynecology.setUrineAnalysis(dto.getUrineAnalysis());
		gynecology.setHemoglobin(dto.getHemoglobin());
		gynecology.setFetalHeartRatePattern(dto.getFetalHeartRatePattern());
		gynecology.setFetalHeartRate(dto.getFetalHeartRate());
		gynecology.setFundalHeight(dto.getFundalHeight());
		gynecology.setUltrasoundFindings(dto.getUltrasoundFindings());
		gynecology.setPregnancyComplications(regnancyComplications);
		gynecology.setHighRiskPregnancy(dto.getHighRiskPregnancy());
		
		healthCareGynecologyRepository.save(gynecology);
		
		dto.setHealthCareGynecologyId(gynecologyId);
		dto.setHealthCareVisitId(visitId);
		
		// Log the audit trail
		auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId,gynecologyId);
		
		if (status) {
			return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
		} else {
			return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
		}
		
	}
	
	@Transactional
	public ResponseEntity<Object> deleteGynecology(String gynecologyId) {
		
		if(Utils.isEmpty(gynecologyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The gynecology Id is missing or invalid.");
		}
		
		Optional<HealthCareGynecology> optionalGynecology  = healthCareGynecologyRepository.findById(gynecologyId);
		
		if(optionalGynecology.isEmpty()) {
			throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"The Gynecology record not found for the provided ID.");
		}
		
		HealthCareGynecology gynecology = optionalGynecology.get();
		String visitId = gynecology.getHealthCareVisitId();
		String patientPartyId = gynecology.getPartyId();
		
		healthCareGynecologyRepository.delete(gynecology);
		healthCareVisitService.updateHealthRecord(visitId);
		
		auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, gynecologyId);
		
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
		
		
	}

}
