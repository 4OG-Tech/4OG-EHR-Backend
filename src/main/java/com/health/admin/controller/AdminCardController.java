package com.health.admin.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.health.admin.constants.AdminConstants;
import com.health.admin.dto.AdminPrivilegeDTO;
import com.health.admin.dto.AdminPrivilegeRequestDTO;
import com.health.admin.dto.AppLoginLogDTO;
import com.health.admin.dto.AppLoginLogStatsDTO;
import com.health.admin.service.AdminActiveSessionService;
import com.health.admin.service.AdminBillingLogService;
import com.health.admin.service.AdminMedicalRecordService;
import com.health.admin.service.AdminPrivilegeService;
import com.health.admin.service.AdminServerStatusService;
import com.health.admin.service.AdminService;
import com.health.admin.service.AdminSmsUtilizationService;
import com.health.admin.service.AdminStorageService;
import com.health.admin.service.AppLoginLogService;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(AdminConstants.ADMIN_BASE_PATH)
@RequiredArgsConstructor
public class AdminCardController {

    private final AdminService adminService;
    private final AdminActiveSessionService adminActiveSessionService;
    private final AdminBillingLogService adminBillingLogService;
    private final AdminPrivilegeService adminPrivilegeService;
    private final AdminSmsUtilizationService adminSmsUtilizationService;
    private final AdminServerStatusService adminServerStatusService;
    private final AppLoginLogService appLoginLogService;
    private final AdminStorageService adminStorageService;
    private final AdminMedicalRecordService adminMedicalRecordService;

    // ======================== AUDIT ENDPOINTS ========================

