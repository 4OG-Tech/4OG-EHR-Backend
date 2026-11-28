package com.health.chatbot.model;

import java.util.Map;

public class Question {
    private String id;
    private String category;
    private String title;
    private String content;
    private Map<String, Object> metadata;
    
    // For backward compatibility with old FAQ format
    private String question;
    private String answer;
    private String source;
    
    public Question() {
    }
    
    public Question(String id, String category, String title, String content, Map<String, Object> metadata, 
                    String question, String answer, String source) {
        this.id = id;
        this.category = category;
        this.title = title;
        this.content = content;
        this.metadata = metadata;
        this.question = question;
        this.answer = answer;
        this.source = source;
    }
    
    // Standard getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    
    // Special getters that handle both formats
    public String getQuestion() {
        return question != null ? question : (title != null ? title : "");
    }
    
    public void setQuestion(String question) {
        this.question = question;
    }
    
    public String getAnswer() {
        return answer != null ? answer : (content != null ? content : "");
    }
    
    public void setAnswer(String answer) {
        this.answer = answer;
    }
}