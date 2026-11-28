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
import com.health.medicalrecord.dto.HealthCareOtalaryngologyDTO;
import com.health.medicalrecord.repository.HealthCareOtalaryngologyRepository;
import com.health.model.entity.HealthCareOtolaryngology;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareOtalaryngologyService { //otolaryngology = ENT (Ear, Nose, and Throat)

	// This service handles operations related to otolaryngology (ENT) in the healthcare system.
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	
	private final HealthCareOtalaryngologyRepository healthCareOtalaryngologyRepository;
	
	private static final String MODULE_NAME = "Otolaryngology"; 
	
	
	//get API for health care otolaryngology
	public HealthCareOtalaryngologyDTO getOtolaryngology(String visitId) {
		
		if(Utils.isEmpty(visitId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Visit Id is missing or invalid.");
		}
		
		HealthCareOtolaryngology otolaryngology = healthCareOtalaryngologyRepository.findByHealthCareVisitId(visitId).orElse(null);	
	    if (otolaryngology == null) {
	        return null ; 
	    }
		
		HealthCareOtalaryngologyDTO dto = new HealthCareOtalaryngologyDTO();
		dto.setHealthCareOtolaryngologyId(otolaryngology.getHealthCareOtolaryngologyId());
		dto.setHealthCareVisitId(otolaryngology.getHealthCareVisitId());
		dto.setPatientPartyId(otolaryngology.getPartyId());
		dto.setEarColour(otolaryngology.getEarColour());
		dto.setEarPerforation(otolaryngology.getEarPerforation());
		dto.setEarDischarge(otolaryngology.getEarDischarge());
		dto.setEarTenderness(otolaryngology.getEarTenderness());
		dto.setEarFindings(otolaryngology.getEarFindings());
		dto.setNasalSeptum(otolaryngology.getNasalSeptum());
		dto.setNasalTurbinatesHypertrophy(otolaryngology.getNasalTurbinatesHypertrophy());
		dto.setNasalDischarge(otolaryngology.getNasalDischarge());
		dto.setNasalEpistaxis(otolaryngology.getNasalEpistaxis());
		dto.setNasalFindings(otolaryngology.getNasalFindings());
		dto.setThroatTonsilsSize(otolaryngology.getThroatTonsilsSize());
		dto.setThroatSwallowingDifficulty(otolaryngology.getThroatSwallowingDifficulty());
		dto.setThroatUlcer(otolaryngology.getThroatUlcer());
		dto.setThroatpharynaxAppearance(otolaryngology.getThroatPharynaxAppearance());
		dto.setThroatFindings(otolaryngology.getThroalFinding());
		dto.setCreateDated(otolaryngology.getCreatedStamp().toString());
 	    dto.setLastUpdated(otolaryngology.getLastUpdatedStamp().toString());
 	    dto.setCreatedBy(commonService.getFullNameByPartyId(otolaryngology.getDoctorPartyId()));
		// Return or process the DTO as needed
		
		return dto;
	}
	
	//Save and Update API for health care otolaryngology
	@Transactional
	public ResponseEntity<Object> saveAndUpdateOtolaryngology(HealthCareOtalaryngologyDTO dto) {
		
		String visitId = dto.getHealthCareVisitId();
		String patientPartyId = dto.getPatientPartyId();
		String otolaryngologyId = dto.getHealthCareOtolaryngologyId();
		
		if(Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Patient Party Id is missing or invalid.");
		}
		
		boolean status = false;
		
		visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
		
		HealthCareOtolaryngology otolaryngology;
		
		if(Utils.isEmpty(otolaryngologyId)) {
			
			Optional<HealthCareOtolaryngology> optionalOtolaryngology = healthCareOtalaryngologyRepository.findByHealthCareVisitId(visitId);
			if(optionalOtolaryngology.isPresent()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Otolaryngology record already exists for visit ID: " + visitId);
			}
			otolaryngologyId = commonService.getNextSequenceValue("HEALTH_CARE_OTOLARYNGOLOGY");
			otolaryngology = new HealthCareOtolaryngology();
			otolaryngology.setHealthCareOtolaryngologyId(otolaryngologyId);
			status = true;
		}
		else {
			otolaryngology = healthCareOtalaryngologyRepository.findById(otolaryngologyId)
			        .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "The Otolaryngology record not found!"));
		}
		
		otolaryngology.setHealthCareVisitId(visitId);
		otolaryngology.setPartyId(patientPartyId);
		otolaryngology.setDoctorPartyId(CurrentUserUtils.getPartyId());
		otolaryngology.setEarColour(dto.getEarColour());
		otolaryngology.setEarPerforation(dto.getEarPerforation());
		otolaryngology.setEarDischarge(dto.getEarDischarge());
		otolaryngology.setEarTenderness(dto.getEarTenderness());
		otolaryngology.setEarFindings(dto.getEarFindings());
		otolaryngology.setNasalSeptum(dto.getNasalSeptum());
		otolaryngology.setNasalTurbinatesHypertrophy(dto.getNasalTurbinatesHypertrophy());
		otolaryngology.setNasalDischarge(dto.getNasalDischarge());
		otolaryngology.setNasalEpistaxis(dto.getNasalEpistaxis());
		otolaryngology.setNasalFindings(dto.getNasalFindings());
		otolaryngology.setThroatTonsilsSize(dto.getThroatTonsilsSize());
		otolaryngology.setThroatSwallowingDifficulty(dto.getThroatSwallowingDifficulty());
		otolaryngology.setThroatUlcer(dto.getThroatUlcer());
		otolaryngology.setThroatPharynaxAppearance(dto.getThroatpharynaxAppearance());
		otolaryngology.setThroalFinding(dto.getThroatFindings());
		
		healthCareOtalaryngologyRepository.save(otolaryngology);
		
		dto.setHealthCareOtolaryngologyId(otolaryngologyId);
		dto.setHealthCareVisitId(visitId);
		
		//log the audit trail
		auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId,otolaryngologyId);
		
		if (status) {
			return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
		} else {
			return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
		}
		
	}
	
	//delete API for health care otolaryngology
	@Transactional
	public ResponseEntity<Object> deleteOtolaryngology(String otolaryngologyId) {
		
		if (Utils.isEmpty(otolaryngologyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Otolaryngology ID is missing or invalid.");
		}
		
		Optional<HealthCareOtolaryngology> optionalOtolaryngology = healthCareOtalaryngologyRepository.findById(otolaryngologyId);
		
		if (!optionalOtolaryngology.isPresent()) {
			throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "The Otolaryngology record not found for the provided ID.");
		}
		
		HealthCareOtolaryngology otolaryngology = optionalOtolaryngology.get();
		String visitId = otolaryngology.getHealthCareVisitId();
		String patientPartyId = otolaryngology.getPartyId();
		
		healthCareOtalaryngologyRepository.deleteById(otolaryngologyId);
		healthCareVisitService.updateHealthRecord(visitId);
		
		auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, otolaryngologyId);
		
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	}
	
	
	
	
}
