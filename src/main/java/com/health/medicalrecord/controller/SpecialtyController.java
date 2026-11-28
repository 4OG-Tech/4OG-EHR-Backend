package com.health.medicalrecord.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.health.medicalrecord.dto.DiabetesTrendDTO;
import com.health.medicalrecord.dto.HealthCareCardiologyDTO;
import com.health.medicalrecord.dto.HealthCareDentalDTO;
import com.health.medicalrecord.dto.HealthCareDermatologyDTO;
import com.health.medicalrecord.dto.HealthCareDiabetesDTO;
import com.health.medicalrecord.dto.HealthCareGynecologyDTO;
import com.health.medicalrecord.dto.HealthCareNeurologyDTO;
import com.health.medicalrecord.dto.HealthCareOncologyDTO;
import com.health.medicalrecord.dto.HealthCareOphthalmologyDTO;
import com.health.medicalrecord.dto.HealthCareOrthopedicsDTO;
import com.health.medicalrecord.dto.HealthCareOtalaryngologyDTO;
import com.health.medicalrecord.dto.HealthCarePediatricsDTO;
import com.health.medicalrecord.dto.HealthCarePulmonologyDTO;
import com.health.medicalrecord.dto.HealthCareUrologyDTO;
import com.health.medicalrecord.dto.PediatricsBasicInfoDTO;
import com.health.medicalrecord.dto.HealthCarePhysiotherapyDTO;
import com.health.medicalrecord.dto.HealthCareGastroenterologyDTO;
import com.health.medicalrecord.service.HealthCareCardiologyService;
import com.health.medicalrecord.service.HealthCareDentalService;
import com.health.medicalrecord.service.HealthCareDermatologyService;
import com.health.medicalrecord.service.HealthCareDiabetesService;
import com.health.medicalrecord.service.HealthCareGynecologyService;
import com.health.medicalrecord.service.HealthCareNeurologyService;
import com.health.medicalrecord.service.HealthCareOncologyService;
import com.health.medicalrecord.service.HealthCareOphthalmologyService;
import com.health.medicalrecord.service.HealthCareOrthopedicsService;
import com.health.medicalrecord.service.HealthCareOtalaryngologyService;
import com.health.medicalrecord.service.HealthCarePediatricsService;
import com.health.medicalrecord.service.HealthCarePhysiotheraphyService;
import com.health.medicalrecord.service.HealthCareGastroenterologyService;
import com.health.medicalrecord.service.HealthCarePulmonologyService;
import com.health.medicalrecord.service.HealthCareUrologyService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/ehr/specialty")
@RequiredArgsConstructor
public class SpecialtyController {
	
	private final HealthCareCardiologyService cardiologyService;
	private final HealthCareDiabetesService diabetesService;
	private final HealthCareOphthalmologyService ophthalmologyService;
	private final HealthCareOtalaryngologyService otalaryngologyService;
	private final HealthCareNeurologyService neurologyService;
	private final HealthCareOncologyService oncologyService;
	private final HealthCarePediatricsService pediatricsService;
	private final HealthCarePulmonologyService pulmonologyService;
	private final HealthCareDermatologyService dermatologyService;
	private final HealthCareOrthopedicsService orthopedicsService;
	private final HealthCareDentalService dentalService;
	private final HealthCareGynecologyService gynecologyService;
	private final HealthCarePhysiotheraphyService physiotheraphyService;
	private final HealthCareGastroenterologyService gastroenterologyService;
	private final HealthCareUrologyService urologyService;

	@GetMapping("/cardiology")
    public ResponseEntity<List<HealthCareCardiologyDTO>> getProcedureList(@RequestParam("healthCareVisitId") String visitId) {
        return cardiologyService.getAllCardiology(visitId);
    }
	
	@PostMapping("/cardiology")
    public ResponseEntity<Object> createProcedure(@RequestBody HealthCareCardiologyDTO cardiologyRequestDTO) {
        return cardiologyService.saveCardiology(cardiologyRequestDTO);
    }
	
	@DeleteMapping("/cardiology/{cardiologyId}")
    public ResponseEntity<Object> deleteProcedure(@PathVariable("cardiologyId") String cardiologyId) {
        return cardiologyService.deleteCardiology(cardiologyId);
    }
	
	//Diabetes End points
	@GetMapping("/diabetes")
	public ResponseEntity<HealthCareDiabetesDTO> getDiabetes(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(diabetesService.getDiabetes(visitId));
	}

	@PostMapping("/diabetes")
	public ResponseEntity<Object> saveDiabetes(@RequestBody HealthCareDiabetesDTO dto) {
		return diabetesService.saveDiabetes(dto);
	}
	
	@DeleteMapping("/diabetes/{diabetesId}")
	public ResponseEntity<Object> deleteDiabetes(@PathVariable("diabetesId") String diabetesId) {
		return diabetesService.deleteDiabetes(diabetesId);
	}

	@GetMapping("/diabetes/trends")
	public ResponseEntity<List<DiabetesTrendDTO>> getDiabetesTrends(@RequestParam("patientPartyId") String patientPartyId) {
		return ResponseEntity.ok(diabetesService.getDiabetesTrends(patientPartyId));
	}
	
