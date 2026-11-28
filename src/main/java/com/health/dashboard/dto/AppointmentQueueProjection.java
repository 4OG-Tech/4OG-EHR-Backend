package com.health.dashboard.dto;

import java.sql.Timestamp;

public interface AppointmentQueueProjection {

	String getCalendarId();
    String getHealthCareVisitId();
    String getDoctorId();
    String getPatientId();
    String getYourTokenNumber();
    Timestamp getYourAppointmentTime();
    String getAppointmentTime();
    String getYourAppointmentStatus();
    Timestamp getYourStatusDate();
    String getCurrentTokenNumber();
    String getCurrentAppointmentStatus();
    Timestamp getCurrentStatusDate();
}
