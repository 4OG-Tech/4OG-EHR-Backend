package com.health.billing.service;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.billing.dto.HealthCareVisitBillingAssignDTO;
import com.health.billing.dto.TaxRequestDTO;
import com.health.billing.repository.HealthCareVisitBillingAssignRepository;
import com.health.billing.repository.InvoiceItemRepository;
import com.health.billing.repository.InvoiceRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.MailDetailsDTO;
import com.health.external.dto.ResponseDTO;
import com.health.external.service.GenerateTemplateService;
import com.health.model.entity.HealthCareVisitBillingAssign;
import com.health.model.entity.InvoiceItem;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BillingService {
	

    private final HealthCareVisitBillingAssignRepository healthCareVisitBillingAssignRepository;
    private final CommonService commonService; 	
   	private final InvoiceItemRepository invoiceItemRepository;
   	private final InvoiceService invoiceService;
   	private final PaymentService paymentService;
    private final HealthCareAuditService auditService;
    private final InvoiceRepository invoiceRepository;
    private final GenerateTemplateService generateTemplateService;
    
    private static final String ITEM_SERVICE = "Item Service";
    
    //Favourite Item&service 

    @Transactional
    public ResponseEntity<Object> saveFavouriteItemService(HealthCareVisitBillingAssignDTO dto) {
        String assignId = dto.getHealthCareVisitBillingAssignId();
        String doctorPartyId = CurrentUserUtils.getPartyId();
        boolean isNew = false;
        boolean isDuplicate = Utils.isEmpty(assignId)
                ? healthCareVisitBillingAssignRepository.existsByDescriptionAndDoctorParty_PartyId(dto.getDescription(), doctorPartyId)
                : healthCareVisitBillingAssignRepository.existsByDescriptionAndDoctorParty_PartyIdAndHealthCareVisitBillingAssignIdNot(dto.getDescription(), doctorPartyId, assignId);

        if (isDuplicate)
            throw new GlobalException(ResponseMessage.FAVOURITE_ITEM_ALREADY_EXISTS);

        if (Utils.isEmpty(assignId)) {
            assignId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_BILLING_ASSIGN_ID");
            isNew = true;
        } else if (healthCareVisitBillingAssignRepository.findById(assignId).isEmpty()) {
            throw new GlobalException(ResponseMessage.RECORD_NOT_FOUND_MESSAGE,"Data not found with ID: " + assignId);
        }
        HealthCareVisitBillingAssign entity = new HealthCareVisitBillingAssign();
        entity.setHealthCareVisitBillingAssignId(assignId);
        entity.setDescription(dto.getDescription());
        entity.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : BigDecimal.ONE);
        entity.setAmount(dto.getAmount() != null ? dto.getAmount() : BigDecimal.ZERO);
        entity.setDoctorPartyId(doctorPartyId);
        healthCareVisitBillingAssignRepository.save(entity);
        if (isNew) {
        	//Audit Log
        	String description = ITEM_SERVICE +" "+AppConstants.FAVOURITE + " created.";
        	auditService.commonAuditLog(ITEM_SERVICE,ITEM_SERVICE, "Create",CurrentUserUtils.getPartyId(),null, description);
	    	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
        } else {
        	//Audit Log
        	String description = ITEM_SERVICE +" "+AppConstants.FAVOURITE + " edited.";
        	auditService.commonAuditLog(ITEM_SERVICE,ITEM_SERVICE, "Update",CurrentUserUtils.getPartyId(),null, description);
	    	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
        }
    }

    public List<HealthCareVisitBillingAssignDTO> getFavouriteItemService(String search) {
        String role = CurrentUserUtils.getRole();
        String partyId = CurrentUserUtils.getPartyId();
        String parentPartyId = CurrentUserUtils.getGrandParentId();
        List<String> doctorPartyIds = AppConstants.OWNER_ROLES.contains(role) ? List.of(partyId) : List.of(parentPartyId, partyId);

        return healthCareVisitBillingAssignRepository.findVisitBillingAssigns(doctorPartyIds, search).stream().map(row -> {
            HealthCareVisitBillingAssignDTO dto = new HealthCareVisitBillingAssignDTO();
            dto.setHealthCareVisitBillingAssignId((String) row[0]);
            dto.setDescription((String) row[1]);
            dto.setQuantity((BigDecimal) row[2]);
            dto.setAmount((BigDecimal) row[3]);
            String rowDoctorPartyId = (String) row[4];
            if (!AppConstants.OWNER_ROLES.contains(role)) {
                dto.setDataFrom(rowDoctorPartyId.equals(parentPartyId) ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE);
            }
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public ResponseEntity<Object> deleteFavouriteItemService(List<String> assignIds) {
        if (Utils.isEmpty(assignIds))
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Assignment IDs are missing");
        
        List<HealthCareVisitBillingAssign> found = healthCareVisitBillingAssignRepository.findAllById(assignIds);
        if (found.isEmpty())
            throw new GlobalException(ResponseMessage.RECORD_NOT_FOUND_MESSAGE);

        Set<String> foundIds = found.stream().map(HealthCareVisitBillingAssign::getHealthCareVisitBillingAssignId).collect(Collectors.toSet());
        List<String> invalidIds = assignIds.stream().filter(id -> !foundIds.contains(id)).toList();
        healthCareVisitBillingAssignRepository.deleteAllById(foundIds);
        Map<String, Object> result = new HashMap<>();
        result.put("deletedVisitBillingAssignIds", foundIds);
        result.put("invalidVisitBillingAssignIds", invalidIds);
        
      //Audit Log
        String description = ITEM_SERVICE +" "+AppConstants.FAVOURITE +(foundIds.size() > 1 ? "s" : "")+" deleted.";
        auditService.commonAuditLog(ITEM_SERVICE,ITEM_SERVICE, "Delete",CurrentUserUtils.getPartyId(),null, description);
        return ResponseDTO.gsonResponse(ResponseDTO.success(result, ResponseMessage.DELETE_MESSAGE));
    }
    
    
    @Transactional
    public Map<String, Object> applyTax(TaxRequestDTO request){
    	Map<String, Object> response = new HashMap<>();
    	
    	String invoiceId = request.getInvoiceId();
    	
    	if(invoiceId.isEmpty()) {
    		throw new GlobalException(ResponseMessage.MISSING_PARAM);
    	}
    	
    	List<Map<String, Object>> invoiceAmount = invoiceItemRepository.getInvoiceAmount(invoiceId);
    	float amount = 0f;

    	for (Map<String, Object> invoiceAmt : invoiceAmount) {
    	    Object quantityObj = invoiceAmt.get("quantity");
    	    Object amountObj = invoiceAmt.get("amount");

    	    if (quantityObj != null && amountObj != null) {
    	        float quantity = ((Number) quantityObj).floatValue();
    	        float itemAmount = ((Number) amountObj).floatValue();

    	        amount += quantity * itemAmount;
    	    }
    	}

    	float finalAmount = amount / 100 * request.getAmount().floatValue();   
    	BigDecimal finalBDAmount = BigDecimal.valueOf(finalAmount);

		
		InvoiceItem  invoiceItem = new InvoiceItem();
		
		invoiceItem.setFixedAmount(request.getAmount());
		invoiceItem.setAmount(finalBDAmount);
		invoiceItem.setQuantity(request.getQuantity());
		invoiceItem.setDescription(request.getDescription());	
		invoiceItem.setProductListId(request.getProductListId());	
		invoiceItem.setInvoiceId(invoiceId);
		String invoiceSeqId = request.getInvoiceSeqId();
		if(invoiceSeqId.isEmpty()) {
			invoiceSeqId = commonService.getNextSequenceValue("INVOICE_ITEM_SEQ_ID");	
			invoiceItem.setInvoiceItemSeqId(invoiceSeqId);
			invoiceItem.setInvoiceItemCodeId(request.getCodeId());
			invoiceItem.setInvoiceItemCodePointId(request.getCodePointId());
			invoiceItem.setInvoiceItemCodeType(request.getCodeType());
		}else {
			invoiceItem.setInvoiceItemSeqId(invoiceSeqId);
		}
		
		invoiceItem = invoiceItemRepository.save(invoiceItem);
		
		
		response.put("rows", invoiceItem);
		response.put("invoiceAmount", invoiceService.getInvoiceTotal(invoiceId));
		response.put("paymentAmount", paymentService.getPaymentTotal(invoiceId));
		response.put("discountAmount", invoiceService.getDiscountTotal(invoiceId));
		response.put("stripeFeeAmount", invoiceService.getStripeFeeTotal(invoiceId));
		response.put("taxAmount", invoiceService.getTaxTotal(invoiceId));
    	
    	return response;
    }
    
    // Get Bill List
    
    public ResponseEntity<Map<String, Object>> getListBill(
            String selectedPartyId, 
            String patientPartyId, 
            String patientType,
            String admissionId,
            String dateFilter,
            String startDate, 
            String endDate,
            String groupStatus,
            String paymentStatus,
            String paymentType, 
            String singleTime,
			String startTime,
			String endTime,
            Pageable pageable) {
        
        if (selectedPartyId == null || selectedPartyId.trim().isEmpty()) {
            selectedPartyId = null;
        }
        
        if (patientPartyId == null || patientPartyId.trim().isEmpty()) {
            patientPartyId = null;
        }
        
        String parentPartyId = CurrentUserUtils.getParentId();
        
        if (singleTime != null && !singleTime.isEmpty()) {
    	    startTime = null;
    	    endTime = null;
    	} else if (startTime != null && endTime != null) {
    	    singleTime = null;
    	} else {
    	    singleTime = null;
    	    startTime = null;
    	    endTime = null;
    	}
        
        Page<Map<String, Object>> invoiceData;
        
        if ("date".equalsIgnoreCase(groupStatus) || "user".equalsIgnoreCase(groupStatus)) {            
            invoiceData = invoiceRepository.getGroupedBillList(
                parentPartyId,
                selectedPartyId,
                patientPartyId,
                groupStatus.toLowerCase(),
                dateFilter,
                startDate,
                endDate,
                pageable
            );
        }else{
        	 List<String> paymentTypes = null;
             String paymentTypeSelected = null;
             if (paymentType != null && !paymentType.trim().isEmpty()) {
             	paymentTypeSelected = "selected";
             	paymentTypes = Arrays.stream(paymentType.split(","))
                                      .map(String::trim)
                                      .filter(s -> !s.isEmpty())
                                      .toList(); 
             }

             invoiceData = invoiceRepository.getBillList(
             		parentPartyId, 
             		selectedPartyId, 
             		patientPartyId,
             		Utils.isEmpty(patientType) ? null : patientType,
             		Utils.isEmpty(admissionId) ? null : admissionId,
             		paymentStatus, 
             		paymentTypes, 
             		paymentTypeSelected,
             		dateFilter,
             		startDate,
             		endDate,
             		singleTime,
    				startTime,
    				endTime,
             		pageable
             		);
        }
               
       

        return Utils.buildPaginatedResponse("rows", invoiceData);        
    }
    
    public Map<String, Object> getBillAmount(
            String selectedPartyId, 
            String patientPartyId, 
            String patientType,
            String admissionId,      
            String dateFilter,
            String startDate, 
            String endDate,
            String groupStatus,
            String paymentStatus,
            String paymentType,
            String singleTime,
			String startTime,
			String endTime
            )
    {
        
        if (selectedPartyId == null || selectedPartyId.trim().isEmpty()) {
            selectedPartyId = null;
        }
        
        if (patientPartyId == null || patientPartyId.trim().isEmpty()) {
            patientPartyId = null;
        }
        
        String parentPartyId = CurrentUserUtils.getParentId();
        
        if (singleTime != null && !singleTime.isEmpty()) {
    	    startTime = null;
    	    endTime = null;
    	} else if (startTime != null && endTime != null) {
    	    singleTime = null;
    	} else {
    	    singleTime = null;
    	    startTime = null;
    	    endTime = null;
    	}
        
        Map<String, Object> invoiceData = new HashMap<>();
        List<Map<String, Object>> invoiceDataList = new ArrayList<>();
        
        if ("date".equalsIgnoreCase(groupStatus) || "user".equalsIgnoreCase(groupStatus)) {            
        	invoiceDataList = invoiceRepository.getGroupedBillAmount(
                parentPartyId,
                selectedPartyId,
                patientPartyId,
         		Utils.isEmpty(patientType) ? null : patientType,
         		Utils.isEmpty(admissionId) ? null : admissionId,
                groupStatus.toLowerCase(),
                dateFilter,
                startDate,
                endDate
            );
        	
        	boolean first = true;
        	double totalInvoiceAmount = 0.0;
        	double totalPaidAmount = 0.0;

        	for (Map<String, Object> map : invoiceDataList) {        	   
        	    Object invAmtObj = map.get("invoiceAmount");
        	    if (invAmtObj != null) {
        	        totalInvoiceAmount += Double.parseDouble(invAmtObj.toString());
        	    }
        	   
        	    Object paidAmtObj = map.get("paidAmount");
        	    if (paidAmtObj != null) {
        	        totalPaidAmount += Double.parseDouble(paidAmtObj.toString());
        	    }
        
        	    if (first) {
        	        for (Map.Entry<String, Object> entry : map.entrySet()) {
        	            String key = entry.getKey();
        	            if (!"invoiceAmount".equals(key) && !"paidAmount".equals(key)) {
        	                invoiceData.put(key, entry.getValue());
        	            }
        	        }
        	        first = false;
        	    }
        	}
       
        	invoiceData.put("invoiceAmount", totalInvoiceAmount);
        	invoiceData.put("paidAmount", totalPaidAmount);
        	
        }else{
        	 List<String> paymentTypes = null;
             String paymentTypeSelected = null;
             if (paymentType != null && !paymentType.trim().isEmpty()) {
             	paymentTypeSelected = "selected";
             	paymentTypes = Arrays.stream(paymentType.split(","))
                                      .map(String::trim)
                                      .filter(s -> !s.isEmpty())
                                      .toList(); 
             }

             invoiceData = invoiceRepository.getBillAmount(
             		parentPartyId, 
             		selectedPartyId, 
             		patientPartyId, 
             		Utils.isEmpty(patientType) ? null : patientType,
             	    Utils.isEmpty(admissionId) ? null : admissionId,
             		paymentStatus, 
             		paymentTypes, 
             		paymentTypeSelected,
             		dateFilter,
             		startDate,
             		endDate,
             		singleTime,
    				startTime,
    				endTime
             		);
        }
                     

        return invoiceData;        
    }
    
    public void downloadBillingCsv(HttpServletResponse response, String selectedPatientId,
            String selectedDoctorId, String groupStatus, String dateFilter, String paymentType, String paymentStatus,
            String startDate, String endDate, String emailCSVzip, String singleTime, String startTime, String endTime) throws IOException {
        
        // Handle null/empty parameters like in your paginated version
        if (selectedDoctorId == null || selectedDoctorId.trim().isEmpty()) {
            selectedDoctorId = null;
        }
        
        if (selectedPatientId == null || selectedPatientId.trim().isEmpty()) {
            selectedPatientId = null;
        }
        
        String parentPartyId = CurrentUserUtils.getParentId();
        
        if (singleTime != null && !singleTime.isEmpty()) {
    	    startTime = null;
    	    endTime = null;
    	} else if (startTime != null && endTime != null) {
    	    singleTime = null;
    	} else {
    	    singleTime = null;
    	    startTime = null;
    	    endTime = null;
    	}
        
        List<Map<String, Object>> invoiceData;
        
        if ("date".equalsIgnoreCase(groupStatus) || "user".equalsIgnoreCase(groupStatus)) {            
            invoiceData = invoiceRepository.getGroupedBillListWithoutPagination(
                parentPartyId,
                selectedDoctorId,
                selectedPatientId,
                groupStatus.toLowerCase(),
                dateFilter,
                startDate,
                endDate
            );
            System.out.println("Grouped Invoice Data: " + invoiceData);
        } else {
            List<String> paymentTypes = null;
            String paymentTypeSelected = null;
            if (paymentType != null && !paymentType.trim().isEmpty()) {
                paymentTypeSelected = "selected";
                paymentTypes = Arrays.stream(paymentType.split(","))
                                    .map(String::trim)
                                    .filter(s -> !s.isEmpty())
                                    .toList(); 
            }

            invoiceData = invoiceRepository.getBillListWithoutPagination(
                parentPartyId, 
                selectedDoctorId, 
                selectedPatientId,        
                paymentStatus, 
                paymentTypes, 
                paymentTypeSelected,
                dateFilter,
                startDate,
                endDate,
                singleTime,
				startTime,
				endTime
            );
            System.out.println("getBillListWithoutPagination" + invoiceData.size());
        }
        
        // Generate CSV from invoiceData
        if(invoiceData.size() <= 2000) {
        	generateCsvResponse(response, invoiceData, groupStatus);
        }else if(emailCSVzip.equals("true")) {
			//generate and email CSV zip file
//			invoiceService.generateAndEmailBillingCsvZip(invoiceData, groupStatus);
        	MailDetailsDTO mailDetailsDTO = new MailDetailsDTO();
        	mailDetailsDTO.setDoctorName(CurrentUserUtils.getFullName());
        	mailDetailsDTO.setToEmail(CurrentUserUtils.getUserLoginId());
        	generateTemplateService.exportBillingCSV(mailDetailsDTO,invoiceData, groupStatus);
        	
        }else {
			throw new GlobalException("Not-Captured");
		}
    }

    private void generateCsvResponse(HttpServletResponse response, List<Map<String, Object>> data, String groupStatus) throws IOException {
        response.setContentType("text/csv");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=bills.csv");
        
        PrintWriter writer = response.getWriter();
        
        // Write CSV headers based on groupStatus
        if ("date".equalsIgnoreCase(groupStatus) || "user".equalsIgnoreCase(groupStatus)) {
            writeGroupedCsvHeaders(writer, groupStatus);
        } else {
            writeDetailedCsvHeaders(writer);
        }
        
        // Write data rows
        for (Map<String, Object> row : data) {
            writeCsvRow(writer, row, groupStatus);
        }
    }

    private void writeGroupedCsvHeaders(PrintWriter writer, String groupStatus) {
        if ("date".equalsIgnoreCase(groupStatus)) {
            writer.println("Date,Total Invoice Amount,Total Paid Amount");
        } else if ("user".equalsIgnoreCase(groupStatus)) {
            writer.println("Doctor Name,Total Invoice Amount,Total Paid Amount,User Login ID");
        }
    }

    private void writeDetailedCsvHeaders(PrintWriter writer) {
        writer.println("Bill ID,Bill Date,Patient Name,Doctor Name,Bill Amount,Paid Amount,Finalized,Visit ID");
    }

    private void writeCsvRow(PrintWriter writer, Map<String, Object> row, String groupStatus) {
        List<String> values = new ArrayList<>();
        
            if ("date".equalsIgnoreCase(groupStatus)) {
                values.add(row.get("group_display_value") != null ? String.valueOf(row.get("group_display_value")) : "");
                values.add(row.get("invoiceAmount") != null ? String.valueOf(row.get("invoiceAmount")) : "");
                values.add(row.get("paidAmount") != null ? String.valueOf(row.get("paidAmount")) : "");
            } else if ("user".equalsIgnoreCase(groupStatus)) {
                values.add(row.get("group_display_value") != null ? String.valueOf(row.get("group_display_value")) : "");
                values.add(row.get("invoiceAmount") != null ? String.valueOf(row.get("invoiceAmount")) : "");
                values.add(row.get("paidAmount") != null ? String.valueOf(row.get("paidAmount")) : "");
                values.add(row.get("d_user_login_id") != null ? String.valueOf(row.get("d_user_login_id")) : "");
            } else {
                // Detailed row
                values.add(row.get("INVOICE_ID") != null ? String.valueOf(row.get("INVOICE_ID")) : "");
                values.add(row.get("INVOICE_DATE") != null ? String.valueOf(row.get("INVOICE_DATE")) : "");
                values.add(String.format("%s %s",
                        row.get("p_first_name") != null ? row.get("p_first_name") : "",
                        row.get("p_last_name") != null ? row.get("p_last_name") : ""));
                values.add(String.format("%s %s",
                        row.get("d_first_name") != null ? row.get("d_first_name") : "",
                        row.get("d_last_name") != null ? row.get("d_last_name") : ""));
                values.add(row.get("invoiceAmount") != null ? String.valueOf(row.get("invoiceAmount")) : "");
                values.add(row.get("paidAmount") != null ? String.valueOf(row.get("paidAmount")) : "");
                values.add("1".equals(String.valueOf(row.get("finalize_bill"))) ? "Yes" : "No");
                values.add(row.get("health_care_visit_id") != null ? String.valueOf(row.get("health_care_visit_id")) : "");
//                values.add(row.get("claim_id") != null ? String.valueOf(row.get("claim_id")) : "");
            }

            // Escape CSV values and write
            writer.println(values.stream()
                .map(this::escapeCsv)
                .collect(Collectors.joining(",")));
        }


    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
    	     

}
