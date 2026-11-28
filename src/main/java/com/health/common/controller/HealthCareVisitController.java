package com.health.common.controller;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.health.common.dto.VisitCompleteDTO;
import com.health.common.dto.VisitSummaryDTO;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareAllergyResponseDTO;
import com.health.medicalrecord.dto.HealthCareClinicalHistoryDTO;
import com.health.medicalrecord.dto.HealthCareDeliveryDTO;
import com.health.medicalrecord.dto.HealthCareDiagnosisResponseDTO;
import com.health.medicalrecord.dto.HealthCareDirectivesDTO;
import com.health.medicalrecord.dto.HealthCareFamilyDTO;
import com.health.medicalrecord.dto.HealthCareGoalsDTO;
import com.health.medicalrecord.dto.HealthCareMedicalIssuesDTO;
import com.health.medicalrecord.dto.HealthCareReferDTO;
import com.health.medicalrecord.dto.HealthCareSocialDTO;
import com.health.medicalrecord.dto.HealthCareStatusDTO;
import com.health.medicalrecord.dto.HealthCareSymptomResponseDTO;
import com.health.medicalrecord.dto.HealthCareVaccineResponseDTO;
import com.health.medicalrecord.dto.HealthCareVisitReasonResponseDTO;
import com.health.medicalrecord.dto.ImplantableDeviceResponseDTO;
import com.health.medicalrecord.dto.MedicationQueryDTO;
import com.health.medicalrecord.dto.VitalsDto;
import com.health.medicalrecord.service.HealthCareAllergyService;
import com.health.medicalrecord.service.HealthCareAttachFileService;
import com.health.medicalrecord.service.HealthCareClinicalHistoryService;
import com.health.medicalrecord.service.HealthCareDeliveryService;
import com.health.medicalrecord.service.HealthCareDiagnosisService;
import com.health.medicalrecord.service.HealthCareDirectivesService;
import com.health.medicalrecord.service.HealthCareFamilyService;
import com.health.medicalrecord.service.HealthCareGoalsService;
import com.health.medicalrecord.service.HealthCareImplantableDevicesService;
import com.health.medicalrecord.service.HealthCareLabOrderService;
import com.health.medicalrecord.service.HealthCareMedicalIssuesService;
import com.health.medicalrecord.service.HealthCarePhysicalExaminationService;
import com.health.medicalrecord.service.HealthCareProcedureService;
import com.health.medicalrecord.service.HealthCareReferService;
import com.health.medicalrecord.service.HealthCareSocialService;
import com.health.medicalrecord.service.HealthCareStatusService;
import com.health.medicalrecord.service.HealthCareSymptomService;
import com.health.medicalrecord.service.HealthCareVaccineService;
import com.health.medicalrecord.service.HealthCareVisitReasonService;
import com.health.medicalrecord.service.HealthCareVitalService;
import com.health.medicalrecord.service.MedicationService;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/visits")
@RequiredArgsConstructor
public class HealthCareVisitController {
	
    private final HealthCareVisitService healthCareVisitService;
    private final HealthCareDiagnosisService healthCareDiagnosisService;
	private final HealthCareAllergyService healthCareAllergyService;
	private final HealthCareProcedureService healthCareProcedureService;
    private final HealthCareVitalService healthCareVitalService;
    private final HealthCareSymptomService healthCareSymptomService;
    private final HealthCareVaccineService healthCareVaccineService;
    private final HealthCareVisitReasonService healthCareVisitReasonService;
    private final HealthCareGoalsService healthCareGoalsService;
    private final HealthCareDeliveryService healthCareDeliveryService;
    private final HealthCareSocialService healthCareSocialService;
    private final HealthCareFamilyService healthCareFamilyService;
    private final HealthCareLabOrderService healthCareLabOrderService;
    private final HealthCareStatusService healthCareStatusService;
    private final HealthCareReferService healthCareReferService;
    private final MedicationService medicationService;
    private final HealthCareDirectivesService healthCareDirectivesService;
    private final HealthCareClinicalHistoryService healthCareClinicalHistoryService;
    private final HealthCarePhysicalExaminationService healthCarePhysicalExaminationService;
    private final HealthCareAttachFileService healthCareAttachFileService;
    private final HealthCareImplantableDevicesService healthCareImplantableDevicesService;
    private final HealthCareMedicalIssuesService healthCareMedicalIssuesService;

