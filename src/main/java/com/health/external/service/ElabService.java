package com.health.external.service;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.repository.PersonRepository;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.repository.LabOrderFormRepository;
import com.health.model.entity.Person;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ElabService {

    private final RestTemplate restTemplate;
    private final PersonRepository personRepository;
    private final LabOrderFormRepository labOrderFormRepository;

    @Value("${lifePoint.auth.url}")
    private String authUrl;

    @Value("${lifePoint.patient.submit.url}")
    private String submitUrl;
    
    @Value("${spring.profiles.active}")
    private String activeProfile;
    
    @Value("${lifePoint.test.key}")
    private String testKey;

    @Value("${lifePoint.prod.key}")
    private String prodKey;
    
    @Value("${lifePoint.clinetNumber}")
    private String clientNumber;
    
    @Value("${lifePoint.env}")
    private String lifePointEnv;
    
    private boolean IS_PROD; 
    private String lifePointKey;
    
    @PostConstruct
    public void initUrls() {
        if ("local".equalsIgnoreCase(activeProfile)) {
            IS_PROD = false;
        } else if ("staging".equalsIgnoreCase(activeProfile)) {
            IS_PROD = false;
        } else {
            IS_PROD = true;
        }
        lifePointKey = IS_PROD ? prodKey : testKey;
    }


    public String authenticate(String partyId) {
    	String labName = labOrderFormRepository.findLabNameByPartyIdTo(CurrentUserUtils.getPartyId());
    	checkIsElabUser();
        Map<String, Object> authRequest = new HashMap<>();
        authRequest.put("labId", Utils.isEmpty(labName) ? " " : labName); //XYZLABS
        authRequest.put("clientNumber", clientNumber);
        authRequest.put("env", lifePointEnv);
        authRequest.put("key", lifePointKey);
        authRequest.put("userId", partyId);

        HttpEntity<Map<String, Object>> authEntity = new HttpEntity<>(authRequest, jsonHeaders());
        ResponseEntity<String> response = restTemplate.postForEntity(authUrl, authEntity, String.class);

        if (response.getStatusCode().is2xxSuccessful()) {
            try {
                JsonNode json = new ObjectMapper().readTree(response.getBody());
                return json.get("Token").asText();
            } catch (JsonProcessingException e) {
                throw new GlobalException(ResponseMessage.LIFEPOINT_AUTH);
            }
        }
        throw new GlobalException(ResponseMessage.LIFEPOINT_AUTH);
    }
    public Map<String, Object> createLifePointPatient(String partyId) {
    	
        Person person = personRepository.findById(partyId).orElseThrow(() -> new GlobalException(ResponseMessage.USER_NOT_FOUND));   	
    	Map<String, Object> result = personRepository.getPatientDetailForLifePoint(partyId);
		
    	String firstName = !Utils.isEmpty(result.get("FIRST_NAME")) ? result.get("FIRST_NAME").toString() : "";
    	String middleName = !Utils.isEmpty(result.get("MIDDLE_NAME")) ? result.get("MIDDLE_NAME").toString() : "";
    	String lastName = !Utils.isEmpty(result.get("LAST_NAME")) ? result.get("LAST_NAME").toString() : "";
    	String gender = !Utils.isEmpty(result.get("GENDER")) ? result.get("GENDER").toString() : "";
    	String address = !Utils.isEmpty(result.get("ADDRESS1")) ? result.get("ADDRESS1").toString() : "";
    	String city = !Utils.isEmpty(result.get("CITY")) ? result.get("CITY").toString() : "";
    	String postalCode = !Utils.isEmpty(result.get("POSTAL_CODE")) ? result.get("POSTAL_CODE").toString() : "";
    	String lifePointId = !Utils.isEmpty(result.get("LIFE_POINT_ID")) ? result.get("LIFE_POINT_ID").toString() : "";
    	String state = !Utils.isEmpty(result.get("GEO_NAME")) ? result.get("GEO_NAME").toString() : "";


    	String birthDate = "";
    	if (!Utils.isEmpty(result.get("BIRTH_DATE"))) {
    	    birthDate = new SimpleDateFormat("yyyy-MM-dd").format(result.get("BIRTH_DATE"));
    	}
		
		String token = authenticate(partyId);

        // Only create patient if lifepointId is missing
        if (Utils.isEmpty(lifePointId)) {

            Map<String, Object> patientData = new HashMap<>();
            patientData.put("FirstName", firstName);
            patientData.put("LastName", lastName);
            patientData.put("MiddleName", middleName);
            patientData.put("Sex",gender);
            patientData.put("Address",address);
            patientData.put("City",city);
            patientData.put("State", state);
            patientData.put("Zip", postalCode);
            patientData.put("HomePhone", "");
            patientData.put("SSN", "");
            patientData.put("LifepointID", "");
            patientData.put("ExternalID", partyId);
            patientData.put("LocationID", "KAAS");
            patientData.put("DOB",birthDate);
            
            Map<String, Object> submitRequest = new HashMap<>();
            submitRequest.put("PatientData", patientData);
            submitRequest.put("Token", token);
            HttpEntity<Map<String, Object>> submitEntity = new HttpEntity<>(submitRequest, jsonHeaders());
            ResponseEntity<String> submitResponse = restTemplate.postForEntity(submitUrl, submitEntity, String.class);
            if (submitResponse.getStatusCode().is2xxSuccessful()) {
                lifePointId = extractAndSaveLifePointId(submitResponse.getBody(), person);
            } else {
                throw new GlobalException(ResponseMessage.LIFEPOINT_REGISTRATION_FAILED);
            }
        }
        return buildLifePointResponse(lifePointId, partyId, token);
    }
    
    public Map<String, Object> getLifePointPatientInfo(String partyId) {
    	checkIsElabUser();
        Person person = personRepository.findById(partyId).orElseThrow(() -> new GlobalException(ResponseMessage.USER_NOT_FOUND));
        String lifePointId = person.getLifePointId();
        if (Utils.isEmpty(lifePointId)) {
            throw new GlobalException(ResponseMessage.LIFEPOINT_PATIENT_NOT_FOUND);
        }
        String token = authenticate(partyId);
        return buildLifePointResponse(lifePointId, partyId, token);
    }

    // HelperMethod
    private String extractAndSaveLifePointId(String responseBody, Person person) {
        try {
            JsonNode json = new ObjectMapper().readTree(responseBody);
            String generatedId = json.get("LifepointInternalID").asText();
            person.setLifePointId(generatedId);
            personRepository.save(person);
            return generatedId;
        } catch (Exception e) {
            throw new GlobalException(ResponseMessage.LIFEPOINT_REGISTRATION_FAILED);
        }
    }
    
    private Map<String, Object> buildLifePointResponse(String lifePointId, String partyId, String token) {
        Map<String, Object> response = new HashMap<>();
        response.put("lifePointId", lifePointId);
        response.put("partyId", partyId);
        response.put("token", token);
        return response;
    }  
    
    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
    
    private void checkIsElabUser() {
		if (!labOrderFormRepository.existsByPartyIdTo(CurrentUserUtils.getPartyId())) {
		    if (AppConstants.OWNER_ROLE.equalsIgnoreCase(CurrentUserUtils.getRole())) {
		        throw new GlobalException(ResponseMessage.OWNER_LAB_FORM_NOT_FOUND);
		    } else {
		        throw new GlobalException(ResponseMessage.USER_LAB_FORM_NOT_FOUND);
		    }
		}else if (!labOrderFormRepository.existsActivatedLabOrderForm(CurrentUserUtils.getPartyId())){
			if(AppConstants.OWNER_ROLES.contains(CurrentUserUtils.getRole())) {
				throw new  GlobalException(ResponseMessage.ELAB_OWNER_ACCESS_NOT_ACTIVATED);
			}else {
				throw new  GlobalException(ResponseMessage.ELAB_USER_ACCESS_NOT_ACTIVATED);
			}
			
		}
    }

}
