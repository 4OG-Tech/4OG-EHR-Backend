package com.health.external.controller;

import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.health.constants.ResponseMessage;
import com.health.external.dto.BillingProviderRequestDTO;
import com.health.external.dto.ClaimAttachmentRequestDTO;
import com.health.external.dto.ClaimBillingRequest;
import com.health.external.dto.ClaimHeaderProjection;
import com.health.external.dto.ClaimRequestDTO;
import com.health.external.dto.ClaimSaveResponseDTO;
import com.health.external.dto.ClaimServiceTypesDTO;
import com.health.external.dto.ClaimStatusDTO;
import com.health.external.dto.ClaimPlaceOfServiceCodeDTO;
import com.health.external.dto.ClaimStatusHistoryDTO;
import com.health.external.dto.ClaimValidationRequestDTO;
import com.health.external.dto.ClaimValidationResultDTO;
import com.health.external.dto.CombinedClaimInfoDTO;
import com.health.external.dto.InsuranceInformationResponceDTO;
import com.health.external.dto.PersonAddressDTO;
import com.health.external.dto.ResponseDTO;
import com.health.external.service.ClaimService;
import com.health.external.service.InsuranceInformationService;
import com.health.external.service.RcmExternalService;
import com.health.external.dto.ClaimAttachmentResponseDTO;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/external/claim")
@RequiredArgsConstructor
public class ClaimController {

    // -----------------------------------------------------------------------
    // Clearinghouse / Payer Reports
    // -----------------------------------------------------------------------
    /**
     * GET /external/claim/reports
     *
     * Fetches the report list from Optum, stores new file names in the database,
     * and skips any that have already been recorded.
     *
     * Response:
     *   { "totalFetched": N, "newlySaved": M, "skipped": K, "reports": [...] }
     */
    @GetMapping("/reports")
    public ResponseEntity<Map<String, Object>> fetchClearinghouseReports() {
        return ResponseEntity.ok(rcmExternalService.fetchAndStoreClearinghouseReports());
    }

    private final ClaimService claimService;
    private final InsuranceInformationService insuranceInformationService;
    private final RcmExternalService rcmExternalService;
    
    @GetMapping("/patient/info/{partyId}")
    public PersonAddressDTO getPersonWithAddress(@PathVariable("partyId") String partyId) {
        return claimService.getPersonWithAddress(partyId);
    }
    
    @GetMapping("/provider/info")
    public ResponseEntity<BillingProviderRequestDTO> getProviderInformationAddress() {
        return claimService.getProviderInformationWithAddress();
    }
    
    @GetMapping("patient/{patientPartyId}")
    public ResponseEntity<List<InsuranceInformationResponceDTO>> getByPatientInsuranceInfo(@PathVariable("patientPartyId") String patientPartyId) {
        return ResponseEntity.ok(insuranceInformationService.getByPatientInsuranceInfo(patientPartyId));
    }
    
    @GetMapping("patient/visits")
    public List<Map<String, Object>> getVisitIds(
        @RequestParam(name = "patientPartyId", required = true) String patientPartyId,
        @RequestParam(name = "claimId", required = false) String claimId,
        @RequestParam(name = "dateFilter", required = false) String dateFilter,
        @RequestParam(name = "fromDate", required = false) String fromDateStr,
        @RequestParam(name = "toDate", required = false) String toDateStr
    ) {
        Map<String, Date> range = Utils.getDateRange(dateFilter, fromDateStr, toDateStr);
        Date fromDate = range.get("startDate");
        Date toDate = range.get("endDate");
        
        return claimService.getVisitIds(patientPartyId, claimId, fromDate, toDate);
        
    }
    
    @PostMapping("/save")
    public ResponseEntity<Object> saveAndUpdateClaim(@RequestBody ClaimRequestDTO dto) throws ParseException {
        ClaimSaveResponseDTO result = claimService.saveAndUpdateClaim(dto);
        return ResponseDTO.gsonResponse(ResponseDTO.created(result, ResponseMessage.SAVE_SUCCESS));
    }
    
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getClaimsByPartyIds(
            @RequestParam(name = "patientPartyId", required = false) String patientPartyId,
            @RequestParam(name = "providerId", required = false) String providerId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ClaimHeaderProjection> claims = claimService.getClaims(patientPartyId, providerId, pageable);

        return Utils.buildPaginatedResponse("claims", claims);
    }
    
    @DeleteMapping("/{claimId}")
    public ResponseEntity<Object> deleteClaim(@PathVariable("claimId") String claimId) {
        return claimService.deleteClaimById(claimId);
    }
    
