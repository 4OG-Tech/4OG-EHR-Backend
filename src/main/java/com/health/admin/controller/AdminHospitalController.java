package com.health.admin.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.health.admin.constants.AdminConstants;
import com.health.admin.dto.HospitalListDTO;
import com.health.admin.service.HospitalListService;
import com.health.admin.util.AdminUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(AdminConstants.ADMIN_BASE_PATH + AdminConstants.HOSPITAL_PATH)
@RequiredArgsConstructor
public class AdminHospitalController {

    private final HospitalListService hospitalListService;

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getHospitalList(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "thruDate", required = false, defaultValue = "") String thruDate,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "doctorPartyId", required = false, defaultValue = "") String hospitalPartyId,
            @RequestParam(value = "accountStatus", required = false, defaultValue = "") String accountStatus,
            @RequestParam(value = "subscriptionStatus", required = false, defaultValue = "") String subscriptionStatus,
            @RequestParam(value = "planStatus", required = false, defaultValue = "") String planStatus,
            @PageableDefault(page = 0, size = 100) Pageable pageable) {

        Page<HospitalListDTO> hospitalsPage = hospitalListService.getHospitalList(
                search, fromDate, thruDate, country, hospitalPartyId,
                accountStatus, subscriptionStatus, planStatus, pageable);
        
        return AdminUtils.buildPaginatedResponse("hospitals", hospitalsPage);
    }
    
    @GetMapping("/details")
    public ResponseEntity<Map<String, Object>> getHospitalDetails(
            @RequestParam(value = "partyId", required = true) String partyId) {
        
        return ResponseEntity.ok(hospitalListService.getHospitalDetails(partyId));
    }
    
    @PostMapping("/update-status")
    public ResponseEntity<Object> updateHospitalStatus(
            @RequestParam(value = "partyId") String partyId,
            @RequestParam(value = "statusId") String statusId,
            @RequestParam(value = "reason", required = false, defaultValue = "") String reason) {

        return hospitalListService.updateHospitalAccountStatus(partyId, statusId, reason);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Object> resetHospitalPassword(
            @RequestParam(value = "partyId") String partyId) {

        return hospitalListService.sendPasswordResetEmail(partyId);
    }

    @PostMapping("/send-activation-link")
    public ResponseEntity<Object> sendActivationLink(
            @RequestParam(value = "partyId") String partyId) {

        return hospitalListService.sendActivationLinkEmail(partyId);
    }

    @GetMapping("/download")
    public void downloadHospitalList(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "thruDate", required = false, defaultValue = "") String thruDate,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "doctorPartyId", required = false, defaultValue = "") String hospitalPartyId,
            @RequestParam(value = "accountStatus", required = false, defaultValue = "") String accountStatus,
            @RequestParam(value = "subscriptionStatus", required = false, defaultValue = "") String subscriptionStatus,
            @RequestParam(value = "planStatus", required = false, defaultValue = "") String planStatus,
            HttpServletResponse response) throws IOException {

        // Get data for download
        List<Map<String, Object>> downloadData = hospitalListService.getHospitalListForDownload(
                search, fromDate, thruDate, country, hospitalPartyId,
                accountStatus, subscriptionStatus, planStatus);
        
        // Generate CSV
        String csvContent = hospitalListService.generateHospitalListCSV(downloadData);
        
        // Set response headers
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"hospital_list_" + 
                           LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv\"");
        
        // Write to response
        try (PrintWriter writer = response.getWriter()) {
            writer.write(csvContent);
            writer.flush();
        }
    }
}