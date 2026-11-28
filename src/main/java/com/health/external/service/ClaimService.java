package com.health.external.service;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.health.billing.repository.HealthCareClaimBillingRepository;
import com.health.common.repository.HealthCareVisitRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.BillingProviderRequestDTO;
import com.health.external.dto.ClaimAttachmentRequestDTO;
import com.health.external.dto.ClaimAttachmentResponseDTO;
import com.health.common.dto.ReadFileDTO;
import com.health.external.dto.ClaimBillingRequest;
import com.health.external.dto.ClaimBillingSummaryDTO;
import com.health.external.dto.ClaimBillingSummaryGetDTO;
import com.health.external.dto.ClaimDiagnosisDTO;
import com.health.external.dto.ClaimDiagnosisGetDTO;
import com.health.external.dto.ClaimHeaderGetDTO;
import com.health.external.dto.ClaimHeaderProjection;
import com.health.external.dto.ClaimProcedureDTO;
import com.health.external.dto.ClaimProcedureGetDTO;
import com.health.external.dto.ClaimRequestDTO;
import com.health.external.dto.ClaimSaveResponseDTO;
import com.health.external.dto.CombinedClaimInfoDTO;
import com.health.external.dto.InsuranceInformationResponceDTO;
import com.health.external.dto.PersonAddressDTO;
import com.health.external.dto.ResponseDTO;
import com.health.external.dto.VisitIdProjection;
import com.health.external.dto.ClaimServiceTypesDTO;
import com.health.external.dto.ClaimPlaceOfServiceCodeDTO;
import com.health.external.dto.ClaimStatusHistoryDTO;
import com.health.external.repository.ClaimAttachmentRepository;
import com.health.patient.repository.PatientRepository;
import com.health.model.entity.Patient;
import com.health.external.repository.ClaimBillingSummaryRepository;
import com.health.external.repository.ClaimDiagnosisRepository;
import com.health.external.repository.ClaimErrorRepository;
import com.health.external.repository.ClaimHeaderRepository;
import com.health.external.repository.ClaimProcedureRepository;
import com.health.external.repository.ClaimServiceTypesRepository;
import com.health.external.repository.ClaimPlaceOfServiceCodeRepository;
import com.health.external.repository.ClaimStatusHistoryRepository;
import com.health.common.service.MongoDBService;
import com.health.model.entity.ClaimAttachment;
import com.health.medicalrecord.dto.HealthCareDiagnosisResponseDTO;
import com.health.medicalrecord.service.HealthCareDiagnosisService;
import com.health.medicalrecord.service.HealthCareProcedureService;
import com.health.model.entity.ClaimBillingSummary;
import com.health.model.entity.ClaimDiagnosis;
import com.health.model.entity.ClaimHeader;
import com.health.model.entity.ClaimProcedure;
import com.health.model.entity.ClaimServiceTypes;
import com.health.model.entity.ClaimPlaceOfServiceCode;
import com.health.model.entity.ClaimStatusHistory;
import com.health.settings.service.SettingsService;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;
import org.springframework.web.client.RestTemplate;


@Service
@RequiredArgsConstructor
public class ClaimService {
   
    private final PersonRepository personRepository;
    private final CommonService commonService;
    private final BillingProviderService billingProviderService;
    private final HealthCareVisitRepository healthCareVisitRepository;
    private final HealthCareDiagnosisService healthCareDiagnosisService;
    private final HealthCareProcedureService healthCareProcedureService;
    private final InsuranceInformationService insuranceInformationService;
    private final RcmExternalService rcmExternalService;

    private final ClaimHeaderRepository claimHeaderRepo;
    private final ClaimDiagnosisRepository claimDiagnosisRepo;
    private final SettingsService settingsService;
    private final ClaimHeaderRepository claimHeaderRepository;
    private final ClaimProcedureRepository claimProcedureRepo;
    private final ClaimBillingSummaryRepository claimBillingSummaryRepo;
    private final ClaimErrorRepository claimErrorRepo;
    private final HealthCareClaimBillingRepository healthCareClaimBillingRepository;
    private final ClaimServiceTypesRepository claimServiceTypesRepository;
    private final ClaimPlaceOfServiceCodeRepository claimPlaceOfServiceCodeRepository;
    private final RestTemplate restTemplate;
    private final ClaimAttachmentRepository claimAttachmentRepository;
    private final MongoDBService mongoDBService;
    private final ClaimStatusHistoryRepository claimStatusHistoryRepo;
    private final PatientRepository patientRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();


    public PersonAddressDTO getPersonWithAddress(String partyId) {
        return personRepository.findPersonWithAddress(partyId);
    }

    public ResponseEntity<BillingProviderRequestDTO> getProviderInformationWithAddress() {
        return ResponseEntity.ok(billingProviderService.getBillingProvider());
    }

