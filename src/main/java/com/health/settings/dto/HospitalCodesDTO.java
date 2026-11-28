package com.health.settings.dto;

import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Data
public class HospitalCodesDTO {
	String type;
    private String productId;          
    private String itemCodeId; 
    private String medicationCodeId;
    private String procedureCodeId;
    private String procedureCode;
    private String medicationCode;
    private String labOrderCode;
    private String description;
    private BigDecimal price;
    private String strength;
    private String result;
    private String resultUnit;
    private String referenceRange;
    private String itemCode;
    private String hospitalPartyId;
    private String company;
	private String labOrderCodeId;
	private String codeType;
}