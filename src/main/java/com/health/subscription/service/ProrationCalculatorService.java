package com.health.subscription.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import com.health.model.entity.PartySubscriptionPlan;
import com.health.subscription.dto.ProrationRequestDto;
import com.health.subscription.dto.ProrationResponseDto;
import com.health.subscription.repository.PartySubscriptionPlanRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.Invoice;
import com.stripe.model.InvoiceItem;
import com.stripe.model.Subscription;

@Service
public class ProrationCalculatorService {


    private final PartySubscriptionPlanRepository partySubscriptionPlanRepository;

    public ProrationCalculatorService(PartySubscriptionPlanRepository partySubscriptionPlanRepository) {
        this.partySubscriptionPlanRepository = partySubscriptionPlanRepository;
    }

    public ProrationResponseDto calculateProration(ProrationRequestDto prorationData) {
        ProrationResponseDto response = new ProrationResponseDto();
        try {
            // Extract data from DTO
            String customerId = prorationData.getCustomerId();
            long currentPeriodStart = prorationData.getCurrentPeriodStart();
            long currentPeriodEnd = prorationData.getCurrentPeriodEnd();
            long currentProrationDate = prorationData.getCurrentProrationDate();
            String interval = prorationData.getInterval();
            int planAmount = prorationData.getAmount();

            // Calculate remaining and total days in the cycle
            long remainingDays = ChronoUnit.DAYS.between(
                    Instant.ofEpochSecond(currentProrationDate).atZone(ZoneOffset.UTC).toLocalDate(),
                    Instant.ofEpochSecond(currentPeriodEnd).atZone(ZoneOffset.UTC).toLocalDate()
            );

            long totalCycleDays = ChronoUnit.DAYS.between(
                    Instant.ofEpochSecond(currentPeriodStart).atZone(ZoneOffset.UTC).toLocalDate(),
                    Instant.ofEpochSecond(currentPeriodEnd).atZone(ZoneOffset.UTC).toLocalDate()
            );

            // Calculate proration amount (convert to cents)
            int proratedAmount = (int) ((remainingDays * (double) planAmount / totalCycleDays) * 100);
            int prorateDays = (int) remainingDays;

            // Create invoice item
            Map<String, Object> invoiceItemParams = new HashMap<>();
            invoiceItemParams.put("amount", proratedAmount);
            invoiceItemParams.put("currency", "usd");
            invoiceItemParams.put("customer", customerId);
//            invoiceItemParams.put("plan", plan);
            invoiceItemParams.put("description", "Partial " + interval + " subscription fee for " + prorateDays + " day(s).");
            InvoiceItem.create(invoiceItemParams);

            // Create invoice
            Map<String, Object> invoiceParams = new HashMap<>();
            invoiceParams.put("customer", customerId);
            invoiceParams.put("auto_advance", true);
            Invoice.create(invoiceParams);

            response.setStatus(true);
        } catch (StripeException e) {
            response.setStatus(false);
            response.setErrorMessage("Stripe error: " + e.getMessage());
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorMessage("Error: " + e.getMessage());
        }

        return response;
    }

    public Map<String, Object> storeCreditCustomer(String customerId, String subscriptionId, boolean isSuccess, String partyId, String countryCode) {
        Map<String, Object> result = new HashMap<>();


        try {
            Subscription oldSub = Subscription.retrieve(subscriptionId);
            long currentProrationDate = System.currentTimeMillis() / 1000L;
            String selectPremiumPlans = oldSub.getItems().getData().get(0).getPlan().getNickname();
            String countryCodeIso = countryCode;

            if (isSuccess) {
                Customer customer = Customer.retrieve(customerId);
                Optional<PartySubscriptionPlan> partySubscriptionOpt = partySubscriptionPlanRepository.findByPartyId(partyId);

                if (partySubscriptionOpt.isPresent()) {
                    PartySubscriptionPlan partySubscriptionPlan = partySubscriptionOpt.get();
                    long trialEnd = partySubscriptionPlan.getFromDate();
                    int creditAmount = setProrationData(currentProrationDate, oldSub, customer, selectPremiumPlans, countryCodeIso);

                    if (currentProrationDate < trialEnd) {
                        setStoreCredit(creditAmount, customer, oldSub.getCurrency());
                    } else {
                        setStoreCredit(creditAmount, customer, oldSub.getCurrency());
                    }
                }
            }
        } catch (StripeException e) {
            e.printStackTrace();
        }
        return result;
    }

    public Map<String, Object> storeCreditCustomerRemove(String customerId, String subscriptionId, boolean isSuccess, String partyId, String countryCode) {
        Map<String, Object> result = new HashMap<>();


        try {
            Subscription oldSub = Subscription.retrieve(subscriptionId);
            long currentProrationDate = System.currentTimeMillis() / 1000L;
            String selectPremiumPlans = oldSub.getItems().getData().get(0).getPlan().getNickname();
            String countryCodeIso = countryCode;

            if (isSuccess) {
                Customer customer = Customer.retrieve(customerId);
                Optional<PartySubscriptionPlan> partySubscriptionOpt = partySubscriptionPlanRepository.findByPartyId(partyId);

                if (partySubscriptionOpt.isPresent()) {
                    PartySubscriptionPlan partySubscription = partySubscriptionOpt.get();
                    long trialEnd = partySubscription.getFromDate();
                    int creditAmount = setProrationData(currentProrationDate, oldSub, customer, selectPremiumPlans, countryCodeIso);

                    if (currentProrationDate >= trialEnd) {
                        setStoreCreditRemove(creditAmount, customer, oldSub.getCurrency());
                    }
                }
            }
        } catch (StripeException e) {
            e.printStackTrace();
        }
        return result;
    }

