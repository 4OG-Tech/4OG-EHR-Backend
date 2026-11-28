package com.health.config;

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
public class CacheConfig {

	@Bean
	public Caffeine<Object, Object> caffeineConfig() {
	    return Caffeine.newBuilder().maximumSize(1000);
	}

	@Bean
	public CacheManager cacheManager() {
	    SimpleCacheManager cacheManager = new SimpleCacheManager();

	    cacheManager.setCaches(Arrays.asList(
	        // User session cache (existing)
	        new CaffeineCache("userSessionCache",
	            Caffeine.newBuilder()
	                .recordStats()
	                .build()),

	        // Chatbot caches
	        new CaffeineCache("embeddings",
	            Caffeine.newBuilder()
	                .maximumSize(10000)
	                .expireAfterWrite(Duration.ofHours(12))
	                .recordStats()
	                .build()),

	        new CaffeineCache("searchResults",
	            Caffeine.newBuilder()
	                .maximumSize(5000)
	                .expireAfterWrite(Duration.ofHours(4))
	                .recordStats()
	                .build()),

	        new CaffeineCache("claudeResponses",
	            Caffeine.newBuilder()
	                .maximumSize(2000)
	                .expireAfterWrite(Duration.ofHours(12))
	                .recordStats()
	                .build()),

	        new CaffeineCache("claudeResponsesWithContext",
	            Caffeine.newBuilder()
	                .maximumSize(1000)
	                .expireAfterWrite(Duration.ofMinutes(30))
	                .recordStats()
	                .build()),

	        new CaffeineCache("claudeResponsesWithHistory",
	            Caffeine.newBuilder()
	                .maximumSize(500)
	                .expireAfterWrite(Duration.ofMinutes(30))
	                .recordStats()
	                .build()),

	        new CaffeineCache("grammarValidation",
	            Caffeine.newBuilder()
	                .maximumSize(2000)
	                .expireAfterWrite(Duration.ofHours(1))
	                .recordStats()
	                .build())
	    ));

	    return cacheManager;
	}

}