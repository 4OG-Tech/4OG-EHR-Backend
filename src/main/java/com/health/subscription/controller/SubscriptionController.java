package com.health.subscription.controller;


import com.health.subscription.dto.CreateSubscriptionRequestDto;
import com.health.subscription.dto.EditCardRequestDTO;
import com.health.subscription.dto.EditCardResponseDTO;
import com.health.subscription.dto.NewUserSubscriptionRequestDto;
import com.health.subscription.dto.NewUserSubscriptionResponseDto;
import com.health.subscription.dto.PaymentHistoryResponseDTO;
import com.health.subscription.dto.PaymentRequestDTO;
import com.health.subscription.dto.PaymentResponseDTO;
import com.health.subscription.dto.RegisteredCardRequestDTO;
import com.health.subscription.dto.RegisteredCardResponseDTO;
import com.health.subscription.dto.SubscriptionCancelRequest;
import com.health.subscription.dto.SubscriptionCancelResponse;
import com.health.subscription.dto.SubscriptionDetailsResponseDTO;
import com.health.subscription.dto.SubscriptionPlanDetailsDTO;
import com.health.subscription.dto.SubscriptionResponseDto;
import com.health.subscription.dto.UpcomingPaymentResponseDTO;
import com.health.subscription.dto.UpgradeSubscriptionResponseDto;
import com.health.subscription.service.SubscriptionService;
import com.health.util.Utils;
import com.stripe.exception.StripeException;

import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/subscription")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    
    @PostMapping("/organization/create")
    public ResponseEntity<SubscriptionResponseDto> createCustomerOrganization(@RequestBody CreateSubscriptionRequestDto requestDto) {
        SubscriptionResponseDto response = subscriptionService.createOrganizationSubscription(requestDto);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/user/create")
    public ResponseEntity<NewUserSubscriptionResponseDto> createCustomerUser(@RequestBody NewUserSubscriptionRequestDto requestDto) throws StripeException {
    	NewUserSubscriptionResponseDto response = subscriptionService.createUserSubscription(requestDto);
		return ResponseEntity.ok(response);
    }
    
    @PostMapping("/upgrade")
    public ResponseEntity<UpgradeSubscriptionResponseDto> upgradeSubscription(@RequestBody NewUserSubscriptionRequestDto requestDto) throws StripeException {
    	UpgradeSubscriptionResponseDto response = subscriptionService.upgradeNewSubscription(requestDto);
		return ResponseEntity.ok(response);
    }
    
    @PostMapping("/trialEnd")
    public ResponseEntity<UpgradeSubscriptionResponseDto> trialEndSubscription(@RequestBody NewUserSubscriptionRequestDto requestDto) throws Exception {
    	UpgradeSubscriptionResponseDto response = subscriptionService.endTrialAndRemoveOldPlans(requestDto);
		return ResponseEntity.ok(response);
    }
    
    
    @PostMapping("/organization/cancel")
    public ResponseEntity<SubscriptionCancelResponse> cancelOrganizationSubscription(@RequestBody SubscriptionCancelRequest requestDto) throws StripeException {
    	SubscriptionCancelResponse response = subscriptionService.cancelOrganizationSubscription(requestDto);
		return ResponseEntity.ok(response);
    }
    
    @PostMapping("/user/cancel")
    public ResponseEntity<SubscriptionCancelResponse> cancelUserSubscription(@RequestBody SubscriptionCancelRequest requestDto) throws StripeException {
    	SubscriptionCancelResponse response = subscriptionService.cancelUserSubscription(requestDto);
		return ResponseEntity.ok(response);
    }
    
    @GetMapping("/currency/history")
    public ResponseEntity<PaymentHistoryResponseDTO> getPaymentHistory(
    		@RequestParam("partyId") String partyId, // Explicitly specify the parameter name
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return ResponseEntity.ok(subscriptionService.getPaymentHistory(partyId, pageable));
    }

    @GetMapping("/details")
    public ResponseEntity<SubscriptionDetailsResponseDTO> getSubscriptionDetails(@RequestParam(name = "partyId") String partyId) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionDetails(partyId));
    }
    
    @GetMapping("/upcoming/payment")
    public ResponseEntity<UpcomingPaymentResponseDTO> getUpcomingPayments(@RequestParam(name = "partyId") String partyId) {
        return ResponseEntity.ok(subscriptionService.getUpcomingPayments(partyId));
    }
    
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAllUserLogins(
    		@RequestParam("partyId") String partyId,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return Utils.buildPaginatedResponse("subsciptionusers",  subscriptionService.getAllSubscriptionUserList(partyId, pageable));
    }
    
    
    @GetMapping("/plans")
    public ResponseEntity<Object> getAllSubscriptionPlans(@RequestParam(name = "partyId") String partyId) {
        return subscriptionService.getAllSubscriptionPlans(partyId);
    }
    

    @PostMapping("/card/edit")
    public ResponseEntity<EditCardResponseDTO> editCard(@RequestBody EditCardRequestDTO requestDTO) {
    	EditCardResponseDTO response = subscriptionService.editCardDetails(requestDTO);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/card/get")
    public ResponseEntity<RegisteredCardResponseDTO> getRegisteredCardDetails(@RequestParam(name = "partyId") String partyId) {
        RegisteredCardRequestDTO requestDto = new RegisteredCardRequestDTO();
        requestDto.setPartyId(partyId);

        RegisteredCardResponseDTO response = subscriptionService.getRegisteredCardDetails(requestDto);
        
        if (!response.isStatus()) {
            return ResponseEntity.badRequest().body(response);
        }
        
        return ResponseEntity.ok(response);
    }
    

    @GetMapping("/plan-details")
    public ResponseEntity<SubscriptionPlanDetailsDTO> getSubscriptionPlanDetails(@RequestParam(name = "partyId") String partyId) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionPlanDetails(partyId));
    }
    
    @PostMapping("/create/intent")
    public ResponseEntity<PaymentResponseDTO> createPaymentIntent( @RequestBody PaymentRequestDTO requestDTO) {
        PaymentResponseDTO response = subscriptionService.createPaymentIntent(requestDTO);
        return ResponseEntity.ok(response);
    }

	@GetMapping("/plan-limit")
	public ResponseEntity<Map<String, Object>> getPlanLimit(@RequestParam("partyId") String partyId, @RequestParam("planName") String planName) {
	    return subscriptionService.getPlanLimitByPlanName(partyId, planName);
	}
    
}
