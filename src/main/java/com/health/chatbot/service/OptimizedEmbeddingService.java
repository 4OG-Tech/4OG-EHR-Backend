package com.health.chatbot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class OptimizedEmbeddingService {
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final SentenceTransformerService fallbackService;
    
    @Value("${embedding.service.url:http://localhost:8001}")
    private String embeddingServiceUrl;
    
    @Value("${embedding.fallback.enabled:true}")
    private boolean fallbackEnabled;
    
    private static final int EMBEDDING_DIMENSION = 384;
    
    public OptimizedEmbeddingService(RestTemplate restTemplate, ObjectMapper objectMapper, 
                                   SentenceTransformerService fallbackService) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.fallbackService = fallbackService;
    }
    
    /**
     * Generate embedding with caching support.
     * Uses persistent embedding service for better performance.
     */
    @Cacheable(value = "embeddings", key = "#a0", unless = "#result.isEmpty()")
    public List<Float> generateEmbedding(String text) {
        long startTime = System.currentTimeMillis();
        
        try {
            // Check if embedding service is available
            if (!isEmbeddingServiceAvailable()) {
                log.warn("Embedding service unavailable, using fallback");
                return fallbackEnabled ? fallbackService.generateEmbedding(text) : generateFallbackEmbedding(text);
            }
            
            // Call persistent embedding service
            Map<String, Object> requestBody = Map.of(
                "text", text,
                "use_cache", true
            );
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                embeddingServiceUrl + "/embed", 
                request, 
                Map.class
            );
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                List<Double> embeddingDoubles = (List<Double>) responseBody.get("embedding");
                boolean cached = (Boolean) responseBody.getOrDefault("cached", false);
                double processingTimeMs = (Double) responseBody.getOrDefault("processing_time_ms", 0.0);
                
                List<Float> embedding = embeddingDoubles.stream()
                    .map(Double::floatValue)
                    .toList();
                
                long totalTime = System.currentTimeMillis() - startTime;
                log.debug("Generated embedding for text ({} chars) in {}ms (service: {}ms, cached: {})", 
                    text.length(), totalTime, processingTimeMs, cached);
                
                return embedding;
            }
            
        } catch (Exception e) {
            log.warn("Error calling embedding service: {}", e.getMessage());
        }
        
        // Fallback to original service
        if (fallbackEnabled) {
            log.info("Using fallback embedding service");
            return fallbackService.generateEmbedding(text);
        }
        
        return generateFallbackEmbedding(text);
    }
    
    /**
     * Generate multiple embeddings in batch for better performance.
     */
    public List<List<Float>> generateBatchEmbeddings(List<String> texts) {
        long startTime = System.currentTimeMillis();
        
        try {
            if (!isEmbeddingServiceAvailable()) {
                log.warn("Embedding service unavailable for batch, using individual calls");
                return texts.stream()
                    .map(this::generateEmbedding)
                    .toList();
            }
            
            Map<String, Object> requestBody = Map.of(
                "texts", texts,
                "use_cache", true
            );
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                embeddingServiceUrl + "/embed/batch", 
                request, 
                Map.class
            );
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                List<List<Double>> embeddingsDoubles = (List<List<Double>>) responseBody.get("embeddings");
                int cachedCount = (Integer) responseBody.getOrDefault("cached_count", 0);
                double processingTimeMs = (Double) responseBody.getOrDefault("processing_time_ms", 0.0);
                
                List<List<Float>> embeddings = embeddingsDoubles.stream()
                    .map(embeddingDoubles -> embeddingDoubles.stream()
                        .map(Double::floatValue)
                        .toList())
                    .toList();
                
                long totalTime = System.currentTimeMillis() - startTime;
                log.info("Generated {} embeddings in {}ms (service: {}ms, cached: {})", 
                    texts.size(), totalTime, processingTimeMs, cachedCount);
                
                return embeddings;
            }
            
        } catch (Exception e) {
            log.warn("Error calling batch embedding service: {}", e.getMessage());
        }
        
        // Fallback to individual calls
        return texts.stream()
            .map(this::generateEmbedding)
            .toList();
    }
    
    /**
     * Check if the persistent embedding service is available.
     */
    public boolean isEmbeddingServiceAvailable() {
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(
                embeddingServiceUrl + "/health", 
                Map.class
            );
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.debug("Embedding service health check failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Get embedding service statistics.
     */
    public Map<String, Object> getEmbeddingServiceStats() {
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(
                embeddingServiceUrl + "/cache/stats", 
                Map.class
            );
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Failed to get embedding service stats: {}", e.getMessage());
        }
        
        return Map.of("error", "Service unavailable");
    }
    
    /**
     * Clear the embedding service cache.
     */
    public boolean clearEmbeddingServiceCache() {
        try {
            restTemplate.delete(embeddingServiceUrl + "/cache/clear");
            log.info("Embedding service cache cleared");
            return true;
        } catch (Exception e) {
            log.warn("Failed to clear embedding service cache: {}", e.getMessage());
            return false;
        }
    }
    
    private List<Float> generateFallbackEmbedding(String text) {
        log.info("Generating fallback embedding for text");
        List<Float> embedding = new ArrayList<>(EMBEDDING_DIMENSION);
        
        // Generate deterministic embedding based on text hash
        int hash = text.hashCode();
        java.util.Random random = new java.util.Random(hash);
        
        for (int i = 0; i < EMBEDDING_DIMENSION; i++) {
            embedding.add((random.nextFloat() * 2) - 1);
        }
        
        return embedding;
    }
    
    public int getEmbeddingDimension() {
        return EMBEDDING_DIMENSION;
    }
}