    public List<Map<String, Object>> getVisitIds(String patientPartyId,String claimId, Date fromDate, Date toDate) {

        List<VisitIdProjection> visits = healthCareVisitRepository.findVisitIdsByPatientAndDateRange(patientPartyId,
                fromDate, toDate);
        List<Map<String, Object>> claimsVisitData = new ArrayList<>();

        // Storage for per-visit data (LinkedHashMap preserves visit order)
        Map<String, VisitIdProjection> visitProjections = new LinkedHashMap<>();
        Map<String, List<HealthCareDiagnosisResponseDTO>> perVisitDiagnoses = new LinkedHashMap<>();
        Map<String, List<Map<String, Object>>> perVisitProcedures = new LinkedHashMap<>();

        // Global winner maps: compositeKey -> visitId of the winner
        Map<String, String> diagnosisGlobalData    = new HashMap<>();
        Map<String, String> diagnosisGlobalTimestamp = new HashMap<>();
        Map<String, String> procedureGlobalData    = new HashMap<>();
        Map<String, String> procedureGlobalTimestamp = new HashMap<>();

        // Pass 1 — Fetch, within-visit deduplicate, track global winners
        for (VisitIdProjection visit : visits) {
            String visitId = visit.getHealthCareVisitId();
            visitProjections.put(visitId, visit);

            // --- Diagnoses ---
            List<HealthCareDiagnosisResponseDTO> diagnosisList = healthCareDiagnosisService.getDiagnosisByVisit(visitId);
            List<HealthCareDiagnosisResponseDTO> localDiagnoses = java.util.Collections.emptyList();
            if (diagnosisList != null && !diagnosisList.isEmpty()) {
                List<HealthCareDiagnosisResponseDTO> icd10List = diagnosisList.stream()
                        .filter(d -> "ICD_10".equals(d.getCodeType()))
                        .collect(Collectors.toList());
                localDiagnoses = deduplicateByCodeAndType(
                        icd10List,
                        HealthCareDiagnosisResponseDTO::getCode,
                        HealthCareDiagnosisResponseDTO::getCodeType,
                        d -> getTimestampForComparison(d.getLastUpdatedStamp(), d.getCreatedStamp()));

                for (HealthCareDiagnosisResponseDTO d : localDiagnoses) {
                    String code = d.getCode();
                    String codeType = d.getCodeType();
                    if (code != null && codeType != null) {
                        String key = codeType + ":" + code;
                        String ts  = getTimestampForComparison(d.getLastUpdatedStamp(), d.getCreatedStamp());
                        if (!diagnosisGlobalData.containsKey(key)
                                || isMoreRecent(ts, diagnosisGlobalTimestamp.get(key))) {
                            diagnosisGlobalData.put(key, visitId);
                            diagnosisGlobalTimestamp.put(key, ts);
                        }
                    }
                }
            }
            perVisitDiagnoses.put(visitId, localDiagnoses);

            // --- Procedures ---
            ResponseEntity<List<Map<String, Object>>> procedureResponse =
                    healthCareProcedureService.getProcedureList(visitId);
            List<Map<String, Object>> procedureList = procedureResponse.getBody();
            List<Map<String, Object>> localProcedures = java.util.Collections.emptyList();
            if (procedureList != null && !procedureList.isEmpty()) {
                List<Map<String, Object>> filteredList = procedureList.stream()
                        .filter(p -> {
                            String ct = (String) p.get("codeType");
                            return "CPT".equals(ct) || "HCPCS".equals(ct);
                        })
                        .collect(Collectors.toList());
                localProcedures = deduplicateByCodeAndType(
                        filteredList,
                        p -> (String) p.get("codeId"),
                        p -> (String) p.get("codeType"),
                        p -> getTimestampForComparison(
                                (String) p.get("lastUpdatedStamp"),
                                (String) p.get("createdStamp")));

                for (Map<String, Object> p : localProcedures) {
                    String codeId   = (String) p.get("codeId");
                    String codeType = (String) p.get("codeType");
                    if (codeId != null && codeType != null) {
                        String key = codeType + ":" + codeId;
                        String ts  = getTimestampForComparison(
                                (String) p.get("lastUpdatedStamp"), (String) p.get("createdStamp"));
                        if (!procedureGlobalData.containsKey(key)
                                || isMoreRecent(ts, procedureGlobalTimestamp.get(key))) {
                            procedureGlobalData.put(key, visitId);
                            procedureGlobalTimestamp.put(key, ts);
                        }
                    }
                }
            }
            perVisitProcedures.put(visitId, localProcedures);
        }

        // Pass 2 — Build response keeping only globally-winning entries per visit
        for (VisitIdProjection visit : visits) {
            String visitId = visit.getHealthCareVisitId();
            Map<String, Object> ehrModules = new HashMap<>();
            ehrModules.put("partyId",           visit.getPartyId());
            ehrModules.put("doctorPartyId",     visit.getDoctorPartyId());
            ehrModules.put("createdOn",         visit.getCreatedDate());
            ehrModules.put("healthCareVisitId", visitId);

            // Fetch claim-linked codes for this visit (claimId + visitId)
            List<String> claimDiagnosisCodes = (claimId != null && !claimId.isBlank())
                    ? claimDiagnosisRepo.findDiagnosisCodesByClaimIdAndVisitId(claimId, visitId)
                    : java.util.Collections.emptyList();
            List<String> claimProcedureCodes = (claimId != null && !claimId.isBlank())
                    ? claimProcedureRepo.findProcedureCodesByClaimIdAndVisitId(claimId, visitId)
                    : java.util.Collections.emptyList();

            // Diagnoses: keep only entries where this visit is the global winner
            List<HealthCareDiagnosisResponseDTO> globalDiagnoses =
                    perVisitDiagnoses.get(visitId).stream()
                            .filter(d -> {
                                String code = d.getCode();
                                String codeType = d.getCodeType();
                                if (code == null || codeType == null) return true;
                                return visitId.equals(diagnosisGlobalData.get(codeType + ":" + code));
                            })
                            .collect(Collectors.toList());
            if (!globalDiagnoses.isEmpty()) {
                Map<String, Object> diagnosisMap = new HashMap<>();
                for (int i = 0; i < globalDiagnoses.size(); i++) {
                    HealthCareDiagnosisResponseDTO d = globalDiagnoses.get(i);
                    @SuppressWarnings("unchecked")
                    Map<String, Object> entry = objectMapper.convertValue(d, Map.class);
                    if (claimId != null && !claimId.isBlank()) {
                        entry.put("editStatus", claimDiagnosisCodes.contains(d.getCode()));
                    }
                    diagnosisMap.put(String.valueOf(i), entry);
                }
                ehrModules.put("problems", diagnosisMap);
            }

            // Procedures: keep only entries where this visit is the global winner
            List<Map<String, Object>> globalProcedures =
                    perVisitProcedures.get(visitId).stream()
                            .filter(p -> {
                                String codeId   = (String) p.get("codeId");
                                String codeType = (String) p.get("codeType");
                                if (codeId == null || codeType == null) return true;
                                return visitId.equals(procedureGlobalData.get(codeType + ":" + codeId));
                            })
                            .collect(Collectors.toList());
            if (!globalProcedures.isEmpty()) {
                Map<String, Object> procedureMap = new HashMap<>();
                for (int i = 0; i < globalProcedures.size(); i++) {
                    Map<String, Object> entry = new HashMap<>(globalProcedures.get(i));
                    if (claimId != null && !claimId.isBlank()) {
                        String codeId = (String) entry.get("codeId");
                        entry.put("editStatus", claimProcedureCodes.contains(codeId));
                    }
                    procedureMap.put(String.valueOf(i), entry);
                }
                ehrModules.put("procedure", procedureMap);
            }

            // Visit-level edits flag: true if any problem or procedure code matched the claim
            if (claimId != null && !claimId.isBlank()) {
                boolean edits = !claimDiagnosisCodes.isEmpty() || !claimProcedureCodes.isEmpty();
                ehrModules.put("edits", edits);
            }

            claimsVisitData.add(ehrModules);
        }

        return claimsVisitData;
    }

    /**
     * Generic deduplication method for both problems and procedures.
     * Removes duplicates based on code and codeType, keeping the most recent entry.
     *
     * @param items - List of items to deduplicate
     * @param codeExtractor - Function to extract code from item
     * @param codeTypeExtractor - Function to extract codeType from item
     * @param timestampExtractor - Function to extract timestamp for comparison
     * @return List of deduplicated items
     */
    private <T> List<T> deduplicateByCodeAndType(
            List<T> items,
            Function<T, String> codeExtractor,
            Function<T, String> codeTypeExtractor,
            Function<T, String> timestampExtractor) {

        if (items == null || items.isEmpty()) {
            return items;
        }

        // Use LinkedHashMap to maintain insertion order while deduplicating
        Map<String, T> deduplicatedMap = new LinkedHashMap<>();

        for (T item : items) {
            String code = codeExtractor.apply(item);
            String codeType = codeTypeExtractor.apply(item);

            // Skip if code or codeType is null (treat as unique)
            if (code == null || codeType == null) {
                // Generate a unique key for null values to avoid collisions
                String uniqueKey = "null_" + System.nanoTime();
                deduplicatedMap.put(uniqueKey, item);
                continue;
            }

            // Create composite key: codeType:code
            String compositeKey = codeType + ":" + code;

            // If key doesn't exist, add it
            if (!deduplicatedMap.containsKey(compositeKey)) {
                deduplicatedMap.put(compositeKey, item);
            } else {
                // If key exists, compare timestamps and keep the most recent
                T existingItem = deduplicatedMap.get(compositeKey);
                String existingTimestamp = timestampExtractor.apply(existingItem);
                String newTimestamp = timestampExtractor.apply(item);

                if (isMoreRecent(newTimestamp, existingTimestamp)) {
                    deduplicatedMap.put(compositeKey, item);
                }
            }
        }

        return new ArrayList<>(deduplicatedMap.values());
    }

    /**
     * Extracts timestamp for comparison, prioritizing lastUpdatedStamp over createdStamp.
     *
     * @param lastUpdatedStamp - Last updated timestamp
     * @param createdStamp - Created timestamp
     * @return The timestamp to use for comparison
     */
    private String getTimestampForComparison(String lastUpdatedStamp, String createdStamp) {
        if (!Utils.isEmpty(lastUpdatedStamp)) {
            return lastUpdatedStamp;
        }
        return createdStamp;
    }

