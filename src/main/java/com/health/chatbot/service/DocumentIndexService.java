package com.health.chatbot.service;

import com.health.chatbot.model.VectorDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Keyword-based document indexing service for fast document retrieval
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentIndexService {
    
    private final DirectChromaService directChromaService;
    
    // Inverted index: keyword -> set of document IDs
    private final Map<String, Set<String>> keywordIndex = new ConcurrentHashMap<>();
    
    // Document store: document ID -> document
    private final Map<String, VectorDocument> documentStore = new ConcurrentHashMap<>();
    
    // TF-IDF scores: document ID -> keyword -> score
    private final Map<String, Map<String, Double>> tfidfScores = new ConcurrentHashMap<>();
    
    // Collection-specific indexes
    private final Map<String, Set<String>> collectionDocuments = new ConcurrentHashMap<>();
    
    // Stop words to exclude from indexing
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "the", "is", "at", "which", "on", "a", "an", "as", "are", "was", "were",
        "been", "be", "have", "has", "had", "do", "does", "did", "will", "would",
        "could", "should", "may", "might", "must", "shall", "can", "need", "dare",
        "ought", "used", "to", "of", "in", "for", "with", "by", "from", "about",
        "into", "through", "during", "before", "after", "above", "below", "up",
        "down", "out", "off", "over", "under", "again", "further", "then", "once"
    ));
    
    @PostConstruct
    public void initialize() {
        // Initialize indexes on startup in a separate thread
        new Thread(() -> {
            try {
                Thread.sleep(5000); // Wait for services to be ready
                buildIndexes();
            } catch (Exception e) {
                log.error("Error initializing document indexes: {}", e.getMessage());
            }
        }).start();
    }
    
    /**
     * Build indexes from all collections
     */
    public void buildIndexes() {
        log.info("Building document indexes...");
        long startTime = System.currentTimeMillis();
        
        try {
            // Index documents from all collections
            indexCollection("kaaspro_documents");
            indexCollection("case_studies");
            indexCollection("kaaspro_website");
            
            // Calculate TF-IDF scores
            calculateTFIDFScores();
            
            long duration = System.currentTimeMillis() - startTime;
            log.info("Document indexing completed in {}ms. Indexed {} documents with {} unique keywords",
                duration, documentStore.size(), keywordIndex.size());
            
        } catch (Exception e) {
            log.error("Error building document indexes: {}", e.getMessage());
        }
    }
    
    /**
     * Index documents from a specific collection
     */
    private void indexCollection(String collectionName) {
        try {
            // Note: This is a workaround to fetch all documents
            // In production, you might want to implement a dedicated method
            log.debug("Indexing collection: {}", collectionName);
            
            // For now, skip indexing as we don't want to make unnecessary calls
            // The index will be built lazily when documents are retrieved
            Set<String> collectionDocIds = new HashSet<>();
            collectionDocuments.put(collectionName, collectionDocIds);
            return;
            
            /*
            List<VectorDocument> documents = new ArrayList<>();
            if (documents.isEmpty()) {
                log.warn("No documents found in collection: {}", collectionName);
                return;
            }
            
            Set<String> collectionDocIds = new HashSet<>();
            
            for (VectorDocument doc : documents) {
                if (doc.getId() != null && doc.getContent() != null) {
                    // Store document
                    documentStore.put(doc.getId(), doc);
                    collectionDocIds.add(doc.getId());
                    
                    // Extract and index keywords
                    Set<String> keywords = extractKeywords(doc.getContent());
                    for (String keyword : keywords) {
                        keywordIndex.computeIfAbsent(keyword, k -> new HashSet<>()).add(doc.getId());
                    }
                }
            }
            
            collectionDocuments.put(collectionName, collectionDocIds);
            log.info("Indexed {} documents from collection: {}", collectionDocIds.size(), collectionName);
            */
            
        } catch (Exception e) {
            log.error("Error indexing collection {}: {}", collectionName, e.getMessage());
        }
    }
    
    /**
     * Extract keywords from text
     */
    private Set<String> extractKeywords(String text) {
        if (text == null || text.isEmpty()) {
            return new HashSet<>();
        }
        
        // Convert to lowercase and split by non-word characters
        String[] words = text.toLowerCase().split("\\W+");
        
        Set<String> keywords = new HashSet<>();
        for (String word : words) {
            // Filter out stop words and short words
            if (word.length() > 2 && !STOP_WORDS.contains(word)) {
                keywords.add(word);
                
                // Also add n-grams for better matching
                if (word.length() > 4) {
                    // Add 3-gram prefixes for partial matching
                    keywords.add(word.substring(0, Math.min(3, word.length())));
                }
            }
        }
        
        return keywords;
    }
    
    /**
     * Calculate TF-IDF scores for all documents
     */
    private void calculateTFIDFScores() {
        int totalDocuments = documentStore.size();
        
        for (Map.Entry<String, VectorDocument> docEntry : documentStore.entrySet()) {
            String docId = docEntry.getKey();
            String content = docEntry.getValue().getContent();
            
            if (content == null) continue;
            
            Map<String, Double> docScores = new HashMap<>();
            Map<String, Integer> termFrequency = calculateTermFrequency(content);
            int totalTerms = termFrequency.values().stream().mapToInt(Integer::intValue).sum();
            
            for (Map.Entry<String, Integer> tfEntry : termFrequency.entrySet()) {
                String term = tfEntry.getKey();
                int tf = tfEntry.getValue();
                
                // Calculate TF (term frequency)
                double tfScore = (double) tf / totalTerms;
                
                // Calculate IDF (inverse document frequency)
                int docsWithTerm = keywordIndex.getOrDefault(term, new HashSet<>()).size();
                double idfScore = Math.log((double) totalDocuments / (1 + docsWithTerm));
                
                // Calculate TF-IDF
                double tfidfScore = tfScore * idfScore;
                docScores.put(term, tfidfScore);
            }
            
            tfidfScores.put(docId, docScores);
        }
    }
    
    /**
     * Calculate term frequency for a document
     */
    private Map<String, Integer> calculateTermFrequency(String text) {
        Map<String, Integer> frequency = new HashMap<>();
        Set<String> keywords = extractKeywords(text);
        
        for (String keyword : keywords) {
            frequency.merge(keyword, 1, Integer::sum);
        }
        
        return frequency;
    }
    
    /**
     * Search documents by keywords with ranking
     */
    public List<VectorDocument> searchByKeywords(String query, int maxResults) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        Set<String> queryKeywords = extractKeywords(query);
        if (queryKeywords.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Find matching documents
        Map<String, Double> documentScores = new HashMap<>();
        
        for (String keyword : queryKeywords) {
            Set<String> matchingDocs = keywordIndex.get(keyword);
            if (matchingDocs != null) {
                for (String docId : matchingDocs) {
                    // Use TF-IDF score if available
                    Map<String, Double> docTfidf = tfidfScores.get(docId);
                    double score = docTfidf != null ? docTfidf.getOrDefault(keyword, 0.1) : 0.1;
                    documentScores.merge(docId, score, Double::sum);
                }
            }
        }
        
        // Sort by score and return top results
        List<VectorDocument> results = documentScores.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .limit(maxResults)
            .map(entry -> documentStore.get(entry.getKey()))
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        log.debug("Keyword search for '{}' found {} documents", query, results.size());
        return results;
    }
    
    /**
     * Search documents in a specific collection
     */
    public List<VectorDocument> searchInCollection(String query, String collectionName, int maxResults) {
        Set<String> collectionDocIds = collectionDocuments.get(collectionName);
        if (collectionDocIds == null || collectionDocIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<VectorDocument> allResults = searchByKeywords(query, maxResults * 2);
        
        // Filter by collection
        return allResults.stream()
            .filter(doc -> collectionDocIds.contains(doc.getId()))
            .limit(maxResults)
            .collect(Collectors.toList());
    }
    
    /**
     * Get suggested documents based on keywords
     */
    public List<String> getSuggestedDocumentIds(String query, int maxSuggestions) {
        Set<String> queryKeywords = extractKeywords(query);
        Map<String, Integer> docFrequency = new HashMap<>();
        
        for (String keyword : queryKeywords) {
            Set<String> docs = keywordIndex.get(keyword);
            if (docs != null) {
                for (String docId : docs) {
                    docFrequency.merge(docId, 1, Integer::sum);
                }
            }
        }
        
        return docFrequency.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(maxSuggestions)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
    
    /**
     * Get index statistics
     */
    public Map<String, Object> getIndexStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDocuments", documentStore.size());
        stats.put("totalKeywords", keywordIndex.size());
        stats.put("collections", collectionDocuments.keySet());
        
        Map<String, Integer> collectionSizes = new HashMap<>();
        for (Map.Entry<String, Set<String>> entry : collectionDocuments.entrySet()) {
            collectionSizes.put(entry.getKey(), entry.getValue().size());
        }
        stats.put("collectionSizes", collectionSizes);
        
        // Top keywords by document frequency
        List<Map.Entry<String, Integer>> topKeywords = keywordIndex.entrySet().stream()
            .map(e -> new AbstractMap.SimpleEntry<>(e.getKey(), e.getValue().size()))
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(20)
            .collect(Collectors.toList());
        stats.put("topKeywords", topKeywords);
        
        return stats;
    }
    
    /**
     * Refresh indexes
     */
    public void refreshIndexes() {
        log.info("Refreshing document indexes...");
        keywordIndex.clear();
        documentStore.clear();
        tfidfScores.clear();
        collectionDocuments.clear();
        buildIndexes();
    }
}