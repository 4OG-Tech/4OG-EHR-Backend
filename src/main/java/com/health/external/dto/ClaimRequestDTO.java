package com.health.external.dto;

import java.util.List;

import com.health.model.entity.ClaimHeader;

import lombok.Data;

@Data
public class ClaimRequestDTO {
	private String sendRequest;
	private String providerPartyId;
    private ClaimHeader claimHeader;
    private List<ClaimDiagnosisDTO> diagnoses;
    private List<ClaimProcedureDTO> procedures;
    private ClaimBillingSummaryDTO billingSummary;
    private InsuranceInformationRequestDTO primaryInsuranceInfo;
    private InsuranceInformationRequestDTO secondaryInsuranceInfo;
    private BillingProviderRequestDTO billingProvider;   
    private List<InsuranceInformationResponceDTO> insuranceInfo;
    private DateRangeDTO dateRange;

}
