package com.health.external.service;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.InsuranceInformationPayloadDTO;
import com.health.external.dto.InsuranceInformationResponceDTO;
import com.health.external.dto.PatientDemographicsDTO;
import com.health.external.dto.ResponseDTO;
import com.health.external.repository.EligibilityAuditRepository;
import com.health.external.repository.InsuranceInformationRepository;
import com.health.model.entity.EligibilityAudit;
import com.health.model.entity.InsuranceInformation;
import com.health.model.entity.Patient;
import com.health.model.entity.Person;
import com.health.patient.repository.PatientProfileRepository;
import com.health.patient.repository.PatientRepository;
import com.health.settings.service.SettingsService;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InsuranceInformationService {
	
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	private final SettingsService settingsService;
	
	private final PatientProfileRepository patientProfileRepository;
	private final InsuranceInformationRepository insuranceInformationRepository;
	private final PatientRepository patientRepository;
	private final PersonRepository personRepository;
	
    private final EligibilityAuditRepository eligibilityAuditRepository;
	
	private static final String MODULE_NAME = "Insurance";
	
	
	/**
	 * Retrieves patient demographic information by patientPartyId.
	 * Throws GlobalException if patientPartyId is empty or not found.
	 * @param patientPartyId the unique identifier for the patient
	 * @return PatientDemographicsDTO containing patient demographic details
	 */
	public PatientDemographicsDTO getPatientDemographics(String patientPartyId) {
		if (Utils.isEmpty(patientPartyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient ID cannot be empty.");
        }

        List<Object[]> results = patientProfileRepository.getRawPatientDemographics(patientPartyId);

        if (Utils.isEmpty(results) || results.get(0) == null) {
            throw new GlobalException(ResponseMessage.RECORD_NOT_FOUND_MESSAGE, "The patient ID could not be found.");
        }

        Object[] row = results.get(0); 

        PatientDemographicsDTO dto = new PatientDemographicsDTO();

        dto.setFirstName(row[0] != null ? row[0].toString() : null);
        dto.setLastName(row[1] != null ? row[1].toString() : null);
        dto.setGender(row[2] != null ? row[2].toString() : null);
        dto.setBirthDate(row[3] != null ? row[3].toString() : null);
        dto.setAddress1(row[4] != null ? row[4].toString() : null);
        dto.setAddress2(row[5] != null ? row[5].toString() : null);
        dto.setCity(row[6] != null ? row[6].toString() : null);
        dto.setPostalCode(row[7] != null ? row[7].toString() : null);

        String countryGeoId = row[8] != null ? row[8].toString() : null;
        String stateGeoId = row[9] != null ? row[9].toString() : null;

        if (!Utils.isEmpty(countryGeoId)) {
            dto.setCountry(commonService.getCountryOrStateName(countryGeoId, "COUNTRY"));
        }

        if (!Utils.isEmpty(stateGeoId)) {
            dto.setState(commonService.getCountryOrStateName(stateGeoId, "STATE"));
        }
        
        return dto;
    }
	
	
	/**
	 * Retrieves insurance information by insurance number.
	 * Throws GlobalException if insurance number is empty or not found.
	 * @param insuranceNumber the insurance number to search for
	 * @return InsuranceInformationResponceDTO containing insurance details
	 */
	public List<InsuranceInformationResponceDTO> getByPatientInsuranceInfo (String patientPartyId) {
		
        if (Utils.isEmpty(patientPartyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "patientPartyId be empty or null.");
        }

        List<InsuranceInformation>  results =  insuranceInformationRepository.findByPartyId(patientPartyId);
        
        if(results.isEmpty()) {
        	 throw new GlobalException(ResponseMessage.RECORD_NOT_FOUND_MESSAGE, "Insurance record not found.");
        }
        
        
        List<InsuranceInformationResponceDTO> result1 = new ArrayList<>();
        
        for(InsuranceInformation result : results) {
        	InsuranceInformationResponceDTO dto1 = new InsuranceInformationResponceDTO();
        	 dto1.setInsuranceInformationId(result.getInsuranceInformationId());
        	 dto1.setPatientPartyId(result.getPartyId());
        	 dto1.setInsuranceType(result.getInsuranceType());
	   		 dto1.setClaimType(result.getClamType());
	   		 dto1.setPayerId(result.getPayerId());
	   		 dto1.setPayerIdName(result.getPayerIdName());
	   		 dto1.setDisplayName(result.getPayerId() + " " + result.getPayerIdName());
	   		 dto1.setInsuranceNumber(result.getInsuranceNumber());
	   		 dto1.setGroupNumber(result.getGroupNumber());
	   		 dto1.setHealthInsuranceProgram(result.getHealthInsuranceProgram());
	   		 dto1.setPatientRelationshipToInsured(result.getPatientRelationshipToInsured());
	   		 dto1.setStartDate(result.getStartDate());
	   		 dto1.setEndDate(result.getEndDate());
	   		 dto1.setCountryCode(result.getCountryCode());
	   		 dto1.setMobileNumber(result.getMobileNumber());
	   		 dto1.setFirstName(result.getFirstName());
	   		 dto1.setLastName(result.getLastName());
	   		 dto1.setGender(result.getGender());
	   		 // Format Date to String in yyyy-MM-dd format
	   		 java.util.Date birthDate = result.getBirthDate();
	   		 String formattedBirthDate = birthDate != null
	   		     ? new SimpleDateFormat("yyyy-MM-dd").format(birthDate)
	   		     : null;
	   		 dto1.setBirthDate(formattedBirthDate);
	   		 dto1.setAddressLine1(result.getAddressLine1());
	   		 dto1.setAddressLine2(result.getAddressLine2());
	   		 dto1.setCity(result.getCity());
	   		 dto1.setPostalCode(result.getPostalCode());
	   		 dto1.setStateProvinceGeoId(result.getStateProvinceGeoId());
	   		 dto1.setCountryGeoId(result.getCountryGeoId());
	   		 dto1.setDemographicsStatus(result.getDemographicsStatus());
	   		 
	   		 if(dto1.getInsuranceType().equals("primary")) {
	   			 ResponseEntity <byte[]> patientSignature = settingsService.getImage(AppConstants.PATIENT_SIGNATURE_PRIMARY, result.getPartyId());
			     ResponseEntity <byte[]> insuredSignature = settingsService.getImage(AppConstants.INSURED_SIGNATURE_PRIMARY, result.getPartyId());
			     
			     dto1.setPatientImage(patientSignature);
			     dto1.setInsuredImage(insuredSignature);
	   		 }
	   		 else if(dto1.getInsuranceType().equals("secondary")) {
	   			 ResponseEntity <byte[]> patientSignature = settingsService.getImage(AppConstants.PATIENT_SIGNATURE_SECONDARY, result.getPartyId());
			     ResponseEntity <byte[]> insuredSignature = settingsService.getImage(AppConstants.INSURED_SIGNATURE_SECONDARY, result.getPartyId());
			     
			     dto1.setPatientImage(patientSignature);
			     dto1.setInsuredImage(insuredSignature);
	   		 }
	   		 
		     result1.add(dto1);
		     
        }
		 
		 return result1;
                
    }
	
	/**
	 * Saves or updates insurance information based on the provided payload.
	 * Validates required fields and patient existence. Also saves patient and insured images.
	 * Throws GlobalException for validation errors or missing patient.
	 * @param payload InsuranceInformationPayloadDTO containing primary and secondary insurance data
	 * @return ResponseEntity with operation result and message
	 */
	@Transactional
	public ResponseEntity<Object> saveOrUpdateInsuranceByType(InsuranceInformationPayloadDTO dto) {

		InsuranceInformation insuranceInfo = null;
		String insuranceNumber = null;
	    boolean status = false;

	    // Convert payload to list for processing
	  /*  List<InsuranceInformationRequestDTO> dto1 = new ArrayList<>();
	    if (payload.getPrimary() != null) {
	        dto1.add(payload.getPrimary());
	    }
	    if (payload.getSecondary() != null) {
	        dto1.add(payload.getSecondary());
	    }
	   
	    System.out.println("payload.getPrimary()");
	    
	    System.out.println(payload.getPrimary());
	    
	    System.out.println("Start For Loop");
	    System.out.println(dto1);
	     */
	    
	   // for(InsuranceInformationRequestDTO dto: dto1) {
	    	// Validate required fields
	        
	        
	        System.out.println("Enter For Loop");
	        
	        System.out.println(dto);
	    	
	    	if(dto.getInsuranceType().equals("primary")) {
		    	if(Utils.isEmpty(dto.getClaimType())) {
		 		   throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Claim Type is required.");
		 	   }
		 	   /*
		 	   if(Utils.isEmpty(dto.getPayerId().getName())) {
		 		   throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Payer Id & Name is required.");
		 	   }*/
		 	   
		 	   if(Utils.isEmpty(dto.getHealthInsuranceProgram())) {
		 		   throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Health Insurance Program is required.");
		 	   }
		 	   
		 	   if(Utils.isEmpty(dto.getInsuranceNumber())) {
		 		   throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Insurance Number is required.");
		 	   }
		 	   
		 	   if(Utils.isEmpty(dto.getPatientRelationshipToInsured())) {
		 		   throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Relationship to Insured is required.");
		 	   }
		 	    
		 	   if (Utils.isEmpty(dto.getFirstName())) {
		 	       throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "First Name is required.");
		 	   }
		 	   if (Utils.isEmpty(dto.getLastName())) {
		 	       throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Last Name is required.");
		 	   }
		 	   if (Utils.isEmpty(dto.getGender())) {
		 	       throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Gender is required.");
		 	   }
		 	   if (Utils.isEmpty(dto.getBirthDate())) {
		 	       throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Birth Date is required.");
		 	   }
		 	   if (Utils.isEmpty(dto.getAddressLine1())) {
		 	       throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Address Line 1 is required.");
		 	   }
		 	   if (Utils.isEmpty(dto.getCity())) {
		 	       throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "City is required.");
		 	   }
		 	   if (Utils.isEmpty(dto.getPostalCode())) {
		 	       throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Postal Code is required.");
		 	   }
		 	   if (Utils.isEmpty(dto.getCountryGeoId())) {
		 	       throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Country is required.");
		 	   }
	    	}
	 	   
	 	   //party Id verification
		   Optional <Patient> optionPatient =  patientRepository.findByPartyId(dto.getPatientPartyId());
		   if(optionPatient.isEmpty()) {
			   throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "The patient Id Not Found.");
		   }
		   
		   Optional <Person> optionPerson = personRepository.findByPartyId(dto.getPatientPartyId());
		   if(optionPerson.isEmpty()) {
			   throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "The person Id Not Found.");
		   }
		   
		   if(dto.getInsuranceType().equals("primary")) {
			   Person person = optionPerson.get();
			   person.setInsurance(dto.getInsuranceNumber());
			   personRepository.save(person);
			   insuranceNumber = dto.getInsuranceNumber();
		   }
		   			   
		   if (!Utils.isEmpty(dto.getInsuranceInformationId())) {
			   Optional<InsuranceInformation> optionalInsuranceInformation =
				   insuranceInformationRepository.findById(dto.getInsuranceInformationId());

			   if (optionalInsuranceInformation.isEmpty()) {
				   throw new GlobalException(ResponseMessage.RECORD_NOT_FOUND_MESSAGE,
					   "Insurance record not found with ID: " + dto.getInsuranceInformationId());
			   }

			   insuranceInfo = optionalInsuranceInformation.get();

			   Optional<InsuranceInformation> duplicateCheck =
				   insuranceInformationRepository.findByInsuranceNumber(dto.getInsuranceNumber());
			   if (duplicateCheck.isPresent() &&
				   !duplicateCheck.get().getInsuranceInformationId().equals(dto.getInsuranceInformationId())) {
				   throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
					   "Insurance number already exists for another record.");
			   }
		   } else {
			   Optional<InsuranceInformation> optionalInsuranceInformation =
				   insuranceInformationRepository.findByInsuranceNumber(dto.getInsuranceNumber());

			   if (optionalInsuranceInformation.isPresent()) {
				   throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
					   "Insurance number already exists.");
			   }

			   insuranceInfo = new InsuranceInformation();
			   insuranceInfo.setInsuranceInformationId(commonService.getNextSequenceValue("INSURANCE_INFO_ID"));
			   status = true;
		   }
		   
		    insuranceInfo.setPartyIdFrom(CurrentUserUtils.getGrandParentId());
		    insuranceInfo.setPartyId(dto.getPatientPartyId());
		    insuranceInfo.setClamType(dto.getClaimType());
		    insuranceInfo.setInsuranceType(dto.getInsuranceType());
	        insuranceInfo.setPayerId(dto.getPayerId());
		    insuranceInfo.setPayerIdName(dto.getPayerIdName());
		    insuranceInfo.setHealthInsuranceProgram(dto.getHealthInsuranceProgram());
		    insuranceInfo.setInsuranceNumber(dto.getInsuranceNumber());
		    insuranceInfo.setGroupNumber(dto.getGroupNumber());
		    insuranceInfo.setPatientRelationshipToInsured(dto.getPatientRelationshipToInsured());
		    insuranceInfo.setStartDate(dto.getStartDate());
		    insuranceInfo.setEndDate(dto.getEndDate());
		    insuranceInfo.setCountryCode(dto.getCountryCode());
		    insuranceInfo.setMobileNumber(dto.getMobileNumber());
		    insuranceInfo.setFirstName(dto.getFirstName());
		    insuranceInfo.setLastName(dto.getLastName());
		    insuranceInfo.setGender(dto.getGender());
		    insuranceInfo.setBirthDate(Utils.convertDateToSQLDateFormat(dto.getBirthDate(), CurrentUserUtils.getDateFormat(), Date.class));
		    insuranceInfo.setAddressLine1(dto.getAddressLine1());
		    insuranceInfo.setAddressLine2(dto.getAddressLine2());
		    insuranceInfo.setCity(dto.getCity());
		    insuranceInfo.setPostalCode(dto.getPostalCode());
		    insuranceInfo.setStateProvinceGeoId(dto.getStateProvinceGeoId());
		    insuranceInfo.setCountryGeoId(dto.getCountryGeoId());
		    insuranceInfo.setDemographicsStatus(dto.getDemographicsStatus());
		    insuranceInformationRepository.save(insuranceInfo);
		    
		    String description = "Insurance No : "+dto.getInsuranceNumber()+" - "+MODULE_NAME;

		   
	   // }
	    
	    if(status) {
	    	description += " created.";
        	//auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
    	   return ResponseDTO.gsonResponse(ResponseDTO.created(null, ResponseMessage.SAVE_SUCCESS)); 
        }
        else {
        	description += " edited.";
        	//auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
    	   return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS)); 
        }
	 
	   
	}
	
	@Transactional
	public void savePatientSignature(MultipartFile patientImage,String imageType ,String patientPartyId) {
		if (Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is required.");
		}
		
		if (Utils.isEmpty(patientImage)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Image is required.");
		}
		
		if(Utils.isEmpty(imageType)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Image Type is required.");
		}
		System.out.println(imageType);
//		if(!imageType.equals(AppConstants.PATIENT_SIGNATURE_PRIMARY) && !imageType.equals(AppConstants.PATIENT_SIGNATURE_SECONDARY)) {
//			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid Image Type.");
//		}
		
		settingsService.saveImage(patientImage,imageType, patientPartyId);
	}
	
	@Transactional
	public void saveInsuredSignature(MultipartFile insuredImage,String imageType ,String patientPartyId) {
		if (Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is required.");
		}
		
		if (Utils.isEmpty(insuredImage)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Insured Image is required.");
		}
		
		if(Utils.isEmpty(imageType)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Image Type is required.");
		}
		System.out.println(imageType);
//		if(!imageType.equals(AppConstants.INSURED_SIGNATURE_PRIMARY) && !imageType.equals(AppConstants.INSURED_SIGNATURE_SECONDARY)) {
//			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid Image Type.");
//		}
		
		settingsService.saveImage(insuredImage, imageType, patientPartyId);
	}

	/**
	 * Deletes insurance information by insuranceInformationId.
	 * Also deletes associated patient and insured images.
	 * Throws GlobalException if id is empty or record not found.
	 * @param insuranceInformationId the id of the insurance information to delete
	 * @return ResponseEntity with operation result and message
	 */
	 @Transactional
	 public ResponseEntity<Object> deleteInsuranceInformation(String insuranceInformationId) {
		 
	        if (Utils.isEmpty(insuranceInformationId)) {
	            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "InsuranceInformation ID is required.");
	        }

	       Optional<InsuranceInformation> optionalInsuranceInformation  = insuranceInformationRepository.findById(insuranceInformationId);

	 	   if(optionalInsuranceInformation.isEmpty()) {
	 		    throw new GlobalException(ResponseMessage.RECORD_NOT_FOUND_MESSAGE, "Insurance record not found.");
	        }

	 	   if(optionalInsuranceInformation.get().getInsuranceType().equals("P")) {
	 		    settingsService.deleteImage(AppConstants.PATIENT_SIGNATURE_PRIMARY,optionalInsuranceInformation.get().getPartyId());
		        settingsService.deleteImage(AppConstants.INSURED_SIGNATURE_PRIMARY,optionalInsuranceInformation.get().getPartyId());
	 	   }
	 	   else if(optionalInsuranceInformation.get().getInsuranceType().equals("S")) {
	 		    settingsService.deleteImage(AppConstants.PATIENT_SIGNATURE_SECONDARY,optionalInsuranceInformation.get().getPartyId());
		        settingsService.deleteImage(AppConstants.INSURED_SIGNATURE_SECONDARY,optionalInsuranceInformation.get().getPartyId());
	 	   }
	       
	       Optional <Person> optionPerson = personRepository.findByPartyId(optionalInsuranceInformation.get().getPartyId());
     	   if(optionPerson.isEmpty()) {
     		   throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "The person Id Not Found.");
     	   }
     	   
     	   Person person = optionPerson.get();
     	   person.setInsurance(null);
     	   personRepository.save(person);
     	   
     	  String description = "Insurance No : "+optionalInsuranceInformation.get().getInsuranceNumber()+" - "+MODULE_NAME+" deleted.";
      	  auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
        	
      	  insuranceInformationRepository.deleteById(insuranceInformationId);
	      return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	 }
	 
	 
	 public ResponseEntity<Object> deleteByPartyId(String patientPartyId) {
		 
		 if (Utils.isEmpty(patientPartyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is required.");
        }
		 
		 List<InsuranceInformation> insuranceList = insuranceInformationRepository.findByPartyId(patientPartyId);
		 if(insuranceList.isEmpty()) {
			 throw new GlobalException(ResponseMessage.RECORD_NOT_FOUND_MESSAGE, "Insurance record not found.");
		 }
		 
		 for(InsuranceInformation insuranceInfo : insuranceList) {
			 if(insuranceInfo.getInsuranceType().equals("primary")) {
				 settingsService.deleteImage(AppConstants.PATIENT_SIGNATURE_PRIMARY,insuranceInfo.getPartyId());
		         settingsService.deleteImage(AppConstants.INSURED_SIGNATURE_PRIMARY,insuranceInfo.getPartyId());
			 }
			 else if(insuranceInfo.getInsuranceType().equals("secondary")) {
				 settingsService.deleteImage(AppConstants.PATIENT_SIGNATURE_SECONDARY,insuranceInfo.getPartyId());
			     settingsService.deleteImage(AppConstants.INSURED_SIGNATURE_SECONDARY,insuranceInfo.getPartyId());
			 }
		 }
		 insuranceInformationRepository.deleteAll(insuranceList);
		 
		 return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	 }
	 
	 public List<EligibilityAudit> getLatestEligibilityStatus(String patientPartyId) {

        List<EligibilityAudit> audits =
                eligibilityAuditRepository.findByPatientPartyIdOrderByLastUpdatedStampDesc(patientPartyId);

        if (audits == null || audits.isEmpty()) {
            return List.of();
        }
        
        return List.of(audits.get(0));
    }

}