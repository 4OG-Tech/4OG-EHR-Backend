package com.health.chatbot.service;

import com.health.chatbot.entity.ChatHistory;
import com.health.chatbot.entity.ChatSession;
import com.health.chatbot.entity.ChatUser;
import com.health.chatbot.repository.ChatHistoryRepository;
import com.health.chatbot.repository.ChatSessionRepository;
import com.health.chatbot.repository.ChatUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class for managing chat history business logic.
 * Handles saving messages, retrieving chat history, session management, and user operations.
 */
@Service
@Transactional
public class ChatHistoryService {

    private static final Logger logger = LoggerFactory.getLogger(ChatHistoryService.class);

    private final ChatUserRepository chatUserRepository;
    private final ChatSessionRepository chatSessionRepository;
    private final ChatHistoryRepository chatHistoryRepository;

    @Autowired
    public ChatHistoryService(ChatUserRepository chatUserRepository,
                              ChatSessionRepository chatSessionRepository,
                              ChatHistoryRepository chatHistoryRepository) {
        this.chatUserRepository = chatUserRepository;
        this.chatSessionRepository = chatSessionRepository;
        this.chatHistoryRepository = chatHistoryRepository;
    }

    /**
     * Saves a chat message to the database.
     *
     * @param userId        The unique identifier of the user
     * @param sessionId     The session ID for the conversation
     * @param messageText   The content of the message
     * @param isUserMessage True if the message is from the user, false if from the bot
     * @param searchMode    The search mode used (if applicable)
     * @param category      The category of the message (if applicable)
     * @return The saved ChatHistory entity
     * @throws IllegalArgumentException if required parameters are invalid
     */
    public ChatHistory saveMessage(String userId, String sessionId, String messageText, 
                                   boolean isUserMessage, String searchMode, String category) {
        logger.info("Saving message for user: {}, session: {}", userId, sessionId);
        
        // Validate inputs
        validateNotEmpty(userId, "User ID");
        validateNotEmpty(sessionId, "Session ID");
        validateNotEmpty(messageText, "Message text");
        
        try {
            // Get or create user
            ChatUser user = getOrCreateUser(userId);
            
            // Get or create session
            ChatSession session = createOrGetActiveSession(userId, sessionId);
            
            // Create and save chat history
            ChatHistory chatHistory = new ChatHistory();
            chatHistory.setId(UUID.randomUUID().toString());
            chatHistory.setUser(user);
            chatHistory.setSession(session);
            chatHistory.setMessage(messageText);
            chatHistory.setUserMessage(isUserMessage);
            chatHistory.setSearchMode(searchMode);
            chatHistory.setCategory(category);
            chatHistory.setTimestamp(LocalDateTime.now());
            
            ChatHistory savedHistory = chatHistoryRepository.save(chatHistory);
            logger.info("Successfully saved message with ID: {}", savedHistory.getId());
            
            return savedHistory;
        } catch (Exception e) {
            logger.error("Error saving message for user: {}", userId, e);
            throw new RuntimeException("Failed to save message", e);
        }
    }

    /**
     * Retrieves recent chat history for a specific user.
     *
     * @param userId The unique identifier of the user
     * @param limit  The maximum number of messages to retrieve
     * @return List of ChatHistory entities ordered by timestamp (most recent first)
     * @throws IllegalArgumentException if userId is invalid or limit is non-positive
     */
    @Transactional(readOnly = true)
    public List<ChatHistory> getChatHistory(String userId, int limit) {
        logger.info("Retrieving chat history for user: {}, limit: {}", userId, limit);
        
        validateNotEmpty(userId, "User ID");
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than 0");
        }
        
