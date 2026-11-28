package com.health.billing.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.health.billing.dto.DiscountRequestDTO;
import com.health.billing.dto.HealthCareVisitBillingAssignDTO;
import com.health.billing.dto.InvoiceNotesDTO;
import com.health.billing.dto.InvoiceRequestDTO;
import com.health.billing.dto.PaymentRequestDTO;
import com.health.billing.dto.PaymentResponseDTO;
import com.health.billing.dto.ProductDiscountDTO;
import com.health.billing.dto.ProductDiscountRequestDTO;
import com.health.billing.dto.TaxRequestDTO;
import com.health.billing.service.*;
import com.health.external.dto.ResponseDTO;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/billing")

public class BillingController {

	private final BillingService billingService;
	private final InvoiceService invoiceService;
    private final BillingDiscountService billingDiscountService;
    private final PaymentService paymentService;
    
   
    // Billing List
    
	@GetMapping("/list")
	public ResponseEntity<Map<String, Object>> getBillList(   
			@RequestParam(name = "patientPartyId", required = false) String patientPartyId,
	        @RequestParam(name = "selectedPartyId", required = false) String selectedPartyId, 
	        @RequestParam(name = "patientType", required = false) String patientType, 
	        @RequestParam(name = "admissionId", required = false) String admissionId, 
	        @RequestParam(name = "dateFilter", required = false) String dateFilter,
	        @RequestParam(name = "startDate", required = false) String startDate,
	        @RequestParam(name = "endDate", required = false) String endDate,
	        @RequestParam(name = "parentPartyId", required = false) String parentPartyId,
	        @RequestParam(name = "groupStatus", required = false) String groupStatus,
	        @RequestParam(name = "paymentStatus", required = false) String paymentStatus,
	        @RequestParam(name = "paymentType", required = false) String paymentType,	
	        @RequestParam(name = "singleTime", required = false) String singleTime,
	        @RequestParam(name = "startTime", required = false) String startTime,
	        @RequestParam(name = "endTime", required = false) String endTime,
	        @PageableDefault(page = 0, size = 10) Pageable pageable) {
				
		return  billingService.getListBill(
				selectedPartyId, 
				patientPartyId,
				patientType,
				admissionId,
				dateFilter,
				startDate, 
				endDate, 
				groupStatus, 
				paymentStatus, 
				paymentType, 
				singleTime,
				startTime,
				endTime,
				pageable);
	}
	
	 // Invoice Item/Service
	
	@PostMapping("/invoice")
	public ResponseEntity<Map<String, Object>> createInvoice(@RequestBody InvoiceRequestDTO request) {		
		Map<String, Object> invoice = invoiceService.createUpdateInvoice(request);
		return ResponseEntity.ok(invoice);
	}	

	@PutMapping("/invoice")
	public ResponseEntity<Map<String, Object>> updateInvoice(@RequestBody InvoiceRequestDTO request) {
		Map<String, Object> invoice = invoiceService.createUpdateInvoice(request);
		return ResponseEntity.ok(invoice);
	}
	
	@GetMapping("/invoice")
	public ResponseEntity<Map<String, Object>> getInvoice(@RequestParam(name = "invoiceId") String invoiceId) {	    
		Map<String, Object> invoice = invoiceService.getInvoice(invoiceId);
	    return ResponseEntity.ok(invoice);
	}
	
	@GetMapping("/generateBill")
	public ResponseEntity<Map<String, Object>> generateBillfromEHR(
			@RequestParam(name = "visitId") String visitId,
			@RequestParam(name = "search", required = false) String search
			) {		
		Map<String, Object> invoice = invoiceService.getGenerateBill(visitId, search);
		return ResponseEntity.ok(invoice);
	}
	
	@GetMapping("/invoiceEncrypted")
	public ResponseEntity<Map<String, Object>> getInvoiceEncrypted(@RequestParam(name = "invoiceId") String invoiceId) {	    
		Map<String, Object> invoiceEncrypted = invoiceService.getInvoiceEncrypted(invoiceId);
	    return ResponseEntity.ok(invoiceEncrypted);
	}
	
	@DeleteMapping("/invoiceItem")
	public Map<String, Object> deleteInvoiceItem(
	        @RequestParam(name = "invoiceId") String invoiceId,
	        @RequestParam(name = "invoiceSeqItemId") String invoiceSeqItemId,
	        @RequestParam(name = "partyIdFrom") String partyIdFrom,
	        @RequestParam(name = "partyIdTo") String partyIdTo) {
		
		Map<String, Object> deleteInvoiceItem = invoiceService.deleteInvoiceItem(invoiceId, invoiceSeqItemId, partyIdFrom, partyIdTo);

	    return deleteInvoiceItem;	    
	}

	
	@DeleteMapping("/invoice")
	public  ResponseDTO<Object> deleteInvoice(@RequestParam(name  = "invoiceId") String invoiceId) {		
		return invoiceService.deleteInvoice(invoiceId);
	}
	
