package com.health.dashboard.dto;

import java.util.List;
import java.util.Optional;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PatientDashBoardDTO {
	
	private String recentVisitId;
	
	private String firstName;
	private String lastName;
	private String personalTitle;
	private String age;
    private String bloodGroup;
    private String height;
    private String weight;

    private List<PatientAppointmentDashboardProjection> upcomingAppointments;
    private List<PatientRecentVisitDashboardProjection> recentVisits;
    private PatientDashboardDiagnosisProjection latestDiagnosis;
    private PatientDrugPrescriptionProjection latestDrug;
    private PatientLabTestProjection latestLabTest;
    private List<PatientInvoiceSummaryProjection> recentInvoices;

    // Optional: Add vital signs like BP, heart rate, glucose, etc.
    private List<PatientHealthCareResultDTO> heartRate;
    private List<PatientHealthCareResultDTO> systolicBP;
    private List<PatientHealthCareResultDTO> diastolicBP;
    private List<PatientHealthCareResultDTO> glucose;
    private Optional <AppointmentQueueProjection> appointmentQueue;
}
