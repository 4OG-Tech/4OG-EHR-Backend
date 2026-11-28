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
import com.health.admin.service.AdminPatientService;
import com.health.admin.util.AdminUtils;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(AdminConstants.ADMIN_BASE_PATH + AdminConstants.PATIENTS_PATH)
@RequiredArgsConstructor
public class AdminPatientController {

    private final AdminPatientService adminPatientService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getPatients(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "hospitalPartyId", required = false, defaultValue = "") String hospitalPartyId,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "accountStatus", required = false, defaultValue = "") String accountStatus,
            @RequestParam(value = "gender", required = false, defaultValue = "") String gender,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate,
            @PageableDefault(page = 0, size = 50) Pageable pageable) {
        return AdminUtils.buildPaginatedResponse("patients",
                adminPatientService.getPatients(search, hospitalPartyId, country, accountStatus, gender,
                        fromDate, toDate, pageable));
    }

    @GetMapping("/download/csv")
    public void downloadPatientsCsv(HttpServletResponse response,
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "hospitalPartyId", required = false, defaultValue = "") String hospitalPartyId,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "accountStatus", required = false, defaultValue = "") String accountStatus,
            @RequestParam(value = "gender", required = false, defaultValue = "") String gender,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate) throws IOException {
        adminPatientService.downloadPatientsCsv(response, search, hospitalPartyId, country, accountStatus,
                gender, fromDate, toDate);
    }
}
