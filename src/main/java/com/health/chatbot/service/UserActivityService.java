package com.health.chatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.annotation.PreDestroy;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

import com.health.chatbot.entity.ChatHistory;
import com.health.chatbot.entity.ChatUser;

@Service
public class UserActivityService {
    
    private static final Logger log = LoggerFactory.getLogger(UserActivityService.class);
    private static final int IDLE_TIMEOUT_MINUTES = 10;
    
    private final Map<String, LocalDateTime> userLastActivity = new ConcurrentHashMap<>();
    private final Map<String, Boolean> userPromptSent = new ConcurrentHashMap<>();
    private final Map<String, Boolean> userHasAskedQuestion = new ConcurrentHashMap<>();
    private final Map<String, Boolean> idlePromptAlreadyShown = new ConcurrentHashMap<>();
    private final Map<String, Boolean> userHasRated = new ConcurrentHashMap<>();
    private final Map<String, ScheduledFuture<?>> userIdleTimers = new ConcurrentHashMap<>();
    private final Map<String, String> userLastQuery = new ConcurrentHashMap<>();
    private final Map<String, StringBuilder> userConversationHistory = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);
    private final List<UserActivityListener> listeners = new ArrayList<>();
    
    // @Autowired
    // private FreshdeskService freshdeskService; // DISABLED - replaced with email notifications
    
    @Autowired
    private ChatHistoryService chatHistoryService;
    
    @Autowired
    private EmailService emailService;
    
    public interface UserActivityListener {
        void onUserIdleDetected(String userId, String lastQuery, String conversationHistory);
        void onNotesCreatedShowRating(String userId, String lastQuery, String conversationHistory);
    }
    
    public void addListener(UserActivityListener listener) {
        listeners.add(listener);
    }
    
    public void updateUserActivity(String userId) {
        userLastActivity.put(userId, LocalDateTime.now());
        userPromptSent.put(userId, false);
        
        // Cancel any existing timer for this user
        ScheduledFuture<?> existingTimer = userIdleTimers.get(userId);
        if (existingTimer != null && !existingTimer.isDone()) {
            existingTimer.cancel(false);
        }
        
        // Schedule a new timer for exactly 3 minutes
        ScheduledFuture<?> newTimer = scheduler.schedule(() -> {
            handleUserIdle(userId);
        }, IDLE_TIMEOUT_MINUTES, TimeUnit.MINUTES);
        
        userIdleTimers.put(userId, newTimer);
        log.debug("Updated activity for user: {} - new idle timer set for {} minutes", userId, IDLE_TIMEOUT_MINUTES);
    }
    
    private void handleUserIdle(String userId) {
        Boolean promptSent = userPromptSent.get(userId);
        Boolean hasAskedQuestion = userHasAskedQuestion.get(userId);
        Boolean alreadyShownIdlePrompt = idlePromptAlreadyShown.get(userId);
        
        // Only send idle prompt if:
        // 1. User has asked at least one question
        // 2. Idle prompt hasn't been shown before to this user (unless reset after rating)
        // 3. Current session hasn't already sent prompt
        boolean shouldSendPrompt = (hasAskedQuestion != null && hasAskedQuestion) 
            && (alreadyShownIdlePrompt == null || !alreadyShownIdlePrompt)
            && (promptSent == null || !promptSent);
        
        log.info("🔍 IDLE CONDITIONS DEBUG for user {}: hasAskedQuestion={}, alreadyShownIdlePrompt={}, promptSent={}", 
            userId, hasAskedQuestion, alreadyShownIdlePrompt, promptSent);
        log.info("🔍 IDLE CONDITIONS RESULT: shouldSendPrompt={}", shouldSendPrompt);
        
        if (shouldSendPrompt) {
            log.info("🎯 IDLE TRIGGER: User {} has been idle for exactly {} minutes after asking questions", userId, IDLE_TIMEOUT_MINUTES);
            log.info("   📋 Conditions met - hasAskedQuestion: {}, alreadyShown: {}, promptSent: {}", 
                hasAskedQuestion, alreadyShownIdlePrompt, promptSent);
            log.info("   🚀 Starting notes creation and rating flow...");
            userPromptSent.put(userId, true);
            idlePromptAlreadyShown.put(userId, true); // Permanently mark as shown
            
            // Get conversation context and create notes first
            String lastQuery = userLastQuery.get(userId);
            StringBuilder historyBuilder = userConversationHistory.get(userId);
            String conversationHistory = historyBuilder != null ? historyBuilder.toString() : "";
            
            // Send email notification instead of creating CRM notes
            log.info("📧 IDLE TRIGGER: About to send email notification for user: {}", userId);
            log.info("📄 Chat history length: {} characters", conversationHistory.length());
            sendIdleUserEmail(userId, conversationHistory);
            log.info("✅ IDLE TRIGGER: Email notification sent - now showing rating prompt");
            
            // Notify listeners to show rating (after notes are created)
            for (UserActivityListener listener : listeners) {
                try {
                    listener.onNotesCreatedShowRating(userId, lastQuery, conversationHistory);
                } catch (Exception e) {
                    log.error("Error notifying listener about showing rating for user {}", userId, e);
                }
            }
            
            // Schedule cleanup after additional 3 minutes (6 minutes total)
            scheduler.schedule(() -> {
                userLastActivity.remove(userId);
                userPromptSent.remove(userId);
                userIdleTimers.remove(userId);
                userLastQuery.remove(userId);
                userConversationHistory.remove(userId);
                // Note: Keep userHasAskedQuestion, idlePromptAlreadyShown, and userHasRated
                // These are managed by the reset logic when user asks new questions
                log.info("Cleaned up idle user activity data: {}", userId);
            }, IDLE_TIMEOUT_MINUTES, TimeUnit.MINUTES);
        } else {
            log.info("❌ IDLE SKIPPED: User {} doesn't meet rating conditions", userId);
            log.info("   📋 Conditions check - hasAskedQuestion: {}, alreadyShown: {}, promptSent: {}", 
                hasAskedQuestion, alreadyShownIdlePrompt, promptSent);
            
            if (hasAskedQuestion == null || !hasAskedQuestion) {
                log.info("   💡 User hasn't asked any questions yet");
            } else if (alreadyShownIdlePrompt != null && alreadyShownIdlePrompt) {
                log.info("   💡 Idle prompt already shown to this user");
            } else if (promptSent != null && promptSent) {
                log.info("   💡 Prompt already sent in current session");
            }
        }
    }
    
    public void recordUserQuery(String userId, String query) {
        userHasAskedQuestion.put(userId, true);
        userLastQuery.put(userId, query);
        
        // Check if user has rated before - if so, reset rating eligibility for new question
        Boolean hasRated = userHasRated.get(userId);
        Boolean alreadyShown = idlePromptAlreadyShown.get(userId);
        Boolean promptSent = userPromptSent.get(userId);
        
        if (hasRated != null && hasRated) {
            log.info("🔄 RATING RESET TRIGGERED: User {} asked new question after rating - RESETTING rating eligibility", userId);
            log.info("   📋 Before reset - hasRated: {}, alreadyShown: {}, promptSent: {}", 
                hasRated, alreadyShown, promptSent);
                
            idlePromptAlreadyShown.put(userId, false); // Allow rating prompt again
            userPromptSent.put(userId, false); // Reset prompt sent flag  
            userHasRated.put(userId, false); // Reset rating flag
            
            // Clear conversation history for fresh tracking in new cycle
            userConversationHistory.remove(userId);
            log.info("   🧹 Cleared conversation history - starting fresh tracking for new cycle");
            
            // Verify the reset actually worked
            Boolean newAlreadyShown = idlePromptAlreadyShown.get(userId);
            Boolean newPromptSent = userPromptSent.get(userId);
            Boolean newHasRated = userHasRated.get(userId);
            
            log.info("   ✅ RESET VERIFICATION - hasRated: {}, alreadyShown: {}, promptSent: {}", 
                newHasRated, newAlreadyShown, newPromptSent);
            log.info("   🎯 User {} is now eligible for new rating cycle after 3 minutes idle", userId);
        } else {
            log.debug("📝 User {} asked question - hasRated: {}, no reset needed", userId, hasRated);
        }
        
        // Add to conversation history
        StringBuilder history = userConversationHistory.computeIfAbsent(userId, k -> new StringBuilder());
        if (history.length() > 0) {
            history.append(" | ");
        }
        history.append(query);
        
        // Keep history manageable (last 500 characters)
        if (history.length() > 500) {
            String trimmed = history.substring(history.length() - 500);
            int pipeIndex = trimmed.indexOf(" | ");
            if (pipeIndex > 0) {
                trimmed = trimmed.substring(pipeIndex + 3);
            }
            history.setLength(0);
            history.append(trimmed);
        }
        
        updateUserActivity(userId);
        log.debug("Recorded question from user: {} - query: {} - eligible for idle prompts", userId, query);
    }
    
    // Backward compatibility method
    public void recordUserQuery(String userId) {
        recordUserQuery(userId, "");
    }
    
    // Individual timers provide exact timing - no need for scheduled checks
    
    public boolean isUserIdle(String userId) {
        LocalDateTime lastActivity = userLastActivity.get(userId);
        if (lastActivity == null) {
            return false;
        }
        
        return lastActivity.isBefore(LocalDateTime.now().minusMinutes(IDLE_TIMEOUT_MINUTES));
    }
    
    public int getActiveUserCount() {
        return userLastActivity.size();
    }
    
    public String getUserLastQuery(String userId) {
        return userLastQuery.get(userId);
    }
    
    public String getUserConversationHistory(String userId) {
        StringBuilder history = userConversationHistory.get(userId);
        return history != null ? history.toString() : "";
    }
    
    /**
     * Mark that user has submitted a rating
     * @param userId The user ID
     */
    public void markUserAsRated(String userId) {
        userHasRated.put(userId, true);
        log.info("✅ RATING SUBMITTED: Marked user {} as having submitted rating", userId);
        log.info("   📋 This will enable rating reset on next question to allow future idle cycles");
        
        // Log current state for debugging
        Boolean alreadyShown = idlePromptAlreadyShown.get(userId);
        Boolean promptSent = userPromptSent.get(userId);
        log.info("   📊 Current flags - alreadyShown: {}, promptSent: {}", alreadyShown, promptSent);
    }
    
    /**
     * Clear all user activity data for a specific user (timers, cache, history)
     * @param userId The user ID to clear
     */
    public void clearUserActivity(String userId) {
        log.info("🗑️ ACTIVITY SERVICE: Clearing all activity data for user: {}", userId);
        
        // Cancel any active idle timer for this user
        ScheduledFuture<?> existingTimer = userIdleTimers.get(userId);
        if (existingTimer != null && !existingTimer.isDone()) {
            existingTimer.cancel(false);
            log.info("✅ ACTIVITY SERVICE: Cancelled idle timer for user: {}", userId);
        }
        
        // Remove all user data from activity maps
        userLastActivity.remove(userId);
        userPromptSent.remove(userId);
        userHasAskedQuestion.remove(userId);
        idlePromptAlreadyShown.remove(userId);
        userHasRated.remove(userId);
        userIdleTimers.remove(userId);
        userLastQuery.remove(userId);
        userConversationHistory.remove(userId);
        
        log.info("✅ ACTIVITY SERVICE: All activity data cleared for user: {}", userId);
    }
    
    /**
     * Send email notification when user becomes idle (replaces CRM notes)
     * @param userId The user ID
     * @param conversationHistory The conversation history to include in email
     */
    private void sendIdleUserEmail(String userId, String conversationHistory) {
        try {
            log.info("📧 STARTING email notification for idle user: {}", userId);
            
            // Note: Contact collection disabled - email notifications not available
            log.info("❌ EMAIL NOTIFICATION - Disabled due to contact collection removal");
            return;
            
        } catch (Exception e) {
            log.error("❌ Error sending email notification for idle user: {}", userId, e);
        }
    }
    
    /**
     * Format chat history for email notification
     * @param chatMessages Database chat messages
     * @param conversationHistory Additional conversation history string
     * @return Formatted chat history string
     */
    private String formatChatHistoryForEmail(List<ChatHistory> chatMessages, String conversationHistory) {
        StringBuilder formattedHistory = new StringBuilder();
        
        // Add database chat messages if available
        if (chatMessages != null && !chatMessages.isEmpty()) {
            // Reverse messages to show chronological order (oldest first)
            java.util.Collections.reverse(chatMessages);
            
            for (ChatHistory message : chatMessages) {
                String sender = message.isUserMessage() ? "User" : "Bot";
                String timestamp = message.getTimestamp().format(
                    java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
                );
                formattedHistory.append(String.format("[%s] %s: %s\n", timestamp, sender, message.getMessage()));
            }
        }
        
        // Add conversation history string if provided and different from database
        if (conversationHistory != null && !conversationHistory.trim().isEmpty()) {
            if (formattedHistory.length() > 0) {
                formattedHistory.append("\nAdditional conversation context:\n");
            }
            formattedHistory.append(conversationHistory);
        }
        
        return formattedHistory.toString();
    }
    
    @PreDestroy
    public void cleanup() {
        log.info("Shutting down UserActivityService - canceling all idle timers");
        userIdleTimers.values().forEach(timer -> {
            if (!timer.isDone()) {
                timer.cancel(false);
            }
        });
        scheduler.shutdown();
    }
}