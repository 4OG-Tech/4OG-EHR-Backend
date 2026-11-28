package com.health.chatbot.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration class for Freshdesk CRM integration
 */
@Slf4j
@Configuration
public class FreshdeskConfig {
    
    @Value("${freshdesk.domain:}")
    private String freshdeskDomain;
    
    @Value("${freshdesk.api.key:}")
    private String apiKey;
    
    @Value("${freshdesk.enabled:false}")
    private boolean freshdeskEnabled;
    
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
    
    /**
     * Log configuration status on startup
     */
    public void logConfigurationStatus() {
        if (freshdeskEnabled) {
            if (!freshdeskDomain.isEmpty() && !apiKey.isEmpty()) {
                log.info("Freshdesk integration is ENABLED and CONFIGURED for domain: {}", freshdeskDomain);
            } else {
                log.warn("Freshdesk integration is ENABLED but NOT PROPERLY CONFIGURED");
                log.warn("Missing configuration - Domain: {}, API Key: {}", 
                        freshdeskDomain.isEmpty() ? "NOT SET" : "SET", 
                        apiKey.isEmpty() ? "NOT SET" : "SET");
            }
        } else {
            log.info("Freshdesk integration is DISABLED");
        }
    }
    
    /**
     * Validate Freshdesk configuration
     * @return true if configuration is valid
     */
    public boolean isValidConfiguration() {
        return freshdeskEnabled && !freshdeskDomain.isEmpty() && !apiKey.isEmpty();
    }
    
    /**
     * Get Freshdesk domain
     * @return domain name
     */
    public String getFreshdeskDomain() {
        return freshdeskDomain;
    }
    
    /**
     * Get API key status (masked for security)
     * @return masked API key status
     */
    public String getApiKeyStatus() {
        if (apiKey.isEmpty()) {
            return "NOT_SET";
        }
        return apiKey.substring(0, Math.min(4, apiKey.length())) + "****";
    }
    
    /**
     * Check if Freshdesk integration is enabled
     * @return true if enabled
     */
    public boolean isFreshdeskEnabled() {
        return freshdeskEnabled;
    }
}