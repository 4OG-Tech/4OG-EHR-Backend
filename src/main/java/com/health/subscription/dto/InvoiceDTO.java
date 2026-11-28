package com.health.subscription.dto;

import lombok.Data;

@Data
public class InvoiceDTO {
    private Long amountDue;
    private String currency;
    private Long amount;
    private String customer;
    private String description;
    private String plan;
    private String status;
    private String date;
    private Boolean paid;
    private String invoiceId;
    private String invoicepdf;

    public InvoiceDTO(Long amountDue, String currency, Long amountPaid, String customer,String description,String plan,String status, String date, Boolean paid , String invoiceId,String invoicepdf) {
        this.amountDue = amountDue;
        this.currency = currency;
        this.amount = amountPaid;
        this.customer = customer;
        this.description=description;
        this.plan=plan;
        this.status=status;
        this.date = date;
        this.paid = paid;
        this.invoiceId=invoiceId;
        this.invoicepdf = invoicepdf;
    }

}
