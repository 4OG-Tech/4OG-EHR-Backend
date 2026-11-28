package com.health.external.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.health.external.dto.InsuranceInformationPayloadDTO;
import com.health.external.dto.InsuranceInformationResponceDTO;
import com.health.external.dto.PatientDemographicsDTO;
import com.health.external.service.InsuranceInformationService;
import com.health.external.service.RcmExternalService;
import com.health.model.entity.EligibilityAudit;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;

@RestController
@RequiredArgsConstructor
@RequestMapping("/insurance")
public class InsuranceInformationController {
	
	private final InsuranceInformationService insuranceInformationService;
	private final RcmExternalService rcmExternalService;

	@GetMapping("/demographics/{patientPartyId}")
    public ResponseEntity<PatientDemographicsDTO> getPatientDemographics(@PathVariable("patientPartyId") String patientPartyId) {
        PatientDemographicsDTO dto = insuranceInformationService.getPatientDemographics(patientPartyId);
        return ResponseEntity.ok(dto);
    }
	
	@GetMapping("/{patientPartyId}")
    public ResponseEntity<List<InsuranceInformationResponceDTO>> getByPatientInsuranceInfo(@PathVariable("patientPartyId") String patientPartyId) {
        return ResponseEntity.ok(insuranceInformationService.getByPatientInsuranceInfo(patientPartyId));
    }
	
	@PostMapping
	public ResponseEntity<Object> saveOrUpdateInsurance(@RequestBody InsuranceInformationPayloadDTO payload) {
	    return insuranceInformationService.saveOrUpdateInsuranceByType(payload);
	}
	
	@PostMapping(value = "/upload-patient-signature", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public void savePatientSignature(@RequestParam(value = "file", required = true) MultipartFile file,@RequestParam("patientPartyId") String patientPartyId, @RequestParam("imageType") String imageType) {
	    insuranceInformationService.savePatientSignature(file, imageType, patientPartyId);
	}
	
	@PostMapping(value = "/upload-insured-signature", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public void saveInsuredSignature(@RequestParam(value = "file", required = true) MultipartFile file, @RequestPart("patientPartyId") String patientPartyId,@RequestParam("imageType") String imageType) {
	    insuranceInformationService.saveInsuredSignature(file, imageType, patientPartyId);
	}
	
	@DeleteMapping("/{insuranceInformationId}")
    public ResponseEntity<Object> deleteInsuranceInformation(@PathVariable("insuranceInformationId") String insuranceInformationId) {
        return insuranceInformationService.deleteInsuranceInformation(insuranceInformationId);
    }
	
	@DeleteMapping("/patient/{patientPartyId}")
    public ResponseEntity<Object> deleteByPartyId(@PathVariable("patientPartyId") String patientPartyId) {
        return insuranceInformationService.deleteByPartyId(patientPartyId);
    }
	
//	@GetMapping("/payer-list")
//	 public ResponseEntity<Map<String, Object>> getPayers(
//	            @RequestParam("type") String type) {
//	        Map<String, Object> payers = rcmExternalService.getPayersList(type);
//	        return ResponseEntity.ok(payers);
//	}
	
	@GetMapping("/payer-list")
	public ResponseEntity<List<Map<String, Object>>> getPayers(
	        @RequestParam("type") String type) {
	    
	    List<Map<String, Object>> payers = rcmExternalService.getPayersList(type);
	    return ResponseEntity.ok(payers);
	}

	
    @GetMapping("/eligibilitystatus")
    public ResponseEntity<List<EligibilityAudit>> getEligibilityStatus(
            @RequestParam("patientPartyId") String patientPartyId) {

        List<EligibilityAudit> result =
                insuranceInformationService.getLatestEligibilityStatus(patientPartyId);

        return ResponseEntity.ok(result);
    }
	
	@PostMapping("/eligibility")
    public ResponseEntity<Map<String, Object>> checkEligibility(@RequestParam("patientPartyId") String patientPartyId) {	    
        Map<String, Object> response = rcmExternalService.checkEligibility(patientPartyId);
        return ResponseEntity.ok(response);
	    
    }
}