    @GetMapping("/list-ehr")
    public ResponseEntity<Map<String, Object>> getVisits(
        @RequestParam(name = "patientPartyId", required = false) String patientPartyId,
        @RequestParam(name = "doctorPartyId", required = false) String doctorPartyId,
        @RequestParam(name = "dateFilter", required = false) String dateFilter,
        @RequestParam(name = "fromDate", required = false) String fromDateStr,
        @RequestParam(name = "toDate", required = false) String toDateStr,
        @RequestParam(name = "appointmentType", required = false) String appointmentType,
        @RequestParam(name = "appointmentStatus", required = false) String appointmentStatus,
        @RequestParam(name = "patientType", required = false) String patientType,
        @RequestParam(name = "admissionId", required = false) String admissionId,
        @RequestParam(name = "problems", required = false) String problems,
        @RequestParam(name = "symptoms", required = false) String symptoms,
        @RequestParam(name = "singleTime", required = false) String singleTime,
        @RequestParam(name = "startTime", required = false) String startTime,
        @RequestParam(name = "endTime", required = false) String endTime,
        @PageableDefault(page = 0, size = 5) Pageable pageable
    ) {
    	Map<String, Date> range = Utils.getDateRange(dateFilter, fromDateStr, toDateStr);
        Date fromDate = range.get("startDate");
        Date toDate = range.get("endDate");

        Page<Map<String, Object>> visits = healthCareVisitService.getVisitData(
                patientPartyId,
                doctorPartyId,
                fromDate,
                toDate,
                appointmentType,
                appointmentStatus,
                patientType,
                admissionId,
                problems,
                symptoms,
                singleTime,
                startTime,
                endTime,
                pageable
            );

        return Utils.buildPaginatedResponse("rows", visits);

    }
    
    @GetMapping("/mini-list-ehr/{patientPartyId}")
    public List<VisitSummaryDTO> getVisits(@PathVariable("patientPartyId") String patientPartyId) {
        return healthCareVisitService.getVisitsByPartyId(patientPartyId);
    }
    
    @GetMapping("/user-settings")
    public ResponseEntity<Map<String, Object>> getUserSetting(){
		return ResponseEntity.ok(healthCareVisitService.getUserSetting());
    	
    }
    		