	@DeleteMapping("/invoices")
	public ResponseDTO<Object> deleteAllInvoice(@RequestParam(name = "invoiceIds") List<String> invoiceIds) {
	    return invoiceService.deleteInvoices(invoiceIds);
	}
	
	
	@PutMapping("/invoiceUpdate")
	public ResponseDTO<Object> updateUserInvoice(  
			@RequestParam(name = "invoiceId") String invoiceId,
	        @RequestParam(name = "patientPartyId") String patientPartyId,
	        @RequestParam(name = "partyIdFrom") String partyIdFrom,
	        @RequestParam(name = "partyIdTo") String partyIdTo) {
		 
		return invoiceService.updateUserInvoice(invoiceId, patientPartyId, partyIdFrom, partyIdTo);
	}
	
	
	// Payment 
	
	@PostMapping("/payment")
	public ResponseEntity<List<PaymentResponseDTO>> createPayment(@RequestBody PaymentRequestDTO request) {
		List<PaymentResponseDTO> payment = paymentService.createUpdatePayment(request);
		return ResponseEntity.ok(payment);
	}
	
	@PutMapping("/payment")
	public ResponseEntity<List<PaymentResponseDTO>> updatePayment(@RequestBody PaymentRequestDTO request) {
		List<PaymentResponseDTO> payment = paymentService.createUpdatePayment(request);
		return ResponseEntity.ok(payment);
	}
	
	@DeleteMapping("/payment")
	public ResponseEntity<Object> deletePayment(
	        @RequestParam(name = "invoiceId") String invoiceId,
	        @RequestParam(name = "paymentId") String paymentId,
	        @RequestParam(name = "paymentApplicationId") String paymentApplicationId) {

	    return paymentService.deletePayment(
	            invoiceId, paymentId, paymentApplicationId);	    
	}
	
	@GetMapping("/payment")
	public ResponseEntity<Map<String, Object>> getPayment(
		@RequestParam(name = "invoiceId") String invoiceId,
		@RequestParam(name = "partyId") String partyId) {	    
		Map<String, Object> payment = invoiceService.getPayment(invoiceId, partyId);
	    return ResponseEntity.ok(payment);
	}
	
	// Discounts
	@GetMapping("/discounts")
	public List<ProductDiscountRequestDTO> getProductsWithDiscounts(
	            @RequestParam(name = "description", required = false) String description
	    ) {
	        return billingDiscountService.getProductDiscounts(description);
	} 
	
	@GetMapping("/discount")
	public ResponseEntity<Map<String, Object>> getDiscount(@RequestParam(name = "invoiceId") String invoiceId){		
		Map<String, Object> discount = invoiceService.getDiscount(invoiceId);		
		return ResponseEntity.ok(discount);
	}

    @PostMapping("/discounts")
    public ResponseEntity<Map<String, String>> create(@RequestBody ProductDiscountDTO dto) {
    	billingDiscountService.saveProduct(dto);
    	
    	Map<String, String> response = new HashMap<>();
	    response.put("status", "200");
	    response.put("message", "Discounts saved successfully");

	    return ResponseEntity.ok(response);
    }

    @PutMapping("/discounts/{productId}")
    public ResponseEntity<Map<String, String>> update(@PathVariable("productId") String productId, @RequestBody ProductDiscountDTO dto) {
        billingDiscountService.updateProduct(productId, dto);
        
        Map<String, String> response = new HashMap<>();
	    response.put("status", "200");
	    response.put("message", "Discounts updated successfully");

	    return ResponseEntity.ok(response);
	    
    }

    @DeleteMapping("/discounts/{productId}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable("productId") String productId) {
    	billingDiscountService.deleteProduct(productId);
    	
    	Map<String, String> response = new HashMap<>();
 	    response.put("status", "200");
 	    response.put("message", "Discounts deleted successfully");

 	    return ResponseEntity.ok(response);
 	    
    }
        
    @PostMapping("/discountApply")
    public ResponseEntity<Map<String, Object>> applyDiscount(@RequestBody DiscountRequestDTO request) {    	    	
    	Map<String, Object> response = billingDiscountService.applyDiscount(request);
    	return ResponseEntity.ok(response);
    }
    
    
    // Tax 
    
    @PostMapping("/taxApply")
    public ResponseEntity<Map<String, Object>> applytax(@RequestBody TaxRequestDTO request) {    	    	
    	Map<String, Object> response = billingService.applyTax(request);
    	return ResponseEntity.ok(response);
    }
    
    @GetMapping("/tax")
	public ResponseEntity<Map<String, Object>> getTax(@RequestParam(name = "invoiceId") String invoiceId){		
		Map<String, Object> tax = invoiceService.getTax(invoiceId);		
		return ResponseEntity.ok(tax);
	}
    
	//Favourite Item / Services

    @GetMapping("/favourite/item-service")
    public List<HealthCareVisitBillingAssignDTO> getVisitBillingAssignments(@RequestParam(name ="search",required = false) String search) {
        return billingService.getFavouriteItemService(search);
    }
	
