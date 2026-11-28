package com.health.external.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.external.dto.ClaimAttachmentRequestDTO;
import com.health.external.dto.ClaimStatusDTO;
import com.health.external.dto.ClaimValidationRequestDTO;
import com.health.external.dto.ClaimValidationResultDTO;
import com.health.external.dto.DiagnosisCodeDTO;
import com.health.external.dto.OptumEditResponseDTO;
import com.health.external.dto.OptumValidationErrorDTO;
import com.health.external.dto.OptumValidationResponseDTO;
import com.health.external.dto.ServiceLineDTO;
import com.health.external.enums.ClaimFinalStatus;

import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.repository.BillingProviderRepository;
import com.health.external.repository.ClaimErrorRepository;
import com.health.external.repository.ClaimHeaderRepository;
import com.health.external.repository.ClaimStatusHistoryRepository;
import com.health.external.repository.ClaimValidationHistoryRepository;
import com.health.external.repository.ClearinghouseReportRepository;
import com.health.external.repository.EligibilityAuditRepository;
import com.health.external.repository.InsuranceInformationRepository;
import com.health.external.repository.Report277TransactionRepository;
import com.health.external.repository.Report835TransactionRepository;
import com.health.model.entity.BillingProvider;
import com.health.model.entity.ClearinghouseReport;
import com.health.model.entity.Report277Transaction;
import com.health.model.entity.Report835Transaction;
import com.health.model.entity.ClaimError;
import com.health.model.entity.ClaimHeader;
import com.health.model.entity.ClaimStatusHistory;
import com.health.model.entity.ClaimValidationHistory;
import com.health.model.entity.EligibilityAudit;
import com.health.model.entity.InsuranceInformation;
import com.health.util.CurrentUserUtils;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RcmExternalService {

    @Qualifier("optumRestTemplate")
    private final RestTemplate restTemplate;

    @Value("${optum.prod.base-url}")
    private String prodBaseUrl;
    @Value("${optum.prod.attachment.base-url}")
    private String prodAttachmentBaseUrl;
    @Value("${optum.prod.client-id}")
    private String prodClientId;
    @Value("${optum.prod.client-secret}")
    private String prodClientSecret;
    @Value("${optum.prod.grant-type}")
    private String prodGrantType;
    
    @Value("${optum.prod.attachment.client-id}")
    private String attachmentClientId;
    @Value("${optum.prod.attachment.client-secret}")
    private String attachmentClientSecret;

    @Value("${optum.test.base-url}")
    private String testBaseUrl;
    @Value("${optum.test.attachment.base-url}")
    private String testAttachmentBaseUrl;
    @Value("${optum.test.client-id}")
    private String testClientId;
    @Value("${optum.test.client-secret}")
    private String testClientSecret;
    @Value("${optum.test.grant-type}")
    private String testGrantType;

    @Value("${spring.profiles.active}")
    private String activeProfile;

    private boolean IS_PROD;
    private String BASE_URL;
    private String ATTACHMENT_BASE_URL;
    private String CLIENT_ID;
    private String CLIENT_SECRET;
    private String GRANT_TYPE;
    
    private String ATTACHMENT_CLIENT_ID;
    private String ATTACHMENT_CLIENT_SECRET;

    private String cachedToken;
    private Instant tokenExpiry;
    private String cachedAttachmentToken;
    private Instant tokenAttachmentExpiry;

    private final PersonRepository personRepository;
    private final EligibilityAuditRepository eligibilityAuditRepository;
    private final BillingProviderRepository billingProviderRepository;
    private final ClaimStatusHistoryRepository claimStatusHistoryRepository;
    private final ClaimValidationHistoryRepository claimValidationHistoryRepository;
    private final ClaimErrorRepository claimErrorRepository;
    private final InsuranceInformationRepository insuranceInformationRepository;
    private final ClearinghouseReportRepository clearinghouseReportRepository;
    private final Report277TransactionRepository report277TransactionRepository;
    private final Report835TransactionRepository report835TransactionRepository;
    private final CommonService commonService;
    private final ClaimHeaderRepository claimHeaderRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();


    @PostConstruct
    public void initUrls() {
        
        IS_PROD             = "prod".equalsIgnoreCase(activeProfile);
        BASE_URL            = IS_PROD ? prodBaseUrl : testBaseUrl;
        ATTACHMENT_BASE_URL = IS_PROD ? prodAttachmentBaseUrl : testAttachmentBaseUrl;
        CLIENT_ID           = IS_PROD ? prodClientId : testClientId;
        CLIENT_SECRET       = IS_PROD ? prodClientSecret : testClientSecret;
        GRANT_TYPE          = IS_PROD ? prodGrantType : testGrantType;
        
        ATTACHMENT_CLIENT_ID = IS_PROD ? attachmentClientId : testClientId;
        ATTACHMENT_CLIENT_SECRET = IS_PROD ? attachmentClientSecret : testClientSecret;
    }

    public String getAuthToken() {
        return getToken(BASE_URL, CLIENT_ID, CLIENT_SECRET, true);
    }

    public String getAttachmentToken() {
        return getToken(ATTACHMENT_BASE_URL, ATTACHMENT_CLIENT_ID, ATTACHMENT_CLIENT_SECRET,  false);
    }

    private synchronized String getToken(String baseUrl, String clientId, String clientSecret, boolean isAuth) {
        String cached = isAuth ? cachedToken : cachedAttachmentToken;
        Instant expiry = isAuth ? tokenExpiry : tokenAttachmentExpiry;

        if (cached != null && expiry != null && Instant.now().isBefore(expiry)) {
            return cached;
        }

        String tokenUrl = baseUrl + "/apip/auth/v2/token";
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("client_id", clientId);
        requestBody.put("client_secret", clientSecret);
        requestBody.put("grant_type", GRANT_TYPE);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.exchange(tokenUrl, HttpMethod.POST, entity, Map.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            String accessToken = (String) response.getBody().get("access_token");
            Integer expiresIn = (Integer) response.getBody().get("expires_in");

            Instant newExpiry = Instant.now().plusSeconds(expiresIn - 60);

            if (isAuth) {
                cachedToken = accessToken;
                tokenExpiry = newExpiry;
            } else {
                cachedAttachmentToken = accessToken;
                tokenAttachmentExpiry = newExpiry;
            }

            return accessToken;
        } else {
            throw new RuntimeException("Failed to retrieve access token: " + response);
        }
    }
    
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getPayersList(String type) {

        String token = getAttachmentToken(); // Gice me type as EXCH
        String systemTyoe = "EXCH";
        String payerUrl = ATTACHMENT_BASE_URL + "/medicalnetwork/payerlist/v1/payers?system=" + systemTyoe;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                payerUrl,
                HttpMethod.GET,
                entity,
                Map.class
        );

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {

            // Extract the "payers" list from response body
            Object result = response.getBody().get("payers");

            if (!(result instanceof List)) {
                throw new RuntimeException("Invalid response format: 'payers' is not a list");
            }

            List<Map<String, Object>> payerList = (List<Map<String, Object>>) result;
            
            System.out.println(payerList);

            // Filter only "Claims Professional" transaction type and convert payerId and payerPlanName
            return payerList.stream()
                    .filter(item -> "Claims Professional".equals(item.get("transactionType")))
                    .map(item -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("payerId", item.get("payerId"));
                        map.put("payerPlanName", item.get("payerPlanName"));
                        map.put("displayName", item.get("payerId") + " " +item.get("payerPlanName"));
                        return map;
                    })
                    .collect(Collectors.toList());
        }

        throw new RuntimeException("Failed to fetch payer list: " + response.getStatusCode());
    }

    public Map<String, Object> checkEligibility(String patientPartyId) {
        String token = getAuthToken();
        String eligibilityUrl = BASE_URL + "/medicalnetwork/eligibility/v3/";
        
        Map<String, Object> requestBody = new HashMap<>();

        String eligibilityAuditId = commonService.getNextSequenceValue("ELIGIBILITY_AUDIT_SEQ");
        requestBody.put("controlNumber", eligibilityAuditId); // 9 Digits Sequence Number
        
        String tradingPartnerServiceId = "";
        List<InsuranceInformation>  results =  insuranceInformationRepository.findByPartyId(patientPartyId);
        if(results.isEmpty()) {
             throw new GlobalException(ResponseMessage.RECORD_NOT_FOUND_MESSAGE, "Insurance record not found.");
        }

        for(InsuranceInformation result : results) {
            tradingPartnerServiceId = result.getPayerId();
        }
        requestBody.put("tradingPartnerServiceId", tradingPartnerServiceId); // Payer Id
        
        Map<String, Object> result = personRepository.rcmGetPatientDetails(patientPartyId);        
        Map<String, Object> patientDetails = extractPatientDetails(result);
        
        Map<String, Object> subscriberAddress = new HashMap<>();
        subscriberAddress.put("addressLine1", patientDetails.get("addressLine1"));
        subscriberAddress.put("addressLine2", patientDetails.get("addressLine2"));
        subscriberAddress.put("city", patientDetails.get("city"));
        subscriberAddress.put("state", patientDetails.get("state"));
        subscriberAddress.put("postalCode", patientDetails.get("postalCode"));

        String finalBirthDate = commonService.convertToYYYYMMDD(patientDetails.get("birthDate").toString());
        Map<String, Object> subscriber = new HashMap<>();
        subscriber.put("firstName", patientDetails.get("firstName"));
        subscriber.put("lastName", patientDetails.get("lastName"));
        subscriber.put("gender", patientDetails.get("gender"));      
        subscriber.put("dateOfBirth", finalBirthDate);      
        subscriber.put("address", subscriberAddress);
        requestBody.put("subscriber", subscriber);
                
        Optional <BillingProvider> optionalProvider =billingProviderRepository.findByPartyIdFrom(CurrentUserUtils.getGrandParentId());
        if(optionalProvider.isEmpty()) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Billing Provider not found.");
        }
        BillingProvider billingProvider = optionalProvider.get();
        Map<String, Object> provider = new HashMap<>();
        provider.put("organizationName", billingProvider.getOrgName());
        provider.put("npi", billingProvider.getNpiNumber());
        requestBody.put("provider", provider);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                eligibilityUrl,
                HttpMethod.POST,
                entity,
                Map.class
        );
        
        Map<String, Object> body = response.getBody();
        List<?> errors = (List<?>) body.get("errors");

        if (response.getStatusCode() == HttpStatus.OK  && body != null  && (errors == null || errors.isEmpty())) {
            saveEligibilityAudit(body, patientPartyId, eligibilityAuditId);
            return body;
        } else {
            return body;
        }
    }
    
    private void saveEligibilityAudit(Map<String, Object> body, String patientPartyId, String eligibilityAuditId) {

        ObjectMapper mapper = new ObjectMapper();

        EligibilityAudit audit = new EligibilityAudit();
        audit.setEligibilityAuditId(eligibilityAuditId);
        audit.setPatientPartyId(patientPartyId);
        audit.setProviderPartyId(CurrentUserUtils.getPartyId());

        Map<String, Object> subscriber = (Map<String, Object>) body.get("subscriber");
        if (subscriber != null) {
            audit.setPatientFirstName((String) subscriber.get("firstName"));
            audit.setPatientLastName((String) subscriber.get("lastName"));

            String dob = (String) subscriber.get("dateOfBirth");
            if (dob != null && dob.length() == 8) {
                LocalDate date = LocalDate.parse(
                        dob.substring(0,4) + "-" + dob.substring(4,6) + "-" + dob.substring(6)
                );
                audit.setPatientDob(date);
            }
        }

        Map<String, Object> payer = (Map<String, Object>) body.get("payer");
        if (payer != null) {
            audit.setPayerName((String) payer.get("name"));
        }
        
        @SuppressWarnings("unchecked")
        Map<String, Object> planDateInformation = (Map<String, Object>) body.get("planDateInformation");
        if (planDateInformation != null) {
            String plan = (String) planDateInformation.get("plan");
            if (plan != null && !plan.isEmpty()) {
                try {
                    // Parse and format: "20160818-20160818" -> "2016-08-18 - 2016-08-18"
                    String[] dates = plan.split("-");
                    if (dates.length == 2) {
                        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
                        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                        LocalDate startDate = LocalDate.parse(dates[0], inputFormatter);
                        LocalDate endDate = LocalDate.parse(dates[1], inputFormatter);

                        String formattedPlan = startDate.format(outputFormatter) + " - " + endDate.format(outputFormatter);
                        audit.setPlanDateInformation(formattedPlan);
                    } else {
                        // If format is unexpected, store as-is
                        audit.setPlanDateInformation(plan);
                    }
                } catch (Exception e) {
                    // If parsing fails, store original value
                    log.debug("Could not parse plan date information: {}, storing as-is", plan);
                    audit.setPlanDateInformation(plan);
                }
            }
        }

        // Extract serviceTypes from benefitsInformation array
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> benefitsInformation = (List<Map<String, Object>>) body.get("benefitsInformation");
        if (benefitsInformation != null && !benefitsInformation.isEmpty()) {
            List<String> allServiceTypes = new ArrayList<>();

            for (Map<String, Object> benefit : benefitsInformation) {
                if (benefit != null) {
                    @SuppressWarnings("unchecked")
                    List<String> serviceTypesList = (List<String>) benefit.get("serviceTypes");
                    if (serviceTypesList != null && !serviceTypesList.isEmpty()) {
                        allServiceTypes.addAll(serviceTypesList);
                    }
                }
            }

            // Remove duplicates and join with comma
            if (!allServiceTypes.isEmpty()) {
                String uniqueServiceTypes = allServiceTypes.stream()
                    .distinct()
                    .collect(Collectors.joining(","));
                audit.setServiceTypes(uniqueServiceTypes);
            }
        }

        List<Map<String, Object>> planStatus = (List<Map<String, Object>>) body.get("planStatus");
        if (planStatus != null && !planStatus.isEmpty()) {
            Map<String, Object> first = planStatus.get(0);
            audit.setStatusCode(String.valueOf(first.get("statusCode")));
            audit.setStatus(String.valueOf(first.get("status")));
        } else {
            audit.setStatusCode("N/A");
            audit.setStatus("UNKNOWN");
        }

        try {
            audit.setResponseJson(mapper.writeValueAsString(body));
        } catch (Exception ignore) {}

        eligibilityAuditRepository.save(audit);
    }

    /**
     * Validates a claim using Optum's Professional Claims Validation API.
     * Handles both successful validations and business validation errors.
     *
     * @param dto Claim validation request data
     * @return Structured validation result with status and errors
     */
    public ClaimValidationResultDTO validateClaim(ClaimValidationRequestDTO dto) {
        log.info("Starting claim validation for claimId: {}, patientPartyId: {}",
                 dto.getClaimId(), dto.getPatientPartyId());

        String token = getAuthToken();
        String url = BASE_URL + "/medicalnetwork/professionalclaims/v3/validation";

        // Build the validation request
        Map<String, Object> requestBody = buildValidationRequest(dto);
        
        System.out.println("requestBody : " + requestBody);

        log.warn("requestBody : " + requestBody);
                
        // Prepare request
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        String requestJson = null;
        String responseJson = null;
        OptumValidationResponseDTO optumResponse = null;
        int httpStatusCode = 0;

        try {
            requestJson = objectMapper.writeValueAsString(requestBody);
        } catch (Exception e) {
            log.error("Failed to serialize request body", e);
        }

        try {
            // Make the API call
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            httpStatusCode = response.getStatusCode().value();

            if (response.getBody() != null) {
                responseJson = objectMapper.writeValueAsString(response.getBody());
                optumResponse = parseOptumResponse(response.getBody());
            }

            log.info("Validation API returned HTTP {} with status '{}'",
                     httpStatusCode, optumResponse != null ? optumResponse.getStatus() : "null");

        } catch (HttpClientErrorException.BadRequest ex) {
            // HTTP 400 - Could be business validation errors (status="EDITS") or malformed request
            
            httpStatusCode = 400;
            responseJson = ex.getResponseBodyAsString();
            
            System.out.println(responseJson);

            log.warn("Received HTTP 400 from validation API. Checking if it's business validation...");
            log.info("Raw HTTP 400 response body: {}", responseJson);

            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> errorBody = objectMapper.readValue(responseJson, Map.class);
                optumResponse = parseOptumResponse(errorBody);

                if (optumResponse.hasBusinessValidationErrors()) {
                    log.warn("Business validation errors detected: {} errors found",
                             optumResponse.getErrorCount());
                } else {
                    // Not business validation - it's a bad request
                    String statusMsg = (optumResponse.getStatus() != null)
                        ? optumResponse.getStatus()
                        : "Unknown status (empty response)";

                    log.error("HTTP 400 is not business validation. Status: {}", statusMsg);
                    throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
                                             "Invalid claim data: " + statusMsg);
                }
            } catch (Exception parseEx) {
                log.error("Failed to parse HTTP 400 response body", parseEx);
                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
                                         "Invalid claim validation request");
            }

        } catch (Exception ex) {
            // Other errors (network, 500, etc.)
            log.error("Claim validation technical error for claimId: {}", dto.getClaimId(), ex);

            // Save technical error to history
            String validationHistoryId = commonService.getNextSequenceValue("CLAIM_HISTORY_ID");
            saveValidationHistory(validationHistoryId, dto, null, requestJson,
                                 ex.getMessage(), httpStatusCode, "ERROR", "VALIDATION");

            throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR,
                                     "Technical error during claim validation: " + ex.getMessage());
        }

        // Save validation history and build result
        String validationHistoryId = commonService.getNextSequenceValue("CLAIM_HISTORY_ID");
        saveValidationHistory(validationHistoryId, dto, optumResponse, requestJson,
                             responseJson, httpStatusCode,
                             optumResponse != null ? optumResponse.getStatus() : "ERROR", "VALIDATION");

        // Save errors to ClaimError table if validation failed
        if (optumResponse != null && optumResponse.hasBusinessValidationErrors()) {
            saveValidationErrors(dto.getClaimId(), validationHistoryId, optumResponse, "VALIDATION");
        }

        // Build and return result DTO
        ClaimValidationResultDTO result = buildValidationResult(validationHistoryId, optumResponse);

        log.info("Claim validation completed for claimId: {}. Status: {}, canSubmit: {}",
                 dto.getClaimId(), result.getStatus(), result.isCanSubmit());

        
        
        return result;
    }

    /**
     * Builds the validation request body for Optum API
     */
    private Map<String, Object> buildValidationRequest(ClaimValidationRequestDTO dto) {
        Map<String, Object> requestBody = new HashMap<>();

        String patientPartyId = dto.getPatientPartyId();
        Map<String, Object> result = personRepository.rcmGetPatientDetails(patientPartyId);
        Map<String, Object> patientDetails = extractPatientDetails(result);

        requestBody.put("controlNumber", dto.getClaimId());
        requestBody.put("tradingPartnerServiceId", dto.getTradingPartnerServiceId());
        //requestBody.put("usageIndicator", "T");

        // submitter
        Map<String, Object> submitter = new HashMap<>();
        submitter.put("organizationName", dto.getSubmitterOrganizationName());
        String submitterName = dto.getSubmitterFirstName() + " " + dto.getSubmitterLastName();
        Map<String, Object> submitterContact = new HashMap<>();
        submitterContact.put("name", submitterName);
        submitterContact.put("phoneNumber", dto.getSubmitterMobileNumber());
        submitter.put("contactInformation", submitterContact);
        requestBody.put("submitter", submitter);

        // receiver
        Map<String, Object> receiver = new HashMap<>();
        receiver.put("organizationName", dto.getReceiverOrgName());
        requestBody.put("receiver", receiver);

        // subscriber
        String finalBirthDate = commonService.convertToYYYYMMDD(patientDetails.get("birthDate").toString());
        Map<String, Object> subscriber = new HashMap<>();
        subscriber.put("memberId", dto.getInsuranceIdNumber());

        String paymentCode = dto.getPaymentResponsibilityLevelCode();
        if (paymentCode != null && !paymentCode.isBlank()) {
            subscriber.put("paymentResponsibilityLevelCode", paymentCode);
        } else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Payment Responsibility Level Code not found.");
        }

        subscriber.put("firstName", patientDetails.get("firstName"));
        subscriber.put("lastName", patientDetails.get("lastName"));
        subscriber.put("gender", patientDetails.get("gender"));
        subscriber.put("dateOfBirth", finalBirthDate);

        // subscriber address
        Map<String, Object> subscriberAddress = new HashMap<>();
        subscriberAddress.put("address1", patientDetails.get("addressLine1"));
        subscriberAddress.put("city", patientDetails.get("city"));
        subscriberAddress.put("state", patientDetails.get("state"));
        subscriberAddress.put("postalCode", patientDetails.get("postalCode"));
        subscriber.put("address", subscriberAddress);
        requestBody.put("subscriber", subscriber);

        // providers list
        List<Map<String, Object>> providers = new ArrayList<>();
        Map<String, Object> billingProvider = new HashMap<>();
        billingProvider.put("providerType", "BillingProvider");
        billingProvider.put("npi", dto.getBillingProviderNpi());
        billingProvider.put("ssn", dto.getBillingProviderSsn());
        billingProvider.put("organizationName", dto.getBillingProviderOrgName());

        Map<String, Object> billingAddress = new HashMap<>();
        billingAddress.put("address1", dto.getBillingProviderAddress());
        billingAddress.put("city", dto.getBillingProviderCity());
        billingAddress.put("state", dto.getBillingProviderState());
        billingAddress.put("postalCode", dto.getBillingProviderPostal());
        billingProvider.put("address", billingAddress);

        Map<String, Object> billingContact = new HashMap<>();
        billingContact.put("name", dto.getBillingContactName());
        billingProvider.put("contactInformation", billingContact);
        providers.add(billingProvider);
        requestBody.put("providers", providers);

        // claimInformation
        Map<String, Object> claimInformation = new HashMap<>();
        String claimFilingCode = dto.getClaimFilingCode();
        claimInformation.put("claimFilingCode", (claimFilingCode != null && !claimFilingCode.isBlank()) ? claimFilingCode : "CI");
        claimInformation.put("patientControlNumber", dto.getPatientControlNumber());
        claimInformation.put("claimChargeAmount", dto.getClaimChargeAmount());
        claimInformation.put("placeOfServiceCode", dto.getPlaceOfServiceCode());
        claimInformation.put("claimFrequencyCode", dto.getClaimFrequency());
        claimInformation.put("signatureIndicator", "Y");

        String planParticipationCode = dto.getPlanParticipationCode();
        if (planParticipationCode != null && !planParticipationCode.isBlank()) {
            claimInformation.put("planParticipationCode", planParticipationCode);
        } else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Plan Participation Code not found.");
        }

        String benefitsAssignment = dto.getBenefitsAssignmentCertificationIndicator();
        if (benefitsAssignment != null && !benefitsAssignment.isBlank()) {
            claimInformation.put("benefitsAssignmentCertificationIndicator", benefitsAssignment);
        } else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Benefits Assignment Certification Indicator not found.");
        }

        String releaseInfo = dto.getReleaseInformationCode();
        if (releaseInfo != null && !releaseInfo.isBlank()) {
            claimInformation.put("releaseInformationCode", releaseInfo);
        } else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Release Information Code not found.");
        }

        // Health Care Code Information (Diagnosis)
        List<Map<String, Object>> healthCodes = new ArrayList<>();
        List<DiagnosisCodeDTO> diagnosisCodesFromDTO = dto.getDiagnosisCodes();

        if (diagnosisCodesFromDTO != null && !diagnosisCodesFromDTO.isEmpty()) {
            for (DiagnosisCodeDTO diagnosisCodeDTO : diagnosisCodesFromDTO) {
                Map<String, Object> diag = new HashMap<>();
                diag.put("diagnosisTypeCode", diagnosisCodeDTO.getDiagnosisTypeCode());
                diag.put("diagnosisCode", sanitizeDiagnosisCode(diagnosisCodeDTO.getCode()));
                healthCodes.add(diag);
            }
        } else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Diagnosis not found.");
        }
        claimInformation.put("healthCareCodeInformation", healthCodes);

        // service lines
        List<Map<String, Object>> serviceLines = new ArrayList<>();
        List<ServiceLineDTO> serviceLinesFromDTO = dto.getServiceLines();

        if (serviceLinesFromDTO != null && !serviceLinesFromDTO.isEmpty()) {
            for (ServiceLineDTO serviceLineDTO : serviceLinesFromDTO) {
                String serviceStartDate = commonService.convertToYYYYMMDD(serviceLineDTO.getServiceStartDate());

                Map<String, Object> line = new HashMap<>();
                line.put("serviceDate", serviceStartDate);

                Map<String, Object> lineService = new HashMap<>();
                lineService.put("procedureIdentifier", "HC");
                lineService.put("lineItemChargeAmount", serviceLineDTO.getLineItemChargeAmount());
                lineService.put("procedureCode", serviceLineDTO.getProcedureCode());
                lineService.put("measurementUnit", serviceLineDTO.getMeasurementUnit());
                lineService.put("serviceUnitCount", serviceLineDTO.getServiceUnitCount());

                Map<String, Object> diagPointers = new HashMap<>();
                List<String> pointers = serviceLineDTO.getDiagnosisCodePointers();
                if (pointers != null && !pointers.isEmpty()) {
                    diagPointers.put("diagnosisCodePointers", pointers);
                } else {
                    throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Diagnosis pointers not found.");
                }
                lineService.put("compositeDiagnosisCodePointers", diagPointers);
                line.put("professionalService", lineService);

                serviceLines.add(line);
            }
        } else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "No Procedures found.");
        }

        claimInformation.put("serviceLines", serviceLines);
        requestBody.put("claimInformation", claimInformation);

        return requestBody;
    }

    /**
     * Parses Optum's raw response into structured DTO
     */
    @SuppressWarnings("unchecked")
    private OptumValidationResponseDTO parseOptumResponse(Map<String, Object> body) {
        if (body == null) {
            return OptumValidationResponseDTO.builder()
                    .status("ERROR")
                    .build();
        }

        // Extract status with defensive null handling
        String statusValue = safeGetString(body, "status");
        String finalStatus = (statusValue != null) ? statusValue : "ERROR";

        OptumValidationResponseDTO.OptumValidationResponseDTOBuilder builder = OptumValidationResponseDTO.builder()
                .status(finalStatus)
                .controlNumber(safeGetString(body, "controlNumber"))
                .tradingPartnerServiceId(safeGetString(body, "tradingPartnerServiceId"))
                .claimReference(safeGetString(body, "claimReference"));

        // Parse errors array
        List<Map<String, Object>> errorsRaw = safeGetList(body, "errors");
        if (!errorsRaw.isEmpty()) {
            List<OptumValidationErrorDTO> errors = errorsRaw.stream()
                    .map(err -> OptumValidationErrorDTO.builder()
                            .code(safeGetString(err, "code"))
                            .message(safeGetString(err, "message"))
                            .field(safeGetString(err, "field"))
                            .value(safeGetString(err, "value"))
                            .location(safeGetString(err, "location"))
                            .severity(safeGetString(err, "severity"))
                            .description(safeGetString(err, "description"))
                            .build())
                    .collect(Collectors.toList());
            builder.errors(errors);
        }

        // Parse editResponses array
        List<Map<String, Object>> editsRaw = safeGetList(body, "editResponses");
        if (!editsRaw.isEmpty()) {
            List<OptumEditResponseDTO> edits = editsRaw.stream()
                    .map(edit -> OptumEditResponseDTO.builder()
                            .editCode(safeGetString(edit, "editCode"))
                            .editDescription(safeGetString(edit, "editDescription"))
                            .editSeverity(safeGetString(edit, "editSeverity"))
                            .fieldName(safeGetString(edit, "fieldName"))
                            .rejectionReason(safeGetString(edit, "rejectionReason"))
                            .notes(safeGetString(edit, "notes"))
                            .build())
                    .collect(Collectors.toList());
            builder.editResponses(edits);
        }

        return builder.build();
    }

    /**
     * Saves validation history to database for audit trail
     */
    private void saveValidationHistory(String validationHistoryId, ClaimValidationRequestDTO dto,
                                       OptumValidationResponseDTO optumResponse, String requestJson,
                                       String responseJson, int httpStatusCode, String optumStatus, String source) {
        try {
            ClaimValidationHistory history = new ClaimValidationHistory();
            history.setClaimHistoryId(validationHistoryId);
            history.setControlNumber(dto.getClaimId());
            history.setTradingPartnerServiceId(dto.getTradingPartnerServiceId());
            history.setPatientPartyId(dto.getPatientPartyId());
            history.setClaimId(dto.getClaimId());
            history.setRequestJson(requestJson);
            history.setResponseJson(responseJson);
            history.setHttpStatusCode(httpStatusCode);
            history.setOptumStatus(optumStatus);
            history.setSource(source);

            if (optumResponse != null) {
                history.setClaimReference(optumResponse.getClaimReference());
                history.setErrorCount(optumResponse.getErrorCount());
                history.setWarningCount(0); // Can be enhanced later

                if (optumResponse.isValid()) {
                    history.setValidationStatus("SUCCESS");
                } else if (optumResponse.hasBusinessValidationErrors()) {
                    history.setValidationStatus("VALIDATION_ERRORS");
                } else {
                    history.setValidationStatus("TECHNICAL_ERROR");
                }

                // Store errors as JSON
                if (optumResponse.hasErrors()) {
                    try {
                        history.setErrorsJson(objectMapper.writeValueAsString(optumResponse.getErrors()));
                    } catch (Exception e) {
                        log.error("Failed to serialize errors JSON", e);
                    }
                }
            } else {
                history.setValidationStatus("TECHNICAL_ERROR");
                history.setErrorCount(0);
            }

            claimValidationHistoryRepository.save(history);
            log.info("Validation history saved: {}", validationHistoryId);
        } catch (Exception e) {
            log.error("Failed to save validation history", e);
        }
    }

    /**
     * Saves validation errors to ClaimError table
     */
    private void saveValidationErrors(String claimId, String validationHistoryId,
                                     OptumValidationResponseDTO optumResponse, String source) {
        if (optumResponse == null || !optumResponse.hasErrors()) {
            return;
        }

        try {
            for (OptumValidationErrorDTO error : optumResponse.getErrors()) {
                ClaimError claimError = new ClaimError();
                claimError.setErrorId(commonService.getNextSequenceValue("ERROR_ID"));
                claimError.setClaimId(claimId);
                claimError.setValidationHistoryId(validationHistoryId);
                claimError.setErrorCode(error.getCode());
                claimError.setErrorMessage(error.getMessage());
                claimError.setErrorDescription(error.getDescription());
                claimError.setErrorField(error.getField());
                claimError.setErrorLocation(error.getLocation());
                claimError.setErrorSeverity(error.getSeverity() != null ? error.getSeverity() : "ERROR");
                claimError.setErrorStatus("ACTIVE");
                claimError.setSource(source);

                claimErrorRepository.save(claimError);
            }
            log.info("Saved {} validation errors for claim {}", optumResponse.getErrorCount(), claimId);
        } catch (Exception e) {
            log.error("Failed to save validation errors", e);
        }
    }

    /**
     * Builds the validation result DTO returned to frontend
     */
    private ClaimValidationResultDTO buildValidationResult(String validationHistoryId,
                                                          OptumValidationResponseDTO optumResponse) {
        ClaimValidationResultDTO.ClaimValidationResultDTOBuilder builder = ClaimValidationResultDTO.builder()
                .validationHistoryId(validationHistoryId)
                .validatedAt(LocalDateTime.now());

        if (optumResponse == null) {
            return builder
                    .status(ClaimValidationResultDTO.ValidationStatus.TECHNICAL_ERROR)
                    .canSubmit(false)
                    .message("Technical error occurred during validation")
                    .build();
        }

        builder.controlNumber(optumResponse.getControlNumber())
               .claimReference(optumResponse.getClaimReference())
               .errorCount(optumResponse.getErrorCount())
               .errors(optumResponse.getErrors())
               .editResponses(optumResponse.getEditResponses());

        if (optumResponse.isValid()) {
            builder.status(ClaimValidationResultDTO.ValidationStatus.SUCCESS)
                   .canSubmit(true)
                   .message("Claim validation successful. Claim is ready for submission.");
        } else if (optumResponse.hasBusinessValidationErrors()) {
            builder.status(ClaimValidationResultDTO.ValidationStatus.VALIDATION_ERRORS)
                   .canSubmit(false)
                   .message(String.format("Claim validation failed with %d error(s). Please review and correct.",
                                        optumResponse.getErrorCount()));
        } else {
            builder.status(ClaimValidationResultDTO.ValidationStatus.TECHNICAL_ERROR)
                   .canSubmit(false)
                   .message("Validation completed with unexpected status: " + optumResponse.getStatus());
        }

        return builder.build();
    }

    /**
     * Updates ClaimHeader status after submission attempt
     * @param claimId The claim ID to update
     * @param newStatus The new status to set ("Sent" or "Edits")
     * @param claimReference Optional reference number from Optum (not stored currently)
     */
    private void updateClaimStatus(String claimId, String newStatus, String claimReference) {
        try {
            Optional<ClaimHeader> optionalHeader = claimHeaderRepository.findById(claimId);

            if (optionalHeader.isPresent()) {
                ClaimHeader header = optionalHeader.get();
                header.setClaimStatus(newStatus);
                claimHeaderRepository.save(header);
                log.info("Updated claim status for claimId: {} to status: {}", claimId, newStatus);
            } else {
                log.warn("ClaimHeader not found for claimId: {} - cannot update status", claimId);
            }
        } catch (Exception e) {
            // Don't throw - status update failure shouldn't break submission flow
            log.error("Failed to update claim status for claimId: {}", claimId, e);
        }
    }

    public Map<String, Object> submitClaimToOptum(ClaimValidationRequestDTO dto) {

        String token = getAuthToken();
        String submitUrl = BASE_URL + "/medicalnetwork/professionalclaims/v3/submission";
        
        String patientPartyId = dto.getPatientPartyId();
        Map<String, Object> result = personRepository.rcmGetPatientDetails(patientPartyId);
        Map<String, Object> patientDetails = extractPatientDetails(result);
        
        Map<String, Object> requestBody = new HashMap<>();

        requestBody.put("controlNumber", dto.getClaimId());
        requestBody.put("tradingPartnerServiceId", dto.getTradingPartnerServiceId());

        //requestBody.put("usageIndicator", "T");
        
        // submitter
        Map<String, Object> submitter = new HashMap<>();
        submitter.put("organizationName", dto.getSubmitterOrganizationName());
        String submitterName = dto.getSubmitterFirstName() + " " + dto.getSubmitterLastName();
        Map<String, Object> submitterContact = new HashMap<>();
        submitterContact.put("name", submitterName);
        submitterContact.put("phoneNumber", dto.getSubmitterMobileNumber());
        submitter.put("contactInformation", submitterContact);
        requestBody.put("submitter", submitter);

        // receiver
        Map<String, Object> receiver = new HashMap<>();
        receiver.put("organizationName", dto.getReceiverOrgName());
        requestBody.put("receiver", receiver);

        // subscriber
        String finalBirthDate = commonService.convertToYYYYMMDD(patientDetails.get("birthDate").toString());
        Map<String, Object> subscriber = new HashMap<>();
        subscriber.put("memberId", dto.getInsuranceIdNumber()); // Retrieves from the enrollment process
        String paymentCode = dto.getPaymentResponsibilityLevelCode();
        if (paymentCode != null && !paymentCode.isBlank()) {
            subscriber.put("paymentResponsibilityLevelCode", paymentCode);
        } else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Payment Responsibility Level Code not found.");
        }
        //subscriber.put("policyNumber", "00001");
        subscriber.put("firstName", patientDetails.get("firstName"));
        subscriber.put("lastName", patientDetails.get("lastName"));
        subscriber.put("gender", patientDetails.get("gender"));
        subscriber.put("dateOfBirth", finalBirthDate);
        
        // subscriber address
        Map<String, Object> subscriberAddress = new HashMap<>();
        subscriberAddress.put("address1", patientDetails.get("addressLine1"));
        subscriberAddress.put("city", patientDetails.get("city"));
        subscriberAddress.put("state", patientDetails.get("state"));
        subscriberAddress.put("postalCode", patientDetails.get("postalCode"));

        subscriber.put("address", subscriberAddress);
        requestBody.put("subscriber", subscriber);

        // providers
        List<Map<String,Object>> providers = new ArrayList<>();

        // Provider 1 - Billing Provider
        Map<String, Object> provider1 = new HashMap<>();
        provider1.put("providerType", "BillingProvider");
        provider1.put("npi", dto.getBillingProviderNpi());
        provider1.put("ssn", dto.getBillingProviderSsn());
        provider1.put("organizationName", dto.getBillingProviderOrgName());

        Map<String, Object> provider1Address = new HashMap<>();
        provider1Address.put("address1", dto.getBillingProviderAddress());
        provider1Address.put("city", dto.getBillingProviderCity());
        provider1Address.put("state", dto.getBillingProviderState());
        provider1Address.put("postalCode", dto.getBillingProviderPostal());
        provider1.put("address", provider1Address);

        Map<String, Object> provider1Contact = new HashMap<>();
        provider1Contact.put("name", dto.getBillingContactName());
        //provider1Contact.put("phoneNumber", "0000000001");
        provider1.put("contactInformation", provider1Contact);

        providers.add(provider1);

        requestBody.put("providers", providers);

        // claimInformation
        Map<String, Object> claimInfo = new HashMap<>();
        String claimFilingCode = dto.getClaimFilingCode();
        claimInfo.put("claimFilingCode", (claimFilingCode != null && !claimFilingCode.isBlank()) ? claimFilingCode : "CI");
        claimInfo.put("patientControlNumber", dto.getPatientControlNumber()); //dto.getPatientControlNumber() AlphaNUmeric 9 - 32 Digits
        claimInfo.put("claimChargeAmount", dto.getClaimChargeAmount());
        claimInfo.put("placeOfServiceCode", dto.getPlaceOfServiceCode());
        claimInfo.put("claimFrequencyCode", dto.getClaimFrequency());
        
        claimInfo.put("signatureIndicator", "Y");
        String planParticipationCode = dto.getPlanParticipationCode();
        if (planParticipationCode != null && !planParticipationCode.isBlank()) {
            claimInfo.put("planParticipationCode", planParticipationCode);
        } else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Plan Participation Code not found.");
        }

        String benefitsAssignment = dto.getBenefitsAssignmentCertificationIndicator();
        if (benefitsAssignment != null && !benefitsAssignment.isBlank()) {
            claimInfo.put("benefitsAssignmentCertificationIndicator", benefitsAssignment);
        } else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Benefits Assignment Certification Indicator not found.");
        }

        String releaseInfo = dto.getReleaseInformationCode();
        if (releaseInfo != null && !releaseInfo.isBlank()) {
            claimInfo.put("releaseInformationCode", releaseInfo);
        } else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Release Information Code not found.");
        }

        /*
        // supplemental
        Map<String, Object> supplemental = new HashMap<>();
        supplemental.put("claimControlNumber", "12345");
        claimInfo.put("claimSupplementalInformation", supplemental);
         */
        
        // healthcare diagnosis list
        List<Map<String,Object>> diagnoses = new ArrayList<>();
        List<DiagnosisCodeDTO> diagnosisCodesFromDTO = dto.getDiagnosisCodes();
        
        if (diagnosisCodesFromDTO != null && !diagnosisCodesFromDTO.isEmpty()) {
            for (DiagnosisCodeDTO DiagnosisCodeDTO : diagnosisCodesFromDTO) {
                Map<String, Object> diag = new HashMap<>();
                diag.put("diagnosisTypeCode", DiagnosisCodeDTO.getDiagnosisTypeCode()); // First code is BK, rest are BF
                diag.put("diagnosisCode", sanitizeDiagnosisCode(DiagnosisCodeDTO.getCode())); // ICD codes
                diagnoses.add(diag);
            }
        }else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Diagnosis not found.");
        }

        claimInfo.put("healthCareCodeInformation", diagnoses);
        
        // service lines
        List<Map<String, Object>> serviceLines = new ArrayList<>();
        List<ServiceLineDTO> serviceLinesFromDTO = dto.getServiceLines();

        
        if (serviceLinesFromDTO != null && !serviceLinesFromDTO.isEmpty()) {
            for (ServiceLineDTO serviceLineDTO : serviceLinesFromDTO) {
                String serviceStartDate = commonService.convertToYYYYMMDD(serviceLineDTO.getServiceStartDate());

                Map<String, Object> line = new HashMap<>();
                line.put("serviceDate", serviceStartDate);

                Map<String, Object> lineService = new HashMap<>();
                lineService.put("procedureIdentifier", "HC"); // Always use HC, Only accepts HCPCS/CPT code.
                lineService.put("lineItemChargeAmount", serviceLineDTO.getLineItemChargeAmount());
                lineService.put("procedureCode", serviceLineDTO.getProcedureCode());
                lineService.put("measurementUnit", serviceLineDTO.getMeasurementUnit());
                lineService.put("serviceUnitCount", serviceLineDTO.getServiceUnitCount());

                // diag pointers - handle the diagnosisCodePointers list
                Map<String, Object> diagPointers = new HashMap<>();
                List<String> pointers = serviceLineDTO.getDiagnosisCodePointers();
                if (pointers != null && !pointers.isEmpty()) {
                    diagPointers.put("diagnosisCodePointers", pointers);
                } else {
                    throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Diagnosis pointers not found.");
                }
                lineService.put("compositeDiagnosisCodePointers", diagPointers);
                line.put("professionalService", lineService);

                serviceLines.add(line);
            }
        } else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Procedures not found.");
        }

        claimInfo.put("serviceLines", serviceLines);

        requestBody.put("claimInformation", claimInfo);


        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(requestBody, headers);

        OptumValidationResponseDTO optumResponse = null;

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    submitUrl,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // Parse successful response
                optumResponse = parseOptumResponse(response.getBody());
                log.info("Claim submission successful for claimId: {}", dto.getClaimId());

                // Save submission history for successful submission
                String validationHistoryId = commonService.getNextSequenceValue("CLAIM_HISTORY_ID");
                try {
                    String requestJson = objectMapper.writeValueAsString(requestBody);
                    String responseJson = objectMapper.writeValueAsString(response.getBody());
                    saveValidationHistory(validationHistoryId, dto, optumResponse, requestJson,
                                         responseJson, response.getStatusCode().value(),
                                         optumResponse.getStatus(), "SUBMISSION");
                } catch (Exception e) {
                    log.error("Failed to save submission history", e);
                }

                // Update claim status to "Sent" after successful submission
                updateClaimStatus(dto.getClaimId(), "Sent", optumResponse.getClaimReference());

                return response.getBody();
            } else {
                throw new RuntimeException("Failed to submit claim: " + response.getStatusCode());
            }

        } catch (HttpClientErrorException.BadRequest ex) {
            // HTTP 400 - Could be business validation errors (status="EDITS") or malformed request
            String responseBody = ex.getResponseBodyAsString();

            log.warn("Received HTTP 400 from submission API. Checking if it's business validation...");
            log.info("Raw HTTP 400 response body: {}", responseBody);

            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> errorBody = objectMapper.readValue(responseBody, Map.class);
                optumResponse = parseOptumResponse(errorBody);

                if (optumResponse.hasBusinessValidationErrors()) {
                    log.warn("Business validation errors detected: {} errors found",
                             optumResponse.getErrorCount());

                    // Save errors to ClaimError table for tracking
                    String validationHistoryId =  commonService.getNextSequenceValue("CLAIM_HISTORY_ID");
                    saveValidationErrors(dto.getClaimId(), validationHistoryId, optumResponse, "SUBMISSION");

                    // Save submission history for failed submission
                    try {
                        String requestJson = objectMapper.writeValueAsString(requestBody);
                        String responseJson = objectMapper.writeValueAsString(errorBody);
                        saveValidationHistory(validationHistoryId, dto, optumResponse, requestJson,
                                             responseJson, 400, optumResponse.getStatus(), "SUBMISSION");
                    } catch (Exception e) {
                        log.error("Failed to save submission history", e);
                    }

                    // Update claim status to "Edits" due to validation errors
                    updateClaimStatus(dto.getClaimId(), "Edits", null);

                    // Return the error response to the user
                    return errorBody;
                } else {
                    // Not business validation - it's a bad request
                    String statusMsg = (optumResponse.getStatus() != null)
                        ? optumResponse.getStatus()
                        : "Unknown status (empty response)";

                    log.error("HTTP 400 is not business validation. Status: {}", statusMsg);
                    throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
                                             "Invalid claim data: " + statusMsg);
                }
            } catch (Exception parseEx) {
                log.error("Failed to parse HTTP 400 response body", parseEx);
                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
                                         "Invalid claim submission request");
            }

        } catch (Exception ex) {
            // Other errors (network, 500, etc.)
            log.error("Claim submission technical error", ex);
            throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR,
                                     "Technical error during claim submission: " + ex.getMessage());
        }
    }
    
    public Map<String, Object> checkClaimStatus(ClaimStatusDTO dto) {
        try {
            log.info("checkClaimStatus called with - claimId: {}, patientPartyId: {}, providerId: {}, payerId: {}",
                     dto.getClaimId(), dto.getPatientPartyId(), dto.getProviderId(), dto.getPayerId());

            String token = getAuthToken();
            String url = BASE_URL + "/medicalnetwork/claimstatus/v2/";

            Map<String, Object> requestBody = new HashMap<>();

            Map<String, Object> result = personRepository.rcmGetPatientDetails(dto.getPatientPartyId());
            Map<String, Object> patientDetails = extractPatientDetails(result);
            String finalBirthDate = commonService.convertToYYYYMMDD(patientDetails.get("birthDate").toString());

             // controlNumber and trading partner
             requestBody.put("controlNumber", dto.getClaimId());
             requestBody.put("tradingPartnerServiceId", dto.getPayerId());

             // Fetch billing provider details from database
             // Use providerId from DTO if available, otherwise use current user's grand parent ID
             Optional<BillingProvider> optionalBillingProvider;
             if (dto.getProviderId() != null && !dto.getProviderId().isBlank()) {
                 optionalBillingProvider = billingProviderRepository.findByPartyId(dto.getProviderId());
             } else {
                 optionalBillingProvider = billingProviderRepository.findByPartyIdFrom(CurrentUserUtils.getGrandParentId());
             }

             if (optionalBillingProvider.isEmpty()) {
                 throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Billing Provider not found.");
             }
             BillingProvider billingProvider = optionalBillingProvider.get();

             // providers array
             List<Map<String, Object>> providers = new ArrayList<>();
             Map<String, Object> provider = new HashMap<>();
             provider.put("providerType", "BillingProvider");
             provider.put("npi", billingProvider.getNpiNumber());
             provider.put("taxId", billingProvider.getTaxIdNumber());
             provider.put("organizationName", billingProvider.getOrgName());
             providers.add(provider);
             requestBody.put("providers", providers);
             
             

             // Fetch insurance information from database
             List<InsuranceInformation> insuranceList = insuranceInformationRepository.findByPartyId(dto.getPatientPartyId());
             if (insuranceList.isEmpty()) {
                 throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,
                                          "Insurance information not found for party ID: " + dto.getPatientPartyId());
             }
             InsuranceInformation insuranceInfo = insuranceList.get(0);

             // subscriber
             Map<String, Object> subscriber = new HashMap<>();
             subscriber.put("memberId", insuranceInfo.getInsuranceNumber());
             subscriber.put("firstName", patientDetails.get("firstName"));
             subscriber.put("lastName", patientDetails.get("lastName"));
             subscriber.put("gender", patientDetails.get("gender"));
             subscriber.put("dateOfBirth", finalBirthDate);
             requestBody.put("subscriber", subscriber);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(token);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {

                Map<String, Object> body = response.getBody();

                // Save claim status history and get validation result
                boolean hasValidClaims = saveClaimStatusHistory(body, dto.getPatientPartyId());

                // Add validationStatus to response
                body.put("validationStatus", hasValidClaims ? "true" : "false");

                return body;
            } else {
                throw new GlobalException(
                        ResponseMessage.INTERNAL_SERVICE_ERROR,
                        "Failed to get claim status: " + response.getStatusCode()
                );
            }

        } catch (HttpClientErrorException.BadRequest ex) {
            // HTTP 400 - Bad request (invalid parameters, malformed data)
            String responseBody = ex.getResponseBodyAsString();
            log.error("HTTP 400 error from claim status API for claimId: {}", dto.getClaimId());
            log.debug("Response body: {}", responseBody);

            throw new GlobalException(
                ResponseMessage.BAD_CLIENT_REQUEST,
                "Invalid claim status request: " + (responseBody.isEmpty() ? ex.getMessage() : responseBody)
            );

        } catch (HttpClientErrorException ex) {
            // Other 4xx/5xx HTTP errors (401, 403, 404, 500, 502, 503, etc.)
            int statusCode = ex.getStatusCode().value();
            String responseBody = ex.getResponseBodyAsString();

            log.error("HTTP {} error from claim status API for claimId: {}", statusCode, dto.getClaimId());
            log.debug("Response body: {}", responseBody);

            // Map to appropriate ResponseMessage based on status code
            ResponseMessage errorCode;
            String errorMessage;

            if (statusCode >= 500) {
                if (statusCode == 502) {
                    errorCode = ResponseMessage.BAD_GETWAY;
                    errorMessage = "Bad gateway error from claim status service";
                } else if (statusCode == 503) {
                    errorCode = ResponseMessage.SERVICE_UNAVAILABLE;
                    errorMessage = "Claim status service is unavailable";
                } else {
                    errorCode = ResponseMessage.INTERNAL_SERVICE_ERROR;
                    errorMessage = "Server error from claim status service";
                }
            } else {
                errorCode = ResponseMessage.BAD_CLIENT_REQUEST;
                errorMessage = "Client error from claim status service: " + ex.getMessage();
            }

            throw new GlobalException(errorCode, errorMessage);

        } catch (Exception ex) {
            // Network errors, parsing errors, unexpected exceptions
            log.error("Technical error checking claim status for claimId: {}", dto.getClaimId(), ex);

            throw new GlobalException(
                ResponseMessage.INTERNAL_SERVICE_ERROR,
                "Technical error during claim status check: " + ex.getMessage()
            );
        }
    }

    @SuppressWarnings("unchecked")
	public Map<String, Object> submitClaimAttachment(MultipartFile file, ClaimAttachmentRequestDTO request) {
        try {
            String token = getAttachmentToken();
            String attachmentUrl = ATTACHMENT_BASE_URL + "/medicalnetwork/attachments/submission/v1/uploads";
                       
            String requestJson = objectMapper.writeValueAsString(request);
            
            System.out.println("requestJson : ");
            
            System.out.println(requestJson);
            
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            
            InputStreamResource fileResource = new InputStreamResource(file.getInputStream()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
                @Override
                public long contentLength() throws java.io.IOException {
                    return file.getSize();
                }
            };

            HttpHeaders fileHeaders = new HttpHeaders();
            fileHeaders.setContentType(MediaType.parseMediaType(file.getContentType()));
            HttpEntity<InputStreamResource> filePart = new HttpEntity<>(fileResource, fileHeaders);
            body.add("files", filePart);
          
            HttpHeaders jsonHeaders = new HttpHeaders();
            jsonHeaders.setContentType(MediaType.TEXT_PLAIN);
            HttpEntity<String> jsonPart = new HttpEntity<>(requestJson, jsonHeaders);
            body.add("request", jsonPart);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.setBearerAuth(token);

            HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);

            @SuppressWarnings("rawtypes")
			ResponseEntity<Map> response = restTemplate.exchange(
                    attachmentUrl,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );
          
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            } else {
                throw new RuntimeException("Failed to submit claim attachment: " + response.getStatusCode());
            }

        } catch (HttpClientErrorException.BadRequest ex) {
            String responseBody = ex.getResponseBodyAsString();
            log.warn("Received HTTP 400 from attachment API.");
            log.debug("Raw HTTP 400 response body: {}", responseBody);
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> errorBody = objectMapper.readValue(responseBody, Map.class);
                OptumValidationResponseDTO optumResponse = parseOptumResponse(errorBody);

                // Save errors to CLAIMS_ERROR table with source ATTACHMENT_SUBMISSION
                saveValidationErrors(request.getControlNumber(), null, optumResponse, "ATTACHMENT_SUBMISSION");

                // Build structured response matching ClaimValidationResultDTO format
                int errorCount = optumResponse.getErrorCount();
                Map<String, Object> result = new java.util.LinkedHashMap<>();
                result.put("validationHistoryId", null);
                result.put("status", "VALIDATION_ERRORS");
                result.put("httpStatusCode", 400);
                result.put("canSubmit", false);
                result.put("message", String.format(
                    "Claim attachment failed with %d error(s). Please review and correct.", errorCount));
                result.put("controlNumber", request.getControlNumber());
                result.put("errorCount", errorCount);
                result.put("warningCount", 0);
                result.put("errors", optumResponse.getErrors());
                result.put("warnings", new java.util.ArrayList<>());
                result.put("editResponses", optumResponse.getEditResponses());
                result.put("validatedAt", java.time.LocalDateTime.now().toString());
                return result;
            } catch (GlobalException ge) {
                throw ge;
            } catch (Exception parseEx) {
                log.error("Failed to parse HTTP 400 response body from attachment API", parseEx);
                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid claim attachment request");
            }
        } catch (Exception ex) {
            log.error("Claim attachment technical error", ex);
            throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR,
                "Technical error during claim attachment submission: " + ex.getMessage());
        }
    }

    public Map<String, Object> getAttachmentStatus(String traceId) {
        try {
            String token = getAuthToken();
            String statusUrl = BASE_URL + "/medicalnetwork/attachments/status/v1/" + traceId + "?fieldset=summary";
        
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(token);

            HttpEntity<Void> entity = new HttpEntity<>(headers);
           
            ResponseEntity<String> rawResponse = restTemplate.exchange(
                    statusUrl,
                    HttpMethod.GET,
                    entity,
                    String.class
            );
           
            ObjectMapper mapper = new ObjectMapper();
            List<Map<String, Object>> resultList = mapper.readValue(rawResponse.getBody(), new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {});

            if (rawResponse.getStatusCode() == HttpStatus.OK && resultList != null && !resultList.isEmpty()) {
                return resultList.get(0);
            } else {
                throw new RuntimeException("Failed to get attachment status: " + rawResponse.getStatusCode());
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to get attachment status: " + e.getMessage(), e);
        }
    }
    
    private static String getValue(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return (val != null) ? val.toString() : "";
    }

    /**
     * Safely extracts a String value from a Map, handling nulls and type mismatches.
     *
     * @param map The map to extract from
     * @param key The key to look up
     * @return The String value, or null if not found or not convertible
     */
    private String safeGetString(Map<String, Object> map, String key) {
        if (map == null || key == null) {
            return null;
        }

        Object value = map.get(key);
        if (value == null) {
            return null;
        }

        // Already a String - return directly
        if (value instanceof String) {
            return (String) value;
        }

        // Nested object (Map) - log warning and return null
        if (value instanceof Map) {
            log.warn("Expected String for key '{}' but got nested object. Type: {}",
                     key, value.getClass().getSimpleName());
            return null;
        }

        // Other types - convert to String
        return value.toString();
    }

    /**
     * Safely extracts a List from a Map, handling nulls and type mismatches.
     *
     * @param map The map to extract from
     * @param key The key to look up
     * @return The List, or empty list if not found or wrong type
     */
    @SuppressWarnings("unchecked")
    private <T> List<T> safeGetList(Map<String, Object> map, String key) {
        if (map == null || key == null) {
            return new ArrayList<>();
        }

        Object value = map.get(key);
        if (value == null) {
            return new ArrayList<>();
        }

        if (value instanceof List) {
            return (List<T>) value;
        }

        log.warn("Expected List for key '{}' but got: {}",
                 key, value.getClass().getSimpleName());
        return new ArrayList<>();
    }

    /**
     * Sanitizes diagnosis codes by removing decimal points.
     * Optum API requires ICD codes without decimal points (e.g., "P0508" instead of "P05.08")
     *
     * @param code The diagnosis code (may contain decimal points)
     * @return The sanitized code without decimal points, or the original if null/blank
     */
    private String sanitizeDiagnosisCode(String code) {
        if (code == null || code.isBlank()) {
            return code;
        }

        String sanitized = code.replace(".", "");

        // Log when sanitization occurs (for debugging)
        if (!code.equals(sanitized)) {
            log.debug("Sanitized diagnosis code: '{}' -> '{}'", code, sanitized);
        }

        return sanitized;
    }

    public static Map<String, Object> extractPatientDetails(Map<String, Object> result) {
        Map<String, Object> patientMap = new HashMap<>();

        patientMap.put("firstName", getValue(result, "FIRST_NAME"));
        patientMap.put("lastName", getValue(result, "LAST_NAME"));
        patientMap.put("gender", getValue(result, "GENDER"));
        patientMap.put("birthDate", getValue(result, "BIRTH_DATE"));
        patientMap.put("addressLine1", getValue(result, "ADDRESS_LINE1"));
        patientMap.put("addressLine2", getValue(result, "ADDRESS_LINE2"));
        patientMap.put("city", getValue(result, "CITY"));
        patientMap.put("state", getValue(result, "STATE_PROVINCE_GEO_ID"));
        patientMap.put("postalCode", getValue(result, "POSTAL_CODE"));

        return patientMap;
    }

    /**
     * Helper method to parse dates in YYYYMMDD format
     */
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) {
            return null;
        }
        try {
            // Handle YYYYMMDD format (e.g., "20170415")
            if (dateStr.length() == 8 && dateStr.matches("\\d{8}")) {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyyMMdd"));
            }
            // Handle YYYY-MM-DD format
            if (dateStr.contains("-")) {
                return LocalDate.parse(dateStr);
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error parsing date: " + dateStr + " - " + e.getMessage());
            return null;
        }
    }

    /**
     * Helper method to parse BigDecimal values from various types
     */
    private BigDecimal parseBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        try {
            if (value instanceof BigDecimal) {
                return (BigDecimal) value;
            }
            if (value instanceof Number) {
                return BigDecimal.valueOf(((Number) value).doubleValue());
            }
            if (value instanceof String) {
                return new BigDecimal((String) value);
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error parsing BigDecimal: " + value + " - " + e.getMessage());
            return null;
        }
    }

    /**
     * Main method to save claim status history from API response
     * @return true if at least one claim was stored, false otherwise
     */
    @SuppressWarnings("unchecked")
    private boolean saveClaimStatusHistory(Map<String, Object> responseBody, String patientPartyId) {
        try {
            // Extract control number (this is the claimId)
            String controlNumber = (String) responseBody.get("controlNumber");
            if (controlNumber == null || controlNumber.isBlank()) {
                return false;
            }

            // Extract trading partner service ID
            String tradingPartnerServiceId = (String) responseBody.get("tradingPartnerServiceId");

            // Extract claims array
            List<Map<String, Object>> claims = (List<Map<String, Object>>) responseBody.get("claims");
            if (claims == null || claims.isEmpty()) {
                return false;
            }

            boolean hasValidClaims = false;
            ClaimFinalStatus highestPriorityStatus = null;

            // Process each claim and track the highest priority status
            for (Map<String, Object> claim : claims) {
                Map<String, Object> claimStatus = (Map<String, Object>) claim.get("claimStatus");
                if (claimStatus != null) {
                    String statusCategoryCode = (String) claimStatus.get("statusCategoryCode");

                    boolean wasStored = processSingleClaim(claim, controlNumber, tradingPartnerServiceId,
                                                          patientPartyId, responseBody);
                    if (wasStored) {
                        hasValidClaims = true;

                        // Map to enum and track highest priority
                        ClaimFinalStatus finalStatus = ClaimFinalStatus.fromStatusCategoryCode(statusCategoryCode);
                        highestPriorityStatus = ClaimFinalStatus.getHighestPriority(highestPriorityStatus, finalStatus);
                    }
                }
            }

            // Update ClaimHeader status if we have valid claims
            if (hasValidClaims && highestPriorityStatus != null) {
                updateClaimStatus(controlNumber, highestPriorityStatus.name(), null);
            }

            return hasValidClaims;

        } catch (Exception e) {
            // Log error but don't throw - we don't want to fail the API call if history save fails
            log.error("Error saving claim status history: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Process a single claim from the claims array
     * @return true if claim was successfully stored, false otherwise
     */
    @SuppressWarnings("unchecked")
    private boolean processSingleClaim(Map<String, Object> claim, String controlNumber,
                                    String tradingPartnerServiceId, String patientPartyId,
                                    Map<String, Object> fullResponse) {
        try {
            // Extract claimStatus object (singular, not array)
            Map<String, Object> claimStatus = (Map<String, Object>) claim.get("claimStatus");
            if (claimStatus == null) {
                return false;
            }

            // Check statusCategoryCode first
            String statusCategoryCode = (String) claimStatus.get("statusCategoryCode");
            if (!isValidClaimStatus(statusCategoryCode)) {
                log.info("Skipping claim with error status: {} - {}",
                        statusCategoryCode,
                        claimStatus.get("statusCodeValue"));
                return false;  // Don't store error statuses (E prefix)
            }

            // Extract tradingPartnerClaimNumber (still needed for valid statuses)
            String tradingPartnerClaimNumber = (String) claimStatus.get("tradingPartnerClaimNumber");
            if (tradingPartnerClaimNumber == null || tradingPartnerClaimNumber.isBlank()) {
                log.warn("Valid status code {} but missing tradingPartnerClaimNumber",
                        statusCategoryCode);
                return false;
            }

            // Save this claim status
            saveClaimStatus(claimStatus, controlNumber, tradingPartnerServiceId,
                          patientPartyId, tradingPartnerClaimNumber, fullResponse);

            return true;  // Successfully stored

        } catch (Exception e) {
            log.error("Error processing single claim: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Check if the statusCategoryCode should be stored in database
     * Uses ClaimFinalStatus enum to determine validity
     * @param statusCategoryCode The status category code from API response
     * @return true if valid (A, F, or P prefixes); false for errors
     */
    private boolean isValidClaimStatus(String statusCategoryCode) {
        ClaimFinalStatus status = ClaimFinalStatus.fromStatusCategoryCode(statusCategoryCode);
        return status.isValid();
    }

    /**
     * Save a single claim status to the database
     */
    private void saveClaimStatus(Map<String, Object> claimStatus, String controlNumber,
                                String tradingPartnerServiceId, String patientPartyId,
                                String tradingPartnerClaimNumber, Map<String, Object> fullResponse) {
        try {
            // Extract fields from claimStatus
            String statusCategoryCode = (String) claimStatus.get("statusCategoryCode");
            String statusCode = (String) claimStatus.get("statusCode");
            String statusCodeValue = (String) claimStatus.get("statusCodeValue");
            String effectiveDateStr = (String) claimStatus.get("effectiveDate");
            LocalDate effectiveDate = parseDate(effectiveDateStr);

            // Check for duplicate
            Optional<ClaimStatusHistory> existing = claimStatusHistoryRepository.findExactMatch(
                controlNumber, tradingPartnerClaimNumber, statusCategoryCode, statusCode, effectiveDate
            );

            if (existing.isPresent()) {
                System.out.println("Duplicate claim status found, skipping: " + tradingPartnerClaimNumber
                                 + " - " + statusCode);
                return;
            }

            // Create new entity
            ClaimStatusHistory history = new ClaimStatusHistory();

            // Generate ID
            String id = commonService.getNextSequenceValue("CLAIM_STATUS_HISTORY_SEQ");
            history.setClaimStatusHistoryId(id);

            // Set required fields
            history.setControlNumber(controlNumber);
            history.setTradingPartnerClaimNumber(tradingPartnerClaimNumber);
            history.setPatientPartyId(patientPartyId);
            history.setTradingPartnerServiceId(tradingPartnerServiceId);

            // Set status fields
            history.setStatusCategoryCode(statusCategoryCode);
            history.setStatusCode(statusCode);
            history.setStatusCodeValue(statusCodeValue);

            history.setEffectiveDate(effectiveDate);

            // Parse dates
            String claimServiceDateStr = (String) claimStatus.get("claimServiceDate");
            history.setClaimServiceDate(parseDate(claimServiceDateStr));

            // Parse amounts
            history.setSubmittedAmount(parseBigDecimal(claimStatus.get("submittedAmount")));
            history.setAmountPaid(parseBigDecimal(claimStatus.get("amountPaid")));

            // Set tracking number
            history.setTrackingNumber((String) claimStatus.get("trackingNumber"));

            // claimId is nullable - will be linked later via reconciliation
            history.setClaimId(null);

            // Serialize JSON fields
            try {
                history.setClaimStatusJson(objectMapper.writeValueAsString(claimStatus));
            } catch (Exception e) {
                System.err.println("Error serializing claimStatus JSON: " + e.getMessage());
                history.setClaimStatusJson(null);
            }

            try {
                history.setFullResponseJson(objectMapper.writeValueAsString(fullResponse));
            } catch (Exception e) {
                System.err.println("Error serializing full response JSON: " + e.getMessage());
                history.setFullResponseJson(null);
            }

            // Save to database
            claimStatusHistoryRepository.save(history);
            System.out.println("Saved claim status history: " + tradingPartnerClaimNumber
                             + " - " + statusCode);

        } catch (Exception e) {
            System.err.println("Error saving claim status: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // -----------------------------------------------------------------------
    // Clearinghouse / Payer Reports
    // -----------------------------------------------------------------------

    private static final Map<String, String> REPORT_CATEGORY_MAP = new HashMap<>() {{
        put("CF", "CLEARINGHOUSE");
        put("UF", "CLEARINGHOUSE");
        put("FX", "CLEARINGHOUSE");
        put("CN", "PAYER_RESPONSE");
        put("SF", "PAYER_RESPONSE");
        put("X3", "PAYER_RESPONSE");
        put("SD", "PAYER_RESPONSE");
        put("R5", "PAYER_RESPONSE");
    }};

    /**
     * Step 1: Fetches the report list from /medicalnetwork/reports/v2/.
     * For each report name not yet in the database:
     *   - Saves it to CLEARINGHOUSE_REPORT.
     *   - If type is X3  → calls the 277 (Claim Status) single-report API and persists each transaction.
     *   - If type is R5  → calls the 835 (Remittance Advice) single-report API and persists each transaction.
     *
     * @return summary map: totalFetched, newlySaved, skipped, report277Processed, report835Processed
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> fetchAndStoreClearinghouseReports() {
        String token = getAuthToken();
        String reportsUrl = BASE_URL + "/medicalnetwork/reports/v2/";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response;
        try {
            response = restTemplate.exchange(reportsUrl, HttpMethod.GET, entity, Map.class);
        } catch (HttpClientErrorException ex) {
            throw new RuntimeException("Failed to fetch reports from Optum: " + ex.getStatusCode() + " - " + ex.getResponseBodyAsString());
        }

        if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
            throw new RuntimeException("Unexpected response from Optum reports API: " + response.getStatusCode());
        }

        Object reportNamesRaw = response.getBody().get("reports");
        if (!(reportNamesRaw instanceof List)) {
            throw new RuntimeException("Invalid response format: 'reports' field is missing or not a list");
        }

        List<String> reportNames = (List<String>) reportNamesRaw;

        Map<String, Object> meta = response.getBody().get("meta") instanceof Map
                ? (Map<String, Object>) response.getBody().get("meta")
                : new HashMap<>();

        String senderId        = (String) meta.getOrDefault("senderId", null);
        String applicationMode = (String) meta.getOrDefault("applicationMode", null);

        int newlySaved        = 0;
        int skipped           = 0;
        int report277Processed = 0;
        int report835Processed = 0;

        for (String reportName : reportNames) {
            if (clearinghouseReportRepository.existsByReportName(reportName)) {
                skipped++;
                continue;
            }

            String reportType     = resolveReportType(reportName);
            String reportCategory = REPORT_CATEGORY_MAP.getOrDefault(reportType, "UNKNOWN");

            ClearinghouseReport report = new ClearinghouseReport();
            String reportId = commonService.getNextSequenceValue("CLEARINGHOUSE_REPORT_SEQ");
            report.setReportId(reportId);
            report.setReportName(reportName);
            report.setReportType(reportType);
            report.setReportCategory(reportCategory);
            report.setSenderId(senderId);
            report.setApplicationMode(applicationMode);

            clearinghouseReportRepository.save(report);
            newlySaved++;

            // For X3 → 277 (Claim Status); for R5 → 835 (Remittance Advice)
            if ("X3".equals(reportType)) {
                fetchAndStoreReport277(reportName, reportId, senderId, applicationMode);
                report277Processed++;
            } else if ("R5".equals(reportType)) {
                fetchAndStoreReport835(reportName, reportId, senderId, applicationMode);
                report835Processed++;
            }
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalFetched",        reportNames.size());
        summary.put("newlySaved",          newlySaved);
        summary.put("skipped",             skipped);
        summary.put("report277Processed",  report277Processed);
        summary.put("report835Processed",  report835Processed);
        summary.put("reports",             reportNames);
        return summary;
    }

    /**
     * Step 2a: Calls /medicalnetwork/reports/v2/{filename}/277 and stores
     * each transaction from the response as a Report277Transaction row.
     */
    @SuppressWarnings("unchecked")
    private void fetchAndStoreReport277(String reportName, String reportId,
                                        String senderId, String applicationMode) {
        String token = getAuthToken();
        String url   = BASE_URL + "/medicalnetwork/reports/v2/" + reportName + "/277";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> rawResponse277;
        try {
            rawResponse277 = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        } catch (RestClientResponseException ex) {
            System.err.println("277 fetch failed for " + reportName + ": " + ex.getStatusCode());
            return;
        } catch (RestClientException ex) {
            System.err.println("277 fetch failed for " + reportName + ": " + ex.getMessage());
            return;
        }

        if (rawResponse277.getStatusCode() != HttpStatus.OK || rawResponse277.getBody() == null) {
            System.err.println("277 unexpected status for " + reportName + ": " + rawResponse277.getStatusCode());
            return;
        }

        Map<String, Object> responseBody277;
        try {
            responseBody277 = objectMapper.readValue(rawResponse277.getBody(), Map.class);
        } catch (Exception ex) {
            System.err.println("277 JSON parse failed for " + reportName + ": " + ex.getMessage());
            return;
        }

        Object txRaw = responseBody277.get("transactions");
        if (!(txRaw instanceof List)) {
            return;
        }

        List<Map<String, Object>> transactions = (List<Map<String, Object>>) txRaw;

        for (Map<String, Object> tx : transactions) {
            try {
                Report277Transaction record = new Report277Transaction();
                record.setTransactionId(commonService.getNextSequenceValue("REPORT_277_SEQ"));
                record.setReportId(reportId);
                record.setReportName(reportName);
                record.setControlNumber((String) tx.get("controlNumber"));
                record.setReferenceIdentification((String) tx.get("referenceIdentification"));
                record.setCreationDate((String) tx.get("transactionSetCreationDate"));
                record.setCreationTime((String) tx.get("transactionSetCreationTime"));

                // Extract first payer info when present
                Object payersRaw = tx.get("payers");
                if (payersRaw instanceof List) {
                    List<Map<String, Object>> payers = (List<Map<String, Object>>) payersRaw;
                    if (!payers.isEmpty()) {
                        Map<String, Object> firstPayer = payers.get(0);
                        record.setPayerOrganizationName((String) firstPayer.get("organizationName"));
                        record.setPayerIdentification((String) firstPayer.get("payerIdentification"));
                    }
                }

                record.setResponseJson(objectMapper.writeValueAsString(tx));
                record.setSenderId(senderId);
                record.setApplicationMode(applicationMode);

                report277TransactionRepository.save(record);
            } catch (Exception e) {
                System.err.println("Error storing 277 transaction for " + reportName + ": " + e.getMessage());
            }
        }
    }

    /**
     * Step 2b: Calls /medicalnetwork/reports/v2/{filename}/835 and stores
     * each transaction from the response as a Report835Transaction row.
     */
    @SuppressWarnings("unchecked")
    private void fetchAndStoreReport835(String reportName, String reportId,
                                        String senderId, String applicationMode) {
        String token = getAuthToken();
        String url   = BASE_URL + "/medicalnetwork/reports/v2/" + reportName + "/835";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> rawResponse835;
        try {
            rawResponse835 = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        } catch (RestClientResponseException ex) {
            System.err.println("835 fetch failed for " + reportName + ": " + ex.getStatusCode());
            return;
        } catch (RestClientException ex) {
            System.err.println("835 fetch failed for " + reportName + ": " + ex.getMessage());
            return;
        }

        if (rawResponse835.getStatusCode() != HttpStatus.OK || rawResponse835.getBody() == null) {
            System.err.println("835 unexpected status for " + reportName + ": " + rawResponse835.getStatusCode());
            return;
        }

        Map<String, Object> responseBody835;
        try {
            responseBody835 = objectMapper.readValue(rawResponse835.getBody(), Map.class);
        } catch (Exception ex) {
            System.err.println("835 JSON parse failed for " + reportName + ": " + ex.getMessage());
            return;
        }

        Object txRaw = responseBody835.get("transactions");
        if (!(txRaw instanceof List)) {
            return;
        }

        List<Map<String, Object>> transactions = (List<Map<String, Object>>) txRaw;

        for (Map<String, Object> tx : transactions) {
            try {
                Report835Transaction record = new Report835Transaction();
                record.setTransactionId(commonService.getNextSequenceValue("REPORT_835_SEQ"));
                record.setReportId(reportId);
                record.setReportName(reportName);
                record.setControlNumber((String) tx.get("controlNumber"));
                record.setProductionDate((String) tx.get("productionDate"));
                record.setReceiverIdentifier((String) tx.get("receiverIdentifier"));

                // paymentAndRemitReassociationDetails
                Object remitRaw = tx.get("paymentAndRemitReassociationDetails");
                if (remitRaw instanceof Map) {
                    Map<String, Object> remit = (Map<String, Object>) remitRaw;
                    record.setCheckOrEFTTraceNumber((String) remit.get("checkOrEFTTraceNumber"));
                }

                // financialInformation
                Object finRaw = tx.get("financialInformation");
                if (finRaw instanceof Map) {
                    Map<String, Object> fin = (Map<String, Object>) finRaw;
                    record.setTotalPaymentAmount((String) fin.get("totalActualProviderPaymentAmount"));
                    record.setCheckIssueOrEFTEffectiveDate((String) fin.get("checkIssueOrEFTEffectiveDate"));
                }

                // payer
                Object payerRaw = tx.get("payer");
                if (payerRaw instanceof Map) {
                    record.setPayerName((String) ((Map<String, Object>) payerRaw).get("name"));
                }

                // payee
                Object payeeRaw = tx.get("payee");
                if (payeeRaw instanceof Map) {
                    Map<String, Object> payee = (Map<String, Object>) payeeRaw;
                    record.setPayeeName((String) payee.get("name"));
                    record.setPayeeNpi((String) payee.get("npi"));
                }

                record.setResponseJson(objectMapper.writeValueAsString(tx));
                record.setSenderId(senderId);
                record.setApplicationMode(applicationMode);

                report835TransactionRepository.save(record);
            } catch (Exception e) {
                System.err.println("Error storing 835 transaction for " + reportName + ": " + e.getMessage());
            }
        }
    }

    /**
     * Derives the report type code from the file name prefix.
     * Examples: "X3000000.XX" → "X3", "R5000000.XY" → "R5", "CF12345.AB" → "CF"
     */
    private String resolveReportType(String reportName) {
        if (reportName == null || reportName.length() < 2) {
            return "UNKNOWN";
        }
        String twoChar = reportName.substring(0, 2).toUpperCase();
        if (REPORT_CATEGORY_MAP.containsKey(twoChar)) {
            return twoChar;
        }
        return twoChar;
    }

}
