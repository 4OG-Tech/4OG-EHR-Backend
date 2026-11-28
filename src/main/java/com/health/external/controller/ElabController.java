package com.health.external.controller;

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

import com.health.external.dto.LabOrderFormRequestDTO;
import com.health.external.dto.LabOrderUserDetailsResponseDTO;
import com.health.external.service.ElabService;
import com.health.external.service.LabOrderFormService;
import com.health.model.entity.LabOrderForm;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/external/lab-order")
@RequiredArgsConstructor
public class ElabController {
	
    private final ElabService elabService;
    private final LabOrderFormService labOrderFormService;
    
    @PostMapping("/auth")
    public ResponseEntity<String> checkAuth(@RequestBody Map<String, String> req) {
        String partyId = req.get("partyId");
        return ResponseEntity.ok(elabService.authenticate(partyId));
    }
    
    @PostMapping("/create-patient")
    public ResponseEntity<Map<String, Object>> createLifePointPatient(@RequestBody Map<String, String> req) {
        String partyId = req.get("partyId");
        return ResponseEntity.ok(elabService.createLifePointPatient(partyId));
    }
    
    @GetMapping("/patient-info/{partyId}")
    public ResponseEntity<Map<String, Object>> getLifePointPatientInfo(@PathVariable(name = "partyId") String partyId) {
        Map<String, Object> response = elabService.getLifePointPatientInfo(partyId);
        return ResponseEntity.ok(response);
    }
    
    //E-Lab Form
    @PostMapping("/user")
    public ResponseEntity<LabOrderForm> createForm(@RequestBody LabOrderFormRequestDTO dto) {
        LabOrderForm created = labOrderFormService.createLabOrderForm(dto);
        return ResponseEntity.ok(created);
    }

    @DeleteMapping("/user/{labOrderFormId}")
    public ResponseEntity<Map<String, Object>> deleteForm(@PathVariable("labOrderFormId") String labOrderFormId) {
        Map<String, Object> response = labOrderFormService.deleteLabOrderForm(labOrderFormId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/user")
    public ResponseEntity<List<LabOrderForm>> getAllForms() {
        return ResponseEntity.ok(labOrderFormService.getAllForms());
    }
    
    @GetMapping("/user-details")
    public ResponseEntity<List<LabOrderUserDetailsResponseDTO>> getUserDetails(
            @RequestParam(name = "search",required = false, defaultValue = "") String search) {

        List<LabOrderUserDetailsResponseDTO> results = labOrderFormService.getUserDetails(search);
        return ResponseEntity.ok(results);
    }
    
   
}