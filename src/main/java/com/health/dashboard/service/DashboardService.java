package com.health.dashboard.service;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;

import com.health.dashboard.dto.DashboardResponseDTO;
import com.health.dashboard.repository.DashboardRepository;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequestMapping("/dashBoard")
@RequiredArgsConstructor
public class DashboardService {
	
	private final DashboardRepository dashboardRepository;
	
	public DashboardResponseDTO getDashboardDetails(String partyId, String PartyIdFrom) {
		
	    DashboardResponseDTO response = new DashboardResponseDTO();

	    // Setting basic counts
	    response.setTotalRecords(dashboardRepository.countTotalRecords(partyId));
	    response.setTotalDoctors(dashboardRepository.countTotalDoctors(PartyIdFrom));
	    Integer totalPatients = dashboardRepository.countTotalPatients(PartyIdFrom);
        response.setTotalPatients(Utils.isEmpty(totalPatients) ? 0 : totalPatients);

	    // Pending tasks
	    response.setTotalTodayAppointments(dashboardRepository.countTotalAppointmentsToday(PartyIdFrom));
	    response.setUnreadMessages(dashboardRepository.countUnreadMessageCount(partyId));

	    // Appointment booking type stats
	    response.setAppointmentBookingTypeStats(dashboardRepository.getAppointmentBookingTypes(partyId));

	    // Online vs in-person appointment stats
	    response.setAppointmentBookingStatus(dashboardRepository.getAppointmentBookingStatus(PartyIdFrom));

	    // Appointment visit stats
	    response.setAppointmentVisitStats(dashboardRepository.getAppointmentVisitStats(partyId));

	    // Not visited appointments
	    response.setNotVisitedAppointmentStats(dashboardRepository.getNotVisitedAppointmentStats(partyId));

	    // Patient visit trends
	    response.setPatientVisitCounts(dashboardRepository.getPatientVisitCounts(partyId));

	    // Incomplete health records
	    response.setIncompleteEhrCounts(dashboardRepository.getIncompleteEhrCounts(PartyIdFrom, PartyIdFrom));

	    // Revenue by month
	    response.setRevenueByMonth(dashboardRepository.getRevenueByMonth(PartyIdFrom));

	    // Access privileges
	    response.setAccessPrivileges(dashboardRepository.listAccessPrivileges(partyId));
	    
	    //Today Appointment List 
	    response.setListAppointmentsToday(dashboardRepository.listAppointmentsToday(partyId));

	    return response;
	}


}
