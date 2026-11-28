package com.health.laborder.controller;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.health.laborder.dto.LabFileResponseDTO;
import com.health.laborder.dto.LabOrderListForAdminAndLabTechnicianDTO;
import com.health.laborder.service.LabOrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/lab-order")
@RequiredArgsConstructor
public class LabOrderController {
	
    private final LabOrderService labOrderService;	
    @GetMapping
    public Page<LabOrderListForAdminAndLabTechnicianDTO> getLabOrdersForTechnician(
    	    @RequestParam(name = "search", required = false) String search,
    	    @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "dateFilter", required = false) String dateFilter,
            @RequestParam(name = "fromDateStr", required = false) String fromDateStr,
            @RequestParam(name = "thruDateStr", required = false) String thruDateStr,
            Pageable pageable
    ) {
        return labOrderService.getLabOrderList(
        		search,status,dateFilter,fromDateStr,thruDateStr, pageable
        );
    }
    
    @PostMapping("accept/{labID}")
    public ResponseEntity<Object> acceptLabOrder(@PathVariable("labID") String labID) {   
        return labOrderService.updateLabOrderStatus(labID, "Accepted", false);
    }
    
    @PostMapping("/send/{labID}")
    public ResponseEntity<Object> sendLabOrder(@PathVariable("labID") String labID) {
        return labOrderService.updateLabOrderStatus(labID, "Sent", true);
    }
    
    // file Upload 
    
    @GetMapping("/lab-file")
    public ResponseEntity<Page<LabFileResponseDTO>> getLabFiles(
            @RequestParam(name = "labId") String labId,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "page" , defaultValue = "0") int page,
            @RequestParam(name = "size" , defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fromDate").descending());
        List<LabFileResponseDTO> list = labOrderService.getLabFilesByLabId(labId, search, pageable);
        return ResponseEntity.ok(new PageImpl<>(list, pageable, list.size()));
    }

    @PostMapping("/lab-file")
    public ResponseEntity<Object> saveLabFile(
            @RequestParam(name = "healthCareLabId" , required = false) String healthCareLabId,
            @RequestParam (name = "fileType") String fileType,
            @RequestParam(name = "description" , required = false) String description,
            @RequestParam(name = "file") MultipartFile file
    ) {
        return labOrderService.saveLabFile(healthCareLabId, fileType, description, file);
    }

    @DeleteMapping("/lab-file")
    public ResponseEntity<Object> deleteLabFiles(@RequestBody Map<String, List<String>> requestMap) {
        List<String> resourceIds = requestMap.get("resourceIds");
        return labOrderService.deleteLabFiles(resourceIds);
    }
    
   

}
