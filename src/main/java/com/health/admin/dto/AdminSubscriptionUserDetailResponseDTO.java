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
public class AdminSubscriptionUserDetailResponseDTO {

    // General info
    private String partyId;
    private String name;
    private String email;
    private String organizationName;
    private String createdOn;
    private String mobile;

    // Subscription details
    private String planName;
    private String amount;
    private String currencySymbol;
    private String planInterval;
    private String subscriptionStatus;
    private Long subscribedOn;
    private Long planValidUpto;

    // Payment method
    private String paymentMethod;
    private String paymentMethodLast4;

    // Upcoming payments
    private List<AdminUpcomingPaymentDTO.UpcomingPayment> upcomingPayments;
}
