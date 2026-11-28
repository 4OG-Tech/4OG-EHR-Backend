package com.health.medicalrecord.controller;

import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.health.medicalrecord.dto.ProcedureRequestDTO;
import com.health.medicalrecord.dto.SendEmailLabDTO;
import com.health.medicalrecord.dto.SendEmailPharmacyDTO;
import com.health.medicalrecord.dto.VitalsDto;
import com.health.external.dto.ResponseDTO;
import com.health.laborder.service.LabOrderService;
import com.health.medicalrecord.dto.HealthCareAlertDTO;
import com.health.medicalrecord.dto.HealthCareAllergyRequestDTO;
import com.health.medicalrecord.dto.HealthCareAllergyResponseDTO;
import com.health.medicalrecord.dto.HealthCareAmendmentDTO;
import com.health.medicalrecord.dto.HealthCareClinicalHistoryDTO;
import com.health.medicalrecord.dto.HealthCareCustomFormRequestDto;
import com.health.medicalrecord.dto.HealthCareCustomFormResponseDto;
import com.health.medicalrecord.dto.HealthCareDeliveryDTO;
import com.health.medicalrecord.dto.HealthCareDiagnosisRequestDTO;
import com.health.medicalrecord.dto.HealthCareDiagnosisResponseDTO;
import com.health.medicalrecord.dto.HealthCareResultDTO;
import com.health.medicalrecord.dto.HealthCareSocialDTO;
import com.health.medicalrecord.dto.HealthCareDirectivesDTO;
import com.health.medicalrecord.dto.HealthCareGoalsDTO;
import com.health.medicalrecord.dto.HealthCareLabEmailAssignRequestDTO;
import com.health.medicalrecord.dto.HealthCareMedicalIssuesDTO;
import com.health.medicalrecord.dto.HealthCareReferDTO;
import com.health.medicalrecord.dto.HealthCareFamilyDTO;
import com.health.medicalrecord.dto.HealthCareStatusDTO;
import com.health.medicalrecord.dto.HealthCareVaccineDTO;
import com.health.medicalrecord.dto.HealthCareVaccineResponseDTO;
import com.health.medicalrecord.dto.HealthCareVisitReasonDTO;
import com.health.medicalrecord.dto.HealthCareVisitReasonResponseDTO;
import com.health.medicalrecord.dto.HealthCareSymptomRequestDTO;
import com.health.medicalrecord.dto.HealthCareSymptomResponseDTO;
import com.health.medicalrecord.dto.ImplantableDeviceRequestDTO;
import com.health.medicalrecord.dto.ImplantableDeviceResponseDTO;
import com.health.medicalrecord.dto.LabTestOrderDTO;
import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.medicalrecord.dto.MedicationQueryDTO;
import com.health.medicalrecord.dto.MedicationRequestDTO;
import com.health.medicalrecord.dto.MedicationResponseDTO;
import com.health.medicalrecord.dto.PharmacyDTO;
import com.health.medicalrecord.dto.PharmacyEmailListDTO;
import com.health.medicalrecord.dto.PharmacyOrderSentDTO;
import com.health.medicalrecord.service.HealthCareAlertService;
import com.health.medicalrecord.service.HealthCareAllergyService;
import com.health.medicalrecord.service.HealthCareAmendmentService;
import com.health.medicalrecord.service.HealthCareAttachFileService;
import com.health.medicalrecord.service.HealthCareClinicalHistoryService;
import com.health.medicalrecord.service.HealthCareCustomFormService;
import com.health.medicalrecord.service.HealthCareDeliveryService;
import com.health.medicalrecord.service.HealthCareDiagnosisService;
import com.health.medicalrecord.service.HealthCareDirectivesService;
import com.health.medicalrecord.service.HealthCareGoalsService;
import com.health.medicalrecord.service.HealthCareFamilyService;
import com.health.medicalrecord.service.HealthCareImplantableDevicesService;
import com.health.medicalrecord.service.HealthCareLabOrderService;
import com.health.medicalrecord.service.HealthCareMedicalIssuesService;
import com.health.medicalrecord.service.HealthCarePhysicalExaminationService;
import com.health.medicalrecord.service.HealthCareProcedureService;
import com.health.medicalrecord.service.HealthCareReferService;
import com.health.medicalrecord.service.HealthCareSocialService;
import com.health.medicalrecord.service.HealthCareStatusService;
import com.health.medicalrecord.service.HealthCareVaccineService;
import com.health.medicalrecord.service.HealthCareVisitReasonService;
import com.health.medicalrecord.service.HealthCareSymptomService;
import com.health.medicalrecord.service.HealthCareVitalService;
import lombok.RequiredArgsConstructor;
import com.health.medicalrecord.service.MedicalCodeService;
import com.health.medicalrecord.service.MedicalrecordLabelService;
import com.health.medicalrecord.service.MedicationService;
import com.health.medicalrecord.service.PharmacyEmailListService;
import com.health.pharmacyorder.service.PharmacyOrderService;
import com.health.util.CurrentUserUtils;

