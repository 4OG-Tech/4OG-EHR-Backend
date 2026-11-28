package com.health.dashboard.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.health.dashboard.dto.DashboardResponseDTO;
import com.health.dashboard.dto.PatientDashBoardDTO;
import com.health.dashboard.service.DashboardService;
import com.health.dashboard.service.PatientDashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

	private final DashboardService dashboardService;
	private final PatientDashboardService patientDashboardService;
	
	@GetMapping
    public DashboardResponseDTO getDashBoardDetails(@RequestParam("partyId") String partyId,@RequestParam("partyIdFrom") String partyIdFrom) {
        return dashboardService.getDashboardDetails(partyId,partyIdFrom);
    }
	
	@GetMapping("/patient")
	public PatientDashBoardDTO getPatientDashboard() {
		return patientDashboardService.getPatientDashboard();
	}
}