        try {
            List<ChatHistory> history = chatHistoryRepository.findByUserIdOrderByTimestampDesc(userId);
            
            // Apply limit
            if (history.size() > limit) {
                history = history.subList(0, limit);
            }
            
            logger.info("Retrieved {} messages for user: {}", history.size(), userId);
            return history;
        } catch (Exception e) {
            logger.error("Error retrieving chat history for user: {}", userId, e);
            throw new RuntimeException("Failed to retrieve chat history", e);
        }
    }

    /**
     * Creates a new session or retrieves an existing active session.
     *
     * @param userId    The unique identifier of the user
     * @param sessionId The session ID
     * @return The active ChatSession entity
     * @throws IllegalArgumentException if parameters are invalid
     */
    public ChatSession createOrGetActiveSession(String userId, String sessionId) {
        logger.info("Creating or getting active session for user: {}, session: {}", userId, sessionId);
        
        validateNotEmpty(userId, "User ID");
        validateNotEmpty(sessionId, "Session ID");
        
        try {
            // Check if session already exists
            Optional<ChatSession> existingSession = chatSessionRepository.findBySessionId(sessionId);
            
            if (existingSession.isPresent()) {
                ChatSession session = existingSession.get();
                
                // Validate session belongs to user
                if (!session.getChatUser().getUserId().equals(userId)) {
                    throw new IllegalArgumentException("Session does not belong to user");
                }
                
                // If session is inactive, reactivate it
                if (!session.getIsActive()) {
                    session.setIsActive(true);
                    session.setLastMessageAt(LocalDateTime.now());
                    session = chatSessionRepository.save(session);
                    logger.info("Reactivated existing session: {}", sessionId);
                }
                
                return session;
            }
            
            // Create new session
            ChatUser user = getOrCreateUser(userId);
            
            ChatSession newSession = new ChatSession();
            newSession.setSessionId(sessionId);
            newSession.setChatUser(user);
            newSession.setStartedAt(LocalDateTime.now());
            newSession.setLastMessageAt(LocalDateTime.now());
            newSession.setIsActive(true);
            
            ChatSession savedSession = chatSessionRepository.save(newSession);
            logger.info("Created new session: {}", sessionId);
            
            return savedSession;
        } catch (Exception e) {
            logger.error("Error creating/getting session for user: {}", userId, e);
            throw new RuntimeException("Failed to create or get session", e);
        }
    }

    /**
     * Retrieves recent messages for conversation context.
     * This is typically used to provide context to AI for generating responses.
     *
     * @param userId       The unique identifier of the user
     * @param messageLimit The maximum number of messages to retrieve
     * @return List of recent ChatHistory entities ordered by timestamp (oldest first for context)
     * @throws IllegalArgumentException if parameters are invalid
     */
    @Transactional(readOnly = true)
    public List<ChatHistory> getConversationContext(String userId, int messageLimit) {
        logger.info("Getting conversation context for user: {}, limit: {}", userId, messageLimit);
        
        validateNotEmpty(userId, "User ID");
        if (messageLimit <= 0) {
            throw new IllegalArgumentException("Message limit must be greater than 0");
        }
        
        try {
            // Get recent messages
            List<ChatHistory> recentMessages = getChatHistory(userId, messageLimit);
            
            // Reverse the list to have oldest first (better for context)
            java.util.Collections.reverse(recentMessages);
            
            logger.info("Retrieved {} messages for context", recentMessages.size());
            return recentMessages;
        } catch (Exception e) {
            logger.error("Error getting conversation context for user: {}", userId, e);
            throw new RuntimeException("Failed to get conversation context", e);
        }
    }

    /**
     * Clears all chat history for a specific user.
     *
     * @param userId The unique identifier of the user
     * @throws IllegalArgumentException if userId is invalid
     */
    public void clearUserHistory(String userId) {
        logger.info("Clearing all history for user: {}", userId);
        
        validateNotEmpty(userId, "User ID");
        
        try {
            // First, mark all sessions as inactive
            List<ChatSession> userSessions = chatSessionRepository.findByChatUserUserId(userId);
            for (ChatSession session : userSessions) {
                session.setIsActive(false);
                chatSessionRepository.save(session);
            }
            
            // Delete all chat history for the user
            chatHistoryRepository.deleteByUserUserId(userId);
            
            logger.info("Successfully cleared all history for user: {}", userId);
        } catch (Exception e) {
            logger.error("Error clearing history for user: {}", userId, e);
            throw new RuntimeException("Failed to clear user history", e);
        }
    }

    /**
     * Marks a session as inactive.
     *
     * @param sessionId The session ID to mark as inactive
     * @throws IllegalArgumentException if sessionId is invalid
     * @throws RuntimeException if session is not found
     */
    public void markSessionInactive(String sessionId) {
        logger.info("Marking session as inactive: {}", sessionId);
        
        validateNotEmpty(sessionId, "Session ID");
        
        try {
            Optional<ChatSession> sessionOpt = chatSessionRepository.findBySessionId(sessionId);
            
            if (!sessionOpt.isPresent()) {
                throw new RuntimeException("Session not found: " + sessionId);
            }
            
            ChatSession session = sessionOpt.get();
            session.setIsActive(false);
            session.setLastMessageAt(LocalDateTime.now());
            chatSessionRepository.save(session);
            
            logger.info("Successfully marked session as inactive: {}", sessionId);
        } catch (Exception e) {
            logger.error("Error marking session as inactive: {}", sessionId, e);
            throw new RuntimeException("Failed to mark session as inactive", e);
        }
    }

    // ==================== Helper Methods ====================

    /**
     * Gets an existing user or creates a new one if not found.
     *
     * @param userId The unique identifier of the user
     * @return The ChatUser entity
     */
    public ChatUser getOrCreateUser(String userId) {
        Optional<ChatUser> existingUser = chatUserRepository.findByUserId(userId);
        
        if (existingUser.isPresent()) {
            return existingUser.get();
        }
        
        // Create new user
        ChatUser newUser = new ChatUser();
        newUser.setUserId(userId);
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setLastActiveAt(LocalDateTime.now());
        
        ChatUser savedUser = chatUserRepository.save(newUser);
        logger.info("Created new user: {}", userId);
        
        return savedUser;
    }

    /**
     * Validates that a string is not null or empty.
     *
     * @param value     The string to validate
     * @param fieldName The name of the field (for error messages)
     * @throws IllegalArgumentException if validation fails
     */
    private void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty");
        }
    }

    /**
     * Gets the total message count for a user.
     *
     * @param userId The unique identifier of the user
     * @return The total number of messages
     */
    @Transactional(readOnly = true)
    public long getUserMessageCount(String userId) {
        validateNotEmpty(userId, "User ID");
        return chatHistoryRepository.countByUserUserId(userId);
    }

    /**
     * Gets all active sessions for a user.
     *
     * @param userId The unique identifier of the user
     * @return List of active ChatSession entities
     */
    @Transactional(readOnly = true)
    public List<ChatSession> getActiveSessionsForUser(String userId) {
        validateNotEmpty(userId, "User ID");
        return chatSessionRepository.findByChatUserUserIdAndIsActive(userId, true);
    }

    /**
     * Updates the last activity time for a session.
     *
     * @param sessionId The session ID to update
     */
    public void updateSessionActivity(String sessionId) {
        validateNotEmpty(sessionId, "Session ID");
        
        Optional<ChatSession> sessionOpt = chatSessionRepository.findBySessionId(sessionId);
        if (sessionOpt.isPresent()) {
            ChatSession session = sessionOpt.get();
            session.setLastMessageAt(LocalDateTime.now());
            chatSessionRepository.save(session);
        }
    }

    /**
     * Checks if a user exists in the system.
     *
     * @param userId The unique identifier of the user
     * @return true if user exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean userExists(String userId) {
        validateNotEmpty(userId, "User ID");
        return chatUserRepository.existsByUserId(userId);
    }

    /**
     * Gets messages for a specific session.
     *
     * @param sessionId The session ID
     * @return List of ChatHistory entities for the session
     */
    @Transactional(readOnly = true)
    public List<ChatHistory> getSessionMessages(String sessionId) {
        validateNotEmpty(sessionId, "Session ID");
        return chatHistoryRepository.findBySessionSessionIdOrderByTimestamp(sessionId);
    }
    
    
    /**
     * Saves a user entity to the database.
     *
     * @param user The ChatUser entity to save
     * @return The saved ChatUser entity
     */
    @Transactional
    public ChatUser saveUser(ChatUser user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        return chatUserRepository.save(user);
    }
    
}