@RestController
@RequestMapping("/ehr")
@RequiredArgsConstructor
public class MedicalrecordController {
	
	private final HealthCareDiagnosisService healthCareDiagnosisService;
	private final HealthCareAllergyService healthCareAllergyService;
	private final MedicalCodeService medicalCodeService;
	private final HealthCareProcedureService healthCareProcedureService;
    private final HealthCareStatusService healthCareStatusService;
    private final HealthCareLabOrderService healthCareLabOrderService;
    private final HealthCareDirectivesService healthCareDirectivesService;
    private final HealthCareClinicalHistoryService healthCareClinicalHistoryService;
    private final HealthCareDeliveryService healthCareDeliveryService;
    private final HealthCarePhysicalExaminationService healthCarePhysicalExaminationService;
    private final HealthCareImplantableDevicesService healthCareImplantableDevicesService;
    private final HealthCareVaccineService healthCareVaccineService;
    private final HealthCareVitalService healthCareVitalService;
    private final HealthCareSymptomService healthCareSymptomService;
    private final HealthCareGoalsService healthCareGoalsService;
    private final HealthCareAttachFileService healthCareAttachFileService;
    private final HealthCareFamilyService healthCareFamilyService;
    private final HealthCareReferService healthCareReferService;
    private final MedicationService medicationService;
    private final HealthCareSocialService healthCareSocialService;
    private final HealthCareVisitReasonService healthCareVisitReasonService;
    private final HealthCareMedicalIssuesService healthCareMedicalIssuesService;
    private final LabOrderService labOrderService;
    private final PharmacyEmailListService pharmacyEmailListService;
    private final PharmacyOrderService pharmacyOrderService;
    private final HealthCareCustomFormService healthCareCustomFormService;
    private final HealthCareAlertService HealthCareAlertService;
    private final MedicalrecordLabelService medicalrecordLabelService;
    private final HealthCareAmendmentService healthCareAmendmentService;
    
    @GetMapping("/medical-code")
    public ResponseEntity<List<Map<String, Object>>> getCodes(
    		  @RequestParam(name = "codeType") String codeType,
    		  @RequestParam(name = "subType") String subType,
    		  @RequestParam(name = "search") String search){
	    return ResponseEntity.ok(medicalCodeService.getCodesByType(codeType, subType, search));
    }
    
    @GetMapping("/vitals")
    public ResponseEntity<List <VitalsDto>> getVitals(@RequestParam(name = "visitId") String visitId) {
        List<VitalsDto> response = healthCareVitalService.getVitalsByVisit(visitId);
        return response != null ? ResponseEntity.ok(response) : ResponseEntity.noContent().build();
    }

    
    @PostMapping("/vitals")
    public ResponseEntity<Object> saveVitals(@RequestBody VitalsDto dto) {
        return healthCareVitalService.saveVitals(dto);
    }
    
    @DeleteMapping("/vitals/{laboratoryId}")
	public ResponseDTO<Object> deleteVitals(@PathVariable("laboratoryId") String laboratoryId) {
        return healthCareVitalService.deleteVitals(laboratoryId);
    }
	
    //Procedure
	@GetMapping("/procedure")
    public ResponseEntity<List<Map<String, Object>>> getProcedureList(@RequestParam("visitId") String visitId) {
        return healthCareProcedureService.getProcedureList(visitId);
    }
	
	@PostMapping("/procedure")
    public ResponseEntity<Object> createProcedure(@RequestBody ProcedureRequestDTO procedureRequestDTO) {
        return healthCareProcedureService.saveProcedure(procedureRequestDTO);
    }
	
	@DeleteMapping("/procedure/{procedureId}")
    public ResponseEntity<Object> deleteProcedure(@PathVariable("procedureId") String procedureId) {
        return healthCareProcedureService.deleteProcedure(procedureId);
    }
	
	//Procedure Custom Code
	@GetMapping("/custom-code/procedure")
	public ResponseEntity<List<Map<String, Object>>> getCustomProcedureCode(@RequestParam("search") String search) {
        return healthCareProcedureService.getCustomProcedureCode(search);
    }
	
	
	//Physical Examination
	@GetMapping("/physical-examination")
	public ResponseEntity<List<Map<String, Object>>> getListPhysicalExamination(@RequestParam("healthCareVisitId") String healthCareVisitId) {
        return healthCarePhysicalExaminationService.getListPhysicalExamination(healthCareVisitId);
    }
	
