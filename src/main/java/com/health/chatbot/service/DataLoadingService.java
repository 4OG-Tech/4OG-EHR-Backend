package com.health.chatbot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.chatbot.model.VectorDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataLoadingService {
    
    private final DirectChromaService directChromaService;
    private final ObjectMapper objectMapper;
    
    public Map<String, Object> loadRagData() {
        return loadRagData(false); // Default behavior: don't clear existing data
    }
    
    public Map<String, Object> replaceRagData() {
        return loadRagData(true); // Replace behavior: clear existing data first
    }
    
    private Map<String, Object> loadRagData(boolean clearExisting) {
        log.info("Starting manual RAG data loading process... (clearExisting: {})", clearExisting);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<VectorDocument> documents = loadDocumentsFromFiles();
            
            if (documents.isEmpty()) {
                result.put("success", false);
                result.put("message", "No documents found to load");
                result.put("documentsFound", 0);
                return result;
            }
            
            log.info("Found {} documents to load", documents.size());
            
            if (!directChromaService.isAvailable()) {
                log.error("ChromaDB is not available - cannot load data");
                result.put("success", false);
                result.put("message", "ChromaDB is not available");
                return result;
            }
            
            // Clear existing data if requested
            if (clearExisting) {
                log.info("Clearing existing ChromaDB data before loading new documents");
                try {
                    directChromaService.deleteAll();
                    log.info("Successfully cleared existing ChromaDB data");
                } catch (Exception e) {
                    log.error("Failed to clear existing data: {}", e.getMessage(), e);
                    result.put("success", false);
                    result.put("message", "Failed to clear existing data: " + e.getMessage());
                    return result;
                }
            } else {
                log.info("Loading into existing collection (preserving existing data)");
            }
            
            // Load documents one by one for better error handling
            int successCount = 0;
            int failureCount = 0;
            List<String> failedDocuments = new ArrayList<>();
            
            for (VectorDocument document : documents) {
                try {
                    directChromaService.storeDocument(document);
                    successCount++;
                } catch (Exception e) {
                    failureCount++;
                    failedDocuments.add(document.getId() + ": " + e.getMessage());
                    log.warn("Failed to store document {}: {}", document.getId(), e.getMessage());
                }
            }
            
            result.put("success", successCount > 0);
            result.put("documentsFound", documents.size());
            result.put("successCount", successCount);
            result.put("failureCount", failureCount);
            result.put("failedDocuments", failedDocuments);
            result.put("timestamp", System.currentTimeMillis());
            
            log.info("Data loading completed: {} successful, {} failed", successCount, failureCount);
            
        } catch (Exception e) {
            log.error("Error during data loading: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("timestamp", System.currentTimeMillis());
        }
        
        return result;
    }
    
    public Map<String, Object> getDataStatus() {
        Map<String, Object> status = new HashMap<>();
        
        try {
            // Check ChromaDB availability
            boolean chromaAvailable = directChromaService.isAvailable();
            status.put("chromaAvailable", chromaAvailable);
            
            if (chromaAvailable) {
                // Get document count
                int documentCount = directChromaService.getDocumentCount();
                status.put("documentCount", documentCount);
                status.put("hasData", documentCount > 0);
                
                // Test search functionality
                try {
                    List<VectorDocument> testSearch = directChromaService.searchSimilar("test", 1);
                    status.put("searchWorking", true);
                } catch (Exception e) {
                    status.put("searchWorking", false);
                    status.put("searchError", e.getMessage());
                }
            } else {
                status.put("documentCount", 0);
                status.put("hasData", false);
                status.put("searchWorking", false);
            }
            
            status.put("success", true);
            status.put("timestamp", System.currentTimeMillis());
            
        } catch (Exception e) {
            log.error("Error getting data status: {}", e.getMessage(), e);
            status.put("success", false);
            status.put("error", e.getMessage());
            status.put("timestamp", System.currentTimeMillis());
        }
        
        return status;
    }
    
    public void clearData() {
        log.info("Clearing all ChromaDB data...");
        directChromaService.deleteAll();
        log.info("Data cleared successfully");
    }
    
    public Map<String, Object> getSystemHealth() {
        Map<String, Object> health = new HashMap<>();
        
        try {
            // Check ChromaDB connection
            boolean chromaHealthy = directChromaService.isAvailable();
            health.put("chromaDB", chromaHealthy);
            
            // Check if data is loaded
            int documentCount = chromaHealthy ? directChromaService.getDocumentCount() : 0;
            health.put("documentCount", documentCount);
            health.put("dataLoaded", documentCount > 0);
            
            // Overall system health
            boolean systemHealthy = chromaHealthy && documentCount > 0;
            health.put("systemHealthy", systemHealthy);
            health.put("readyForQueries", systemHealthy);
            
            health.put("timestamp", System.currentTimeMillis());
            
        } catch (Exception e) {
            log.error("Error checking system health: {}", e.getMessage(), e);
            health.put("systemHealthy", false);
            health.put("readyForQueries", false);
            health.put("error", e.getMessage());
            health.put("timestamp", System.currentTimeMillis());
        }
        
        return health;
    }
    
    private List<VectorDocument> loadDocumentsFromFiles() {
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
            log.error("Error loading documents from files: {}", e.getMessage(), e);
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
                
                String relatedLink = (String) item.get("related_link");
                log.debug("Loading document {}: related_link = {}", item.get("id"), relatedLink);
                
                VectorDocument document = VectorDocument.builder()
                    .id((String) item.get("id"))
                    .title((String) item.get("title"))
                    .category((String) item.get("category"))
                    .content((String) item.get("content"))
                    .embedding(embedding)
                    .metadata((Map<String, Object>) item.get("metadata"))
                    .relatedLink(relatedLink)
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
                    String relatedLink = (String) item.get("related_link");
                    log.debug("Loading document {}: related_link = {}", item.get("id"), relatedLink);
                    
                    VectorDocument document = VectorDocument.builder()
                        .id((String) item.get("id"))
                        .title((String) item.get("title"))
                        .category((String) item.get("category"))
                        .content((String) item.get("content"))
                        .metadata((Map<String, Object>) item.get("metadata"))
                        .relatedLink(relatedLink)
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
    
    public Map<String, Object> getDocuments(int offset, int limit) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            if (!directChromaService.isAvailable()) {
                result.put("success", false);
                result.put("message", "ChromaDB is not available");
                return result;
            }
            
            List<VectorDocument> documents = directChromaService.getAllDocuments(offset, limit);
            int totalCount = directChromaService.getDocumentCount();
            
            result.put("success", true);
            result.put("documents", documents);
            result.put("totalCount", totalCount);
            result.put("offset", offset);
            result.put("limit", limit);
            result.put("hasMore", offset + limit < totalCount);
            result.put("timestamp", System.currentTimeMillis());
            
        } catch (Exception e) {
            log.error("Error getting documents: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("timestamp", System.currentTimeMillis());
        }
        
        return result;
    }
}