package com.health.patient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InpatientDTO {

   private String patientName;
   private String admissionId;
   private String partyId;
   private String invoiceId;
   private String admissionDate;
   private String dischargeDate;
   private String admissionType;
   private String bedId;
   private String bedNo;
   private String roomId;
   private String roomNo;
   private String dischargeSummary;
   private String status;
   private boolean hasAtLeastOneInvoice;

}
