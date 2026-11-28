package com.health.external.controller;

import com.health.external.dto.BillingProviderRequestDTO;

import com.health.external.service.BillingProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


/**
 * Controller for managing billing providers.
 * Provides endpoints to get, create, and delete billing providers.
 */
@RestController
@RequestMapping("/external/billing-providers")
@RequiredArgsConstructor
public class BillingProviderController {

    private final BillingProviderService billingProviderService;
	
    
    @GetMapping
    public ResponseEntity<BillingProviderRequestDTO> getBillingProvider() {
		return ResponseEntity.ok(billingProviderService.getBillingProvider());
	}
    
    @PostMapping
    public ResponseEntity<Object> createBillingProvider(@RequestBody BillingProviderRequestDTO request) {
		return billingProviderService.saveAndUpdateBillingProvider(request);
	}
    
    @DeleteMapping("/{billingProviderId}")
    public ResponseEntity<Object> deleteBillingProvider(@PathVariable("billingProviderId") String billingProviderId) {
    	return billingProviderService.deleteBillingProvider(billingProviderId);
    }
    
}