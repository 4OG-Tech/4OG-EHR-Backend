package com.health.billing.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.billing.dto.PaymentRequestDTO;
import com.health.billing.dto.PaymentResponseDTO;
import com.health.billing.repository.HealthCareClaimBillingRepository;
import com.health.billing.repository.HealthCareVisitBillingRepository;
import com.health.billing.repository.InvoiceRepository;
import com.health.billing.repository.InvoiceRoleRepository;
import com.health.billing.repository.PaymentApplicationRepository;
import com.health.billing.repository.PaymentRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.model.entity.HealthCareClaimBilling;
import com.health.model.entity.HealthCareVisitBilling;
import com.health.model.entity.Invoice;
import com.health.model.entity.InvoiceRole;
import com.health.model.entity.Payment;
import com.health.model.entity.PaymentApplication;
import com.health.patient.service.InpatientService;
import com.health.util.CurrentUserUtils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {


	private final CommonService commonService;
	private final InvoiceRepository invoiceRepository;
	private final InvoiceRoleRepository invoiceRoleRepository;
	private final HealthCareVisitBillingRepository healthCareVisitBillingRepository;
	private final HealthCareClaimBillingRepository healthCareClaimBillingRepository;
	private final PaymentApplicationRepository paymentApplicationRepository;
	private final PaymentRepository paymentRepository;
	private final HealthCareAuditService auditService;

	@Autowired
	@Lazy
	private InpatientService inpatientService;
	
	private static final String BILLING_MODULE = "BILLING";
	
	@Transactional
	public List<PaymentResponseDTO> createUpdatePayment(PaymentRequestDTO request) {
	   
	    List<PaymentResponseDTO> paymentList = new ArrayList<>();
	    
	    Map<String, Object> pastPayment = new HashMap<>();
	    
	    Boolean isNew;
	    Payment payment = new Payment();
	    PaymentApplication paymentApplication = new PaymentApplication();
	    
	    LocalDateTime currentDateTime  = LocalDateTime.now();
	    PaymentResponseDTO paymentRes = new PaymentResponseDTO();
	    String invoiceId = request.getInvoiceId();
	    String paymentId = request.getPaymentId();
	    String paymentApplicationId = request.getPaymentApplicationId();
	    boolean newInvoice = false;
	    
	    if(invoiceId.isEmpty()) {
	    	paymentRes = generateInvoiceId(request);
	    	newInvoice = true;
	    	request.setInvoiceId(paymentRes.getInvoiceId());
	    	invoiceId = paymentRes.getInvoiceId();
	    }
	    
	   	    
	    if(request.getPartyIdFrom().isEmpty()) {
	    	payment.setPartyIdFrom(null);
	    }else {
	    	payment.setPartyIdFrom(request.getPartyIdFrom());
	    }	    
	    if(request.getPartyIdTo().isEmpty()) {
	    	payment.setPartyIdTo(null);
	    }else {
	    	payment.setPartyIdTo(request.getPartyIdTo());
	    }	    
	    payment.setRoleTypeIdTo("PATIENT");
	    payment.setComments(request.getDescription());
	    payment.setAmount(request.getAmount());
	    payment.setPaymentMethodTypeId(request.getPaymentMethodTypeId());
	    payment.setPaymentTypeId("RECEIPT");
	    payment.setEligibility(request.getEligibility());
	    payment.setStripeEmailNotify(request.getStripeEmailSend());
	    payment.setStripeAmount(request.getStripeAmount());
	    payment.setClaimStatus(request.getClaimStatus());
	    payment.setInsuredAmount(request.getInsuredAmount());
	    payment.setInsurance(request.getInsurance());
	    payment.setStripePlatformFee(request.getStripeCommission());
	    
	    if(paymentId.isEmpty()) {
	    	isNew = true;
	    	paymentId = commonService.getNextSequenceValue("PAYMENT_ID");
	    	if(paymentApplicationId.isEmpty()) {
	    		paymentApplicationId = commonService.getNextSequenceValue("PAYMENT_APPLICATION_ID");
	    	}
	    	payment.setPaymentId(paymentId);
	    	payment.setEffectiveDate(currentDateTime);
	    	payment.setPaymentPaid("unpaid");
	    	
	    	paymentApplication.setPaymentId(paymentId);
	    	paymentApplication.setPaymentApplicationId(paymentApplicationId);
	    	paymentApplication.setInvoiceId(invoiceId);
	    	
	    	payment = paymentRepository.save(payment);
	    	paymentApplication = paymentApplicationRepository.save(paymentApplication);
	    		    	
	    }else {
	    	isNew = false;
	    	pastPayment = paymentRepository.getPaymentDetailsByPaymentId(paymentId);
	    	payment.setPaymentId(paymentId);
	    	payment = paymentRepository.save(payment);
	    }
	    
	    if(inpatientService.checkInvoiceHasRoomRent(invoiceId)) {
	    	inpatientService.changeInpatientStatus(null, invoiceId, "update");
		}
	    
	    paymentRes = PaymentResponseDTO.builder()
	    		.amount(payment.getAmount())
	    		.paymentId(paymentId)
	    		.description(payment.getComments())
	    		.invoiceId(invoiceId)
	    		.paymentMethodTypeId(payment.getPaymentMethodTypeId())
	    		.fromDate(currentDateTime)
	    		.partyIdTo(payment.getPartyIdTo())
	    		.partyIdFrom(payment.getPartyIdFrom())	    		
	    		.paymentMethodTypeId(payment.getPaymentMethodTypeId())
	    		.paymentApplicationId(paymentApplication.getPaymentApplicationId())
	    		.build();
	    
	    paymentList.add(paymentRes);
	    
		if(isNew) {						
			String description ="INVOICEID: "+invoiceId+ "<br> Payment Created : "+request.getDescription()+" <br> Created the Amount: "+payment.getAmount();
			auditService.commonAuditLog(BILLING_MODULE,"Payment", "Create",CurrentUserUtils.getParentId(),null, description);
		} else {
		    StringBuilder description = new StringBuilder();
		    description.append("INVOICEID: ").append(invoiceId).append("<br> Payment Updated");

		    if (!pastPayment.isEmpty()) {
		        boolean hasChanges = false;

		        String oldDescription = Objects.toString(pastPayment.get("comments"), "").trim();
		        String newDescription = Objects.toString(payment.getComments(), "").trim();

		        if (!oldDescription.equals(newDescription)) {
		            description.append("<br><br>Changed Description from ' ").append(oldDescription)
		                       .append(" '  to  ' ").append(newDescription).append(" '");
		            hasChanges = true;
		        }

		        String oldAmount = Objects.toString(pastPayment.get("amount"), "").trim();
		        String newAmount = Objects.toString(payment.getAmount(), "").trim();

		        if (!oldAmount.equals(newAmount)) {
		            description.append("<br>Changed Price from ' ").append(oldAmount)
		                       .append(" '  to  ' ").append(newAmount).append(" '");
		            hasChanges = true;
		        }

		        if (hasChanges) {
		            auditService.commonAuditLog(BILLING_MODULE, "Payment", "Update", CurrentUserUtils.getParentId(), null, description.toString());
		        }
		    }
		}
	
	    return paymentList;
	}
	
	@Transactional
	public final PaymentResponseDTO generateInvoiceId(PaymentRequestDTO request) {
		
		Invoice invoice = new Invoice();
		InvoiceRole invoiceRole = new InvoiceRole();
		HealthCareVisitBilling healthCareVisitBilling = new HealthCareVisitBilling();
		HealthCareClaimBilling healthCareClaimBilling = new HealthCareClaimBilling();
		if(request.getInvoiceId().isEmpty()) {
			String invoiceId = commonService.getNextSequenceValue("INVOICE_ID");
			LocalDateTime currentDate = LocalDateTime.now();		
			invoice.setInvoiceId(invoiceId);
			invoice.setPartyIdFrom(request.getPartyIdFrom());
			invoice.setPartyId(request.getPartyIdTo());
			invoice.setRoleTypeId(request.getRoleTypeId());
			invoice.setInvoiceDate(currentDate);
			invoice.setInvoiceTypeId("SALES_INVOICE");
			
			invoice = invoiceRepository.save(invoice);
			
			invoiceRole.setPartyId(request.getPartyIdFrom());
			invoiceRole.setInvoiceId(invoiceId);
			invoiceRole.setDatetimePerformed(currentDate);
			invoiceRole.setRoleTypeId("HOSPITAL");
			
			invoiceRole = invoiceRoleRepository.save(invoiceRole);
			
			if(!request.getVisitId().isEmpty()) {
				
				String healthCareVisitBillingId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_BILLING");
				healthCareVisitBilling.setHealthCareVisitId(request.getVisitId());
				healthCareVisitBilling.setInvoiceId(invoiceId);
				healthCareVisitBilling.setHealthCareBillingId(healthCareVisitBillingId);
				
				healthCareVisitBilling = healthCareVisitBillingRepository.save(healthCareVisitBilling);								
			}	
			
			if(!request.getClaimId().isEmpty()) {
				
				String healthCareClaimBillingId = commonService.getNextSequenceValue("HEALTH_CARE_CLAIM_BILLING");
				healthCareClaimBilling.setClaimId(request.getClaimId());
				healthCareClaimBilling.setInvoiceId(invoiceId);
				healthCareClaimBilling.setHealthCareClaimId(healthCareClaimBillingId);
				
				healthCareClaimBilling = healthCareClaimBillingRepository.save(healthCareClaimBilling);								
			}
					
		}
		
		if(invoice.getInvoiceId() == null) return null;
				
		return PaymentResponseDTO.builder()
			    .invoiceId(invoice.getInvoiceId())
			    .partyIdFrom(invoice.getPartyIdFrom())
			    .partyIdTo(invoice.getPartyId())
			    .build();
	}
	
	public Map<String, Object> getPayment(String invoiceId, String partyId){
		
		Map<String, Object> response = new HashMap<>();
		
		
		if(invoiceId.isEmpty()) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
		}
		
		List<Map<String, Object>> payment = invoiceRepository.getPaymentsByInvoiceId(invoiceId);
		
		response.put("rows", payment);		
		
		return response;
	}
	
	@Transactional
	public ResponseEntity<Object> deletePayment(String invoiceId, String paymentId, String paymentApplicationId) {
	   
	    paymentApplicationRepository.findById(paymentApplicationId)
	        .orElseThrow(() -> new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST));
	   
	    Payment payment = paymentRepository.findById(paymentId)
	        .orElseThrow(() -> new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST));

	    String paymentDescription = payment.getComments();
	    
	    if(inpatientService.checkInvoiceHasRoomRent(invoiceId)) {
	    	inpatientService.changeInpatientStatus(null, invoiceId, "revert");
		}
	    
	    paymentApplicationRepository.deletePayment(paymentId, invoiceId, paymentApplicationId);
	    paymentRepository.deletePayment(paymentId);
	   
	    String descriptionInvoice = "INVOICE-ID: " + invoiceId + "<br>Payment Deleted: " + paymentDescription;
	    auditService.commonAuditLog(
	        BILLING_MODULE,
	        "Payment",
	        "Delete",
	        CurrentUserUtils.getParentId(),
	        null,
	        descriptionInvoice
	    );

	    return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	}

	
	public double getPaymentTotal(String invoiceId) {
		
		if(invoiceId.isEmpty()) {
			throw new GlobalException(ResponseMessage.MISSING_PARAM);
		}
		
		Map<String, Object> payment = paymentRepository.getPaymentTotal(invoiceId);		
		BigDecimal paymentTotal = BigDecimal.ZERO;		
		if(payment != null && payment.get("TOTAL") != null) {
			paymentTotal = (BigDecimal) payment.get("TOTAL");
		}
		
		return paymentTotal.doubleValue();
	}
	
}
