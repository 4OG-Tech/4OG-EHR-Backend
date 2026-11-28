package com.health.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.health.external.service.SmsService;



@Configuration
@ConditionalOnProperty(name = "sms.config.enabled", havingValue = "true", matchIfMissing = true)
public class SmsConfig {

    @Value("${sms.apiKey}")
    private String apiKey;

    @Value("${sms.baseUrl}")
    private String baseUrl;


    @Bean
    public SmsService smsService() {
        return new SmsService(apiKey, baseUrl);
    }	
}
