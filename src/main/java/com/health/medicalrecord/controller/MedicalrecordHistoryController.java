package com.health.medicalrecord.controller;

import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.health.medicalrecord.dto.FavoriteLabDTO;

import com.health.medicalrecord.service.HealthCareLabOrderService;
import com.health.medicalrecord.dto.HealthCareDiagnosisRequestDTO;
import com.health.medicalrecord.dto.HealthCareGoalsDTO;
//import com.health.medicalrecord.dto.HealthCareDrugAssignDTO;
import com.health.medicalrecord.dto.HealthCareSymptomRequestDTO;
import com.health.medicalrecord.dto.HealthCareSymptomResponseDTO;
import com.health.medicalrecord.dto.HealthCareVaccineDTO;
import com.health.medicalrecord.dto.ImplantableDeviceRequestDTO;
import com.health.medicalrecord.dto.VitalsDto;
import com.health.medicalrecord.service.HealthCareAllergyService;
import com.health.medicalrecord.service.HealthCareClinicalHistoryService;
import com.health.medicalrecord.service.HealthCareDeliveryService;
import com.health.medicalrecord.service.HealthCareDiagnosisService;
import com.health.medicalrecord.service.HealthCareFamilyService;
import com.health.medicalrecord.service.HealthCareGoalsService;
import com.health.medicalrecord.service.HealthCareImplantableDevicesService;
import com.health.medicalrecord.service.HealthCareProcedureService;
import com.health.medicalrecord.service.HealthCareReferService;
import com.health.medicalrecord.service.HealthCareSocialService;
import com.health.medicalrecord.service.HealthCareSymptomService;
import com.health.medicalrecord.service.HealthCareVaccineService;
import com.health.medicalrecord.service.MedicationService;
import com.health.medicalrecord.service.HealthCareVitalService;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/ehr/history")
@RequiredArgsConstructor
public class MedicalrecordHistoryController {
	
	private final HealthCareProcedureService healthCareProcedureService;
    private final HealthCareLabOrderService healthCareLabOrderService;
	private final HealthCareSymptomService healthCareSymptomService;
	private final HealthCareDiagnosisService healthCareDiagnosisService;
	private final HealthCareVaccineService healthCareVaccineService;
	private final HealthCareGoalsService healthCareGoalsService;
	private final HealthCareImplantableDevicesService healthCareImplantableDevicesService;
	private final MedicationService medicationService;
	private final HealthCareVitalService vitalService;
	private final HealthCareReferService healthCareReferService;
	private final HealthCareAllergyService healthCareAllergyService;
	private final HealthCareDeliveryService healthCareDeliveryService;
	private final HealthCareFamilyService healthCareFamilyService;
	private final HealthCareClinicalHistoryService healthCareClinicalHistoryService;
	private final HealthCareSocialService healthCareSocialService;

    
	// Procedure history
	@GetMapping("/procedure")
    public ResponseEntity<Map<String, Object>> getProcedureHistory(
    		@RequestParam("visitId") String healthCareVisitId, 
    		@RequestParam("patientPartyId") String patientPartyId, 
    		@RequestParam("search") String search, 
    		@PageableDefault(page = 0, size = 10) Pageable pageable) {
        return Utils.buildPaginatedResponse("procedure-history",  healthCareProcedureService.getProcedureHistory(healthCareVisitId, patientPartyId, search, pageable));
    }
	
