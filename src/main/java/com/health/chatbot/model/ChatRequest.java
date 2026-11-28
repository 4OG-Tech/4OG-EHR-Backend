package com.health.chatbot.model;

import jakarta.validation.constraints.NotBlank;

public class ChatRequest {
    @NotBlank(message = "Query cannot be empty")
    private String query;
    
    private String category;
    
    private String userId;
    
    private String sessionId;
    
    private String environmentTag; // Environment tag for CRM tagging (test, local, chatbot)
    
    private boolean useContext = true; // Default to using context
    
    public String getQuery() {
        return query;
    }
    
    public void setQuery(String query) {
        this.query = query;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    public String getEnvironmentTag() {
        return environmentTag;
    }
    
    public void setEnvironmentTag(String environmentTag) {
        this.environmentTag = environmentTag;
    }
    
    public boolean isUseContext() {
        return useContext;
    }
    
    public void setUseContext(boolean useContext) {
        this.useContext = useContext;
    }
}