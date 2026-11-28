package com.health.medicalrecord.service;

import com.health.calendar.service.CalendarService;
import com.health.common.repository.HealthCareVisitReasonRepository;
import com.health.common.repository.ModuleLabelRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareDiagnosisAssignDTO;
import com.health.medicalrecord.dto.HealthCareDiagnosisRequestDTO;
import com.health.medicalrecord.dto.HealthCareDiagnosisResponseDTO;
import com.health.medicalrecord.repository.HealthCareDiagnosisAssignRepository;
import com.health.medicalrecord.repository.HealthCareDiagnosisRepository;
import com.health.model.entity.HealthCareDiagnosis;
import com.health.model.entity.HealthCareDiagnosisAssign;
import com.health.model.entity.HealthCareVisit;
import com.health.model.entity.HealthCareVisitReason;
import com.health.model.entity.Party;
import com.health.model.entity.Patient;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HealthCareDiagnosisService {

	private final CommonService commonService;
	private final CalendarService calendarService;
	private final HealthCareVisitService healthCareVisitService;
	private final HealthCareAuditService auditService;
	private final HealthCareVisitService visitService;
	
    private final HealthCareDiagnosisRepository healthCareDiagnosisRepository;
    private final HealthCareVisitReasonRepository healthCareVisitReasonRepository;
    private final HealthCareDiagnosisAssignRepository healthCareDiagnosisAssignRepository;
    private final MedicalrecordLabelService medicalrecordLabelService;
    private final ModuleLabelRepository moduleLabelRepository;
    
    private static final String MODULE_NAME = "Problem";
	private static final String ICD_10="ICD_10";
	private static final String SNOMED_CT ="SNOMED_CT";
	private static final String FREE_TEXT = "FREE_TEXT";

    
    public List<HealthCareDiagnosisResponseDTO> getDiagnosisByVisit(String visitId) {
    	
    	if(Utils.isEmpty(visitId)) {
    		throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Visit ID is missing or invalid.");
    	}
       
        List<Object[]> resultList = healthCareDiagnosisRepository.getDiagnosisByVisitId(visitId);
        
        List<HealthCareDiagnosisResponseDTO> dtoList = new ArrayList<>();
        for (Object[] row : resultList) {
        	
            HealthCareDiagnosisResponseDTO dto = new HealthCareDiagnosisResponseDTO();
            
            // Determine codeType and code
            dto.setHealthCareDiagnosisId((String) row[0]);
            if (!Utils.isEmpty(row[1])) {
                dto.setCodeType(ICD_10);
                dto.setCode((String) row[1]);
            } else if (!Utils.isEmpty(row[2])) {
                dto.setCodeType(SNOMED_CT);
                dto.setCode((String) row[2]);
            } else {
                dto.setCodeType(FREE_TEXT);
                //dto.setCode((String) row[4]);
            }
            
            dto.setPatientPartyId((String) row[3]);
            dto.setNotes((String) row[4]);
            dto.setDescription((String) row[5]);
            
            // Convert dates
            dto.setFromDate(calendarService.formatTimestamp(row[6]));
            dto.setThruDate(calendarService.formatTimestamp(row[7]));
            dto.setHealthCareVisitId((String) row[8]);
            dto.setHealthCareVisitReasonId((String) row[9]);
            dto.setCreatedStamp((String) row[10]);
            dto.setLastUpdatedStamp((String) row[11]);
            dto.setUserFullName((String) row[12]);
            Set<String> labLabels = moduleLabelRepository.findLabelsByModuleAssignId(dto.getHealthCareDiagnosisId(), "DIAGNOSIS");
            dto.setLabels(labLabels);
            
            System.out.println("Labels in Service for " + dto.getHealthCareDiagnosisId() + ": " + labLabels);

            dtoList.add(dto);
        }

        return dtoList;
    }

    public Page<HealthCareDiagnosisResponseDTO> findPastHealthCareDiagnosis(String patientPartyId,String visitId,String type,Pageable pageable) {
    	 Page<Object[]> page;
        if ("cured".equalsIgnoreCase(type)) {
	        page = healthCareDiagnosisRepository.findPastHealthCareDiagnosis(patientPartyId, pageable);
	    } else if ("uncured".equalsIgnoreCase(type)) {
	        page = healthCareDiagnosisRepository.findUncuredHealthCareDiagnosis(patientPartyId,visitId,pageable);
	    } else {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Type is invalid or Empty");
	    }
        return page.map(this::mapToDTO); // Convert each Object[] to DTO
    }

    private HealthCareDiagnosisResponseDTO mapToDTO(Object[] row) {
        HealthCareDiagnosisResponseDTO dto = new HealthCareDiagnosisResponseDTO();

        dto.setHealthCareDiagnosisId((String) row[0]);

        if (!Utils.isEmpty(row[1])) {
            dto.setCodeType(ICD_10);
            dto.setCode((String) row[1]);
        } else if (!Utils.isEmpty(row[2])) {
            dto.setCodeType(SNOMED_CT);
            dto.setCode((String) row[2]);
        } else {
            dto.setCodeType(FREE_TEXT);
            dto.setCode((String) row[4]);
        }

        dto.setPatientPartyId((String) row[3]);
        dto.setDescription((String) row[5]);
        dto.setNotes((String) row[4]);
        dto.setFromDate(calendarService.formatTimestamp(row[6]));
        dto.setThruDate(calendarService.formatTimestamp(row[7]));
        dto.setHealthCareVisitId((String)row[8]);
        dto.setHealthCareVisitReasonId((String)row[9]);

        return dto;
    }


    @Transactional
    public ResponseEntity<Object> saveDiagnosis(HealthCareDiagnosisRequestDTO dto) {
    	
    	String visitId = dto.getHealthCareVisitId(); 
    	String  diagnosisId = dto.getHealthCareDiagnosisId();
    	String role = CurrentUserUtils.getRole();
    	boolean status = false;
    	if(Utils.isEmpty(visitId)) {
    		visitId = healthCareVisitService.createHealthRecord(dto.getPatientPartyId());
    	}

    	HealthCareDiagnosis diagnosis = new HealthCareDiagnosis();
    	Optional<HealthCareDiagnosis> optionalDiagnosis = healthCareDiagnosisRepository.findById(diagnosisId);
    	
    	if (Utils.isEmpty(dto.getCode())) {
			if (!Utils.isEmpty(dto.getDescription())) {
				if(dto.getDescription().length() > 200) {
					throw new GlobalException(ResponseMessage.INVALID_CODE_DESCRIPTION);
				}
			} else {
				throw new GlobalException(ResponseMessage.CODE_ID_NOT_FOUND);
			}
		} else {
			if (CurrentUserUtils.getPlan().contains("BASIC")) {
				if (Utils.isEmpty(diagnosisId)) {
			        throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
			    }
			}
		}
    	
        if(optionalDiagnosis.isPresent()) {
        	diagnosis = optionalDiagnosis.get();
        }
        else{
        	if(!dto.getCodeType().equals(FREE_TEXT) && CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) {
        		 throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
            }
        	diagnosisId = commonService.getNextSequenceValue("HEALTH_CARE_DIAGNOSIS");
        	diagnosis.setHealthCareDiagnosisId(diagnosisId);
        	status = true;
        }
    	
    	switch (dto.getCodeType()) {
	        case ICD_10:
	            diagnosis.setIcd10CmId(dto.getCode());
	            diagnosis.setSnomedCt(null);
	            break;
	        case SNOMED_CT:
	            diagnosis.setSnomedCt(dto.getCode());
	            diagnosis.setIcd10CmId(null);
	            break;
	        case FREE_TEXT:
	            diagnosis.setShortDescription(dto.getCode());
	            diagnosis.setIcd10CmId(null);
	            diagnosis.setSnomedCt(null);
	            break;
	        default:
	            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Type Can not be Matched");
	    }
        
        Patient patient = commonService.fetchPatient(dto.getPatientPartyId());
        diagnosis.setPatient(patient);
        diagnosis.setUpdatedTimestamp(Utils.getSQLTimestamp());
        diagnosis.setUserType(commonService.getUserType(role));
        diagnosis.setUserFullname(CurrentUserUtils.getFullName());
        diagnosis.setFromDate(dto.getFromDate());
        diagnosis.setShortDescription(dto.getDescription());
        diagnosis.setDescription(dto.getNotes());
        
        healthCareDiagnosisRepository.save(diagnosis);
        
        visitService.updateVisit(visitId);
        
        if(dto.isAddFavourites()) {
        	HealthCareDiagnosisAssignDTO diagnosisAssgnRequestDTO = new HealthCareDiagnosisAssignDTO();
        	diagnosisAssgnRequestDTO.setCodeType(dto.getCodeType());
        	diagnosisAssgnRequestDTO.setCode(dto.getCode());
        	diagnosisAssgnRequestDTO.setDescription(dto.getDescription());
        	diagnosisAssgnRequestDTO.setNotes(dto.getNotes());
        	
//        	List<String> labels = dto.getLabels();
//            
//        	medicalrecordLabelService.saveLabels(diagnosisId, "DIAGNOSIS", labels);
        	saveFavoriteDiagnosis(diagnosisAssgnRequestDTO , (List<String>) dto.getLabels());
        }
        
        //return Response Message
        HealthCareDiagnosisResponseDTO healthCareDiagnosisResponseDTO = new HealthCareDiagnosisResponseDTO();
        healthCareDiagnosisResponseDTO.setHealthCareVisitId(visitId);
        healthCareDiagnosisResponseDTO.setHealthCareDiagnosisId(diagnosisId);
        healthCareDiagnosisResponseDTO.setCodeType(dto.getCodeType());
        healthCareDiagnosisResponseDTO.setCode(dto.getCode());
        healthCareDiagnosisResponseDTO.setDescription(dto.getDescription());
        healthCareDiagnosisResponseDTO.setNotes(dto.getNotes());
        healthCareDiagnosisResponseDTO.setPatientPartyId(dto.getPatientPartyId());
        healthCareDiagnosisResponseDTO.setFromDate(calendarService.formatTimestamp(dto.getFromDate()));
        
        // Build audit log
        auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, dto.getPatientPartyId(), diagnosisId);

        if(status) {
        	HealthCareVisitReason healthCareVisitReason = new HealthCareVisitReason();
        	String healthCareVisitReasonId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_REASON");
        	healthCareVisitReason.setId(healthCareVisitReasonId);	
        	healthCareVisitReason.setDiagnosis(diagnosis);
        	HealthCareVisit healthCareVisit = new HealthCareVisit();
        	healthCareVisit.setHealthCareVisitId(visitId);
        	healthCareVisitReason.setVisit(healthCareVisit);
        	healthCareVisitReasonRepository.save(healthCareVisitReason);
        	healthCareDiagnosisResponseDTO.setHealthCareVisitReasonId(healthCareVisitReasonId);
        	return ResponseDTO.gsonResponse(ResponseDTO.created(healthCareDiagnosisResponseDTO, ResponseMessage.SAVE_SUCCESS)); 
        }
        else {
        	return ResponseDTO.gsonResponse(ResponseDTO.success(healthCareDiagnosisResponseDTO, ResponseMessage.UPDATE_SUCCESS)); 
        }
	    
    }
    
    
    //Favorite Problems save and Update 
    @Transactional
    public ResponseEntity<Object> saveFavoriteDiagnosis(HealthCareDiagnosisAssignDTO dto , List<String> labels) {
    	
    	String  diagnosisAssgnId = dto.getHealthCareDiagnosisAssgnId();
    	String doctorPartyId = CurrentUserUtils.getPartyId();
    	boolean status = false;
    	
    	 // Duplicate check logic for both insert and update
	    boolean isDuplicate = Utils.isEmpty(diagnosisAssgnId)
	            ? healthCareDiagnosisAssignRepository.existsByCodeOrDescription(
	            		!Utils.isEmpty(dto.getCode()) ? dto.getCode() : null,!Utils.isEmpty(dto.getDescription()) ? dto.getDescription() : null, doctorPartyId)
	            : healthCareDiagnosisAssignRepository.existsByCodeOrDescriptionAndIdNot(
	            		!Utils.isEmpty(dto.getCode()) ? dto.getCode() : null,!Utils.isEmpty(dto.getDescription()) ? dto.getDescription() : null, doctorPartyId, diagnosisAssgnId);

	    if (isDuplicate) {
	        throw new GlobalException(ResponseMessage.FAVOURITE_ITEM_ALREADY_EXISTS,"Problems/Assessment already exists in favorites.");
	    }
    	
    	HealthCareDiagnosisAssign diagnosisAssign = new HealthCareDiagnosisAssign();
    	if(Utils.isEmpty(diagnosisAssgnId)) {
    		if(!dto.getCodeType().equals(FREE_TEXT) && CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) {
    			 throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
            }
            diagnosisAssgnId = commonService.getNextSequenceValue("HEALTH_CARE_DIAGNOSIS_ASSIGN");
        	status = true;
    	}else {
    	  Optional<HealthCareDiagnosisAssign> optionalDiagnosisAssgin = healthCareDiagnosisAssignRepository.findById(diagnosisAssgnId);       	
      	  if (optionalDiagnosisAssgin.isEmpty()) {
      	        throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Data not found with this ID: " + diagnosisAssgnId);
      	    }      	
    	 }
  	        diagnosisAssign = new HealthCareDiagnosisAssign();
    	
	
    	switch (dto.getCodeType()) {
        case ICD_10:
        	diagnosisAssign.setIcd10CmId(dto.getCode());
        	diagnosisAssign.setSnomedCt(null);
            break;
        case SNOMED_CT:
        	diagnosisAssign.setSnomedCt(dto.getCode());
        	diagnosisAssign.setIcd10CmId(null);
            break;
        case FREE_TEXT:
        	diagnosisAssign.setShortDescription(dto.getCode());
        	diagnosisAssign.setIcd10CmId(null);
        	diagnosisAssign.setSnomedCt(null);
            break;
        default:
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Type Can not be Matched");
    	}
    	
    	diagnosisAssign.setHealthCareDiagnosisAssignId(diagnosisAssgnId);
        Party doctor = commonService.fetchPartyId(doctorPartyId);
        diagnosisAssign.setDoctor(doctor);
    	diagnosisAssign.setShortDescription(dto.getDescription());
    	diagnosisAssign.setDescription(dto.getNotes());
    	
    	healthCareDiagnosisAssignRepository.save(diagnosisAssign);
    	
    	medicalrecordLabelService.saveLabels(diagnosisAssign.getHealthCareDiagnosisAssignId(), "DIAGNOSIS", labels);
    	
    	if(status) {
    		String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " created.";
    	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
    		return ResponseDTO.gsonResponse(ResponseDTO.created(null, ResponseMessage.SAVE_SUCCESS));
    	}
    	else {
    		String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " edited.";
    	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
    		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
    	}
    }
    
    @Transactional
    public ResponseEntity<Object> updateOldDiagnosis(HealthCareDiagnosisRequestDTO dto) {
        String diagnosisId = dto.getHealthCareDiagnosisId();
        String visitId = dto.getHealthCareVisitId();

        if (Utils.isEmpty(diagnosisId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Diagnosis ID is required.");
        }
        
        Optional<HealthCareDiagnosis> optionalDiagnosis = healthCareDiagnosisRepository.findById(diagnosisId);
        if (!optionalDiagnosis.isPresent()) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Diagnosis not found for the provided ID.");
        }

        HealthCareDiagnosis diagnosis = optionalDiagnosis.get();
        diagnosis.setThruDate(Utils.getSQLTimestamp());
        String patientPartyId = diagnosis.getPatient().getPartyId();
        healthCareDiagnosisRepository.save(diagnosis);
        
        // Build audit log
        auditService.ehrAuditLog(MODULE_NAME, "Cured", visitId, patientPartyId, diagnosisId);

        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
    }

    
    @Transactional
    public ResponseDTO<Object> deleteDiagnosis(String diagnosisId) {

        if (Utils.isEmpty(diagnosisId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Diagnosis ID is missing or invalid.");
        }

        HealthCareDiagnosis diagnosis = healthCareDiagnosisRepository.findById(diagnosisId)
            .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Diagnosis not found for the provided ID."));

        List<Object[]> results = healthCareVisitReasonRepository.findVisitReasonIdByDiagnosisId(diagnosisId);
        
        if (Utils.isEmpty(results)) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No visit reason found for the given diagnosis ID.");
        }
        Object[] result = results.get(0);
        
        String visitReasonId = String.valueOf(result[0]);
        String visitId = String.valueOf(result[1]);
        String patientPartyId = diagnosis.getPatient().getPartyId();

        healthCareVisitReasonRepository.deleteById(visitReasonId);
        healthCareDiagnosisRepository.delete(diagnosis);
        
        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, diagnosisId);

        return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
    }
    
    @Transactional
    public ResponseEntity<Object> deleteFavoriteDiagnosis(HealthCareDiagnosisAssignDTO dto) {

        if (Utils.isEmpty(dto.getDiagnosisAssignIds())) 
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Diagnosis Assign IDs are missing.");
        

        List<HealthCareDiagnosisAssign> existingRecords = healthCareDiagnosisAssignRepository.findAllById(dto.getDiagnosisAssignIds());

        if (existingRecords.isEmpty()) 
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No matching Diagnosis Assign records found.");

        Set<String> foundIds = existingRecords.stream()
                .map(HealthCareDiagnosisAssign::getHealthCareDiagnosisAssignId)
                .collect(Collectors.toSet());

        List<String> invalidIds = dto.getDiagnosisAssignIds().stream()
                .filter(id -> !foundIds.contains(id))
                .toList();

        healthCareDiagnosisAssignRepository.deleteAllById(foundIds);

        Map<String, Object> response = new HashMap<>();
        response.put("deletedDiagnosisAssignIds", foundIds);
        response.put("invalidDiagnosisAssignIds", invalidIds);

        String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(foundIds.size() > 1 ? "s" : "")+" deleted.";
	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);
        return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
    }

    public List<HealthCareDiagnosisAssignDTO> getDiagnosisAssigns(String search , String labels) {
    	 String role = CurrentUserUtils.getRole();
         String partyId = CurrentUserUtils.getPartyId();
         String parentPartyId = CurrentUserUtils.getGrandParentId();
         
         List<String> doctorPartyIds = (AppConstants.OWNER_ROLE).equalsIgnoreCase(role)
                 ? List.of(partyId)
                 : List.of(parentPartyId, partyId);
         
         
         if(Utils.isEmpty(labels)) {
        	 List<HealthCareDiagnosisAssign> rows = healthCareDiagnosisAssignRepository.findDiagnosisAssignsBySearchWithoutPagination(doctorPartyIds, search);       
             return rows.stream().map(entity -> mapToDTO(entity, role, parentPartyId)).collect(Collectors.toList());
         }else {
        	 List<HealthCareDiagnosisAssign> rows = healthCareDiagnosisAssignRepository.findDiagnosisAssignsLabelsBySearchWithoutPagination(doctorPartyIds , labels);       
             return rows.stream().map(entity -> mapToDTO(entity, role, parentPartyId)).collect(Collectors.toList());
         }
    }

    private HealthCareDiagnosisAssignDTO mapToDTO(HealthCareDiagnosisAssign entity, String role, String parentPartyId) {
        HealthCareDiagnosisAssignDTO dto = new HealthCareDiagnosisAssignDTO();
        dto.setHealthCareDiagnosisAssgnId(entity.getHealthCareDiagnosisAssignId());
        dto.setDescription(entity.getShortDescription());
        dto.setNotes(entity.getDescription());

        if (!Utils.isEmpty(entity.getIcd10CmId())) {
            dto.setCodeType(ICD_10);
            dto.setCode(entity.getIcd10CmId());
        } else if (!Utils.isEmpty(entity.getSnomedCt())) {
            dto.setCodeType(SNOMED_CT);
            dto.setCode(entity.getSnomedCt());
        } else {
            dto.setCodeType(FREE_TEXT);
         //   dto.setCode(entity.getShortDescription());
        }
      
        if (!AppConstants.OWNER_ROLES.contains(role)) {
            String doctorPartyIdInRow = (entity.getDoctor() != null) ? entity.getDoctor().getPartyId() : null;
            dto.setDataFrom(parentPartyId.equals(doctorPartyIdInRow) ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE);
        }
        return dto;
    }

    
    public List<HealthCareDiagnosisResponseDTO> getPreviousDiagnosis(String patientPartyId, String doctorPartyId, String visitId) {
        List<Object[]> rows;

        if (Utils.isEmpty(visitId)) {
            rows = healthCareDiagnosisRepository.findLatestDiagnosisByDoctorAndPatient(patientPartyId, doctorPartyId);
        } else {
            rows = healthCareDiagnosisRepository.findPreviousDiagnosisByDoctorAndPatientBeforeVisit(patientPartyId, doctorPartyId, visitId);
        }

        return rows.stream().map(this::mapToDTO).collect(Collectors.toList());
    }
    
    public List<String> getFreeTextForDiagnoses(String seachData) {
    	return healthCareDiagnosisRepository.findShortDescriptionsByDoctorAndSearch(CurrentUserUtils.getPartyId(), seachData);
    }


}
