package com.health.dashboard.dto;

public interface AppointmentBookingTypeStats {
    Long getEmergencyCount();
    Long getUrgentCount();
    Long getNormalCount();
    Long getCustomCount();
    Long getFollowUpCount();
    Long getRoutineCheckUpCount();
}
