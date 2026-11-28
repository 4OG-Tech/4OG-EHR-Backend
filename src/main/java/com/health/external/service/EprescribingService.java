package com.health.external.service;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.EPrescribingUserCredentialsDTO;
import com.health.external.dto.EprescribingHospitalDetailsRequestDTO;
import com.health.external.dto.EprescribingHospitalDetailsResponseDTO;
import com.health.external.dto.EprescribingUserDetailsRequestDTO;
import com.health.external.dto.EprescribingUserDetailsResponseDTO;
import com.health.external.dto.EprescribingUserResponseDTO;
import com.health.external.dto.EprescribingUserUpdateRequestDTO;
import com.health.external.dto.SendEprescriptionRequestDTO;
import com.health.external.repository.EprescribingFormRepository;
import com.health.external.repository.EprescribingRepository;
import com.health.external.repository.HospitalUserDetailsRepository;
import com.health.external.repository.ChcEPrescribingUserRepository;
import com.health.model.entity.Eprescribing;
import com.health.model.entity.EprescribingForm;
import com.health.model.entity.Person;
import com.health.users.repository.PartyGroupRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

import org.json.JSONObject;

import org.springframework.util.StringUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class EprescribingService {
	private final HospitalUserDetailsRepository hospitalUserDetailsRepository;
	private final CommonService commonService;
	private final EprescribingRepository eprescribingRepository;
	private final EprescribingFormRepository eprescribingFormRepository;

    private final ChcEPrescribingUserRepository chcEPrescribingUserRepository;
    private final PartyGroupRepository partyGroupRepository;
    private final PartyRelationshipRepository partyRelationshipRepository;
    
    private static final Logger logger = LoggerFactory.getLogger(EprescribingService.class);

    private final PersonRepository personRepository;
    
    @Value("${chc.api.url}")
    private String getUrl;
    
    @Autowired
    private RestTemplate restTemplate;


    public static final String NEW_USER = "NEW_USER";
    public static final String FORM_STATUS = "Not_Submitted";

	public List<EprescribingHospitalDetailsResponseDTO> getHospitalDetails() {
		String partyId = CurrentUserUtils.getPartyId();
		return hospitalUserDetailsRepository.findUserDetailsByPartyId(partyId);
	}
	
	public Map<String, Object> storeHospitalDetails(EprescribingHospitalDetailsRequestDTO dto) {

	    String partyId = CurrentUserUtils.getPartyId();
	    Optional<Eprescribing> optionalEntity = eprescribingRepository.findByPartyId(partyId);
	    Eprescribing entity;

	    if (optionalEntity.isPresent()) {
	        entity = optionalEntity.get();
	    } else {
	        entity = new Eprescribing();
	        String eprescribingId = commonService.getNextSequenceValue("E_PRESCRIBING");
	        entity.setEprescribingId(eprescribingId);
	        entity.setPartyIdFrom(partyId);
	        entity.setPartyId(partyId);
	        entity.setVendor("CHC");
	        entity.setPartyUser(NEW_USER);
	        entity.setEPrescribingStatus(FORM_STATUS);
	        entity.setEpcsStatus("N");
	        entity.setPartyRole("HOSPITAL-OWNER");
	        entity.setIsPrescribingEnabled("Y");
	    }

	    entity.setUserLoginId(dto.getUserLoginId());
	    entity.setFaxNumber(dto.getFaxNumber());
	    entity.setGroupName(dto.getGroupName());
	    entity.setTaxId(dto.getTaxId());

	    eprescribingRepository.save(entity);

	    Map<String, Object> response = new HashMap<>();
	    response.put("message", "Hospital form submitted saved successfully");
	    response.put("status", true);
	    return response;
	}

	

	public List<EprescribingUserDetailsResponseDTO> getUserDetails(String searchString) {
		
		String partyId = CurrentUserUtils.getPartyId();
		return hospitalUserDetailsRepository.getUserDetailsByPartyId(partyId, searchString);
	}
	
	public Map<String, Object> storeUserDetails(EprescribingUserDetailsRequestDTO dto) throws ParseException {
		
		String partyIdFrom = CurrentUserUtils.getPartyId();
		Optional<Eprescribing> existingEprescribing = eprescribingRepository.findByPartyId(dto.getPartyId());
		Eprescribing eprescribing;
		 
		if (existingEprescribing.isPresent()) {
		    eprescribing = existingEprescribing.get();
	    }else {	       
	        eprescribing = new Eprescribing();
            String eprescribingId = commonService.getNextSequenceValue("E_PRESCRIBING");
            eprescribing.setEprescribingId(eprescribingId); 
            eprescribing.setPartyIdFrom(partyIdFrom);
            eprescribing.setPartyId(dto.getPartyId()); 
            eprescribing.setVendor("CHC");
            eprescribing.setPartyUser(NEW_USER);
            eprescribing.setEPrescribingStatus(FORM_STATUS);
            eprescribing.setIsPrescribingEnabled("Y");
            eprescribing.setPartyRole(partyRelationshipRepository.getRoleTypesByPartyIdTo(dto.getPartyId()));
            eprescribing.setGroupName(partyGroupRepository.findGroupNameByPartyId(partyIdFrom));
	    }
		
		eprescribing.setUserLoginId(dto.getUserLoginId());
        eprescribing.setEpcsStatus(dto.getEpcs());
		eprescribingRepository.save(eprescribing);
		 
		String partyId = dto.getPartyId();
		Optional<EprescribingForm> optionalForm = eprescribingFormRepository.findByPartyId(partyId);
		EprescribingForm ePrescribingForm;

		if (optionalForm.isPresent()) {
		    ePrescribingForm = optionalForm.get();
		} else {
		    ePrescribingForm = new EprescribingForm();
		    String eprescribingFormId = commonService.getNextSequenceValue("E_PRESCRIBING_FORM");
		    ePrescribingForm.setEPrescribingFormId(eprescribingFormId);
		    ePrescribingForm.setEPrescribingStatus(FORM_STATUS);
		    ePrescribingForm.setPartyIdFrom(partyIdFrom);
		    ePrescribingForm.setPartyUser(NEW_USER);
		    ePrescribingForm.setVendor("CHC");
		    ePrescribingForm.setPartyId(partyId);
		    ePrescribingForm.setEPrescribing("Y");
		    ePrescribingForm.setClientName(partyGroupRepository.findGroupNameByPartyId(partyIdFrom));
		}

		ePrescribingForm.setUserLoginId(dto.getUserLoginId());
		ePrescribingForm.setFirstName(dto.getFirstName());
		ePrescribingForm.setLastName(dto.getLastName());
		ePrescribingForm.setLicenseNo(dto.getSsn());
		ePrescribingForm.setDea(dto.getDea());
		ePrescribingForm.setNpi(dto.getNpi());
		ePrescribingForm.setMobileNumber(dto.getMobileNumber());
		ePrescribingForm.setEpcsStatus(dto.getEpcs());

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		LocalDate localDate = LocalDate.parse(dto.getBirthDate(), formatter);
		ePrescribingForm.setBirthDate(localDate);

		eprescribingFormRepository.save(ePrescribingForm);
		
		Map<String, Object> response = new HashMap<>();
		response.put("message", "User details saved successfully");
		response.put("status", true);
		return response;
	}
	
	public List<EprescribingUserResponseDTO> getEprescribingUsers() {
		String partyIdFrom = CurrentUserUtils.getPartyId();
		
		List<EprescribingUserResponseDTO> dtos = eprescribingFormRepository.getEprescribingUsers(partyIdFrom);

		for (EprescribingUserResponseDTO dto : dtos) {
		    String partyRole = eprescribingRepository.findPartyRoleByEprescribingId(dto.getPartyId());
		    dto.setPartyRole(partyRole);
		}
		
        return dtos;
    }
	
	 public Map<String, Object> deleteUserById(String ePrescribingFormId) {
		 eprescribingFormRepository.deleteById(ePrescribingFormId);

	        Map<String, Object> response = new HashMap<>();
	        response.put("message", "User deleted successfully");
	        response.put("status", true);
	        return response;
	 }
	 
	    public Map<String, Object> eprescribingFormSubmit() {
	    	String partyIdFrom = CurrentUserUtils.getPartyId();
	    	int status = eprescribingFormRepository.updateFormStatusByPartyIdFrom(partyIdFrom);

	        Map<String, Object> response = new HashMap<>();
	        if (status > 0) {
	            response.put("message", "Form submitted successfully");
	            response.put("status", true);
	        } else {
	            response.put("message", "No form found to submit or already submitted");
	            response.put("status", false);
	        }
	        return response;
	    }
	    
	    public Map<String, Object> updateUserForm(EprescribingUserUpdateRequestDTO dto) {
	        
	        
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	        LocalDate localDate = LocalDate.parse(dto.getBirthDate().toString(), formatter);
	        
	        
	        int updatedRows = eprescribingFormRepository.updateUserForm(localDate,dto.getSsn(), dto.getDea(), dto.getNpi(), dto.getEpcs(), dto.getPartyId());

	        Map<String, Object> response = new HashMap<>();
	        if (updatedRows > 0) {
	            response.put("message", "User form updated successfully");
	            response.put("status", true);
	        } else {
	            response.put("message", "No user found with the given Party ID");
	            response.put("status", false);
	        }
	        return response;
	    }
	    
	    public void updateIdMeProcess(String type, String partyId) {
	       
	        String idMeValue = "";
	        String progressStage = "";

	        if("initiate".equalsIgnoreCase(type)) {
	            idMeValue = "PENDING";
	            progressStage = "3";
	        }else {
	            idMeValue = "COMPLETE";
                progressStage = "4";
            }
	        
	        // For now both initiate and complete update the same values
	        if ("initiate".equalsIgnoreCase(type) || "complete".equalsIgnoreCase(type)) {
	            int updatedRows = eprescribingFormRepository.updateIdMeAndProgressStage(idMeValue, progressStage, partyId);
	            if (updatedRows == 0) {
	                throw new GlobalException(ResponseMessage.RECORD_NOT_FOUND_MESSAGE);
	            }
	        } else {
	            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
	        }
	    }
	    
	    public EPrescribingUserCredentialsDTO getEPrescribingUserDetails(String partyId) {
	        return chcEPrescribingUserRepository.findByPartyId(partyId);
	    }
	    
	    public Map<String, Object> searchPatientById(SendEprescriptionRequestDTO dto) {
            
	        String partyId = CurrentUserUtils.getPartyId();
	        
	        // Check Form Submission
	        eprescribingFormRepository.findByPartyId(partyId)
	                .orElseThrow(() -> new GlobalException(ResponseMessage.EPRESCRIBING_FORM_NOT_FOUND));

	        
	        // Check User Credentials
            EPrescribingUserCredentialsDTO credOpt = chcEPrescribingUserRepository.findByPartyId(partyId);
	        if (credOpt == null) {
	            throw new GlobalException(ResponseMessage.EPRESCRIBING_ACTIVATION_NOT_FOUND);
	        }
	        
	        Map<String, Object> objectNode = new HashMap<>();
            objectNode.put("@name", "person");
            objectNode.put("@op", "search_hsi");
            objectNode.put("person", ""); 
            objectNode.put("hsi_value", dto.getPatientPartyId());
            objectNode.put("organization", credOpt.getObjectId());

            Map<String, Object> requestNode = new HashMap<>();
            requestNode.put("OBJECT", objectNode);
            requestNode.put("@format", "json");
            requestNode.put("@userid", credOpt.getUserName());
            requestNode.put("@password", credOpt.getPw());
            requestNode.put("@sessionid", "");
            requestNode.put("@facility", credOpt.getObjectId());
            
            Map<String, Object> finalPayload = new HashMap<>();
            finalPayload.put("REQUEST", requestNode);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(finalPayload, headers);

            try {
                ResponseEntity<String> response = restTemplate.postForEntity(getUrl, entity, String.class);
                
                JSONObject responseJson = new JSONObject(response.getBody());
                String resultString = responseJson.optString("RESULT");

                if (!StringUtils.hasText(resultString)) {
                    throw new GlobalException("Empty RESULT from searchPatientById");
                }

                Map<String, Object> map = new HashMap<String, Object>();
                ObjectMapper mapper = new ObjectMapper();
                map = mapper.readValue(resultString, new TypeReference<Map<String, Object>>() {});
                
                String hsiLabel = personRepository.findChcLabel(dto.getPatientPartyId());
                hsiLabel = hsiLabel != null ? hsiLabel : "";
                
                if(!Utils.isEmpty(map.get("OBJECT"))){ // Patient account already in CHC, Add and update should be the same API call.
                    AddNewPatient(credOpt, hsiLabel, dto);
                }else { // Create a new patient
                    createhsiLabel(credOpt, dto);
                }

            } catch (Exception ex) {
                throw new RuntimeException("CHC API call failed: " + ex.getMessage(), ex);
            }
            
            return finalPayload;
	        
	    }
	    
        public Map<String, Object> createhsiLabel(EPrescribingUserCredentialsDTO credOpt, SendEprescriptionRequestDTO dto) {

            Map<String, Object> objectNode = new HashMap<>();
            objectNode.put("@name", "hsilabel");
            objectNode.put("@op", "search");
            objectNode.put("organization", credOpt.getObjectId());
            objectNode.put("description", "");
            objectNode.put("is_hsi_for", "Patient");
            objectNode.put("registration", "y");
            objectNode.put("label_name", "PAN");

            Map<String, Object> requestNode = new HashMap<>();
            requestNode.put("OBJECT", objectNode);
            requestNode.put("@format", "json");
            requestNode.put("@userid", credOpt.getUserName());
            requestNode.put("@password", credOpt.getPw());
            requestNode.put("@facility", credOpt.getObjectId());

            Map<String, Object> finalPayload = new HashMap<>();
            finalPayload.put("REQUEST", requestNode);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(finalPayload, headers);

            try {
                ResponseEntity<String> response = restTemplate.postForEntity(getUrl, entity, String.class);
                                
                JSONObject responseJson = new JSONObject(response.getBody());
                String resultString = responseJson.optString("RESULT");

                if (!StringUtils.hasText(resultString)) {
                    throw new GlobalException("Empty RESULT from createhsiLabel");
                }

                Map<String, Object> map = new HashMap<String, Object>();
                ObjectMapper mapper = new ObjectMapper();
                map = mapper.readValue(resultString, new TypeReference<Map<String, Object>>() {
                });

                Map resultLabel = (Map) map.get("OBJECT");

                String hsiLabelPerson = resultLabel.get("hsilabel").toString();

                AddNewPatient(credOpt, hsiLabelPerson, dto);

            } catch (Exception ex) {
                throw new RuntimeException("CHC API call failed: " + ex.getMessage(), ex);
            }

            return finalPayload;

        }
        
        public Map<String, Object> AddNewPatient(EPrescribingUserCredentialsDTO credOpt, String hsiLabelPerson, SendEprescriptionRequestDTO dto) {

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

            String formattedBirthDate = dto.getBirthDate() != null
                ? dto.getBirthDate().format(formatter)
                : "";
            
            Map<String, Object> objectNode = new HashMap<>();
            objectNode.put("@name", "person");
            objectNode.put("@op", "put_partial");   
            objectNode.put("hsi_value", dto.getPatientPartyId());   // patient party ID
            objectNode.put("hsilabel", "");
            if(hsiLabelPerson != null) { // If the patient account is new override the hsiperson label.
                objectNode.put("hsilabel", hsiLabelPerson);
            }

            objectNode.put("last_name", dto.getLastName());
            objectNode.put("first_name", dto.getFirstName());
            objectNode.put("birth_date", formattedBirthDate);
            objectNode.put("sex", dto.getGender());
            
            objectNode.put("address_1", dto.getAddress1());
            objectNode.put("city", dto.getCity());
            objectNode.put("state", dto.getState());
            objectNode.put("zip", dto.getPostalCode());

            Map<String, Object> requestNode = new HashMap<>();
            requestNode.put("OBJECT", objectNode);
            requestNode.put("@format", "json");
            requestNode.put("@userid", credOpt.getUserName());
            requestNode.put("@password", credOpt.getPw());
            requestNode.put("@facility", credOpt.getObjectId());

            Map<String, Object> finalPayload = new HashMap<>();
            finalPayload.put("REQUEST", requestNode);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(finalPayload, headers);

            try {
                ResponseEntity<String> response = restTemplate.postForEntity(getUrl, entity, String.class);

                JSONObject responseJson = new JSONObject(response.getBody());
                String resultString = responseJson.optString("RESULT");

                if (!StringUtils.hasText(resultString)) {
                    throw new GlobalException("Empty RESULT from AddNewPatient");
                }

                Map<String, Object> map = new HashMap<String, Object>();
                ObjectMapper mapper = new ObjectMapper();
                map = mapper.readValue(resultString, new TypeReference<Map<String, Object>>() {
                });

                Map resultLabel = (Map) map.get("OBJECT");

                Optional<Person> optionalPerson = personRepository.findByPartyId(dto.getPatientPartyId());
                if (optionalPerson.isPresent()) {
                    Person person = optionalPerson.get();
                    person.setChcLabel(hsiLabelPerson); 
                    person.setChcPersonId(resultLabel.get("person").toString());
                    personRepository.save(person);
                } else {
                    logger.warn("Person not found with partyId: {}", dto.getPatientPartyId());
                }


            } catch (Exception ex) {
                throw new RuntimeException("CHC API call failed: " + ex.getMessage(), ex);
            }

            return finalPayload;

        }
	    
	    public String searchRXHistory(String patientPartyId) {
	       
	        String partyId = CurrentUserUtils.getPartyId();
	        
	        // Check Form Submission
            eprescribingFormRepository.findByPartyId(partyId)
                    .orElseThrow(() -> new GlobalException(ResponseMessage.EPRESCRIBING_FORM_NOT_FOUND));
            
            // Check User Credentials
	        EPrescribingUserCredentialsDTO credOpt = chcEPrescribingUserRepository.findByPartyId(partyId);
	        if (credOpt == null) {
                throw new GlobalException(ResponseMessage.EPRESCRIBING_ACTIVATION_NOT_FOUND);
            }
	            
	        String personId = "";
	        Optional<Person> optionalPerson = personRepository.findByPartyId(patientPartyId);
            if (optionalPerson.isPresent()) {
                Person person = optionalPerson.get();
                personId = person.getChcPersonId();
            }
            
	        Map<String, Object> objectNode = new HashMap<>();
	        objectNode.put("@name", "rx");
	        objectNode.put("@op", "search_patient_history_api");
	        objectNode.put("person", personId);
	        objectNode.put("organization", credOpt.getObjectId());

	        Map<String, Object> requestNode = new HashMap<>();
	        requestNode.put("OBJECT", objectNode);
	        requestNode.put("@format", "json");
	        requestNode.put("@userid", credOpt.getUserName());
	        requestNode.put("@password", credOpt.getPw());
	        requestNode.put("@sessionid", "");
	        requestNode.put("@facility", credOpt.getObjectId());

	        Map<String, Object> finalPayload = new HashMap<>();
	        finalPayload.put("REQUEST", requestNode);

	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_JSON);

	        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(finalPayload, headers);

	        try {
	            ResponseEntity<String> response = restTemplate.postForEntity(getUrl, entity, String.class);	            
	            return response.getBody();
	        } catch (Exception ex) {
	            throw new RuntimeException("searchRXHistory API call failed: " + ex.getMessage(), ex);
	        }
	    }
	 
}