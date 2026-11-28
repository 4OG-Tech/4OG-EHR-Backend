package com.health.common.controller;

import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.health.auth.service.HomeService;
import com.health.common.dto.AuditLogSummaryDTO;
import com.health.common.dto.GeoCountryTeleDTO;
import com.health.common.dto.GeoResponseDTO;
import com.health.common.dto.ListPatientDTO;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareVisitService;
import com.health.common.service.UserSettingService;
import com.health.constants.AppConstants;
import com.health.external.dto.ActivationMailDTO;
import com.health.external.service.GeoService;
import com.health.settings.service.SettingsService;
import com.health.users.dto.ListSpecialtyDTO;
import com.health.util.Utils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/common")
public class CommonController {

	private final CommonService commonService;
	private final GeoService geoService;
	private final HealthCareVisitService healthCareVisitService;
	private final UserSettingService userSettingService;
	private final HomeService homeService;
	private final SettingsService settingsService;
	
	@GetMapping("/specialty")
	public ResponseEntity<List<ListSpecialtyDTO>> getSpecialtyByName() {
		 return ResponseEntity.ok(commonService.getAllSpecialtyList());
    }
	
	@GetMapping("/countries")
    public List<GeoCountryTeleDTO> getGeoWithTeleCodes() {
        return geoService.getGeoWithTeleCodes();
    }
	
	@GetMapping("/states")
    public List<GeoResponseDTO> getStatesOrProvinces(@RequestParam("geoId") String geoId) {
        return geoService.getGeoByGeoId(geoId);
    }
	
	@GetMapping("/list-patient")
    public List<ListPatientDTO> getListPatient(@RequestParam("partyId") String partyId, @RequestParam("search") String search) {
        return commonService.getListPatient(partyId, search);
    }
	
	@PostMapping("/activation-mail")
    public ResponseEntity<Map<String, String>> sendActivationMail(@RequestBody ActivationMailDTO activationMailDTO) {
        return commonService.triggerActivationMail(activationMailDTO);
    }
	
	@GetMapping("/auditlogs")
    public ResponseEntity<Map<String, Object>> getAuditLogs(
    		@RequestParam("visitId") String visitId,
    		@PageableDefault(page = 0, size = 5) Pageable pageable) {
		
		if (Utils.isEmpty(visitId)) {
	        return ResponseEntity.noContent().build();
	    }

		Page<AuditLogSummaryDTO> auditLogs = commonService.getAuditLogs(visitId, pageable);

        if (auditLogs.isEmpty()) {
            return ResponseEntity.noContent().build(); // No content found
        }
        
        return Utils.buildPaginatedResponse("rows", auditLogs);
        
    }
	
	@PostMapping("/user-setting")
	public ResponseEntity<?> saveUserSettings(@RequestBody Map<String, String> userSettingData) {
	    return userSettingService.saveOrUpdateSettings(userSettingData);
	    
	}
	
	@GetMapping("/check-quick-tour")
    public ResponseEntity<Boolean> checkQuickTour() {
        boolean result = healthCareVisitService.isFirstLoginAndUpdateVisit();
        return ResponseEntity.ok(result);
    }
	
	@GetMapping("/download/ehr/*")
	public ResponseEntity<byte[]> downloadAttachFiles(
	        HttpServletRequest request,
	        @RequestParam("resourceId") String fileId, @RequestParam("healthCareVisitId") String visitId) {
		return commonService.downloadEHRFiles(request, fileId, visitId);
	}
	
	@GetMapping("/problems")
    public ResponseEntity<Object> getPatientProblems(@RequestParam("search") String search) {
        return ResponseEntity.ok(commonService.getPatientProblems(search));
    }
	
	@GetMapping("/symptoms")
    public ResponseEntity<Object> getPatientSymptoms(@RequestParam("search") String search) {
        return ResponseEntity.ok(commonService.getPatientSymptoms(search));
    }

	@PostMapping("/signout")
	public ResponseEntity<Object> signOut() {
	    return homeService.signOut();
	}
	
    @GetMapping("/branding/logo")
	public ResponseEntity<byte[]> getLogo(@RequestParam("partyId") String partyId) {
	    return settingsService.getLogoWithFallback(partyId);
	}
	
	@GetMapping("/privileges")
	public ResponseEntity<List<String>> getPrivileges(@RequestParam("partyRole") String role, @RequestParam("plan") String plan) {
		String userPlan = Utils.formatSubscriptionPlan(plan);
	    return ResponseEntity.ok(commonService.getAllPrivileges(userPlan, role.replace("-", "_")));
	}

}
