package com.health.chatbot.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.chatbot.model.VectorDocument;
import com.health.chatbot.service.DirectChromaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@Lazy
@ConditionalOnProperty(name = "rag.loader.component.enabled", havingValue = "true", matchIfMissing = false)
public class RagDataLoader implements CommandLineRunner {
    
    @Value("${rag.loader.enabled:false}")
    private boolean ragLoaderEnabled;
    
    @Value("${chroma.validation.enabled:true}")
    private boolean chromaValidationEnabled;
    
    @Value("${chroma.validation.strict:false}")
    private boolean strictValidation;
    
    @Autowired(required = false)
    private DirectChromaService directChromaService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    
    @Override
    public void run(String... args) throws Exception {
        // Initialize ObjectMapper fallback if needed
        if (objectMapper == null) {
            objectMapper = new ObjectMapper();
        }
        
        // Check if DirectChromaService is available
        if (directChromaService == null) {
            log.warn("DirectChromaService not available, skipping RAG data loading and validation");
            return;
        }
        
        // Always perform ChromaDB validation if enabled
        if (chromaValidationEnabled) {
            performChromaValidation();
        }
        
        if (!ragLoaderEnabled) {
            log.info("RAG data loader is disabled. Skipping vector data loading.");
            return;
        }
        
        log.info("Starting RAG data loading process...");
        
        try {
            List<VectorDocument> documents = loadRagData();
            
            if (!documents.isEmpty()) {
                log.info("Loading {} documents into ChromaDB...", documents.size());
                
                // Load documents individually to prevent one failure from breaking the whole process
                int successCount = 0;
                int failureCount = 0;
                
                for (VectorDocument document : documents) {
                    try {
                        directChromaService.storeDocument(document);
                        successCount++;
                    } catch (Exception e) {
                        failureCount++;
                        log.warn("Failed to store document {}: {}", document.getId(), e.getMessage());
                    }
                }
                
                log.info("RAG data loading completed: {} successful, {} failed", successCount, failureCount);
            } else {
                log.warn("No documents found in RAG.json");
            }
            
        } catch (Exception e) {
            log.error("Failed to load RAG data: {}", e.getMessage(), e);
            log.info("Continuing with application startup without vector data...");
        }
    }
    
    private List<VectorDocument> loadRagData() {
        List<VectorDocument> documents = new ArrayList<>();
        
        try {
            // First try to load pre-computed embeddings
            ClassPathResource embeddingsResource = new ClassPathResource("embeddings.json");
            if (embeddingsResource.exists()) {
                log.info("Loading pre-computed embeddings from embeddings.json");
                documents = loadPrecomputedEmbeddings(embeddingsResource);
            } else {
                // Fallback to RAG.json without embeddings
                log.info("No pre-computed embeddings found, loading RAG.json");
                documents = loadRagDataWithoutEmbeddings();
            }
            
        } catch (Exception e) {
            log.error("Error loading RAG data: {}", e.getMessage(), e);
        }
        
        return documents;
    }
    
    private List<VectorDocument> loadPrecomputedEmbeddings(ClassPathResource resource) {
        List<VectorDocument> documents = new ArrayList<>();
        
        try (InputStream inputStream = resource.getInputStream()) {
            List<Map<String, Object>> embeddingData = objectMapper.readValue(
                inputStream, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class)
            );
            
            for (Map<String, Object> item : embeddingData) {
                List<Double> embeddingDoubles = (List<Double>) item.get("embedding");
                List<Float> embedding = embeddingDoubles.stream()
                    .map(Double::floatValue)
                    .toList();
                
                VectorDocument document = VectorDocument.builder()
                    .id((String) item.get("id"))
                    .title((String) item.get("title"))
                    .category((String) item.get("category"))
                    .content((String) item.get("content"))
                    .relatedLink((String) item.get("related_link"))  // Map related_link to relatedLink
                    .embedding(embedding)
                    .metadata((Map<String, Object>) item.get("metadata"))
                    .build();
                
                documents.add(document);
            }
            
            log.info("Successfully loaded {} documents with pre-computed embeddings", documents.size());
            
        } catch (Exception e) {
            log.error("Error loading pre-computed embeddings: {}", e.getMessage(), e);
        }
        
        return documents;
    }
    
    private List<VectorDocument> loadRagDataWithoutEmbeddings() {
        List<VectorDocument> documents = new ArrayList<>();
        
        try {
            ClassPathResource resource = new ClassPathResource("RAG.json");
            
            try (InputStream inputStream = resource.getInputStream()) {
                List<Map<String, Object>> ragData = objectMapper.readValue(
                    inputStream, 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class)
                );
                
                for (Map<String, Object> item : ragData) {
                    VectorDocument document = VectorDocument.builder()
                        .id((String) item.get("id"))
                        .title((String) item.get("title"))
                        .category((String) item.get("category"))
                        .content((String) item.get("content"))
                        .relatedLink((String) item.get("related_link"))  // Map related_link to relatedLink
                        .metadata((Map<String, Object>) item.get("metadata"))
                        .build();
                    
                    documents.add(document);
                }
                
                log.info("Successfully loaded {} documents from RAG.json", documents.size());
            }
            
        } catch (Exception e) {
            log.error("Error loading RAG.json: {}", e.getMessage(), e);
        }
        
        return documents;
    }
    
    private void performChromaValidation() throws Exception {
        log.info("Performing ChromaDB validation...");
        
        try {
            // Check if ChromaDB is available
            boolean chromaAvailable = directChromaService.isAvailable();
            log.info("ChromaDB availability: {}", chromaAvailable);
            
            if (!chromaAvailable) {
                String errorMessage = "ChromaDB is not available. Please ensure ChromaDB is running and accessible.";
                log.error(errorMessage);
                
                if (strictValidation) {
                    throw new RuntimeException(errorMessage);
                } else {
                    log.warn("Continuing startup without ChromaDB (strict validation disabled)");
                }
                return;
            }
            
            // Check document count
            int documentCount = directChromaService.getDocumentCount();
            log.info("ChromaDB document count: {}", documentCount);
            
            if (documentCount == 0) {
                String warningMessage = "ChromaDB is available but contains no documents. Use /api/admin/load-data to load documents.";
                log.warn(warningMessage);
                
                if (strictValidation) {
                    throw new RuntimeException("ChromaDB validation failed: " + warningMessage);
                }
            }
            
            // Test search functionality
            try {
                List<VectorDocument> testResults = directChromaService.searchSimilar("test query", 1);
                log.info("ChromaDB search test successful. Found {} results", testResults.size());
            } catch (Exception e) {
                String errorMessage = "ChromaDB search functionality test failed: " + e.getMessage();
                log.error(errorMessage, e);
                
                if (strictValidation) {
                    throw new RuntimeException(errorMessage);
                }
            }
            
            log.info("ChromaDB validation completed successfully");
            
        } catch (Exception e) {
            log.error("ChromaDB validation failed: {}", e.getMessage(), e);
            
            if (strictValidation) {
                throw e;
            } else {
                log.warn("Continuing startup despite ChromaDB validation failure (strict validation disabled)");
            }
        }
    }
}