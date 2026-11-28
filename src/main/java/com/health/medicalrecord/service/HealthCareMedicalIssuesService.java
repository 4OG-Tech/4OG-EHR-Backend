package com.health.medicalrecord.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareMedicalIssuesDTO;
import com.health.medicalrecord.repository.HealthCareMedicalIssuesRepository;
import com.health.model.entity.HealthCareMedicalIssues;
import com.health.patient.repository.PatientRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareMedicalIssuesService {
	
		private final CommonService commonService;
		private final PatientRepository patientRepository;
		private final HealthCareVisitService healthCareVisitService;
		private final HealthCareAuditService auditService;
		private final HealthCareMedicalIssuesRepository healthCareMedicalIssuesRepository;
		
		private static final  String MODULE_NAME = "ROS";
	
	public ResponseEntity<Object> saveHealthCareMedicalIssues(HealthCareMedicalIssuesDTO dto) {
	    HealthCareMedicalIssues entity = new HealthCareMedicalIssues();
	    String doctorPartyId = CurrentUserUtils.getPartyId();  
	    String action = "";
	 

	    // Validate patientPartyId presence and existence
	    if (Utils.isEmpty(dto.getPatientPartyId())) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is missing.");
	    } else if (!patientRepository.existsById(dto.getPatientPartyId())) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Patient not found.");
	    }

	    // Create or update visit record
	    String visitId = Utils.isEmpty(dto.getHealthCareVisitId())
	            ? healthCareVisitService.createHealthRecord(dto.getPatientPartyId())
	            : healthCareVisitService.updateHealthRecord(dto.getHealthCareVisitId());
	    
	    dto.setHealthCareVisitId(visitId);	   
	    
	    // Create or update logic based on medicalIssueId
	    if (Utils.isEmpty(dto.getMedicalIssueId())) {
	        // Validate: only one medical issue record per visit
	        if (healthCareMedicalIssuesRepository.existsByHealthCareVisitId(dto.getHealthCareVisitId())) 
	            throw new GlobalException(ResponseMessage.SAVE_FAILED, "A medical issue record already exists for this visit.");
	        
	        dto.setMedicalIssueId(commonService.getNextSequenceValue("MEDICAL_ISSUE_ID"));
	        action = "Create";
	    } else if (!healthCareMedicalIssuesRepository.existsById(dto.getMedicalIssueId())) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Medical Issue ID Not Found.");
	    } else {
	        action = "Update";
	        String existingVisitId = healthCareMedicalIssuesRepository.findHealthCareVisitIdByMedicalIssueId(dto.getMedicalIssueId());
	        if (Utils.isEmpty(dto.getHealthCareVisitId())) {
	            dto.setHealthCareVisitId(existingVisitId);
	        }
	    }

	    // Map DTO to Entity with null checks
	    entity.setMedicalIssueId(dto.getMedicalIssueId());
	    entity.setHealthCareVisitId(dto.getHealthCareVisitId());
	    entity.setDoctorPartyId(doctorPartyId);
	    entity.setPatientPartyId(dto.getPatientPartyId());

	    entity.setGeneralIssues(!Utils.isEmpty(dto.getGeneralIssues()) ? dto.getGeneralIssues() : null);
	    entity.setSkinIssues(!Utils.isEmpty(dto.getSkinIssues()) ? dto.getSkinIssues() : null);
	    entity.setHeentIssues(!Utils.isEmpty(dto.getHeentIssues()) ? dto.getHeentIssues() : null);
	    entity.setCardiovascularIssues(!Utils.isEmpty(dto.getCardiovascularIssues()) ? dto.getCardiovascularIssues() : null);
	    entity.setRespiratoryIssues(!Utils.isEmpty(dto.getRespiratoryIssues()) ? dto.getRespiratoryIssues() : null);
	    entity.setGastrointestinalIssues(!Utils.isEmpty(dto.getGastrointestinalIssues()) ? dto.getGastrointestinalIssues() : null);
	    entity.setGenitourinaryIssues(!Utils.isEmpty(dto.getGenitourinaryIssues()) ? dto.getGenitourinaryIssues() : null);
	    entity.setMusculoskeletalIssues(!Utils.isEmpty(dto.getMusculoskeletalIssues()) ? dto.getMusculoskeletalIssues() : null);
	    entity.setNeurologicalIssues(!Utils.isEmpty(dto.getNeurologicalIssues()) ? dto.getNeurologicalIssues() : null);
	    entity.setPsychiatricIssues(!Utils.isEmpty(dto.getPsychiatricIssues()) ? dto.getPsychiatricIssues() : null);
	    entity.setEndocrineIssues(!Utils.isEmpty(dto.getEndocrineIssues()) ? dto.getEndocrineIssues() : null);
	    entity.setHematologicIssues(!Utils.isEmpty(dto.getHematologicIssues()) ? dto.getHematologicIssues() : null);
	    entity.setUserFullName(CurrentUserUtils.getFullName());

	    healthCareMedicalIssuesRepository.save(entity);
	    auditService.ehrAuditLog(MODULE_NAME, action, visitId, dto.getPatientPartyId(), dto.getMedicalIssueId());

	    if (action.equals("Create")) {
	        return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
	    } else {
	        return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
	    }
	}
	public List<HealthCareMedicalIssuesDTO> getMedicalIssueByVisitId(String visitId) {
	    List<HealthCareMedicalIssues> entities = healthCareMedicalIssuesRepository.findByHealthCareVisitId(visitId);
	    List<HealthCareMedicalIssuesDTO> dtoList = new ArrayList<>();
	    for (HealthCareMedicalIssues entity : entities) {
	        HealthCareMedicalIssuesDTO dto = new HealthCareMedicalIssuesDTO();
	        BeanUtils.copyProperties(entity, dto); // works since types match
	        dto.setCreatedStamp(entity.getCreatedStamp() != null ? entity.getCreatedStamp().toString() : null);
	        dto.setLastUpdatedStamp(entity.getLastUpdatedStamp() != null ? entity.getLastUpdatedStamp().toString() : null);
	        dtoList.add(dto);
	    }

	    return dtoList;
	}


	 
	 public ResponseDTO<Object> deleteMedicalIssue(String medicalIssueId) {
		    if (Utils.isEmpty(medicalIssueId)) 
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Medical Issue ID is required.");

		    if (!healthCareMedicalIssuesRepository.existsById(medicalIssueId)) 
		        throw new GlobalException(ResponseMessage.NOT_FOUND, "Medical Issue not found with ID: " + medicalIssueId);


		    List<Object[]> results = healthCareMedicalIssuesRepository.findVisitIdAndPatientPartyIdByMedicalIssueId(medicalIssueId);
		    if (results == null || results.isEmpty()) 
		        throw new GlobalException(ResponseMessage.NOT_FOUND, "Failed to fetch visit or patient data for Medical Issue ID: " + medicalIssueId);

		    Object[] auditInfo = results.get(0);
		    if (auditInfo == null || auditInfo.length != 2)
		        throw new GlobalException(ResponseMessage.NOT_FOUND, "Invalid audit data for Medical Issue ID: " + medicalIssueId);

		    String visitId = Utils.isEmpty(auditInfo[0]) ? null : auditInfo[0].toString();
		    String patientPartyId = Utils.isEmpty(auditInfo[1]) ? null : auditInfo[1].toString();
		    
		    healthCareMedicalIssuesRepository.deleteById(medicalIssueId);

		    auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, medicalIssueId);

		    return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
		}


}