	@PostMapping("/favourite/item-service")
    public ResponseEntity<Object> saveOrUpdate(@RequestBody HealthCareVisitBillingAssignDTO dto) {
        return billingService.saveFavouriteItemService(dto);
    }

    @DeleteMapping("/favourite/item-service")
    public ResponseEntity<Object> deleteAssignments(@RequestBody Map<String, List<String>> request) {
        List<String> assignIds = request.get("visitBillingAssignIds");
        return billingService.deleteFavouriteItemService(assignIds);
    }
    
    // Invoice Notes
    
    @PutMapping("/invoiceNotes")
    public ResponseEntity<Map<String, Object>> updateInvoiceNotes(@RequestBody InvoiceNotesDTO request){    	
    	Map<String, Object> invoiceNotes = invoiceService.updateInvoiceNotes(request);    	    	
    	return ResponseEntity.ok(invoiceNotes);
    }
    
    @GetMapping("/invoiceNotes")
    public ResponseEntity<Map<String, Object>> getInvoiceNotes(@RequestParam(name = "invoiceId") String invoiceId){    	
    	Map<String, Object> invoiceNotes = invoiceService.getInvoiceNotes(invoiceId);    	    	
    	return ResponseEntity.ok(invoiceNotes);
    }
    
    
    // Finalize bill
    
    @PutMapping("/finalize")
    public ResponseDTO<Object> finalize(@RequestParam(name = "invoiceId") String invoiceId){    	      	    	
    	return invoiceService.finalizeBill(invoiceId);
    }
    
    @GetMapping("/item-service/search")
    public ResponseEntity<List<Map<String, Object>>> getCodes(    		
    		  @RequestParam(name = "search", required = true) String search) {
	    return ResponseEntity.ok(invoiceService.getSearchItemService(search));
    }
    
    @GetMapping("/billAmount")
	public Map<String, Object> getBillAmount(   
			@RequestParam(name = "patientPartyId", required = false) String patientPartyId,
	        @RequestParam(name = "selectedPartyId", required = false) String selectedPartyId,    
	        @RequestParam(name = "patientType", required = false) String patientType, 
	        @RequestParam(name = "admissionId", required = false) String admissionId,      
	        @RequestParam(name = "dateFilter", required = false) String dateFilter,
	        @RequestParam(name = "startDate", required = false) String startDate,
	        @RequestParam(name = "endDate", required = false) String endDate,
	        @RequestParam(name = "parentPartyId", required = false) String parentPartyId,
	        @RequestParam(name = "groupStatus", required = false) String groupStatus,
	        @RequestParam(name = "paymentStatus", required = false) String paymentStatus,
	        @RequestParam(name = "paymentType", required = false) String paymentType,
	        @RequestParam(name = "singleTime", required = false) String singleTime,
	        @RequestParam(name = "startTime", required = false) String startTime,
	        @RequestParam(name = "endTime", required = false) String endTime) {
				
		return  billingService.getBillAmount(
				selectedPartyId, 
				patientPartyId, 
				patientType,
				admissionId,
				dateFilter,
				startDate, 
				endDate, 
				groupStatus, 
				paymentStatus, 
				paymentType,
				singleTime,
				startTime,
				endTime
				);
	}
    
    //list of invoice id
    @GetMapping("/patient-invoice-ids")
    public ResponseEntity<List<String>> getInvoiceIds(@RequestParam(name = "patientPartyId", required = false) String patientPartyId,
    		  					                        @RequestParam(name = "dateFilter", required = false) String dateFilter,
  	                                                    @RequestParam(name = "fromDate", required = false) String fromDate,
  	                                                    @RequestParam(name = "toDate", required = false) String toDate) {
    return invoiceService.getInvoiceIds(patientPartyId,dateFilter,fromDate,toDate);
    }
    
    
    @GetMapping("/download/csv")
    public void downloadBillingCsv(HttpServletResponse response, @RequestParam("selectedPatientId") String selectedPatientId, @RequestParam("selectedDoctorId") String selectedDoctorId,
            @RequestParam("groupStatus") String groupStatus, @RequestParam("dateFilter") String dateFilter, @RequestParam("paymentType") String paymentType,
            @RequestParam("paymentStatus") String paymentStatus, @RequestParam("startDate") String startDate, @RequestParam("endDate") String endDate, @RequestParam("emailCSVzip") String emailCSVzip,
            @RequestParam(name = "singleTime", required = false) String singleTime,
	        @RequestParam(name = "startTime", required = false) String startTime,
	        @RequestParam(name = "endTime", required = false) String endTime) throws IOException {
//    	List<String> genderList = Utils.convertStringToArray(gender);
//    	List<String> labelList = Utils.convertStringToArray(labels);
    	billingService.downloadBillingCsv(response, selectedPatientId, selectedDoctorId, groupStatus, dateFilter, paymentType, paymentStatus, startDate, endDate, emailCSVzip, singleTime, startTime, endTime);
    }

}