	@GetMapping("/allergy")
	public ResponseEntity<Map<String, Object>> getAllergiesByPartyId(
	        @RequestParam("patientPartyId") String patientPartyId,
	        @RequestParam("search") String search,
	        @RequestParam("visitId") String visitId,
	        @PageableDefault(page = 0, size = 10) Pageable pageable) {

	    return healthCareAllergyService.getAllergiesByPatientPartyId(patientPartyId, search,visitId, pageable);
	}

	
	@GetMapping("/deliveryNotes")
	public ResponseEntity<Map<String, Object>> getHistoryDeliveryNotes(
	        @RequestParam("patientPartyId") String patientPartyId,
	        @RequestParam("search") String search,
	        @RequestParam("visitId") String visitId,
	        @PageableDefault(page = 0, size = 10) Pageable pageable) {

	    return healthCareDeliveryService.getHistoryDeliveryNotes(patientPartyId,visitId, search, pageable);
	}

	
	@GetMapping("/family")
	public ResponseEntity<Map<String, Object>> getFamilyByPatientPartyId(
	        @RequestParam("patientPartyId") String patientPartyId,
	        @RequestParam("search") String search,
	        @RequestParam("visitId") String visitId,
	        @PageableDefault(page = 0, size = 10) Pageable pageable) {

	    return healthCareFamilyService.getFamilyByPatientPartyId(patientPartyId,visitId, search, pageable);
	}

	
	@GetMapping("/clinical-history")
	public ResponseEntity<Map<String, Object>> getHistoryOfClinicalHistory(
	        @RequestParam("patientPartyId") String patientPartyId,
	        @RequestParam("search") String search,
	        @PageableDefault(page = 0, size = 10) Pageable pageable) {

	    return healthCareClinicalHistoryService.getHistoryOfClinicalHistory(patientPartyId, search, pageable);
	}
	
	
	@GetMapping("/social-history")
	public ResponseEntity<Map<String, Object>> getSocialHistory(
	        @RequestParam("patientPartyId") String patientPartyId,
	        @RequestParam("search") String search,
	        @RequestParam("visitId") String visitId,
	        @PageableDefault(page = 0, size = 10) Pageable pageable) {

	    return healthCareSocialService.getSocialHistory(patientPartyId, search,visitId, pageable);
	}

	
	@GetMapping("/symptoms") 
	public ResponseEntity<Map<String, Object>> getPastSymptoms(@RequestParam(name = "patientPartyId") String patientPartyId,@RequestParam(name = "visitId") String visitId,@RequestParam(name = "type") String type,@PageableDefault(page = 0, size = 10) Pageable pageable) {
	    Page<HealthCareSymptomResponseDTO> page = healthCareSymptomService.getPastSymptoms(patientPartyId,visitId,type, pageable);
	    return Utils.buildPaginatedResponse("rows", page);
	}

	@PutMapping("/symptoms/cure") 
    public ResponseEntity<Object> updateOldSymptoms(@RequestBody HealthCareSymptomRequestDTO symptomRequestDTO) {
        return healthCareSymptomService.updateOldSymptoms(symptomRequestDTO);
    }
	
	@GetMapping("/problems") 
	public ResponseEntity<Map<String, Object>> findPastHealthCareDiagnosis(@RequestParam(name = "patientPartyId") String patientPartyId,@RequestParam(name = "visitId") String visitId,@RequestParam(name = "type") String type,@PageableDefault(page = 0, size = 10) Pageable pageable) {
		return Utils.buildPaginatedResponse("rows", healthCareDiagnosisService.findPastHealthCareDiagnosis(patientPartyId,visitId,type,pageable));
	}
	
	@PutMapping("/problems/cure") 
    public ResponseEntity<Object> updateOldDiagnosis(@RequestBody HealthCareDiagnosisRequestDTO healthCareDiagnosisRequestDTO) {
        return healthCareDiagnosisService.updateOldDiagnosis(healthCareDiagnosisRequestDTO);
    }

	@GetMapping("/lab-order")
	public ResponseEntity<Map<String, Object>> getPastLabOrders(
	    @RequestParam("patientPartyId") String patientPartyId,
	    @RequestParam("visitId") String visitId,
	    @RequestParam("search") String search,
	    @PageableDefault(page = 0, size = 10) Pageable pageable
	) {
	    Page<FavoriteLabDTO> resultPage = healthCareLabOrderService.getPastLabOrders(patientPartyId, visitId, search, pageable);
	    return Utils.buildPaginatedResponse("rows", resultPage);
	}
	
