package com.health.chatbot.service;

import com.health.chatbot.model.ChatResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * In-memory query index service for fast logkups and pattern matching
 */
@Slf4j
@Service
public class QueryIndexService {
    
    // Exact match index
    private final ConcurrentHashMap<String, CachedResponse> exactMatchIndex = new ConcurrentHashMap<>();
    
    // Pattern-based routing
    private final Map<Pattern, String> queryPatterns = new LinkedHashMap<>();
    
    // Keyword to collection mapping
    private final Map<String, Set<String>> keywordToCollections = new HashMap<>();
    
    // Query statistics for optimization
    private final ConcurrentHashMap<String, AtomicLong> queryFrequency = new ConcurrentHashMap<>();
    
    // Normalized query cache
    private final ConcurrentHashMap<String, String> normalizedQueryCache = new ConcurrentHashMap<>();
    
    @PostConstruct
    public void initialize() {
        initializeQueryPatterns();
        initializeKeywordMappings();
        log.info("QueryIndexService initialized with {} patterns and {} keyword mappings", 
            queryPatterns.size(), keywordToCollections.size());
    }
    
    /**
     * Initialize query patterns for smart routing
     */
    private void initializeQueryPatterns() {
        // Case study patterns
        queryPatterns.put(Pattern.compile(".*\\b(case study|case studies|success story|client story|project)\\b.*", Pattern.CASE_INSENSITIVE), "case_studies");
        queryPatterns.put(Pattern.compile(".*\\b(migration|upgrade|modernization|transformation)\\b.*", Pattern.CASE_INSENSITIVE), "case_studies");
        
        // Service patterns
        queryPatterns.put(Pattern.compile(".*\\b(service|solution|offering|capability|expertise)\\b.*", Pattern.CASE_INSENSITIVE), "kaaspro_documents");
        queryPatterns.put(Pattern.compile(".*\\b(what do you|what can|how can you|your services)\\b.*", Pattern.CASE_INSENSITIVE), "kaaspro_documents");
        
        // Company info patterns
        queryPatterns.put(Pattern.compile(".*\\b(about|company|kaaspro|who are you|contact|location)\\b.*", Pattern.CASE_INSENSITIVE), "kaaspro_website");
        queryPatterns.put(Pattern.compile(".*\\b(blog|article|news|update)\\b.*", Pattern.CASE_INSENSITIVE), "kaaspro_website");
        
        // Technology patterns
        queryPatterns.put(Pattern.compile(".*\\b(java|python|oracle|vb6|dotnet|angular|react)\\b.*", Pattern.CASE_INSENSITIVE), "case_studies");
        queryPatterns.put(Pattern.compile(".*\\b(cloud|aws|azure|docker|kubernetes)\\b.*", Pattern.CASE_INSENSITIVE), "kaaspro_documents");
    }
    
    /**
     * Initialize keyword to collection mappings
     */
    private void initializeKeywordMappings() {
        // Case studies keywords
        addKeywordMapping("case", "case_studies");
        addKeywordMapping("study", "case_studies");
        addKeywordMapping("migration", "case_studies");
        addKeywordMapping("upgrade", "case_studies");
        addKeywordMapping("oracle", "case_studies");
        addKeywordMapping("vb6", "case_studies");
        addKeywordMapping("modernization", "case_studies");
        addKeywordMapping("transformation", "case_studies");
        addKeywordMapping("project", "case_studies");
        addKeywordMapping("client", "case_studies");
        
        // FAQ/Service keywords
        addKeywordMapping("service", "kaaspro_documents");
        addKeywordMapping("solution", "kaaspro_documents");
        addKeywordMapping("offering", "kaaspro_documents");
        addKeywordMapping("capability", "kaaspro_documents");
        addKeywordMapping("expertise", "kaaspro_documents");
        addKeywordMapping("technology", "kaaspro_documents");
        addKeywordMapping("development", "kaaspro_documents");
        addKeywordMapping("consulting", "kaaspro_documents");
        
        // Website keywords
        addKeywordMapping("about", "kaaspro_website");
        addKeywordMapping("company", "kaaspro_website");
        addKeywordMapping("kaaspro", "kaaspro_website");
        addKeywordMapping("contact", "kaaspro_website");
        addKeywordMapping("location", "kaaspro_website");
        addKeywordMapping("blog", "kaaspro_website");
        addKeywordMapping("article", "kaaspro_website");
    }
    
    private void addKeywordMapping(String keyword, String collection) {
        keywordToCollections.computeIfAbsent(keyword.toLowerCase(), k -> new HashSet<>()).add(collection);
    }
    
    /**
     * Get cached response for exact query match
     */
    public CachedResponse getExactMatch(String query) {
        String normalized = normalizeQuery(query);
        CachedResponse response = exactMatchIndex.get(normalized);
        
        if (response != null && !response.isExpired()) {
            log.debug("Exact match found for query: {}", query);
            recordQueryHit(query);
            return response;
        }
        
        return null;
    }
    
