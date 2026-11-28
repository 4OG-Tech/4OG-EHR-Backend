package com.health.medicalrecord.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import com.health.common.repository.CptRepository;
import com.health.common.repository.DescriptionSRepository;
import com.health.common.repository.HcpcsRepository;
import com.health.common.repository.HospitalProcedureCodeRepository;
import com.health.common.repository.Icd10PcsRepository;
import com.health.exception.GlobalException;
import com.health.common.service.CommonService;
import com.health.constants.ResponseMessage;
import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.medicalrecord.repository.HealthCareFamilyRepository;
import com.health.medicalrecord.repository.IcdCodeRepository;
import com.health.medicalrecord.repository.LoincRepository;
import com.health.medicalrecord.repository.RxnconsoRepository;
import com.health.medicalrecord.repository.SigCodeRepository;
import com.health.medicalrecord.repository.VaccineRepository;
import com.health.util.CurrentUserUtils;
import com.jayway.jsonpath.internal.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MedicalCodeService {

    private final IcdCodeRepository icdCodeRepository;
	private final Icd10PcsRepository icd10PcsRepo;
	private final DescriptionSRepository descriptionSRepo;
	private final CptRepository cptRepository;
	private final HcpcsRepository hcpcsRepository;
	private final HospitalProcedureCodeRepository hospitalProcedureCodeRepos;
    private final LoincRepository loincRepo;
    private final CommonService commonService;
    private final VaccineRepository vaccineRepository;
    private final HealthCareFamilyRepository healthCareFamilyRepository;
    private final RxnconsoRepository rxnconsoRepository;
    private final SigCodeRepository sigCodeRepository;

    
    public List<Map<String, Object>> getCodesByType(String codeType, String subModule, String search) {
        String sanitizedSearchString = sanitize(search);
        //search with single char also
        Set<String> allowedCodeTypes = Set.of("cvx", "procedure_code");
        Set<String> allowedSubTypes = Set.of("lab", "medication");

        if ((!(allowedCodeTypes.contains(codeType.toLowerCase())) && !(allowedSubTypes.contains(subModule.toLowerCase()))  && sanitizedSearchString.length() < 3  && sanitizedSearchString.length() != 0) || CurrentUserUtils.getPlan().contains("BASIC")) {
            return new ArrayList<>(); 
        }
        
        if(sanitizedSearchString.isEmpty()) {
        	return new ArrayList<>(); 
        }
        
        switch (codeType.toLowerCase()) {
	        case "icd":
	            return commonService.medicalCodeResponseMapping(getIcdCodes(subModule, sanitizedSearchString), false);
	        case "snomed":
	            return commonService.medicalCodeResponseMapping(getSnomedCodes(subModule, sanitizedSearchString), false);
	        case "cpt":
	            return commonService.medicalCodeResponseMapping(getCptCodes(subModule, sanitizedSearchString), false);
	        case "hcpcs":
	            return commonService.medicalCodeResponseMapping(getHcpcsCodes(subModule, sanitizedSearchString), false);
	        case "rxnorm":
	            return commonService.medicalCodeResponseMapping(getRxnormCodes(subModule, sanitizedSearchString,
	            		CurrentUserUtils.getPartyId(),CurrentUserUtils.getGrandParentId()), true);
	        case "procedure_code":
	            return commonService.medicalCodeResponseMapping(hospitalProcedureCodeRepos.searchCustomProcedureCode(sanitizedSearchString, 
	            		CurrentUserUtils.getGrandParentId(),true, PageRequest.of(0, 15)), true);
	        case "loinc":
		        return commonService.medicalCodeResponseMapping(getLoincCodes(subModule,sanitizedSearchString,
		        		CurrentUserUtils.getGrandParentId(),CurrentUserUtils.getPartyId()), true);
	        case "cvx":
	        	return getVaccineCodes(subModule,sanitizedSearchString);
	        case "freetext":
	        	return commonService.medicalCodeResponseMapping(getFreeTextCodes(subModule,sanitizedSearchString),false);
	        case "sig":
	        	return getSigCode(subModule,sanitizedSearchString,CurrentUserUtils.getPartyId());
	        default:
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid Code Type");
        }
    }
    

	public List<MedicalCodeDTO> getFreeTextCodes(String type,String search){
    	switch(type.toLowerCase()) {
    		case "familyhistory":
            return healthCareFamilyRepository.findFreeTextFamilyByDoctorAndSearch(CurrentUserUtils.getPartyId(),search);
    		case "problems":
                return icd10PcsRepo.searchICD10PCS(search);
    	}
    	return null;
    }


	public List<MedicalCodeDTO> getIcdCodes(String type, String search) {
        String fullTextSearch = "+" + search + "*";

    	 switch(type.toLowerCase()) {
	         case "procedure":
	             return icd10PcsRepo.searchICD10PCS(search);
	         default:
	             return icdCodeRepository.searchIcd10Common(fullTextSearch,search,type.toLowerCase());
    	 }
    }
    public List<MedicalCodeDTO> getSnomedCodes(String type, String search) {
        String fullTextSearch = "+" + search + "*";

        switch (type.toLowerCase()) {
            case "problems":
            	return descriptionSRepo.searchProblemOrFamilyHistory(fullTextSearch);
            case "familyhistory":
                return descriptionSRepo.searchProblemOrFamilyHistory(fullTextSearch);
            case "procedure":
            	return descriptionSRepo.searchSnomedProcedure(fullTextSearch);
            case "status":
            	return descriptionSRepo.searchStatus(fullTextSearch);
            case "allergy":
            	return descriptionSRepo.searchFoodAllergy(fullTextSearch);
            default:
    	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid SubType");
        }
    }

    public List<MedicalCodeDTO> getCptCodes(String type, String search) {
   	 	switch(type.toLowerCase()) {
	         case "procedure":
	             return cptRepository.searchProcedureCpt(search);
	         default:
	    	     throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid SubType");
   	 	}
    }
    
    public List<MedicalCodeDTO> getRxnormCodes(String type, String search,String doctorId,String hospitalId) {
    	switch (type.toLowerCase()) {	
        case "allergy":
        	return icdCodeRepository.searchDrugAllergy(search);
        case "medication":
        	return getMedicationCode(search,doctorId,hospitalId);
        default:
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid SubType");
    	}
    }
    
    public List<MedicalCodeDTO>  getLoincCodes(String type,String sanitizedSearchString, String doctorPartyId, String hospitalPartyId) {
    	switch (type.toLowerCase()) {	
        case "lab":
        	return getLabOrderCode(sanitizedSearchString,doctorPartyId,hospitalPartyId);
        case "labresult" :
        	return getLabResultCode(sanitizedSearchString,doctorPartyId,hospitalPartyId);
        default :
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid SubType");
    	}
    }

    public List<MedicalCodeDTO> getHcpcsCodes(String type, String search) {
   	 	switch(type.toLowerCase()) {
	         case "procedure":
	             return hcpcsRepository.searchProcedureHcpcs(search);
	         default:
	    	     throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid SubType");
   	 	}
    }
    
    private List<Map<String, Object>> getSigCode(String type, String sanitizedSearchString, String partyId) {
    	switch(type.toLowerCase()) {
    		case "medication":
    			return getSigCodeForMedication(sanitizedSearchString, partyId);
    		default:
	    	     throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid SubType");
    	}
	}
    
    private List<Map<String, Object>> getVaccineCodes(String type,String sanitizedSearchString) {
    	switch(type.toLowerCase()) {
        case "vaccine":
            return getVaccineCodesList(sanitizedSearchString);
        default:
   	     throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid SubType");
	 	}
	}
    
    private String sanitize(String input) {
        if (Utils.isEmpty(input)) {
            return "";
        }
        
        String sanitized = input.replaceAll("[^a-zA-Z0-9]", "");
        if (sanitized.isEmpty()) {
            return "";
        }
        return sanitized;
    }
    
 
    public static String buildBooleanSearch(String sanitizedSearchString) {
    	if (Utils.isEmpty(sanitizedSearchString)) {
    		return "";
    	}
    	sanitizedSearchString = sanitizedSearchString.replaceAll("[^a-zA-Z0-9\\s]", "");
        return "+" + sanitizedSearchString.replaceAll(" ", "* +") + "*";
    }
  
    public List<MedicalCodeDTO> getLabOrderCode(String sanitizedSearchString, String doctorPartyId, String hospitalPartyId) {	
    	if (sanitizedSearchString == null || sanitizedSearchString.isEmpty()) {
	        return loincRepo.getRecentLabOrder(doctorPartyId);  // Use the custom repository method
	    }  
      String fullTextSearch = buildBooleanSearch(sanitizedSearchString);

        List<MedicalCodeDTO> results = new ArrayList<>();
      //  results.addAll(loincRepo.searchFreeText(fullTextSearch, doctorPartyId));   //FREE-TEXT from HEALTH_CARE_LABORATORY
		/*
		 * List<MedicalCodeDTO> sam =
		 * loincRepo.searchTestCode(sanitizedSearchString,fullTextSearch,
		 * hospitalPartyId);
		 */
        results.addAll(loincRepo.searchTestCode(sanitizedSearchString,fullTextSearch, hospitalPartyId));  //TEST-CODE from HOSPITAL_TEST_CODE
        if(sanitizedSearchString.length() > 2)
            results.addAll(loincRepo.searchLoinc(sanitizedSearchString,fullTextSearch));  // LOINC-NUM from LOINC
        
        return results;
    }
    
    public List<MedicalCodeDTO> getLabResultCode(String sanitizedSearchString, String doctorPartyId, String hospitalPartyId) {	
    	if (sanitizedSearchString == null || sanitizedSearchString.isEmpty()) {
	        return loincRepo.getRecentLabOrder(doctorPartyId);  // Use the custom repository method
	    }  
        String fullTextSearch = buildBooleanSearch(sanitizedSearchString);
        List<MedicalCodeDTO> results = new ArrayList<>();
    //    results.addAll(loincRepo.searchHealthCareResults(fullTextSearch, doctorPartyId));   //FREE-TEXT from HEALTH_CARE_LABORATORY
        results.addAll(loincRepo.searchTestCode(sanitizedSearchString,fullTextSearch, hospitalPartyId));  //TEST-CODE from HOSPITAL_TEST_CODE
        results.addAll(loincRepo.searchLoinc(sanitizedSearchString,fullTextSearch));  // LOINC-NUM from LOINC
        return results;
    }

    public List<Map<String, Object>> getVaccineCodesList(String sanitizedSearchString) {
   
    	String fullTextSearch = buildBooleanSearch(sanitizedSearchString);
    	if(Utils.isEmpty(sanitizedSearchString)) {
    		  return Collections.emptyList();
    	}
        List<MedicalCodeDTO> codes = vaccineRepository.getVaccineCodes(fullTextSearch,sanitizedSearchString);
        List<Map<String, Object>> result = new ArrayList<>();
        for (MedicalCodeDTO code : codes) {
            Map<String, Object> map = new HashMap<>();
            String sanitizedCodeId = code.getCodeId().replaceAll("\\s", ""); // Remove spaces
            map.put("codeType", code.getCodeType());
            map.put("codeId", sanitizedCodeId); 
            map.put("description", code.getDescription());
            map.put("vaccineFullName", code.getVaccineFullName());
            result.add(map);
        }
        
        return result;
    }
    
    public List<MedicalCodeDTO> getMedicationCode(String sanitizedSearchString, String doctorPartyId, String hospitalPartyId) {
        String fullTextSearch = "+" + sanitizedSearchString + "*";
        List<MedicalCodeDTO> result = new ArrayList<>();

        //result.addAll(rxnconsoRepository.searchFromHealthCareDrug(fullTextSearch, sanitizedSearchString, doctorPartyId));
        result.addAll(rxnconsoRepository.searchFromHospitalDrugCode(sanitizedSearchString,fullTextSearch, hospitalPartyId));
        
        if(sanitizedSearchString.length() > 2)
        	result.addAll(rxnconsoRepository.searchFromRxNorm(sanitizedSearchString,fullTextSearch));

        return result;
    }
    
    
    
   
    public List<Map<String, Object>> getSigCodeForMedication(String sanitizedSearchString, String doctorId) {
        String fullTextSearch = "+" + sanitizedSearchString + "*";
        
        // Fetch results directly from the repository (already mapped as Map)
        List<Map<String, Object>> result = new ArrayList<>();

        // Call the repository methods, which return lists of maps directly
        result.addAll(sigCodeRepository.getSigDirectionsFromDrug(doctorId, fullTextSearch, "%" + sanitizedSearchString + "%"));
        result.addAll(sigCodeRepository.getSigDirections("307430002", sanitizedSearchString));

        return result;
    }



}
