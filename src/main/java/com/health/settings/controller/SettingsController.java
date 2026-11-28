package com.health.settings.controller;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.health.constants.AppConstants;
import com.health.external.dto.ResponseDTO;
import com.health.settings.dto.BrandingDTO;
import com.health.settings.dto.DeleteHospitalCodesDTO;
import com.health.settings.dto.HospitalCodesDTO;
import com.health.settings.dto.HospitalTaxDTO;
import com.health.settings.dto.NotificationDTO;
import com.health.settings.dto.PreferencesDTO;
import com.health.settings.service.HospitalCodesService;
import com.health.settings.service.HospitalTaxService;
import com.health.settings.service.SettingsService;
import com.health.users.service.PasswordService;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/settings")
public class SettingsController {
	
	private final PasswordService passwordService;
	private final SettingsService settingsService;
	private final HospitalTaxService hospitalTaxService;
	private final HospitalCodesService hospitalCodesService;
	
	@PostMapping("/change-password")
	public ResponseEntity<Object> changePassword(
	        @RequestParam(name = "currentPassword") String currentPassword,
	        @RequestParam(name = "newPassword") String newPassword) {

	    return passwordService.changePassword(currentPassword, newPassword);
	}
	
	@GetMapping("/preferences")
	public ResponseEntity<Object> getPreferences() {
	    return ResponseEntity.ok(settingsService.getPreferences());
	}
	
	@PostMapping("/preferences")
	public ResponseEntity<Object> savePreferences(@RequestBody PreferencesDTO preferencesDTO) {
	    return settingsService.savePreferences(preferencesDTO);
	}
	
	@GetMapping("/preferences/signature")
	public ResponseEntity<byte[]> getSignature() {
	    return settingsService.getImage(AppConstants.SIGNATURE,null);
	}

	
	@PostMapping("/preferences/signature")
    public ResponseEntity<Object> uploadSignature(@RequestParam("file") MultipartFile file) {
		return settingsService.saveImage(file, AppConstants.SIGNATURE);
    }
	
	@DeleteMapping("/preferences/signature")
	public ResponseEntity<Object> deleteSignature() {
	    return settingsService.deleteImage(AppConstants.SIGNATURE);
	}


    @PostMapping("/preferences/reset")
    public ResponseEntity<Object> resetPreferences() {
        return settingsService.resetAllSettings();
    }

    @PostMapping("/charges-taxes")
    public ResponseEntity<Object> saveOrUpdateHospitalTax(@RequestBody HospitalTaxDTO dto) {
        return hospitalTaxService.saveHospitalTax(dto);
    }
    
    @GetMapping("/charges-taxes")
    public  ResponseEntity<Map<String, Object>> getHospitalTaxes(
    		@RequestParam(value = "search", required = false) String search,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return Utils.buildPaginatedResponse("charges-taxes",  hospitalTaxService.getHospitalTaxList(search,pageable));
    }

    @DeleteMapping("/charges-taxes")
    public ResponseDTO<Object> deleteHospitalTaxes(@RequestBody List<Long> taxCodeIds) {
        return hospitalTaxService.deleteHospitalTaxes(taxCodeIds);
    }
    
    @GetMapping("/notification")
    public ResponseEntity<Object> getNotification() {
    	return ResponseEntity.ok(settingsService.getNotification());
    }
    
    @PostMapping("/notification")
    public ResponseEntity<Object> saveNotification(@RequestBody NotificationDTO dto) {
    	return settingsService.saveNotification(dto);
    }

    // Custom Code For (Item/service , Medication , Procedure , Lab-Order)
    @PostMapping("/custom-codes")
    public ResponseEntity<Object> saveCustomCodes(@RequestBody HospitalCodesDTO dto) {
		return hospitalCodesService.saveCustomCode(dto);  
    }
    
    @GetMapping("/custom-codes")
    public Page<HospitalCodesDTO> searchCustomCodes( 
    		@RequestParam("type") String type, 
    		@RequestParam(value = "search",required = false) String search,
            @PageableDefault(size = 10, page = 0) Pageable pageable) {
        return hospitalCodesService.getCustomCode(type, search, pageable);
    }
    

    @DeleteMapping("/custom-codes")
    public ResponseEntity<Object> deleteItemServices(@RequestBody DeleteHospitalCodesDTO dto) {
        return hospitalCodesService.deleteCustomCode(dto);
    }
    
    @GetMapping("/branding")
    public BrandingDTO getBranding() {
        return settingsService.getBranding();
    }
    
    @PostMapping("/branding")
    public ResponseEntity<Object> saveBranding(@RequestBody BrandingDTO brandingDTO) {
        return settingsService.saveBranding(brandingDTO);
    }
    
    @GetMapping("/branding/logo")
	public ResponseEntity<byte[]> getLogo() {
		String type = AppConstants.BRANDLOGO;
		if(Set.of(AppConstants.DOCTOR_ROLE, AppConstants.USER_ROLE).contains(CurrentUserUtils.getRole())) {
			type = AppConstants.BRAND_USER_LOGO;
		}
	    return settingsService.getImage(type, CurrentUserUtils.getPartyId());
	}
	
	@PostMapping("/branding/logo")
    public ResponseEntity<Object> uploadLogo(@RequestParam("file") MultipartFile file) {
		return settingsService.saveImage(file, AppConstants.BRANDLOGO);
    }
	
	@DeleteMapping("/branding/logo")
	public ResponseEntity<Object> deleteLogo() {
	    return settingsService.deleteImage(AppConstants.BRANDLOGO);
	}

	@GetMapping("/branding/logo/user")
	public ResponseEntity<byte[]> getUserLogo() {
	    return settingsService.getImage(AppConstants.BRAND_USER_LOGO, CurrentUserUtils.getPartyId());
	}

	@PostMapping("/branding/logo/user")
	public ResponseEntity<Object> uploadUserLogo(@RequestParam("file") MultipartFile file) {
	    return settingsService.saveImage(file, AppConstants.BRAND_USER_LOGO);
	}

	@DeleteMapping("/branding/logo/user")
	public ResponseEntity<Object> deleteUserLogo() {
	    return settingsService.deleteImage(AppConstants.BRAND_USER_LOGO);
	}

}
