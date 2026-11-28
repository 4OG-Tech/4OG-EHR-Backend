package com.health.chatbot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.chatbot.model.VectorDocument;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;

@Slf4j
@Service
public class DirectChromaService {
    
    
    private final OptimizedEmbeddingService optimizedEmbeddingService;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;
    
    // Explicit constructor to handle @Qualifier for RestTemplate injection
    public DirectChromaService(OptimizedEmbeddingService optimizedEmbeddingService,
                              ObjectMapper objectMapper,
                              @Qualifier("optimizedRestTemplate") RestTemplate restTemplate) {
        this.optimizedEmbeddingService = optimizedEmbeddingService;
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplate;
    }
    
    @Value("${chroma.url:http://localhost:8000}")
    private String chromaUrl;
    
    @Value("${company.name:75health}")
    private String companyName;
    
    @Value("${company.display.name:75Health}")
    private String companyDisplayName;
    
    public boolean isAvailable() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(chromaUrl + "/api/v1/heartbeat", String.class);
            boolean available = response.getStatusCode().is2xxSuccessful();
            
            // Don't auto-create collections in availability check
            // This was causing issues with collection deletion
            
            return available;
        } catch (Exception e) {
            log.warn("ChromaDB availability check failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Get ONLY the Help_documents collection - no other collections allowed
     */
    private List<String> getCompanyCollections() {
        List<String> helpContentCollections = new ArrayList<>();
        try {
            String listUrl = chromaUrl + "/api/v1/collections";
            ResponseEntity<List> listResponse = restTemplate.getForEntity(listUrl, List.class);

            if (listResponse.getStatusCode().is2xxSuccessful()) {
                List<Map<String, Object>> collections = listResponse.getBody();
                if (collections != null) {
                    for (Map<String, Object> collection : collections) {
                        String collectionName = (String) collection.get("name");

                        // ONLY allow Help_documents collection
                        if ("Help_documents".equals(collectionName)) {
                            helpContentCollections.add(collectionName);
                            log.info("✅ Found target collection: Help_documents");
                            break; // Only need this one collection
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error getting Help_documents collection: {}", e.getMessage());
        }

        if (helpContentCollections.isEmpty()) {
            log.error("❌ Help_documents collection NOT found! Chatbot cannot respond.");
        } else {
            log.info("🔒 EXCLUSIVE MODE: Chatbot will ONLY use Help_documents collection");
        }

        return helpContentCollections;
    }
    
    private String getCollectionId(String targetCollectionName) {
        try {
            // Check if collection exists by listing all collections
            String listUrl = chromaUrl + "/api/v1/collections";
            ResponseEntity<List> listResponse = restTemplate.getForEntity(listUrl, List.class);
            
            if (listResponse.getStatusCode().is2xxSuccessful()) {
                List<Map<String, Object>> collections = listResponse.getBody();
                if (collections != null) {
                    for (Map<String, Object> collection : collections) {
                        if (targetCollectionName.equals(collection.get("name"))) {
                            log.debug("Found collection '{}' with ID '{}'", targetCollectionName, collection.get("id"));
                            return (String) collection.get("id");
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Error checking collections: {}", e.getMessage());
        }
        return null;
    }
    
    private void ensureCollectionExists(String collectionName) {
        String collectionId = getCollectionId(collectionName);
        if (collectionId != null) {
            log.debug("Collection '{}' already exists with ID '{}'", collectionName, collectionId);
            return;
        }
        
        try {
            // Create collection
            Map<String, Object> createRequest = new HashMap<>();
            createRequest.put("name", collectionName);
            createRequest.put("metadata", Map.of("description", companyDisplayName + " documents"));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(createRequest, headers);
            
            String createUrl = chromaUrl + "/api/v1/collections";
            ResponseEntity<String> createResponse = restTemplate.postForEntity(createUrl, request, String.class);
            
            if (createResponse.getStatusCode().is2xxSuccessful()) {
                log.info("Successfully created collection '{}'", collectionName);
            } else {
                log.error("Failed to create collection '{}': {}", collectionName, createResponse.getBody());
                throw new RuntimeException("Failed to create collection");
            }
        } catch (Exception e) {
            log.error("Error creating collection '{}': {}", collectionName, e.getMessage(), e);
            throw new RuntimeException("Failed to create collection", e);
        }
    }
    
    public void storeDocument(VectorDocument document) {
        if (!isAvailable()) {
            log.warn("ChromaDB not available, skipping document storage: {}", document.getId());
            throw new RuntimeException("ChromaDB not available");
        }
        
        // Use default documents collection for the company
        String defaultCollection = companyName + "_documents";
        
        // Ensure collection exists before storing
        ensureCollectionExists(defaultCollection);
        
        // Get collection ID
        String collectionId = getCollectionId(defaultCollection);
        if (collectionId == null) {
            throw new RuntimeException("Collection '" + defaultCollection + "' not found");
        }
        
        try {
            List<Float> embedding = document.getEmbedding();
            if (embedding == null || embedding.isEmpty()) {
                embedding = optimizedEmbeddingService.generateEmbedding(document.getContent());
                document.setEmbedding(embedding);
            }
            
            // Prepare data for ChromaDB
            Map<String, Object> addRequest = new HashMap<>();
            addRequest.put("ids", Arrays.asList(document.getId()));
            addRequest.put("embeddings", Arrays.asList(embedding));
            addRequest.put("documents", Arrays.asList(document.getContent()));
            
            // Prepare metadata
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("title", document.getTitle());
            metadata.put("category", document.getCategory());
            if (document.getRelatedLink() != null) {
                metadata.put("related_link", document.getRelatedLink());
            }
            addRequest.put("metadatas", Arrays.asList(metadata));
            
            // Make HTTP request to ChromaDB using collection ID
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(addRequest, headers);
            
            String url = chromaUrl + "/api/v1/collections/" + collectionId + "/add";
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Successfully stored document: {}", document.getId());
            } else {
                log.error("Failed to store document {}: {}", document.getId(), response.getBody());
                throw new RuntimeException("Failed to store document");
            }
            
        } catch (Exception e) {
            log.error("Error storing document {}: {}", document.getId(), e.getMessage(), e);
            throw new RuntimeException("Failed to store document", e);
        }
    }
    
    @Cacheable(value = "searchResults", key = "#query + '_' + #maxResults", unless = "#result.isEmpty()")
    public List<VectorDocument> searchSimilar(String query, int maxResults) {
        // ONLY search in Help_documents collection
        String targetCollection = "Help_documents";

        // Verify the collection exists
        String collectionId = getCollectionId(targetCollection);
        if (collectionId == null) {
            log.error("❌ Help_documents collection not found! Cannot respond to query: {}", query);
            return new ArrayList<>();
        }

        log.info("🔒 EXCLUSIVE SEARCH: Using ONLY Help_documents collection for query: {}", query);
        return searchSimilarInCollection(query, maxResults, targetCollection);
    }
    
    /**
     * Search only in Help_documents collection (no multi-collection search)
     */
    public List<VectorDocument> searchSimilarMultiCollection(String query, int maxResultsPerCollection) {
        long startTime = System.currentTimeMillis();
        List<VectorDocument> allResults = new ArrayList<>();

        // ONLY use Help_documents collection
        List<String> targetCollections = Arrays.asList("Help_documents");

        // Verify Help_documents collection exists
        String collectionId = getCollectionId("Help_documents");
        if (collectionId == null) {
            log.error("❌ Help_documents collection not found! Cannot search.");
            return allResults;
        }

        log.info("🔒 EXCLUSIVE MULTI-SEARCH: Using ONLY Help_documents collection for query: {}", query);
        
        // Optimize max results per collection (reduced to 5 for better performance)
        int optimizedMaxResults = Math.min(maxResultsPerCollection, 5);
        
        // Create futures for parallel searches across ONLY Help_documents
        List<CompletableFuture<List<VectorDocument>>> searchFutures = new ArrayList<>();

        for (String collection : targetCollections) {
            CompletableFuture<List<VectorDocument>> future = CompletableFuture.supplyAsync(() -> {
                try {
                    long searchStart = System.currentTimeMillis();
                    List<VectorDocument> results = searchSimilarInCollection(query, optimizedMaxResults, collection);
                    long searchTime = System.currentTimeMillis() - searchStart;
                    String timeStr = searchTime < 1000 ? searchTime + "ms" : String.format("%.1f seconds", searchTime / 1000.0);
                    log.info("Collection '{}' search took {}, found {} results", collection, timeStr, results.size());
                    return results;
                } catch (Exception e) {
                    log.error("Error searching collection '{}': {}", collection, e.getMessage());
                    return new ArrayList<>();
                }
            });
            searchFutures.add(future);
        }
        
        // Wait for all searches to complete
        CompletableFuture<Void> allSearches = CompletableFuture.allOf(
            searchFutures.toArray(new CompletableFuture[0])
        );
        
        try {
            allSearches.get(); // Wait for all to complete
            
            // Collect results from all futures
            Map<String, List<VectorDocument>> collectionResultsMap = new HashMap<>();
            Map<String, Double> avgDistances = new HashMap<>();
            
            for (int i = 0; i < targetCollections.size(); i++) {
                String collection = targetCollections.get(i);
                List<VectorDocument> results = searchFutures.get(i).get();
                collectionResultsMap.put(collection, results);
                
                // Calculate average distance for this collection
                double avgDistance = results.isEmpty() ? Double.MAX_VALUE : 
                    results.stream().mapToDouble(doc -> doc.getDistance() != null ? doc.getDistance() : 1.0)
                           .average().orElse(Double.MAX_VALUE);
                avgDistances.put(collection, avgDistance);
            }
            
            long totalTime = System.currentTimeMillis() - startTime;
            String totalTimeStr = totalTime < 1000 ? totalTime + "ms" : String.format("%.1f seconds", totalTime / 1000.0);
            log.info("All parallel searches completed in {}", totalTimeStr);
            
            // Sort collections by average distance (lower is better)
            List<String> sortedCollections = new ArrayList<>(targetCollections);
            sortedCollections.sort((a, b) -> Double.compare(avgDistances.get(a), avgDistances.get(b)));
            
            // Add results in order of relevance
            for (String collection : sortedCollections) {
                List<VectorDocument> results = collectionResultsMap.get(collection);
                if (!results.isEmpty()) {
                    log.info("Collection '{}' more relevant for query '{}' with avg distance: {}", 
                        collection, query, avgDistances.get(collection));
                    allResults.addAll(results);
                }
            }
        } catch (Exception e) {
            log.error("Error waiting for parallel searches: {}", e.getMessage());
        }
        
        // Limit total results to 40 (4 collections × 10 results each)
        final int MAX_TOTAL_RESULTS = 40;
        if (allResults.size() > MAX_TOTAL_RESULTS) {
            log.debug("Limiting results from {} to {} for better performance", allResults.size(), MAX_TOTAL_RESULTS);
            allResults = allResults.subList(0, MAX_TOTAL_RESULTS);
        }
        
        long finalTime = System.currentTimeMillis() - startTime;
        String finalTimeStr = finalTime < 1000 ? finalTime + "ms" : String.format("%.1f seconds", finalTime / 1000.0);
        log.info("Multi-collection search for '{}' returned {} total results in {}", 
            query, allResults.size(), finalTimeStr);
            
        // PRODUCTION DEBUG: Final results summary for technologies queries
        if (query.toLowerCase().contains("technolog")) {
            log.warn("🔍 CHROMADB DEBUG - FINAL RESULTS for '{}': {} total documents", query, allResults.size());
            if (!allResults.isEmpty()) {
                log.warn("🔍 CHROMADB DEBUG - Best 3 results:");
                allResults.stream().limit(3).forEach(doc -> 
                    log.warn("   - Distance: {}, Collection: {}, Title: '{}'", 
                        doc.getDistance(), doc.getCategory(), 
                        doc.getTitle().substring(0, Math.min(40, doc.getTitle().length())))
                );
            }
        }
        
        return allResults;
    }
    
    /**
     * Search in a specific collection
     */
    private List<VectorDocument> searchSimilarInCollection(String query, int maxResults, String collection) {
        if (!isAvailable()) {
            log.warn("ChromaDB not available, returning empty search results");
            return new ArrayList<>();
        }
        
        try {
            log.info("Searching for: {}", query);
            
            // Generate query embedding
            List<Float> queryEmbedding = optimizedEmbeddingService.generateEmbedding(query);
            
            // Prepare query request
            Map<String, Object> queryRequest = new HashMap<>();
            queryRequest.put("query_embeddings", Arrays.asList(queryEmbedding));
            queryRequest.put("n_results", maxResults);
            queryRequest.put("include", Arrays.asList("metadatas", "documents", "distances"));
            
            // Make HTTP request to ChromaDB
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(queryRequest, headers);
            
            log.debug("ChromaDB query request: {}", queryRequest);
            
            // Get collection ID from collection name
            String collectionId = getCollectionId(collection);
            if (collectionId == null) {
                log.warn("Collection '{}' not found", collection);
                return new ArrayList<>();
            }
            
            String url = chromaUrl + "/api/v1/collections/" + collectionId + "/query";
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.debug("ChromaDB query successful. Response: {}", response.getBody());
                return parseSearchResults(response.getBody(), collection);
            } else {
                log.error("ChromaDB query failed: {}", response.getBody());
                return new ArrayList<>();
            }
            
        } catch (Exception e) {
            log.error("Error searching documents: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    private List<VectorDocument> parseSearchResults(Map<String, Object> results, String collection) {
        List<VectorDocument> documents = new ArrayList<>();
        
        try {
            List<List<String>> ids = (List<List<String>>) results.get("ids");
            List<List<String>> documentsData = (List<List<String>>) results.get("documents");
            List<List<Map<String, Object>>> metadatas = (List<List<Map<String, Object>>>) results.get("metadatas");
            List<List<Double>> distances = (List<List<Double>>) results.get("distances");
            
            if (ids != null && !ids.isEmpty()) {
                List<String> idList = ids.get(0);
                List<String> docList = documentsData != null ? documentsData.get(0) : new ArrayList<>();
                List<Map<String, Object>> metaList = metadatas != null ? metadatas.get(0) : new ArrayList<>();
                List<Double> distanceList = distances != null && !distances.isEmpty() ? distances.get(0) : new ArrayList<>();
                
                for (int i = 0; i < idList.size(); i++) {
                    String id = idList.get(i);
                    String content = i < docList.size() ? docList.get(i) : "";
                    Map<String, Object> metadata = i < metaList.size() ? metaList.get(i) : new HashMap<>();
                    Double distance = i < distanceList.size() ? distanceList.get(i) : null;
                    
                    // Add collection source information to metadata
                    Map<String, Object> enhancedMetadata = new HashMap<>(metadata);
                    enhancedMetadata.put("collection_source", collection);
                    
                    VectorDocument document = VectorDocument.builder()
                        .id(id)
                        .content(content)
                        .title(metadata.get("title") != null ? metadata.get("title").toString() : "Retrieved Document")
                        .category(metadata.get("category") != null ? metadata.get("category").toString() : "search_result")
                        .relatedLink(metadata.get("related_link") != null ? metadata.get("related_link").toString() : null)
                        .metadata(enhancedMetadata)
                        .distance(distance)
                        .build();
                    
                    documents.add(document);
                }
            }
            
            log.info("Found {} documents for search", documents.size());
            
        } catch (Exception e) {
            log.error("Error parsing search results: {}", e.getMessage(), e);
        }
        
        return documents;
    }
    
    public int getDocumentCount() {
        if (!isAvailable()) {
            return 0;
        }
        
        try {
            // Count documents across all company collections
            List<String> companyCollections = getCompanyCollections();
            int totalCount = 0;
            
            List<Float> dummyEmbedding = new ArrayList<>();
            for (int i = 0; i < 384; i++) {
                dummyEmbedding.add(0.0f);
            }
            
            for (String collection : companyCollections) {
                String collectionId = getCollectionId(collection);
                if (collectionId == null) {
                    continue;
                }
                
                Map<String, Object> request = new HashMap<>();
                request.put("query_embeddings", Arrays.asList(dummyEmbedding));
                request.put("n_results", 1000); // Large limit to get all documents
                request.put("include", Arrays.asList("metadatas"));
                
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<Map<String, Object>> httpRequest = new HttpEntity<>(request, headers);
            
                String url = chromaUrl + "/api/v1/collections/" + collectionId + "/query";
                ResponseEntity<Map> response = restTemplate.postForEntity(url, httpRequest, Map.class);
                
                if (response.getStatusCode().is2xxSuccessful()) {
                    Map<String, Object> body = response.getBody();
                    if (body != null && body.containsKey("ids")) {
                        List<List<String>> ids = (List<List<String>>) body.get("ids");
                        int collectionCount = (ids != null && !ids.isEmpty()) ? ids.get(0).size() : 0;
                        totalCount += collectionCount;
                        log.debug("Collection '{}' has {} documents", collection, collectionCount);
                    }
                }
            }
            
            return totalCount;
        } catch (Exception e) {
            log.warn("Failed to get document count: {}", e.getMessage());
        }
        
        return 0;
    }
    
    public List<VectorDocument> getAllDocuments(int offset, int limit) {
        if (!isAvailable()) {
            log.warn("ChromaDB not available, returning empty document list");
            return new ArrayList<>();
        }
        
        try {
            List<VectorDocument> allDocuments = new ArrayList<>();
            List<String> companyCollections = getCompanyCollections();
            
            // Use a dummy embedding to query all documents
            List<Float> dummyEmbedding = new ArrayList<>();
            for (int i = 0; i < 384; i++) {
                dummyEmbedding.add(0.0f);
            }
            
            for (String collection : companyCollections) {
                String collectionId = getCollectionId(collection);
                if (collectionId == null) {
                    continue;
                }
                
                Map<String, Object> request = new HashMap<>();
                request.put("query_embeddings", Arrays.asList(dummyEmbedding));
                request.put("n_results", Math.min(offset + limit, 1000)); // Get enough to cover offset + limit
                request.put("include", Arrays.asList("metadatas", "documents"));
                
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<Map<String, Object>> httpRequest = new HttpEntity<>(request, headers);
                
                String url = chromaUrl + "/api/v1/collections/" + collectionId + "/query";
                ResponseEntity<Map> response = restTemplate.postForEntity(url, httpRequest, Map.class);
                
                if (response.getStatusCode().is2xxSuccessful()) {
                    List<VectorDocument> collectionDocs = parseSearchResults(response.getBody(), collection);
                    allDocuments.addAll(collectionDocs);
                }
            }
            
            // Apply offset and limit manually since ChromaDB doesn't support pagination directly
            int start = Math.min(offset, allDocuments.size());
            int end = Math.min(offset + limit, allDocuments.size());
            
            if (start >= allDocuments.size()) {
                return new ArrayList<>();
            }
            
            return allDocuments.subList(start, end);
        } catch (Exception e) {
            log.error("Failed to get all documents: {}", e.getMessage(), e);
        }
        
        return new ArrayList<>();
    }
    
    public void deleteAll() {
        try {
            log.warn("WARNING: deleteAll() called - this will delete all documents from {} collections! Stack trace:", companyName);
            for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
                log.warn("  at {}", element);
            }
            
            // Get all company collections
            List<String> companyCollections = getCompanyCollections();
            
            // Delete each company collection
            for (String collection : companyCollections) {
                String collectionId = getCollectionId(collection);
                if (collectionId != null) {
                    String deleteUrl = chromaUrl + "/api/v1/collections/" + collectionId;
                    restTemplate.delete(deleteUrl);
                    log.info("Deleted collection '{}' to clear all data", collection);
                    
                    // Small delay to ensure deletion is complete
                    Thread.sleep(500);
                    
                    // Recreate the collection
                    ensureCollectionExists(collection);
                }
            }
            
            // Add another delay to ensure collections are ready
            Thread.sleep(500);
            
        } catch (Exception e) {
            log.error("Error deleting documents: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Generate embedding for text using the optimized embedding service
     * @param text The text to generate embedding for
     * @return List of float values representing the embedding
     */
    public List<Float> generateEmbedding(String text) {
        try {
            return optimizedEmbeddingService.generateEmbedding(text);
        } catch (Exception e) {
            log.error("Error generating embedding for text: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
}
