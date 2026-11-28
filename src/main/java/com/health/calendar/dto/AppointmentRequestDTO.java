package com.health.calendar.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
public class AppointmentRequestDTO {
    private String partyId;
    private List<LocalDate> dates;
}