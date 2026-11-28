package com.health.medicalrecord.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareOrthopedicsDTO;
import com.health.medicalrecord.repository.HealthCareOrthopedicsRepository;
import com.health.model.entity.HealthCareOrthopedics;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareOrthopedicsService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	
	private final HealthCareOrthopedicsRepository healthCareOrthopedicsRepository;
	
	private static final String MODULE_NAME = "Orthopedics";
	
	
	public List<HealthCareOrthopedicsDTO> getOrthopedics(String visitId) {

	    if (Utils.isEmpty(visitId)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Visit ID cannot be null or empty");
	    }

	    HealthCareOrthopedics orthopedics = healthCareOrthopedicsRepository.findByHealthCareVisitId(visitId).orElse(null);
	    if (orthopedics == null) {
	        return new ArrayList<>(); // return empty list instead of null
	    }

	    List<HealthCareOrthopedicsDTO> dtoList = new ArrayList<>();
	    HealthCareOrthopedicsDTO dto = new HealthCareOrthopedicsDTO();

	    dto.setHealthCareOrthopedicsId(orthopedics.getHealthCareOrthopedicsId());
	    dto.setHealthCareVisitId(orthopedics.getHealthCareVisitId());
	    dto.setPartyId(orthopedics.getPartyId());
	    dto.setLocation(orthopedics.getLocation());
	    dto.setSeverity(orthopedics.getSeverity());
	    dto.setPainCharacter(orthopedics.getPainCharacter());
	    dto.setAggravatingFactors(orthopedics.getAggravatingFactors());
	    dto.setStrength(orthopedics.getStrength());
	    dto.setRangeOfMotion(orthopedics.getRangeOfMotion());
	    dto.setGait(orthopedics.getGait());
	    dto.setCreateDated(orthopedics.getCreatedStamp().toString());
	    dto.setLastUpdated(orthopedics.getLastUpdatedStamp().toString());
	    dto.setCreatedBy(commonService.getFullNameByPartyId(orthopedics.getDoctorPartyId()));

	    dtoList.add(dto);

	    return dtoList;
	}

	
	
	@Transactional
	public ResponseEntity<Object> saveAndUpdateOrthopedics(HealthCareOrthopedicsDTO dto) {
		
		String visitId = dto.getHealthCareVisitId();
		String orthopedicsId = dto.getHealthCareOrthopedicsId();
		String patientPartyId = dto.getPartyId();
		
		if (Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient PartyId is invalid ");
		}
		boolean status = false;
		//create and update health record visit Status	
		visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
		
		HealthCareOrthopedics orthopedics;
		
		if(Utils.isEmpty(orthopedicsId)) {
			
			Optional<HealthCareOrthopedics> optionalOrthopedics = healthCareOrthopedicsRepository.findByHealthCareVisitId(visitId);
			
			if (optionalOrthopedics.isPresent()) {
		        throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS,"Orthopedics record already exists for visit ID: " + visitId);
		    }
			
			orthopedicsId = commonService.getNextSequenceValue("HEALTH_CARE_ORTHOPEDICS_ID");
			orthopedics = new HealthCareOrthopedics();
			orthopedics.setHealthCareOrthopedicsId(orthopedicsId);
			status = true;
		}
		else {
			orthopedics = healthCareOrthopedicsRepository.findById(orthopedicsId)
					.orElseThrow(() -> new GlobalException(ResponseMessage.NOT_FOUND, "Orthopedics record not found! "));
		}
		
		orthopedics.setHealthCareVisitId(visitId);
		orthopedics.setPartyId(patientPartyId);
		orthopedics.setDoctorPartyId(CurrentUserUtils.getPartyId());
		orthopedics.setLocation(dto.getLocation());
		orthopedics.setSeverity(dto.getSeverity());
		orthopedics.setPainCharacter(dto.getPainCharacter());
		orthopedics.setAggravatingFactors(dto.getAggravatingFactors());
		orthopedics.setStrength(dto.getStrength());
		orthopedics.setRangeOfMotion(dto.getRangeOfMotion());
		orthopedics.setGait(dto.getGait());
		
		healthCareOrthopedicsRepository.save(orthopedics);
		
		dto.setHealthCareOrthopedicsId(orthopedics.getHealthCareOrthopedicsId());
		dto.setHealthCareVisitId(orthopedics.getHealthCareVisitId());
		
		auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId,orthopedicsId);
		
		if (status) {
			return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
		} else {
			return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
		}
	}
	
	@Transactional
	public ResponseEntity<Object> deleteOrthopedics(String orthopedicsId) {
		
		if(Utils.isEmpty(orthopedicsId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Orthopedics ID cannot be null or empty");
		}
		
		HealthCareOrthopedics orthopedics = healthCareOrthopedicsRepository.findById(orthopedicsId)
				.orElseThrow(() -> new GlobalException(ResponseMessage.NOT_FOUND, "Orthopedics record not found! "));
		
		String visitId = orthopedics.getHealthCareVisitId();
		String patientPartyId = orthopedics.getPartyId();
		
		healthCareOrthopedicsRepository.delete(orthopedics);
		
		auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, orthopedicsId);
		
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	}

}
