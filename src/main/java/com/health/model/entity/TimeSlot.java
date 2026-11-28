package com.health.model.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class TimeSlot {
    private LocalDateTime fromTime;
    private LocalDateTime thruTime;
}
