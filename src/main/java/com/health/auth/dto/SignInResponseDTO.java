package com.health.auth.dto;

import java.util.List;
import java.util.Map;
import com.google.gson.JsonElement;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SignInResponseDTO {
	
    private String userLoginId;
    private String partyIdFrom;
    private String partyIdTo;
    private String firstName;
    private String lastName;
    private String accountStatus;
    private String subscriptionStatus;
    private String message;
    private String role;
    private String plan;
    private String subscriptionExpiryDate;
    private String gracePeriodEndDate;
    private JsonElement token;
    private Map<String, String> userSettings;
    private List<String> privileges;
    private String countryCode;
    private String isBrandLogoEnabled;
    private boolean termsAndPolicy;

}
