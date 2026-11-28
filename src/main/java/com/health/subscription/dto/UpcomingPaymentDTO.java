package com.health.subscription.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor  // Add this
@AllArgsConstructor
public class UpcomingPaymentDTO {
    private Long nextSchedule;
    private Long quantity;
    private String interval;
}
