package com.health.external.service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Optional;

import com.health.common.repository.HealthCareSmsCountRepository;
import com.health.constants.AppConstants;
import com.health.exception.SmsSendingException;
import com.health.model.entity.HealthCareSmsCount;
import com.health.util.CurrentUserUtils;

import jakarta.annotation.PostConstruct;

@Service
public class SmsService {

    private final String apiKey;
    private final String baseUrl;
    private static final Logger log = LoggerFactory.getLogger(SmsService.class);
    
    @Autowired
    private HealthCareSmsCountRepository healthCareSmsCountRepository;


    private static final String CHAR_SET = "UTF-8";

    public SmsService(String apiKey, String baseUrl) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
    }
    
    @Value("${spring.profiles.active}")
    private String activeProfile;
    
    private boolean IS_PROD;
    
    @PostConstruct
    public void initUrls() {
        if ("local".equalsIgnoreCase(activeProfile)) {
            IS_PROD = false;
        } else if ("staging".equalsIgnoreCase(activeProfile)) {
            IS_PROD = false;
        } else {
            IS_PROD = true;
        }
    }

    /**
     * Sends an SMS message to a specified phone number based on the country code.
     * Uses different sender IDs and services for India and international numbers.
     * SMS is sent only in a production environment.
     */
    public void sendSms(String countryCode, String primaryPhone, String message, String partyId) throws SmsSendingException {
        try {
            if (IS_PROD) {
                boolean isIndian = "IND".equalsIgnoreCase(countryCode) || "IN".equalsIgnoreCase(countryCode);

                String senderId = isIndian 
                    ? AppConstants.IND_SENDER_ID 
                    : AppConstants.INTERNATIONAL_SENDER_ID;

                String serviceName = isIndian 
                    ? AppConstants.IND_SERVICE_NAME 
                    : AppConstants.INTERNATIONAL_SERVICE_NAME;

                String smsUrl = buildSmsUrl(primaryPhone, message, senderId, serviceName);
                
                log.info("smsUrl : {}", smsUrl);

                String result = sendSmsMessage(smsUrl, partyId);
                

                
                log.info("SMS sent successfully: {}", result);
            }
        } catch (IllegalArgumentException e) {
            log.error("Invalid SMS parameters: {}", e.getMessage(), e);
            throw new SmsSendingException("Invalid SMS parameters for phone: " + primaryPhone, e);
        } catch (IOException e) {
            log.error("Network error while sending SMS: {}", e.getMessage(), e);
            throw new SmsSendingException("SMS sending failed due to network issues for phone: " + primaryPhone, e);
        } catch (SmsSendingException e) {
            log.error("Custom SMS sending failure: {}", e.getMessage(), e);
            throw e; // Re-throw the custom exception without modifying it
        } catch (Exception e) {
            log.error("Unexpected error while sending SMS: {}", e.getMessage(), e);
            throw new SmsSendingException("Unexpected error while sending SMS to: " + primaryPhone, e);
        }
    }



    /**
     * Builds the SMS API URL with properly encoded parameters.
     */
    private String buildSmsUrl(String primaryPhone, String message, String senderId, String serviceName) throws UnsupportedEncodingException {
        String encodedMessage = URLEncoder.encode(message, CHAR_SET).replace("+", "%20");
        return String.format("%s?APIKEY=%s&MobileNo=%s&SenderID=%s&Message=%s&ServiceName=%s",
                baseUrl,
                URLEncoder.encode(apiKey, CHAR_SET),
                URLEncoder.encode(primaryPhone, CHAR_SET),
                URLEncoder.encode(senderId, CHAR_SET),
                encodedMessage,
                URLEncoder.encode(serviceName, CHAR_SET)
        );
    }

    /**
     * Sends an HTTP request to the SMS gateway and returns the result.
     */
    private String sendSmsMessage(String smsUrl, String partyId) throws IOException {
        URL url = new URL(smsUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setDoOutput(true);
        conn.setRequestProperty("Accept-Charset", CHAR_SET);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded;charset=" + CHAR_SET);

        int responseCode = conn.getResponseCode();
        
        log.info("responseCode : {}", responseCode);
        
        
        if (responseCode == HttpURLConnection.HTTP_OK) {
             //Use try-with-resources to automatically close the BufferedReader
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                String line="success";
                StringBuilder responseBody = new StringBuilder();
                while ((line = reader.readLine()) != null) {
                    
                    responseBody.append(line);
                    
                    log.info("SMS Response Body: {}", responseBody.toString());
                    
                    if (line.contains("success")) {
                    	//SMS count update
                        String PartyId = partyId == null ? CurrentUserUtils.getParentId(): partyId;
                    	Optional<HealthCareSmsCount> optionalSMSCount =  healthCareSmsCountRepository.findByPartyIdFrom(PartyId);
                    	if(optionalSMSCount.isPresent()) {
                    		HealthCareSmsCount smsCount = optionalSMSCount.get();
                    		int count = Integer.parseInt(smsCount.getSmsCount() == null ? "0" : smsCount.getSmsCount()) + 1;
                    		smsCount.setSmsCount(Integer.toString(count));
                    		healthCareSmsCountRepository.save(smsCount);
                    	}
                        return "SMS sent successfully";
                    }
                }
            }
        } else {
            return "Failed to send SMS: HTTP " + responseCode;
        }

        return "Failed to send SMS";
    }
}