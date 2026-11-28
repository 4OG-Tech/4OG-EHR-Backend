package com.health.chatbot.repository;

import com.health.chatbot.entity.ChatMessage;
import com.health.chatbot.entity.ChatSession;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    /**
     * Find all ChatMessages for a specific ChatSession ordered by timestamp ascending
     * @param chatSession the ChatSession entity
     * @return List of ChatMessages ordered by timestamp (oldest first)
     */
    List<ChatMessage> findByChatSessionOrderByTimestampAsc(ChatSession chatSession);
    
    /**
     * Find ChatMessages by userId with pagination, ordered by timestamp descending
     * Uses nested property access to navigate through ChatSession to ChatUser
     * @param userId the user identifier
     * @param pageable pagination information
     * @return List of ChatMessages ordered by timestamp (newest first)
     */
    List<ChatMessage> findByChatSession_ChatUser_UserIdOrderByTimestampDesc(String userId, Pageable pageable);
}