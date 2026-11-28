package com.health.external.controller;

import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
import com.health.external.service.EprescribingService;
import com.health.util.CurrentUserUtils;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/external/eprescribing")
@RequiredArgsConstructor
public class EprescribingController {
	
	private final EprescribingService eprescribingService;

	@GetMapping("/hospital-details")
    public ResponseEntity<List<EprescribingHospitalDetailsResponseDTO>> getHospitalDetails() {
        List<EprescribingHospitalDetailsResponseDTO> details = eprescribingService.getHospitalDetails();
        return ResponseEntity.ok(details);
    }
	
	@PostMapping("/hospital-form")
	ResponseEntity<Map<String, Object>> storeHospitalDetails(@RequestBody EprescribingHospitalDetailsRequestDTO dto) {
		 Map<String, Object> response = eprescribingService.storeHospitalDetails(dto);
		 return ResponseEntity.ok(response);
	}

	@GetMapping("/user-details")
	public ResponseEntity<List<EprescribingUserDetailsResponseDTO>> getUserDetails(
	        @RequestParam(value = "search", required = false) String searchString) {

	    List<EprescribingUserDetailsResponseDTO> details = eprescribingService.getUserDetails(searchString);
	    return ResponseEntity.ok(details);
	}

	@PostMapping("/user-form")
	ResponseEntity<Map<String, Object>> storeUserDetails(@RequestBody EprescribingUserDetailsRequestDTO dto) throws ParseException {
		 Map<String, Object> response = eprescribingService.storeUserDetails(dto);
		 return ResponseEntity.ok(response);
	}
	
	@GetMapping("/users")
    public List<EprescribingUserResponseDTO> getEprescribingUsers() {
        return eprescribingService.getEprescribingUsers();
    }
	
	@DeleteMapping("/users/{ePrescribingFormId}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable(name = "ePrescribingFormId") String ePrescribingFormId) {
        Map<String, Object> response = eprescribingService.deleteUserById(ePrescribingFormId);
        return ResponseEntity.ok(response);
    }
	
	@PutMapping("/users/form-submit")
    public ResponseEntity<Map<String, Object>> submitForm() {
        Map<String, Object> response = eprescribingService.eprescribingFormSubmit();
        return ResponseEntity.ok(response);
    }
	
	@PutMapping("/user-form")
    public ResponseEntity<Map<String, Object>> updateUserForm(@RequestBody EprescribingUserUpdateRequestDTO dto) {
        Map<String, Object> response = eprescribingService.updateUserForm(dto);
        return ResponseEntity.ok(response);
    }
	
	@PutMapping("/users/verify")
    public ResponseEntity<Map<String, Object>> updateIdMeProcess(
            @RequestParam(value = "partyId", required = true) String partyId,
            @RequestParam(value = "type", required = true) String type) {
        
	    if (partyId == null || partyId.isEmpty()) {
	        Map<String, Object> errorResponse = new HashMap<>();
	        errorResponse.put("message", "partyId is required in the request body.");
	        errorResponse.put("status", "400");
	        return ResponseEntity.badRequest().body(errorResponse);
	    }

        eprescribingService.updateIdMeProcess(type, partyId);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Update successful for type: " + type + " and PARTY_ID: " + partyId);
        response.put("status", "200");

        return ResponseEntity.ok(response);
        
    }
	
	@PostMapping("/sendPrescription")
    public ResponseEntity<Map<String, Object>> test(@RequestBody SendEprescriptionRequestDTO dto) {
	    
	    eprescribingService.searchPatientById(dto);
	    
        Map<String, Object> response = new HashMap<>();
        response.put("status", 200);
        response.put("message", "Success");

        return ResponseEntity.ok(response);
    }
    
	@GetMapping("/users/ePrescribingUser/info")
    public EPrescribingUserCredentialsDTO getEPrescribingUserDetails() {
        String partyId = CurrentUserUtils.getPartyId();

        EPrescribingUserCredentialsDTO userDTO = eprescribingService.getEPrescribingUserDetails(partyId);
        
        if (userDTO == null) {
            throw new GlobalException(ResponseMessage.RECORD_NOT_FOUND_MESSAGE);
        }
        
        return userDTO;
        
    }
	
	@GetMapping("/search-rx-history")
    public ResponseEntity<String> searchPatientHistory(@RequestParam("patientPartyId") String patientPartyId) {
        String response = eprescribingService.searchRXHistory(patientPartyId);
        return ResponseEntity.ok(response);
    }

}