    @GetMapping("/ehr-modules")
    public ResponseEntity<Map<String, Object>> getEhrModules(
            @RequestParam("patientPartyId") String patientPartyId,
            @RequestParam("visitId") String visitId) {

        Map<String, Object> ehrModules = new HashMap<>();

        List<VitalsDto> vitalsList = healthCareVitalService.getVitalsByVisit(visitId);

        if (vitalsList != null && !vitalsList.isEmpty()) {
            Map<String, Object> vitalsMap = new HashMap<>();
            for (int i = 0; i < vitalsList.size(); i++) {
                vitalsMap.put(String.valueOf(i), vitalsList.get(i));
            }
            ehrModules.put("vitals", vitalsMap);
        }
        
        ResponseEntity<List<Map<String, Object>>> procedureResponse = healthCareProcedureService.getProcedureList(visitId);
        List<Map<String, Object>> procedureList = procedureResponse.getBody();

        if (procedureList != null && !procedureList.isEmpty()) {
            Map<String, Object> procedureMap = new HashMap<>();
            for (int i = 0; i < procedureList.size(); i++) {
                procedureMap.put(String.valueOf(i), procedureList.get(i));
            }
            ehrModules.put("procedure", procedureMap);
        }

        List<HealthCareDiagnosisResponseDTO> diagnosisList = healthCareDiagnosisService.getDiagnosisByVisit(visitId);
        if (diagnosisList != null && !diagnosisList.isEmpty()) {
            Map<String, Object> diagnosisMap = new HashMap<>();
            for (int i = 0; i < diagnosisList.size(); i++) {
                diagnosisMap.put(String.valueOf(i), diagnosisList.get(i));
            }
            ehrModules.put("problems", diagnosisMap);
        }
        
        List<HealthCareAllergyResponseDTO> allergyList = healthCareAllergyService.getAllergiesByVisitId(visitId);
        if (allergyList != null && !allergyList.isEmpty()) {
            Map<String, Object> allergyMap = new HashMap<>();
            for (int i = 0; i < allergyList.size(); i++) {
                allergyMap.put(String.valueOf(i), allergyList.get(i));
            }
            ehrModules.put("allergies", allergyMap);
        }        
		
        List<HealthCareSymptomResponseDTO> symptomsList = healthCareSymptomService.getHealthCareSymptom(visitId);
        if (symptomsList != null && !symptomsList.isEmpty()) {
            Map<String, Object> symptomMap = new HashMap<>();
            for (int i = 0; i < symptomsList.size(); i++) {
            	symptomMap.put(String.valueOf(i), symptomsList.get(i));
            }
            ehrModules.put("symptoms", symptomMap);
        }
        
        List<HealthCareVaccineResponseDTO> vaccineList =  healthCareVaccineService.getVaccineByVisitId(visitId);
        if (vaccineList != null && !vaccineList.isEmpty()) {
            Map<String, Object> vaccineMap = new HashMap<>();
            for (int i = 0; i < vaccineList.size(); i++) {
            	vaccineMap.put(String.valueOf(i), vaccineList.get(i));
            }
            ehrModules.put("vaccine", vaccineMap);
        }
		
        List<HealthCareVisitReasonResponseDTO> visitReasonList = healthCareVisitReasonService.getVisitReasonsByVisitId(visitId);
        if (visitReasonList != null && !visitReasonList.isEmpty()) {
            Map<String, Object> visitReasonMap = new HashMap<>();
            for (int i = 0; i < visitReasonList.size(); i++) {
            	visitReasonMap.put(String.valueOf(i), visitReasonList.get(i));
            }
            ehrModules.put("visitReason", visitReasonMap);
        }
        
        List<HealthCareGoalsDTO> goalsList = healthCareGoalsService.getGoalsByVisitId(visitId);
        if (goalsList != null && !goalsList.isEmpty()) {
            Map<String, Object> goalsMap = new HashMap<>();
            for (int i = 0; i < goalsList.size(); i++) {
            	goalsMap.put(String.valueOf(i), goalsList.get(i));
            }
            ehrModules.put("goals", goalsMap);
        }
        
        List<HealthCareDeliveryDTO> notesList = healthCareDeliveryService.getDeliveryNotes(visitId);
        if (notesList != null && !notesList.isEmpty()) {
            Map<String, Object> notesMap = new HashMap<>();
            for (int i = 0; i < notesList.size(); i++) {
            	notesMap.put(String.valueOf(i), notesList.get(i));
            }
            ehrModules.put("notes", notesMap);
        }
        
        List<HealthCareSocialDTO> socialHistoryList = healthCareSocialService.getSocialHistoryVisits(visitId);
        if (socialHistoryList != null && !socialHistoryList.isEmpty()) {
        	Map<String, Object> socialHistoryMap = new HashMap<>();
            for (int i = 0; i < socialHistoryList.size(); i++) {
            	socialHistoryMap.put(String.valueOf(i), socialHistoryList.get(i));
            }
            ehrModules.put("socialHistory", socialHistoryMap);
        }
        
        List<HealthCareFamilyDTO> familyHealthList = healthCareFamilyService.getFamilyByVisitId(visitId);
        if (familyHealthList != null && !familyHealthList.isEmpty()) {
        	Map<String, Object> familyHealthMap = new HashMap<>();
            for (int i = 0; i < familyHealthList.size(); i++) {
            	familyHealthMap.put(String.valueOf(i), familyHealthList.get(i));
            }
            ehrModules.put("familyHealth", familyHealthMap);
        }
        
        Object labOrderListObj = healthCareLabOrderService.getLabOrderByVisitId(visitId,false);
        if (labOrderListObj instanceof List<?> labOrderList && !labOrderList.isEmpty()) {
            Map<String, Object> labOrderMap = new HashMap<>();
            for (int i = 0; i < labOrderList.size(); i++) {
                labOrderMap.put(String.valueOf(i), labOrderList.get(i));
            }
            ehrModules.put("labOrder", labOrderMap);
        }
        
        List<HealthCareStatusDTO> statusList = healthCareStatusService.getStatusByVisitId(visitId);
        if (statusList != null && !statusList.isEmpty()) {
        	Map<String, Object> statusMap = new HashMap<>();
            for (int i = 0; i < statusList.size(); i++) {
            	statusMap.put(String.valueOf(i), statusList.get(i));
            }
            ehrModules.put("status", statusMap);
        }
        
        List<MedicationQueryDTO> medicationList = medicationService.getMedicationDetailsByVisitId(visitId);
        if (medicationList != null && !medicationList.isEmpty()) {
        	Map<String, Object> medicationMap = new HashMap<>();
            for (int i = 0; i < medicationList.size(); i++) {
            	medicationMap.put(String.valueOf(i), medicationList.get(i));
            }
            ehrModules.put("medications", medicationMap);
        }
        
		List <HealthCareDirectivesDTO> treatmentPlanList = healthCareDirectivesService.getDirectives(patientPartyId, visitId);
		if (treatmentPlanList != null && !treatmentPlanList.isEmpty()) {
        	Map<String, Object> treatmentPlanMap = new HashMap<>();
            for (int i = 0; i < treatmentPlanList.size(); i++) {
            	treatmentPlanMap.put(String.valueOf(i), treatmentPlanList.get(i));
            }
            ehrModules.put("treatmentPlan", treatmentPlanMap);
	    }

       List <HealthCareClinicalHistoryDTO> pastClinicalHistoryList = healthCareClinicalHistoryService.getClinicalHistory(patientPartyId);
       if (pastClinicalHistoryList != null && !pastClinicalHistoryList.isEmpty()) {
       	Map<String, Object> pastClinicalHistoryMap = new HashMap<>();
           for (int i = 0; i < pastClinicalHistoryList.size(); i++) {
        	   pastClinicalHistoryMap.put(String.valueOf(i), pastClinicalHistoryList.get(i));
           }
           ehrModules.put("pastClinicalHistory", pastClinicalHistoryMap);
	    }
       
       List<HealthCareReferDTO> referList = healthCareReferService.getReferByVisitId(visitId);
       if (referList != null && !referList.isEmpty()) {
          	Map<String, Object> referMap = new HashMap<>();
              for (int i = 0; i < referList.size(); i++) {
            	  referMap.put(String.valueOf(i), referList.get(i));
              }
              ehrModules.put("referal", referMap);
   	    }
       
       ResponseEntity<List<Map<String, Object>>> physicalResponse =  healthCarePhysicalExaminationService.getListPhysicalExamination(visitId);
       List<Map<String, Object>> physicalList = physicalResponse.getBody();

       if (physicalList != null && !physicalList.isEmpty()) {
           Map<String, Object> physicalMap = new HashMap<>();
           for (int i = 0; i < physicalList.size(); i++) {
        	   physicalMap.put(String.valueOf(i), physicalList.get(i));
           }
           ehrModules.put("physical", physicalMap);
       }
       
       if(!AppConstants.BASIC.equals(Utils.formatSubscriptionPlan(CurrentUserUtils.getPlan()))) {
           ResponseEntity<List<Map<String, Object>>> attchFileResponse =  healthCareAttachFileService.getListAttachFileWithVisitId(visitId);
           List<Map<String, Object>> attachFileList = attchFileResponse.getBody();

           if (attachFileList != null && !attachFileList.isEmpty()) {
               Map<String, Object> attachFileListMap = new HashMap<>();
               for (int i = 0; i < attachFileList.size(); i++) {
            	   attachFileListMap.put(String.valueOf(i), attachFileList.get(i));
               }
               ehrModules.put("attachFile", attachFileListMap);
           }
       }
       
       List<ImplantableDeviceResponseDTO> implantableList = healthCareImplantableDevicesService.getImplantableDevicesByVisit(visitId);
       if (implantableList != null && !implantableList.isEmpty()) {
          	Map<String, Object> implantableMap = new HashMap<>();
              for (int i = 0; i < implantableList.size(); i++) {
            	  implantableMap.put(String.valueOf(i), implantableList.get(i));
              }
              ehrModules.put("implantableDevices", implantableMap);
   	    }
       
       List<HealthCareMedicalIssuesDTO> rosList = healthCareMedicalIssuesService.getMedicalIssueByVisitId(visitId);
       if (rosList != null && !rosList.isEmpty()) {
            Map<String, Object> rosMap = new HashMap<>();
              for (int i = 0; i < rosList.size(); i++) {
                  rosMap.put(String.valueOf(i), rosList.get(i));
              }
              ehrModules.put("ros", rosMap);
        }
       

       
        return ResponseEntity.ok(Map.of("ehr", ehrModules));

    }
    