    public int setProrationData(long currentProrationDate, Subscription subCreated, Customer customer, String planName, String country) {
        Map<String, Object> prorationData = new HashMap<>();
        
        
        
        // Set basic proration details
        prorationData.put("currentProrationDate",currentProrationDate );
        prorationData.put("getCurrentPeriodStart", subCreated.getCurrentPeriodStart());
        prorationData.put("getCurrentPeriodEnd", subCreated.getCurrentPeriodEnd());
        prorationData.put("trialEnd", subCreated.getTrialEnd());

        // Determine the plan interval & quantity
//        SubscriptionItem planItem = subCreated.getItems().getData().stream()
//                .filter(item -> item.getPlan() != null && item.getPlan().getId().equals(planName))
//                .findFirst()
//                .orElse(null);

        if (subCreated.getItems().getData().get(0).getPlan() != null) {
            prorationData.put("interval", subCreated.getItems().getData().get(0).getPlan().getInterval());
            prorationData.put("prorateQuantity", subCreated.getItems().getData().get(0).getQuantity());
        }

        // Get pricing based on country and plan
        int planAmount = getPlanAmount(country, planName);
        prorationData.put("amount", planAmount);

        // Call a method to compute final balance (assuming calculateBalance() is implemented)
        return calculateBalance(prorationData);
    }

    private int getPlanAmount(String country, String plan) {
        Map<String, Map<String, Integer>> pricing = new HashMap<>();

//        pricing.put("IN", Map.of(
//            "Premium Monthly", 1599, "Basic Monthly", 799, "Enterprise Monthly", 2000,
//            "Premium Yearly", 15990, "Enterprise Yearly", 20000, "Basic Yearly", 7990
//        ));

//        pricing.put("SA", Map.of(
//            "Premium Monthly", 55, "Basic Monthly", 19, "Enterprise Monthly", 70,
//            "Premium Yearly", 550, "Enterprise Yearly", 700, "Basic Yearly", 190
//        ));

        // USA Pricing
        pricing.put("USA", Map.of(
            "Enterprise Monthly", 117, "Basic Monthly", 27, "Premium Monthly", 63,
            "Premium Monthly Plus", 99, "Basic Yearly", 270, "Premium Yearly", 630,
            "Enterprise Yearly", 1170
        ));

        // Other Countries Pricing
        pricing.put("OTHERS", Map.of(
            "Basic Monthly", 18, "Premium Monthly", 36, "Enterprise Monthly", 54,
            "Basic Yearly", 180, "Premium Yearly", 360, "Enterprise Yearly", 540
        ));

        return pricing.getOrDefault(country, pricing.get("OTHERS")).getOrDefault(plan, 0);
    }

    public int calculateBalance(Map<String, Object> prorationData) {
        try {
            long currentProrationDate = Long.parseLong(prorationData.get("currentProrationDate").toString());
            long getCurrentPeriodStart = Long.parseLong(prorationData.get("getCurrentPeriodStart").toString());
            long getCurrentPeriodEnd = Long.parseLong(prorationData.get("getCurrentPeriodEnd").toString());
            long trialEnd = Long.parseLong(prorationData.get("trialEnd").toString());

            int planAmount = Integer.parseInt(prorationData.get("amount").toString());
            int prorateQuantity = Integer.parseInt(prorationData.get("prorateQuantity").toString());

            // Convert timestamps to LocalDate
            LocalDate currentDay = convertToLocalDate(currentProrationDate);
            LocalDate cycleStart = convertToLocalDate(getCurrentPeriodStart);
            LocalDate cycleEnd = convertToLocalDate(getCurrentPeriodEnd);
            LocalDate trialEndDate = convertToLocalDate(trialEnd);

            // Calculate days difference
            long daysBetween = ChronoUnit.DAYS.between(currentDay, trialEndDate);
            long cycleDays = ChronoUnit.DAYS.between(cycleStart, cycleEnd);
            
            // Avoid division by zero
            if (cycleDays == 0) {
                cycleDays = 1;
            }

            int dollarAmount = (int) ((daysBetween * (double) planAmount / cycleDays) * 100);

            return prorateQuantity * dollarAmount;
        } catch (Exception e) {
            e.printStackTrace();  // This prints the full error stack trace
            return 0;
        }

    }

    private LocalDate convertToLocalDate(long timestamp) {
        return Instant.ofEpochSecond(timestamp)
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private void setStoreCredit(int creditAmount, Customer customer, String currency) throws StripeException {
        Map<String, Object> balanceParams = new HashMap<>();
        balanceParams.put("amount", -creditAmount * 100); // Convert to cents
        balanceParams.put("currency", currency);
        balanceParams.put("description", "Store Credit Adjustment");

        customer.balanceTransactions().create(balanceParams);
    }

    private void setStoreCreditRemove(int creditAmount, Customer customer, String currency) throws StripeException {
        Map<String, Object> balanceParams = new HashMap<>();
        balanceParams.put("amount", creditAmount * 100); // Convert to cents
        balanceParams.put("currency", currency);
        balanceParams.put("description", "Store Credit Removal");

        customer.balanceTransactions().create(balanceParams);
    }
}
