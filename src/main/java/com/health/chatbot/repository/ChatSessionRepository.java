package com.health.chatbot.repository;

import com.health.chatbot.entity.ChatSession;
import com.health.chatbot.entity.ChatUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
    
    /**
     * Find a ChatSession by sessionId
     * @param sessionId the unique session identifier
     * @return Optional containing the ChatSession if found
     */
    Optional<ChatSession> findBySessionId(String sessionId);
    
    /**
     * Find all ChatSessions for a specific ChatUser ordered by startedAt descending
     * @param chatUser the ChatUser entity
     * @return List of ChatSessions ordered by most recent first
     */
    List<ChatSession> findByChatUserOrderByStartedAtDesc(ChatUser chatUser);
    
    /**
     * Find the most recent active ChatSession for a specific ChatUser
     * @param chatUser the ChatUser entity
     * @return Optional containing the most recent active ChatSession if found
     */
    Optional<ChatSession> findFirstByChatUserAndIsActiveTrueOrderByStartedAtDesc(ChatUser chatUser);
    
    /**
     * Find all ChatSessions for a specific user ID
     * @param userId the user ID
     * @return List of ChatSessions
     */
    List<ChatSession> findByChatUserUserId(String userId);
    
    /**
     * Find active ChatSessions for a specific user ID
     * @param userId the user ID
     * @param isActive the active status
     * @return List of active ChatSessions
     */
    List<ChatSession> findByChatUserUserIdAndIsActive(String userId, Boolean isActive);
}