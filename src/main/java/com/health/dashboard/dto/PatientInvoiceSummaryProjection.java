package com.health.dashboard.dto;

import java.time.LocalDate;

public interface PatientInvoiceSummaryProjection {
	String getProviderName();
    String getPartyIdFrom();
    String getInvoiceId();
    String getInvoiceTime();
    LocalDate getInvoiceDate();
}