    /**
     * Compares two timestamp strings to determine if newTimestamp is more recent than existingTimestamp.
     *
     * @param newTimestamp - The new timestamp to compare
     * @param existingTimestamp - The existing timestamp to compare against
     * @return true if newTimestamp is more recent, false otherwise
     */
    private boolean isMoreRecent(String newTimestamp, String existingTimestamp) {
        // If either timestamp is null or empty, keep the first occurrence (return false)
        if (Utils.isEmpty(newTimestamp) || Utils.isEmpty(existingTimestamp)) {
            return false;
        }

        try {
            // Parse timestamps using the expected format
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime newDateTime = LocalDateTime.parse(newTimestamp, formatter);
            LocalDateTime existingDateTime = LocalDateTime.parse(existingTimestamp, formatter);

            return newDateTime.isAfter(existingDateTime);
        } catch (Exception e) {
            // If parsing fails, fall back to string comparison
            // Return false for equal timestamps to keep first occurrence
            return newTimestamp.compareTo(existingTimestamp) > 0;
        }
    }


    public ClaimSaveResponseDTO saveAndUpdateClaim(ClaimRequestDTO dto) throws ParseException {
    	String vendorClaimId = dto.getClaimHeader().getClaimId();

    	if(Utils.isEmpty(vendorClaimId))
    	{
    		return saveClaim(dto);
    	}
    	else {
    		String updatedClaimId = updateClaim(dto.getClaimHeader().getClaimId(), dto);
    		// Retrieve patient control number for response
    		Optional<ClaimHeader> claimOpt = claimHeaderRepo.findById(updatedClaimId);
    		String pcn = claimOpt.map(ClaimHeader::getPatientControlNumber).orElse(null);
    		return new ClaimSaveResponseDTO(updatedClaimId, pcn);
    	}

    	/*
    	if(dto.getSendRequest().equals("SEND_CLAIMS")) {
    		vendorClaimId = rcmExternalService.sendClaimsJson(vendorClaimId,dto);
    	}
    	*/

    }

    @Transactional
    public ClaimSaveResponseDTO saveClaim(ClaimRequestDTO dto) throws ParseException {

        ClaimHeader header = new ClaimHeader();
        String claimId = commonService.getNextSequenceValue("CLAIM_ID");
        header.setClaimId(claimId);
        header.setPatientId(dto.getClaimHeader().getPatientId());

        // Get patient and manage patient control number
        String patientId = dto.getClaimHeader().getPatientId();
        Optional<Patient> patientOpt = patientRepository.findByPartyId(patientId);

        String patientControlNumber;

        if (patientOpt.isPresent()) {
            Patient patient = patientOpt.get();

            if (Utils.isEmpty(patient.getPatientControlNumber())) {
                // Generate new control number if null
                patientControlNumber = "75H" + commonService.getNextSequenceValue("PATIENT_CONTROL_NUMBER");
                patient.setPatientControlNumber(patientControlNumber);
                patientRepository.save(patient);
            } else {
                // Use existing control number
                patientControlNumber = patient.getPatientControlNumber();
            }

            // Set on claim header
            header.setPatientControlNumber(patientControlNumber);
        } else {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,
                                      "Patient not found: " + patientId);
        }

        header.setProviderId(CurrentUserUtils.getPartyId());
        header.setHealthProgram(dto.getClaimHeader().getHealthProgram());
        header.setInsuranceIdNumber(dto.getClaimHeader().getInsuranceIdNumber());
        header.setRelationshipToInsured(dto.getClaimHeader().getRelationshipToInsured());
       
        header.setPaymentResponsibilityLevelCode(dto.getClaimHeader().getPaymentResponsibilityLevelCode());
        header.setClaimFilingCode(dto.getClaimHeader().getClaimFilingCode());
        header.setBenefitsAssignmentCertificationIndicator(dto.getClaimHeader().getBenefitsAssignmentCertificationIndicator());
        header.setPlanParticipationCode(dto.getClaimHeader().getPlanParticipationCode());
        header.setReleaseInformationCode(dto.getClaimHeader().getReleaseInformationCode());

        // Map payer information from primaryInsuranceInfo with fallback to claimHeader
        if (dto.getPrimaryInsuranceInfo() != null) {
            header.setPayerId(dto.getPrimaryInsuranceInfo().getPayerId());
            header.setPayerName(dto.getPrimaryInsuranceInfo().getPayerIdName());
        } else {
            header.setPayerId(dto.getClaimHeader().getPayerId());
            header.setPayerName(dto.getClaimHeader().getPayerName());
        }

        header.setClaimStatus("Drafts");
        claimHeaderRepo.save(header);

        if (dto.getDiagnoses() != null) {
            for (ClaimDiagnosisDTO diagDTO : dto.getDiagnoses()) {
                ClaimDiagnosis diag = new ClaimDiagnosis();
                String claimDiagId = commonService.getNextSequenceValue("CLAIM_DIAG_ID");
                diag.setHealthCareVisitId(diagDTO.getHealthCareVisitId());
                diag.setClaimDiagId(claimDiagId);
                diag.setDiagnosisCode(diagDTO.getDiagnosisCode());
                diag.setDiagnosisTypeCode(diagDTO.getDiagnosisTypeCode());
                diag.setDiagnosisDescription(diagDTO.getDiagnosisDescription());
                diag.setPosition(diagDTO.getPosition());
                DateTimeFormatter visitFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate diagVisitStart = null;
                LocalDate diagVisitEnd = null;
                if (!Utils.isEmpty(diagDTO.getVisitStartDate())) {
                    diagVisitStart = LocalDate.parse(diagDTO.getVisitStartDate(), visitFormatter);
                }
                if (!Utils.isEmpty(diagDTO.getVisitEndDate())) {
                    diagVisitEnd = LocalDate.parse(diagDTO.getVisitEndDate(), visitFormatter);
                }
                diag.setVisitStartDate(diagVisitStart);
                diag.setVisitEndDate(diagVisitEnd);
                diag.setClaimHeader(header);
                claimDiagnosisRepo.save(diag);
            }
        }

        if (dto.getProcedures() != null) {
            for (ClaimProcedureDTO procDTO : dto.getProcedures()) {
                ClaimProcedure proc = new ClaimProcedure();

                String claimProcId = commonService.getNextSequenceValue("CLAIM_PROC_ID");
                proc.setClaimProcId(claimProcId);
                proc.setHealthCareVisitId(procDTO.getHealthCareVisitId());
                proc.setProcedureCode(procDTO.getProcedureCode());
                proc.setProcedureDescription(procDTO.getProcedureDescription());
                proc.setMeasurementUnit(procDTO.getMeasurementUnit());
                proc.setServiceUnitCount(procDTO.getServiceUnitCount());
                proc.setCharges(procDTO.getCharges());
                proc.setDiagnosisPointers(String.join(",", procDTO.getDiagnosisPointers()));
                proc.setPlaceOfServiceCode(procDTO.getPlaceOfServiceCode());

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate serviceStartDate = LocalDate.parse(procDTO.getServiceStartDate(), formatter);
                proc.setServiceStartDate(serviceStartDate);

                LocalDate serviceEndDate = LocalDate.parse(procDTO.getServiceEndDate(), formatter);
                proc.setServiceEndDate(serviceEndDate);

                LocalDate procVisitStart = null;
                LocalDate procVisitEnd = null;
                if (!Utils.isEmpty(procDTO.getVisitStartDate())) {
                    procVisitStart = LocalDate.parse(procDTO.getVisitStartDate(), formatter);
                }
                if (!Utils.isEmpty(procDTO.getVisitEndDate())) {
                    procVisitEnd = LocalDate.parse(procDTO.getVisitEndDate(), formatter);
                }
                proc.setVisitStartDate(procVisitStart);
                proc.setVisitEndDate(procVisitEnd);
                proc.setClaimHeader(header);

                claimProcedureRepo.save(proc);
            }
        }

