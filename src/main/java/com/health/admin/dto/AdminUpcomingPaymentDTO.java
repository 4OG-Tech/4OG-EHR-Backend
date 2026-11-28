package com.health.admin.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUpcomingPaymentDTO {
    private boolean status;
    private String errorMessage;
    private List<UpcomingPayment> upcomingPayments;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpcomingPayment {
        private Long nextSchedule;
        private Long quantity;
        private String interval;
    }
}
