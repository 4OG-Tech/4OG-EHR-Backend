package com.health.calendar.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import org.springframework.data.domain.Page;

@Data
@AllArgsConstructor
public class AppointmentQueueResponseDTO {
    private Page<AppointmentQueueDTO> appointmentQueue;
    private String defaultTimeSlot;
}
