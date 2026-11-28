package com.health.medicalrecord.service;

import java.util.ArrayList;
import java.util.List;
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
import com.health.medicalrecord.dto.DiabetesTrendDTO;
import com.health.medicalrecord.dto.HealthCareCardiologyDTO;
import com.health.medicalrecord.dto.HealthCareDiabetesDTO;
import com.health.medicalrecord.repository.HealthCareDiabetesRepository;
import com.health.model.entity.HealthCareDiabetes;
import com.health.patient.repository.PatientRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareDiabetesService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	
	private final PatientRepository patientRepository;
	private final HealthCareDiabetesRepository healthCareDiabetesRepository;
	
	private static final String MODULE_NAME = "Diabetes";
	
	/**
	 * Retrieves diabetes details for a given visit ID.
	 *
	 * @param visitId The ID of the health care visit.
	 * @return A DTO containing diabetes details.
	 */
	public HealthCareDiabetesDTO getDiabetes(String visitId) {
		// Implementation for fetching diabetes details
		// This method will interact with the HealthCareDiabetesRepository to retrieve data
		
		if(Utils.isEmpty(visitId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Visit Id is missing or invalid.");
		}
		
		HealthCareDiabetes diabetes = healthCareDiabetesRepository.findByHealthCareVisitId(visitId).orElse(null);	
	    if (diabetes == null) {
	        return null;
	    }
		
		HealthCareDiabetesDTO dto = new HealthCareDiabetesDTO();
		dto.setHealthCareDiabetesId(diabetes.getHealthCareDiabetesId());
		dto.setHealthCareVisitId(diabetes.getHealthCareVisitId());
		dto.setPatientPartyId(diabetes.getPartyId());
		dto.setDiabetesType(diabetes.getDiabetesType());
		dto.setFastingGlucose(Utils.validateRange(diabetes.getFastingGlucose(),"Fasting Glucose"));
		dto.setPostPrandialGlucose(Utils.validateRange(diabetes.getPostPrandialGlucose(),"Post Prandial Glucose"));
		dto.setFastingUnit(diabetes.getFastingUnit());
		dto.setHba1c(Utils.validateRange(diabetes.getHba1cResult(),"HbA1c"));
		dto.setDiabetesSymptoms(diabetes.getDiabetesSymptoms());
		dto.setLdl(Utils.validateRange(diabetes.getLdl(),"LDL"));
		dto.setHdl(Utils.validateRange(diabetes.getHdl(),"HDL"));
		dto.setTgl(Utils.validateRange(diabetes.getTriglycerides(),"TGL"));
		dto.setTotalCholesterol(Utils.validateRange(diabetes.getTotalCholestrol(),"Total Cholesterol"));
		dto.setTsh(Utils.validateRange(diabetes.getThyroidTsh(),"TSH"));
		dto.setEdema(diabetes.getEdemaStatus());
		dto.setFootUlcersOrProblems(diabetes.getFootUlcers());
		dto.setDiabetesDuration(diabetes.getDuration());
		dto.setDiabetesUnit(diabetes.getDurationUnit());
		dto.setDiabeticNephropathy(diabetes.getDiabeticNephropathy());
	    dto.setCreateDated(diabetes.getCreatedStamp().toString());
	    dto.setLastUpdated(diabetes.getLastUpdatedStamp().toString());
	    dto.setCreatedBy(commonService.getFullNameByPartyId(diabetes.getDoctorPartyId()));
		
		return dto;
		
	}
	
	/**
	 * Saves or updates diabetes details based on the provided DTO.
	 *
	 * @param dto The DTO containing diabetes details to be saved or updated.
	 * @return A response entity indicating the result of the save operation.
	 */
	@Transactional
	public ResponseEntity<Object> saveDiabetes(HealthCareDiabetesDTO dto) {
		// Implementation for saving diabetes details
		// This method will interact with the HealthCareDiabetesRepository to save data
		String visitId = dto.getHealthCareVisitId();
		String patientPartyId = dto.getPatientPartyId();
		String diabetesId = dto.getHealthCareDiabetesId();
		if (Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient PartyId is invalid ");
		}
		
		String diabetesSymptoms = Utils.validateMultiSelectField(500, dto.getDiabetesSymptoms(), "Diabetes Symptoms");
		
		boolean status = false;
		//create and update health record visit Status	
		visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
		
		HealthCareDiabetes diabetes;
		
		if(Utils.isEmpty(diabetesId)) {
			Optional<HealthCareDiabetes> existingDiabetes = healthCareDiabetesRepository.findByHealthCareVisitId(visitId);
			
			if (existingDiabetes.isPresent()) {
		        throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS,"Diabetes record already exists for visit ID: " + visitId);
		    }
			
			diabetesId = commonService.getNextSequenceValue("HEALTH_CARE_DIABETES_ID");
			diabetes = new HealthCareDiabetes();
			diabetes.setHealthCareDiabetesId(diabetesId);
			status = true;
			
		}
		else {
			// Fetch existing record (or throw exception if not found)
			diabetes = healthCareDiabetesRepository.findById(diabetesId)
		        .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Diabetes record not found!"));
		}
		
		diabetes.setHealthCareVisitId(visitId);
		diabetes.setPartyId(patientPartyId);
		diabetes.setDoctorPartyId(CurrentUserUtils.getPartyId());
		diabetes.setDiabetesType(dto.getDiabetesType());
		diabetes.setFastingGlucose(dto.getFastingGlucose());
		diabetes.setPostPrandialGlucose(dto.getPostPrandialGlucose());
		diabetes.setFastingUnit(dto.getFastingUnit());
		diabetes.setHba1cResult(dto.getHba1c());
		diabetes.setDiabetesSymptoms(diabetesSymptoms);
		diabetes.setLdl(dto.getLdl());
		diabetes.setHdl(dto.getHdl());
		diabetes.setTriglycerides(dto.getTgl());
		diabetes.setTotalCholestrol(dto.getTotalCholesterol());
		diabetes.setThyroidTsh(dto.getTsh());
		diabetes.setEdemaStatus(dto.getEdema());
		diabetes.setFootUlcers(dto.getFootUlcersOrProblems());
		diabetes.setDuration(dto.getDiabetesDuration());
		diabetes.setDurationUnit(dto.getDiabetesUnit());
		diabetes.setDiabeticNephropathy(dto.getDiabeticNephropathy());
		
		// Save the diabetes record
		healthCareDiabetesRepository.save(diabetes);
		//healthCareVisitService.updateVisit(visitId);
		
		dto.setHealthCareDiabetesId(diabetesId);
		dto.setHealthCareVisitId(visitId);
		
		// Log the audit trail
		auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId,diabetesId);
		
		if (status) {
			return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
		} else {
			return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
		}
		
	}
	
	/**
	 * Deletes a diabetes record by its ID.
	 *
	 * @param diabetesId The ID of the diabetes record to delete.
	 * @return A response entity indicating the result of the deletion operation.
	 */
	@Transactional
	public ResponseEntity<Object> deleteDiabetes(String diabetesId) {
		
		if(Utils.isEmpty(diabetesId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Diabetes Id is missing or invalid.");
		}
		
		Optional<HealthCareDiabetes> optionalDiabetes = healthCareDiabetesRepository.findById(diabetesId);
		
		if(!optionalDiabetes.isPresent()) {
			throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"The Diabetes record not found for the provided ID.");
		}
		
		HealthCareDiabetes diabetes = optionalDiabetes.get();
		String visitId = diabetes.getHealthCareVisitId();
		String patientPartyId = diabetes.getPartyId();
		
		healthCareDiabetesRepository.delete(diabetes);
		healthCareVisitService.updateHealthRecord(visitId);
		
		// Log the audit trail
		auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, diabetesId);
		
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
		
	}
	
	/**
	 * Retrieves diabetes trends for a given party ID.
	 *
	 * @param partyId The ID of the party (patient) for whom to retrieve diabetes trends.
	 * @return A list of diabetes trend data.
	 */
	public List<DiabetesTrendDTO> getDiabetesTrends(String patientPartyId) {

	    // Validate that the partyId is not empty or null
	    if (Utils.isEmpty(patientPartyId)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Party ID is missing or invalid.");
	    }

	    // Validate that the partyId exists in the patient repository
	    patientRepository.findByPartyId(patientPartyId)
	        .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "The Party not found for the provided ID."));

	    // Fetch diabetes trends from the repository
	    List<Object[]> rows = healthCareDiabetesRepository.getDiabetesTrends(patientPartyId);

	    // Check if the result is empty and throw an exception if no trends are found
	    if (rows.isEmpty()) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "No diabetes trends found for the provided Party ID.");
	    }

	    // Map the result to a list of DiabetesTrendDTO
	    return rows.stream()
	            .map(row -> new DiabetesTrendDTO(
	                    (String) row[0],
	                    row[1] != null ? ((Number) row[1]).doubleValue() : 0.0,
	                    row[2] != null ? ((Number) row[2]).doubleValue() : 0.0,
	                    row[3] != null ? ((Number) row[3]).doubleValue() : 0.0
	            ))
	            .toList();
	}


}
