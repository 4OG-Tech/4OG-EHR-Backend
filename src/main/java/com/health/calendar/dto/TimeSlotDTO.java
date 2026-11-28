package com.health.calendar.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.util.List;

public class TimeSlotDTO {
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime fromTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime thruTime;

    private int defaultTimeSlot;
    private String isWorking;
    private List<String> selectedDays;

    public TimeSlotDTO() {
    }

    public TimeSlotDTO(LocalDateTime fromTime, LocalDateTime thruTime, int defaultTimeSlot, String isWorking, List<String> selectedDays) {
        this.fromTime = fromTime;
        this.thruTime = thruTime;
        this.defaultTimeSlot = defaultTimeSlot;
        this.isWorking = isWorking;
        this.selectedDays = selectedDays;
    }

    public LocalDateTime getFromTime() {
        return fromTime;
    }

    public void setFromTime(LocalDateTime fromTime) {
        this.fromTime = fromTime;
    }

    public LocalDateTime getThruTime() {
        return thruTime;
    }

    public void setThruTime(LocalDateTime thruTime) {
        this.thruTime = thruTime;
    }

    public int getDefaultTimeSlot() {
        return defaultTimeSlot;
    }

    public void setDefaultTimeSlot(int defaultTimeSlot) {
        this.defaultTimeSlot = defaultTimeSlot;
    }
    
    public String getIsWorking() {
        return isWorking;
    }

    public void setIsWorking(String isWorking) {
        this.isWorking = isWorking;
    }
    
    public List<String> getSelectedDays() {
        return selectedDays;
    }

    public void setSelectedDays(List<String> selectedDays) {
        this.selectedDays = selectedDays;
    }
    
}


