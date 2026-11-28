package com.health.chatbot.controller;

import com.health.chatbot.service.DataLoadingService;
import com.health.chatbot.service.DirectChromaService;
import com.health.chatbot.model.VectorDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    
    
    private final DataLoadingService dataLoadingService;
    private final CacheManager cacheManager;
    private final DirectChromaService directChromaService;
    
    @PostMapping("/load-data")
    public ResponseEntity<Map<String, Object>> loadData() {
        log.info("Manual data loading requested");
        
        try {
            Map<String, Object> result = dataLoadingService.loadRagData();
            log.info("Data loading completed successfully");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Data loading failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
    
    @GetMapping("/data-status")
    public ResponseEntity<Map<String, Object>> getDataStatus() {
        log.info("Data status requested");
        
        try {
            Map<String, Object> status = dataLoadingService.getDataStatus();
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            log.error("Failed to get data status: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
    
    @PostMapping("/clear-data")
    public ResponseEntity<Map<String, Object>> clearData() {
        log.info("Data clearing requested");
        
        try {
            dataLoadingService.clearData();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Data cleared successfully",
                "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("Data clearing failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
    
    @PostMapping("/replace-data")
    public ResponseEntity<Map<String, Object>> replaceData() {
        log.info("Data replacement requested - will clear existing data and load new");
        
        try {
            Map<String, Object> result = dataLoadingService.replaceRagData();
            log.info("Data replacement completed");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Data replacement failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getHealth() {
        log.info("Health check requested");
        
        try {
            Map<String, Object> health = dataLoadingService.getSystemHealth();
            return ResponseEntity.ok(health);
        } catch (Exception e) {
            log.error("Health check failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
    
    @PostMapping("/cache/clear")
    public ResponseEntity<Map<String, Object>> clearAllCaches() {
        log.info("Clear all caches requested");
        
        try {
            // Get all cache names
            var cacheNames = cacheManager.getCacheNames();
            
            // Clear each cache
            for (String cacheName : cacheNames) {
                var cache = cacheManager.getCache(cacheName);
                if (cache != null) {
                    cache.clear();
                    log.info("Cleared cache: {}", cacheName);
                }
            }
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "All caches cleared successfully",
                "clearedCaches", cacheNames,
                "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("Cache clearing failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
    
    @PostMapping("/cache/clear/{cacheName}")
    public ResponseEntity<Map<String, Object>> clearSpecificCache(@PathVariable String cacheName) {
        log.info("Clear specific cache requested: {}", cacheName);
        
        try {
            var cache = cacheManager.getCache(cacheName);
            if (cache == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of(
                        "success", false,
                        "error", "Cache not found: " + cacheName,
                        "availableCaches", cacheManager.getCacheNames(),
                        "timestamp", System.currentTimeMillis()
                    ));
            }
            
            cache.clear();
            log.info("Cleared cache: {}", cacheName);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Cache cleared successfully",
                "cacheName", cacheName,
                "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("Cache clearing failed for {}: {}", cacheName, e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
    
    @GetMapping("/cache/status")
    public ResponseEntity<Map<String, Object>> getCacheStatus() {
        log.info("Cache status requested");
        
        try {
            var cacheNames = cacheManager.getCacheNames();
            var cacheInfo = cacheNames.stream()
                .collect(Collectors.toMap(
                    name -> name,
                    name -> {
                        var cache = cacheManager.getCache(name);
                        return Map.of(
                            "available", cache != null,
                            "type", cache != null ? cache.getClass().getSimpleName() : "N/A"
                        );
                    }
                ));
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "caches", cacheInfo,
                "totalCaches", cacheNames.size(),
                "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("Cache status check failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
    
    @GetMapping("/documents")
    public ResponseEntity<Map<String, Object>> getDocuments(
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "10") int limit) {
        log.info("Documents listing requested with offset={}, limit={}", offset, limit);
        
        try {
            Map<String, Object> documents = dataLoadingService.getDocuments(offset, limit);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("Failed to get documents: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
    
    /**
     * Blog management endpoints
     */
    @PostMapping("/blogs/ingest")
    public ResponseEntity<Map<String, Object>> ingestBlogs(
            @RequestParam(defaultValue = "true") boolean clearExisting) {
        log.info("Blog ingestion requested with clearExisting={}", clearExisting);
        
        try {
            // Execute Python blog ingestion service
            ProcessBuilder pb = new ProcessBuilder(
                "python3", 
                "blog_ingestion_service.py",
                "--ingest",
                clearExisting ? "--clear" : "--append"
            );
            pb.redirectErrorStream(true);
            
            Process process = pb.start();
            boolean finished = process.waitFor(60, java.util.concurrent.TimeUnit.SECONDS);
            
            if (!finished) {
                process.destroyForcibly();
                throw new RuntimeException("Blog ingestion timeout");
            }
            
            int exitCode = process.exitValue();
            if (exitCode != 0) {
                throw new RuntimeException("Blog ingestion failed with exit code: " + exitCode);
            }
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Blog ingestion started successfully",
                "clearExisting", clearExisting,
                "timestamp", System.currentTimeMillis()
            ));
            
        } catch (Exception e) {
            log.error("Blog ingestion failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
    
    @PostMapping("/blogs/refresh")
    public ResponseEntity<Map<String, Object>> refreshBlogs() {
        log.info("Blog refresh requested");
        return ingestBlogs(true); // Clear and reload
    }
    
    @GetMapping("/blogs/status")
    public ResponseEntity<Map<String, Object>> getBlogStatus() {
        log.info("Blog status requested");
        
        try {
            // Execute Python script to get blog collection stats
            ProcessBuilder pb = new ProcessBuilder(
                "python3", 
                "blog_ingestion_service.py",
                "--status"
            );
            pb.redirectErrorStream(true);
            
            Process process = pb.start();
            boolean finished = process.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            
            if (!finished) {
                process.destroyForcibly();
                throw new RuntimeException("Blog status check timeout");
            }
            
            // Read output
            String output = new String(process.getInputStream().readAllBytes());
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "status", output,
                "timestamp", System.currentTimeMillis()
            ));
            
        } catch (Exception e) {
            log.error("Blog status check failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
    
    @GetMapping("/blogs/list")
    public ResponseEntity<Map<String, Object>> listAllBlogs() {
        log.info("Blog list requested");
        
        try {
            // Get all blog documents from ChromaDB
            // This would need to be implemented in DirectChromaService
            // For now, return a simple response
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Blog listing feature - to be implemented",
                "timestamp", System.currentTimeMillis()
            ));
            
        } catch (Exception e) {
            log.error("Blog listing failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
    
    @GetMapping("/debug-technologies")
    public ResponseEntity<Map<String, Object>> debugTechnologies() {
        log.info("Production debug: Testing 'technologies' query");
        
        try {
            String testQuery = "what are the technologies";
            
            // Test direct ChromaDB search
            List<VectorDocument> results = directChromaService.searchSimilarMultiCollection(testQuery, 5);
            
            Map<String, Object> debugInfo = Map.of(
                "query", testQuery,
                "total_results", results.size(),
                "chromadb_available", directChromaService.isAvailable(),
                "first_3_results", results.stream().limit(3).map(doc -> Map.of(
                    "title", doc.getTitle().substring(0, Math.min(50, doc.getTitle().length())),
                    "category", doc.getCategory(),
                    "distance", doc.getDistance(),
                    "content_preview", doc.getContent().substring(0, Math.min(100, doc.getContent().length()))
                )).toList(),
                "timestamp", System.currentTimeMillis()
            );
            
            log.warn("🚨 PRODUCTION DEBUG RESULTS: {}", debugInfo);
            return ResponseEntity.ok(debugInfo);
            
        } catch (Exception e) {
            log.error("Technologies debug failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                ));
        }
    }
}