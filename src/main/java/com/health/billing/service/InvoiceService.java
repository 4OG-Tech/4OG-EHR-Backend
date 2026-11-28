package com.health.billing.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.health.billing.dto.InvoiceNotesDTO;
import com.health.billing.dto.InvoiceRequestDTO;
import com.health.billing.dto.InvoiceResponseDTO;
import com.health.billing.repository.HealthCareClaimBillingRepository;
import com.health.billing.repository.HealthCareVisitBillingAssignRepository;
import com.health.billing.repository.HealthCareVisitBillingRepository;
import com.health.billing.repository.InvoiceItemRepository;
import com.health.billing.repository.InvoiceRepository;
import com.health.billing.repository.InvoiceRoleRepository;
import com.health.billing.repository.InvoiceStatusRepository;
import com.health.billing.repository.PaymentApplicationRepository;
import com.health.billing.repository.PaymentRepository;
import com.health.common.repository.PartyRoleRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.model.entity.HealthCareClaimBilling;
import com.health.model.entity.HealthCareVisitBilling;
import com.health.model.entity.HealthCareVisitBillingAssign;
import com.health.model.entity.InpatientInvoiceTrack;
import com.health.model.entity.Invoice;
import com.health.model.entity.InvoiceItem;
import com.health.model.entity.InvoiceRole;
import com.health.model.entity.InvoiceStatus;
import com.health.patient.repository.InpatientAdmissionRepository;
import com.health.patient.repository.InpatientInvoiceTrackRepository;
import com.health.patient.repository.PatientRepository;
import com.health.patient.service.InpatientService;
import com.health.users.repository.PartyGroupRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceService {
	
	private final InvoiceRepository invoiceRepository;
	private final InvoiceRoleRepository invoiceRoleRepository;
	private final HealthCareVisitBillingRepository healthCareVisitBillingRepository;
	private final HealthCareClaimBillingRepository healthCareClaimBillingRepository;
	private final InvoiceStatusRepository invoiceStatusRepository;
	private final InvoiceItemRepository invoiceItemRepository;
	private final HealthCareVisitBillingAssignRepository healthCareVisitBillingAssignRepository;
	private final PaymentRepository paymentRepository;
	private final PartyGroupRepository partyGroupRepository;
	private final PersonRepository personRepository;
	private final PaymentApplicationRepository paymentApplicationRepository;
	private final PartyRoleRepository partyRoleRepo;
	private final PatientRepository patientRepository;
	private final InpatientAdmissionRepository inpatientAdmissionRepository;
	private final InpatientInvoiceTrackRepository inpatientInvoiceTrackRepository;

	private final HealthCareAuditService auditService;
	private final CommonService commonService;

	@Autowired
	@Lazy
	private PaymentService paymentService;

	@Autowired
	@Lazy
	private InpatientService inpatientService;
	
	private static final String BILLING_MODULE = "BILLING";

	@Transactional
	public Map<String, Object> createUpdateInvoice(InvoiceRequestDTO request) {
		Boolean isNew;
	   
	    Map<String, Object> response = new HashMap<>();	
	    Map<String, Object> invoiceItemPast = new HashMap<>();	
	    	    
	    InvoiceResponseDTO invoice = new InvoiceResponseDTO();
	    InvoiceStatus invoiceStatus = new InvoiceStatus();
	    InvoiceItem invoiceItem = new InvoiceItem();	  
	    String invoiceId = request.getInvoiceId();
	    String invoiceSeqId = request.getInvoiceSeqId();	
	    	   	    
	    if(request.getInvoiceId().isEmpty()) {	    	
	    	LocalDateTime currentDateTime = LocalDateTime.now();
	    	invoice = generateInvoiceId(request);
	    	invoiceId = invoice.getInvoiceId();
	    		    	
	    	if(!invoice.getInvoiceId().isEmpty()) {
	    			    		
	    		invoiceStatus.setInvoiceId(invoiceId);
	    		invoiceStatus.setStatusId("INVOICE_PAID");
	    		invoiceStatus.setStatusDate(currentDateTime);
	    		
	    		invoiceStatus = invoiceStatusRepository.save(invoiceStatus);
	    		
	    	}	    	
	    }
	    	    
	   if(request.getInvoiceSeqId().isEmpty()) {
	       	invoiceSeqId = commonService.getNextSequenceValue("INVOICE_ITEM_SEQ_ID");	       	
	       	invoiceItem.setInvoiceId(invoiceId);
	       	invoiceItem.setInvoiceItemSeqId(invoiceSeqId);	
	       	isNew = true;
       }else {
    	    invoiceItemPast = invoiceItemRepository.getInvoiceItem(invoiceSeqId);
    	   	invoiceItem.setInvoiceId(request.getInvoiceId());
	       	invoiceItem.setInvoiceItemSeqId(request.getInvoiceSeqId());	 
	       	isNew = false;
			if(!Utils.isEmpty(invoiceItemPast) && !Utils.isEmpty(invoiceItemPast.get("category"))
					&& invoiceItemPast.get("category").toString().equalsIgnoreCase("Room Rent")) {
				inpatientService.changeInpatientPayment(invoiceId);
				Map<String, Object> inpatient = inpatientService.changeInpatientStatus(null, invoiceId, "revert");
				response.put("inpatientResult", inpatient);
				invoiceItem.setPatientType(null);
				invoiceItem.setRemarks(null);
			}
       }
	   
	   
	   if (request.getRemarks() != null && !request.getRemarks().isEmpty()) {
		    invoiceItem.setRemarks(request.getRemarks());
		}
	   
	   String patientType = patientRepository.findPatientTypeByPartyId(request.getPatientPartyId());
	   
	   if(Utils.isEmpty(request.getInvoiceId()) && !Utils.isEmpty(patientType) && "IN".equalsIgnoreCase(patientType)) {
		   InpatientInvoiceTrack invoiceTrack = new InpatientInvoiceTrack();
		   invoiceTrack.setInpatientInvoiceTrackId(commonService.getNextSequenceValue(AppConstants.INPATIENT_INVOICE_TRACK_ID));
		   invoiceTrack.setInvoiceId(invoiceId);
		   inpatientAdmissionRepository.findCurrentAdmissionByPatientId(request.getPatientPartyId()).ifPresentOrElse(admission -> {
			   invoiceTrack.setInpatientAdmission(admission);
		   }, () -> {
			   throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "No admitted inpatient found for the patient.");
		   });
		   inpatientInvoiceTrackRepository.save(invoiceTrack);
	   }
	   
	   if(request.getDropDown() != null && request.getDropDown().equalsIgnoreCase("room rent")) {
		   Map<String, Object> inpatient = inpatientService.changeInpatientStatus(null, invoiceId, "update");
		   response.put("inpatientResult", inpatient);
		   invoiceItem.setRemarks(request.getRemarks());
		   invoiceItem.setPatientType("IN");
		   invoiceItem.setDescription(request.getDropDown());
	   } else {
		   	invoiceItem.setDescription(request.getDescription());
	   }
	   
		invoiceItem.setInvoiceItemCodePointId(request.getCodePointId());
	   	invoiceItem.setInvoiceItemCodeId(request.getCodeId());
	   	invoiceItem.setInvoiceItemCodeType(request.getCodeType());
	   	invoiceItem.setAmount(request.getAmount());
	   	invoiceItem.setCategory(request.getDropDown());	        	
	   	invoiceItem.setQuantity(request.getQuantity());
	   	invoiceItem.setProductListId(request.getProductListId());	   	
	
	   	invoiceItem = invoiceItemRepository.save(invoiceItem);
	   	
	   	if(request.getAddFavorite()) {
	   		addInvoiceFavourite(request);
	   	}
	   	
	   		
	    List<Map<String, Object>> invoiceAmount = invoiceItemRepository.getInvoiceAmount(invoiceId);
	    float totalAmount = 0f;

	    if (invoiceAmount != null && !invoiceAmount.isEmpty()) {
	        for (Map<String, Object> invoiceAmt : invoiceAmount) {
	            Object quantityObj = invoiceAmt.get("quantity");
	            Object amountObj = invoiceAmt.get("amount");

	            if (quantityObj != null && amountObj != null) {
	                float quantity = ((Number) quantityObj).floatValue();
	                float amount = ((Number) amountObj).floatValue();
	                totalAmount += quantity * amount;
	            }
	        }
	    }


	    List<Map<String, Object>> taxItems = invoiceItemRepository.getTaxAmount(invoiceId);

	    if (taxItems != null && !taxItems.isEmpty()) {
	        for (Map<String, Object> taxItem : taxItems) {
	            float fixedAmount = ((Number) taxItem.get("fixedAmount")).floatValue();

	            float totalTaxAmount = (totalAmount / 100f) * fixedAmount;
	            totalTaxAmount = Math.round(totalTaxAmount * 100f) / 100f; // round to 2 decimals

	            String invoiceItemSeqId = taxItem.get("invoiceItemSeqId").toString();
	            BigDecimal taxBD = BigDecimal.valueOf(totalTaxAmount);

	            invoiceItemRepository.findById(invoiceItemSeqId).ifPresentOrElse(invoiceItemEntity -> {
	                invoiceItemEntity.setAmount(taxBD);
	                invoiceItemRepository.save(invoiceItemEntity);
	            }, () -> {
	                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
	            });
	        }
	    }


	    List<Map<String, Object>> discountItems = invoiceItemRepository.getDiscountAmount(invoiceId);

	    if (discountItems != null && !discountItems.isEmpty()) {
	        for (Map<String, Object> discountItem : discountItems) {
	            float fixedAmount = ((Number) discountItem.get("fixedAmount")).floatValue();

	            float totalDiscountAmount = -((totalAmount / 100f) * fixedAmount);
	            totalDiscountAmount = Math.round(totalDiscountAmount * 100f) / 100f;

	            String invoiceItemSeqId = discountItem.get("invoiceItemSeqId").toString();
	            BigDecimal discountBD = BigDecimal.valueOf(totalDiscountAmount);

	            invoiceItemRepository.findById(invoiceItemSeqId).ifPresentOrElse(invoiceItemEntity -> {
	                invoiceItemEntity.setAmount(discountBD);
	                invoiceItemRepository.save(invoiceItemEntity);
	            }, () -> {
	                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
	            });
	        }
	    }	   	
	    
	    invoice = InvoiceResponseDTO.builder()
	    		 .invoiceId(invoiceId)
				 .partyIdFrom(invoice.getPartyIdFrom())
				 .parentPartyId(invoice.getParentPartyId())
				 .amount(invoiceItem.getAmount())
				 .quantity(invoiceItem.getQuantity())
				 .description(invoiceItem.getDescription())
				 .invoiceSeqId(invoiceSeqId)
				 .dropDown(invoiceItem.getCategory())
				 .remarks(invoiceItem.getRemarks())
	    		 .build();
	    
	    response.put("invoice",invoice);
	    response.put("invoiceAmount", getInvoiceTotal(invoiceId));
		response.put("paymentAmount", paymentService.getPaymentTotal(invoiceId));
		response.put("discountAmount", getDiscountTotal(invoiceId));
		response.put("stripeFeeAmount", getStripeFeeTotal(invoiceId));
		response.put("taxAmount", getTaxTotal(invoiceId));
	
		if(isNew) {
			
			String descriptionInvoice ="Invoice Created <br> INVOICE-ID: "+invoiceItem.getInvoiceItemSeqId();
			auditService.commonAuditLog(BILLING_MODULE,"Billing", "Create",request.getParentPartyId(),null, descriptionInvoice);
			
			String description ="INVOICEID: "+invoiceItem.getInvoiceItemSeqId()+ "<br> ItemService Created : "+invoiceItem.getDescription()+" <br> Created the Price: "+invoiceItem.getAmount();
			auditService.commonAuditLog(BILLING_MODULE,"ItemService", "Create",request.getParentPartyId(),null, description);
		} else {
		    StringBuilder description = new StringBuilder();
		    description.append("INVOICEID: ").append(invoiceItem.getInvoiceId()).append("<br> ItemServiceCode Edited");

		    if (!invoiceItemPast.isEmpty()) {
		        boolean hasChanges = false;

		        String oldDescription = Objects.toString(invoiceItemPast.get("description"), "").trim();
		        String newDescription = Objects.toString(invoiceItem.getDescription(), "").trim();

		        if (!oldDescription.equals(newDescription)) {
		            description.append("<br><br>Changed Item/Service from ' ").append(oldDescription)
		                       .append(" '  to  ' ").append(newDescription).append(" '");
		            hasChanges = true;
		        }

		        String oldQuantity = Objects.toString(invoiceItemPast.get("quantity"), "").trim();
		        String newQuantity = Objects.toString(invoiceItem.getQuantity(), "").trim();

		        if (!oldQuantity.equals(newQuantity)) {
		            description.append("<br>Changed Quantity from ' ").append(oldQuantity)
		                       .append(" '  to  ' ").append(newQuantity).append(" '");
		            hasChanges = true;
		        }

		        String oldAmount = Objects.toString(invoiceItemPast.get("amount"), "").trim();
		        String newAmount = Objects.toString(invoiceItem.getAmount(), "").trim();

		        if (!oldAmount.equals(newAmount)) {
		            description.append("<br>Changed Price from ' ").append(oldAmount)
		                       .append(" '  to  ' ").append(newAmount).append(" '");
		            hasChanges = true;
		        }

		        if (hasChanges) {
		            auditService.commonAuditLog(BILLING_MODULE, "ItemService", "Update", request.getParentPartyId(), null, description.toString());
		        }
		    }
		}

	    return response;
	}
	
	@Transactional
	private final InvoiceResponseDTO generateInvoiceId(InvoiceRequestDTO request) {
		
		Invoice invoice = new Invoice();
		InvoiceRole invoiceRole = new InvoiceRole();
		HealthCareVisitBilling healthCareVisitBilling = new HealthCareVisitBilling();
		HealthCareClaimBilling healthCareClaimBilling = new HealthCareClaimBilling();
		String parentId = CurrentUserUtils.getParentId();
		if(request.getInvoiceId().isEmpty()) {
			String invoiceId = commonService.getNextSequenceValue("INVOICE_ID");
			LocalDateTime currentDate = LocalDateTime.now();		
			invoice.setInvoiceId(invoiceId);
						
			if (request.getPartyIdFrom() != null && !request.getPartyIdFrom().isBlank()) {
			    invoice.setPartyIdFrom(request.getPartyIdFrom());
			} else {
			    invoice.setPartyIdFrom(null); 
			}
			
			if (request.getPatientPartyId() != null && !request.getPatientPartyId().isBlank()) {
			    invoice.setPartyId(request.getPatientPartyId());
			} else {
			    invoice.setPartyId(null); 
			}	
			
			
			invoice.setRoleTypeId(request.getRoleTypeId());
			invoice.setInvoiceDate(currentDate);
			invoice.setInvoiceTypeId("SALES_INVOICE");
			
			invoice = invoiceRepository.save(invoice);
						
			invoiceRole.setPartyId(parentId);
			invoiceRole.setInvoiceId(invoiceId);
			invoiceRole.setDatetimePerformed(currentDate);
			String role = partyRoleRepo.findRoleByPartyId(CurrentUserUtils.getParentId());
			invoiceRole.setRoleTypeId(role);
			
			invoiceRole = invoiceRoleRepository.save(invoiceRole);
			
			if(request.getVisitId() != null && !request.getVisitId().isEmpty()) {
				
				String healthCareVisitBillingId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_BILLING");
				healthCareVisitBilling.setHealthCareVisitId(request.getVisitId());
				healthCareVisitBilling.setInvoiceId(invoiceId);
				healthCareVisitBilling.setHealthCareBillingId(healthCareVisitBillingId);
				
				healthCareVisitBilling = healthCareVisitBillingRepository.save(healthCareVisitBilling);								
			}
			
			if (request.getClaimId() != null && !request.getClaimId().isEmpty()) {
			    String healthCareClaimBillingId = commonService.getNextSequenceValue("HEALTH_CARE_CLAIM_BILLING");
			    
			    healthCareClaimBilling.setClaimId(request.getClaimId());
			    healthCareClaimBilling.setInvoiceId(invoiceId);
			    healthCareClaimBilling.setHealthCareClaimId(healthCareClaimBillingId);
			    
			    healthCareClaimBilling = healthCareClaimBillingRepository.save(healthCareClaimBilling);								
			}

					
		}
		
		if(invoice.getInvoiceId() == null) return null;
				
		return InvoiceResponseDTO.builder()
			    .invoiceId(invoice.getInvoiceId())
			    .partyIdFrom(invoice.getPartyIdFrom())
			    .parentPartyId(invoice.getPartyId())
			    .build();
	}
	
	
	public Map<String, Object> getInvoice(String invoiceId){
		
		Map<String, Object> response = new HashMap<>();
		
		
		if(invoiceId.isEmpty()) {
			throw new GlobalException(ResponseMessage.MISSING_PARAM);
		}
		
		List<Map<String, Object>> invoice = invoiceItemRepository.getInvoice(invoiceId);
		
		response.put("isAdmissionInvoice", inpatientInvoiceTrackRepository.existsByInvoiceId(invoiceId));
		response.put("rows", invoice);
		response.put("invoiceAmount", getInvoiceTotal(invoiceId));
		response.put("paymentAmount", paymentService.getPaymentTotal(invoiceId));
		response.put("discountAmount", getDiscountTotal(invoiceId));
		response.put("stripeFeeAmount", getStripeFeeTotal(invoiceId));
		response.put("taxAmount", getTaxTotal(invoiceId));
		
		return response;
	}
		
	@Transactional
	public Map<String, Object> deleteInvoiceItem(String invoiceId, String invoiceSeqItemId, String partyIdFrom,
			String partyIdTo) {
		
		Map<String, Object> response = new HashMap<>();
		
		invoiceItemRepository.findById(invoiceSeqItemId).ifPresentOrElse(invoice -> {	
			if ("Room Rent".equalsIgnoreCase(invoice.getCategory())) {
		        inpatientService.changeInpatientStatus(null, invoiceId, "revert");
		    }
			invoiceItemRepository.deleteInvoiceItem(invoiceSeqItemId, invoiceId);
		}, () -> {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
		});
		

	    List<Map<String, Object>> invoiceAmount = invoiceItemRepository.getInvoiceAmount(invoiceId);
	    float totalAmount = 0f;

	    if (invoiceAmount != null && !invoiceAmount.isEmpty()) {
	        for (Map<String, Object> invoiceItem : invoiceAmount) {
	            Object quantityObj = invoiceItem.get("quantity");
	            Object amountObj = invoiceItem.get("amount");

	            if (quantityObj != null && amountObj != null) {
	                float quantity = ((Number) quantityObj).floatValue();
	                float amount = ((Number) amountObj).floatValue();
	                totalAmount += quantity * amount;
	            }
	        }
	    }

	  
	    List<Map<String, Object>> taxItems = invoiceItemRepository.getTaxAmount(invoiceId);

	    if (taxItems != null && !taxItems.isEmpty()) {
	        for (Map<String, Object> taxItem : taxItems) {
	            float fixedAmount = ((Number) taxItem.get("fixedAmount")).floatValue();

	            float totalTaxAmount = (totalAmount / 100f) * fixedAmount;
	            totalTaxAmount = Math.round(totalTaxAmount * 100f) / 100f; // round to 2 decimals

	            String invoiceItemSeqId = taxItem.get("invoiceItemSeqId").toString();
	            BigDecimal taxBD = BigDecimal.valueOf(totalTaxAmount);

	            invoiceItemRepository.findById(invoiceItemSeqId).ifPresentOrElse(invoiceItemEntity -> {
	                invoiceItemEntity.setAmount(taxBD);
	                invoiceItemRepository.save(invoiceItemEntity);
	            }, () -> {
	                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
	            });
	        }
	    }
	   
	    List<Map<String, Object>> discountItems = invoiceItemRepository.getDiscountAmount(invoiceId);

	    if (discountItems != null && !discountItems.isEmpty()) {
	        for (Map<String, Object> discountItem : discountItems) {
	            float fixedAmount = ((Number) discountItem.get("fixedAmount")).floatValue();

	            float totalDiscountAmount = -((totalAmount / 100f) * fixedAmount);
	            totalDiscountAmount = Math.round(totalDiscountAmount * 100f) / 100f;

	            String invoiceItemSeqId = discountItem.get("invoiceItemSeqId").toString();
	            BigDecimal discountBD = BigDecimal.valueOf(totalDiscountAmount);

	            invoiceItemRepository.findById(invoiceItemSeqId).ifPresentOrElse(invoiceItemEntity -> {
	                invoiceItemEntity.setAmount(discountBD);
	                invoiceItemRepository.save(invoiceItemEntity);
	            }, () -> {
	                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
	            });
	        }
	    }
		
		response.put("invoiceSeqItemId", invoiceSeqItemId);
		response.put("invoiceAmount", getInvoiceTotal(invoiceId));
		response.put("paymentAmount", paymentService.getPaymentTotal(invoiceId));
		response.put("discountAmount", getDiscountTotal(invoiceId));
		response.put("stripeFeeAmount", getStripeFeeTotal(invoiceId));
		response.put("taxAmount", getTaxTotal(invoiceId));
		
		return response;

	}
	
	
	public double getInvoiceTotal(String invoiceId) {
		
		if (invoiceId == null || invoiceId.isEmpty()) {
		    throw new GlobalException(ResponseMessage.MISSING_PARAM);
		}

		Map<String, Object> invoice = invoiceItemRepository.getInvoiceTotal(invoiceId);
		BigDecimal invoiceTotal = BigDecimal.ZERO;

		if (invoice != null && invoice.get("total") != null) {
		    invoiceTotal = (BigDecimal) invoice.get("total");
		}
		return invoiceTotal.doubleValue();
	}
	
	public double getTaxTotal(String invoiceId) {
		
		if(invoiceId.isEmpty()) {
			throw new GlobalException(ResponseMessage.MISSING_PARAM);
		}
		Map<String, Object> tax = invoiceItemRepository.getTaxTotal(invoiceId);			
		BigDecimal taxTotal = BigDecimal.ZERO;
		if(tax != null && tax.get("total") != null) {
			taxTotal = (BigDecimal) tax.get("total");
		}	
		
		return taxTotal.doubleValue();
	}
	
	public double getDiscountTotal(String invoiceId) {
		
		if(invoiceId.isEmpty()) {
			throw new GlobalException(ResponseMessage.MISSING_PARAM);
		}

		Map<String, Object> discount = invoiceItemRepository.getDiscountTotal(invoiceId);		
		BigDecimal discountTotal = BigDecimal.ZERO;		
		if(discount != null && discount.get("total") != null) {
			discountTotal = (BigDecimal) discount.get("total");
		}	
		
		return discountTotal.doubleValue();
	}
	
	public double getStripeFeeTotal(String invoiceId) {
		
		if(invoiceId.isEmpty()) {
			throw new GlobalException(ResponseMessage.MISSING_PARAM);
		}

		Map<String, Object> stripeFee = invoiceItemRepository.getStripeFeeTotal(invoiceId);		
		BigDecimal stripeFeeTotal = BigDecimal.ZERO;		
		if(stripeFee != null && stripeFee.get("total") != null) {
			stripeFeeTotal = (BigDecimal) stripeFee.get("total");
		}	
		
		return stripeFeeTotal.doubleValue();
	}
	
	public Map<String, Object> getTax(String invoiceId){
		
		Map<String, Object> response = new HashMap<>();
		
		
		if(invoiceId.isEmpty()) {
			throw new GlobalException(ResponseMessage.MISSING_PARAM);
		}
		
		List<Map<String, Object>> tax = invoiceItemRepository.getTax(invoiceId);
		
		response.put("rows", tax);
		response.put("invoiceAmount", getInvoiceTotal(invoiceId));
		response.put("paymentAmount", paymentService.getPaymentTotal(invoiceId));
		response.put("discountAmount", getDiscountTotal(invoiceId));
		response.put("stripeFeeAmount", getStripeFeeTotal(invoiceId));
		response.put("taxAmount", getTaxTotal(invoiceId));
		
		return response;
	}

	public Map<String, Object> getDiscount(String invoiceId){
		
		Map<String, Object> response = new HashMap<>();
		
		
		if(invoiceId.isEmpty()) {
			throw new GlobalException(ResponseMessage.MISSING_PARAM);
		}
		
		List<Map<String, Object>> discount = invoiceItemRepository.getDiscount(invoiceId);
		
		response.put("rows", discount);
		response.put("invoiceAmount", getInvoiceTotal(invoiceId));
		response.put("paymentAmount", paymentService.getPaymentTotal(invoiceId));
		response.put("discountAmount", getDiscountTotal(invoiceId));
		response.put("stripeFeeAmount", getStripeFeeTotal(invoiceId));
		response.put("taxAmount", getTaxTotal(invoiceId));
		
		return response;
	}
	
	@Transactional
	public Map<String, Object> updateInvoiceNotes(InvoiceNotesDTO request) {
		
	
		Map<String, Object> response = new HashMap<>();
						
		invoiceRepository.findById(request.getInvoiceId()).ifPresentOrElse(inv -> {					
			if(request.getInvoiceMessage().isEmpty()) {
				inv.setInvoiceMessage(null);	
			}else {
				inv.setInvoiceMessage(request.getInvoiceMessage());	
			}					
			 invoiceRepository.save(inv);
		}, () -> {
			throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR);
		});
						
		response.put("invoiceNotes", request.getInvoiceMessage());
		
		return response;
	}
	
	public Map<String, Object> getInvoiceNotes(String invoiceId){
		
		Map<String, Object> response = new HashMap<>();
		
		
		if(invoiceId.isEmpty()) {
			throw new GlobalException(ResponseMessage.MISSING_PARAM);
		}
		
		Map<String, Object> discount = invoiceRepository.getInvoiceNotes(invoiceId);
		
		response.put("rows", discount);
		
		return response;
	}
	
	@Transactional
	public Map<String, Object> addInvoiceFavourite(InvoiceRequestDTO request) {
	   
	    Map<String, Object> response = new HashMap<>();
	    
	    String assignId = "";
        String doctorPartyId = CurrentUserUtils.getPartyId();       
        boolean isDuplicate = Utils.isEmpty(assignId)
                ? healthCareVisitBillingAssignRepository.existsByDescriptionAndDoctorParty_PartyId(request.getDescription(), doctorPartyId)
                : healthCareVisitBillingAssignRepository.existsByDescriptionAndDoctorParty_PartyIdAndHealthCareVisitBillingAssignIdNot(request.getDescription(), doctorPartyId, assignId);

        if (isDuplicate)
            throw new GlobalException(ResponseMessage.FAVOURITE_ITEM_ALREADY_EXISTS);

        if (Utils.isEmpty(assignId)) {
            assignId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_BILLING_ASSIGN_ID");         
        } else if (healthCareVisitBillingAssignRepository.findById(assignId).isEmpty()) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Data not found with ID: " + assignId);
        }
        HealthCareVisitBillingAssign entity = new HealthCareVisitBillingAssign();
        entity.setHealthCareVisitBillingAssignId(assignId);
        entity.setDescription(request.getDescription());
        entity.setQuantity(request.getQuantity() != null ? request.getQuantity() : BigDecimal.ONE);
        entity.setAmount(request.getAmount() != null ? request.getAmount() : BigDecimal.ZERO);
        entity.setDoctorPartyId(doctorPartyId);
        entity.setItemCode(request.getCodeId());
        entity.setItemCodeId(request.getCodePointId());
        entity.setItemCode(request.getCodeId());
        entity.setShortDescription(request.getShortDescription());
        entity = healthCareVisitBillingAssignRepository.save(entity);
       
        response.put("invoiceFavorite",entity);
	    
	    return response;
	}
	
	@Transactional
	public ResponseDTO<Object> updateUserInvoice(String invoiceId, String patientPartyId, String partyIdFrom, String partyIdTo){
			
		if (invoiceId.isEmpty())
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invoice ID cannot be empty.");
		
		
		invoiceRepository.findById(invoiceId).ifPresentOrElse(invoice -> {					
			
			if(patientPartyId.isEmpty()) {
				invoice.setPartyId(null);	
			}else {
				invoice.setPartyId(patientPartyId);
			}			
			if(partyIdFrom.isEmpty()) {
				invoice.setPartyIdFrom(null);	
			}else {
				invoice.setPartyIdFrom(partyIdFrom);	
			}								
			invoiceRepository.save(invoice);
		}, () -> {
			throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR);
		});
		
		List<Map<String, Object>> paymentList = paymentRepository.getListPaymentApplication(invoiceId);
		
		
		for (int i = paymentList.size() - 1; i >= 0; i--) {
			String paymentId = (String) paymentList.get(i).get("paymentId");
			paymentRepository.findById(paymentId).ifPresentOrElse(payment -> {					
				
				
				
				if(patientPartyId.isEmpty()) {
					payment.setPartyIdTo(null);
				}else {
					payment.setPartyIdTo(patientPartyId);
				}
				
				if(partyIdFrom.isEmpty()) {
					payment.setPartyIdFrom(null);
				}else {
					payment.setPartyIdFrom(partyIdFrom);
				}
				
				
				
				paymentRepository.save(payment);
			}, () -> {
				throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR);
			});
		}
								
		return ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS);
	}
	
	public Map<String, Object> getInvoiceEncrypted(String invoiceId){
		
		Map<String, Object> response = new HashMap<>();
		Map<String, Object> patient = null;
		Map<String, Object> doctor = null;
		
		if(invoiceId.isEmpty()) {
			throw new GlobalException(ResponseMessage.MISSING_PARAM);
		}
				
		Map<String, Object> invoice = invoiceRepository.getInvoiceData(invoiceId);			
		String groupName = partyGroupRepository.findGroupNameByPartyId(CurrentUserUtils.getParentId());
		
		if(invoice != null && invoice.get("partyId") != null) {
			patient = personRepository.findPersonByPartyId(invoice.get("partyId").toString());
		}
		
		if(invoice != null && invoice.get("partyIdFrom") != null) {
			doctor = personRepository.findPersonByPartyId(invoice.get("partyIdFrom").toString());
		}						
		response.put("invoice", invoice);
		response.put("doctor", doctor);
		response.put("patient", patient);		
		response.put("groupName", groupName);	
		
		return response;
	}
	
	
	@Transactional
	public ResponseDTO<Object> finalizeBill(String invoiceId) {
		
		if(invoiceId.isEmpty()) {
			throw new GlobalException(ResponseMessage.MISSING_PARAM);
		}
				
		invoiceRepository.findById(invoiceId).ifPresentOrElse(inv -> {								
			inv.setFinalizeBill("1");						
			invoiceRepository.save(inv);
		}, () -> {
			throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR);
		});
		
		
		String descriptionInvoice ="Bill finalized <br> INVOICE-ID: "+invoiceId;
		auditService.commonAuditLog(BILLING_MODULE,"Billing", "Complete",CurrentUserUtils.getParentId(),null, descriptionInvoice);
		
		return ResponseDTO.success(null, ResponseMessage.FINALIZE_BILL);
	}
	
	@Transactional
	public ResponseDTO<Object> deleteInvoice(String invoiceId) {
	    if (invoiceId == null || invoiceId.isEmpty()) {
	        throw new GlobalException(ResponseMessage.MISSING_PARAM);
	    }
	   
	    List<Map<String, Object>> paymentApplicationList = paymentApplicationRepository.getPaymentAppplicationList(invoiceId);
	   
	    List<String> paymentIds = paymentApplicationList.stream()
	        .map(p -> p.get("paymentId").toString())
	        .collect(Collectors.toList());
	    
	    if(inpatientService.checkInvoiceHasRoomRent(invoiceId)) {
	    	inpatientService.changeInpatientStatus(null, invoiceId, "revert");
		}
	   
	    paymentApplicationRepository.deleteByInvoiceId(invoiceId);
	    
	    if (!paymentIds.isEmpty()) {
	        paymentRepository.deleteAllById(paymentIds);
	    }
	    
	    healthCareVisitBillingRepository.deleteByInvoiceId(invoiceId);
	    invoiceItemRepository.deleteByInvoiceId(invoiceId);
	    invoiceRoleRepository.deleteByInvoiceId(invoiceId);	    
	    invoiceStatusRepository.deleteByInvoiceId(invoiceId);
	    inpatientInvoiceTrackRepository.deleteByInvoiceId(invoiceId);
	    invoiceRepository.deleteByInvoiceId(invoiceId);	    
	    	    
	    return ResponseDTO.success(null, ResponseMessage.INVOICE_DELETED);
	}
	
	@Transactional
	public ResponseDTO<Object> deleteInvoices(List<String> invoiceIds) {
	    if (invoiceIds == null || invoiceIds.isEmpty()) {
	        throw new GlobalException(ResponseMessage.MISSING_PARAM);
	    }

	    // Collect all payment IDs across all invoice IDs
	    List<String> allPaymentIds = new ArrayList<>();

	    for (String invoiceId : invoiceIds) {
	        List<Map<String, Object>> paymentApplications = paymentApplicationRepository.getPaymentAppplicationList(invoiceId);
	        List<String> paymentIds = paymentApplications.stream()
	                .map(p -> p.get("paymentId").toString())
	                .collect(Collectors.toList());

	        if (!paymentIds.isEmpty()) {
	            allPaymentIds.addAll(paymentIds);
	        }

	        paymentApplicationRepository.deleteByInvoiceId(invoiceId);
	        healthCareVisitBillingRepository.deleteByInvoiceId(invoiceId);
	        invoiceItemRepository.deleteByInvoiceId(invoiceId);
	        invoiceRoleRepository.deleteByInvoiceId(invoiceId);
	        invoiceStatusRepository.deleteByInvoiceId(invoiceId);
		    inpatientInvoiceTrackRepository.deleteByInvoiceId(invoiceId);
	        invoiceRepository.deleteByInvoiceId(invoiceId);
	    }

	    if (!allPaymentIds.isEmpty()) {
	        paymentRepository.deleteAllById(allPaymentIds);
	    }

	    return ResponseDTO.success(null, ResponseMessage.INVOICE_DELETED);
	}

	
	public Map<String, Object> getPayment(String invoiceId, String partyId){
		
		Map<String, Object> response = new HashMap<>();
		
		
		if(invoiceId.isEmpty()) {
			throw new GlobalException(ResponseMessage.RECORD_NOT_FOUND_MESSAGE);
		}
		
		List<Map<String, Object>> payment = invoiceRepository.getPaymentsByInvoiceId(invoiceId);
		
		response.put("rows", payment);
		response.put("invoiceAmount", getInvoiceTotal(invoiceId));
		response.put("paymentAmount", paymentService.getPaymentTotal(invoiceId));
		response.put("discountAmount", getDiscountTotal(invoiceId));
		response.put("stripeFeeAmount", getStripeFeeTotal(invoiceId));
		response.put("taxAmount", getTaxTotal(invoiceId));
		
		return response;
	}
	
		
	public Map<String, Object> getGenerateBill(String visitId, String search) {
	    if (visitId == null || visitId.isEmpty()) {
	        throw new GlobalException(ResponseMessage.MISSING_PARAM);
	    }

	    List<Map<String, Object>> mergeData = new ArrayList<>();

	    List<Map<String, Object>> procedure = invoiceItemRepository.findProceduresByVisitId(visitId, search);
	    List<Map<String, Object>> labOrder = invoiceItemRepository.findLabResultsByVisitId(visitId, search);
	    List<Map<String, Object>> drug = invoiceItemRepository.findDrugResultsByVisitId(visitId, search);

	    if (procedure != null && !procedure.isEmpty()) {
	        mergeData.addAll(procedure);
	    }
	    if (labOrder != null && !labOrder.isEmpty()) {
	        mergeData.addAll(labOrder);
	    }
	    if (drug != null && !drug.isEmpty()) {
	        mergeData.addAll(drug);
	    }

	    Map<String, Object> response = new HashMap<>();
	    response.put("rows", mergeData);

	    return response;
	}
	
	public List<Map<String, Object>> getSearchItemService(String search) {
	    if (search == null || search.trim().isEmpty()) {
	        throw new GlobalException(ResponseMessage.MISSING_PARAM);
	    }
	    String normalizedSearch = search
	    		.replaceAll("[#%&@:!*'~><()\"+\\-]", " ")
	            .replaceAll("\\s+", " ").trim();
	    return invoiceItemRepository.findSearchInvoiceItem(CurrentUserUtils.getParentId(), normalizedSearch);
	}

	public ResponseEntity<List<String>> getInvoiceIds(String patientPartyId,String dateFilter,String customFromDate,String customEndDate) {
		LocalDate startDate = null;
	    LocalDate endDate = null;
		Map<String, Date> range = Utils.buildDateRange(dateFilter, customFromDate, customEndDate);
    	Date startDateObj = range.get("startDate");
		Date endDateObj = range.get("endDate");
        startDate = (startDateObj == null) ? null : startDateObj.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
	    endDate = (endDateObj == null) ? null : endDateObj.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
	    
	    List<String> invoiceIds = invoiceRepository.findInvoiceIdsByPartyIdAndDateRange(patientPartyId, startDate, endDate);
	    return ResponseEntity.ok(invoiceIds);
	}


	
}	
