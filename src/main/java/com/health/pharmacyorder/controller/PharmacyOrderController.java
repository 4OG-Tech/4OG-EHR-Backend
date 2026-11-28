package com.health.pharmacyorder.controller;

import java.util.Date;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.health.constants.ResponseMessage;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.PharmacyOrderRequestAdminDTO;
import com.health.pharmacyorder.dto.PharmacyDispatchRequestDTO;
import com.health.pharmacyorder.service.PharmacyOrderService;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/pharmacy-order")
@RequiredArgsConstructor
public class PharmacyOrderController {

    private final PharmacyOrderService pharmacyOrderService;
    
    @GetMapping("/details")
    public ResponseEntity<Map<String, Object>> getDrugsByStatus(
            @RequestParam(name = "orderId", required = true) String orderId,
            @RequestParam(name = "status") String status,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return Utils.buildPaginatedResponse("orders", pharmacyOrderService.getPendingDispatchedDrugs(orderId, status, pageable));
    }
    
    @PutMapping("/dispatch")
    public ResponseEntity<Object> updateDispatch(@RequestBody PharmacyDispatchRequestDTO dto) {
        pharmacyOrderService.updatePharmacyDispatch(dto);
        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.ORDER_DISPATCH_SUCCESS));
    }
  
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getDrugOrders(
		@RequestParam(name = "search", required = false) String search,
		@RequestParam(name = "status", required = false) String status,
		@RequestParam(name = "dateFilter", required = false) String dateFilter,
		@RequestParam(name = "fromDate", required = false) String fromDateStr,
		@RequestParam(name = "thruDate", required = false) String toDateStr,
		@PageableDefault(page = 0, size = 10) Pageable pageable) {
	  
    	Map<String, Date> range = Utils.buildDateRange(dateFilter, fromDateStr, toDateStr);
    	Date fromDate = range.get("startDate");
    	Date toDate = range.get("endDate");
     
    	Page<PharmacyOrderRequestAdminDTO> pharmacyOrderByAdmin = pharmacyOrderService.getDrugOrdersByAdmin(
     		search, status, Utils.isEmpty(dateFilter) ? null : dateFilter, fromDate, toDate, pageable);
      
    	return Utils.buildPaginatedResponse("rows", pharmacyOrderByAdmin);
    }
    
}
