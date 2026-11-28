package com.health.medicalrecord.service;

import java.sql.Date;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareDentalDTO;
import com.health.medicalrecord.repository.HealthCareDentalRepository;
import com.health.model.entity.HealthCareDental;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareDentalService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonservice;
	private final HealthCareAuditService auditService;
	
	private final HealthCareDentalRepository healthCareDentalRepository;
	
	private static final String MODULE_NAME = "Dental";
	
	public HealthCareDentalDTO getDental(String visitId) {
		
		if(Utils.isEmpty(visitId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Visit Id is missing or invalid.");
		}
		
		HealthCareDental dental = healthCareDentalRepository.findByHealthCareVisitId(visitId).orElse(null);	
	    if (dental == null) {
	        return null; 
	    }
		
		HealthCareDentalDTO dto = new HealthCareDentalDTO();
		dto.setHealthCareDentalId(dental.getHealthCareDentalId());
		dto.setHealthCareVisitId(dental.getHealthCareVisitId());
		dto.setPatientPartyId(dental.getPartyId());
		dto.setMainConcern(dental.getMainConcern());
		dto.setConcernDuration(dental.getConcernDuration());
		dto.setDurationType(dental.getDuration());
		dto.setDentalExam(dental.getDentalExam());
		dto.setExtraoralExaminationFindings(dental.getExtraoralExaminationFindings());
		dto.setIntraoralFindings(dental.getIntraoralFindings());
		dto.setHardTissueCharting(dental.getHardTissueCharting());
		dto.setBleedingOnProbing(dental.getBleedingOnProbing());
		dto.setToothDecay(dental.getToothDecay());
		dto.setCalculusStatus(dental.getCalculusStatus());
		dto.setImplantPresent(dental.getImplantPresent());
		dto.setImplantLocation(dental.getImplantLocation());
		dto.setPlacementDate(dental.getPlacementDate());
		dto.setSystemUsed(dental.getSystemUsed());
	    dto.setCreateDated(dental.getCreatedStamp().toString());
	    dto.setLastUpdated(dental.getLastUpdatedStamp().toString());
	    dto.setCreatedBy(commonservice.getFullNameByPartyId(dental.getDoctorPartyId()));
		return dto;
	}
	
	@Transactional
	public ResponseEntity<Object> saveAndUpdateDental(HealthCareDentalDTO dto) {
		
		String visitId = dto.getHealthCareVisitId();
		String patientPartyId = dto.getPatientPartyId();
		String dentalId = dto.getHealthCareDentalId();
		
		if (Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient PartyId is invalid ");
		}
		
		String mainConcern = Utils.validateMultiSelectField(500, dto.getMainConcern(), "Main Concern");
		
		boolean status = false;
		
		//
		visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
		
		HealthCareDental dental;
		
		if(Utils.isEmpty(dentalId)) {
			
			Optional<HealthCareDental> optionalDental = healthCareDentalRepository.findByHealthCareVisitId(visitId);
			
			if(optionalDental.isPresent()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Dental Record Already Exists for this Visit");
			}
			
			
			dentalId =  commonservice.getNextSequenceValue("HEALTH_CARE_DENTAL_ID");
			dental = new HealthCareDental();
			dental.setHealthCareDentalId(dentalId);
			status = true;
		} else {
			// Fetch existing record (or throw exception if not found)
			dental = healthCareDentalRepository.findById(dentalId)
			        .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Dental record not found!"));
		}
		
		dental.setHealthCareVisitId(visitId);
		dental.setPartyId(patientPartyId);
		dental.setDoctorPartyId(CurrentUserUtils.getPartyId());
		dental.setMainConcern(mainConcern);
		dental.setConcernDuration(dto.getConcernDuration());
		dental.setDuration(dto.getDurationType());
		dental.setDentalExam(dto.getDentalExam());
		dental.setExtraoralExaminationFindings(dto.getExtraoralExaminationFindings());
		dental.setIntraoralFindings(dto.getIntraoralFindings());
		dental.setHardTissueCharting(dto.getHardTissueCharting());
		dental.setBleedingOnProbing(dto.getBleedingOnProbing());
		dental.setToothDecay(dto.getToothDecay());
		dental.setCalculusStatus(dto.getCalculusStatus());
		dental.setImplantPresent(dto.getImplantPresent());
		dental.setImplantLocation(dto.getImplantLocation());
		dental.setPlacementDate(Utils.isEmpty(dto.getPlacementDate())? null: Utils.convertDateToSQLDateFormat( dto.getPlacementDate(), CurrentUserUtils.getDateFormat(), Date.class));
		dental.setSystemUsed(dto.getSystemUsed());
		// Save the dental record
		healthCareDentalRepository.save(dental);
		
		dto.setHealthCareDentalId(dentalId);
		dto.setHealthCareVisitId(visitId);
		
		auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId,dentalId);
		
		
		if (status) {
			return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
		} else {
			return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
		}
		
	}
	
	@Transactional
	public ResponseEntity<Object> deleteDental(String dentalId) {
		
		if (Utils.isEmpty(dentalId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Dental Id is missing or invalid.");
		}
		
		Optional<HealthCareDental> optionalDental = healthCareDentalRepository.findById(dentalId);
		
		if(optionalDental.isEmpty()) {
			throw new GlobalException(ResponseMessage.NOT_FOUND,"The Dental Record Not Found");
		}
		
		HealthCareDental dental = optionalDental.get();
		String visitId = dental.getHealthCareVisitId();
		String patientPartyId = dental.getPartyId();
		
		healthCareDentalRepository.delete(dental);
		healthCareVisitService.updateHealthRecord(visitId);
		
		auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId,dentalId);
		
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	}

}