	@GetMapping("/vaccine")
	public ResponseEntity<Map<String, Object>> getVaccinesByPartyId(
	    @RequestParam(value = "patientPartyId" ,required = true) String patientPartyId,
	    @RequestParam("visitId") String visitId,
	    @RequestParam(value ="type",required = false) String type,
	    @PageableDefault(page = 0, size = 10)
	    Pageable pageable
	) {
		return Utils.buildPaginatedResponse("rows",healthCareVaccineService.getVaccinesByPartyId(patientPartyId,visitId,type, pageable));
	}
	
	@PutMapping("/vaccine/cure")
	public ResponseEntity<Object> markVaccineAsCured(@RequestBody HealthCareVaccineDTO dto) {
	    return healthCareVaccineService.updateOldVaccine(dto);
	}

	
	@GetMapping("/goals")
	public ResponseEntity<Map<String, Object>> getGoalsByPartyId(
	    @RequestParam(value = "patientPartyId" ,required = true) String patientPartyId,
	    @RequestParam("visitId") String visitId,
	    @RequestParam(value ="type",required = false) String type,
	    @PageableDefault(page = 0, size = 10)
	    Pageable pageable
	) {
		return Utils.buildPaginatedResponse("rows",healthCareGoalsService.getPastGoalsByPartyId(patientPartyId,visitId,type, pageable));
	}
	
	@PutMapping("/goals/cure") 
	 public ResponseEntity<Object> markGoalAsCured(@RequestBody HealthCareGoalsDTO healthCareGoalsDTO) {
		  return healthCareGoalsService.updateOldGoals(healthCareGoalsDTO);
	 }

	@GetMapping("/implantabledevices")
	public ResponseEntity<Map<String, Object>> getPastDevicesgetPastSymptoms(@RequestParam(name = "patientPartyId") String patientPartyId,@RequestParam(name = "visitId") String visitId,@RequestParam(name = "type") String type,@PageableDefault(page = 0, size = 10) Pageable pageable) {
		return Utils.buildPaginatedResponse("rows",healthCareImplantableDevicesService.getPastImplantableDevices(patientPartyId,visitId,type,pageable));
	 }
	 
	 @PutMapping("/implantabledevices/cure") 
     public ResponseEntity<Object> updateOldDevice(@RequestBody ImplantableDeviceRequestDTO implantableDeviceRequestDTO) {
       return healthCareImplantableDevicesService.updateOldDevice(implantableDeviceRequestDTO);
     }
	 
	 @GetMapping("/medications")
	 public ResponseEntity<Map<String, Object>> getPastMedications(
	         @RequestParam("patientPartyId") String patientPartyId,
	         @RequestParam("visitId") String visitId,
	         @RequestParam(value = "type", required = false) String type,
	         @PageableDefault(page = 0, size = 5) Pageable pageable
			 ) {
		return Utils.buildPaginatedResponse("rows",medicationService.getPastMedications(patientPartyId, visitId, type, pageable));

	 }
	 
	 @PutMapping("/medications/{drugId}") 
     public ResponseEntity<Object> endMedications(@PathVariable("drugId") String drugId) {
        return medicationService.endMedications(drugId);
     }
	 
	 @GetMapping("/vitals")
	 public ResponseEntity<Map<String, Object>> getVitalsHistory(
	     @RequestParam("patientPartyId") String patientPartyId,
	     @RequestParam("visitId") String visitId,
	     @RequestParam("search")String search,
	     @PageableDefault(page = 0, size = 10) Pageable pageable) {

	     Page<VitalsDto> vitalsPage = vitalService.getVitalsByPatientWithSearch(patientPartyId,visitId, search, pageable);
	     return Utils.buildPaginatedResponse("rows", vitalsPage);
	 }

	 //Refer
     @GetMapping("/referral")
	 public ResponseEntity<Map<String, Object>> getReferralHistoryByPartyId(
	     @RequestParam("patientPartyId") String partyId,
	     @RequestParam("visitId") String visitId,
	     @RequestParam("search")String search,
	     @PageableDefault(page = 0, size = 10) Pageable pageable
	 ) {
	     return Utils.buildPaginatedResponse("rows", healthCareReferService.getReferralHistoryByPartyId(partyId,visitId,search, pageable));
	 }
	 
}
