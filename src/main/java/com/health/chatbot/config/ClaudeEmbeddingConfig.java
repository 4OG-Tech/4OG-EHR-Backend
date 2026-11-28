package com.health.chatbot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClaudeEmbeddingConfig {
    
    @Value("${claude.api.key}")
    private String claudeApiKey;
    
    @Value("${claude.embedding.model:claude-3-haiku-20240307}")
    private String embeddingModel;
    
    public String getClaudeApiKey() {
        return claudeApiKey;
    }
    
    public String getEmbeddingModel() {
        return embeddingModel;
    }
}