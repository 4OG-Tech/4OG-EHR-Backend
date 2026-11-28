package com.health.billing.dto;

import java.math.BigDecimal;
import lombok.Data;


@Data
public class DiscountResponseDTO {	   
    private BigDecimal amount;
    private BigDecimal quantity;
    private String description;
    private String invoiceId;
    private String invoiceSeqId;   
    private String partyIdTo;   
    private String visitId;
    private String codePointId;
    private String codeId;
    private String codeType;
    private String productListId; 
    private String discount;
}