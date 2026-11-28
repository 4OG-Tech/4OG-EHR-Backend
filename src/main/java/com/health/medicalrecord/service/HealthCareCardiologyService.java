package com.health.medicalrecord.service;

import java.util.ArrayList;
import java.util.Arrays;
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
import com.health.medicalrecord.dto.HealthCareCardiologyDTO;
import com.health.medicalrecord.repository.HealthCareCardiologyRepository;
import com.health.model.entity.HealthCareCardiology;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareCardiologyService {

	private final HealthCareVisitService healthCareVisitService;
	private final HealthCareCardiologyRepository healthCareCardiologyRepository;

	private final CommonService commonService;
	private final HealthCareAuditService auditService;

	private static final String MODULE_NAME ="Cardiology";
	 
	public ResponseEntity<List<HealthCareCardiologyDTO>> getAllCardiology(String visitId) {
		
		 HealthCareCardiologyDTO dto = new HealthCareCardiologyDTO();
		HealthCareCardiology cardiology;
	    cardiology = healthCareCardiologyRepository.findByHealthCareVisitId(visitId)
	        .orElse(null);	
	    if (cardiology == null) {
	        return ResponseEntity.ok(null); // or use: return ResponseEntity.noContent().build();
	    }
	    dto.setHealthCareCardiologyId(cardiology.getHealthCareCardiologyId());
	    dto.setPartyId(cardiology.getPartyId());
	    dto.setHealthCareVisitId(cardiology.getHealthCareVisitId());
	    dto.setDoctorPartyId(cardiology.getDoctorPartyId());
	    dto.setHeartRate(cardiology.getHeartRate());
	    dto.setRespiratoryRate(cardiology.getRespiratoryRate());
	    dto.setSystolicBp(cardiology.getSystolicBp());
	    dto.setDiastolicBp(cardiology.getDiastolicBp());
	    dto.setOxygenSaturation(cardiology.getOxygenSaturation());// e.g., "chest pain,shortness of breath"
	    String rawSymptoms = cardiology.getCardiologySymptoms();
	    List<String> symptomsList = (rawSymptoms != null && !rawSymptoms.isBlank())? Arrays.asList(rawSymptoms.split(",")): new ArrayList<>();
	    dto.setCardiologySymptoms(symptomsList);
	    dto.setHeartRhythm(cardiology.getHeartRhythm());
	    dto.setEjectionFraction(cardiology.getEjectionFraction());
	    dto.setQrsComplex(cardiology.getQrsComplex());
	    dto.setLdl(cardiology.getLdl());
	    dto.setHdl(cardiology.getHdl());
	    dto.setTriglycerides(cardiology.getTriglycerides());
	    dto.setTotalCholesterol(cardiology.getTotalCholesterol());
	    dto.setCardiacOutput(cardiology.getCardiacOutput());
	    dto.setStrokeVolume(cardiology.getStrokeVolume());
	    dto.setNormalPap(cardiology.getNormalPap());
	    dto.setSystolicPap(cardiology.getSystolicPap());
	    dto.setDiastolicPap(cardiology.getDiastolicPap());	    
	    List<HealthCareCardiologyDTO> cardiologyList = new ArrayList<>();
	    dto.setCreateDated(Utils.isEmpty(cardiology.getCreatedStamp()) ? null : cardiology.getCreatedStamp().toString());
	    dto.setLastUpdated(Utils.isEmpty(cardiology.getLastUpdatedStamp()) ? null : cardiology.getLastUpdatedStamp().toString());
	    dto.setCreatedBy(commonService.getFullNameByPartyId(cardiology.getDoctorPartyId()));
	    cardiologyList.add(dto);
	return ResponseEntity.ok(cardiologyList);
	}

	
	@Transactional
	public ResponseEntity<Object> saveCardiology(HealthCareCardiologyDTO dto) {

		String visitId = dto.getHealthCareVisitId();
		String cardiologyId = dto.getHealthCareCardiologyId();
		String doctorPartyId = CurrentUserUtils.getPartyId();
		String patientPartyId = dto.getPartyId();

		if (Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient PartyId is invalid ");
		}

		boolean status = false;
		visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
		
		HealthCareCardiology cardiology;

		if (Utils.isEmpty(cardiologyId)) {
			
			  Optional<HealthCareCardiology> existingCardiology = healthCareCardiologyRepository.findByHealthCareVisitId(visitId);
			    if (existingCardiology.isPresent()) {
			        throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS,"Cardiology record already exists for this visit.");
			    }
			    
		    // Create new cardiology record
		    cardiologyId = commonService.getNextSequenceValue("HEALTH_CARE_CARDIOLOGY");
		    cardiology = new HealthCareCardiology();
		    cardiology.setHealthCareCardiologyId(cardiologyId);
		    status = true;
		} else {
		    // Fetch existing record (or throw exception if not found)
		    cardiology = healthCareCardiologyRepository.findById(cardiologyId)
		        .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Cardiology record not found!"));
		}
		cardiology.setHealthCareVisitId(visitId);
		cardiology.setPartyId(patientPartyId);
		cardiology.setDoctorPartyId(doctorPartyId);
		cardiology.setHeartRate(validateRange(dto.getHeartRate(), "Heart Rate"));
		cardiology.setRespiratoryRate(validateRange(dto.getRespiratoryRate(), "Respiratory Rate"));
		cardiology.setSystolicBp(validateRange(dto.getSystolicBp(), "Systolic BP"));
		cardiology.setDiastolicBp(validateRange(dto.getDiastolicBp(), "Diastolic BP"));
		cardiology.setOxygenSaturation(validateRange(dto.getOxygenSaturation(), "Oxygen Saturation"));
		List<String> symptomsList = dto.getCardiologySymptoms();
		String symptoms = (symptomsList != null && !symptomsList.isEmpty()) ? String.join(",", symptomsList)  : "";
		cardiology.setCardiologySymptoms(symptoms);
		// Set values with validation
		cardiology.setHeartRhythm(dto.getHeartRhythm());
		cardiology.setEjectionFraction(validateRange(dto.getEjectionFraction(), "Ejection Fraction"));
		cardiology.setQrsComplex(validateRange(dto.getQrsComplex(), "QRS Complex"));
		cardiology.setLdl(validateRange(dto.getLdl(), "LDL"));
		cardiology.setHdl(validateRange(dto.getHdl(), "HDL"));
		cardiology.setTriglycerides(validateRange(dto.getTriglycerides(), "Triglycerides"));
		cardiology.setTotalCholesterol(validateRange(dto.getTotalCholesterol(), "Total Cholesterol"));
		cardiology.setCardiacOutput(validateRange(dto.getCardiacOutput(), "Cardiac Output"));
		cardiology.setStrokeVolume(validateRange(dto.getStrokeVolume(), "Stroke Volume"));
		cardiology.setNormalPap(validateRange(dto.getNormalPap(), "Normal PAP"));
		cardiology.setSystolicPap(validateRange(dto.getSystolicPap(), "Systolic PAP"));
		cardiology.setDiastolicPap(validateRange(dto.getDiastolicPap(), "Diastolic PAP"));


		healthCareCardiologyRepository.save(cardiology);
		healthCareVisitService.updateVisit(visitId);
		
		   dto.setHealthCareVisitId(visitId);
	       dto.setHealthCareCardiologyId(cardiologyId);

		// Build audit log
		auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId,
			cardiologyId);

		if (status) {
			return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
		} else {
			return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
		}
	}
	
	private String validateRange(String value, String fieldName) {
	    double max = fieldName.contains("BP") ? 300.0 : 999.0;
	    double num;
	    if (value == null || value.trim().isEmpty()) {
	        return value;
	    }
	    try {
	        num =Double.parseDouble(value.trim());
	    } catch (NumberFormatException e) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid " + fieldName + " format: " + value);
	    }
	    if (num < 1 || num > max) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
	            "Invalid " + fieldName + " value: must be between 1 and " + max
	        );
	    }
	    return value.trim();
	}




	@Transactional
	public ResponseEntity<Object> deleteCardiology(String cardiologyId) {
		
    	if (Utils.isEmpty(cardiologyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Cardiology ID is missing or invalid.");
        }
    	
    	Optional<HealthCareCardiology> optionalCardiology = healthCareCardiologyRepository.findById(cardiologyId);

    	if (!optionalCardiology.isPresent()) {
    	    throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Cardiology not found for the provided ID.");
    	}

    	HealthCareCardiology cardiology = optionalCardiology.get();
    	String visitId = cardiology.getHealthCareVisitId();
    	String patientPartyId = cardiology.getPartyId();


    	healthCareCardiologyRepository.delete(cardiology);
    	healthCareVisitService.updateHealthRecord(visitId);
        // Log audit
    	auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, cardiologyId);

		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	}

}
