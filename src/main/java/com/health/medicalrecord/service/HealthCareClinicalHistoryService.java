package com.health.medicalrecord.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareClinicalHistoryDTO;
import com.health.medicalrecord.repository.HealthCareClinicalHistoryRepository;
import com.health.model.entity.HealthCareClinicalHistory;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareClinicalHistoryService {
	
	private final CommonService commonService;
	private final HealthCareVisitService healthCareVisitService;
	private final HealthCareAuditService auditService;
	private final HealthCareVisitService visitService;
	
	private final HealthCareClinicalHistoryRepository healthCareClinicalHistoryrepository;
	
	private static final String MODULE_NAME="Past Medical History";
	
	public List<HealthCareClinicalHistoryDTO> getHistoryOfClinicalHistory(String patientPartyId) {
	    List<Object[]> rows = healthCareClinicalHistoryrepository
	            .findClinicalHistoryByPatientPartyId(patientPartyId);
	    List<HealthCareClinicalHistoryDTO> result = new ArrayList<>();

	    for (Object[] row : rows) {
	        HealthCareClinicalHistoryDTO dto = new HealthCareClinicalHistoryDTO();
	        dto.setHealthCareClinicalHistoryId(String.valueOf(row[0]));     // HEALTH_CARE_CLINICAL_HISTORY_ID
	        dto.setHealthCareVisitId(String.valueOf(row[1]));               // HEALTH_CARE_VISIT_ID
	        dto.setPatientPartyId(String.valueOf(row[2]));                  // PARTY_ID
	        dto.setHistoryOfPresentIllness(String.valueOf(row[4]));         // HISTORY_OF_PRESENT_ILLNESS
	        dto.setPastClinicalHistory(String.valueOf(row[5]));             // PAST_CLINICAL_HISTORY
	        dto.setProblemHistory(row[6] != null ? String.valueOf(row[6]) : "");         // PROBLEM_HISTORY
	        dto.setHospitalization(row[7] != null ? String.valueOf(row[7]) : "");             // HOSPITALIZATION
	        dto.setSurgicalHistory(String.valueOf(row[8]));                 // SURGICAL_HISTORY
	        dto.setMedicationHistory(String.valueOf(row[9]));               // MEDICATION_HISTORY
	        result.add(dto);
	    }

	    return result;
	}

	public List<HealthCareClinicalHistoryDTO> getClinicalHistory(String patientPartyId) {
	    List<Object[]> rows = healthCareClinicalHistoryrepository
	            .findClinicalHistoryByPatientPartyId(patientPartyId);
	    List<HealthCareClinicalHistoryDTO> result = new ArrayList<>();

	    for (Object[] row : rows) {
	        HealthCareClinicalHistoryDTO dto = new HealthCareClinicalHistoryDTO();
	        dto.setHealthCareClinicalHistoryId(String.valueOf(row[0]));     // HEALTH_CARE_CLINICAL_HISTORY_ID
	        dto.setHealthCareVisitId(String.valueOf(row[1]));               // HEALTH_CARE_VISIT_ID
	        dto.setPatientPartyId(String.valueOf(row[2]));                  // PARTY_ID
	        dto.setHistoryOfPresentIllness(String.valueOf(row[4]));         // HISTORY_OF_PRESENT_ILLNESS
	        dto.setPastClinicalHistory(String.valueOf(row[5]));             // PAST_CLINICAL_HISTORY
	        dto.setProblemHistory(row[6] != null ? String.valueOf(row[6]) : "");         // PROBLEM_HISTORY
	        dto.setHospitalization(row[7] != null ? String.valueOf(row[7]) : "");             // HOSPITALIZATION
	        dto.setSurgicalHistory(String.valueOf(row[8]));                 // SURGICAL_HISTORY
	        dto.setMedicationHistory(String.valueOf(row[9]));               // MEDICATION_HISTORY
	        dto.setCreatedStamp(String.valueOf(row[10]));               // CREATED_STAMP
	        dto.setLastUpdatedStamp(String.valueOf(row[11]));           // LAST_UPDATED_STAMP
	        dto.setUserFullName(String.valueOf(row[12]));               // USER_FULLNAME
	        result.add(dto);
	    }

	    return result;
	}

	
	
	@Transactional
    public ResponseEntity<Object> saveClinicalHistory(HealthCareClinicalHistoryDTO dto) {
		
    	
    	String visitId = dto.getHealthCareVisitId();
    	String clinicalHistoryId = dto.getHealthCareClinicalHistoryId();
    	String patientPartyId = dto.getPatientPartyId();
    	boolean status = false;
    	
		if(Utils.isEmpty(clinicalHistoryId)) {
			clinicalHistoryId="";
		}
    	
    	if(Utils.isEmpty(visitId)) {
    		visitId = healthCareVisitService.createHealthRecord(dto.getPatientPartyId());
    	}
    	
    	HealthCareClinicalHistory clinicalHistory = new HealthCareClinicalHistory();
    	
   	    Optional<HealthCareClinicalHistory> optionalClinicalHistory = healthCareClinicalHistoryrepository.findById(clinicalHistoryId);
        if(optionalClinicalHistory.isPresent()) {
        	clinicalHistory = optionalClinicalHistory.get();
          }
        else{
        	clinicalHistoryId = commonService.getNextSequenceValue("HEALTH_CARE_CLINICAL_HISTORY");
        	clinicalHistory.setHealthCareClinicalHistoryId(clinicalHistoryId);
     	    status = true;
         }
        
        clinicalHistory.setHealthCareVisitId(visitId);
        clinicalHistory.setPartyId(patientPartyId);
        clinicalHistory.setHistoryOfPresentIllness(dto.getHistoryOfPresentIllness());
        clinicalHistory.setPastClinicalHistory(dto.getPastClinicalHistory());
        clinicalHistory.setProblemHistory(dto.getProblemHistory());
        clinicalHistory.setHospitalization(dto.getHospitalization());
        clinicalHistory.setSurgicalHistory(dto.getSurgicalHistory());
        clinicalHistory.setMedicationHistory(dto.getMedicationHistory());
        clinicalHistory.setUserType(commonService.getUserType(CurrentUserUtils.getRole()));
        clinicalHistory.setUserFullName(CurrentUserUtils.getFullName());
        
        healthCareClinicalHistoryrepository.save(clinicalHistory);
        
        visitService.updateVisit(visitId);
        
        dto.setHealthCareVisitId(visitId);
        dto.setHealthCareClinicalHistoryId(clinicalHistoryId);
        
        auditService.ehrAuditLog(MODULE_NAME,(status ? "Create" : "Update"), visitId, patientPartyId, clinicalHistoryId);

        
        if(status) {
         	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
         }
         else {
         	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
         }
	}
	
	
	@Transactional
    public ResponseDTO<Object> deleteClinicalHistory(String clinicalHistoryId) {
		
		
		if (Utils.isEmpty(clinicalHistoryId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Clinical History ID is missing or invalid.");
        }
		
		HealthCareClinicalHistory clinicalHistory = healthCareClinicalHistoryrepository.findById(clinicalHistoryId)
	            .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Clinical History Id not found for the provided ID."));

		String visitId = clinicalHistory.getHealthCareVisitId();
		String patientPartyId = clinicalHistory.getPartyId();
		
		healthCareClinicalHistoryrepository.delete(clinicalHistory);
		
		visitService.updateVisit(visitId);
		
        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, clinicalHistoryId);

		return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
		
	}
	
	public ResponseEntity<Map<String, Object>> getHistoryOfClinicalHistory(String patientPartyId, String search, Pageable pageable) {

	    if (Utils.isEmpty(patientPartyId)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Patient ID is missing or invalid.");
	    }

	    Page<Object[]> pageData = healthCareClinicalHistoryrepository
	            .searchClinicalHistoryByPatientPartyId(patientPartyId, search, pageable);

	    Page<HealthCareClinicalHistoryDTO> mappedPage = pageData.map(this::convertToDTO);

	    return Utils.buildPaginatedResponse("clinicalHistory", mappedPage);
	}

	private HealthCareClinicalHistoryDTO convertToDTO(Object[] row) {
	    HealthCareClinicalHistoryDTO dto = new HealthCareClinicalHistoryDTO();
	    dto.setHealthCareClinicalHistoryId(String.valueOf(row[0]));
	    dto.setHealthCareVisitId(String.valueOf(row[1]));
	    dto.setPatientPartyId(String.valueOf(row[2]));
	    dto.setHistoryOfPresentIllness(String.valueOf(row[4]));
	    dto.setPastClinicalHistory(String.valueOf(row[5]));
	    dto.setProblemHistory(String.valueOf(row[6]));
	    dto.setHospitalization(String.valueOf(row[7]));
	    dto.setSurgicalHistory(String.valueOf(row[8]));
	    dto.setMedicationHistory(String.valueOf(row[9]));
	    return dto;
	}

	

}
