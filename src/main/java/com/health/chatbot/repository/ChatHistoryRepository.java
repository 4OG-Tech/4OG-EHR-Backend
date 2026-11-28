package com.health.chatbot.repository;

import com.health.chatbot.entity.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for ChatHistory entity operations.
 * Provides database access methods for chat history management.
 */
@Repository
public interface ChatHistoryRepository extends JpaRepository<ChatHistory, String> {
    
    /**
     * Find all chat history for a specific user ordered by timestamp descending.
     * 
     * @param userId The user ID
     * @return List of ChatHistory ordered by most recent first
     */
    @Query("SELECT ch FROM ChatHistory ch WHERE ch.user.userId = :userId ORDER BY ch.timestamp DESC")
    List<ChatHistory> findByUserIdOrderByTimestampDesc(@Param("userId") String userId);
    
    /**
     * Find chat history for a specific session ordered by timestamp.
     * 
     * @param sessionId The session ID
     * @return List of ChatHistory for the session
     */
    @Query("SELECT ch FROM ChatHistory ch WHERE ch.session.sessionId = :sessionId ORDER BY ch.timestamp ASC")
    List<ChatHistory> findBySessionSessionIdOrderByTimestamp(@Param("sessionId") String sessionId);
    
    /**
     * Count messages for a specific user.
     * 
     * @param userId The user ID
     * @return Count of messages
     */
    @Query("SELECT COUNT(ch) FROM ChatHistory ch WHERE ch.user.userId = :userId")
    long countByUserUserId(@Param("userId") String userId);
    
    /**
     * Delete all chat history for a specific user.
     * 
     * @param userId The user ID
     */
    @Modifying
    @Query("DELETE FROM ChatHistory ch WHERE ch.user.userId = :userId")
    void deleteByUserUserId(@Param("userId") String userId);
    
    /**
     * Find recent chat history for a user with limit.
     * 
     * @param userId The user ID
     * @param limit The maximum number of records to return
     * @return List of recent ChatHistory
     */
    @Query(value = "SELECT ch FROM ChatHistory ch WHERE ch.user.userId = :userId ORDER BY ch.timestamp DESC")
    List<ChatHistory> findRecentByUserId(@Param("userId") String userId, org.springframework.data.domain.Pageable pageable);
    
    /**
     * Find chat history by user and category.
     * 
     * @param userId The user ID
     * @param category The category
     * @return List of ChatHistory
     */
    @Query("SELECT ch FROM ChatHistory ch WHERE ch.user.userId = :userId AND ch.category = :category ORDER BY ch.timestamp DESC")
    List<ChatHistory> findByUserIdAndCategory(@Param("userId") String userId, @Param("category") String category);
    
    /**
     * Check if a session has any messages.
     * 
     * @param sessionId The session ID
     * @return true if session has messages
     */
    @Query("SELECT CASE WHEN COUNT(ch) > 0 THEN true ELSE false END FROM ChatHistory ch WHERE ch.session.sessionId = :sessionId")
    boolean existsBySessionId(@Param("sessionId") String sessionId);
}