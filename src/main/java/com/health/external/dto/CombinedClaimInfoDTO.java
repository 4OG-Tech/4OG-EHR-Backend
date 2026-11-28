package com.health.external.dto;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;

import lombok.Data;

@Data
public class CombinedClaimInfoDTO {

    private String claimId;
    private PersonAddressDTO personAddress;
    private List<InsuranceInformationResponceDTO> insuranceInfo;
    private BillingProviderRequestDTO billingProvider;
    private ClaimHeaderGetDTO claimHeader;
    private List<ClaimDiagnosisGetDTO> claimDiagnoses;
    private List<ClaimProcedureGetDTO> claimProcedures;
    ResponseEntity<byte[]> physicianImage;
    private String providerPartyId;
    private ClaimBillingSummaryGetDTO claimBillingSummary;
    private String physicianSign;
    private String billingNo;
    private LocalDate startDateRange;
    private LocalDate endDateRange;
    

}
