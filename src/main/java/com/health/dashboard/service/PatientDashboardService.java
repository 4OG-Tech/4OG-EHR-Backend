package com.health.dashboard.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.health.dashboard.dto.AppointmentQueueProjection;
import com.health.dashboard.dto.PatientAppointmentDashboardProjection;
import com.health.dashboard.dto.PatientBasicInfoProjection;
import com.health.dashboard.dto.PatientDashBoardDTO;
import com.health.dashboard.dto.PatientDashboardDiagnosisProjection;
import com.health.dashboard.dto.PatientDrugPrescriptionProjection;
import com.health.dashboard.dto.PatientHealthCareResultDTO;
import com.health.dashboard.dto.PatientInvoiceSummaryProjection;
import com.health.dashboard.dto.PatientLabTestProjection;
import com.health.dashboard.dto.PatientRecentVisitDashboardProjection;
import com.health.dashboard.dto.PatientVitalResultDTO;
import com.health.dashboard.repository.PatientDashBoardRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PatientDashboardService {
	
	private final PatientDashBoardRepository patientDashBoardRepository;
	
	public PatientDashBoardDTO getPatientDashboard() {
		
		String patientPartyId =CurrentUserUtils.getPartyId();
		
		
	    // Find DOB and Blood Group

		PatientBasicInfoProjection patientBasicInfo = patientDashBoardRepository.findPatientBasicInfo(patientPartyId);

		String visitId = patientDashBoardRepository.findLastHealthCareVisitIdByPartyId(patientPartyId).orElse(null);
		
	    // Height and weight
	    Optional<PatientVitalResultDTO> weight = patientDashBoardRepository
	            .findLatestByVisitIdAndPartyIdAndType(visitId, patientPartyId, "Weight");

	    Optional<PatientVitalResultDTO> height = patientDashBoardRepository
	            .findLatestByVisitIdAndPartyIdAndType(visitId, patientPartyId, "Height");

	    // Upcoming appointments
	    List<PatientAppointmentDashboardProjection> upcomingAppointments =
	            patientDashBoardRepository.findUpcomingAppointmentsByPartyIdTo(patientPartyId);

	    // Recent visits
	    List<PatientRecentVisitDashboardProjection> recentVisits =
	            patientDashBoardRepository.findRecentVisitsByPartyId(patientPartyId);

	    // Diagnosis, drugs, labs
	    Optional<PatientDashboardDiagnosisProjection> problemData =
	            patientDashBoardRepository.findLatestDiagnosisByPartyAndVisit(patientPartyId, visitId);

	    Optional<PatientDrugPrescriptionProjection> drugData =
	            patientDashBoardRepository.findLatestDrugByPartyAndVisit(patientPartyId, visitId);

	    Optional<PatientLabTestProjection> testOrderData =
	            patientDashBoardRepository.findLatestLabTestByPartyAndVisit(patientPartyId, visitId);

	    // Invoices
	    List<PatientInvoiceSummaryProjection> invoiceData =
	            patientDashBoardRepository.findRecentInvoicesByPartyId(patientPartyId);

	    // Vital signs
	    List<PatientHealthCareResultDTO> heartRate =
	            patientDashBoardRepository.findLatestByPartyIdAndType(patientPartyId, "Heart rate/Pulse");

	    List<PatientHealthCareResultDTO> systolicBP =
	            patientDashBoardRepository.findLatestByPartyIdAndType(patientPartyId, "Systolic BP");

	    List<PatientHealthCareResultDTO> diastolicBP =
	            patientDashBoardRepository.findLatestByPartyIdAndType(patientPartyId, "Diastolic BP");

	    List<PatientHealthCareResultDTO> glucose =
	            patientDashBoardRepository.findLatestByPartyIdAndType(patientPartyId, "Glucose by Glucometer");
	    
	    Optional <AppointmentQueueProjection> appointmentQueue = patientDashBoardRepository.findTodayQueueStatus(patientPartyId);

	    return PatientDashBoardDTO.builder()
	    		.recentVisitId(visitId)
	    		.firstName(patientBasicInfo.getFirstName())
	    		.lastName(patientBasicInfo.getLastName())
	    		.personalTitle(patientBasicInfo.getPersonalTitle())
	            .age(Utils.isEmpty(patientBasicInfo.getBirthDate()) ? null : Utils.calculateAge(patientBasicInfo.getBirthDate()))
	            .bloodGroup(Utils.isEmpty(patientBasicInfo) ? null : patientBasicInfo.getBloodGroupId())
	            .height(height.map(h -> h.getResult() + " " + h.getResultUnit()).orElse(null))
	            .weight(weight.map(w -> w.getResult() + " " + w.getResultUnit()).orElse(null))
	            .upcomingAppointments(upcomingAppointments)
	            .recentVisits(recentVisits)
	            .latestDiagnosis(problemData.orElse(null))
	            .latestDrug(drugData.orElse(null))
	            .latestLabTest(testOrderData.orElse(null))
	            .recentInvoices(invoiceData)
	            .heartRate(heartRate)
	            .systolicBP(systolicBP)
	            .diastolicBP(diastolicBP)
	            .glucose(glucose)
	            .appointmentQueue(appointmentQueue)
	            .build();
	}
}