	@PostMapping(value = "/physical-examination", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Object> savePhysicalExamination(
	        @RequestParam(value = "imageId", required = false) String imageId,
	        @RequestParam("patientPartyId") String patientPartyId,
	        @RequestParam(value = "healthCareVisitId", required = false) String healthCareVisitId,
	        @RequestParam(value = "finding", required = false) String finding,
	        @RequestParam(value = "notes", required = false) String notes,
	        @RequestParam(value = "bodyPart", required = false) String bodyPart,
	        @RequestParam(value = "addFavourites", required = false) String addFavourites,
	        @RequestPart(value = "file", required = false) MultipartFile file) {

	    return healthCarePhysicalExaminationService.savePhysicalExamination(
	        imageId, patientPartyId, healthCareVisitId, finding, notes, bodyPart, addFavourites, file
	    );
	}
	
	@DeleteMapping("/physical-examination/{imageId}")
	public ResponseEntity<Object> deletePhysicalExamination(@PathVariable("imageId") String imageId) {
	    return healthCarePhysicalExaminationService.deletePhysicalExamination(imageId);
	}

	//Attach File/ Document
	@GetMapping("/attach-file")
	public ResponseEntity<List<Map<String, Object>>> getListAttachFile(@RequestParam("healthCareVisitId") String healthCareVisitId) {
        return healthCareAttachFileService.getListAttachFileWithVisitId(healthCareVisitId);
    }
	
	@PostMapping(value = "/attach-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Object> saveAttachFile(
	        @RequestParam(value = "attachFileId", required = false) String attachFileId,
	        @RequestParam("patientPartyId") String patientPartyId,
	        @RequestParam(value = "healthCareVisitId", required = false) String healthCareVisitId,
	        @RequestParam("reportType") String reportType,
	        @RequestParam(value = "source", required = false) String source,
	        @RequestParam(value = "fileDescription", required = false) String fileDescription,
	        @RequestPart(value = "file", required = false) MultipartFile file) {
	    return healthCareAttachFileService.saveAttachFile(
	    		attachFileId, patientPartyId, healthCareVisitId, reportType, source, fileDescription, file
	    );
	}
	
	@DeleteMapping("/attach-file/{attachFileId}")
	public ResponseEntity<Object> deleteAttachFile(@PathVariable("attachFileId") String attachFileId) {
	    return healthCareAttachFileService.deleteAttachFile(attachFileId);
	}
	
	//get past EHR Problem Module Data
	@GetMapping("/problems")
	public ResponseEntity<List<HealthCareDiagnosisResponseDTO>> getDiagnosisByVisit(@RequestParam(value = "visitId") String visitId) {
		List <HealthCareDiagnosisResponseDTO> results = healthCareDiagnosisService.getDiagnosisByVisit(visitId);
	    return ResponseEntity.ok(results);
	}
	
	//the Problem Save And Update API Call
	@PostMapping("/problems") 
    public ResponseEntity<Object> saveDiagnosis(@RequestBody HealthCareDiagnosisRequestDTO healthCareDiagnosisRequestDTO) {
        return healthCareDiagnosisService.saveDiagnosis(healthCareDiagnosisRequestDTO);
    }
	
	//delete the Problem Data 
	@DeleteMapping("/problems/{diagnosisId}")
	public ResponseDTO<Object> deleteDiagnosis(@PathVariable(name = "diagnosisId") String diagnosisId) {
        return healthCareDiagnosisService.deleteDiagnosis(diagnosisId);
    }
	
//	//salt call for the problems table
//	@GetMapping("/problems/salt")
//	public ResponseEntity<List<HealthCareDiagnosisResponseDTO>> getPreviousDiagnosis(
//	    @RequestParam("patientPartyId") String patientPartyId,
//	    @RequestParam("doctorPartyId") String doctorPartyId,
//	    @RequestParam(value = "visitId", required = false) String visitId) {
//	    List<HealthCareDiagnosisResponseDTO> result = healthCareDiagnosisService.getPreviousDiagnosis(patientPartyId, doctorPartyId, visitId);
//	    return ResponseEntity.ok(result);
//	}
	
	
	@GetMapping("/problems/freetext")
    public ResponseEntity<List<String>> getFreeTextDiagnoses(@RequestParam("search") String search) {
        return ResponseEntity.ok(healthCareDiagnosisService.getFreeTextForDiagnoses(search));
    }
	
	@GetMapping("/allergy-reactions")
    public ResponseEntity<List<MedicalCodeDTO>> getAllergyReactions(
            @RequestParam("search") String searchString) {
        List<MedicalCodeDTO> results = healthCareAllergyService.searchAllergyReactions(searchString);
        return ResponseEntity.ok(results);
    }
	
	//get list for the Allergy Module
	@GetMapping("/allergy") 
	public List<HealthCareAllergyResponseDTO> getAllergiesByVisitId(@RequestParam("visitId") String visitId) {
	    return healthCareAllergyService.getAllergiesByVisitId(visitId);
	}

	//the allergy Save And Update API Call
	@PostMapping("/allergy") 
    public ResponseEntity<Object> saveAllergy(@RequestBody HealthCareAllergyRequestDTO healthCareAllergyRequestDTO) {
        return healthCareAllergyService.saveAllergy(healthCareAllergyRequestDTO);
    }
	
	//delete the Problem Data 
	@DeleteMapping("/allergy/{allergyId}")
    public ResponseDTO<Object> deleteAllergy(@PathVariable(name = "allergyId") String allergyId) {
        return  healthCareAllergyService.deleteAllergy(allergyId);
    }
	
	//status module here 
	@GetMapping("/status/{visitId}")
	public List<HealthCareStatusDTO> getStatusByVisitId(@PathVariable(name = "visitId") String visitId) {
	    return healthCareStatusService.getStatusByVisitId(visitId);
	}

	@PostMapping("/status")
    public ResponseEntity<Object> saveStatus(@RequestBody HealthCareStatusDTO healthCareStatusDTO) {
        return healthCareStatusService.saveStatus(healthCareStatusDTO);
    }
	 
	@DeleteMapping("/status/{statusId}")
	public ResponseDTO<Object> deleteStatus(@PathVariable(name = "statusId") String statusId) {
		return healthCareStatusService.deleteStatus(statusId);
	}

	//labOrder Module 
	@GetMapping("/lab-order/{visitId}")
	public Object getLabOrder(@PathVariable(name = "visitId") String visitId) {
		 return healthCareLabOrderService.getLabOrderByVisitId(visitId,true);
	} 
	 
	@PostMapping("/lab-order")
	public ResponseEntity<Object> saveLabOrder(@RequestBody LabTestOrderDTO labTestOrderDTO) {
	    return healthCareLabOrderService.saveLabOrder(labTestOrderDTO);
	}
	
	@DeleteMapping("/lab-order/{laboratoryId}")
	public ResponseDTO<Object> deleteLabOrder(@PathVariable(name = "laboratoryId") String healthCareLaboratoryId) {
	     return healthCareLabOrderService.deleteLabOrder(healthCareLaboratoryId);
	}
	
	//add lab
	@GetMapping("/lab-order/lab")
	public List<HealthCareLabEmailAssignRequestDTO> getLabContactDetails(@RequestParam(value = "search", required = false) String search) {
		return  healthCareLabOrderService.getLabContactsBySearchString(CurrentUserUtils.getPartyId(), search);
	}
	 
	@PostMapping("/lab-order/lab")
    public ResponseEntity<Object> saveFaouriteLabEmail(@RequestBody HealthCareLabEmailAssignRequestDTO dto) {
        return healthCareLabOrderService.saveNewFavoriteLab(dto);
    }
	
	@DeleteMapping("/lab-order/lab/{labId}")
	public ResponseDTO<Object> deleteFavoriteLab(@PathVariable(name = "labId") String labId) {
		return healthCareLabOrderService.deleteFavoriteLab(labId);
	}
	
	// lab result
	@PostMapping("/lab-order-result")
	public ResponseEntity<Object> saveLabResult(@RequestBody HealthCareResultDTO healthCareResultDTO) {
	    return healthCareLabOrderService.saveTestResult(healthCareResultDTO);
	}
	
	@PutMapping("/lab-order-result")
	public ResponseEntity<Object> updateLabResult(@RequestBody HealthCareResultDTO healthCareResultDTO) {
	    return healthCareLabOrderService.updateTestResult(healthCareResultDTO);
	}

	@DeleteMapping("/lab-order-result/{resultId}")
	public ResponseDTO<Object> deleteLabResult(@PathVariable("resultId") String resultId) {
	    return healthCareLabOrderService.deleteLabResult(resultId);
	}

	//send email lab
	@PostMapping("/send-email-lab")
	public ResponseEntity<Object> sendLabToTechnician(@RequestBody SendEmailLabDTO sendEmailLabDTO) {
	    return healthCareLabOrderService.sendLabToTechnician(sendEmailLabDTO);
	}
	
	//send lab
    @PostMapping("/send-lab")
    public ResponseEntity<Object> sendLabOrder(@RequestBody Map<String, String> request) {
        return labOrderService.sendLabOrder(request);
    }

	
	 //Treatment Plan Module
	 
	@GetMapping("/directives")
	public ResponseEntity<List<HealthCareDirectivesDTO>> getDirectives( @RequestParam("patientPartyId") String patientPartyId,@RequestParam("healthCareVisitId") String healthCareVisitId) {
		List <HealthCareDirectivesDTO> results = healthCareDirectivesService.getDirectives(patientPartyId, healthCareVisitId);
	    return ResponseEntity.ok(results);
	}
 
	@PostMapping("/directives") 
    public ResponseEntity<Object> saveDirectives(@RequestBody HealthCareDirectivesDTO healthCareDirectivesDTO) {
        return healthCareDirectivesService.saveDirectives(healthCareDirectivesDTO);
    }
 
	@DeleteMapping("/directives/{directiveId}")
	public ResponseDTO<Object> deleteDirectives(@PathVariable(name = "directiveId") String directiveId) {
        return healthCareDirectivesService.deleteDirectives(directiveId);
    }
	
	// Past Clinical History
	@GetMapping("/clinical-history")
	public ResponseEntity<List<HealthCareClinicalHistoryDTO>> getClinicalHistory( @RequestParam("patientPartyId") String patientPartyId) {
		List <HealthCareClinicalHistoryDTO> results = healthCareClinicalHistoryService.getClinicalHistory(patientPartyId);
	    return ResponseEntity.ok(results);
	}
	
	@PostMapping("/clinical-history") 
    public ResponseEntity<Object> saveClinicalHistory(@RequestBody HealthCareClinicalHistoryDTO healthCareClinicalHistoryDTO) {
        return healthCareClinicalHistoryService.saveClinicalHistory(healthCareClinicalHistoryDTO);
    }
	
	@DeleteMapping("/clinical-history/{clinicalHistoryId}")
	public ResponseDTO<Object> deleteClinicalHistory(@PathVariable(name = "clinicalHistoryId") String clinicalHistoryId) {
        return healthCareClinicalHistoryService.deleteClinicalHistory(clinicalHistoryId);
    }
	
	// Delivery Notes/Instructions
	
	@GetMapping("/deliveryNotes")
	public ResponseEntity<List<HealthCareDeliveryDTO>> getDeliveryNotes(@RequestParam("healthCareVisitId") String healthCareVisitId) {
		List <HealthCareDeliveryDTO> results = healthCareDeliveryService.getDeliveryNotes(healthCareVisitId);
	    return ResponseEntity.ok(results);
	}
	
	@PostMapping("/deliveryNotes") 
    public ResponseEntity<Object> saveDeliveryNotes(@RequestBody HealthCareDeliveryDTO healthCareDeliveryDTO) {
        return healthCareDeliveryService.saveDeliveryNotes(healthCareDeliveryDTO);
    }
	
	@DeleteMapping("/deliveryNotes/{deliveryNotesId}")
	public ResponseDTO<Object> deleteDeliveryNotes(@PathVariable(name = "deliveryNotesId") String deliveryNotesId) {
        return healthCareDeliveryService.deleteDeliveryNotes(deliveryNotesId);
    }
	
	@GetMapping("/symptoms")
	public ResponseEntity<List<HealthCareSymptomResponseDTO>> getHealthCareSymptom(@RequestParam(value = "visitId") String visitId) {
		List<HealthCareSymptomResponseDTO> results = healthCareSymptomService.getHealthCareSymptom(visitId);
	    return ResponseEntity.ok(results);
	}
	
	@PostMapping("/symptoms") 
    public ResponseEntity<Object> saveSymptom(@RequestBody HealthCareSymptomRequestDTO healthCareSymptomRequestDTO) {
        return healthCareSymptomService.saveSymptoms(healthCareSymptomRequestDTO);
    }
	
	@DeleteMapping("/symptoms/{symptomId}")
    public ResponseEntity<Object> deleteSymptom(@PathVariable(name = "symptomId") String symptomId) {
		ResponseDTO<Object> results =  healthCareSymptomService.deleteSymptom(symptomId);
        return ResponseEntity.ok(results);
    }
	
	@GetMapping("/implantabledevices")
    public ResponseEntity<List<ImplantableDeviceResponseDTO>> getImplantableDevices(
            @RequestParam("patientPartyId") String patientPartyId,
            @RequestParam("visitId") String visitId) {

        List<ImplantableDeviceResponseDTO> deviceList = healthCareImplantableDevicesService.getImplantableDevices(patientPartyId, visitId);
        return ResponseEntity.ok(deviceList);
    }
	
	 @PostMapping("/implantabledevices")
     public ResponseEntity<Object> saveOrUpdateDevice(@RequestBody ImplantableDeviceRequestDTO device) {
        return  healthCareImplantableDevicesService.saveDevice(device);
     }
	 
	 @DeleteMapping("/implantabledevices/{implantabledeviceId}")
     public ResponseEntity<Object> deleteDevices(@PathVariable(name = "implantabledeviceId") String implantabledeviceId) {
		ResponseDTO<Object> results =  healthCareImplantableDevicesService.deleteDevice(implantabledeviceId);
        return ResponseEntity.ok(results);
     }
	 
	 
	 @GetMapping("/family")
     public List<HealthCareFamilyDTO> getFamilyByVisitId(@RequestParam("visitId") String visitId) {
        return healthCareFamilyService.getFamilyByVisitId(visitId);
     }
	 
	 @GetMapping("/family/freetext")
     public ResponseEntity<List<MedicalCodeDTO>> findFreeTextFamilyByDoctorAndSearch(@RequestParam("search") String search) {
       return ResponseEntity.ok(healthCareFamilyService.findFreeTextFamilyByDoctorAndSearch(search));
     }
	 
	 @PostMapping("/family")
     public ResponseEntity<Object> saveAndUpdateFamily(@RequestBody HealthCareFamilyDTO familyDTO) {
        return  healthCareFamilyService.saveAndUpdateFamily(familyDTO);
     }
	 
	 @DeleteMapping("/family/{familyId}")
     public ResponseEntity<Object> deletefamily(@PathVariable(name ="familyId") String familyId) {
		ResponseDTO<Object> results =  healthCareFamilyService.deletefamily(familyId);
        return ResponseEntity.ok(results);
     }
	 //Vaccine
	 @PostMapping("/vaccine")
	    public ResponseEntity<Object> saveVaccine(@RequestBody HealthCareVaccineDTO healthCareVaccineDTO) {
	        return  healthCareVaccineService.saveVaccine(healthCareVaccineDTO);
	    }
	 
	 @GetMapping("/vaccine/{visitId}")
	 public List<HealthCareVaccineResponseDTO> getVaccineById(@PathVariable(name = "visitId") String visitId) {
		return healthCareVaccineService.getVaccineByVisitId(visitId);
	 }
	 
	 @DeleteMapping("/vaccine/{vaccineId}")
	 public ResponseDTO<Object> deleteVaccine(@PathVariable(name = "vaccineId") String vaccineId) {
	     return healthCareVaccineService.deleteVaccine(vaccineId);
	 }
	 
	 @GetMapping("/medications/{visitId}")
	 public ResponseEntity<List<MedicationQueryDTO>> getMedicationsByVisitId(@PathVariable("visitId") String visitId) {
        List<MedicationQueryDTO> medications = medicationService.getMedicationDetailsByVisitId(visitId);
        return ResponseEntity.ok(medications);
	 }
	 
	 @PostMapping("/medications")
	 public ResponseEntity<MedicationResponseDTO> createMedication(@RequestBody MedicationRequestDTO dto) {
	     MedicationResponseDTO response = medicationService.saveandUpdateMedication(dto);
	     return ResponseEntity.ok(response);
	 }

	 @PutMapping("/medications")
	 public ResponseEntity<MedicationResponseDTO> updateMedication(@RequestBody MedicationRequestDTO dto) {
	     MedicationResponseDTO response = medicationService.saveandUpdateMedication(dto);
	     return ResponseEntity.ok(response);
	 }
	 
	 @DeleteMapping("/medications")
	 public ResponseEntity<Map<String, Object>> deleteMedication(
	         @RequestParam("deliveryId") String healthCareDeliveryId,
	         @RequestParam("drugId") String drugId) {

	     boolean deleted = medicationService.deleteMedication(healthCareDeliveryId, drugId);

	     if (deleted) {
	         return ResponseEntity.ok(Map.of(
	             "status", 200,
	             "message", "Medication deleted successfully"
	         ));
	     } else {
	         return ResponseEntity.badRequest().body(Map.of(
	             "status", 400,
	             "error", "Failed to delete medication"
	         ));
	     }
	 }
	 
	 @PostMapping("/medications/email-pharmacy")
     public ResponseEntity<?> addPharmacy(@RequestBody PharmacyEmailListDTO dto) {
        String message = pharmacyEmailListService.addPharmacy(dto);
        return ResponseEntity.ok(new Response(200, message));
     }

     @PutMapping("/medications/email-pharmacy/{pharmacyId}")
     public ResponseEntity<?> updatePharmacy(@PathVariable(name = "pharmacyId") String pharmacyId, @RequestBody PharmacyEmailListDTO dto) {
        String message = pharmacyEmailListService.updatePharmacy(pharmacyId, dto);
        return ResponseEntity.ok(new Response(200, message));
     }

     @GetMapping("/medications/email-pharmacy")
     public ResponseEntity<?> getEmailPharmacies(@RequestParam(value = "search", required = false) String search) {
         return ResponseEntity.ok(pharmacyEmailListService.getPharmacies(search));
     }
     
     @DeleteMapping("/medications/email-pharmacy/{pharmacyId}")
     public ResponseEntity<?> deletePharmacy(@PathVariable(name = "pharmacyId") String pharmacyId) {
        String message = pharmacyEmailListService.deletePharmacy(pharmacyId);
        return ResponseEntity.ok(new Response(200, message));
     }
     record Response(int status, String message) {}
     
     @PostMapping("/medications/email-pharmacy/send")
     public ResponseEntity<Object> emailDrugsToPharmacy(@RequestBody SendEmailPharmacyDTO SendEmailPharmacyDTO) {
         return pharmacyEmailListService.sendEmailDrugsToPharmacy(SendEmailPharmacyDTO);
     }
     
     @GetMapping("/medications/pharmacy-lists")
     public List<PharmacyDTO> getPharmacies() {
         return pharmacyOrderService.getPharmacies();
     }
     
     @PutMapping("/medications/pharmacy-order/send")
     public ResponseEntity<Object> updateStatus(@RequestBody PharmacyOrderSentDTO dto) {
	    return pharmacyOrderService.sendPharmacyOrder(dto);
     }
     
	 @GetMapping("/visit-reason/{visitId}")
	 public List<HealthCareVisitReasonResponseDTO> getVisitReasons(@PathVariable(name = "visitId") String visitId) {
		 return healthCareVisitReasonService.getVisitReasonsByVisitId(visitId);
	 }
	 
	 @RequestMapping(value = "/visit-reason", method = {RequestMethod.POST, RequestMethod.PUT})
	 public ResponseEntity<HealthCareVisitReasonDTO> createOrUpdateVisitReason(@RequestBody HealthCareVisitReasonDTO dto) {
		 HealthCareVisitReasonDTO response = healthCareVisitReasonService.createOrUpdateVisitReason(dto);
        return ResponseEntity.ok(response);
	 }	 
	 
	 @DeleteMapping("/visit-reason/{healthCareVisitReasonId}")
	 public ResponseDTO<Object> deleteVisitReason(@PathVariable(name = "healthCareVisitReasonId") String healthCareVisitReasonId) {
	     return healthCareVisitReasonService.deleteVisitReason(healthCareVisitReasonId);
	 }

	 //Goals
	 @PostMapping("/goals")
     public ResponseEntity<Object> saveGoals(@RequestBody HealthCareGoalsDTO healthCareGoalsDTO) {
        return  healthCareGoalsService.saveHealthCareGoal(healthCareGoalsDTO);
	 }
	 
	 @GetMapping("/goals/{visitId}")
	 public List<HealthCareGoalsDTO> getGoals(@PathVariable(name = "visitId") String visitId) {
		return healthCareGoalsService.getGoalsByVisitId(visitId);
	 }
	 
	 @DeleteMapping("/goals/{goalsId}")
	 public ResponseDTO<Object> deleteGoals(@PathVariable(name = "goalsId") String goalsId) {
	     return healthCareGoalsService.deleteGoals(goalsId);
	 }
	 
	 //Refer
	 @PostMapping("/referral")
     public ResponseEntity<Object> saveRefer(@RequestBody HealthCareReferDTO healthCareReferDTO) {
        return  healthCareReferService.savePartyRefer(healthCareReferDTO);
	 }
	 
	 @GetMapping("/referral/{visitId}")
	 public List<HealthCareReferDTO> getReferList(@PathVariable(name = "visitId") String visitId) {
		return healthCareReferService.getReferByVisitId(visitId);
	 }
	 
	 @DeleteMapping("/referral/{referralId}")
	 public ResponseDTO<Object> deleteRefer(@PathVariable(name = "referralId") String referralId) {
	     return  healthCareReferService.deleteReferById(referralId);
	 }
	 
	 //Social
	@GetMapping("/social")
    public List<HealthCareSocialDTO> getSocialList(@RequestParam("visitId") String visitId) {
        return healthCareSocialService.getSocialHistoryVisits(visitId);
    }
	
	@PostMapping("/social")
    public ResponseEntity<Object> createSocial(@RequestBody HealthCareSocialDTO healthCareSocialDTO) {
        return healthCareSocialService.saveSocial(healthCareSocialDTO);
    }
	
	@DeleteMapping("/social/{socialId}")
    public ResponseEntity<Object> deleteSocial(@PathVariable("socialId") String socialId) {
        return healthCareSocialService.deleteSocial(socialId);
    }
	
	//ROS
	@GetMapping("/ros/{visitId}")
    public List<HealthCareMedicalIssuesDTO> getRosData(@PathVariable(name = "visitId") String visitId) {
        return healthCareMedicalIssuesService.getMedicalIssueByVisitId(visitId);
    }

	 @PostMapping("/ros")
     public ResponseEntity<Object> saveRos(@RequestBody HealthCareMedicalIssuesDTO healthCareMedicalIssuesDTO) {
        return  healthCareMedicalIssuesService.saveHealthCareMedicalIssues(healthCareMedicalIssuesDTO);
	 }
	 
	 @DeleteMapping("/ros/{medicalIssueId}")
	 public ResponseDTO<Object> deleteRos(@PathVariable(name = "medicalIssueId") String medicalIssueId) {
	     return  healthCareMedicalIssuesService.deleteMedicalIssue(medicalIssueId);
	 }
	 
	 //FORMS
	 @PostMapping("/form")
	 public ResponseEntity<Object> createForm(@RequestBody HealthCareCustomFormRequestDto requestDTO) {
		 return healthCareCustomFormService.saveForm(requestDTO);
	 }
	 
	 @PutMapping("/form")
	 public ResponseEntity<Object> updateForm(@RequestBody HealthCareCustomFormRequestDto requestDTO) {
		 return healthCareCustomFormService.updateForm(requestDTO);
	 }
	 		 
	 @GetMapping("/forms/{partyId}")
	 public Page<HealthCareCustomFormResponseDto> getForms(
			 @PathVariable(name = "partyId") String partyId,
			 @RequestParam(name = "page", defaultValue = "0") int page,
			 @RequestParam(name = "size", defaultValue = "10") int size) {
		 return healthCareCustomFormService.getForms(partyId, page, size);
	 }
	 
	 @GetMapping("/formscustomer/{partyId}")
	 public List<HealthCareCustomFormResponseDto> getFormsCustomer( @PathVariable("partyId") String partyId) {
	         return healthCareCustomFormService.getFormsCustomer(partyId);	     
	 }
	 	 
	 @GetMapping("/formsehr/{partyId}")
	 public List<HealthCareCustomFormResponseDto> getForms( @PathVariable("partyId") String partyId) {
	         return healthCareCustomFormService.getForms(partyId);	     
	 }
 
	 @DeleteMapping("/form/{formId}")
	 public ResponseDTO<Object> deleteForm(@PathVariable(name = "formId") String formId) {		 
		 return  healthCareCustomFormService.deleteForm(formId);
	 }
	 
	 @DeleteMapping("/formehr/{formId}")
	 public ResponseDTO<Object> deleteFormEHR(@PathVariable(name = "formId") String formId,
			 @RequestParam(name = "visitId", required = true) String visitId,
	         @RequestParam(name = "patientPartyId", required = true) String patientPartyId) {		 
		 return  healthCareCustomFormService.deleteFormEHR(formId, visitId, patientPartyId);
	 }
	 
	 @DeleteMapping("/formehrdata/{formId}")
	 public ResponseDTO<Object> deleteFormEHRData(@PathVariable(name = "formId") String formId) {		 
		 return  healthCareCustomFormService.deleteFormEHRData(formId);
	 }
	 
	 @PostMapping("/formehr")
	 public ResponseEntity<Object> addFormEHR(@RequestBody HealthCareCustomFormRequestDto requestDTO) {
		 return healthCareCustomFormService.addFormEHR(requestDTO);
	 }
	 
	 @PostMapping("/formehrdata")
	 public ResponseEntity<Object> addFormEHRData(@RequestBody HealthCareCustomFormRequestDto requestDTO) {
		 return healthCareCustomFormService.addFormEHRData(requestDTO);
	 }
	 
	 @PutMapping("/formehrdata")
	 public ResponseEntity<Object> updateFormEHRData(@RequestBody HealthCareCustomFormRequestDto requestDTO) {
		 return healthCareCustomFormService.addFormEHRData(requestDTO);
	 }
	 
	 @GetMapping("/formehrdata/{visitId}")
	 public Map<String, Object> getFormsEHRData( @PathVariable("visitId") String visitId) {
	         return healthCareCustomFormService.getFormsEHRData(visitId);	     
	 }
	//alert Module 
	@GetMapping("/alert/{visitId}")
	public Object getAlert(@PathVariable(name = "visitId") String visitId) {
		 return HealthCareAlertService.getAlertsByVisitId(visitId);
	}
	 
	@PostMapping("/alert")
	public ResponseEntity<Object> saveAlert(@RequestBody HealthCareAlertDTO HealthCareAlertDTO) {
	    return HealthCareAlertService.saveAlert(HealthCareAlertDTO);
	}
	
	@DeleteMapping("/alert/{healthCareAlertId}")
	public ResponseDTO<Object> deleteAlert(@PathVariable(name = "healthCareAlertId") String healthCareAlertId) {
	     return HealthCareAlertService.deleteAlert(healthCareAlertId);
	}
	   
    @PostMapping("/amendment")
    public ResponseEntity<Object> saveAmendment(@RequestBody HealthCareAmendmentDTO healthCareAmendmentDTO) {
        return healthCareAmendmentService.saveandUpdateAmendment(healthCareAmendmentDTO);
    }
    
    @DeleteMapping("/amendment/{healthCareAmendmentId}")
    public ResponseDTO<Object> deleteAmendment(@PathVariable(name = "healthCareAmendmentId") String healthCareAmendmentId) {
         return healthCareAmendmentService.deleteAmendment(healthCareAmendmentId);
    }
    
    @GetMapping("/amendment/{visitId}")
    public Object getAmendmentByVisitId(@PathVariable(name = "visitId") String visitId) {
        return healthCareAmendmentService.getAmendmentByVisitId(visitId);
   }
    
	//ehr labels
	@GetMapping("/labels/{module}")
	public Object getehrLabels(@PathVariable(name = "module") String module) {
		 return medicalrecordLabelService.getEHRLabels(module);
	}

	//ehr labels edit
	@PutMapping("/labels/{labelId}")
	public ResponseEntity<Object> getehrLabels(@PathVariable(name = "labelId") String labelId, @RequestParam("labelName") String labelName) {
		 return medicalrecordLabelService.editLabel(labelId, labelName);
	}
	//ehr labels delete
	@DeleteMapping("/labels/{labelId}")
	public ResponseEntity<Object> deleteehrLabels(@PathVariable(name = "labelId") String labelId, @RequestParam("labelName") String labelName) {
		 return medicalrecordLabelService.deleteLabel(labelId, labelName);
	}
}