	// ophthalmology end points
	@GetMapping("/ophthalmology")
	public ResponseEntity<HealthCareOphthalmologyDTO> getOphthalmology(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(ophthalmologyService.getOphthalmology(visitId));
	}
	
	@PostMapping("/ophthalmology")
	public ResponseEntity<Object> saveOphthalmology(@RequestBody HealthCareOphthalmologyDTO dto) {
		return ophthalmologyService.saveAndUpdateOphthalmology(dto);
	}
	
	@DeleteMapping("/ophthalmology/{ophthalmologyId}")
	public ResponseEntity<Object> deleteOphthalmology(@PathVariable("ophthalmologyId") String ophthalmologyId) {
		return ophthalmologyService.deleteOphthalmology(ophthalmologyId);
	}
	
	//otolaryngology end points
	@GetMapping("/otolaryngology")
	public ResponseEntity<HealthCareOtalaryngologyDTO> getOtolaryngology(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(otalaryngologyService.getOtolaryngology(visitId));
	}
	
	@PostMapping("/otolaryngology")
	public ResponseEntity<Object> saveOtolaryngology(@RequestBody HealthCareOtalaryngologyDTO dto) {
		return otalaryngologyService.saveAndUpdateOtolaryngology(dto);
	}
	
	@DeleteMapping("/otolaryngology/{otolaryngologyId}")
	public ResponseEntity<Object> deleteOtolaryngology(@PathVariable("otolaryngologyId") String otolaryngologyId) {
		return otalaryngologyService.deleteOtolaryngology(otolaryngologyId);
	}
	
	//neurology end points
	@GetMapping("/neurology")
	public ResponseEntity<HealthCareNeurologyDTO> getNeurology(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(neurologyService.getNeurology(visitId));
	}
	
	@PostMapping("/neurology")
	public ResponseEntity<Object> saveNeurology(@RequestBody HealthCareNeurologyDTO dto) {
		return neurologyService.saveAndUpdateNeurology(dto);
	}
	
	@DeleteMapping("/neurology/{neurologyId}")
	public ResponseEntity<Object> deleteNeurology(@PathVariable("neurologyId") String neurologyId) {
		return neurologyService.deleteNeurology(neurologyId);
	}
	
	//Pediatrics end points
	@GetMapping("/vital/pediatrics")
	public ResponseEntity<PediatricsBasicInfoDTO> getVitalData(@RequestParam("healthCareVisitId") String visitId, 
			@RequestParam("patientPartyId") String patientPartyId) {
		return ResponseEntity.ok(pediatricsService.getVitalData(visitId, patientPartyId));
	}
	
	@GetMapping("/pediatrics/trends")
	public Map<String, Object> getTrandsPediatrics(@RequestParam("patientPartyId") String patientPartyId) {
		return pediatricsService.getTrendsChartForPediatrics(patientPartyId);
	}
	
	@GetMapping("/pediatrics")
	public ResponseEntity<List<HealthCarePediatricsDTO>> getPediatrics(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(pediatricsService.getPediatrics(visitId));
	}
	
	@PostMapping("/pediatrics")
	public ResponseEntity<Object> savePediatrics(@RequestBody HealthCarePediatricsDTO dto) {
		return pediatricsService.saveAndUpdatePediatrics(dto);
	}
	
	@DeleteMapping("/pediatrics/{pediatricsId}")
	public ResponseEntity<Object> deletePediatrics(@PathVariable("pediatricsId") String pediatricsId) {
		return pediatricsService.deletePediatrics(pediatricsId);
	}
	
	//dermatology end points
	@GetMapping("/dermatology")
	public ResponseEntity<HealthCareDermatologyDTO> getDermatology(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(dermatologyService.getDermatology(visitId));
	}
	
	@PostMapping("/dermatology")
	public ResponseEntity<Object> saveAndUpdateDermatology(@RequestBody HealthCareDermatologyDTO dto) {
		return dermatologyService.saveAndUpdateDermatology(dto);
	}
	
	@DeleteMapping("/dermatology/{dermatologyId}")
	public ResponseEntity<Object> deleteDermatology(@PathVariable("dermatologyId") String dermatologyId) {
		return dermatologyService.deleteDermatology(dermatologyId);
	}
	
	//orthopedics end points
	@GetMapping("/orthopedics")
	public ResponseEntity<List<HealthCareOrthopedicsDTO>> getOrthopedics(@RequestParam("healthCareVisitId") String visitId) {
	    return ResponseEntity.ok(orthopedicsService.getOrthopedics(visitId));
	}

	
	@PostMapping("/orthopedics")
	public ResponseEntity<Object> saveAndUpdateOrthopedics(@RequestBody HealthCareOrthopedicsDTO dto) {
		return orthopedicsService.saveAndUpdateOrthopedics(dto);
	}
	
	@DeleteMapping("/orthopedics/{orthopedicsId}")
	public ResponseEntity<Object> deleteOrthopedics(@PathVariable("orthopedicsId") String orthopedicsId) {
		return orthopedicsService.deleteOrthopedics(orthopedicsId);
	}
	
