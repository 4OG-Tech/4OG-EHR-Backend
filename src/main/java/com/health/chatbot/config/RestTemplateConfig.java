package com.health.chatbot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration for RestTemplate with optimal timeouts
 * Using simplified configuration for compatibility
 */
@Configuration
public class RestTemplateConfig {
    
    @Value("${claude.api.timeout.connect:5000}")
    private int connectTimeout;
    
    @Value("${claude.api.timeout.read:15000}")
    private int readTimeout;
    
    @Bean("optimizedRestTemplate")
    @Primary
    public RestTemplate optimizedRestTemplate() {
        // Use simplified configuration with extended timeouts for performance
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout); // Configurable connection timeout
        factory.setReadTimeout(readTimeout); // Extended read timeout for Claude API
        return new RestTemplate(factory);
    }
    
    @Bean("simpleRestTemplate")
    public RestTemplate simpleRestTemplate() {
        // Keep simple template for non-critical operations
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000); // 5 seconds connection timeout
        factory.setReadTimeout(10000); // 10 seconds read timeout
        return new RestTemplate(factory);
    }
}