        // Save Authorization
//        if (dto.getAuthorization() != null) {
//            ClaimAuthorization auth = new ClaimAuthorization();
//            auth.setAuthNumber(dto.getAuthorization().getAuthNumber());
//            auth.setStartDate(dto.getAuthorization().getStartDate());
//            auth.setEndDate(dto.getAuthorization().getEndDate());
//            auth.setClaimHeader(header);
//            claimAuthorizationRepo.save(auth);
//        }

        
        if (dto.getBillingSummary() != null) {
            ClaimBillingSummaryDTO summaryDTO = dto.getBillingSummary();
            ClaimBillingSummary billing = new ClaimBillingSummary();
            billing.setClaimId(header.getClaimId());
            billing.setProviderId(CurrentUserUtils.getPartyId());
            billing.setCopay(summaryDTO.getCopay());
            billing.setDeductible(summaryDTO.getDeductible());
            billing.setCoinsurance(summaryDTO.getCoinsurance());
            billing.setTotalPaid(summaryDTO.getTotalPaid());
            billing.setTotalCharges(summaryDTO.getTotalCharges());

            claimBillingSummaryRepo.save(billing);
        }
        return new ClaimSaveResponseDTO(claimId, patientControlNumber);
    }
    
    public Page<ClaimHeaderProjection> getClaims(String patientPartyId, String providerId, Pageable pageable) {
        if (providerId == null || providerId.isBlank()) {
            providerId = CurrentUserUtils.getPartyId();
        }

        return claimHeaderRepository.findClaimsByPatientOrProvider(patientPartyId, providerId, pageable);
    }

    @Transactional
    public ResponseEntity<Object> deleteClaimById(String claimId) {
        
        Optional<ClaimHeader> optionalHeader = claimHeaderRepo.findById(claimId);
        if (!optionalHeader.isPresent()) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Claim with ID " + claimId + " not found");
        }

        claimProcedureRepo.deleteByClaimId(claimId);
        claimDiagnosisRepo.deleteByClaimId(claimId);
        claimBillingSummaryRepo.deleteByClaimId(claimId);

        // claimAuthorizationRepo.deleteByClaimHeader(header);

        claimHeaderRepo.deleteById(claimId);

        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));

    }
    
    @Transactional
    public String updateClaim(String claimId, ClaimRequestDTO dto) throws ParseException {

        ClaimHeader header = claimHeaderRepo.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found for id: " + claimId));

//        header.setPatientId(dto.getClaimHeader().getPatientId());
//        header.setProviderId(CurrentUserUtils.getPartyId());
//        header.setHealthProgram(dto.getClaimHeader().getHealthProgram());
//        header.setInsuranceIdNumber(dto.getClaimHeader().getInsuranceIdNumber());
//        header.setRelationshipToInsured(dto.getClaimHeader().getRelationshipToInsured());
//        header.setClaimStatus("Draft");
//        header.setUpdatedDate(Utils.getSQLTimestamp());
//        claimHeaderRepo.save(header);
        
        header.setPaymentResponsibilityLevelCode(dto.getClaimHeader().getPaymentResponsibilityLevelCode());
        header.setClaimFilingCode(dto.getClaimHeader().getClaimFilingCode());
        header.setBenefitsAssignmentCertificationIndicator(dto.getClaimHeader().getBenefitsAssignmentCertificationIndicator());
        header.setPlanParticipationCode(dto.getClaimHeader().getPlanParticipationCode());
        header.setReleaseInformationCode(dto.getClaimHeader().getReleaseInformationCode());
        claimHeaderRepo.save(header);

        claimDiagnosisRepo.deleteByClaimId(claimId);
        if (dto.getDiagnoses() != null) {
            for (ClaimDiagnosisDTO diagDTO : dto.getDiagnoses()) {
                ClaimDiagnosis diag = new ClaimDiagnosis();
                diag.setClaimDiagId(commonService.getNextSequenceValue("CLAIM_DIAG_ID"));
                diag.setHealthCareVisitId(diagDTO.getHealthCareVisitId());
                diag.setDiagnosisCode(diagDTO.getDiagnosisCode());
                diag.setDiagnosisTypeCode(diagDTO.getDiagnosisTypeCode());
                diag.setDiagnosisDescription(diagDTO.getDiagnosisDescription());
                diag.setPosition(diagDTO.getPosition());
                DateTimeFormatter visitFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate diagVisitStart = null;
                LocalDate diagVisitEnd = null;
                if (!Utils.isEmpty(diagDTO.getVisitStartDate())) {
                    diagVisitStart = LocalDate.parse(diagDTO.getVisitStartDate(), visitFormatter);
                }
                if (!Utils.isEmpty(diagDTO.getVisitEndDate())) {
                    diagVisitEnd = LocalDate.parse(diagDTO.getVisitEndDate(), visitFormatter);
                }
                diag.setVisitStartDate(diagVisitStart);
                diag.setVisitEndDate(diagVisitEnd);
                diag.setClaimHeader(header);
                claimDiagnosisRepo.save(diag);
            }
        }

        claimProcedureRepo.deleteByClaimId(claimId);
        if (dto.getProcedures() != null) {
            for (ClaimProcedureDTO procDTO : dto.getProcedures()) {
                ClaimProcedure proc = new ClaimProcedure();
                proc.setClaimProcId(commonService.getNextSequenceValue("CLAIM_PROC_ID"));
                proc.setHealthCareVisitId(procDTO.getHealthCareVisitId());
                proc.setProcedureCode(procDTO.getProcedureCode());
                proc.setProcedureDescription(procDTO.getProcedureDescription());
                proc.setMeasurementUnit(procDTO.getMeasurementUnit());
                proc.setServiceUnitCount(procDTO.getServiceUnitCount());
                proc.setCharges(procDTO.getCharges());
                proc.setDiagnosisPointers(String.join(",", procDTO.getDiagnosisPointers()));
                proc.setPlaceOfServiceCode(procDTO.getPlaceOfServiceCode());

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate serviceStartDate = LocalDate.parse(procDTO.getServiceStartDate(), formatter);
                proc.setServiceStartDate(serviceStartDate);

                LocalDate serviceEndDate = LocalDate.parse(procDTO.getServiceEndDate(), formatter);
                proc.setServiceEndDate(serviceEndDate);

                LocalDate procVisitStart = null;
                LocalDate procVisitEnd = null;
                if (!Utils.isEmpty(procDTO.getVisitStartDate())) {
                    procVisitStart = LocalDate.parse(procDTO.getVisitStartDate(), formatter);
                }
                if (!Utils.isEmpty(procDTO.getVisitEndDate())) {
                    procVisitEnd = LocalDate.parse(procDTO.getVisitEndDate(), formatter);
                }
                proc.setVisitStartDate(procVisitStart);
                proc.setVisitEndDate(procVisitEnd);
                proc.setClaimHeader(header);
                claimProcedureRepo.save(proc);
            }
        }

        if (dto.getBillingSummary() != null) {
            claimBillingSummaryRepo.deleteByClaimId(claimId);

            ClaimBillingSummaryDTO summaryDTO = dto.getBillingSummary();
            ClaimBillingSummary billing = new ClaimBillingSummary();
            billing.setClaimId(claimId);
            billing.setProviderId(CurrentUserUtils.getPartyId());
            billing.setCopay(summaryDTO.getCopay());
            billing.setDeductible(summaryDTO.getDeductible());
            billing.setCoinsurance(summaryDTO.getCoinsurance());
            billing.setTotalPaid(summaryDTO.getTotalPaid());
            billing.setTotalCharges(summaryDTO.getTotalCharges());

            claimBillingSummaryRepo.save(billing);
        }
        
        return claimId;
    }
    
    public String getPatientIdByClaimId(String claimId) {
        return claimHeaderRepository.findPatientIdByClaimId(claimId);
    }
    
    public String getProviderIdByClaimId(String claimId) {
        return claimHeaderRepository.findProviderIdByClaimId(claimId);
    }
    
    public List<ClaimDiagnosisGetDTO> getDiagnosesByClaimId(String claimId) {
        return claimDiagnosisRepo.getDiagnosesByClaimId(claimId);
    }

    public ClaimHeaderGetDTO getClaimHeaderByClaimId(String claimId) {
        ClaimHeaderGetDTO claimHeader = claimHeaderRepository.getClaimHeaderByClaimId(claimId);
        if (claimHeader == null) {
            throw new GlobalException(ResponseMessage.NOT_FOUND, "Claim header not found for claim ID: " + claimId);
        }
        return claimHeader;
    }

    public List<ClaimProcedureGetDTO> getClaimProcedures(String claimId) {
        List<Object[]> rawList = claimProcedureRepo.findRawByClaimId(claimId);

        return rawList.stream().map(row -> {
            String procedureCode = (String) row[0];
            String procedureDescription = (String) row[1];
            String measurementUnit = (String) row[2];
            String serviceUnitCount = (String) row[3];
            BigDecimal charges = (BigDecimal) row[4];
            String diagnosisPointers = (String) row[5];
            String placeOfServiceCode = (String) row[6];
            String serviceStartDate = row[5] != null ? row[7].toString() : null;
            String serviceEndDate = row[6] != null ? row[8].toString() : null;
            String healthCareVisitId = (String) row[9];
            String visitStartDate = row[10] != null ? row[10].toString() : null;
            String visitEndDate = row[11] != null ? row[11].toString() : null;

            String name = claimPlaceOfServiceCodeRepository.findNameByServiceCode(placeOfServiceCode);

            String serviceCodeDescription = placeOfServiceCode + " " + name;

            return new ClaimProcedureGetDTO(
                procedureCode,
                procedureDescription,
                measurementUnit,
                serviceUnitCount,
                charges,
                diagnosisPointers,
                placeOfServiceCode,
                serviceCodeDescription,
                serviceStartDate,
                serviceEndDate,
                healthCareVisitId,
                visitStartDate,
                visitEndDate
            );
        }).toList();
    }

    public ClaimBillingSummaryGetDTO getBillingSummary(String claimId) {
        ClaimBillingSummary entity = claimBillingSummaryRepo.findByClaimId(claimId);
        if (entity == null) {
            return null;
        }

        ClaimBillingSummaryGetDTO dto = new ClaimBillingSummaryGetDTO();
        dto.setClaimId(entity.getClaimId());
        dto.setProviderId(entity.getProviderId());
        dto.setCopay(entity.getCopay());
        dto.setDeductible(entity.getDeductible());
        dto.setCoinsurance(entity.getCoinsurance());
        dto.setTotalPaid(entity.getTotalPaid());
        dto.setTotalCharges(entity.getTotalCharges());

        return dto;
    }

    
    @Transactional
    public void savePhysicianSignature(MultipartFile insuredImage) {
       
        if (Utils.isEmpty(insuredImage)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Physician Image is required.");
        }
        
        settingsService.saveImage(insuredImage, AppConstants.PHYSICIAN_SIGNATURE, CurrentUserUtils.getParentId());
    }
    
    
    @Transactional
    public Map<String, Object> saveClaimAttachment(MultipartFile attachment, ClaimAttachmentRequestDTO request) {

        if (Utils.isEmpty(attachment)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Claim attachment is required.");
        }

        String claimAttachmentId = null;
        String dataSourceId = null;

        try {
            
            claimAttachmentId = commonService.getNextSequenceValue("CLAIM_ATTACHMENT_ID");
            dataSourceId = commonService.getNextSequenceValue("CLAIM_DATA_SOURCE_ID");
           
            mongoDBService.uploadFileOptimized(AppConstants.MONGO_DB_CLAIM_ATTCHEMENT, dataSourceId, attachment);
          
            ClaimAttachment claimAttachment = new ClaimAttachment();
            claimAttachment.setClaimAttachmentId(claimAttachmentId);
            claimAttachment.setDataSourceId(dataSourceId);
            claimAttachment.setAttachmentName(attachment.getOriginalFilename());
            claimAttachment.setAttachmentStatus("SUBMITTED");
            claimAttachment.setPartyIdFrom(CurrentUserUtils.getParentId());
            claimAttachment.setPartyIdTo(request.getSubscriber().getMemberId());
            claimAttachment.setClaimId(request.getControlNumber());
            claimAttachment.setUpdatedStamp(Utils.getSQLTimestamp());

            // Auto-populate claimInformation fields from DB using controlNumber as claimId
            String claimId = request.getControlNumber();
            if (request.getClaimInformation() != null) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");

                String patientControlNumber = claimHeaderRepository.findPatientControlNumberByClaimId(claimId);
                request.getClaimInformation().setPatientControlNumber(patientControlNumber);

                // Fix: use SERVICE_END_DATE for end so that beginClaimServiceDate < endClaimServiceDate
                LocalDate earliest = claimProcedureRepo.findEarliestServiceStartDateByClaimId(claimId);
                LocalDate latest = claimProcedureRepo.findLatestServiceEndDateByClaimId(claimId);
                request.getClaimInformation().setBeginClaimServiceDate(earliest != null ? earliest.format(fmt) : null);
                request.getClaimInformation().setEndClaimServiceDate(latest != null ? latest.format(fmt) : null);

                java.sql.Timestamp createdStamp = claimHeaderRepository.findCreatedStampByClaimId(claimId);
                if (createdStamp != null && request.getClaimInformation().getServiceLines() != null) {
                    String submissionDate = createdStamp.toLocalDateTime().toLocalDate().format(fmt);
                    request.getClaimInformation().getServiceLines().forEach(line -> {
                        // Fix: populate payerClaimControlNumber when blank (at least one TRN field must be set)
                        if (Utils.isEmpty(line.getPayerClaimControlNumber())) {
                            line.setPayerClaimControlNumber(patientControlNumber);
                        }
                        if (line.getServiceLineDateInformation() != null) {
                            line.getServiceLineDateInformation().setSubmissionDate(submissionDate);
                        }
                    });
                }
            }

            // Fix: faxNumber must not be blank — set to null when empty
            if (request.getProvider() != null && Utils.isEmpty(request.getProvider().getFaxNumber())) {
                request.getProvider().setFaxNumber(null);
            }

            Map<String, Object> apiResponse = rcmExternalService.submitClaimAttachment(attachment, request);

            if (apiResponse != null && "VALIDATION_ERRORS".equals(apiResponse.get("status"))) {
                // Roll back the MongoDB upload — attachment was rejected by payer, don't persist it
                if (dataSourceId != null) {
                    try {
                        mongoDBService.deleteFile(AppConstants.MONGO_DB_CLAIM_ATTCHEMENT, dataSourceId);
                    } catch (Exception rollbackEx) {
                    }
                }
                return apiResponse;   // Errors already saved to DB in RcmExternalService; return directly
            }

            String traceId = null;
            if (apiResponse != null && apiResponse.containsKey("attachmentId")) {
                String fullAttachmentId = (String) apiResponse.get("attachmentId");                
                if (fullAttachmentId != null && fullAttachmentId.contains("_")) {
                    traceId = fullAttachmentId.split("_")[0];
                } else {
                    traceId = fullAttachmentId;
                }
            }

            if (traceId == null) {
                throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR, "Failed to get traceId from attachment API");
            }

            claimAttachment.setTraceId(traceId);
            claimAttachmentRepository.save(claimAttachment);
            
            Map<String, Object> result = new HashMap<>();
            result.put("claimAttachmentId", claimAttachmentId);
            result.put("traceId", traceId);
            return result;

        } catch (GlobalException e) {
            if (dataSourceId != null) {
                try {
                    mongoDBService.deleteFile(AppConstants.MONGO_DB_CLAIM_ATTCHEMENT, dataSourceId);
                } catch (Exception rollbackEx) {
                }
            }
            throw e;
        } catch (Exception e) {
            if (dataSourceId != null) {
                try {
                    mongoDBService.deleteFile(AppConstants.MONGO_DB_CLAIM_ATTCHEMENT, dataSourceId);
                } catch (Exception rollbackEx) {
                }
            }
            throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR,
                "Failed to save claim attachment: " + e.getMessage());
        }
    }

    public Map<String, Object> updateAttachmentStatus(String claimAttachmentId) {
       
        ClaimAttachment claimAttachment = claimAttachmentRepository.findByClaimAttachmentId(claimAttachmentId)
            .orElseThrow(() -> new GlobalException(ResponseMessage.NOT_FOUND, "ClaimAttachment not found: " + claimAttachmentId));

        String traceId = claimAttachment.getTraceId();
        if (traceId == null) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "TraceId is null for claimAttachmentId: " + claimAttachmentId);
        }

        
        Map<String, Object> apiResponse = rcmExternalService.getAttachmentStatus(traceId);
       
        String statusMessage = (String) apiResponse.get("statusMessage");
        if (statusMessage != null) {
            claimAttachment.setAttachmentStatus(statusMessage);
            claimAttachment.setUpdatedStamp(Utils.getSQLTimestamp());
            claimAttachmentRepository.save(claimAttachment);
        }

        return apiResponse;
    }


    public CombinedClaimInfoDTO getFullInsuranceInfo(String claimId) {
    	String claimPatientId = getPatientIdByClaimId(claimId);
        if (claimPatientId == null) {
            throw new GlobalException(ResponseMessage.NOT_FOUND);
        }

        PersonAddressDTO personAddress = getPersonWithAddress(claimPatientId);
        if (personAddress == null || personAddress.getInsuranceNumber() == null) {
            throw new GlobalException(ResponseMessage.NOT_FOUND);
        }

        List<InsuranceInformationResponceDTO> insuranceInfo = insuranceInformationService.getByPatientInsuranceInfo(claimPatientId);

        CombinedClaimInfoDTO combinedResponse = new CombinedClaimInfoDTO();
        combinedResponse.setPersonAddress(personAddress);
        combinedResponse.setInsuranceInfo(insuranceInfo);
        
        BillingProviderRequestDTO billingProvider = getProviderInformationWithAddress().getBody();
        combinedResponse.setBillingProvider(billingProvider);

        ClaimHeaderGetDTO claimHeader = getClaimHeaderByClaimId(claimId);
        combinedResponse.setClaimHeader(claimHeader);

        List<ClaimDiagnosisGetDTO> diagnoses = getDiagnosesByClaimId(claimId);
        combinedResponse.setClaimDiagnoses(diagnoses);

        List<ClaimProcedureGetDTO> procedures = getClaimProcedures(claimId);
        combinedResponse.setClaimProcedures(procedures);

        // Consolidated visit date range across all diagnoses and procedures
        DateTimeFormatter visitDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        Stream<LocalDate> diagStartDates = diagnoses.stream()
                .map(ClaimDiagnosisGetDTO::getVisitStartDate)
                .filter(d -> d != null);
        Stream<LocalDate> procStartDates = procedures.stream()
                .map(p -> p.getVisitStartDate() != null ? LocalDate.parse(p.getVisitStartDate(), visitDateFormatter) : null)
                .filter(d -> d != null);
        LocalDate consolidatedStartDate = Stream.concat(diagStartDates, procStartDates)
                .min(Comparator.naturalOrder())
                .orElse(null);

        Stream<LocalDate> diagEndDates = diagnoses.stream()
                .map(ClaimDiagnosisGetDTO::getVisitEndDate)
                .filter(d -> d != null);
        Stream<LocalDate> procEndDates = procedures.stream()
                .map(p -> p.getVisitEndDate() != null ? LocalDate.parse(p.getVisitEndDate(), visitDateFormatter) : null)
                .filter(d -> d != null);
        LocalDate consolidatedEndDate = Stream.concat(diagEndDates, procEndDates)
                .max(Comparator.naturalOrder())
                .orElse(null);

        combinedResponse.setStartDateRange(consolidatedStartDate);
        combinedResponse.setEndDateRange(consolidatedEndDate);
        
        String claimProviderId = getProviderIdByClaimId(claimId);
        ResponseEntity <byte[]> physicianSignature = settingsService.getImage(AppConstants.PHYSICIAN_SIGNATURE, claimProviderId);
        combinedResponse.setPhysicianImage(physicianSignature);
        
        combinedResponse.setClaimBillingSummary(getBillingSummary(claimId));
        
        combinedResponse.setProviderPartyId(claimProviderId);
        
       // combinedResponse.setPhysicianSign(claimHeaderRepository.findProviderIdByphysicianSign(claimId));
        
        combinedResponse.setClaimId(claimId);
        
        combinedResponse.setBillingNo(healthCareClaimBillingRepository.findByClaimId(claimId));
        
        return combinedResponse;
    }
    
    public ResponseEntity<byte[]> findExistingSignature() {
    	ResponseEntity<byte[]> existingSignature = settingsService.getImage(AppConstants.SIGNATURE, CurrentUserUtils.getParentId());
    	
    	if(existingSignature != null && existingSignature.getBody() != null) {
    		return existingSignature;
    	}
    	else {
    		throw new GlobalException(ResponseMessage.NOT_FOUND, "No signature found. Please upload signature first.");
    	}
    }
    
    
    public ClaimBillingRequest sentClaimsBillingInformation(String claimId) {
    	ClaimBillingRequest request = new ClaimBillingRequest();
    	//claimId
    	request.setClaimId(claimId);
    	
    	//patientPartyId
    	String patientPartyId = claimHeaderRepository.findPatientIdByClaimId(claimId);
    	request.setPatientPartyId(patientPartyId);
    	
    	//patientFirstName, patientLastName
    	List<Object[]> getPatientNameData = personRepository.findPersonNameByPartyId(patientPartyId);
		String patientFirstName = getPatientNameData.get(0)[0] != null ? getPatientNameData.get(0)[0].toString() : "";
		String patientLastName = getPatientNameData.get(0)[1] != null ? getPatientNameData.get(0)[1].toString() : "";
		
		request.setPatientFirstName(patientFirstName);
		request.setPatientLastName(patientLastName);
		
		//diagnoses
    	List<ClaimDiagnosisGetDTO> diagnoses = getDiagnosesByClaimId(claimId);
    	request.setClaimDiagnoses(diagnoses);
    	
    	//procedures
    	request.setClaimProcedures(getClaimProcedures(claimId));
    	
    	return request;
    	
    }
    
    /*
    @Transactional
    public InsuranceClaimRequest sendClaimsJson(String claimId) {
    	
        String claimPatientId = getPatientIdByClaimId(claimId);
        
        if (claimPatientId == null) {
            throw new GlobalException(ResponseMessage.NOT_FOUND, "Patient ID not found for claim ID: " + claimId);
        }

        CombinedClaimInfoDTO dto = getFullInsuranceInfo(claimId);

        List<Object[]> getPatientNameData = personRepository.findPersonNameByPartyId(claimPatientId);
        String patientFirstName = getPatientNameData.get(0)[0] != null ? getPatientNameData.get(0)[0].toString() : "";
        String patientLastName = getPatientNameData.get(0)[1] != null ? getPatientNameData.get(0)[1].toString() : "";

        InsuranceClaimRequest request = new InsuranceClaimRequest();
        
        // Set document type
        request.setDocumentType("MedicalClaim");
        
        // Create claim object
        InsuranceClaimRequest.Claim claim = new InsuranceClaimRequest.Claim();
        
        // Set Apex fields
//        claim.setApex_PayerId("TST01"); // You might want to make this configurable
//        claim.setApex_VendorClaimId(claimId); // Generate unique ID
//        
//        // Basic Patient and Insurance Info
//        claim.setF00_PayerName(dto.getInsuranceInfo().getHealthInsuranceProgram());
//        claim.setF01A_InsuredId(dto.getPersonAddress().getInsuranceNumber());
//        claim.setF02_PatientNameLast(patientLastName);
//        claim.setF02_PatientNameFirst(patientFirstName);
//        claim.setF03_PatientDob(dto.getPersonAddress().getBirthDate());
//        claim.setF03_PatientSex(dto.getPersonAddress().getGender());
//        claim.setF04_InsuredNameLast(dto.getInsuranceInfo().getLastName());
//        claim.setF04_InsuredNameFirst(dto.getInsuranceInfo().getFirstName());
//        claim.setF05_PatientCity(dto.getPersonAddress().getCity());
//        claim.setF05_PatientState(commonService.getCountryOrStateName(dto.getPersonAddress().getStateProvinceGeoId(),"STATE"));
//        claim.setF05_PatientZip(dto.getPersonAddress().getPostalCode());
//        claim.setF06_PatientRelationshipToInsured(dto.getInsuranceInfo().getPatientRelationshipToInsured());
//        claim.setF07_InsuredAddress1(dto.getInsuranceInfo().getAddressLine1());
//        claim.setF07_InsuredAddress2(dto.getInsuranceInfo().getAddressLine2());
//        claim.setF07_InsuredCity(dto.getInsuranceInfo().getCity());
//        claim.setF07_InsuredState(commonService.getCountryOrStateName(dto.getInsuranceInfo().getStateProvinceGeoId(),"STATE"));
//        claim.setF07_InsuredZip(dto.getInsuranceInfo().getPostalCode());
//        claim.setF11A_InsuredDob(dto.getInsuranceInfo().getBirthDate().toString());
//        claim.setF11A_InsuredSex(dto.getInsuranceInfo().getGender());
//
//        // Signature authorization
//        claim.setF12_PatientAuthorization(Utils.isEmpty(dto.getInsuranceInfo().getPatientImage()) ? "No" : "Yes");
//        claim.setF31_PhysicianOrSupplierSignatureIsOnFile(!Utils.isEmpty(dto.getPhysicianImage()));
//
//        // Set Diagnosis Codes and Indicator
//        claim.setF21_IcdIndicator("10");
//        List<String> diagnosisCodes = dto.getClaimDiagnoses().stream()
//            .map(ClaimDiagnosisGetDTO::getDiagnosisCode)
//            .collect(Collectors.toList());
//        claim.setF21_DiagnosisCodes(diagnosisCodes);

        // Map Procedure Lines
        List<InsuranceClaimRequest.ClaimLine> claimLines = new ArrayList<>();
        for (ClaimProcedureGetDTO proc : dto.getClaimProcedures()) {
            InsuranceClaimRequest.ClaimLine line = new InsuranceClaimRequest.ClaimLine();
            line.setF24A_DateOfServiceFrom(proc.getServiceStartDate().toString());
            line.setF24B_PlaceOfServiceCode(proc.getPlaceOfServiceCode().toString());
            line.setF24D_HcpcsProcedureCode(proc.getProcedureCode());
            line.setF24E_DiagnosisPointers(proc.getDiagnosisPointers());
            line.setF24F_Charges(proc.getCharges());
            //line.setX12_ProviderControlNumber("EDI.RGA000.15"); // You might want to generate this
            claimLines.add(line);
        }
        
        claim.setF24_ClaimLines(claimLines);

        // Tax IDs
        if(dto.getBillingProvider().getTaxIdType().equals("SSN")){
        	claim.setF25_FederalTaxIdEin(dto.getBillingProvider().getTaxIdNumber());
        }
        else{
        	claim.setF25_FederalTaxIdSsn(dto.getBillingProvider().getTaxIdNumber()); 
        }

        // Calculate total charge
        BigDecimal totalCharge = dto.getClaimProcedures().stream()
            .map(ClaimProcedureGetDTO::getCharges)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        claim.setF28_TotalCharge(totalCharge);

        // Billing Provider Info
        claim.setF33_BillingProviderNameLast(dto.getBillingProvider().getProviderLastName());
        claim.setF33_BillingProviderAddress1(dto.getBillingProvider().getAddressLine1());
        claim.setF33_BillingProviderAddress2(dto.getBillingProvider().getAddressLine2());
        claim.setF33_BillingProviderCity(dto.getBillingProvider().getCity());
        claim.setF33_BillingProviderState(commonService.getCountryOrStateName(dto.getBillingProvider().getStateProvinceGeoId(),"STATE"));
        claim.setF33A_BillingProviderNpi(dto.getBillingProvider().getNpiNumber());
        claim.setF33B_BillingProviderEmployersIdentificationNumber(dto.getProviderPartyId());
        claim.setF33B_BillingProviderSsn(dto.getBillingProvider().getTaxIdNumber());

        // You can now serialize or send 'request' as needed
        
        // 2. Setup RestTemplate
//        RestTemplate restTemplate = new RestTemplate();
//
//        // 3. Set headers
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//
//        // 4. Wrap request
//        HttpEntity<InsuranceClaimRequest> entity = new HttpEntity<>(request, headers);
//
//        // 5. Send POST request
//        String apiUrl = "https://external-api.com/submit-claim";
//        ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);
//        processApiResponse(claimId, response.getStatusCodeValue(),  response.getBody());
        System.out.println(request);
        return request;
    }
    
    @Transactional
    public void processApiResponse(String claimId, int httpStatus, String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            ClaimHeader header = claimHeaderRepo.findById(claimId).orElseThrow();

            // Check claim results
            if (root.has("ClaimResults") && root.get("ClaimResults").size() > 0) {
                JsonNode result = root.get("ClaimResults").get(0);

                String status = result.path("Status").asText();
                String requestId = result.path("RequestId").asText();

                // Update claim status
                header.setClaimStatus(status);
                claimHeaderRepo.save(header);

                // Store errors if NotAccepted
                if ("NotAccepted".equalsIgnoreCase(status) && result.has("Errors")) {
                    for (JsonNode err : result.get("Errors")) {
                        ClaimError error = new ClaimError();
                        error.setErrorId(commonService.getNextSequenceValue("CLAIM_ERROR_ID")); // generate string ID
                        error.setClaimId(claimId);
                        error.setClaimsRequestId(requestId);
                        error.setErrorStatus(err.path("Type").asText());
                        error.setErrorMessage(err.path("Code").asText());
                        error.setErrorDescription(err.path("SupplementalInformation").asText());
                        error.setErrorSource("LEGACY");
                        claimErrorRepo.save(error);
                    }
                }
            }

            // Document level errors
            if (root.has("DocumentLevelErrors") && root.get("DocumentLevelErrors").size() > 0) {
                for (JsonNode docErr : root.get("DocumentLevelErrors")) {
                    ClaimError error = new ClaimError();
                    error.setErrorId(commonService.getNextSequenceValue("CLAIM_ERROR_ID"));
                    error.setClaimId(claimId);
                    error.setErrorStatus(docErr.path("Type").asText());
                    error.setErrorMessage(docErr.path("Code").asText());
                    error.setErrorDescription(docErr.path("SupplementalInformation").asText());
                    error.setErrorSource("LEGACY");
                    claimErrorRepo.save(error);
                }
            }

            // ModelState errors for 400 Bad Request
            if (root.has("ModelState")) {
                root.get("ModelState").fields().forEachRemaining(field -> {
                    for (JsonNode msg : field.getValue()) {
                        ClaimError error = new ClaimError();
                        error.setErrorId(commonService.getNextSequenceValue("CLAIM_ERROR_ID"));
                        error.setClaimId(claimId);
                        error.setErrorMessage(field.getKey());
                        error.setErrorDescription(msg.asText());
                        error.setErrorStatus("Validation");
                        error.setErrorSource("LEGACY");
                        claimErrorRepo.save(error);
                    }
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public EnsoraClaimResponseDTO getEnsoraClaimResponse(String claimId) {
        try {
            String ensoraApiUrl = "https://api.ensora.com/claims/" + claimId + "/response";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                ensoraApiUrl, 
                HttpMethod.GET, 
                entity, 
                String.class
            );
            
            return mapEnsoraResponse(response.getBody());
            
        } catch (Exception e) {
            throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR, 
                "Failed to fetch Ensora claim response: " + e.getMessage());
        }
    }
    
    private EnsoraClaimResponseDTO mapEnsoraResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            EnsoraClaimResponseDTO dto = new EnsoraClaimResponseDTO();
            
            if (root.has("paymentDetails")) {
                JsonNode paymentDetails = root.get("paymentDetails");
                dto.setTotalActualProviderPayment(paymentDetails.path("totalActualProviderPayment").decimalValue());
                dto.setPaymentMethod(paymentDetails.path("paymentMethod").asText());
                dto.setTransactionEffectiveDate(paymentDetails.path("transactionEffectiveDate").asText());
                dto.setPaymentReferenceNumber(paymentDetails.path("paymentReferenceNumber").asText());
            }
            
            if (root.has("payerInformation")) {
                JsonNode payerInfo = root.get("payerInformation");
                dto.setPayerName(payerInfo.path("payerName").asText());
                dto.setPayerId(payerInfo.path("payerId").asText());
                dto.setPayerTaxId(payerInfo.path("payerTaxId").asText());
            }
            
            if (root.has("payeeInformation")) {
                JsonNode payeeInfo = root.get("payeeInformation");
                dto.setPayeeName(payeeInfo.path("payeeName").asText());
            }
            
            if (root.has("claimInformation")) {
                JsonNode claimInfo = root.get("claimInformation");
                dto.setClaimType(claimInfo.path("claimType").asText());
                dto.setTotalClaimCharges(claimInfo.path("totalClaimCharges").decimalValue());
                dto.setPaymentAmount(claimInfo.path("paymentAmount").decimalValue());
                dto.setPatientResponsibility(claimInfo.path("patientResponsibility").decimalValue());
                dto.setClaimReceivedDate(claimInfo.path("claimReceivedDate").asText());
                dto.setClaimProcessDate(claimInfo.path("claimProcessDate").asText());
                dto.setClearinghouseControlNumber(claimInfo.path("clearinghouseControlNumber").asText());
            }
            
            if (root.has("servicePayments")) {
                List<EnsoraClaimResponseDTO.ServicePaymentDTO> servicePayments = new ArrayList<>();
                for (JsonNode serviceNode : root.get("servicePayments")) {
                    EnsoraClaimResponseDTO.ServicePaymentDTO servicePayment = new EnsoraClaimResponseDTO.ServicePaymentDTO();
                    servicePayment.setProcedureCode(serviceNode.path("procedureCode").asText());
                    servicePayment.setDescription(serviceNode.path("description").asText());
                    servicePayment.setLineItemChargeAmount(serviceNode.path("lineItemChargeAmount").decimalValue());
                    servicePayment.setLineItemProviderPaymentAmount(serviceNode.path("lineItemProviderPaymentAmount").decimalValue());
                    servicePayments.add(servicePayment);
                }
                dto.setServicePayments(servicePayments);
            }
            
            return dto;
            
        } catch (Exception e) {
            throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR, 
                "Failed to parse Ensora response: " + e.getMessage());
        }
    }
    
    */
    
    public List<ClaimServiceTypesDTO> searchClaimServiceTypes(String searchTerm) {
        List<ClaimServiceTypes> serviceTypes;
        
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            serviceTypes = claimServiceTypesRepository.findAll();
        } else {
            serviceTypes = claimServiceTypesRepository.findByCodeOrServiceTypesContainingIgnoreCase(searchTerm.trim());
        }
        
        return serviceTypes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    private ClaimServiceTypesDTO convertToDTO(ClaimServiceTypes entity) {
        ClaimServiceTypesDTO dto = new ClaimServiceTypesDTO();
        dto.setCode(entity.getCode());
        dto.setServiceTypes(entity.getServiceTypes());
        dto.setDisplayValue(entity.getCode() + ":" + entity.getServiceTypes());
        return dto;
    }

    public List<ClaimPlaceOfServiceCodeDTO> getAllPlaceOfServiceCodes() {
        List<ClaimPlaceOfServiceCode> placeOfServiceCodes = claimPlaceOfServiceCodeRepository.findAll();

        return placeOfServiceCodes.stream()
                .map(this::convertPlaceOfServiceCodeToDTO)
                .collect(Collectors.toList());
    }

    private ClaimPlaceOfServiceCodeDTO convertPlaceOfServiceCodeToDTO(ClaimPlaceOfServiceCode entity) {
        ClaimPlaceOfServiceCodeDTO dto = new ClaimPlaceOfServiceCodeDTO();
        dto.setDescription(entity.getServiceCode()+" "+entity.getName());
        dto.setServiceCode(entity.getServiceCode());
        return dto;
    }

    public List<ClaimAttachmentResponseDTO> getAttachmentsByClaimId(String claimId) {
        List<ClaimAttachment> attachments = claimAttachmentRepository.findByClaimId(claimId);
        List<ClaimAttachmentResponseDTO> responseList = new ArrayList<>();

        for (ClaimAttachment attachment : attachments) {
            ClaimAttachmentResponseDTO responseDTO = ClaimAttachmentResponseDTO.builder()
                    .claimAttachmentId(attachment.getClaimAttachmentId())
                    .claimId(attachment.getClaimId())
                    .dataSourceId(attachment.getDataSourceId())
                    .partyIdFrom(attachment.getPartyIdFrom())
                    .partyIdTo(attachment.getPartyIdTo())
                    .traceId(attachment.getTraceId())
                    .attachmentName(attachment.getAttachmentName())
                    .createdStamp(attachment.getCreatedStamp())
                    .updatedStamp(attachment.getUpdatedStamp())
                    .attachmentStatus(attachment.getAttachmentStatus())
                    .build();

            // Fetch file content from MongoDB
            if (attachment.getDataSourceId() != null) {
                try {
                    ReadFileDTO fileDTO = mongoDBService.getFile(AppConstants.MONGO_DB_CLAIM_ATTCHEMENT, attachment.getDataSourceId());
                    if (fileDTO != null) {
                        responseDTO.setFileContent(fileDTO.getFileContent());
                        responseDTO.setContentType(fileDTO.getContentType());
                        responseDTO.setFileSize(fileDTO.getFileSize());
                    }
                } catch (Exception e) {
                    // Log error but continue with other attachments
                }
            }

            responseList.add(responseDTO);
        }

        return responseList;
    }

    public List<ClaimStatusHistoryDTO> getClaimStatusHistoryByPatientPartyId(String patientPartyId, String claimId) {
        if (Utils.isEmpty(patientPartyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "patientPartyId cannot be empty or null.");
        }

        if (Utils.isEmpty(claimId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "claimId cannot be empty or null.");
        }

        List<ClaimStatusHistory> statusHistoryList = claimStatusHistoryRepo.findByPatientPartyIdOrderByEffectiveDateDesc(patientPartyId, claimId);

        return statusHistoryList.stream()
                .map(this::convertToClaimStatusHistoryDTO)
                .collect(Collectors.toList());
    }

    private ClaimStatusHistoryDTO convertToClaimStatusHistoryDTO(ClaimStatusHistory entity) {
        return ClaimStatusHistoryDTO.builder()
                .claimStatusHistoryId(entity.getClaimStatusHistoryId())
                .controlNumber(entity.getControlNumber())
                .tradingPartnerClaimNumber(entity.getTradingPartnerClaimNumber())
                .statusCodeValue(entity.getStatusCodeValue())
                .effectiveDate(entity.getEffectiveDate())
                .submittedAmount(entity.getSubmittedAmount())
                .amountPaid(entity.getAmountPaid())
                .build();
    }

}
