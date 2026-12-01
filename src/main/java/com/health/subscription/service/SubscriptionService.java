package com.health.subscription.service;


import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.auth.service.UserCacheService;
import com.health.common.repository.PartyContactMechRepository;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.common.repository.PartyRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.model.entity.CancelledUser;
import com.health.model.entity.Party;
import com.health.model.entity.PartyFeaturePrice;
import com.health.model.entity.PartyFeaturePriceIdCK;
import com.health.model.entity.PartyGroup;
import com.health.model.entity.PartySubscriptionPlan;
import com.health.model.entity.Person;
import com.health.model.entity.StatusItem;
import com.health.model.entity.SubscriptionPlan;
import com.health.model.entity.SubscriptionPlanNew;
import com.health.model.entity.SubscriptionTrial;
import com.health.model.entity.UsaUserToken;
import com.health.settings.repository.HospitalStorageRepository;
import com.health.subscription.dto.CreateSubscriptionRequestDto;
import com.health.subscription.dto.EditCardRequestDTO;
import com.health.subscription.dto.EditCardResponseDTO;
import com.health.subscription.dto.InvoiceDTO;
import com.health.subscription.dto.ListSubscriptionUsersDTO;
import com.health.subscription.dto.NewUserSubscriptionRequestDto;
import com.health.subscription.dto.NewUserSubscriptionResponseDto;
import com.health.subscription.dto.PaymentHistoryResponseDTO;
import com.health.subscription.dto.PaymentRequestDTO;
import com.health.subscription.dto.PaymentResponseDTO;
import com.health.subscription.dto.ProrationRequestDto;
import com.health.subscription.dto.RegisteredCardRequestDTO;
import com.health.subscription.dto.RegisteredCardResponseDTO;
import com.health.subscription.dto.SubscriptionCancelRequest;
import com.health.subscription.dto.SubscriptionCancelResponse;
import com.health.subscription.dto.SubscriptionDetailsResponseDTO;
import com.health.subscription.dto.SubscriptionPlanDetailsDTO;
import com.health.subscription.dto.SubscriptionPlanResponseDTO;
import com.health.subscription.dto.SubscriptionResponseDto;
import com.health.subscription.dto.SubscriptionUpgradePlanDetailsResponseDTO;
import com.health.subscription.dto.UpcomingPaymentDTO;
import com.health.subscription.dto.UpcomingPaymentResponseDTO;
import com.health.subscription.dto.UpgradeSubscriptionResponseDto;
import com.health.subscription.repository.CancelledUserRepository;
import com.health.subscription.repository.PartyFeaturePriceRepository;
import com.health.subscription.repository.PartySubscriptionPlanRepository;
import com.health.subscription.repository.SubscriptionPlanNewRepository;
import com.health.subscription.repository.SubscriptionPlanRepository;
import com.health.subscription.repository.SubscriptionTrialRepository;
import com.health.subscription.repository.UsaUserTokenRepository;
import com.health.subscription.repository.UserSubscriptionRepository;
import com.health.users.repository.PartyGroupRepository;
import com.health.users.repository.UserLoginRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import com.stripe.exception.ApiConnectionException;
import com.stripe.exception.AuthenticationException;
import com.stripe.exception.CardException;
import com.stripe.exception.InvalidRequestException;
import com.stripe.exception.StripeException;
import com.stripe.model.Card;
import com.stripe.model.Customer;
import com.stripe.model.Invoice;
import com.stripe.model.InvoiceCollection;
import com.stripe.model.InvoiceLineItem;
import com.stripe.model.PaymentIntent;
import com.stripe.model.PaymentMethod;
import com.stripe.model.PaymentMethodCollection;
import com.stripe.model.PaymentSource;
import com.stripe.model.Subscription;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.CustomerUpdateParams;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.PaymentMethodAttachParams;
import com.stripe.param.PaymentMethodListParams;
import com.stripe.param.PaymentSourceCollectionCreateParams;
import com.stripe.param.SubscriptionCreateParams;
import com.stripe.param.SubscriptionUpdateParams;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    /** DEV ONLY: skip Stripe during registration (no Stripe keys available). Default off. */
    @org.springframework.beans.factory.annotation.Value("${app.dev.bypass-registration:false}")
    private boolean bypassRegistration;

    private final UsaUserTokenRepository userTokenRepository;
    private final SubscriptionPlanNewRepository subscriptionPlanNewRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final PartyRepository partyRepository;
    private final PartyRelationshipRepository partyRelationshipRepository;
    private final PartySubscriptionPlanRepository partySubscriptionPlanRepository;
    private final SubscriptionTrialRepository subscriptionTrialRepository;
    private final PartyContactMechRepository partyContactMechRepository;
    private final PartyFeaturePriceRepository partyFeaturePriceRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final CancelledUserRepository cancelledUserRepository;
    private final PartyGroupRepository partyGroupRepository;
    private final PersonRepository personRepository;
    private final UserLoginRepository userLoginRepository;
    private final HospitalStorageRepository hospitalStorageRepository;
    
    private final HealthCareAuditService auditService;
    private final CommonService commonService;
    private final UserCacheService userCacheService;
    
    private static final String MODULE_NAME ="Subscription";

    @Transactional
    public SubscriptionResponseDto createOrganizationSubscription(CreateSubscriptionRequestDto requestDto) {
        try {
        	
        	Optional<String> countryData =partyContactMechRepository.findCountryGeoIdByPartyId(requestDto.getPartyId());

        	String countryIsoCode = "OTHER"; // Default to OTHER
        	
        	String privilegedUser = "N";

        	if (countryData.isPresent()) { // Check if value exists
                String countryGeoId = countryData.get(); // Extract value

                if (countryGeoId.equals("USA")) {
                    countryIsoCode = "USA";
                } else if (countryGeoId.equals("IND")) {
                    countryIsoCode = "IND";
                }
                else {
                    countryIsoCode = "OTHER";
                }
            }

//        	Optional<SubscriptionPlanNew> planId = subscriptionPlanNewRepository.findByPlanNameAndGeoCountryId("ENTERPRISE_MONTHLY", countryIsoCode);
        	
             String planId = getSubscriptionPlanId(privilegedUser,countryIsoCode,"ENTERPRISE_MONTHLY");

        	
            UsaUserToken userToken = new UsaUserToken();
            userToken.setTokenId(requestDto.getPartyId());
            userToken.setPartyId(requestDto.getPartyId());
            userToken.setTokenData(requestDto.getPartyId());
            userTokenRepository.save(userToken);

            if (bypassRegistration) {
                // DEV BYPASS: create a local trial subscription record without calling Stripe.
                long nowSec = System.currentTimeMillis() / 1000L;
                long farFuture = nowSec + (10L * 365 * 24 * 60 * 60); // keeps sign-in from ever calling Stripe
                String fakeCustomerId = "dev_cus_" + requestDto.getPartyId();
                String fakeSubId = "dev_sub_" + requestDto.getPartyId();
                log.warn("DEV BYPASS: skipping Stripe for partyId {}", requestDto.getPartyId());

                Party devParty = partyRepository.findById(requestDto.getPartyId()).orElse(new Party());
                devParty.setPartyId(requestDto.getPartyId());
                partyRepository.save(devParty);

                PartySubscriptionPlan devPlan = new PartySubscriptionPlan();
                devPlan.setPartySubscriptionPlanId(commonService.getNextSequenceValue("PARTY_SUBSCRIPTION_PLAN_ID"));
                devPlan.setPartyId(requestDto.getPartyId());
                devPlan.setSubscriptionPlanId(planId);
                devPlan.setUsaUserCustomerId(fakeCustomerId);
                devPlan.setPaymentSubscriptionId(fakeSubId);
                devPlan.setNewUser("1");
                devPlan.setCreatedDate(nowSec);
                devPlan.setFromDate(farFuture);
                devPlan.setCurrentCycleEnd(farFuture);
                devPlan.setSubscriptionStatus("trialing");
                devPlan.setUsaUserCardId("");
                devPlan.setSubscriptionBilling("charge_automatically");
                devPlan.setSubscriptionData("subscription");
                devPlan.setPrivilegedUser("N");
                partySubscriptionPlanRepository.save(devPlan);

                PartyFeaturePrice devFeature = new PartyFeaturePrice();
                PartyFeaturePriceIdCK devKey = new PartyFeaturePriceIdCK();
                devKey.setPartyIdFrom(requestDto.getPartyId());
                devKey.setPartyIdTo(requestDto.getPartyId());
                devKey.setFeatureId("ENTERPRISE_MONTHLY");
                devKey.setCountryGeoId(countryIsoCode);
                devFeature.setId(devKey);
                devFeature.setFeatureService("ENTERPRISE");
                devFeature.setFeatureStatus("ENABLED");
                partyFeaturePriceRepository.save(devFeature);

                return new SubscriptionResponseDto(true, fakeCustomerId, fakeSubId, null);
            }

            CustomerCreateParams.Builder customerParams = CustomerCreateParams.builder()
                    .setEmail(requestDto.getUserLoginId())
                    .setDescription("User: " + requestDto.getUserLoginId() + " Party ID: " + requestDto.getPartyId());

            Customer createdCustomer = Customer.create(customerParams.build());
            String customerId = createdCustomer.getId();
            Long created = createdCustomer.getCreated();

            // Get the trial end from the database instead of hardcore.
            Optional<SubscriptionTrial> trialData = subscriptionTrialRepository.findByFeature("EHR");
            Long trialEndVal = trialData.map(trial -> Long.parseLong(trial.getTrialInSeconds())).orElse(0L);
            Long trialEnd = created + trialEndVal;

            String cardId = "";

            SubscriptionCreateParams.Item item = SubscriptionCreateParams.Item.builder()
                    .setPrice(planId)
                    .build();

            SubscriptionCreateParams.Builder subscriptionParams = SubscriptionCreateParams.builder()
                    .setCustomer(customerId)
                    .addItem(item)
                    .setTrialEnd(trialEnd)
                    .setCancelAtPeriodEnd(true);

            Subscription subscription = Subscription.create(subscriptionParams.build());


            Party party = partyRepository.findById(requestDto.getPartyId()).orElse(new Party());
            party.setPartyId(requestDto.getPartyId());
            partyRepository.save(party);

            PartySubscriptionPlan partySubscriptionPlan = new PartySubscriptionPlan();
            partySubscriptionPlan.setPartySubscriptionPlanId(commonService.getNextSequenceValue("PARTY_SUBSCRIPTION_PLAN_ID"));
            partySubscriptionPlan.setPartyId(requestDto.getPartyId());
            partySubscriptionPlan.setSubscriptionPlanId(subscription.getItems().getData().get(0).getPrice().getId());
            partySubscriptionPlan.setUsaUserCustomerId(subscription.getCustomer());
            partySubscriptionPlan.setPaymentSubscriptionId(subscription.getId());
            partySubscriptionPlan.setNewUser("1");
            partySubscriptionPlan.setCreatedDate(created);
            partySubscriptionPlan.setFromDate(trialEnd);
            partySubscriptionPlan.setCurrentCycleEnd(subscription.getCurrentPeriodEnd());
            partySubscriptionPlan.setSubscriptionStatus(subscription.getStatus());
            partySubscriptionPlan.setUsaUserCardId(cardId);
            partySubscriptionPlan.setSubscriptionBilling(subscription.getCollectionMethod());
            partySubscriptionPlan.setSubscriptionData(subscription.getObject());
            partySubscriptionPlan.setPrivilegedUser("N");
            partySubscriptionPlanRepository.save(partySubscriptionPlan);
            
            //save party feature price table
            PartyFeaturePrice partyFeature = new PartyFeaturePrice();
            PartyFeaturePriceIdCK partyFeaturePriceIdCK = new PartyFeaturePriceIdCK();
            Optional<Party> existingParty = partyRepository.findById(requestDto.getPartyId());
            
            
            
            
            if(existingParty.isPresent()) {
            	partyFeaturePriceIdCK.setPartyIdFrom(existingParty.get().getPartyId());
            	partyFeaturePriceIdCK.setPartyIdTo(existingParty.get().getPartyId());
            	partyFeaturePriceIdCK.setFeatureId("ENTERPRISE_MONTHLY");
            	partyFeaturePriceIdCK.setCountryGeoId(countryIsoCode);
            	partyFeature.setId(partyFeaturePriceIdCK);
            	partyFeature.setFeatureService("ENTERPRISE");
            	partyFeature.setFeatureStatus("ENABLED");
            	
            	partyFeaturePriceRepository.save(partyFeature);
            }
            
            
            return new SubscriptionResponseDto(true, customerId, subscription.getId(), null);
        } catch (StripeException e) {
            return new SubscriptionResponseDto(false, null, null, e.getMessage());
        }
    }
    
    
    @Transactional
    public NewUserSubscriptionResponseDto createUserSubscription(NewUserSubscriptionRequestDto requestDto) {

    	try {
    	
    	Optional<PartySubscriptionPlan> partySubscriptionPlan = partySubscriptionPlanRepository.findByPartyId(requestDto.getPartyId());
    	
    	/*
    	Optional<String> countryData = partyContactMechRepository.findCountryGeoIdByPartyId(requestDto.getPartyId());

    	String countryIsoCode = "OTHER"; // Default to OTHER

    	if (countryData.isPresent()) { // Check if value exists
            String countryGeoId = countryData.get(); // Extract value

            if (countryGeoId.equals("USA")) {
                countryIsoCode = "USA";
            } else if (countryGeoId.equals("IND")) {
                countryIsoCode = "IND";
            }
            else {
                countryIsoCode = "OTHER";
            }
        }
    	*/
    	
    	String countryIsoCode = partyFeaturePriceRepository.findByPartyCountryCode(requestDto.getPartyId());
    	
        // Retrieve the existing subscription
        String subscriptionId = partySubscriptionPlan.get().getPaymentSubscriptionId();
        String customerId = partySubscriptionPlan.get().getUsaUserCustomerId();
        
        Subscription subscription = Subscription.retrieve(subscriptionId);
        
        Long currentQuantity = subscription.getItems().getData().get(0).getQuantity();

        // Get billing cycle details
        long currentPeriodStart = subscription.getCurrentPeriodStart();
        long currentPeriodEnd = subscription.getCurrentPeriodEnd();
        long currentProrationDate = System.currentTimeMillis() / 1000; // Current time in seconds
        String interval = subscription.getItems().getData().get(0).getPlan().getInterval();
        String subscriptionStatus = subscription.getStatus();
        String plan = subscription.getItems().getData().get(0).getPlan().getNickname();
        int planAmount = subscription.getItems().getData().get(0).getPlan().getAmount().intValue() / 100;
        String formattedPlanName = plan.replace(" ", "_").toUpperCase();
    
        SubscriptionUpdateParams params;
        
        List<String> partyIdList = requestDto.getPartyIdList();

        long updatedQuantity = currentQuantity;

        for(String partyIdTo :partyIdList) {
        	
        	
        	
        	String statusId  = partyRepository.getPartyStatusById(partyIdTo);
        	
            updatedQuantity = updatedQuantity+1;
            
            String subCycleEnd = partyRepository.getSubCycleEndByPartyId(partyIdTo);
            long epoch = System.currentTimeMillis()/1000;
             
            
            
            
            
            if ((statusId.equals("PARTY_PENDING") ||statusId.equals("PARTY_ENABLED")) || (statusId.equals("PARTY_DISABLED") ||statusId.equals(AppConstants.PARTY_CANCELLED)  && !Utils.isEmpty(subCycleEnd) && Long.parseLong(subCycleEnd)<epoch)) {
            
                // Calculate proration using DTOs
                ProrationRequestDto prorationRequest = new ProrationRequestDto();
                prorationRequest.setCustomerId(customerId);
                prorationRequest.setCurrentPeriodStart(currentPeriodStart);
                prorationRequest.setCurrentPeriodEnd(currentPeriodEnd);
                prorationRequest.setCurrentProrationDate(currentProrationDate);
                prorationRequest.setInterval(interval);
                prorationRequest.setPlan(plan);
                prorationRequest.setAmount(planAmount);
                prorationRequest.setSubCountryCode(countryIsoCode);

//                ProrationResponseDto prorationResponse = prorationCalculatorService.calculateProration(prorationRequest);

                
                // Update subscription with proration
                
 
                params = SubscriptionUpdateParams.builder()
                        .addItem(SubscriptionUpdateParams.Item.builder()
                                .setId(subscription.getItems().getData().get(0).getId()) // Use SubscriptionItem ID
                                .setQuantity(updatedQuantity)
                                .build())
                        .setProrationBehavior(SubscriptionUpdateParams.ProrationBehavior.ALWAYS_INVOICE)
                        .build();
            } else {
                // Update subscription without proration
                params = SubscriptionUpdateParams.builder()
                        .addItem(SubscriptionUpdateParams.Item.builder()
                                .setId(subscription.getItems().getData().get(0).getId()) // Use SubscriptionItem ID
                                .setQuantity(updatedQuantity)
                                .build())
                        .build();
            }

            // Execute the update
            Subscription updatedSubscription = subscription.update(params);

            String updatedPlanName = updatedSubscription.getItems().getData().get(0).getPlan().getNickname();
            String updatedFirstPlanName = updatedPlanName.split(" ")[0].toUpperCase();
//            String updatedFormattedPlanName = updatedPlanName.replace(" ", "_").toUpperCase();
//            Long currentQuantityUpdated = updatedSubscription.getItems().getData().get(0).getQuantity();
            
            // Update existing PartyFeaturePrice or insert new
            Optional<PartyFeaturePrice> existingFeaturePrice = partyFeaturePriceRepository.findByPartyIdTo(partyIdTo);
            if (existingFeaturePrice.isPresent()) {
            	partyFeaturePriceRepository.updateByPartyIdFromAndPartyIdTo(requestDto.getPartyId(), partyIdTo, formattedPlanName, countryIsoCode, updatedFirstPlanName, "ENABLED");
            } else {
            	PartyFeaturePrice partyFeature = new PartyFeaturePrice();
            	PartyFeaturePriceIdCK partyFeaturePriceIdCK = new PartyFeaturePriceIdCK();
            	partyFeaturePriceIdCK.setPartyIdFrom(requestDto.getPartyId());
            	partyFeaturePriceIdCK.setPartyIdTo(partyIdTo);
            	partyFeaturePriceIdCK.setFeatureId(formattedPlanName);
            	partyFeaturePriceIdCK.setCountryGeoId(countryIsoCode);
            	partyFeature.setId(partyFeaturePriceIdCK);
            	partyFeature.setFeatureService(updatedFirstPlanName);
            	partyFeature.setFeatureStatus("ENABLED");
            	partyFeaturePriceRepository.save(partyFeature);
            }

            Optional<Party> existingParty = partyRepository.findById(partyIdTo);
            if(existingParty.isPresent()) {
            	if (!Utils.isEmpty(existingParty.get().getStatus())) {
            		String  partyStatus = existingParty.get().getStatus().getStatusId();
            	    
            	    if(partyStatus.equals(AppConstants.PARTY_CANCELLED) || partyStatus.equals("PARTY_DISABLED")) {
                		
                		
                		partyRepository.findById(partyIdTo).ifPresent(party -> {
                			StatusItem statusItem = new StatusItem();

                            if(userLoginRepository.existsByCurrentPassword(existingParty.get().getPartyId())) {
                            	statusItem.setStatusId("PARTY_ACTIVATED");
                    		}
                    		else {
                    			statusItem.setStatusId("PARTY_PENDING");
                    		}
                            party.setStatus(statusItem);
                            party.setReactivatedUser("Y");
                            party.setSubsCancelledCycleEnd(String.valueOf(currentPeriodEnd));
                            partyRepository.save(party);
                        });
                	}
            	}
            }
            //Audit Log
            String loginUserName = commonService.getFullNameByPartyId(requestDto.getPartyId()); 
            String targeterName = commonService.getFullNameByPartyId(partyIdTo); 
            String roleTypeTo = Utils.formatedRoleName(commonService.getRoleByPartyId(partyIdTo));
            String description = "";
            if (statusId.equals("PARTY_PENDING") ||statusId.equals("PARTY_ENABLED")) {
        	   description = loginUserName + " subscribed the " + Utils.formatedPlanName(plan) + " plan for " + targeterName + ".";
               auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Create",partyIdTo,null, description);
            } else {
           	   description = loginUserName + " has reactivated the " + roleTypeTo +" "+ targeterName + ". KDID(" + partyIdTo + ")";
               auditService.commonAuditLog("User","User","Update",partyIdTo,null, description);           	   
            }    	    
        }
        //set sms limit
        commonService.setSMSLimit(null);
        
        
        // Create and return the DTO response
        return new NewUserSubscriptionResponseDto(true, "Subscription added successfully");

    } catch (StripeException e) {
    	return new NewUserSubscriptionResponseDto(false, e.getMessage());
    }
        
    }
    
    
    public UpgradeSubscriptionResponseDto endTrialAndRemoveOldPlans(NewUserSubscriptionRequestDto requestDto) throws Exception {
        try {
            Optional<PartySubscriptionPlan> partySubscriptionPlanOpt = partySubscriptionPlanRepository.findByPartyId(requestDto.getPartyId());
            
           // Optional<String> countryData =partyContactMechRepository.findCountryGeoIdByPartyId(requestDto.getPartyId());
            String privilegedUser = partySubscriptionPlanOpt.get().getPrivilegedUser();
/*
        	String countryIsoCode = "OTHER"; // Default to OTHER

        	if (countryData.isPresent()) { // Check if value exists
                String countryGeoId = countryData.get(); // Extract value

                if (countryGeoId.equals("USA")) {
                    countryIsoCode = "USA";
                } else if (countryGeoId.equals("IND")) {
                    countryIsoCode = "IND";
                }
                else {
                    countryIsoCode = "OTHER";
                }
            }
            */
        	
            String countryIsoCode = partyFeaturePriceRepository.findByPartyCountryCode(requestDto.getPartyId());
            
//        	Optional<SubscriptionPlanNew> planId = subscriptionPlanNewRepository.findByPlanNameAndGeoCountryId(requestDto.getPlanName(), countryIsoCode);
        	
        	String planId = getSubscriptionPlanId(privilegedUser,countryIsoCode,requestDto.getPlanName());

        	
        	
        	
        	

            if (partySubscriptionPlanOpt.isPresent()) {
                PartySubscriptionPlan partySubscriptionPlan = partySubscriptionPlanOpt.get();
                String oldSubscriptionId = partySubscriptionPlan.getPaymentSubscriptionId();

                Subscription subscription = Subscription.retrieve(oldSubscriptionId);
                Long userCount = subscription.getItems().getData().get(0).getQuantity();
                String planName = subscription.getItems().getData().get(0).getPlan().getNickname();
                String formattedPlanName = planName.replace(" ", "_").toUpperCase();

                // Cancel only if status is not 'trialing'
//                if ("trialing".equals(subscription.getStatus())) {
//                    subscription.cancel();
//                }

                // Create a new DTO for subscription update
                NewUserSubscriptionRequestDto newDto = new NewUserSubscriptionRequestDto();
                newDto.setPlanName(formattedPlanName);
                newDto.setNewQuantity(userCount);
                newDto.setPartyId(requestDto.getPartyId());
                newDto.setPartyIdTo(requestDto.getPartyIdTo());
                newDto.setOldSubscriptionId(oldSubscriptionId);
                newDto.setPriceId(planId);

                // Call the function to create new subscription (this should be your actual logic)
                return createImmediatePayment(newDto); // You need to implement or call this method

            } else {
                throw new IllegalStateException("No existing subscription plan found for partyId: " + requestDto.getPartyId());
            }

        } catch (Exception e) {
            throw new GlobalException(e.getMessage());
        }
    }


    
    
    public UpgradeSubscriptionResponseDto createImmediatePayment(NewUserSubscriptionRequestDto requestDto) throws Exception {
        try {
            // 1. Fetch party subscription plan
            Optional<PartySubscriptionPlan> partySubscriptionPlan = partySubscriptionPlanRepository.findByPartyId(requestDto.getPartyId());
//            String privilegedUser = partySubscriptionPlan.get().getPrivilegedUser();
            
            if (!partySubscriptionPlan.isPresent()) {
                throw new IllegalArgumentException("Subscription plan not found for partyId: " + requestDto.getPartyId());
            }

            // 2. Get country ISO code
          /*  Optional<String> countryData = partyContactMechRepository.findCountryGeoIdByPartyId(requestDto.getPartyId());
            String countryIsoCode = "OTHER"; // Default to OTHER

            if (countryData.isPresent()) { // Check if value exists
                String countryGeoId = countryData.get(); // Extract value

                if (countryGeoId.equals("USA")) {
                    countryIsoCode = "USA";
                } else if (countryGeoId.equals("IND")) {
                    countryIsoCode = "IND";
                }
                else {
                    countryIsoCode = "OTHER";
                }
            }
            */
            
            String countryIsoCode = partyFeaturePriceRepository.findByPartyCountryCode(requestDto.getPartyId());
            
            // 3. Get price ID from plan name and country
//            Optional<SubscriptionPlanNew> planId = subscriptionPlanNewRepository.findByPlanNameAndGeoCountryId(requestDto.getPlanName(), countryIsoCode);
            
//            String planId = getSubscriptionPlanId(privilegedUser,countryIsoCode,requestDto.getPlanName());
            
//            if (!planId.isPresent()) {
//                throw new IllegalArgumentException("Plan ID not found for plan: " + requestDto.getPlanName() + " and country: " + countryIsoCode);
//            }

            String customerId = partySubscriptionPlan.get().getUsaUserCustomerId();
            Long currentQuantity = requestDto.getNewQuantity();
            String priceId = requestDto.getPriceId();
            String formattedPlanName = requestDto.getPlanName().replace(" ", "_").toUpperCase();

            // 4. Create Stripe subscription
            SubscriptionCreateParams.Item item = SubscriptionCreateParams.Item.builder()
                .setPrice(priceId)
                .setQuantity(currentQuantity)
                .build();

            SubscriptionCreateParams.Builder subscriptionParams = SubscriptionCreateParams.builder()
                .setCustomer(customerId)
                .addItem(item)
                .setProrationBehavior(SubscriptionCreateParams.ProrationBehavior.NONE);

            Subscription subscription = Subscription.create(subscriptionParams.build());
            
            if ("active".equals(subscription.getStatus())) {
                // Cancel the old one now
                Subscription oldSubscription = Subscription.retrieve(requestDto.getOldSubscriptionId());
                if (!"canceled".equalsIgnoreCase(oldSubscription.getStatus())) {
                    oldSubscription.cancel(); 
                }       
            }
            else {
            	subscription.cancel();
            	throw new GlobalException(ResponseMessage.BAD_GETWAY,"Upgrade plan failed! Payment could not be processed kindly contact the admin");
            }


            // 5. Extract subscription plan details
            String updatedPlanName = subscription.getItems().getData().get(0).getPlan().getNickname();
            String updatedFirstPlanName = updatedPlanName.split(" ")[0].toUpperCase();
            String updatedFormattedPlanName = updatedPlanName.replace(" ", "_").toUpperCase();

            // 6. Update PartySubscriptionPlan
            Optional<PartySubscriptionPlan> existingPlan = partySubscriptionPlanRepository.findByPartyId(requestDto.getPartyId());
            if (existingPlan.isPresent()) {
                PartySubscriptionPlan partySubscriptionPlanSave = existingPlan.get();
                partySubscriptionPlanSave.setSubscriptionPlanId(subscription.getItems().getData().get(0).getPrice().getId());
                partySubscriptionPlanSave.setUsaUserCustomerId(subscription.getCustomer());
                partySubscriptionPlanSave.setCurrentCycleEnd(subscription.getCurrentPeriodEnd());
                partySubscriptionPlanSave.setPaymentSubscriptionId(subscription.getId());
                partySubscriptionPlanSave.setSubscriptionStatus(subscription.getStatus());
                partySubscriptionPlanRepository.save(partySubscriptionPlanSave);
            }

            // 7. Save to PartyFeaturePrice table
            PartyFeaturePriceIdCK partyFeaturePriceIdCK = new PartyFeaturePriceIdCK();
            Optional<Party> existingParty = partyRepository.findById(requestDto.getPartyId());

            if (existingParty.isPresent()) {
                partyFeaturePriceIdCK.setPartyIdFrom(existingParty.get().getPartyId());
                partyFeaturePriceIdCK.setPartyIdTo(existingParty.get().getPartyId());
                partyFeaturePriceIdCK.setFeatureId(formattedPlanName);
                partyFeaturePriceIdCK.setCountryGeoId(countryIsoCode);
                

                Optional<PartyFeaturePrice> existingFeature = partyFeaturePriceRepository.findById(partyFeaturePriceIdCK);
                if (existingFeature.isPresent()) {
                    PartyFeaturePrice partyFeature = existingFeature.get();
                    
                    // ✅ Remove the old record
                    partyFeaturePriceRepository.delete(partyFeature);

                    // ✅ Create a new record with the updated primary key
                    PartyFeaturePrice newFeature = new PartyFeaturePrice();
                    PartyFeaturePriceIdCK newId = new PartyFeaturePriceIdCK();
                    newId.setPartyIdFrom(partyFeature.getId().getPartyIdFrom());
                    newId.setPartyIdTo(partyFeature.getId().getPartyIdTo());
                    newId.setFeatureId(updatedFormattedPlanName);  // Updated key
                    newId.setCountryGeoId(countryIsoCode);

                    newFeature.setId(newId);
                    newFeature.setFeatureService(updatedFirstPlanName);
                    newFeature.setFeatureStatus("ENABLED");

                    partyFeaturePriceRepository.save(newFeature);
                    
                }
            }
            String userLoginId=userLoginRepository.findOnlyUserLoginId(requestDto.getPartyId());
            userCacheService.updateUserCacheData(userLoginId, data -> data.setPlan(updatedFormattedPlanName));
            userCacheService.updateUserCacheData(userLoginId, data -> data.setSubscriptionStatus(subscription.getStatus()));
            commonService.setSMSLimit(requestDto.getPartyId());
            
            //AuditLog
            String userName = commonService.getFullNameByPartyId(requestDto.getPartyId()); 
    	    String description = userName + " subscribed to the " + Utils.formatedPlanName(updatedPlanName) + " plan."  ;
            auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Create", requestDto.getPartyIdTo(),null, description);
            String subscriptionCycleEnd = subscription.getCurrentPeriodEnd() != null
            	    ? Utils.convertToDateFormat(subscription.getCurrentPeriodEnd())
            	    : null;
            // 8. Return upgrade response
            return new UpgradeSubscriptionResponseDto(
                subscription.getId(),
                subscription.getStatus(),
                subscriptionCycleEnd,
                updatedFormattedPlanName
            );
        }  catch (CardException e) {
            // Card declined
//            String errorCode = e.getCode();  // e.g. "card_declined"
//            String declineCode = e.getDeclineCode(); // e.g. "insufficient_funds"
//            String errorMessage = e.getMessage(); // Full message
            throw new GlobalException(ResponseMessage.BAD_GETWAY,"Payment failed: " + e.getMessage());
        } catch (InvalidRequestException e) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid request to payment system. Please check details.");
        } catch (AuthenticationException e) {
            throw new GlobalException(ResponseMessage.BAD_GETWAY,"Internal payment configuration error.");
        } catch (ApiConnectionException e) {
            throw new GlobalException(ResponseMessage.SERVICE_UNAVAILABLE,"Network issue during payment. Try again.");
        } catch (StripeException e) {
            throw new GlobalException(ResponseMessage.BAD_GETWAY,"Payment could not be processed: " + e.getMessage());
        }
    }


    
    
    @Transactional
    public UpgradeSubscriptionResponseDto upgradeNewSubscription(NewUserSubscriptionRequestDto requestDto) throws StripeException {
        Optional<PartySubscriptionPlan> partySubscriptionPlan = partySubscriptionPlanRepository.findByPartyId(requestDto.getPartyId());	
        String privilegedUser = partySubscriptionPlan.get().getPrivilegedUser();
    	
      /*  Optional<String> countryData =partyContactMechRepository.findCountryGeoIdByPartyId(requestDto.getPartyId());

    	String countryIsoCode = "OTHER"; // Default to OTHER

    	if (countryData.isPresent()) { // Check if value exists
            String countryGeoId = countryData.get(); // Extract value

            if (countryGeoId.equals("USA")) {
                countryIsoCode = "USA";
            } else if (countryGeoId.equals("IND")) {
                countryIsoCode = "IND";
            }
            else {
                countryIsoCode = "OTHER";
            }
        } */
        
        String countryIsoCode = partyFeaturePriceRepository.findByPartyCountryCode(requestDto.getPartyId());


//    	Optional<SubscriptionPlanNew> planId = subscriptionPlanNewRepository.findByPlanNameAndGeoCountryId(requestDto.getPlanName(), countryIsoCode);
    	
    	String planId = getSubscriptionPlanId(privilegedUser,countryIsoCode,requestDto.getPlanName());
    	
        // Get the trial end from the database instead of hardcore.
    	try {
        String subscriptionId = partySubscriptionPlan.get().getPaymentSubscriptionId();
        String customerId = partySubscriptionPlan.get().getUsaUserCustomerId();

        Subscription subscription;
        boolean isRebuilt = false;

        // Try to retrieve existing subscription; recreate customer + subscription if deleted
        try {
            subscription = Subscription.retrieve(subscriptionId);
            customerId = subscription.getCustomer();
        } catch (InvalidRequestException ex) {
            if (!"resource_missing".equals(ex.getCode())) throw ex;

            // Old account: subscription/customer was deleted — recreate
            String email = userLoginRepository.findByPartyId(requestDto.getPartyId())
                    .map(ul -> ul.getUserLoginId()).orElse("");
            Customer newCustomer = Customer.create(
                    CustomerCreateParams.builder()
                            .setEmail(email)
                            .setDescription("User: " + email + " Party ID: " + requestDto.getPartyId())
                            .build()
            );
            customerId = newCustomer.getId();

            subscription = Subscription.create(
                    SubscriptionCreateParams.builder()
                            .setCustomer(customerId)
                            .addItem(SubscriptionCreateParams.Item.builder()
                                    .setPrice(planId)
                                    .build())
                            .build()
            );
            isRebuilt = true;
        }

        Long currentQuantity = subscription.getItems().getData().get(0).getQuantity();
        String planName = subscription.getItems().getData().get(0).getPlan().getNickname();
        // Get billing cycle details
        long currentPeriodStart = subscription.getCurrentPeriodStart();
        long currentPeriodEnd = subscription.getCurrentPeriodEnd();
        long currentProrationDate = System.currentTimeMillis() / 1000; // Current time in seconds
        String interval = subscription.getItems().getData().get(0).getPlan().getInterval();
        int planAmount = subscription.getItems().getData().get(0).getPlan().getAmount().intValue() / 100;


        // Calculate proration using DTOs
        ProrationRequestDto prorationRequest = new ProrationRequestDto();
        prorationRequest.setCustomerId(customerId);
        prorationRequest.setCurrentPeriodStart(currentPeriodStart);
        prorationRequest.setCurrentPeriodEnd(currentPeriodEnd);
        prorationRequest.setCurrentProrationDate(currentProrationDate);
        prorationRequest.setInterval(interval);
        prorationRequest.setAmount(planAmount);
        prorationRequest.setPlan(planName);
        prorationRequest.setSubCountryCode(countryIsoCode);



        String formattedPlanName = planName.replace(" ", "_").toUpperCase();

        Subscription updatedSubscription;
        if (isRebuilt) {
            // Already created with the new plan — no update needed
            updatedSubscription = subscription;
        } else {
            // Update existing subscription with new price and quantity
            updatedSubscription = subscription.update(
                SubscriptionUpdateParams.builder()
                    .addItem(
                        SubscriptionUpdateParams.Item.builder()
                            .setId(subscription.getItems().getData().get(0).getId())
                            .setPrice(planId)  // Set new price ID
                            .setQuantity(currentQuantity) // Adjust quantity if needed
                            .build()
                    )
                    .setProrationBehavior(SubscriptionUpdateParams.ProrationBehavior.ALWAYS_INVOICE)
                    .build()
            );
        }
        
        //prorationCalculatorService.storeCreditCustomer(customerId, subscriptionId, true, requestDto.getPartyId(), countryIsoCode);
 
        
        String updatedPlanName = updatedSubscription.getItems().getData().get(0).getPlan().getNickname();
        String updatedFirstPlanName = updatedPlanName.split(" ")[0].toUpperCase();
        String updatedFormattedPlanName = updatedPlanName.replace(" ", "_").toUpperCase();
        
        Optional<PartySubscriptionPlan> existingPlan = partySubscriptionPlanRepository.findByPartyId(requestDto.getPartyId());

        if (existingPlan.isPresent()) {
            // Update existing record
        	PartySubscriptionPlan partySubscriptionPlanSave = existingPlan.get();
            partySubscriptionPlanSave.setSubscriptionPlanId(updatedSubscription.getItems().getData().get(0).getPrice().getId());
            partySubscriptionPlanSave.setUsaUserCustomerId(updatedSubscription.getCustomer());
            partySubscriptionPlanSave.setCurrentCycleEnd(updatedSubscription.getCurrentPeriodEnd());
            partySubscriptionPlanSave.setPaymentSubscriptionId(updatedSubscription.getId());
            partySubscriptionPlanSave.setSubscriptionStatus(updatedSubscription.getStatus());
            partySubscriptionPlanRepository.save(partySubscriptionPlanSave);
        }

        
        //save party feature price table
        PartyFeaturePriceIdCK partyFeaturePriceIdCK = new PartyFeaturePriceIdCK();
        Optional<Party> existingParty = partyRepository.findById(requestDto.getPartyId());

        if (existingParty.isPresent()) {
            partyFeaturePriceIdCK.setPartyIdFrom(existingParty.get().getPartyId());
            partyFeaturePriceIdCK.setPartyIdTo(existingParty.get().getPartyId());
            partyFeaturePriceIdCK.setFeatureId(formattedPlanName);
            partyFeaturePriceIdCK.setCountryGeoId(countryIsoCode);
            

            Optional<PartyFeaturePrice> existingFeature = partyFeaturePriceRepository.findById(partyFeaturePriceIdCK);
            if (existingFeature.isPresent()) {
                PartyFeaturePrice partyFeature = existingFeature.get();
                
                // ✅ Remove the old record
                partyFeaturePriceRepository.delete(partyFeature);

                // ✅ Create a new record with the updated primary key
                PartyFeaturePrice newFeature = new PartyFeaturePrice();
                PartyFeaturePriceIdCK newId = new PartyFeaturePriceIdCK();
                newId.setPartyIdFrom(partyFeature.getId().getPartyIdFrom());
                newId.setPartyIdTo(partyFeature.getId().getPartyIdTo());
                newId.setFeatureId(updatedFormattedPlanName);  // Updated key
                newId.setCountryGeoId(countryIsoCode);

                newFeature.setId(newId);
                newFeature.setFeatureService(updatedFirstPlanName);
                newFeature.setFeatureStatus("ENABLED");

                partyFeaturePriceRepository.save(newFeature);
            }

        }
        
       
        userCacheService.updateUserCacheData(CurrentUserUtils.getUserLoginId(), data -> data.setPlan(updatedFormattedPlanName));
        
        commonService.setSMSLimit(null);
        
        //AuditLog
        String userName = commonService.getFullNameByPartyId(requestDto.getPartyId()); 
	    String description =  userName + " upgraded  the "+Utils.formatedPlanName(formattedPlanName)  +" plan to " +Utils.formatedPlanName(updatedFormattedPlanName) + " plan.";
        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Update", requestDto.getPartyIdTo(),null, description);
        String subscriptionCycleEnd = updatedSubscription.getCurrentPeriodEnd() != null
        	    ? Utils.convertToDateFormat(updatedSubscription.getCurrentPeriodEnd())
        	    : null;

        return new UpgradeSubscriptionResponseDto(
                updatedSubscription.getId(),
                updatedSubscription.getStatus(),
                subscriptionCycleEnd,
                updatedFormattedPlanName
            );
    	}
    	catch (CardException e) {
            throw new GlobalException("Payment failed due to card issue: " + e.getMessage());
        } catch (InvalidRequestException e) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid request to Stripe: " + e.getMessage());
        } catch (AuthenticationException e) {
            throw new GlobalException(ResponseMessage.UNAUTHENTICATED,"Stripe authentication failed.");
        } catch (ApiConnectionException e) {
            throw new GlobalException(ResponseMessage.SERVER_UNAVAILABLE,"Network error while connecting to payment service.");
        } catch (StripeException e) {
            throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR,"Unexpected Stripe error occurred: " + e.getMessage());
        } catch (Exception e) {
            throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR,"Unexpected error while upgrading subscription.");
        }
    }
    
    @Transactional
    public SubscriptionCancelResponse cancelOrganizationSubscription(SubscriptionCancelRequest requestDto) {

        try {
        	Optional<PartySubscriptionPlan> partySubscriptionPlan = partySubscriptionPlanRepository.findByPartyId(requestDto.getPartyId());
        	String orgName = partyGroupRepository.findGroupNameByPartyId(requestDto.getPartyId());

        	if(partySubscriptionPlan.isPresent()) {
        		String customerId = partySubscriptionPlan.get().getUsaUserCustomerId();
                String subscriptionId = partySubscriptionPlan.get().getPaymentSubscriptionId();

                String userCount = "0";
                String planName = "";
                String formattedPlanName = "";
                String subscriptionStatus = "canceled";

                // Retrieve and cancel the Stripe subscription (handle already-deleted)
                try {
                    Subscription subscription = Subscription.retrieve(subscriptionId);
                    userCount = String.valueOf(subscription.getItems().getData().get(0).getQuantity());
                    planName = subscription.getItems().getData().get(0).getPlan().getNickname();
                    formattedPlanName = planName.replace(" ", "_").toUpperCase();
                    subscriptionStatus = subscription.getStatus();

                    if (!"canceled".equals(subscription.getStatus())) {
                        subscription.cancel();
                    }
                } catch (InvalidRequestException e) {
                    if (!"resource_missing".equals(e.getCode())) throw e;
                    // Subscription already deleted — treat as already canceled
                }

                // Delete the Stripe customer (handle already-deleted)
                try {
                    Customer customer = Customer.retrieve(customerId);
                    customer.delete();
                } catch (InvalidRequestException e) {
                    if (!"resource_missing".equals(e.getCode())) throw e;
                    // Customer already deleted — no action needed
                }


                Optional<Party> party = partyRepository.findById(requestDto.getPartyId());

                if(party.isPresent()) {
                	 CancelledUser cancelledUser = new CancelledUser();
                     cancelledUser.setCancellationId(commonService.getNextSequenceValue("CANCELLATION_ID"));
                     cancelledUser.setParty(party.get());
                     cancelledUser.setPartyId(party.get().getPartyId());
                     cancelledUser.setName(requestDto.getName());
                     cancelledUser.setOrgName(orgName);
                     cancelledUser.setUserLoginId(requestDto.getUserLoginId());
                     cancelledUser.setCurrentPlan(formattedPlanName);
                     cancelledUser.setCanceledTimestamp(Utils.getSQLTimestamp());
                     cancelledUser.setAccountCreation(partySubscriptionPlan.get().getCreatedDate());
                     cancelledUser.setPlanStatus(subscriptionStatus);
                     cancelledUser.setExpansiveReports(requestDto.getExpansiveReports());
                     cancelledUser.setUserCount(userCount);
                     cancelledUser.setExtraReason(requestDto.getExtraReason());
                     cancelledUser.setReasonExpensive(requestDto.getReasonExpensive());
                     cancelledUser.setReasonProductExpectation(requestDto.getReasonProductExpectation());
                     cancelledUser.setReasonLackOfNewFeatures(requestDto.getReasonLackOfNewFeatures());
                     cancelledUser.setReasonSlowPerformance(requestDto.getReasonSlowPerformance());
                     cancelledUser.setReasonPoorUserInterface(requestDto.getReasonPoorUserInterface());
                     cancelledUser.setReasonSecurityConcerns(requestDto.getReasonSecurityConcerns());
                     cancelledUser.setReasonLackOfSupport(requestDto.getReasonLackOfSupport());
                     cancelledUserRepository.save(cancelledUser);

                     //update subscription status
                     PartySubscriptionPlan partySubscriptionPlanUpdate = partySubscriptionPlan.get();
                     partySubscriptionPlanUpdate.setSubscriptionStatus("canceled");
                     partySubscriptionPlanRepository.save(partySubscriptionPlanUpdate);

                     Optional<PartyFeaturePrice> existingPartyFeaturePrice = partyFeaturePriceRepository.findByPartyId(requestDto.getPartyId());
                     if (existingPartyFeaturePrice.isPresent()) {
                         PartyFeaturePrice partyFeature = existingPartyFeaturePrice.get();
                         partyFeature.setFeatureStatus("CANCELLED");
                         partyFeaturePriceRepository.save(partyFeature);
                     }

                     // Update account status only if not already set by caller (e.g. PARTY_BLOCKED)
                     if (!"PARTY_BLOCKED".equals(requestDto.getStatus())) {
                         commonService.updatePartyStatus(party.get().getPartyId(), AppConstants.PARTY_CANCELLED);

                         // Deactivate only subscription users under this owner (not non-subscription users)
                         List<String> subscriptionUserIds = partyFeaturePriceRepository.findSubscriptionUserIdsByOwner(party.get().getPartyId());
                         if (!subscriptionUserIds.isEmpty()) {
                             partyRepository.bulkUpdateStatus(subscriptionUserIds, AppConstants.PARTY_CANCELLED);
                             userLoginRepository.bulkForceLogout(subscriptionUserIds);
                         }
                     }
                }
        	}

        	 //Audit Log
            String loginUserName = commonService.getFullNameByPartyId(requestDto.getPartyId());
    	    String description = loginUserName + " cancelled their subscription. ";
            auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Delete", requestDto.getPartyId(),null, description);
            return new SubscriptionCancelResponse(true, "Subscription canceled successfully");
        } catch (StripeException e) {
            return new SubscriptionCancelResponse(false, e.getMessage());
        }
    }
    
    @Transactional
    public SubscriptionCancelResponse cancelUserSubscription(SubscriptionCancelRequest requestDto) {

        try {
        	Optional<PartySubscriptionPlan> partySubscriptionPlan = partySubscriptionPlanRepository.findByPartyId(requestDto.getPartyId());

            String subscriptionId = partySubscriptionPlan.get().getPaymentSubscriptionId();

            Subscription subscription = Subscription.retrieve(subscriptionId);
            
            Long currentQuantity = subscription.getItems().getData().get(0).getQuantity();

//            if (!"canceled".equals(subscription.getStatus())) {
//                subscription.cancel();
//            }
            
            List<String> partyIdList = requestDto.getPartyIdList();
            
            Long newQuantity = currentQuantity;
            
            for(String partyIdTo : partyIdList) {
            	
            	String statusId = partyRepository.getPartyStatusById(partyIdTo);
            	
                if(!statusId.equals("PARTY_DISABLED")) {
                	newQuantity = (newQuantity > 1) ? newQuantity - 1 : 1; // Ensure valid quantity
                }
                
                Optional<PartyFeaturePrice> existingPartyFeaturePrice = partyFeaturePriceRepository.findByPartyIdTo(partyIdTo);

                if (existingPartyFeaturePrice.isPresent()) {
                    PartyFeaturePrice partyFeature = existingPartyFeaturePrice.get();        
                    // ✅ Remove the old record
                    partyFeaturePriceRepository.delete(partyFeature);
                }
                
                Optional<Party> existingParty = partyRepository.findById(partyIdTo);

                if (existingParty.isPresent()) {
                    Party party = existingParty.get();
                    StatusItem statusItem = new StatusItem();
                    if(requestDto.getStatus().equals("suspend")) {
                        statusItem.setStatusId("PARTY_DISABLED");
                    } else {
                        statusItem.setStatusId(AppConstants.PARTY_CANCELLED);
                    }
                    
                    long currentCycleEnd = subscription.getCurrentPeriodEnd();
                    party.setSubsCancelledCycleEnd(String.valueOf(currentCycleEnd));
                    party.setStatus(statusItem);
                    partyRepository.save(party);
                }
                //Audit Log
                String loginUserName = commonService.getFullNameByPartyId(requestDto.getPartyId()); 
                String targeterName = commonService.getFullNameByPartyId(partyIdTo); 
                String roleTypeTo = Utils.formatedRoleName(commonService.getRoleByPartyId(partyIdTo));
        	    String description = loginUserName + " " + requestDto.getStatus() + (requestDto.getStatus().endsWith("e") ? "d" : "ed") + " the " + roleTypeTo + " " + targeterName + ". KDID(" + partyIdTo + ")";
        	    String moduleType = ("suspend".equalsIgnoreCase(requestDto.getStatus()) ||  "deactivate".equalsIgnoreCase(requestDto.getStatus())) ? "User" : MODULE_NAME;
                auditService.commonAuditLog(moduleType,moduleType,"Update", requestDto.getPartyIdTo(),null, description);
            }
            
            SubscriptionUpdateParams params = SubscriptionUpdateParams.builder()
                .addItem(SubscriptionUpdateParams.Item.builder()
                    .setId(subscription.getItems().getData().get(0).getId()) // Use Subscription Item ID
                    .setQuantity(newQuantity)
                    .build()
                )
                .build();

            Subscription updatedSubscription = subscription.update(params);

            commonService.setSMSLimit(null);

            return new SubscriptionCancelResponse(true, requestDto.getStatus().equals("suspend") ? "User suspended successfully" : "User cancelled successfully");
        } catch (StripeException e) {
            return new SubscriptionCancelResponse(false, e.getMessage());
        }
    }
    



    public PaymentHistoryResponseDTO getPaymentHistory(String partyId, Pageable pageable) {
        PaymentHistoryResponseDTO response = new PaymentHistoryResponseDTO();
        Optional<PartySubscriptionPlan> partySubscriptionPlan = partySubscriptionPlanRepository.findByPartyId(partyId);

        if (partySubscriptionPlan.isEmpty()) {
            response.setStatus(false);
            response.setErrorMessage("No subscription found for this party.");
            return response;
        }

        String customerId = partySubscriptionPlan.get().getUsaUserCustomerId();

        if (customerId == null) {
            response.setStatus(false);
            response.setErrorMessage("Invalid subscription details.");
            return response;
        }

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("customer", customerId);
            params.put("limit", 100);

            InvoiceCollection invoiceCollection = Invoice.list(params);
            List<Invoice> invoices = invoiceCollection.getData();
            List<InvoiceDTO> allInvoices = new ArrayList<>();

            for (Invoice invoice : invoices) {
                String description = "No description available";
                String planName = "No PlanName available";
                String invoiceId = "No invoice ID available";

                List<InvoiceLineItem> lineItems = invoice.getLines().getData();
                StringBuilder allDescriptions = new StringBuilder();
                String fallbackPlan = null;

                for (InvoiceLineItem item : lineItems) {
                    String originalDesc = item.getDescription();
                    String cleanedDesc = originalDesc;
                    if (originalDesc != null && originalDesc.toLowerCase().startsWith("unused time on")) {
                        int onIndex = originalDesc.indexOf("on");
                        int afterIndex = originalDesc.indexOf("after");

                        if (onIndex != -1 && afterIndex != -1 && afterIndex > onIndex) {
                            String planPortion = originalDesc.substring(onIndex + 3, afterIndex).trim();
                            cleanedDesc = "Prorated amount for plan change: " + planPortion;
                        } else {
                            cleanedDesc = "Prorated amount due to plan change";
                        }
                    }

                    if (cleanedDesc != null && 
                        !cleanedDesc.toLowerCase().startsWith("remaining time on") &&
                        !cleanedDesc.toLowerCase().startsWith("unused time on")) {

                        if (allDescriptions.length() > 0) {
                            allDescriptions.append(" | ");
                        }
                        allDescriptions.append(cleanedDesc);
                    }

                    if (originalDesc != null && !originalDesc.toLowerCase().startsWith("unused time")) {
                        if (item.getPlan() != null && item.getPlan().getNickname() != null) {
                            planName = item.getPlan().getNickname();
                        }
                    }

                    if (fallbackPlan == null && item.getPlan() != null && item.getPlan().getNickname() != null) {
                        fallbackPlan = item.getPlan().getNickname();
                    }

                    if (item.getInvoice() != null) {
                        invoiceId = item.getInvoice();
                    }
                }

                if (planName.equals("No PlanName available") && fallbackPlan != null) {
                    planName = fallbackPlan;
                }

                if (allDescriptions.length() > 0) {
                    description = allDescriptions.toString();
                }

                InvoiceDTO dto = new InvoiceDTO(
                        invoice.getAmountDue(),
                        invoice.getCurrency(),
                        invoice.getAmountPaid(),
                        invoice.getCustomer(),
                        description,
                        planName,
                        invoice.getStatus(),
                        Utils.convertToDateFormat(invoice.getCreated()),
                        invoice.getPaid(),
                        invoiceId,
                        invoice.getInvoicePdf()
                );

                allInvoices.add(dto);
            }

            // Apply pagination
            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), allInvoices.size());
            List<InvoiceDTO> pagedInvoices = allInvoices.subList(start, end);
            Page<InvoiceDTO> invoicePage = new PageImpl<>(pagedInvoices, pageable, allInvoices.size());

            response.setInvoices(invoicePage);
            response.setStatus(true);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorMessage(e.getMessage());
        }

        return response;
    }


        public UpcomingPaymentResponseDTO getUpcomingPayments(String partyId) {
            UpcomingPaymentResponseDTO response = new UpcomingPaymentResponseDTO();

        	Optional<PartySubscriptionPlan> partySubscriptionPlan = partySubscriptionPlanRepository.findByPartyId(partyId);

            if (partySubscriptionPlan.isEmpty()) {
                response.setStatus(false);
                response.setErrorMessage("No subscription found for this party.");
                return response;
            }

            String customerId = partySubscriptionPlan.get().getUsaUserCustomerId();

            if (customerId == null) {
                response.setStatus(false);
                response.setErrorMessage("Invalid subscription details.");
                return response;
            }

            try {
                // Fetch upcoming payment details directly inside this method
                Map<String, Object> retrieveParams = new HashMap<>();
                retrieveParams.put("expand", Collections.singletonList("subscriptions"));

                Customer customer = Customer.retrieve(customerId, retrieveParams, null);
                List<Subscription> subscriptions = customer.getSubscriptions().getData();

                List<UpcomingPaymentDTO> upcomingPayments = new ArrayList<>();

                for (Subscription sub : subscriptions) {
                        UpcomingPaymentDTO paymentDTO = new UpcomingPaymentDTO();
                        paymentDTO.setNextSchedule(sub.getCurrentPeriodEnd());
                        paymentDTO.setQuantity(sub.getItems().getData().get(0).getQuantity());
                        paymentDTO.setInterval(sub.getItems().getData().get(0).getPlan().getInterval());

                        upcomingPayments.add(paymentDTO);
                }

                response.setUpcomingPayments(upcomingPayments);
                response.setStatus(true);
            } catch (Exception e) {
                response.setStatus(false);
                response.setErrorMessage(e.getMessage());
            }

            return response;
        }
        
        

    	public Page<ListSubscriptionUsersDTO> getAllSubscriptionUserList(String partyId, Pageable pageable) {
    	    String dateFormat = commonService.getDateFormatByPartyId(partyId);  
    	    return userSubscriptionRepository.findAllSubscriptionUsers(partyId, pageable)
    	            .map(obj -> mapToSubscriptionUserDTO(obj, dateFormat));
    	}
    	
    	private ListSubscriptionUsersDTO mapToSubscriptionUserDTO(Object[] obj, String dateFormat) {
    	    String partyId = Utils.isEmpty(obj[0]) ? null : obj[0].toString();
    		String name = Utils.isEmpty(obj[1]) ? null : obj[1].toString();
    	    String email = Utils.isEmpty(obj[2]) ? null : obj[2].toString();
    	    String createdOn = Utils.isEmpty(obj[3]) 
    	            ? null 
    	            : Utils.convertDateToUserFormat(obj[3].toString(), dateFormat, String.class);
    	    return new ListSubscriptionUsersDTO(partyId, name, email, createdOn);
    	}
    	
    	 public SubscriptionDetailsResponseDTO getSubscriptionDetails(String partyIdFrom) {
    		 SubscriptionPlanDetailsDTO dto = new SubscriptionPlanDetailsDTO();
    		 SubscriptionDetailsResponseDTO response = new SubscriptionDetailsResponseDTO();
    	    	Optional<PartySubscriptionPlan> partySubscriptionPlan = partySubscriptionPlanRepository.findByPartyId(partyIdFrom);	

                String privilegedUser = partySubscriptionPlan.get().getPrivilegedUser();
    	    	
    	     	if ("Y".equals(privilegedUser)) {
    	    	   dto =userSubscriptionRepository.findSubscriptionPlanOldDetails(partyIdFrom);
    	       	} else {

        	       dto =userSubscriptionRepository.findSubscriptionPlanNewDetails(partyIdFrom);

    	       	}
    	    	
    	    	response.setAmount(dto.getAmount());
    	    	response.setPlanInterval(dto.getPlanInterval());
    	    	response.setCurrencySymbol(dto.getCurrencySymbol());
    	        String subscriptionId = partySubscriptionPlan.get().getPaymentSubscriptionId();
    	        Subscription subscription = null;
				try {
					subscription = Subscription.retrieve(subscriptionId);
					response.setPlanName(subscription.getItems().getData().get(0).getPlan().getNickname());
					response.setPlanValidUpto(subscription.getCurrentPeriodEnd());
					response.setSubscribedOn(subscription.getCurrentPeriodStart());
					response.setSubscriptionStatus(partySubscriptionPlan.get().getSubscriptionStatus());
					
				} catch (StripeException e) {
					e.printStackTrace();
				}
    	        return response; 
    	        
    	    }
    	 
    	 
    	    public ResponseEntity<Object> getAllSubscriptionPlans(String partyId) {
    	    	
    	      	Optional<PartySubscriptionPlan> partySubscriptionPlan = partySubscriptionPlanRepository.findByPartyId(partyId);

                String privilegedUser = partySubscriptionPlan.get().getPrivilegedUser();
    	    	/*
    	    	Optional<String> countryData =partyContactMechRepository.findCountryGeoIdByPartyId(partyId);

            	String countryIsoCode = "OTHER"; // Default to OTHER

            	if (countryData.isPresent()) { // Check if value exists
                    String countryGeoId = countryData.get(); // Extract value

                    if (countryGeoId.equals("USA")) {
                        countryIsoCode = "USA";
                    } else if (countryGeoId.equals("IND")) {
                        countryIsoCode = "IND";
                    }
                    else {
                        countryIsoCode = "OTHER";
                    }
                }
            	*/
                
                String countryIsoCode = partyFeaturePriceRepository.findByPartyCountryCode(partyId);
            	
                List<SubscriptionPlanResponseDTO> allPlanDetails;
                if (privilegedUser.equals("Y")) {
                    allPlanDetails = subscriptionPlanRepository.findPlansByGeoCountryId(countryIsoCode);
                } else {
                    allPlanDetails = subscriptionPlanNewRepository.findPlansByGeoCountryId(countryIsoCode);
                }
            	
            	
            	//org name 
            	Optional<PartyGroup> orgNameData =partyGroupRepository.findById(partyId);
            	
            	String userLoginId = userLoginRepository.findOnlyUserLoginId(partyId);
            	
            	//person
            	Optional<Person> person = personRepository.findById(partyId);
            	
            	//user count
            	String userCount = partyFeaturePriceRepository.countByPartyIdFrom(partyId);
            	
				return ResponseEntity.ok(
						SubscriptionUpgradePlanDetailsResponseDTO
		            	.builder()
		            	.orgName(orgNameData.get().getGroupName())
		            	.orgDoctorName(person.get().getFirstName()+" "+person.get().getLastName())
		            	.orgUserCount(userCount)
		            	.email(userLoginId)
		            	.allPlanList(allPlanDetails).build()
						);
    	       
    	    }
    	    
             public SubscriptionPlanDetailsDTO getSubscriptionPlanDetails(String partyId) {
        		 SubscriptionPlanDetailsDTO dto = new SubscriptionPlanDetailsDTO();

        	    	Optional<PartySubscriptionPlan> partySubscriptionPlan = partySubscriptionPlanRepository.findByPartyId(partyId);	

                    String privilegedUser = partySubscriptionPlan.get().getPrivilegedUser();
        	    	
        	     	if ("Y".equals(privilegedUser)) {
        	    	   dto =userSubscriptionRepository.findSubscriptionPlanOldDetails(partyId);
        	       	} else {

            	       dto =userSubscriptionRepository.findSubscriptionPlanNewDetails(partyId);

        	       	}
            	 
	         return dto;
            }
    	 
    	    @Transactional
    	    public EditCardResponseDTO editCardDetails(EditCardRequestDTO requestDTO) {
    	    	EditCardResponseDTO response = new EditCardResponseDTO();
    	        try {
    	            String partyId = requestDTO.getPartyId();
    	            String tokenId = requestDTO.getTokenId();
    	            
    	            Optional<PartySubscriptionPlan> partySubscriptionPlan = partySubscriptionPlanRepository.findByPartyId(partyId);
    	            if (!partySubscriptionPlan.isPresent()) {
    	                response.setStatus(false);
    	                response.setErrmsg("Subscription not found.");
    	                return response;
    	            }

    	            PartySubscriptionPlan subscription = partySubscriptionPlan.get();
    	            String customerId = subscription.getUsaUserCustomerId();

    	            // Retrieve Customer from Stripe
    	            Map<String, Object> retrieveParams = new HashMap<>();
    	            retrieveParams.put("expand", List.of("sources"));
    	            Customer customer = Customer.retrieve(customerId, retrieveParams, null);

    	            if (customer == null) {
    	                response.setStatus(false);
    	                response.setErrmsg("Customer not found in Stripe.");
    	                return response;
    	            }

    	            // Update payment method
    	            String updatedCardId;
    	            if (requestDTO.isPlanChange()) {
    	                PaymentSourceCollectionCreateParams params = 
    	                    PaymentSourceCollectionCreateParams.builder()
    	                        .setSource(tokenId)
    	                        .addExpand("sources")
    	                        .build();
    	                PaymentSource source = customer.getSources().create(params);

    	                CustomerUpdateParams updateParams = 
    	                    CustomerUpdateParams.builder()
    	                        .setDefaultSource(source.getId())
    	                        .addExpand("sources")
    	                        .build();
    	                customer = customer.update(updateParams);
    	                updatedCardId = customer.getDefaultSource();
    	            } else {
    	                Map<String, Object> updateParams = new HashMap<>();
    	                updateParams.put("source", tokenId);
    	                updateParams.put("expand", List.of("sources"));
    	                customer = customer.update(updateParams);

    	                updatedCardId = customer.getDefaultSource();
    	            }

    	            // Update Database
    	            subscription.setUsaUserCardId(updatedCardId);
    	            partySubscriptionPlanRepository.save(subscription);
    	            
    	            //Audit Log
			        String loginUserName = commonService.getFullNameByPartyId(partyId); 
				    String description =    loginUserName + " edited card details.";
			        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Update", partyId,null, description);

    	            response.setStatus(true);
    	            response.setData(subscription);
    	        } catch (Exception e) {
//    	            response.setStatus(false);
//    	            response.setErrmsg(e.getMessage());
    	        	throw new GlobalException(e.getMessage());
    	        }
    	        return response;
    	    }
    	    
    	    
    	    
    	    public RegisteredCardResponseDTO getRegisteredCardDetails(RegisteredCardRequestDTO requestDto) {
    	        RegisteredCardResponseDTO response = new RegisteredCardResponseDTO();
    	        Optional<PartySubscriptionPlan> subscriptionPlanOpt = partySubscriptionPlanRepository.findByPartyId(requestDto.getPartyId());

    	        if (!subscriptionPlanOpt.isPresent()) {
    	            response.setStatus(false);
    	            response.setErrorMessage("No subscription found for the given party ID");
    	            return response;
    	        }

    	        PartySubscriptionPlan subscriptionPlan = subscriptionPlanOpt.get();
    	        String customerId = subscriptionPlan.getUsaUserCustomerId();
    	        String cardId = subscriptionPlan.getUsaUserCardId();

    	        try {
    	        	   Map<String, Object> retrieveParams = new HashMap<>();
       	            retrieveParams.put("expand", List.of("sources"));
       	            Customer customer = Customer.retrieve(customerId, retrieveParams, null);

    	            if (customer.getDefaultSource() != null && customer.getDefaultSource().equals(cardId)) {
    	                Card source = (Card) customer.getSources().retrieve(cardId);
    	                response.setBrand(source.getBrand());
    	                response.setLast4(source.getLast4());
    	                response.setExpMonth(source.getExpMonth());
    	                response.setExpYear(source.getExpYear());
    	                response.setCheckStatus("matched");
    	            } else {
    	                response.setCheckStatus("unMatched");
    	            }
    	            response.setCustomerId(customerId);
    	            response.setStatus(true);
    	        } catch (StripeException e) {
    	            response.setStatus(false);
    	            response.setErrorMessage(e.getMessage());
    	        }
    	        return response;
    	    }
    	    
    	    public PaymentResponseDTO createPaymentIntent(PaymentRequestDTO requestDTO) {
    	        try {
    	            long amountInCents = requestDTO.getAmount() * 100; // Convert to cents

    	            // Create Payment Intent Parameters
    	            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
    	                    .setAmount(amountInCents)
    	                    .setCurrency("usd")
    	                    .setCustomer(requestDTO.getCustomer())
    	                    .setSetupFutureUsage(PaymentIntentCreateParams.SetupFutureUsage.OFF_SESSION)
    	                    .setCaptureMethod(PaymentIntentCreateParams.CaptureMethod.MANUAL)
    	                    .build();

    	            // Create Payment Intent
    	            PaymentIntent paymentIntent = PaymentIntent.create(params);

    	            // Fetch Payment Methods for the Customer
    	            PaymentMethodListParams paymentMethodParams = PaymentMethodListParams.builder()
    	                    .setCustomer(requestDTO.getCustomer())
    	                    .setType(PaymentMethodListParams.Type.CARD)
    	                    .build();

    	            PaymentMethodCollection paymentMethods = PaymentMethod.list(paymentMethodParams);

    	            // Extract Payment Method ID
    	            String paymentMethodId = (paymentMethods != null && !paymentMethods.getData().isEmpty())
    	                    ? paymentMethods.getData().get(0).getId()
    	                    : "";
    	            
    	            if (!paymentMethodId.isEmpty()) {
    	                PaymentMethod paymentMethod = PaymentMethod.retrieve(paymentMethodId);
    	                paymentMethod.attach(PaymentMethodAttachParams.builder()
    	                    .setCustomer(requestDTO.getCustomer())
    	                    .build());
    	            }


    	            return new PaymentResponseDTO(true, paymentIntent.getClientSecret(), paymentIntent.getId(), paymentMethodId, null);
    	        } catch (Exception e) {
    	            return new PaymentResponseDTO(false, null, null, null, e.getMessage());
    	        }
    	    }
    	    
    	    @Transactional
    	    public String checkStripeSubscriptionStatus(String partyId) {
    	        String subscriptionStatus = "";
    	            // Fetch party subscription details
    	            Optional<PartySubscriptionPlan> partySubscriptionOpt = partySubscriptionPlanRepository.findByPartyId(partyId);

    	            if (partySubscriptionOpt.isPresent()) {
    	                PartySubscriptionPlan partySubscription = partySubscriptionOpt.get();
	                    String subscriptionId = partySubscription.getPaymentSubscriptionId();
	                    String cardId = partySubscription.getUsaUserCardId();
	
	                        long currentTime = System.currentTimeMillis() / 1000L;
	
	                        // Retrieve subscription details from Stripe
	                        Subscription subscription;
							try {
								subscription = Subscription.retrieve(subscriptionId);
								long currentSubCycleEnd = subscription.getCurrentPeriodEnd();
		                        subscriptionStatus = subscription.getStatus();
		                            partySubscription.setCurrentCycleEnd(currentSubCycleEnd);
		                            partySubscription.setSubscriptionStatus(subscriptionStatus);
		                            partySubscriptionPlanRepository.save(partySubscription);

		                            // Update SMS count - wrapped in try-catch to never block sign-in
		                            try {
		                                commonService.updateSmsCount(currentTime, currentSubCycleEnd, partyId);
		                            } catch (Exception e) {
		                                // Log but don't fail sign-in - SMS limit tracking is non-critical
		                                log.error("Failed to update SMS count for partyId: {}. Sign-in will proceed. Error: {}",
		                                         partyId, e.getMessage(), e);
		                            }

							} catch (StripeException e) {
								throw new GlobalException(e.getMessage());
							}
	                        
	                         
	                    }

    	        return subscriptionStatus;
    	    }
    	    
    		
	public ResponseEntity<Map<String, Object>> getPlanLimitByPlanName(String partyId, String planName) {
	    String parentId = commonService.getParentIdByPartyId(partyId);
	    Long totalFileSizeInBytes = hospitalStorageRepository.fetchTotalHospitalFileSize(parentId);
	    totalFileSizeInBytes = (totalFileSizeInBytes != null) ? totalFileSizeInBytes : 0L;
	    // Convert total file size to GB
	    double totalConsumptionGB = totalFileSizeInBytes / (1024.0 * 1024.0 * 1024.0);
	    // Plan limit in MB
	    Integer planLimitMB = hospitalStorageRepository.findPlanLimitByPlanName(planName.toUpperCase());
	    // Convert plan limit to GB
	    double planLimitGB = planLimitMB / 1024.0;
	    boolean isExceeded = totalConsumptionGB >= planLimitGB;

	    return ResponseEntity.ok(Map.of("isExceededLimit", isExceeded));
	}
	
	
	private String getSubscriptionPlanId(String privilegedUser, String countryIsoCode, String plan) {
		
		
   	 String subscriptionPlanId = null;
 	
   	if ("Y".equals(privilegedUser)) {
   	    Optional<SubscriptionPlan> planOpt = subscriptionPlanRepository.findByPlanNameAndGeoCountryId(plan, countryIsoCode);
   	     subscriptionPlanId = planOpt
   	        .map(SubscriptionPlan::getSubscriptionPlanId)
   	        .orElseThrow(() -> new RuntimeException("Plan not found"));

   	} else {
   	    Optional<SubscriptionPlanNew> planOpt = subscriptionPlanNewRepository.findByPlanNameAndGeoCountryId(plan, countryIsoCode);
   	    subscriptionPlanId = planOpt
   	        .map(SubscriptionPlanNew::getSubscriptionPlanId)
   	        .orElseThrow(() -> new RuntimeException("Plan not found"));

   	}
   	
   	return subscriptionPlanId;
	}
	
}