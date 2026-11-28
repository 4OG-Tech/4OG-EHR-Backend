package com.health.chatbot.model;

import java.util.List;

public class ChatResponse {
    private String message;
    private String query;
    private String answer;
    private String timestamp;
    private List<Question> relatedQuestions;
    private List<String> relatedLinks;
    private boolean found;
    private String category;
    private String sessionId;
    private boolean feedbackRequested;
    private Boolean wasHelpful;
    
    public ChatResponse() {
    }
    
    public ChatResponse(String message, List<Question> relatedQuestions, boolean found, String category) {
        this.message = message;
        this.relatedQuestions = relatedQuestions;
        this.found = found;
        this.category = category;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public List<Question> getRelatedQuestions() {
        return relatedQuestions;
    }
    
    public void setRelatedQuestions(List<Question> relatedQuestions) {
        this.relatedQuestions = relatedQuestions;
    }
    
    public boolean isFound() {
        return found;
    }
    
    public void setFound(boolean found) {
        this.found = found;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getQuery() {
        return query;
    }
    
    public void setQuery(String query) {
        this.query = query;
    }
    
    public String getAnswer() {
        return answer;
    }
    
    public void setAnswer(String answer) {
        this.answer = answer;
    }
    
    public String getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    public boolean isFeedbackRequested() {
        return feedbackRequested;
    }
    
    public void setFeedbackRequested(boolean feedbackRequested) {
        this.feedbackRequested = feedbackRequested;
    }
    
    public Boolean getWasHelpful() {
        return wasHelpful;
    }
    
    public void setWasHelpful(Boolean wasHelpful) {
        this.wasHelpful = wasHelpful;
    }
    
    public List<String> getRelatedLinks() {
        return relatedLinks;
    }
    
    public void setRelatedLinks(List<String> relatedLinks) {
        this.relatedLinks = relatedLinks;
    }
}