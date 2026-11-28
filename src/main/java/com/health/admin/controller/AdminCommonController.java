package com.health.admin.controller;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.health.admin.constants.AdminConstants;
import com.health.admin.service.AdminCommonService;
import com.health.common.dto.GeoCountryTeleDTO;
import com.health.external.service.GeoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(AdminConstants.ADMIN_BASE_PATH + AdminConstants.COMMON_PATH)
@RequiredArgsConstructor
public class AdminCommonController {

    private final GeoService geoService;
    private final AdminCommonService adminCommonService;

    @GetMapping("/countries")
    public ResponseEntity<List<GeoCountryTeleDTO>> getCountries() {
        return ResponseEntity.ok(geoService.getGeoWithTeleCodes());
    }

    @GetMapping("/doctor-search")
    public ResponseEntity<List<Map<String, Object>>> searchDoctors(
            @RequestParam(value = "search", required = false, defaultValue = "") String search) {
        return ResponseEntity.ok(adminCommonService.searchDoctors(search));
    }

    @GetMapping("/patient-search")
    public ResponseEntity<List<Map<String, Object>>> searchPatients(
            @RequestParam(value = "search", required = false, defaultValue = "") String search) {
        return ResponseEntity.ok(adminCommonService.searchPatients(search));
    }

    @GetMapping("/organizations")
    public ResponseEntity<List<Map<String, String>>> getOrganizations(
            @RequestParam(value = "search", required = false, defaultValue = "") String search) {
        return ResponseEntity.ok(adminCommonService.getOrganizations(search));
    }
}
