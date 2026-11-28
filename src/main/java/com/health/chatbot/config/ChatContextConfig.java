package com.health.chatbot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for chat context settings.
 * This centralizes all conversation context-related configurations.
 */
@Configuration
@ConfigurationProperties(prefix = "chat.context")
public class ChatContextConfig {
    
    /**
     * Whether conversation context is enabled globally
     */
    private boolean enabled = true;
    
    /**
     * Maximum number of previous messages to include in context
     */
    private int maxMessages = 10;
    
    /**
     * Whether to include system/bot messages in context
     */
    private boolean includeSystemMessages = true;
    
    /**
     * Maximum age of messages to include (in minutes)
     */
    private int maxMessageAgeMinutes = 60;
    
    /**
     * Whether to summarize old messages instead of including full text
     */
    private boolean summarizeOldMessages = false;
    
    /**
     * Maximum total context length in characters
     */
    private int maxContextLength = 2000;

    // Getters and Setters
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getMaxMessages() {
        return maxMessages;
    }

    public void setMaxMessages(int maxMessages) {
        this.maxMessages = maxMessages;
    }

    public boolean isIncludeSystemMessages() {
        return includeSystemMessages;
    }

    public void setIncludeSystemMessages(boolean includeSystemMessages) {
        this.includeSystemMessages = includeSystemMessages;
    }

    public int getMaxMessageAgeMinutes() {
        return maxMessageAgeMinutes;
    }

    public void setMaxMessageAgeMinutes(int maxMessageAgeMinutes) {
        this.maxMessageAgeMinutes = maxMessageAgeMinutes;
    }

    public boolean isSummarizeOldMessages() {
        return summarizeOldMessages;
    }

    public void setSummarizeOldMessages(boolean summarizeOldMessages) {
        this.summarizeOldMessages = summarizeOldMessages;
    }

    public int getMaxContextLength() {
        return maxContextLength;
    }

    public void setMaxContextLength(int maxContextLength) {
        this.maxContextLength = maxContextLength;
    }
}