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
import com.health.medicalrecord.dto.HealthCareOncologyDTO;
import com.health.medicalrecord.repository.HealthCareOncologyRepository;
import com.health.model.entity.HealthCareOncology;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareOncologyService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	
	
	private final HealthCareOncologyRepository healthCareOncologyRepository;
	
	private static final String MODULE_NAME = "Oncology";
	
	
	public HealthCareOncologyDTO getOncology(String visitId) {
		
		if(Utils.isEmpty(visitId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Visit Id is missing or invalid.");
		}
		
		HealthCareOncology oncology = healthCareOncologyRepository.findByHealthCareVisitId(visitId).orElse(null);	
	    if (oncology == null) {
	        return null; 
	    }

		
		HealthCareOncologyDTO dto = new HealthCareOncologyDTO();
		dto.setHealthCareOncologyId(oncology.getHealthCareOncologyId());
		dto.setHealthCareVisitId(oncology.getHealthCareVisitId());
		dto.setCancerType(oncology.getCancerType());
		dto.setSiteOrgan(oncology.getCancerSiteOrgan());
		dto.setHistologyType(oncology.getHistologicalType());
		dto.setGrade(oncology.getGrade());
		dto.setTumorStage(oncology.getTnmTumor());
		dto.setMetastasisStage(oncology.getTnmNode());
		dto.setNodalStage(oncology.getTnmMetastasis());
		dto.setOverallStage(oncology.getOverallStage());
		dto.setPerformanceStatus(oncology.getPerformanceStatus());
		dto.setPainSeverity(oncology.getPainSeverity());
		dto.setPainLocation(oncology.getPainSite());
		dto.setPainNature(oncology.getPainNature());
		dto.setPainDuration(oncology.getPainDuration());
		dto.setTherapiesReceived(Utils.convertStringToArray(oncology.getTherapiesReceived()));
		dto.setTreatmentDateStart(oncology.getTreatmentDateStart());
		dto.setTreatmentDateEnd(oncology.getTreatmentDateEnd());
		dto.setTreatmentResponse(oncology.getTreatmentResponse());
		dto.setToxicities(oncology.getToxicitiesSideEffects());
		dto.setCreateDated(oncology.getCreatedStamp().toString());
	    dto.setLastUpdated(oncology.getLastUpdatedStamp().toString());
	    dto.setCreatedBy(commonService.getFullNameByPartyId(oncology.getDoctorPartyId()));
		return dto;
	}
	
	@Transactional
	public ResponseEntity<Object> saveAndUpdateOncology(HealthCareOncologyDTO dto) {
		
		String visitId = dto.getHealthCareVisitId();
		String patientPartyId = dto.getPartyId();
		String oncologyId = dto.getHealthCareOncologyId();
		
		if (Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient PartyId is invalid ");
		}
		
		String therapiesReceived = Utils.validateMultiSelectField(500, dto.getTherapiesReceived(), "Therapies received");
		
		boolean status = false;
		
		visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
		
		HealthCareOncology oncology;
		
		if(Utils.isEmpty(oncologyId)) {
			
			Optional<HealthCareOncology> existingOncology = healthCareOncologyRepository.findByHealthCareVisitId(visitId);
			
			if (existingOncology.isPresent()) {
		        throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS,"Oncology record already exists for visit ID: " + visitId);
		    }
			
			oncologyId = commonService.getNextSequenceValue("HEALTH_CARE_ONCOLOGY_ID");
			oncology = new HealthCareOncology();
			oncology.setHealthCareOncologyId(oncologyId);
			status = true;
			
		}
		else {
			oncology = healthCareOncologyRepository.findById(oncologyId)
					      .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Oncology record not found!"));
		}
		
		oncology.setHealthCareVisitId(visitId);
		oncology.setPartyId(patientPartyId);
		oncology.setDoctorPartyId(CurrentUserUtils.getPartyId());
		oncology.setCancerType(dto.getCancerType());
		oncology.setCancerSiteOrgan(dto.getSiteOrgan());
		oncology.setHistologicalType(dto.getHistologyType());
		oncology.setGrade(dto.getGrade());
		oncology.setTnmTumor(dto.getTumorStage());
		oncology.setTnmNode(dto.getMetastasisStage());
		oncology.setTnmMetastasis(dto.getNodalStage());
		oncology.setOverallStage(dto.getOverallStage());
		oncology.setPerformanceStatus(dto.getPerformanceStatus());
		oncology.setPainSeverity(dto.getPainSeverity());
		oncology.setPainSite(dto.getPainLocation());
		oncology.setPainNature(dto.getPainNature());
		oncology.setPainDuration(dto.getPainDuration());
		oncology.setTherapiesReceived(therapiesReceived);
		oncology.setTreatmentDateStart(Utils.isEmpty(dto.getTreatmentDateStart()) ? null : Utils.convertDateToSQLDateFormat(dto.getTreatmentDateStart(), CurrentUserUtils.getDateFormat(), String.class));
		oncology.setTreatmentDateEnd(Utils.isEmpty(dto.getTreatmentDateEnd()) ? null : Utils.convertDateToSQLDateFormat(dto.getTreatmentDateEnd(), CurrentUserUtils.getDateFormat(), String.class));
		oncology.setTreatmentResponse(dto.getTreatmentResponse());
		oncology.setToxicitiesSideEffects(dto.getToxicities());
		
		healthCareOncologyRepository.save(oncology);
		
		dto.setHealthCareOncologyId(oncologyId);
		dto.setHealthCareVisitId(visitId);
		
		auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId, oncologyId);
		
		if (status) {
			return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
		} else {
			return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
		}
		
	}
	
	@Transactional
	public ResponseEntity<Object> deleteOncology(String oncologyId) {
		
		if(Utils.isEmpty(oncologyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Oncology Id is missing or invalid.");
		}
		Optional<HealthCareOncology> oncologyOptional = healthCareOncologyRepository.findById(oncologyId);
		
		if(oncologyOptional.isEmpty()) {
			throw new GlobalException(ResponseMessage.NOT_FOUND, "The Oncology record not found for the given ID.");
		}
		
		HealthCareOncology oncology = oncologyOptional.get();
		String visitId = oncology.getHealthCareVisitId();
		String patientPartyId = oncology.getPartyId();
		
		healthCareOncologyRepository.delete(oncology);
		healthCareVisitService.updateHealthRecord(visitId);
		
		auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, oncologyId);
		
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	}

}