package com.health.patient.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.health.common.service.CommonService;
import com.health.constants.ResponseMessage;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.ImportDTO;
import com.health.model.entity.PreferLanguage;
import com.health.patient.dto.BloodGroupDTO;
import com.health.patient.dto.DeletePatientDTO;
import com.health.patient.dto.GenderSexualDTO;
import com.health.patient.dto.PatientDTO;
import com.health.patient.dto.PatientProfileRequestDTO;
import com.health.patient.dto.PatientProfileResponseDTO;
import com.health.patient.dto.PatientQuickInfoDTO;
import com.health.patient.dto.RaceDTO;
import com.health.patient.dto.ReactivePatientDTO;
import com.health.patient.service.PatientProfileService;
import com.health.patient.service.PatientService;
import com.health.patientIntake.dto.HealthcareDocumentProjection;
import com.health.settings.dto.PatientFeedbackDTO;
import com.health.settings.service.PatientFeedbackFormService;
import com.health.util.Utils;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;
    private final PatientProfileService patientProfileService;
    private final PatientFeedbackFormService patientFeedbackFormService;
    private final CommonService commonService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getPatientList(
            @RequestParam("partyId") String partyId, @RequestParam("search") String search, @RequestParam("bloodGroup") String bloodGroup,
            @RequestParam("maritalStatus") String maritalStatus, @RequestParam("birthDate") String birthDate, @RequestParam("createdDate") String createdDate,
            @RequestParam("problems") String problems, @RequestParam("symptoms") String symptoms, @RequestParam("sort") String sort, @RequestParam("gender") String gender,
            @RequestParam("archive") String archive, @RequestParam("labels") String labels,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
    	List<String> genderList = Utils.convertStringToArray(gender);
    	List<String> labelsList = Utils.convertStringToArray(labels);
    	return Utils.buildPaginatedResponse("patients",  patientService.getPatientListWithPagination(search, bloodGroup, maritalStatus, birthDate,
    		 createdDate, problems, symptoms, sort, pageable, genderList, archive, labelsList));
    }
    
    @GetMapping("/download/csv")
    public void downloadPatientCsv(HttpServletResponse response,
            @RequestParam("partyId") String partyId, @RequestParam("search") String search, @RequestParam("bloodGroup") String bloodGroup,
            @RequestParam("maritalStatus") String maritalStatus, @RequestParam("birthDate") String birthDate, @RequestParam("createdDate") String createdDate,
            @RequestParam("problems") String problems, @RequestParam("symptoms") String symptoms, @RequestParam("sort") String sort, @RequestParam("gender") String gender,
            @RequestParam("archive") String archive, @RequestParam("labels") String labels) throws IOException {
    	List<String> genderList = Utils.convertStringToArray(gender);
    	List<String> labelList = Utils.convertStringToArray(labels);
    	patientService.downloadPatientsCsv(response, search, bloodGroup, maritalStatus, birthDate, createdDate, problems, symptoms, sort, genderList, archive, labelList);
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createPatient(@Valid @RequestBody PatientDTO patientDTO) {
        return patientService.savePatient(patientDTO, true);
    }
    
    @DeleteMapping
    public ResponseEntity<Map<String, String>> deletePatients(@RequestBody DeletePatientDTO deletePatientDTO) {
        return patientService.deletePatients(deletePatientDTO);
    }
    
    @PostMapping("/reactivate")
    public ResponseEntity<Map<String, String>> reactivatePatient(@RequestBody ReactivePatientDTO reactivePatientDTO) {
        return patientService.reactivePatient(reactivePatientDTO);
    }

    @GetMapping("/profile/{partyId}")
    public ResponseEntity<PatientProfileResponseDTO> getPatientProfile(@PathVariable("partyId") String partyId) {
        return ResponseEntity.ok(patientProfileService.getPatientProfile(partyId));
    }

    @PutMapping
    public ResponseEntity<ResponseDTO<Object>> updatePatientProfile(
            @Valid @RequestBody PatientProfileRequestDTO patientProfileRequestDTO) {
        return ResponseEntity.ok(patientProfileService.updatePatientProfile(patientProfileRequestDTO, false));
    }

    @GetMapping("/listLanguage") // PREFER_LANGUAGE
    public ResponseEntity<List<PreferLanguage>> getLanguage(@RequestParam("search") String search) {
    	List<PreferLanguage> languages = patientProfileService.searchLanguages(search);
    	return ResponseEntity.ok(languages);
    }
    
    @GetMapping("/race")
    public ResponseEntity<List<RaceDTO>> getRaceConcepts() {
        return ResponseEntity.ok(patientProfileService.getRaceConcepts());
    }
    
    @GetMapping("/subrace")
    public ResponseEntity<List<RaceDTO>> getSubRaces(@RequestParam(name = "raceCodes") List<String> raceCodes) {
        return ResponseEntity.ok(patientProfileService.getSubRaces(raceCodes));
    }
    
    @GetMapping("/gender")
    public ResponseEntity<List<GenderSexualDTO>> getGenderIdentities() {
        return ResponseEntity.ok(patientProfileService.getGenderIdentities());
    }
    
    @GetMapping("/sexualOrientations")
    public ResponseEntity<List<GenderSexualDTO>> getSexualOrientations() {
        return ResponseEntity.ok(patientProfileService.getSexualOrientations());
    }
    
    @GetMapping("/ethnicity")
    public ResponseEntity<List<RaceDTO>> getRaceEthnicity() {
        return ResponseEntity.ok(patientProfileService.getRaceEthnicity());
    }
    
    @GetMapping("/bloodGroup")
    public ResponseDTO<List<BloodGroupDTO>> getAllBloodGroups() {
        return ResponseDTO.success(patientProfileService.getAllBloodGroups(), ResponseMessage.UPDATE_SUCCESS);
    }
    
    @GetMapping("/documents")
    public ResponseEntity<Page<HealthcareDocumentProjection>> getDocuments(
    		@RequestParam(name = "patientPartyId") String patientPartyId,
    		@RequestParam(name = "search", required = false) String search,
    		@RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
    		@RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        
        Page<HealthcareDocumentProjection> documents = patientProfileService.getDocuments(
        	patientPartyId,
            search,
            date,
            page,
            size
        );
        
        return ResponseEntity.ok(documents);
    }
    
    @GetMapping("/documents/view")
    public ResponseEntity<List<Map<String, Object>>> getCollectionDouments(@RequestParam("collectionName") String collectionName,@RequestParam("resourceId") String resourceId) {
    	return patientProfileService.getCollectionDouments(collectionName,resourceId);
    }
    
    @GetMapping("/document/download")
    public ResponseEntity<byte[]> documentDownload(@RequestParam("patientPartyId") String patientPartyId,@RequestParam("resourceIds") List<String> resourceIds) {
        return commonService.patientDocumentDownload(patientPartyId,resourceIds);
    }
    
    @GetMapping("/quickInfo/{partyId}")
    public PatientQuickInfoDTO getPatientQuickInfo(@PathVariable("partyId") String partyId) {
        return patientProfileService.getPatientQuickInfo(partyId);
    }

    @PostMapping("/import/csv")
    public ResponseEntity<ResponseDTO<Object>> readPatientCsv(@RequestParam("file") MultipartFile file) {
        return patientService.importPatient(file);
    }
    
    @PutMapping("/archive")
    public ResponseEntity<ResponseDTO<Object>> archivePatient(@RequestParam("isArchive") boolean isArchive, @RequestParam("partyId") String partyId) {
        return patientProfileService.archivePatient(isArchive, partyId);
    }

	@GetMapping("/labels")
	public ResponseEntity<List<String>> getPatientAllLabels(@RequestParam("search") String search) {
	    return ResponseEntity.ok(commonService.getPatientAllLabels(search));
	}

	@PostMapping("/feedback")
	public ResponseEntity<Map<String, String>> saveFeedbackForm(@RequestBody PatientFeedbackDTO feedbackFormDTO) {
	    return patientFeedbackFormService.saveFeedbackForm(feedbackFormDTO);
	}
	
    @GetMapping("/verify-patient")
    public ResponseEntity<Map<String, Object>> getPatientIdByVisitId(@RequestParam(value = "patientId") String patientId) {

        Map<String, Object> response = new HashMap<>();
        try {
            // Call your custom service method to fetch patient info
            Map<String, Object> patientInfo = patientProfileService.getPatientIdByVisitId(patientId);

            response.put("status", "success");
            response.put("data", patientInfo);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importPatientAndEHR(@RequestBody ImportDTO importDTO) {
        return patientService.importPatientAndEHR(importDTO);
    }

}