    @GetMapping("/ehr-info")
    public ResponseEntity<Map<String, Object>> getPatientInfo(
            @RequestParam("patientPartyId") String patientPartyId,
            @RequestParam(value = "visitId", required = false) String visitId) {

        Map<String, Object> response = new HashMap<>();
        try {
            // Call your custom service method to fetch patient info
            Map<String, Object> patientInfo = healthCareVisitService.getPatientPersonalInfo(patientPartyId, visitId);

            response.put("status", "success");
            response.put("data", patientInfo);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping("/complete")
    public ResponseEntity<ResponseEntity<Map<String, Object>>> completeEHR(@RequestBody VisitCompleteDTO request) {
    	 ResponseEntity<Map<String, Object>> response = healthCareVisitService.completeEHRVisit(request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete/{visitId}")
    public ResponseDTO<Object> deleteEHR(@PathVariable("visitId") String visitId) {
    	 return healthCareVisitService.deleteEHR(visitId);
    }
    
    @GetMapping("/list/{patientPartyId}")
    public ResponseEntity<List<Object[]>> getVisitSummaries(@PathVariable("patientPartyId") String patientPartyId) {
    	return healthCareVisitService.getVisitSummaries(patientPartyId);
    }
    
	 @PostMapping("/import-health-record") 
     public ResponseEntity<ResponseEntity<String>> importNewHealthRecord(@RequestParam("patientId") String patientId) {
         return ResponseEntity.status(200).body(healthCareVisitService.importNewHealthRecord(patientId));
     }
	 
    @GetMapping("/ehr-verify-patient")
    public ResponseEntity<Map<String, Object>> getPatientIdByVisitId(@RequestParam(value = "visitId") String visitId) {

        Map<String, Object> response = new HashMap<>();
        try {
            // Call your custom service method to fetch patient info
            Map<String, Object> patientInfo = healthCareVisitService.getPatientIdByVisitId(visitId);

            response.put("status", "success");
            response.put("data", patientInfo);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping("/verify-patient-mobile")
    public ResponseEntity<Map<String, Object>> getMobileNumberByPatientId(@RequestParam(value = "patientId") String patientId) {

        Map<String, Object> response = new HashMap<>();
        try {
            // Call your custom service method to fetch patient info
            Map<String, Object> patientInfo = healthCareVisitService.getMobileNumberByPatientId(patientId);

            response.put("status", "success");
            response.put("data", patientInfo);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
	 @PostMapping("/otp") 
     public ResponseEntity<Map<String, Object>> saveAndGetOTP(@RequestParam("patientId") String patientId) {
		 
		 Map<String, Object> response = new HashMap<>();
	        try {
	            // Call your custom service method to fetch patient info
	            Map<String, Object> patientInfo = healthCareVisitService.saveAndGetOTP(patientId);

	            response.put("status", "success");
	            response.put("data", patientInfo);
	            return ResponseEntity.ok(response);

	        } catch (Exception e) {
	            response.put("status", "error");
	            response.put("message", e.getMessage());
	            return ResponseEntity.status(500).body(response);
	        }
     }


}

