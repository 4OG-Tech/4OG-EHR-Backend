package com.health.calendar.dto;

import lombok.Data;

@Data
public class EventRequest {
    private String summary;
    private String description;
    private String startDateTime; // ISO format: 2025-04-05T10:00:00+05:30
    private String endDateTime;
    private String timeZone; // e.g., "Asia/Kolkata"
}
