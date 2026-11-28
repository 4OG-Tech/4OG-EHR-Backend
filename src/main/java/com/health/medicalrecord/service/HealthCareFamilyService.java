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
import com.health.medicalrecord.dto.HealthCareFamilyDTO;
import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.medicalrecord.repository.HealthCareFamilyRepository;
import com.health.model.entity.HealthCareFamily;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareFamilyService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	private final HealthCareVisitService visitService;
	
	private final HealthCareFamilyRepository healthCareFamilyRepository;
	
	private static final String MODULE_NAME = "Family Health";
	private static final String ICD_10="ICD_10";
	private static final String SNOMED_CT ="SNOMED_CT";
	private static final String FREE_TEXT = "FREE_TEXT";
	

    public List<HealthCareFamilyDTO> getFamilyByPatientPartyId(String partyId) {
        List<Object[]> rows = healthCareFamilyRepository.findHealthCareFamilyByPatientPartyId(partyId);
        List<HealthCareFamilyDTO> result = new ArrayList<>();

        for (Object[] row : rows) {
            HealthCareFamilyDTO dto = new HealthCareFamilyDTO();
            dto.setHealthCareVisitId((String) row[0]);
            dto.setHealthCareFamilyId((String) row[1]);
            dto.setPatientPartyId((String) row[2]);
            dto.setRelationShip((String) row[3]);

            if (!Utils.isEmpty(row[4])) {
                dto.setCode((String) row[4]);
                dto.setCodeType(ICD_10);
            } else if (!Utils.isEmpty(row[5])) {
                dto.setCode((String) row[5]);
                dto.setCodeType(SNOMED_CT);
            } else{
                dto.setCode(FREE_TEXT);
                dto.setDescription((String) row[7]); 
            }

            dto.setNotes((String) row[6]);        // DESCRIPTION → notes
            dto.setDescription((String) row[7]);  // SHORT_DESCRIPTION → description

            result.add(dto);
        }
        return result;
    }
    
    public List<HealthCareFamilyDTO> getFamilyByVisitId(String visitId) {
        List<Object[]> rows = healthCareFamilyRepository.findHealthCareFamilyByVisitId(visitId);
        List<HealthCareFamilyDTO> result = new ArrayList<>();

        for (Object[] row : rows) {
            HealthCareFamilyDTO dto = new HealthCareFamilyDTO();
            dto.setHealthCareVisitId((String) row[0]);
            dto.setHealthCareFamilyId((String) row[1]);
            dto.setPatientPartyId((String) row[2]);
            dto.setRelationShip((String) row[3]);

            if (!Utils.isEmpty(row[4])) {
                dto.setCode((String) row[4]);
                dto.setCodeType(ICD_10);
            } else if (!Utils.isEmpty(row[5])) {
                dto.setCode((String) row[5]);
                dto.setCodeType(SNOMED_CT);
            } else{
                dto.setCode(FREE_TEXT);
                dto.setDescription((String) row[7]); 
            }

            dto.setNotes((String) row[6]);        // DESCRIPTION → notes
            dto.setDescription((String) row[7]);  // SHORT_DESCRIPTION → description
            dto.setCreatedStamp((String) row[8]);
            dto.setLastUpdatedStamp((String) row[9]);
            dto.setUserFullName((String) row[10]); 

            result.add(dto);
        }
        return result;
    
    }
    public List<MedicalCodeDTO> findFreeTextFamilyByDoctorAndSearch(String search){
    	return healthCareFamilyRepository.findFreeTextFamilyByDoctorAndSearch(CurrentUserUtils.getPartyId(),search);
    }
	
	@Transactional
    public ResponseEntity<Object> saveAndUpdateFamily(HealthCareFamilyDTO dto) {
		
		String visitId = dto.getHealthCareVisitId();
		String familyId = dto.getHealthCareFamilyId();
		boolean status = false;
		
		
		if(Utils.isEmpty(visitId)) {
			visitId = healthCareVisitService.createHealthRecord(dto.getPatientPartyId());
    	}
		
		HealthCareFamily family = new  HealthCareFamily();
		
		Optional<HealthCareFamily> optionalFamily = healthCareFamilyRepository.findById(familyId);
		
		 if(optionalFamily.isPresent()) {
			 family = optionalFamily.get();
        }
        else{
        	familyId = commonService.getNextSequenceValue("HEALTH_CARE_FAMILY_PATIENT");
        	family.setHealthCareFamilyId(familyId);
        	status = true;
        }
		 
		 family.setHealthCareVisitId(visitId);
		 
		 switch (dto.getCodeType()) {
	        case ICD_10:
	        	family.setIcd10CmId(dto.getCode());
	        	family.setSnomedCt(null);
	            break;
	        case SNOMED_CT:
	        	family.setSnomedCt(dto.getCode());
	        	family.setIcd10CmId(null);
	            break;
	        case FREE_TEXT:
	        	family.setShortDescription(dto.getCode());
	        	family.setIcd10CmId(null);
	        	family.setSnomedCt(null);
	            break;
	        default:
	            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Type Can not be Matched");
	    }
		 
		 family.setPatientPartyId(dto.getPatientPartyId());
		 family.setRelationship(dto.getRelationShip());
		 family.setShortDescription(dto.getDescription());
		 family.setDescription(dto.getNotes());
		 family.setUserFullName(CurrentUserUtils.getFullName());
		 
		 healthCareFamilyRepository.save(family);
		 
		 dto.setHealthCareFamilyId(familyId);
		 dto.setHealthCareVisitId(visitId);
		 
		 auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, dto.getPatientPartyId(), familyId);
		 
		 visitService.updateVisit(visitId);
		 
		 if(status) {
			 return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
	    }
	    else {
	    	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
	    }
	}
	
	@Transactional
    public ResponseDTO<Object> deletefamily(String familyId) {

        if (Utils.isEmpty(familyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Family ID is missing or invalid.");
        }
        
        Optional <HealthCareFamily> optionalFamily = healthCareFamilyRepository.findById(familyId);
        
        if(optionalFamily.isEmpty()) {
        	 throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No visit reason found for the given Family ID.");
        }
        HealthCareFamily family = optionalFamily.get();
        String visitId = family.getHealthCareVisitId();
        String patientPartyId = family.getPatientPartyId();
        
        healthCareFamilyRepository.delete(family);
        
        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, familyId);

        return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
	}
	
	public ResponseEntity<Map<String, Object>> getFamilyByPatientPartyId(String patientPartyId,String visitId, String search, Pageable pageable) {

	    if (Utils.isEmpty(patientPartyId)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Patient ID is missing or invalid.");
	    }

	    Page<Object[]> pageData = healthCareFamilyRepository.searchHealthCareFamilyByPatientPartyId(patientPartyId,visitId, search, pageable);
	    Page<HealthCareFamilyDTO> mappedPage = pageData.map(this::convertToDTO);

	    return Utils.buildPaginatedResponse("family", mappedPage);
	}

	private HealthCareFamilyDTO convertToDTO(Object[] row) {
	    HealthCareFamilyDTO dto = new HealthCareFamilyDTO();
	    dto.setHealthCareVisitId((String) row[0]);
	    dto.setHealthCareFamilyId((String) row[1]);
	    dto.setPatientPartyId((String) row[2]);
	    dto.setRelationShip((String) row[3]);

	    if (!Utils.isEmpty(row[4])) {
	        dto.setCode((String) row[4]);
	        dto.setCodeType("ICD_10");
	    } else if (!Utils.isEmpty(row[5])) {
	        dto.setCode((String) row[5]);
	        dto.setCodeType("SNOMED_CT");
	    } else {
	        dto.setCode("FREE_TEXT");
	        dto.setDescription((String) row[7]); // SHORT_DESCRIPTION
	    }

	    dto.setNotes((String) row[6]);        // DESCRIPTION → notes
	    dto.setDescription((String) row[7]);  // SHORT_DESCRIPTION → description

	    return dto;
	}


}
