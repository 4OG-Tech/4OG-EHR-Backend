package com.health.settings.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import java.util.Date;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.health.common.dto.AuditReportDTO;
import com.health.common.service.HealthCareAuditService;
import com.health.settings.dto.DeletePatientConsumptionDTO;
import com.health.settings.dto.PatientFeedbackDTO;
import com.health.settings.service.HospitalStorageService;
import com.health.settings.service.PatientFeedbackFormService;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/hospital-management")
public class HospitalManagementController {
	
	private final HealthCareAuditService healthCareAuditService;
	private final PatientFeedbackFormService patientFeedbackFormService;
	private final HospitalStorageService hospitalStorageService;
	
	@GetMapping("/audit-logs")
	public ResponseEntity<Map<String, Object>> getAuditReports(
	    @RequestParam(name = "action", required = false) String action,
	    @RequestParam(name = "type", required = false) String type,
	    @RequestParam(name = "doctorPartyId", required = false) String doctorPartyId,
	    @RequestParam(name = "patientPartyId", required = false) String patientPartyId,
	    @RequestParam(name = "dateFilter", required = false) String dateFilter,
	    @RequestParam(name = "fromDate", required = false) String fromDateStr,
	    @RequestParam(name = "thruDate", required = false) String toDateStr,
	    @RequestParam(name = "page", defaultValue = "0", required = false) int page,
	    @RequestParam(name = "size", defaultValue = "10", required = false) int size
	) {
	    Pageable pageable = PageRequest.of(page, size);

	    // Parse date strings using utility method
	    Map<String, Date> range = Utils.getDateRange(dateFilter, fromDateStr, toDateStr);
	    Date fromDate = range.get("startDate");
	    Date toDate = range.get("endDate");

	    Page<AuditReportDTO> reportPage = healthCareAuditService.getAuditReports(
	        action, type, doctorPartyId, patientPartyId, fromDate, toDate, pageable
	    );

	    return Utils.buildPaginatedResponse("auditReports", reportPage);
	}

	//Patient Feedback List 
	@GetMapping("/feedback")
	public ResponseEntity<Page<PatientFeedbackDTO>> getSurveys(
	        @RequestParam(name = "search", required = false) String search,
	        @RequestParam(name = "dateFilter" , required = false) String dateFilter,
	        @RequestParam(name = "fromDate" , required = false) String fromDate,
	        @RequestParam(name = "thruDate" , required = false) String thruDate,
	        @RequestParam(name = "page", defaultValue = "0", required = false) int page,
		    @RequestParam(name = "size", defaultValue = "10", required = false) int size
	   
	) {
	    Pageable pageable = PageRequest.of(page, size);
	    Page<PatientFeedbackDTO> result = patientFeedbackFormService.getFilteredSurveys(search, dateFilter, fromDate, thruDate, pageable);
	    return ResponseEntity.ok(result);
	}


	@GetMapping("/feedback/{surveyId}")
	public ResponseEntity<PatientFeedbackDTO> getSurveyDetail(@PathVariable(name = "surveyId") String surveyId) {
	    return ResponseEntity.ok(patientFeedbackFormService.getFeedbackDetail(surveyId));
	}

	@GetMapping("/patient-storage")
    public ResponseEntity<Map<String, Object>> getPatientStorageList(
            @RequestParam(value = "searchText", required = false) String searchText,
	        @RequestParam(name = "dateFilter" , required = false) String dateFilter,
	        @RequestParam(name = "fromDate" , required = false) String fromDate,
	        @RequestParam(name = "thruDate" , required = false) String thruDate,
	        @PageableDefault(page = 0, size = 10) Pageable pageable,
            @RequestParam(value = "sortOrder", required = false) String sortOrder
    ) {
        return Utils.buildPaginatedResponse("patient-storage-list",  hospitalStorageService.getPatientStorageList(searchText, dateFilter, fromDate, thruDate,pageable ,sortOrder));
    }
	
	@GetMapping("/hospital-storage")
    public ResponseEntity<Object> getHospitalStorage() {
        return hospitalStorageService.getHospitalStorage();
    }
	
	@DeleteMapping("/delete-patient-storage")
	public ResponseEntity<Map<String, Object>> deletePatientStorage(@RequestBody DeletePatientConsumptionDTO deletePatientConsumptionDTO) {
	    Map<String, Object> result = hospitalStorageService.deletePatientStorage(deletePatientConsumptionDTO);
	    return ResponseEntity.ok(result);
	}
		
}
