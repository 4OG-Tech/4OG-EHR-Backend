package com.health.settings.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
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
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.FavoriteLabDTO;
import com.health.medicalrecord.dto.FavouriteVisitReasonDTO;
import com.health.medicalrecord.dto.HealthCareDeliveryNoteAssignDTO;
import com.health.medicalrecord.dto.HealthCareDiagnosisAssignDTO;
import com.health.medicalrecord.dto.HealthCareDirectivesAssignDTO;
import com.health.medicalrecord.dto.HealthCareDrugAssignDTO;
import com.health.medicalrecord.dto.HealthCareGoalsAssignDTO;
import com.health.medicalrecord.dto.HealthCareReferAssignDTO;
import com.health.medicalrecord.dto.HealthCareStatusDTO;
import com.health.medicalrecord.dto.HealthCareStatusFavoriteDTO;
import com.health.medicalrecord.dto.HealthCareSymptomAssignDTO;
import com.health.medicalrecord.dto.HealthCareVaccineAssignDTO;
import com.health.medicalrecord.dto.ProcedureAssignRequestDTO;
import com.health.medicalrecord.service.HealthCareDeliveryService;
import com.health.medicalrecord.service.HealthCareDiagnosisService;
import com.health.medicalrecord.service.HealthCareDirectivesService;
import com.health.medicalrecord.service.HealthCareGoalsService;
import com.health.medicalrecord.service.HealthCareLabOrderService;
import com.health.medicalrecord.service.HealthCarePhysicalExaminationService;
import com.health.medicalrecord.service.HealthCareProcedureService;
import com.health.medicalrecord.service.HealthCareReferService;
import com.health.medicalrecord.service.HealthCareStatusService;
import com.health.medicalrecord.service.HealthCareSymptomService;
import com.health.medicalrecord.service.HealthCareVaccineService;
import com.health.medicalrecord.service.HealthCareVisitReasonService;
import com.health.medicalrecord.service.MedicationService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ehr/favourite")
public class SettingsFavouritesController{
	
	private final HealthCareDiagnosisService healthCareDiagnosisService;
	private final HealthCareProcedureService healthCareProcedureService;
    private final HealthCareStatusService healthCareStatusService;
    private final HealthCarePhysicalExaminationService physicalExaminationService;
    private final HealthCareLabOrderService healthCareLabOrderService;
    private final HealthCareDeliveryService healthCareDeliveryService;
    private final HealthCareDirectivesService healthCareDirectivesService;
    private final HealthCareSymptomService healthCareSymptomService;
    private final HealthCareVaccineService healthCareVaccineService;
    private final HealthCareGoalsService healthCareGoalsService;
    private final MedicationService medicationService;
    private final HealthCareReferService healthCareReferService;
    private final HealthCareVisitReasonService healthCareVisitReasonService;


    //Symptoms   
    @GetMapping("/symptoms")
    public ResponseEntity<List<HealthCareSymptomAssignDTO>>  getSymptomsByDoctorPartyId(@RequestParam(value = "search") String search , @RequestParam(value = "labels", required = false) String labels) {
		List <HealthCareSymptomAssignDTO> results = healthCareSymptomService.getSymptomsByDoctorPartyId(search , labels);
        return ResponseEntity.ok(results);
	}
	
	@PostMapping("/symptoms")
    public ResponseEntity<Object>  saveFavoriteSymptoms(@RequestBody HealthCareSymptomAssignDTO healthCareSymptomAssignDTO) {
		return healthCareSymptomService.saveFavoriteSymptoms(healthCareSymptomAssignDTO , null);
	}
	
	@DeleteMapping("/symptoms")
	public ResponseEntity<Object> deleteFavoriteSymptoms(@RequestBody HealthCareSymptomAssignDTO dto) {
	    return healthCareSymptomService.deleteFavoriteSymptoms(dto);
	}
	
	//Problems
	@GetMapping("/problems")
	public ResponseEntity<List<HealthCareDiagnosisAssignDTO>> getDiagnosisAssigns(@RequestParam(value = "search") String search , @RequestParam(value = "labels", required = false) String labels) {
	    return ResponseEntity.ok(healthCareDiagnosisService.getDiagnosisAssigns(search , labels));
	}


	@PostMapping("/problems") 
    public ResponseEntity<Object> saveFavoriteDiagnosis(@RequestBody HealthCareDiagnosisAssignDTO healthCareDiagnosisAssignDTO) {
        return healthCareDiagnosisService.saveFavoriteDiagnosis(healthCareDiagnosisAssignDTO , null );
    }
	
	@DeleteMapping("/problems")
	public ResponseEntity<Object> deleteFavoriteDiagnosis(@RequestBody HealthCareDiagnosisAssignDTO healthCareDiagnosisAssignDTO) {
        return healthCareDiagnosisService.deleteFavoriteDiagnosis(healthCareDiagnosisAssignDTO);
    }
	
	//visitReason	
	@GetMapping("/visit-reason")
	public List<FavouriteVisitReasonDTO> getFavouriteVisitReason(@RequestParam(value = "search", required = false, defaultValue = "") String search ,  @RequestParam(value = "labels", required = false) String labels) {
	    return  healthCareVisitReasonService.getFavouriteVisitReasons(search,labels);
	}
	
