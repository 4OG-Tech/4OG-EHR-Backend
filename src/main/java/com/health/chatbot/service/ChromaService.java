package com.health.chatbot.service;

import com.health.chatbot.model.VectorDocument;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.chroma.ChromaEmbeddingStore;
import dev.langchain4j.data.document.Metadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
// @Service - Disabled in favor of DirectChromaService
public class ChromaService {
    
    private final ChromaEmbeddingStore chromaEmbeddingStore;
    private final SentenceTransformerService sentenceTransformerService;
    
    public ChromaService(@Autowired(required = false) ChromaEmbeddingStore chromaEmbeddingStore, 
                         SentenceTransformerService sentenceTransformerService) {
        this.chromaEmbeddingStore = chromaEmbeddingStore;
        this.sentenceTransformerService = sentenceTransformerService;
    }
    
    private boolean isChromaAvailable() {
        return chromaEmbeddingStore != null;
    }
    
    public void storeDocument(VectorDocument document) {
        if (!isChromaAvailable()) {
            log.warn("ChromaDB not available, skipping document storage: {}", document.getId());
            return;
        }
        
        try {
            List<Float> embedding = document.getEmbedding();
            if (embedding == null || embedding.isEmpty()) {
                embedding = sentenceTransformerService.generateEmbedding(document.getContent());
                document.setEmbedding(embedding);
            }
            
            float[] embeddingArray = document.getEmbeddingAsArray();
            Embedding embeddingObj = new Embedding(embeddingArray);
            
            // Create text segment with metadata
            Map<String, String> metadataMap = new HashMap<>();
            metadataMap.put("id", document.getId());
            metadataMap.put("title", document.getTitle());
            metadataMap.put("category", document.getCategory());
            
            Metadata metadata = Metadata.from(metadataMap);
            TextSegment textSegment = TextSegment.from(document.getContent(), metadata);
            
            chromaEmbeddingStore.add(embeddingObj, textSegment);
            
            log.info("Successfully stored document: {}", document.getId());
            
        } catch (Exception e) {
            log.error("Error storing document {}: {}", document.getId(), e.getMessage(), e);
            throw new RuntimeException("Failed to store document", e);
        }
    }
    
    public void storeDocuments(List<VectorDocument> documents) {
        log.info("Storing {} documents in ChromaDB", documents.size());
        
        for (VectorDocument document : documents) {
            try {
                storeDocument(document);
            } catch (Exception e) {
                log.error("Failed to store document {}: {}", document.getId(), e.getMessage());
            }
        }
        
        log.info("Finished storing documents");
    }
    
    public List<VectorDocument> searchSimilar(String query, int maxResults) {
        if (!isChromaAvailable()) {
            log.warn("ChromaDB not available, returning empty search results");
            return new ArrayList<>();
        }
        
        try {
            log.info("Searching for: {}", query);
            
            List<Float> queryEmbedding = sentenceTransformerService.generateEmbedding(query);
            float[] embeddingArray = new float[queryEmbedding.size()];
            for (int i = 0; i < queryEmbedding.size(); i++) {
                embeddingArray[i] = queryEmbedding.get(i);
            }
            
            Embedding queryEmbeddingObj = new Embedding(embeddingArray);
            
            List<EmbeddingMatch<TextSegment>> matches = chromaEmbeddingStore.findRelevant(
                queryEmbeddingObj, 
                maxResults
            );
            
            return matches.stream()
                .map(match -> {
                    TextSegment segment = match.embedded();
                    Metadata metadata = segment.metadata();
                    
                    // Convert Metadata to Map
                    Map<String, Object> metadataMap = new HashMap<>();
                    if (metadata != null) {
                        metadata.asMap().forEach(metadataMap::put);
                    }
                    
                    return VectorDocument.builder()
                        .id(metadataMap.get("id") != null ? metadataMap.get("id").toString() : "doc-" + System.currentTimeMillis())
                        .title(metadataMap.get("title") != null ? metadataMap.get("title").toString() : "Retrieved Document")
                        .category(metadataMap.get("category") != null ? metadataMap.get("category").toString() : "search_result")
                        .content(segment.text())
                        .metadata(metadataMap)
                        .build();
                })
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            log.error("Error searching documents: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    public void deleteAll() {
        try {
            log.info("Deleting all documents from ChromaDB collection");
            // ChromaDB doesn't support removeAll() in this version
            // This would require recreating the collection
        } catch (Exception e) {
            log.error("Error deleting documents: {}", e.getMessage(), e);
        }
    }
    
    public boolean isAvailable() {
        if (!isChromaAvailable()) {
            return false;
        }
        
        try {
            // Test connection by trying to search
            List<Float> testEmbedding = sentenceTransformerService.generateEmbedding("test");
            float[] embeddingArray = new float[testEmbedding.size()];
            for (int i = 0; i < testEmbedding.size(); i++) {
                embeddingArray[i] = testEmbedding.get(i);
            }
            
            Embedding testEmbeddingObj = new Embedding(embeddingArray);
            chromaEmbeddingStore.findRelevant(testEmbeddingObj, 1);
            
            return true;
        } catch (Exception e) {
            log.warn("ChromaDB availability check failed: {}", e.getMessage());
            return false;
        }
    }
    
    public int getDocumentCount() {
        if (!isChromaAvailable()) {
            return 0;
        }
        
        try {
            // Since ChromaDB doesn't have a direct count method, we'll use a large search
            List<Float> testEmbedding = sentenceTransformerService.generateEmbedding("test");
            float[] embeddingArray = new float[testEmbedding.size()];
            for (int i = 0; i < testEmbedding.size(); i++) {
                embeddingArray[i] = testEmbedding.get(i);
            }
            
            Embedding testEmbeddingObj = new Embedding(embeddingArray);
            List<EmbeddingMatch<TextSegment>> matches = chromaEmbeddingStore.findRelevant(
                testEmbeddingObj, 
                1000 // Large number to get approximate count
            );
            
            return matches.size();
        } catch (Exception e) {
            log.warn("Failed to get document count: {}", e.getMessage());
            return 0;
        }
    }
}