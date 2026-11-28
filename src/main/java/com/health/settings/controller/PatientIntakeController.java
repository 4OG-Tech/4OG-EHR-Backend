package com.health.settings.controller;

import com.health.settings.dto.PatientIntakeRequestDto;
import com.health.settings.service.PatientIntakeService;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/patient/intake-requests")
@RequiredArgsConstructor
public class PatientIntakeController {

    private final PatientIntakeService service;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getIntakeRequests(
            @RequestParam(name = "doctorPartyId", required = false) String doctorPartyId,
            @RequestParam(name = "patientPartyId", required = false) String patientPartyId,
            @RequestParam(name = "dateFilter", required = false) String dateFilter,
            @RequestParam(name = "fromDate", required = false) String fromDateStr,
            @RequestParam(name = "thruDate", required = false) String toDateStr,
            @PageableDefault(page = 0, size = 10) Pageable pageable
    ) {
    	
    	Map<String, Date> range = Utils.getDateRange(dateFilter, fromDateStr, toDateStr);
        Date fromDate = range.get("startDate");
        Date toDate = range.get("endDate");
        
        Page<PatientIntakeRequestDto> patientIntakeRequests = service.getPatientIntakeRequests(
        		doctorPartyId, 
        		patientPartyId,
        		dateFilter, 
        		fromDate, 
        		toDate, 
        		pageable
        		);
        
        
        return Utils.buildPaginatedResponse("rows", patientIntakeRequests);

    }
}

