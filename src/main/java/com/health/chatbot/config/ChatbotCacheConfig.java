package com.health.chatbot.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Arrays;

@Configuration
@EnableCaching
public class ChatbotCacheConfig {

    /**
     * Configure cache manager with multiple cache regions for different data types.
     */
    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        
        cacheManager.setCaches(Arrays.asList(
            // Embedding cache - cache embeddings for 12 hours (frequent queries)
            new CaffeineCache("embeddings",
                Caffeine.newBuilder()
                    .maximumSize(10000)  // Increased to 10000 unique texts
                    .expireAfterWrite(Duration.ofHours(12))
                    .recordStats()
                    .build()),
            
            // Query response cache - cache full query->response for 6 hours
            new CaffeineCache("queryResponses", 
                Caffeine.newBuilder()
                    .maximumSize(5000)  // Increased to 5000 unique queries
                    .expireAfterWrite(Duration.ofHours(6))
                    .recordStats()
                    .build()),
            
            // Search results cache - cache ChromaDB search results for 4 hours
            new CaffeineCache("searchResults",
                Caffeine.newBuilder()
                    .maximumSize(5000)  // Increased to 5000 unique searches
                    .expireAfterWrite(Duration.ofHours(4))
                    .recordStats()
                    .build()),
            
            // Claude response cache - cache LLM responses for 12 hours
            new CaffeineCache("claudeResponses",
                Caffeine.newBuilder()
                    .maximumSize(2000)   // Increased to 2000 context+query combinations
                    .expireAfterWrite(Duration.ofHours(12))
                    .recordStats()
                    .build()),
            
            // Document cache - cache vector documents for 48 hours (rarely change)
            new CaffeineCache("documents",
                Caffeine.newBuilder()
                    .maximumSize(20000) // Increased to 20k documents
                    .expireAfterWrite(Duration.ofHours(48))
                    .recordStats()
                    .build()),
            
            // New: Common queries cache - cache without userId for better hit rate
            new CaffeineCache("commonQueries",
                Caffeine.newBuilder()
                    .maximumSize(1000)  // Top 1000 common queries
                    .expireAfterWrite(Duration.ofHours(24))
                    .recordStats()
                    .build()),
            
            // Claude responses with context - cache LLM responses with document context
            new CaffeineCache("claudeResponsesWithContext",
                Caffeine.newBuilder()
                    .maximumSize(1000)  // Cache responses with context
                    .expireAfterWrite(Duration.ofMinutes(30))
                    .recordStats()
                    .build()),
            
            // Claude responses with history - cache LLM responses with chat history
            new CaffeineCache("claudeResponsesWithHistory",
                Caffeine.newBuilder()
                    .maximumSize(500)  // Cache responses with history
                    .expireAfterWrite(Duration.ofMinutes(30))
                    .recordStats()
                    .build()),
            
            // Grammar validation cache
            new CaffeineCache("grammarValidation",
                Caffeine.newBuilder()
                    .maximumSize(2000)  // Cache grammar validations
                    .expireAfterWrite(Duration.ofHours(1))
                    .recordStats()
                    .build())
        ));
        
        return cacheManager;
    }
}