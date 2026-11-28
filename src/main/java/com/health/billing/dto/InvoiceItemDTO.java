package com.health.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data

@Builder
public class InvoiceItemDTO {
	String invoiceId;
	String invoiceItemSeqId;
	BigDecimal amount;
	BigDecimal fixedAmount;
	String description;
	LocalDateTime createdStamp;
	String remarks;
	String category;
	String productListId;
	String invoiceItemCodeType;
	String invoiceItemCodeId;	
}