    /**
     * Store response in cache
     */
    public void cacheResponse(String query, ChatResponse response) {
        String normalized = normalizeQuery(query);
        exactMatchIndex.put(normalized, new CachedResponse(response, System.currentTimeMillis()));
        recordQueryHit(query);
        log.debug("Cached response for query: {}", query);
    }
    
    /**
     * Get suggested collection based on query pattern
     */
    public String getSuggestedCollection(String query) {
        // Check pattern matches
        for (Map.Entry<Pattern, String> entry : queryPatterns.entrySet()) {
            if (entry.getKey().matcher(query).matches()) {
                log.debug("Pattern match found for query '{}': collection '{}'", query, entry.getValue());
                return entry.getValue();
            }
        }
        
        // Check keyword matches
        String normalizedQuery = query.toLowerCase();
        Map<String, Integer> collectionScores = new HashMap<>();
        
        for (Map.Entry<String, Set<String>> entry : keywordToCollections.entrySet()) {
            if (normalizedQuery.contains(entry.getKey())) {
                for (String collection : entry.getValue()) {
                    collectionScores.merge(collection, 1, Integer::sum);
                }
            }
        }
        
        if (!collectionScores.isEmpty()) {
            String bestCollection = collectionScores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
            
            if (bestCollection != null) {
                log.debug("Keyword match found for query '{}': collection '{}'", query, bestCollection);
                return bestCollection;
            }
        }
        
        return null; // No specific collection suggested
    }
    
    /**
     * Get collections to prioritize based on query
     */
    public List<String> getPrioritizedCollections(String query) {
        String suggested = getSuggestedCollection(query);
        
        if (suggested != null) {
            // Return suggested collection first, then others
            List<String> prioritized = new ArrayList<>();
            prioritized.add(suggested);
            
            // Add other collections
            if (!"kaaspro_documents".equals(suggested)) prioritized.add("kaaspro_documents");
            if (!"case_studies".equals(suggested)) prioritized.add("case_studies");
            if (!"kaaspro_website".equals(suggested)) prioritized.add("kaaspro_website");
            
            return prioritized;
        }
        
        // Default order
        return Arrays.asList("kaaspro_documents", "case_studies", "kaaspro_website");
    }
    
    /**
     * Normalize query for consistent matching
     */
    private String normalizeQuery(String query) {
        return normalizedQueryCache.computeIfAbsent(query, q -> 
            q.toLowerCase()
                .trim()
                .replaceAll("\\s+", " ")
                .replaceAll("[^a-z0-9 ]", "")
        );
    }
    
    /**
     * Record query hit for statistics
     */
    private void recordQueryHit(String query) {
        queryFrequency.computeIfAbsent(query, k -> new AtomicLong()).incrementAndGet();
    }
    
    /**
     * Get top N most frequent queries
     */
    public List<String> getTopQueries(int n) {
        return queryFrequency.entrySet().stream()
            .sorted((e1, e2) -> Long.compare(e2.getValue().get(), e1.getValue().get()))
            .limit(n)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
    
    /**
     * Clear expired entries from cache
     */
    public void cleanupExpiredEntries() {
        int removed = 0;
        for (Map.Entry<String, CachedResponse> entry : exactMatchIndex.entrySet()) {
            if (entry.getValue().isExpired()) {
                exactMatchIndex.remove(entry.getKey());
                removed++;
            }
        }
        if (removed > 0) {
            log.info("Removed {} expired entries from query cache", removed);
        }
    }

    /**
     * Clear all cached queries and responses
     */
    public void clearAllCache() {
        int exactMatchSize = exactMatchIndex.size();
        int normalizedSize = normalizedQueryCache.size();

        exactMatchIndex.clear();
        normalizedQueryCache.clear();
        queryFrequency.clear();

        log.info("Cleared all query caches: {} exact matches, {} normalized queries",
            exactMatchSize, normalizedSize);
    }
    
    /**
     * Get cache statistics
     */
    public Map<String, Object> getCacheStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("exactMatchCacheSize", exactMatchIndex.size());
        stats.put("normalizedCacheSize", normalizedQueryCache.size());
        stats.put("totalQueries", queryFrequency.size());
        stats.put("topQueries", getTopQueries(10));
        return stats;
    }
    
    /**
     * Cached response wrapper
     */
    public static class CachedResponse {
        private final ChatResponse response;
        private final long timestamp;
        private static final long EXPIRY_TIME = 6 * 60 * 60 * 1000; // 6 hours
        
        public CachedResponse(ChatResponse response, long timestamp) {
            this.response = response;
            this.timestamp = timestamp;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - timestamp > EXPIRY_TIME;
        }
        
        public ChatResponse getResponse() {
            return response;
        }
        
        public long getTimestamp() {
            return timestamp;
        }
    }
}