package com.health.billing.dto;



import lombok.Data;


@Data
public class InvoiceNotesDTO {
	private String invoiceMessage;
	private String invoiceId;
	private String partyIdFrom;
	private String partyIdTo;	
}
