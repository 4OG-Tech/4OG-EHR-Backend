package com.health.calendar.dto;

import java.time.ZoneId;
import java.util.List;

public class TimeSlotOutput {
    public DateTimeFields fromTime;
    public DateTimeFields thruTime;
    public int defaultTimeSlot;
    public String isWorking;
    public List<String> selectedDays;


    public TimeSlotOutput(TimeSlotDTO dto, ZoneId zoneId) {
        this.fromTime = new DateTimeFields(dto.getFromTime(), zoneId);
        this.thruTime = new DateTimeFields(dto.getThruTime(), zoneId);
        this.defaultTimeSlot = dto.getDefaultTimeSlot();
        this.isWorking = dto.getIsWorking();
        this.selectedDays = dto.getSelectedDays();
    }
}