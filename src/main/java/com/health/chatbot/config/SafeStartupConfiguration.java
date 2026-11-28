package com.health.chatbot.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Safe startup configuration for IDE environments
 */
@Slf4j
@Configuration
public class SafeStartupConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate() {
        log.debug("Creating RestTemplate bean with basic configuration");

        try {
            // Configure request factory with timeouts (using simple factory to avoid HttpClient version conflicts)
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            requestFactory.setConnectTimeout(10000);     // 10 second connection timeout
            requestFactory.setReadTimeout(30000);        // 30 second read timeout

            RestTemplate restTemplate = new RestTemplate(requestFactory);

            log.info("RestTemplate configured with basic timeout settings");
            return restTemplate;

        } catch (Exception e) {
            log.warn("Failed to create configured RestTemplate, falling back to default: {}", e.getMessage());
            return new RestTemplate();
        }
    }
}