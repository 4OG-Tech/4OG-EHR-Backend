package com.health.dashboard.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class DashboardResponseDTO {
    private int totalRecords;
    private int totalDoctors;
    private int totalPatients;
    private int totalTodayAppointments;
    private int unreadMessages;
    private AppointmentBookingTypeStats appointmentBookingTypeStats;
    private Map<String, Long> appointmentBookingStatus;
    private List<AppointmentVisitStats> appointmentVisitStats;
    private List<NotVisitedAppointmentStats> notVisitedAppointmentStats;
    private List<Object[]> patientVisitCounts;
    private List<Object[]> incompleteEhrCounts;
    private List<Object[]> revenueByMonth;
    private List<Map<String, Object>> recentMessages;
    private List<Map<String, Object>> activityLogs;
    private List<Map<String, Object>> accessPrivileges;
    private List<Map<String, Object>> listAppointmentsToday;

    // Getters and Setters
}
