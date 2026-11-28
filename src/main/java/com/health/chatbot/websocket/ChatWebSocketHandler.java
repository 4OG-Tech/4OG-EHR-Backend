package com.health.chatbot.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.chatbot.service.UserActivityService;
import com.health.chatbot.service.SmartQuestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.Map;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler implements WebSocketHandler, UserActivityService.UserActivityListener {
    
    private static final Logger log = LoggerFactory.getLogger(ChatWebSocketHandler.class);
    private final Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final UserActivityService userActivityService;
    private final SmartQuestionService smartQuestionService;
    
    public ChatWebSocketHandler(UserActivityService userActivityService, SmartQuestionService smartQuestionService) {
        this.userActivityService = userActivityService;
        this.smartQuestionService = smartQuestionService;
        this.userActivityService.addListener(this);
    }
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userId = extractUserId(session);
        userSessions.put(userId, session);
        userActivityService.updateUserActivity(userId);
        log.info("WebSocket connection established for user: {}", userId);
    }
    
    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        String userId = extractUserId(session);
        userActivityService.updateUserActivity(userId);
        
        if (message instanceof TextMessage) {
            String payload = ((TextMessage) message).getPayload();
            log.debug("Received message from user {}: {}", userId, payload);
            
            // Send JSON response instead of plain text
            Map<String, Object> response = Map.of(
                "type", "activity_ack",
                "message", "Activity recorded",
                "timestamp", System.currentTimeMillis()
            );
            
            String jsonResponse = objectMapper.writeValueAsString(response);
            session.sendMessage(new TextMessage(jsonResponse));
        }
    }
    
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        String userId = extractUserId(session);
        log.error("WebSocket transport error for user {}", userId, exception);
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        String userId = extractUserId(session);
        userSessions.remove(userId);
        log.info("WebSocket connection closed for user: {}", userId);
    }
    
    @Override
    public boolean supportsPartialMessages() {
        return false;
    }
    
    @Override
    public void onUserIdleDetected(String userId, String lastQuery, String conversationHistory) {
        // This method is deprecated - new flow uses onNotesCreatedShowRating
        log.info("Legacy onUserIdleDetected called for user: {} - redirecting to new notes-first flow", userId);
        onNotesCreatedShowRating(userId, lastQuery, conversationHistory);
    }
    
    @Override
    public void onNotesCreatedShowRating(String userId, String lastQuery, String conversationHistory) {
        try {
            // Generate rating prompt for idle users (after notes have been created)
            String ratingPrompt = smartQuestionService.getRatingPrompt();
            
            log.info("Generated rating prompt for idle user: {} (after notes creation) - Prompt: {}", 
                userId, ratingPrompt);
            
            WebSocketSession session = userSessions.get(userId);
            if (session != null && session.isOpen()) {
                Map<String, Object> idleMessage = Map.of(
                    "type", "rating_prompt",
                    "message", ratingPrompt,
                    "ratingOptions", List.of(1, 2, 3, 4, 5),
                    "lastQuery", lastQuery != null ? lastQuery : "",
                    "notesCreated", true, // Indicate that notes were created first
                    "timestamp", System.currentTimeMillis()
                );
                
                String jsonMessage = objectMapper.writeValueAsString(idleMessage);
                session.sendMessage(new TextMessage(jsonMessage));
                
                log.info("Sent rating prompt to user: {} via WebSocket (after notes creation)", userId);
            } else {
                log.warn("No active WebSocket session for user: {} - Rating prompt generated but not sent: {}", userId, ratingPrompt);
            }
        } catch (Exception e) {
            log.error("Error processing rating prompt after notes creation for user {}", userId, e);
        }
    }
    
    public void sendFeedbackPrompt(String userId, String sessionId) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                Map<String, Object> feedbackMessage = Map.of(
                    "type", "feedback_prompt",
                    "message", "Was this answer helpful?",
                    "sessionId", sessionId,
                    "timestamp", System.currentTimeMillis()
                );
                
                String jsonMessage = objectMapper.writeValueAsString(feedbackMessage);
                session.sendMessage(new TextMessage(jsonMessage));
                
                log.info("Sent feedback prompt to user: {} for session: {}", userId, sessionId);
            } catch (IOException e) {
                log.error("Failed to send feedback prompt to user {}", userId, e);
            }
        }
    }
    
    /**
     * Send immediate sales follow-up question after a sales query
     */
    public void sendImmediateSalesQuestion(String userId, String originalQuery) {
        try {
            // Generate a sales follow-up question
            String salesQuestion = smartQuestionService.generateSmartQuestion(originalQuery, originalQuery);
            
            log.info("Sending immediate sales follow-up to user: {} - Question: {}", userId, salesQuestion);
            
            WebSocketSession session = userSessions.get(userId);
            if (session != null && session.isOpen()) {
                Map<String, Object> salesMessage = Map.of(
                    "type", "sales_followup",
                    "message", salesQuestion,
                    "originalQuery", originalQuery,
                    "timestamp", System.currentTimeMillis()
                );
                
                String jsonMessage = objectMapper.writeValueAsString(salesMessage);
                session.sendMessage(new TextMessage(jsonMessage));
                
                log.info("Sent immediate sales follow-up to user: {} via WebSocket", userId);
            } else {
                log.warn("No active WebSocket session for user: {} - Immediate sales question not sent: {}", userId, salesQuestion);
            }
        } catch (Exception e) {
            log.error("Error sending immediate sales question to user {}", userId, e);
        }
    }
    
    private String extractUserId(WebSocketSession session) {
        // Extract user ID from session attributes or generate one
        String userId = (String) session.getAttributes().get("userId");
        if (userId == null) {
            userId = "user_" + session.getId();
            session.getAttributes().put("userId", userId);
        }
        return userId;
    }
    
    /**
     * Get WebSocket session for a user (for external access)
     */
    public WebSocketSession getUserSession(String userId) {
        return userSessions.get(userId);
    }
}