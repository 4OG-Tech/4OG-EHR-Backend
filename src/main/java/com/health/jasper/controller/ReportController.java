package com.health.jasper.controller;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.health.jasper.dto.ResportDTO;
import com.health.jasper.services.ReportService;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

	    private final ReportService reportService;

	    @GetMapping("/user")
	    public ResponseEntity<byte[]> generateUserReport() throws Exception {
	        Map<String, Object> params = new HashMap<>();
	        //params.put("userId", userId);

	        byte[] pdf = reportService.generateReport("/report/test.jrxml", params);

	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_PDF);
	        headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=user_report.pdf");
	        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
	    }
	    
	    @GetMapping("/generate")
	    public ResponseEntity<byte[]> generateReport(
	            @RequestParam(name = "reportName") String reportName,
	            @RequestParam(name = "exportType") String exportType,
	            @RequestParam(name = "dateFilter", required = false) String dateFilter,
	            @RequestParam(name = "fromDate", required = false) String fromDateStr,
	            @RequestParam(name = "toDate", required = false) String toDateStr,
	            @RequestParam(name = "userPartyId", required = false) String userPartyId,
	            @RequestParam(name = "hospitalPartyId", required = false) String hospitalPartyId,
	            @RequestParam(name = "visitId", required = false) String visitId,
	            @RequestParam(name = "patientPartyId", required = false) String patientPartyId,
	            @RequestParam(name = "invoiceId", required = false) String invoiceId,
	            @RequestParam(name = "admissionId", required = false) String admissionId,
	            @RequestParam(name = "timeZone", required = false) String timeZone,
	            @RequestParam(name = "showLogoPrint", required = false) String showLogo
	    ) throws IOException {

	        ResportDTO dto = new ResportDTO();
	        String fromDate = null;
            String toDate = null;
	        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

	        if(!Utils.isEmpty(dateFilter)) {
			    Map<String, Date> range = Utils.getDateRange(dateFilter, fromDateStr, toDateStr);
	
			    if(!Utils.isEmpty(range.get("startDate"))){
	                fromDate = sdf.format(range.get("startDate"));
	            }            
	            if(!Utils.isEmpty(range.get("endDate"))) {
	            	toDate = ("YESTERDAY".equalsIgnoreCase(dateFilter) || "TODAY".equalsIgnoreCase(dateFilter))  ? fromDate : sdf.format(range.get("endDate"));
	            }
	            
	        } else {
	        	Date parsedFromDate = Utils.parseDate(fromDateStr);
	        	fromDate = (!Utils.isEmpty(fromDateStr) && parsedFromDate != null) ? sdf.format(parsedFromDate) : null;
	        	Date parsedToDate = Utils.parseDate(toDateStr);
	        	toDate = (!Utils.isEmpty(toDateStr) && parsedToDate != null)  ? sdf.format(parsedToDate) : null;	        	
	        }              
	        
	        dto.setReportName(reportName);
	        dto.setExportType(exportType);
	        dto.setFromDate(fromDate);
	        dto.setToDate(toDate);
	        dto.setUserPartyId(userPartyId);
	        dto.setVisitId(visitId);
	        dto.setPatientPartyId(patientPartyId);
	        dto.setInvoiceId(invoiceId);
	        dto.setAdmissionId(admissionId);
	        dto.setHospitalPartyId(hospitalPartyId);
	        dto.setTimeZone(timeZone);
	        dto.setShowLogo(showLogo);

	        return reportService.processRequest(dto);
	    }


}

