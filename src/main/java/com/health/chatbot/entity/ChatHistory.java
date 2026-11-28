package com.health.chatbot.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a chat history message in the system.
 * This is different from ChatMessage and provides a simpler structure for history tracking.
 */
@Entity
@Table(name = "chat_history", indexes = {
    @Index(name = "idx_user_timestamp", columnList = "user_id, timestamp DESC"),
    @Index(name = "idx_session_timestamp", columnList = "session_id, timestamp")
})
public class ChatHistory {
    
    @Id
    @Column(name = "id", length = 36)
    private String id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private ChatUser user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private ChatSession session;
    
    @Column(name = "message", columnDefinition = "TEXT", nullable = false)
    private String message;
    
    @Column(name = "is_user_message", nullable = false)
    private boolean isUserMessage;
    
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    @Column(name = "search_mode", length = 50)
    private String searchMode;
    
    @Column(name = "category", length = 100)
    private String category;
    
    // Constructors
    public ChatHistory() {
    }
    
    public ChatHistory(String id, ChatUser user, ChatSession session, String message, 
                      boolean isUserMessage, LocalDateTime timestamp) {
        this.id = id;
        this.user = user;
        this.session = session;
        this.message = message;
        this.isUserMessage = isUserMessage;
        this.timestamp = timestamp;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public ChatUser getUser() {
        return user;
    }
    
    public void setUser(ChatUser user) {
        this.user = user;
    }
    
    public ChatSession getSession() {
        return session;
    }
    
    public void setSession(ChatSession session) {
        this.session = session;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public boolean isUserMessage() {
        return isUserMessage;
    }
    
    public void setUserMessage(boolean userMessage) {
        isUserMessage = userMessage;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getSearchMode() {
        return searchMode;
    }
    
    public void setSearchMode(String searchMode) {
        this.searchMode = searchMode;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    @Override
    public String toString() {
        return "ChatHistory{" +
                "id='" + id + '\'' +
                ", userId='" + (user != null ? user.getUserId() : null) + '\'' +
                ", sessionId='" + (session != null ? session.getSessionId() : null) + '\'' +
                ", isUserMessage=" + isUserMessage +
                ", timestamp=" + timestamp +
                ", category='" + category + '\'' +
                '}';
    }
}