	@PostMapping("/visit-reason") 
    public ResponseEntity<Object> saveFavoriteVisitReason(@RequestBody FavouriteVisitReasonDTO favouriteVisitReasonDTO) {
        return healthCareVisitReasonService.saveFavoriteVisitReason(favouriteVisitReasonDTO , null);
    }
	
	@DeleteMapping("/visit-reason")
	public ResponseEntity<Object> deleteFavoriteVisitReason(@RequestBody FavouriteVisitReasonDTO favouriteVisitReasonDTO) {
        return healthCareVisitReasonService.deleteFavoriteVisitReason(favouriteVisitReasonDTO);
    }

	// Procedure 
	@GetMapping("/procedure")
    public ResponseEntity<List<Map<String, Object>>> getFavouriteProcedureList(@RequestParam("search") String search , @RequestParam(value = "labels", required = false) String labels) {
        return healthCareProcedureService.getFavouriteProcedureList(search , labels);
    }
	
	@PostMapping("/procedure")
    public ResponseEntity<Object> createFavouriteProcedure(@RequestBody ProcedureAssignRequestDTO procedureRequestDTO) {
        return healthCareProcedureService.createFavouriteProcedure(procedureRequestDTO);
    }
	
	@DeleteMapping("/procedure")
	public ResponseEntity<Object> deleteFavouriteProcedures(@RequestBody Map<String, List<String>> request) {
	    List<String> procedureAssignIds = request.get("procedureAssignIds");
	    return healthCareProcedureService.deleteFavouriteProcedures(procedureAssignIds);
	}

	
	//Medication
	@GetMapping("/medications")
	public List<HealthCareDrugAssignDTO> getFavouriteMedications(@RequestParam(value = "search", required = false, defaultValue = "") String search , @RequestParam(value = "labels", required = false) String labels) {
	    return  medicationService.getFavouriteMedications(search , labels);
	}
	
	@PostMapping("/medications")
	public ResponseEntity<Object> saveFavouriteMedications(@RequestBody HealthCareDrugAssignDTO dto) {
	    return medicationService.saveFavouriteMedication(dto);
	}

	
	@DeleteMapping("/medications")
	public ResponseEntity<Object> deleteFavouriteMedications(@RequestBody Map<String, List<String>> request) {
	    List<String> healthCareDrugAssignIds = request.get("healthCareDrugAssignIds");
	    return medicationService.deleteFavouriteMedications(healthCareDrugAssignIds);
	}

	
	
	//LabOrder
	@PostMapping("/lab-order")
	public ResponseEntity<Object> saveFavoriteLabOrder(@RequestBody FavoriteLabDTO dto) {
	    return healthCareLabOrderService.saveFavoriteLab(dto);
	}

	@GetMapping("/lab-order")
	public List<FavoriteLabDTO> getFavouriteLabOrders(@RequestParam(value = "search", required = false, defaultValue = "") String search , @RequestParam(value = "labels", required = false) String labels) {
	    return  healthCareLabOrderService.getFavouriteLabOrders( search, labels);
	}     
	
	@DeleteMapping("/lab-order")
	public ResponseEntity<Object> deleteFavouriteLabOrders(@RequestBody FavoriteLabDTO favoriteLabDTO) {
        return healthCareLabOrderService.deleteFavoriteLabOrder(favoriteLabDTO);
    }


	// Notes/Instrunction	
	@GetMapping("/deliveryNotes")
	public ResponseEntity<List<HealthCareDeliveryNoteAssignDTO>> getPastDeliveryNotes(@RequestParam(value = "search") String search , @RequestParam(value = "labels", required = false) String labels) {
	    return  ResponseEntity.ok(healthCareDeliveryService.getDeliveryNoteAssigns(search,labels));
	}	
	
	@PostMapping("/deliveryNotes") 
    public ResponseEntity<Object> saveFavouriteDeliveryNotes(@RequestBody HealthCareDeliveryNoteAssignDTO healthCareDeliveryNoteAssignDTO) {
        return healthCareDeliveryService.saveFavouriteDeliveryNotes(healthCareDeliveryNoteAssignDTO);
    }
	
	@DeleteMapping("/deliveryNotes")
	public ResponseDTO<Object> deleteFavouriteDeliveryNotes(@RequestBody HealthCareDeliveryNoteAssignDTO healthCareDeliveryNoteAssignDTO) {
        return healthCareDeliveryService.deleteFavouriteDeliveryNotes(healthCareDeliveryNoteAssignDTO);
    }

	//Vaccine
	@GetMapping("/vaccine")
	public List<HealthCareVaccineAssignDTO> getFavouriteVaccine(@RequestParam(value = "search", required = false, defaultValue = "") String search, @RequestParam(value = "labels", required = false) String labels) {
	    return  healthCareVaccineService.getFavouriteVaccines(search,labels);
	} 
	
