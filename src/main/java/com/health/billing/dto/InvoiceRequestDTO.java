package com.health.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;


@Data
public class InvoiceRequestDTO {	
    private String dropDown;
    private String description;
    private BigDecimal amount;
    private BigDecimal quantity;
    private String doctorPartyId;
    private String partyIdFrom;    
    private String patientPartyId;
    private String invoiceId;
    private String invoiceSeqId;
    private String roleTypeId;   
    private String partyIdTo;  
    private String parentPartyId;
    private Boolean addFavorite;
    private String labels;   
    private LocalDateTime fromDate;
    private String visitId;
    private String codePointId;
    private String codeId;
    private String codeType;
    private String productListId;
    private String remarks;
    private String shortDescription;
    private String claimId;
}