	//dental end points
	@GetMapping("/dental")
	public ResponseEntity<Object> getDental(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(dentalService.getDental(visitId));
	}
	
	@PostMapping("/dental")
	public ResponseEntity<Object> saveAndUpdateDental(@RequestBody HealthCareDentalDTO dto) {
		return dentalService.saveAndUpdateDental(dto);
	}
	
	@DeleteMapping("/dental/{dentalId}")
	public ResponseEntity<Object> deleteDental(@PathVariable("dentalId") String dentalId) {
		return dentalService.deleteDental(dentalId);
	}
	
	//Gynecology end points
	@GetMapping("/gynecology")
	public ResponseEntity<Object> getGynecology(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(gynecologyService.getGynecology(visitId));
	}
	
	@PostMapping("/gynecology")
	public ResponseEntity<Object> saveAndUpdateGynecology(@RequestBody HealthCareGynecologyDTO dto) {
		return gynecologyService.saveAndUpdateGynecology(dto);
	}
	
	@DeleteMapping("/gynecology/{gynecologyId}")
	public ResponseEntity<Object> deleteGynecology(@PathVariable("gynecologyId") String gynecologyId) {
		return gynecologyService.deleteGynecology(gynecologyId);
	}
	
	
	// physiotherapy end points
	@GetMapping("/physiotherapy")
	public ResponseEntity<HealthCarePhysiotherapyDTO> getPhysiotherapy(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(physiotheraphyService.getPhysiotherapy(visitId));
	}

	@PostMapping("/physiotherapy")
	public ResponseEntity<Object> saveAndUpdatePhysiotherapy(@RequestBody HealthCarePhysiotherapyDTO dto) {
		return physiotheraphyService.saveAndUpdatePhysiotherapy(dto);
	}

	@DeleteMapping("/physiotherapy/{physiotherapyId}")
	public ResponseEntity<Object> deletePhysiotherapy(@PathVariable("physiotherapyId") String physiotherapyId) {
		return physiotheraphyService.deletePhysiotherapy(physiotherapyId);
	}
	
	
	// gastroenterology end points
	@GetMapping("/gastroenterology")
	public ResponseEntity<HealthCareGastroenterologyDTO> getGastroenterology(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(gastroenterologyService.getGastroenterology(visitId));
	}

	@PostMapping("/gastroenterology")
	public ResponseEntity<Object> saveAndUpdateGastroenterology(@RequestBody HealthCareGastroenterologyDTO dto) {
		return gastroenterologyService.saveAndUpdateGastroenterology(dto);
	}

	@DeleteMapping("/gastroenterology/{gastroenterologyId}")
	public ResponseEntity<Object> deleteGastroenterology(@PathVariable("gastroenterologyId") String gastroenterologyId) {
		return gastroenterologyService.deleteGastroenterology(gastroenterologyId);
	}
	
	
	//oncology end points
	@GetMapping("/oncology")
	public ResponseEntity<HealthCareOncologyDTO> getOncology(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(oncologyService.getOncology(visitId));
	}
	
	@PostMapping("/oncology")
	public ResponseEntity<Object> saveAndUpdateOncology(@RequestBody HealthCareOncologyDTO dto) {
		return oncologyService.saveAndUpdateOncology(dto);
	}
	
	@DeleteMapping("/oncology/{oncologyId}")
	public ResponseEntity<Object> deleteOncology(@PathVariable("oncologyId") String oncologyId) {
		return oncologyService.deleteOncology(oncologyId);
	}
	
	
	//pulmonology end points
	@GetMapping("/pulmonology")
	public ResponseEntity<HealthCarePulmonologyDTO> getPulmonology(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(pulmonologyService.getPulmonology(visitId));
	}
	
	@PostMapping("/pulmonology")
	public ResponseEntity<Object> saveAndUpdatePulmonology(@RequestBody HealthCarePulmonologyDTO dto) {
		return pulmonologyService.saveAndUpdatePulmonology(dto);
	}
	
	@DeleteMapping("/pulmonology/{pulmonologyId}")
	public ResponseEntity<Object> deletePulmonology(@PathVariable("pulmonologyId") String pulmonologyId) {
		return pulmonologyService.deletePulmonology(pulmonologyId);
	}
	
	
	//urology end points
	@GetMapping("/urology")
	public ResponseEntity<HealthCareUrologyDTO> getUrology(@RequestParam("healthCareVisitId") String visitId) {
		return ResponseEntity.ok(urologyService.getUrology(visitId));
	}
	
	@PostMapping("/urology")
	public ResponseEntity<Object> saveAndUpdateUrology(@RequestBody HealthCareUrologyDTO dto) {
		return urologyService.saveAndUpdateUrology(dto);
	}
	
	@DeleteMapping("/urology/{urologyId}")
	public ResponseEntity<Object> deleteUrology(@PathVariable("urologyId") String urologyId) {
		return urologyService.deleteUrology(urologyId);
	}
	
}