    @PutMapping("/{claimId}")
    public ResponseEntity<Object> updateClaim(@PathVariable("claimId") String claimId, @RequestBody ClaimRequestDTO dto) {
        
        try {
            claimService.updateClaim(claimId, dto);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return ResponseDTO.gsonResponse(ResponseDTO.created(null, ResponseMessage.UPDATE_SUCCESS));

    }
    
    @GetMapping("/info/{claimId}")
    public ResponseEntity<CombinedClaimInfoDTO> getFullPatientInfo(@PathVariable("claimId") String claimId) {
        return ResponseEntity.ok(claimService.getFullInsuranceInfo(claimId));
    }

    @PostMapping(value = "/upload-physician-signature", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void savePhysicianSignature(@RequestParam(value = "file", required = true) MultipartFile file) {
        claimService.savePhysicianSignature(file);
    }
    
    @GetMapping("/get-old-signature")
    public ResponseEntity<byte[]> findExistingSignature(){
    	return claimService.findExistingSignature();
    }
    
    /*
    @GetMapping("/send-claims/{claimId}")
    public InsuranceClaimRequest sendClaimsJson(@PathVariable("claimId") String claimId) {
    	return claimService.sendClaimsJson(claimId);
    }
    */
    
    @GetMapping("send-claims-billing/{claimId}")
    public ResponseEntity<ClaimBillingRequest> sentClaimsBillingInformation(@PathVariable("claimId") String claimId) {
		return ResponseEntity.ok(claimService.sentClaimsBillingInformation(claimId));
    }

    @PostMapping("/submit")
    public ResponseEntity<Map<String, Object>> submitClaim(@RequestBody ClaimValidationRequestDTO dto) {
        Map<String, Object> response = rcmExternalService.submitClaimToOptum(dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> checkClaimStatus(
            @RequestParam(name = "claimId", required = true) String claimId,
            @RequestParam(name = "patientPartyId", required = true) String patientPartyId,
            @RequestParam(name = "providerId", required = true) String providerId,
            @RequestParam(name = "payerId", required = true) String payerId) {
        ClaimStatusDTO dto = new ClaimStatusDTO();
        dto.setClaimId(claimId);
        dto.setPatientPartyId(patientPartyId);
        dto.setProviderId(providerId);
        dto.setPayerId(payerId);
        Map<String, Object> response = rcmExternalService.checkClaimStatus(dto);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/validate")
    public ResponseEntity<ClaimValidationResultDTO> validateClaim(@RequestBody ClaimValidationRequestDTO dto) {
        ClaimValidationResultDTO result = rcmExternalService.validateClaim(dto);
        return ResponseEntity.ok(result);
    }    
    
    //Ensora API calls
    
    /*
    @GetMapping("/ensora-response/{claimId}")
    public ResponseEntity<EnsoraClaimResponseDTO> getEnsoraClaimResponse(@PathVariable("claimId") String claimId) {
        return ResponseEntity.ok(claimService.getEnsoraClaimResponse(claimId));
    }
    */
    
    @GetMapping("/service-types/search")
    public ResponseEntity<List<ClaimServiceTypesDTO>> searchClaimServiceTypes(
            @RequestParam(name = "searchTerm", required = false) String searchTerm) {
        List<ClaimServiceTypesDTO> serviceTypes = claimService.searchClaimServiceTypes(searchTerm);
        return ResponseEntity.ok(serviceTypes);
    }

    @GetMapping("/place-of-service/all")
    public ResponseEntity<List<ClaimPlaceOfServiceCodeDTO>> getAllPlaceOfServiceCodes() {
        List<ClaimPlaceOfServiceCodeDTO> placeOfServiceCodes = claimService.getAllPlaceOfServiceCodes();
        return ResponseEntity.ok(placeOfServiceCodes);
    }
/*
    @GetMapping("/update-claim-status")
    public void updateClaimStatusByDate(@RequestParam("startDate") String startDate, @RequestParam("startDate") String endDate){
    	rcmExternalService.updateClaimStatusByDate(startDate, endDate);
    }

    @GetMapping("/get-claim-history-with-status")
    public List<Map<String, Object>> getWithHistoryByDate(@RequestParam("startDate") String startDate, @RequestParam("startDate") String endDate){
    	return rcmExternalService.getWithHistoryByDate(startDate, endDate);
    }
    */
    
    // Attchment 
    
    @PostMapping(
    	    value = "/attachment",
    	    consumes = { MediaType.MULTIPART_FORM_DATA_VALUE }
    	)
    	public ResponseEntity<Object> saveClaimAttachment(
    	        @RequestPart("file") MultipartFile file,
    	        @RequestParam("claim") String claimJson) throws JsonProcessingException {

    	    ObjectMapper objectMapper = new ObjectMapper();
    	    ClaimAttachmentRequestDTO claim = objectMapper.readValue(claimJson, ClaimAttachmentRequestDTO.class);

    	    Map<String, Object> result = claimService.saveClaimAttachment(file, claim);
    	    if ("VALIDATION_ERRORS".equals(result.get("status"))) {
    	        return ResponseEntity.badRequest().body(result);
    	    }
    	    return ResponseDTO.gsonResponse(ResponseDTO.created(result, ResponseMessage.SAVE_SUCCESS));
    	}
   
    @PostMapping("/attachment-status")
    public ResponseEntity<Map<String, Object>> updateAttachmentStatus(@RequestBody Map<String, String> request) {
        String claimAttachmentId = request.get("claimAttachmentId");
        return ResponseEntity.ok(claimService.updateAttachmentStatus(claimAttachmentId));
    }

    @GetMapping("/attachments/{claimId}")
    public ResponseEntity<List<ClaimAttachmentResponseDTO>> getAttachmentsByClaimId(@PathVariable("claimId") String claimId) {
        return ResponseEntity.ok(claimService.getAttachmentsByClaimId(claimId));
    }

    @GetMapping("/statusHistory")
    public ResponseEntity<List<ClaimStatusHistoryDTO>> getClaimStatusHistory(
            @RequestParam(name = "patientPartyId", required = true) String patientPartyId,
            @RequestParam(name = "claimId", required = true) String claimId) {
        List<ClaimStatusHistoryDTO> statusHistory = claimService.getClaimStatusHistoryByPatientPartyId(patientPartyId, claimId);
        return ResponseEntity.ok(statusHistory);
    }
}
