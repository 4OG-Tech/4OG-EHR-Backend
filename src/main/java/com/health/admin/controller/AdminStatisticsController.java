package com.health.admin.controller;

import java.io.IOException;
import java.util.Map;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.health.admin.constants.AdminConstants;
import com.health.admin.service.AdminAccountStatisticsService;
import com.health.admin.service.AdminAppointmentService;
import com.health.admin.service.AdminEhrModuleUsageService;
import com.health.admin.service.AdminMessageService;
import com.health.admin.util.AdminUtils;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(AdminConstants.ADMIN_BASE_PATH)
@RequiredArgsConstructor
public class AdminStatisticsController {

    private final AdminAccountStatisticsService adminAccountStatisticsService;
    private final AdminEhrModuleUsageService adminEhrModuleUsageService;
    private final AdminAppointmentService adminAppointmentService;
    private final AdminMessageService adminMessageService;

    // ======================== ACCOUNT STATISTICS ========================

    @GetMapping(AdminConstants.ACCOUNT_STATS_PATH)
    public ResponseEntity<Map<String, Object>> getAccountStats(
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate,
            @PageableDefault(page = 0, size = 50) Pageable pageable) {
        return AdminUtils.buildPaginatedResponse("statistics",
                adminAccountStatisticsService.getAccountStats(country, fromDate, toDate, pageable));
    }

    @GetMapping(AdminConstants.ACCOUNT_STATS_PATH + "/export")
    public void exportAccountStats(HttpServletResponse response,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate) throws IOException {
        adminAccountStatisticsService.downloadAccountStatsCsv(response, country, fromDate, toDate);
    }

    // ======================== EHR MODULE USAGE ========================

    @GetMapping(AdminConstants.EHR_MODULE_USAGE_PATH)
    public ResponseEntity<Map<String, Object>> getEhrModuleUsage(
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate,
            @PageableDefault(page = 0, size = 50) Pageable pageable) {
        return AdminUtils.buildPaginatedResponse("usage",
                adminEhrModuleUsageService.getEhrModuleUsage(country, fromDate, toDate, pageable));
    }

    @GetMapping(AdminConstants.EHR_MODULE_USAGE_PATH + "/export")
    public void exportEhrModuleUsage(HttpServletResponse response,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate) throws IOException {
        adminEhrModuleUsageService.downloadEhrModuleUsageCsv(response, country, fromDate, toDate);
    }
    
    // ======================== Appointment Logs ============================
    
    @GetMapping(AdminConstants.APPOINMENTS_PATH)
    public ResponseEntity<Map<String, Object>> getAppointments(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "thruDate", required = false, defaultValue = "") String thruDate,
            @RequestParam(value = "userType", required = false, defaultValue = "") String userType,
            @PageableDefault(page = 0, size = 50) Pageable pageable) {

    	return AdminUtils.buildPaginatedResponse("appoinments", adminAppointmentService.getAppointments(search, fromDate, thruDate, userType, pageable));
    }

    // ======================== Message Logs ============================

    @GetMapping(AdminConstants.MESSAGES_PATH)
    public ResponseEntity<Map<String, Object>> getMessages(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "thruDate", required = false, defaultValue = "") String thruDate,
            @RequestParam(value = "userType", required = false, defaultValue = "") String userType,
            @PageableDefault(page = 0, size = 100) Pageable pageable) {

        return AdminUtils.buildPaginatedResponse("messages",
                adminMessageService.getMessages(search, fromDate, thruDate, userType, pageable));
    }
}
