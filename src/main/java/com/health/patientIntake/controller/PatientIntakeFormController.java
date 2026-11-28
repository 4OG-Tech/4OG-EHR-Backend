package com.health.patientIntake.controller;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.health.calendar.dto.AppointmentRequestDTO;
import com.health.patientIntake.dto.PartyDoctorInfoDTO;
import com.health.patientIntake.dto.PatientIntakeFormRequestDTO;
import com.health.patientIntake.dto.PatientIntakeFormSearchDTO;
import com.health.patientIntake.service.PatientIntakeFormService;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/patient-intake-form")
public class PatientIntakeFormController {
	
	private final PatientIntakeFormService patientIntakeFormService;
	
	@GetMapping("/search-hospital")
	public ResponseEntity<Map<String, Object>> searchHospital(
	        @RequestParam("searchData") String searchData,
	        @RequestParam("searchLocation") String searchLocation,
	        @RequestParam(name = "page", defaultValue = "0") int page,
	        @RequestParam(name = "size", defaultValue = "10") int size) {

	    Pageable pageable = PageRequest.of(page, size);
	    Page<PatientIntakeFormSearchDTO> result = patientIntakeFormService.searchHospital(searchData, searchLocation, pageable);
	    return Utils.buildPaginatedResponse("row", result);
	}
	
	@GetMapping("/search-locality")
	public ResponseEntity<List<String>> searchLocality(@RequestParam(name = "searchData", required = false) String searchData) {
	        List<String> cities = patientIntakeFormService.searchLocalities(searchData);
	        return ResponseEntity.ok(cities);
	}
	
	@GetMapping("/clinic-details")
    public ResponseEntity<List<PartyDoctorInfoDTO>> getDoctorsByHospital(@RequestParam("partyId") String partyId) {
        List<PartyDoctorInfoDTO> doctors = patientIntakeFormService.getHospitalDoctor(partyId);
        return ResponseEntity.ok(doctors);
    }
	
	@PostMapping("/lists")
   public List<Map<String, Object>> getAppointments(@RequestBody AppointmentRequestDTO request) {
       List<Map<String, Object>> appointments = patientIntakeFormService.getAppointments(request);
       return appointments;
   }
	
	@PostMapping("/booking")
	public ResponseEntity<Object> savePatientAndBooking(@RequestBody PatientIntakeFormRequestDTO dto) {
		return patientIntakeFormService.savePatientandAppointmentBooking(dto);
	}

}