	@PostMapping("/vaccine")
	public ResponseEntity<Object> saveFavoriteVaccine(@RequestBody HealthCareVaccineAssignDTO dto) {
	    return healthCareVaccineService.saveFavouriteVaccine(dto);
	}
	
	@DeleteMapping("/vaccine")
	public ResponseEntity<Object> deleteVaccinesFavorite(@RequestBody HealthCareVaccineAssignDTO dto) {
	    return healthCareVaccineService.deleteVaccineAssigns(dto);
	}

	//Referral
	@PostMapping("/referral")
	public ResponseEntity<Object> saveFavoriteRefer(@RequestBody HealthCareReferAssignDTO dto) {
	    return healthCareReferService.saveReferAssign(dto);
	}
	
	@GetMapping("/referral")
	public List<HealthCareReferAssignDTO> getFavouriteRefer(@RequestParam(value = "search", required = false, defaultValue = "") String search, @RequestParam(value = "labels", required = false) String labels) {
	    return  healthCareReferService.getReferAssign(search,labels);
	}
	
	@DeleteMapping("/referral")
	public ResponseEntity<Object> deleteReferAssign(@RequestBody HealthCareReferAssignDTO dto) {
	    return healthCareReferService.deleteReferAssigns(dto);
	}
	
	//Items/service in billing module
	
	//Message favourite Module in message Controller 

	//Goals
	@GetMapping("/goals")
	public List<HealthCareGoalsAssignDTO> getFavouriteGoals(@RequestParam(value = "search", required = false, defaultValue = "") String search, @RequestParam(value = "labels", required = false) String labels) {
	    return  healthCareGoalsService.getFavoritesGoals(search,labels);
	}  
	
	@PostMapping("/goals")
	public ResponseEntity<Object> saveFavoriteGoals(@RequestBody HealthCareGoalsAssignDTO dto) {
	    return healthCareGoalsService.saveFavoriteGoals(dto);
	}

	@DeleteMapping("/goals")
	public ResponseEntity<Object> deleteGoalsFavorite(@RequestBody HealthCareGoalsAssignDTO dto) {
		return healthCareGoalsService.deleteFavoritesGoals(dto);
	}
	
	 //Treatment Plan 
	@GetMapping("/directives")
	public ResponseEntity<List<HealthCareDirectivesAssignDTO>> getPastDirectives(@RequestParam(value = "search") String search, @RequestParam(value = "labels", required = false) String labels) {
	    return ResponseEntity.ok(healthCareDirectivesService.getDirectiveAssigns(search,labels));
	}
	
	@PostMapping("/directives") 
    public ResponseEntity<Object> saveFavouriteDirectives(@RequestBody HealthCareDirectivesAssignDTO healthCareDirectivesAssignDTO) {
        return healthCareDirectivesService.saveFavouriteDirectives(healthCareDirectivesAssignDTO);
    }
	
	@DeleteMapping("/directives")
	public ResponseEntity<Object> deleteFavouriteDirectives(@RequestBody Map<String, List<String>> request) {
	    List<String> directiveAssignIds = request.get("directiveAssignIds");
	    return healthCareDirectivesService.deleteFavouriteDirectives(directiveAssignIds);
	}
	
	//status
	@PostMapping("/status")
	    public ResponseEntity<Object> saveStatusFavourite(@RequestBody HealthCareStatusDTO healthCareStatusDTO) {
	    return healthCareStatusService.saveStatusFavorite(healthCareStatusDTO);
	}
	
	@GetMapping("/status")
	public List<HealthCareStatusFavoriteDTO> getStatusFavorites(@RequestParam(value = "search" ,required = false) String search, @RequestParam(value = "labels", required = false) String labels) {
	    return  healthCareStatusService.getStatusFavorites(search,labels);
	}
	 
	@DeleteMapping("/status")
	public ResponseEntity<Object> deleteStatusFavorites(@RequestBody Map<String, List<String>> request) {
	    List<String> statusAssignIds = request.get("statusAssignIds");
	    return healthCareStatusService.deleteStatusFavorites(statusAssignIds);
	}

	
	//Physical Exam 
	@GetMapping("/physical-examination")
    public ResponseEntity<List<Map<String, Object>>> getFavouritePhysicalExaminationList(@RequestParam("search") String search) {
        return physicalExaminationService.getListFavouritePhysicalExamination(search);
    }
	
	@PostMapping(value = "/physical-examination", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Object> saveFavouritePhysicalExamination(
	        @RequestParam(value = "assignId", required = false) String assignId,
	        @RequestParam("finding") String finding,
	        @RequestParam("notes") String notes,
	        @RequestParam("bodyPart") String bodyPart,
	        @RequestPart(value = "file", required = false) MultipartFile file) {
	    return physicalExaminationService.saveFavouritePhysicalExamination(assignId, finding, notes, bodyPart, file);
	}
	
	@DeleteMapping("/physical-examination/{physicalExamAssignId}")
    public ResponseEntity<Object> deleteFavouritePhysicalExamination(@PathVariable("physicalExamAssignId") String physicalExamAssignId) {
        return physicalExaminationService.deleteFavouritePhysicalExamination(physicalExamAssignId);
    }

	
}
	