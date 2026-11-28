package com.health.chatbot.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Slf4j
@Configuration
public class IDEConfiguration {
    
    /**
     * IDE-safe ObjectMapper bean to ensure it's always available
     */
    @Bean
    @Primary
    @ConditionalOnProperty(name = "spring.profiles.active", havingValue = "ide", matchIfMissing = false)
    public ObjectMapper objectMapperForIDE() {
        log.info("Creating IDE-safe ObjectMapper bean");
        return new ObjectMapper();
    }
}