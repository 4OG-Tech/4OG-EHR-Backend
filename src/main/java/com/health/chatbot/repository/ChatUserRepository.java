package com.health.chatbot.repository;

import com.health.chatbot.entity.ChatUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatUserRepository extends JpaRepository<ChatUser, Long> {
    
    /**
     * Find a ChatUser by userId
     * @param userId the unique user identifier
     * @return Optional containing the ChatUser if found
     */
    Optional<ChatUser> findByUserId(String userId);
    
    /**
     * Find a ChatUser by userId or create a new one if not found
     * Note: This would typically be implemented in a service layer
     * as Spring Data JPA doesn't support "findOrCreate" directly.
     * You can use default method implementation or handle it in service.
     * @param userId the unique user identifier
     * @return the found or newly created ChatUser
     */
    default ChatUser findByUserIdOrCreateNew(String userId) {
        return findByUserId(userId).orElseGet(() -> {
            ChatUser newUser = new ChatUser(userId);
            return save(newUser);
        });
    }
    
    /**
     * Check if a user exists by userId
     * @param userId the unique user identifier
     * @return true if user exists, false otherwise
     */
    boolean existsByUserId(String userId);
}