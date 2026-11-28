package com.health.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
//import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Data;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceResponseDTO {		
	private String action;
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
    private String remarks;
    
//    private List<InvoiceItemDTO> rows;
//    private BigDecimal invoiceAmount;
//    private BigDecimal paymentAmount;
//    private BigDecimal discountAmount;
//    private BigDecimal stripeFeeAmount;
//    private BigDecimal taxAmount;
}