    @GetMapping(AdminConstants.AUDIT_PATH)
    public ResponseEntity<Map<String, Object>> getAuditRecords(
            @RequestParam(value = "partyId", required = false, defaultValue = "") String partyId,
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "type", required = false, defaultValue = "") String type,
            @RequestParam(value = "action", required = false, defaultValue = "") String action,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate,
            @PageableDefault(page = 0, size = 50) Pageable pageable) {
        return AdminUtils.buildPaginatedResponse("auditRecords",
                adminService.getAuditRecords(partyId, search, type, action, fromDate, toDate, pageable));
    }

    @GetMapping(AdminConstants.AUDIT_PATH + "/download/csv")
    public void downloadAuditRecordsCsv(HttpServletResponse response,
            @RequestParam(value = "partyId", required = false, defaultValue = "") String partyId,
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "type", required = false, defaultValue = "") String type,
            @RequestParam(value = "action", required = false, defaultValue = "") String action,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate) throws IOException {
        adminService.downloadAuditRecordsCsv(response, partyId, search, type, action, fromDate, toDate);
    }

    // ======================== BILLING LOG ENDPOINTS ========================

    @GetMapping(AdminConstants.BILLING_LOGS_PATH)
    public ResponseEntity<Map<String, Object>> getBillingLogs(
            @RequestParam(value = "doctor", required = false, defaultValue = "") String userPartyId,
            @RequestParam(value = "patient", required = false, defaultValue = "") String patientPartyId,
            @RequestParam(value = "billId", required = false, defaultValue = "") String invoiceId,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate,
            @RequestParam(value = "payment", required = false, defaultValue = "") String paymentStatus,
            @PageableDefault(page = 0, size = 50) Pageable pageable) {
        return AdminUtils.buildPaginatedResponse("billingLogs",
                adminBillingLogService.getBillingLogs(userPartyId, patientPartyId, invoiceId,
                        fromDate, toDate, paymentStatus, pageable));
    }

    @GetMapping(AdminConstants.BILLING_LOGS_PATH + "/stats")
    public ResponseEntity<Map<String, Object>> getBillingStats(
            @RequestParam(value = "doctor", required = false, defaultValue = "") String userPartyId,
            @RequestParam(value = "patient", required = false, defaultValue = "") String patientPartyId,
            @RequestParam(value = "billId", required = false, defaultValue = "") String invoiceId,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate,
            @RequestParam(value = "payment", required = false, defaultValue = "") String paymentStatus) {
        return ResponseEntity.ok(adminBillingLogService.getBillingStats(
                userPartyId, patientPartyId, invoiceId, fromDate, toDate, paymentStatus));
    }

    @GetMapping(AdminConstants.BILLING_LOGS_PATH + "/export")
    public void exportBillingLogs(HttpServletResponse response,
            @RequestParam(value = "doctor", required = false, defaultValue = "") String userPartyId,
            @RequestParam(value = "patient", required = false, defaultValue = "") String patientPartyId,
            @RequestParam(value = "billId", required = false, defaultValue = "") String invoiceId,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate,
            @RequestParam(value = "payment", required = false, defaultValue = "") String paymentStatus) throws IOException {
        adminBillingLogService.downloadBillingLogsCsv(response, userPartyId, patientPartyId,
                invoiceId, fromDate, toDate, paymentStatus);
    }

    @GetMapping(AdminConstants.BILLING_LOGS_PATH + "/bill-id-search")
    public ResponseEntity<List<Map<String, String>>> searchBillIds(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "doctor", required = false, defaultValue = "") String userPartyId,
            @RequestParam(value = "patient", required = false, defaultValue = "") String patientPartyId) {
        return ResponseEntity.ok(adminBillingLogService.searchBillIds(search, userPartyId, patientPartyId));
    }

    // ======================== PRIVILEGES ENDPOINTS ========================

    @GetMapping(AdminConstants.PRIVILEGES_PATH)
    public ResponseEntity<Map<String, Object>> getPrivileges(
            @RequestParam(value = "authorizationStatus", required = false, defaultValue = "") String authorizationStatus,
            @PageableDefault(page = 0, size = 50) Pageable pageable) {
        return AdminUtils.buildPaginatedResponse("privileges",
                adminPrivilegeService.getPrivileges(authorizationStatus, pageable));
    }

    @GetMapping(AdminConstants.PRIVILEGES_PATH + "/export")
    public void exportPrivileges(HttpServletResponse response,
            @RequestParam(value = "authorizationStatus", required = false, defaultValue = "") String authorizationStatus) throws IOException {
        adminPrivilegeService.downloadPrivilegesCsv(response, authorizationStatus);
    }

    @PostMapping(AdminConstants.PRIVILEGES_PATH)
    public ResponseEntity<AdminPrivilegeDTO> addPrivilege(
            @RequestBody AdminPrivilegeRequestDTO request) {
        return ResponseEntity.ok(adminPrivilegeService.addPrivilege(request));
    }

    @PutMapping(AdminConstants.PRIVILEGES_PATH)
    public ResponseEntity<AdminPrivilegeDTO> updatePrivilege(
            @RequestParam("email") String email,
            @RequestBody AdminPrivilegeRequestDTO request) {
        return ResponseEntity.ok(adminPrivilegeService.updatePrivilege(email, request));
    }

    @DeleteMapping(AdminConstants.PRIVILEGES_PATH)
    public ResponseEntity<Map<String, String>> deletePrivilege(
            @RequestParam("email") String email) {
        adminPrivilegeService.deletePrivilege(email);
        return ResponseEntity.ok(Map.of("message", "User deleted successfully."));
    }

    // ======================== SMS UTILIZATION ENDPOINTS ========================

    @GetMapping(AdminConstants.SMS_UTILIZATION_PATH)
    public ResponseEntity<Map<String, Object>> getSmsUtilization(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @PageableDefault(page = 0, size = 50) Pageable pageable) {
        return AdminUtils.buildPaginatedResponse("data",
                adminSmsUtilizationService.getSmsUtilization(search, pageable));
    }

    @GetMapping(AdminConstants.SMS_UTILIZATION_PATH + "/download/csv")
    public void downloadSmsUtilizationCsv(HttpServletResponse response,
            @RequestParam(value = "search", required = false, defaultValue = "") String search) throws IOException {
        adminSmsUtilizationService.downloadSmsUtilizationCsv(response, search);
    }

    @PostMapping(AdminConstants.SMS_UTILIZATION_PATH + "/reset")
    public ResponseEntity<Map<String, Object>> resetSmsCount(
            @RequestParam(value = "partyIdFrom") String partyIdFrom) {
        adminSmsUtilizationService.resetSmsCount(partyIdFrom);
        return ResponseEntity.ok(Map.of("message", "SMS count reset successfully"));
    }

    // ======================== ACTIVE SESSIONS ENDPOINTS ========================

    @GetMapping(AdminConstants.ACTIVE_SESSIONS_PATH)
    public ResponseEntity<Map<String, Object>> getActiveSessions(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return AdminUtils.buildPaginatedResponse("activeSessions",
                adminActiveSessionService.getActiveSessions(search, pageable));
    }

    @PostMapping(AdminConstants.ACTIVE_SESSIONS_PATH + "/close-all")
    public ResponseEntity<Map<String, Object>> closeAllActiveSessions() {
        return ResponseEntity.ok(adminActiveSessionService.closeAllActiveSessions());
    }

    // ======================== SERVER STATUS ENDPOINTS ========================

    @GetMapping(AdminConstants.SERVER_STATUS_PATH)
    public ResponseEntity<Map<String, Object>> getServerStatus() {
        return ResponseEntity.ok(adminServerStatusService.getServerStatus());
    }

    @GetMapping(AdminConstants.SERVER_STATUS_PATH + "/log-file/download")
    public void downloadLogFile(HttpServletResponse response) throws IOException {
        adminServerStatusService.downloadLogFile(response);
    }

    @PostMapping(AdminConstants.SERVER_STATUS_PATH + "/gcp-status/send")
    public ResponseEntity<Map<String, Object>> sendGcpStatus() {
        return ResponseEntity.ok(adminServerStatusService.sendGcpStatus());
    }
    
    // ======================== App Login Log ==================================
    
    @GetMapping(AdminConstants.APPLOGIN_PATH)
    public ResponseEntity<Map<String, Object>> getLoginLogs(
            @RequestParam(value = "hospitalEmail", required = false, defaultValue = "") String hospitalEmail,
            @RequestParam(value = "userEmail", required = false, defaultValue = "") String userEmail,
            @RequestParam(value = "signInfromDate", required = false, defaultValue = "") String signInfromDate,
            @RequestParam(value = "signInthruDate", required = false, defaultValue = "") String signInthruDate,
            @RequestParam(value = "signOutfromDate", required = false, defaultValue = "") String signOutfromDate,
            @RequestParam(value = "signOutthruDate", required = false, defaultValue = "") String signOutthruDate,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "userFilter", required = false, defaultValue = "") String userFilter,
            @RequestParam(value = "frequent", required = false, defaultValue = "") String frequent,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        
        try {
            // Get paginated login logs
            Page<AppLoginLogDTO> logsPage = appLoginLogService.getLoginLogs(
                    hospitalEmail, userEmail, signInfromDate, signInthruDate,
                    signOutfromDate, signOutthruDate, country, userFilter, frequent, pageable);
            
            // Get stats
            AppLoginLogStatsDTO stats = appLoginLogService.getLoginLogStats(
                    hospitalEmail, userEmail, signInfromDate, signInthruDate,
                    signOutfromDate, signOutthruDate, country, userFilter, frequent);
            
            // Build response - matching your Angular code which expects 'appoinments'
            Map<String, Object> response = new HashMap<>();
            response.put("applogin", logsPage != null ? logsPage.getContent() : new ArrayList<>());
            response.put("totalElements", logsPage != null ? logsPage.getTotalElements() : 0);
            response.put("uniqueTotalRows", stats != null ? stats.getUniqueTotalRows() : 0);
            
            Map<String, Long> totalMinutesMap = new HashMap<>();
            totalMinutesMap.put("total", stats != null ? stats.getTotalMinutes() : 0L);
            response.put("totalMinutes", totalMinutesMap);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("applogin", new ArrayList<>());
            errorResponse.put("totalElements", 0);
            errorResponse.put("uniqueTotalRows", 0);
            
            Map<String, Long> totalMinutesMap = new HashMap<>();
            totalMinutesMap.put("total", 0L);
            errorResponse.put("totalMinutes", totalMinutesMap);
            
            return ResponseEntity.ok(errorResponse);
        }
    }
    
    @GetMapping(AdminConstants.APPLOGIN_PATH + "/search-hospital-emails")
    public ResponseEntity<List<String>> searchHospitalEmails(
            @RequestParam(value = "search", required = false, defaultValue = "") String search) {
        return ResponseEntity.ok(appLoginLogService.searchHospitalEmails(search));
    }

    @GetMapping(AdminConstants.APPLOGIN_PATH + "/search-user-emails")
    public ResponseEntity<List<String>> searchUserEmails(
            @RequestParam(value = "search", required = false, defaultValue = "") String search) {
        return ResponseEntity.ok(appLoginLogService.searchUserEmails(search));
    }

    // ========================== Storage =====================================

    @GetMapping(AdminConstants.STORAGE_PATH + "/list")
    public ResponseEntity<Map<String, Object>> getHospitalStorageList(
            @RequestParam(value = "hospitalPartyId", required = false, defaultValue = "") String hospitalPartyId,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        
        return AdminUtils.buildPaginatedResponse("storageList",
                adminStorageService.getHospitalStorageList(hospitalPartyId, pageable));
    }

    @GetMapping(AdminConstants.STORAGE_PATH + "/download/csv")
    public void downloadStorageCsv(HttpServletResponse response,
            @RequestParam(value = "hospitalPartyId", required = false, defaultValue = "") String hospitalPartyId) throws IOException {
        
        adminStorageService.downloadStorageCsv(response, hospitalPartyId);
    }

    @GetMapping(AdminConstants.STORAGE_PATH + "/search-hospitals")
    public ResponseEntity<List<Map<String, Object>>> searchHospitals(
            @RequestParam(value = "searchString", required = false, defaultValue = "") String searchString) {
        
        return ResponseEntity.ok(adminStorageService.searchHospitals(searchString));
    }
    
    // ============================ Medical Record =========================================
    
    @GetMapping(AdminConstants.MEDICALLOG_PATH)
    public ResponseEntity<Page<Map<String, Object>>> getMedicalRecords(
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "thruDate", required = false, defaultValue = "") String thruDate,
            @RequestParam(value = "modifiedFromDate", required = false, defaultValue = "") String modifiedFromDate,
            @RequestParam(value = "modifiedThruDate", required = false, defaultValue = "") String modifiedThruDate,
            @RequestParam(value = "doctorPartyId", required = false, defaultValue = "") String doctorPartyId,
            @RequestParam(value = "patientPartyId", required = false, defaultValue = "") String patientPartyId,
            @RequestParam(value = "statusId", required = false, defaultValue = "") String statusId,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        
        return ResponseEntity.ok(adminMedicalRecordService.getMedicalRecords(
                fromDate, thruDate, modifiedFromDate, modifiedThruDate,
                doctorPartyId, patientPartyId, statusId, country, pageable));
    }
}
