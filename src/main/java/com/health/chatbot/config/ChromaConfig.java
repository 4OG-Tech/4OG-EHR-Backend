package com.health.chatbot.config;

import dev.langchain4j.store.embedding.chroma.ChromaEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChromaConfig {
    
    @Value("${chroma.url:http://localhost:8000}")
    private String chromaUrl;
    
    @Value("${chroma.collection.name:kaaspro_rag}")
    private String collectionName;
    
    @Value("${chroma.enabled:true}")
    private boolean chromaEnabled;
    
    @Bean
    public ChromaEmbeddingStore chromaEmbeddingStore() {
        if (!chromaEnabled) {
            return null;
        }
        
        try {
            return ChromaEmbeddingStore.builder()
                    .baseUrl(chromaUrl)
                    .collectionName(collectionName)
                    .build();
        } catch (Exception e) {
            System.err.println("Failed to create ChromaEmbeddingStore: " + e.getMessage());
            return null;
        }
    }
}