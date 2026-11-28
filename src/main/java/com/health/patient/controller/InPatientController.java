package com.health.patient.controller;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.health.external.dto.ResponseDTO;
import com.health.patient.dto.InpatientDTO;
import com.health.patient.service.InpatientService;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/inpatient")
public class InPatientController {

    private final InpatientService inpatientService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getPatientList(
            @RequestParam("admissionType") String admissionType,
            @RequestParam("search") String search,
            @RequestParam("status") String status,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return Utils.buildPaginatedResponse("inpatients",
            inpatientService.getListInpatient(search, admissionType, status, pageable));
    }

    @PostMapping("/assign-room")
    public ResponseEntity<ResponseDTO<Object>> assignRoom(@RequestBody InpatientDTO request) {
        return ResponseEntity.ok(inpatientService.assignRoom(request));
    }

    @PostMapping("/discharge")
    public ResponseEntity<ResponseDTO<Object>> dischargePatient(@RequestBody InpatientDTO request) {
        return ResponseEntity.ok(inpatientService.dischargePatient(request));
    }
    
    @GetMapping("/get-invoice-info")
    public ResponseEntity<Object> getPatientInvoiceInfo(@RequestParam("patientId") String patientId) {
    	return inpatientService.getPatientInvoiceInfo(patientId);
    }

    @GetMapping("/get-room-rent-data")
    public ResponseEntity<Map<String, Object>> getPatientRoomDetails(@RequestParam("patientPartyId") String patientPartyId) {
        return ResponseEntity.ok(inpatientService.getPatientRoomDetails(patientPartyId));
    }
    
    @GetMapping("/get-all-bills")
    public ResponseEntity<List<Map<String, Object>>> getAllBills(@RequestParam("admisionId") String admisionId) {
        return ResponseEntity.ok(inpatientService.getAllBills(admisionId));
    }
}
