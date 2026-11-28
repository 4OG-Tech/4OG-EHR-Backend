package com.health.chatbot.service;

import com.health.chatbot.entity.ChatHistory;
import com.health.chatbot.entity.ChatUser;
import com.health.chatbot.model.ChatRequest;
import com.health.chatbot.model.ChatResponse;
import com.health.chatbot.model.VectorDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UnifiedChatService {
    
    // Dedicated loggers for timing
    private static final Logger TRANSACTION_TIMING_LOG = LoggerFactory.getLogger("TRANSACTION_TIMING");
    private static final Logger STEP_TIMING_LOG = LoggerFactory.getLogger("STEP_TIMING");
    
    private final DirectChromaService directChromaService;
    private final ClaudeResponseService claudeResponseService;
    private final ChatHistoryService chatHistoryService;
    // private final FreshdeskService freshdeskService; // DISABLED - replaced with email notifications
    private final UserActivityService userActivityService;
    private final PromptInjectionDetectionService promptInjectionDetectionService;
    private final QueryIndexService queryIndexService;
    private final CompanyConfigService companyConfigService;
    
    @Value("${vector.search.max.results:3}")
    private int maxSearchResults;
    
    @Value("${chat.context.enabled:true}")
    private boolean contextEnabled;
    
    @Value("${chat.context.max.messages:10}")
    private int maxContextMessages;
    
    /**
     * Format time in human-readable format
     */
    private String formatTime(long milliseconds) {
        if (milliseconds < 100) {
            return "instant (" + milliseconds + "ms)";
        } else if (milliseconds < 1000) {
            return milliseconds + "ms";
        } else {
            return String.format("%.1f seconds (" + milliseconds + "ms)", milliseconds / 1000.0);
        }
    }
    
    /**
     * Get performance indicator for timing
     */
    private String getPerformanceIndicator(long milliseconds) {
        if (milliseconds < 100) return "⚡ INSTANT";
        if (milliseconds < 500) return "✓ FAST";
        if (milliseconds < 1000) return "→ MODERATE";
        if (milliseconds < 3000) return "⚠ SLOW";
        return "🔴 VERY SLOW";
    }
    
    /**
     * Ensure log file exists, create if deleted
     */
    private void ensureLogFileExists() {
        File logFile = new File("transaction-timing.log");
        if (!logFile.exists()) {
            try {
                boolean created = logFile.createNewFile();
                if (created) {
                    TRANSACTION_TIMING_LOG.info("Log file recreated at: " + new Date());
                    log.info("Transaction timing log file was recreated after being deleted");
                }
            } catch (IOException e) {
                log.error("Could not create transaction timing log file: " + e.getMessage());
            }
        }
    }
    
    // Cache disabled for methods that use userName to prevent name mixing between concurrent users
    // @Cacheable(value = "queryResponses", key = "#request.query + '_' + (#request.userId != null ? #request.userId : 'anonymous')", unless = "#result.found == false || #result.category == 'contact_required' || #result.category == 'contact_partial' || #result.category == 'contact_complete'")
    public ChatResponse processQuery(ChatRequest request) {
        log.info("Processing unified query: {} for user: {}", request.getQuery(), request.getUserId());
        
        // Start total transaction timing
        long transactionStartTime = System.currentTimeMillis();
        
        // Note: recordUserQuery moved after contact collection to only track actual questions
        
        // Contact info is now collected via contact form, always check for prompt injection
        long injectionStartTime = System.currentTimeMillis();
        if (promptInjectionDetectionService.detectInjection(request.getQuery())) {
            log.warn("Prompt injection detected for query: '{}' from user: {}", 
                request.getQuery(), request.getUserId());
            
            ChatResponse injectionResponse = new ChatResponse();
            injectionResponse.setQuery(request.getQuery());
            injectionResponse.setAnswer(promptInjectionDetectionService.getInjectionResponse());
            injectionResponse.setTimestamp(LocalDateTime.now().toString());
            injectionResponse.setFound(false);
            injectionResponse.setCategory("prompt_injection");
            injectionResponse.setSessionId(generateSessionId());
            injectionResponse.setFeedbackRequested(false);
            injectionResponse.setRelatedLinks(List.of()); // Ensure no related links for rejection
            
            // Save the injection attempt to history for audit purposes
            if (request.getUserId() != null && request.getSessionId() != null) {
                try {
                    chatHistoryService.saveMessage(
                        request.getUserId(),
                        request.getSessionId(),
                        request.getQuery(),
                        true, // isUserMessage
                        "prompt_injection",
                        "prompt_injection"
                    );
                    chatHistoryService.saveMessage(
                        request.getUserId(),
                        request.getSessionId(),
                        injectionResponse.getAnswer(),
                        false, // isUserMessage
                        "prompt_injection",
                        "prompt_injection"
                    );
                } catch (Exception e) {
                    log.error("Error saving injection attempt to history", e);
                }
            }
            
            long injectionTime = System.currentTimeMillis() - injectionStartTime;
            log.info("[TIMING] Prompt injection detection and response in {}", formatTime(injectionTime));
            STEP_TIMING_LOG.info("STEP|INJECTION_RESPONSE|user={}|query={}|time={}|detected=true", 
                request.getUserId(), request.getQuery(), formatTime(injectionTime));
            return injectionResponse;
        }
        long injectionTime = System.currentTimeMillis() - injectionStartTime;
        log.info("[TIMING] Prompt injection check completed in {} (no injection detected)", formatTime(injectionTime));
        
        // Contact collection disabled - set timing to 0
        long contactTime = 0;
        STEP_TIMING_LOG.info("STEP|INJECTION_CHECK|user={}|query={}|time={}|detected=false", 
            request.getUserId(), request.getQuery(), formatTime(injectionTime));
        
        // Check if ChromaDB is available
        if (!directChromaService.isAvailable()) {
            log.error("ChromaDB is not available - cannot process query");
            ChatResponse errorResponse = new ChatResponse();
            errorResponse.setQuery(request.getQuery());
            errorResponse.setAnswer("I apologize, but the knowledge base is currently unavailable. Please try again later or contact support.");
            errorResponse.setTimestamp(LocalDateTime.now().toString());
            errorResponse.setFound(false);
            errorResponse.setCategory("system_error");
            return errorResponse;
        }
        
        try {
            // Get query in lowercase for consistent checking throughout the method
            String queryLower = request.getQuery().toLowerCase();
            
            // Record user query for activity service
            if (request.getUserId() != null && !request.getUserId().trim().isEmpty()) {
                log.info("📝 Recording user query for activity service: {}", request.getUserId());
                userActivityService.recordUserQuery(request.getUserId(), request.getQuery());
            }
            
            // Step 1: Handle yes/no responses to sales escalation BEFORE vector search
            if (request.getUserId() != null) {
                // Check if this is a response to sales escalation
                if (isYesResponse(request.getQuery())) {
                    log.info("🎯 SALES ESCALATION - User said YES, creating sales ticket for user: {}", request.getUserId());
                    
                    // Get the last user message to use as context for the sales ticket
                    List<ChatHistory> recentMessages = chatHistoryService.getConversationContext(request.getUserId(), 5);
                    String originalQuery = "User expressed interest in sales connection";
                    
                    if (!recentMessages.isEmpty()) {
                        // Find the last user message before this yes response
                        for (int i = recentMessages.size() - 1; i >= 0; i--) {
                            ChatHistory msg = recentMessages.get(i);
                            if (msg.isUserMessage() && !isYesResponse(msg.getMessage()) && !isNoResponse(msg.getMessage())) {
                                originalQuery = msg.getMessage();
                                break;
                            }
                        }
                    }
                    
                    createSalesTicketForUser(request.getUserId(), originalQuery, request.getEnvironmentTag());
                    
                    ChatResponse yesResponse = new ChatResponse();
                    yesResponse.setQuery(request.getQuery());
                    yesResponse.setAnswer("Perfect! I've connected you with our sales team. Someone from our team will reach out to you shortly to discuss your requirements. Thank you for your interest!");
                    yesResponse.setTimestamp(LocalDateTime.now().toString());
                    yesResponse.setFound(true);
                    yesResponse.setCategory("sales_confirmed");
                    yesResponse.setSessionId(generateSessionId());
                    yesResponse.setFeedbackRequested(false);
                    yesResponse.setRelatedLinks(List.of());
                    
                    return yesResponse;
                    
                } else if (isNoResponse(request.getQuery())) {
                    log.info("🎯 SALES ESCALATION - User said NO to sales connection for user: {}", request.getUserId());
                    
                    ChatResponse noResponse = new ChatResponse();
                    noResponse.setQuery(request.getQuery());
                    noResponse.setAnswer("No problem! Feel free to continue asking questions about our services. I'm here to help!");
                    noResponse.setTimestamp(LocalDateTime.now().toString());
                    noResponse.setFound(true);
                    noResponse.setCategory("sales_declined");
                    noResponse.setSessionId(generateSessionId());
                    noResponse.setFeedbackRequested(false);
                    noResponse.setRelatedLinks(List.of());
                    
                    return noResponse;
                }
            }
            
            // Check in-memory index first for exact matches
            long cacheStartTime = System.currentTimeMillis();
            QueryIndexService.CachedResponse cachedResponse = queryIndexService.getExactMatch(request.getQuery());
            if (cachedResponse != null) {
                long cacheTime = System.currentTimeMillis() - cacheStartTime;
                log.info("Query served from in-memory index cache for: {}", request.getQuery());
                log.info("[TIMING] Cache lookup successful in {}", formatTime(cacheTime));
                STEP_TIMING_LOG.info("STEP|CACHE_HIT|user={}|query={}|time={}", 
                    request.getUserId(), request.getQuery(), formatTime(cacheTime));
                return cachedResponse.getResponse();
            }
            long cacheTime = System.currentTimeMillis() - cacheStartTime;
            log.info("[TIMING] Cache lookup completed in {} (no cache hit)", formatTime(cacheTime));
            STEP_TIMING_LOG.info("STEP|CACHE_MISS|user={}|query={}|time={}", 
                request.getUserId(), request.getQuery(), formatTime(cacheTime));
            
            // Step 2: Preprocess query to handle "you" references
            String preprocessedQuery = preprocessQuery(request.getQuery());
            
            // Performance monitoring - start timing
            long searchStartTime = System.currentTimeMillis();
            
            // Get relevant context from ChromaDB (both FAQs and blogs)
            List<VectorDocument> relevantContext = directChromaService.searchSimilarMultiCollection(
                preprocessedQuery, 
                maxSearchResults
            );
            
            // ENHANCED DEBUGGING: Show detailed results from each collection
            log.info("🔍 MULTI-COLLECTION DEBUG: Total results from all collections: {}", relevantContext.size());
            
            // Group results by collection category to see which collections returned what
            Map<String, List<VectorDocument>> resultsByCollection = relevantContext.stream()
                .collect(Collectors.groupingBy(doc -> doc.getCategory() != null ? doc.getCategory() : "unknown"));
            
            for (Map.Entry<String, List<VectorDocument>> entry : resultsByCollection.entrySet()) {
                String collection = entry.getKey();
                List<VectorDocument> docs = entry.getValue();
                String distances = docs.stream()
                    .limit(3)
                    .map(doc -> doc.getDistance() != null ? String.format("%.4f", doc.getDistance()) : "null")
                    .collect(Collectors.joining(", "));
                log.info("🔍 COLLECTION DEBUG: {} collection returned {} results, distances: [{}]", 
                    collection, docs.size(), distances);
                
                // Special focus on website collection (should have 1.08 distances)
                if ("content".equals(collection)) {
                    log.info("🎯 WEBSITE COLLECTION DETAILED: {} results with distances: {}", 
                        docs.size(),
                        docs.stream()
                            .limit(10) // Show all 10 results
                            .map(doc -> String.format("%.3f(%s)", 
                                doc.getDistance() != null ? doc.getDistance() : 0.0,
                                doc.getTitle().substring(0, Math.min(20, doc.getTitle().length()))))
                            .collect(Collectors.joining(", ")));
                    
                    // Check if any website results are below 1.35 threshold
                    long websiteUnder135 = docs.stream()
                        .filter(doc -> doc.getDistance() != null && doc.getDistance() < 1.35)
                        .count();
                    log.info("🎯 WEBSITE COLLECTION THRESHOLD: {}/{} documents under 1.35 threshold", 
                        websiteUnder135, docs.size());
                    
                    // Show the best website result
                    docs.stream()
                        .filter(doc -> doc.getDistance() != null)
                        .min((d1, d2) -> Double.compare(d1.getDistance(), d2.getDistance()))
                        .ifPresent(bestDoc -> log.info("🎯 WEBSITE BEST RESULT: distance={:.3f}, title='{}', content preview: '{}'",
                            bestDoc.getDistance(),
                            bestDoc.getTitle(),
                            bestDoc.getContent().substring(0, Math.min(100, bestDoc.getContent().length())) + "..."));
                }
            }
            
            long searchTime = System.currentTimeMillis() - searchStartTime;
            log.info("[TIMING] Vector search completed in {} {} for query: {} | Results: {}", 
                formatTime(searchTime), getPerformanceIndicator(searchTime), request.getQuery(), relevantContext.size());
            STEP_TIMING_LOG.info("STEP|VECTOR_SEARCH|user={}|query={}|time={}|results={}", 
                request.getUserId(), request.getQuery(), formatTime(searchTime), relevantContext.size());
            
            log.debug("Found {} relevant documents from ChromaDB", relevantContext.size());
            
            // PRODUCTION DEBUG: Enhanced logging for technologies query issues
            if (request.getQuery().toLowerCase().contains("technolog")) {
                log.warn("🚨 PRODUCTION DEBUG - TECHNOlogIES QUERY: '{}' returned {} results", 
                    request.getQuery(), relevantContext.size());
                
                if (!relevantContext.isEmpty()) {
                    log.warn("🚨 PRODUCTION DEBUG - First 5 results with distances:");
                    relevantContext.stream().limit(5).forEach(doc -> 
                        log.warn("   - Distance: {}, Title: '{}', Category: '{}', Content: '{}'", 
                            doc.getDistance(), 
                            doc.getTitle().substring(0, Math.min(50, doc.getTitle().length())),
                            doc.getCategory(),
                            doc.getContent().substring(0, Math.min(100, doc.getContent().length()))
                        )
                    );
                } else {
                    log.warn("🚨 PRODUCTION DEBUG - ZERO RESULTS FROM CHROMADB for 'technologies' query!");
                    log.warn("🚨 PRODUCTION DEBUG - This suggests ChromaDB connection or collection issues");
                }
            }
            
            // Check if we found relevant context and evaluate relevance quality
            if (relevantContext.isEmpty()) {
                log.warn("No relevant context found for query: {}", request.getQuery());
                ChatResponse noContextResponse = new ChatResponse();
                noContextResponse.setQuery(request.getQuery());
                noContextResponse.setAnswer("That topic falls outside the scope of what I can help with. Try asking me something related to our services.");
                noContextResponse.setTimestamp(LocalDateTime.now().toString());
                noContextResponse.setFound(false);
                noContextResponse.setCategory("no_context");
                noContextResponse.setSessionId(generateSessionId());
                noContextResponse.setFeedbackRequested(false);
                noContextResponse.setRelatedLinks(List.of()); // Ensure no related links for rejection
                return noContextResponse;
            }
            
            // Check if the documents found are actually relevant by examining their distance scores
            // If all documents have very high distance (low relevance), treat as unrelated query
            // log the distance scores to understand the threshold
            if (!relevantContext.isEmpty()) {
                log.info("Distance scores for query '{}': {}", request.getQuery(), 
                    relevantContext.stream()
                        .limit(3)
                        .map(doc -> String.format("%.4f", doc.getDistance()))
                        .collect(Collectors.joining(", ")));
            }
            
            // Check for extremely low relevance queries based on distance scores
            // Only filter out queries that have very high distances (indicating completely unrelated content)
            boolean hasHighQualityMatch = relevantContext.stream()
                .anyMatch(doc -> doc.getDistance() != null && doc.getDistance() < 1.35); // Should find website collection results with 1.08 distances
            
            log.info("🔍 THRESHOLD DEBUG: hasHighQualityMatch={}, threshold=1.35", hasHighQualityMatch);
            log.info("🔍 THRESHOLD DEBUG: Total documents received: {}", relevantContext.size());
            
            if (!relevantContext.isEmpty()) {
                log.info("🔍 THRESHOLD DEBUG: First 5 distances: {}", 
                    relevantContext.stream()
                        .limit(5)
                        .map(doc -> doc.getDistance() != null ? String.format("%.4f", doc.getDistance()) : "null")
                        .collect(Collectors.joining(", ")));
                
                // Show all distances under 1.5 with collection source info
                log.info("🔍 THRESHOLD DEBUG: All distances under 1.5: {}", 
                    relevantContext.stream()
                        .filter(doc -> doc.getDistance() != null && doc.getDistance() < 1.5)
                        .map(doc -> String.format("%.4f(%s|%s)", doc.getDistance(), 
                            doc.getCategory() != null ? doc.getCategory() : "unknown",
                            doc.getTitle().substring(0, Math.min(20, doc.getTitle().length()))))
                        .collect(Collectors.joining(", ")));
                        
                // Show website collection results specifically
                log.info("🔍 THRESHOLD DEBUG: Website collection results: {}", 
                    relevantContext.stream()
                        .filter(doc -> doc.getCategory() != null && doc.getCategory().equals("content"))
                        .map(doc -> String.format("%.4f(%s)", doc.getDistance(), doc.getTitle().substring(0, Math.min(20, doc.getTitle().length()))))
                        .collect(Collectors.joining(", ")));
                        
                // Count documents by distance ranges
                long countUnder135 = relevantContext.stream()
                    .filter(doc -> doc.getDistance() != null && doc.getDistance() < 1.35)
                    .count();
                long countUnder15 = relevantContext.stream()
                    .filter(doc -> doc.getDistance() != null && doc.getDistance() < 1.5)
                    .count();
                log.info("🔍 THRESHOLD DEBUG: Documents under 1.35: {}, under 1.5: {}", countUnder135, countUnder15);
            }
            
            if (!hasHighQualityMatch) {
                log.warn("No high-quality matches found for query: {}. Best distance: {}", 
                    request.getQuery(), 
                    relevantContext.isEmpty() ? "N/A" : relevantContext.get(0).getDistance());
                
                // Generate dynamic response based on available documents
                String dynamicResponse = generateDynamicLowRelevanceResponse(relevantContext);
                
                ChatResponse lowRelevanceResponse = new ChatResponse();
                lowRelevanceResponse.setQuery(request.getQuery());
                lowRelevanceResponse.setAnswer(dynamicResponse);
                lowRelevanceResponse.setTimestamp(LocalDateTime.now().toString());
                lowRelevanceResponse.setFound(false);
                lowRelevanceResponse.setCategory("low_relevance");
                lowRelevanceResponse.setSessionId(generateSessionId());
                lowRelevanceResponse.setFeedbackRequested(false);
                lowRelevanceResponse.setRelatedLinks(List.of()); // Ensure no related links for rejection
                return lowRelevanceResponse;
            }
            
            // Step 2: Smart link routing based on content source
            List<String> relatedLinks = generateSmartLinks(relevantContext, request.getQuery());
            
            // Step 3: Add blog statistics and context for blog-related queries
            String additionalContext = "";
            
            // Check if this is a count-related query
            if (queryLower.contains("count") || queryLower.contains("how many") ||
                queryLower.contains("number of") || queryLower.contains("exact count")) {
                
                long websiteDocuments = relevantContext.stream()
                    .filter(doc -> doc.getRelatedLink() != null && doc.getRelatedLink().contains("https://kaaspro.com"))
                    .map(VectorDocument::getRelatedLink)
                    .distinct()
                    .count();
                
                if (websiteDocuments > 0) {
                    additionalContext = "\n\nIMPORTANT CONTEXT: The " + companyConfigService.getCompanyDisplayName() + " website (" + companyConfigService.getCompanyWebsite() + ") contains comprehensive information about our services and solutions. " +
                        "When asked about services or company information, refer to the " + companyConfigService.getCompanyDisplayName() + " website content.";
                }
            }
            
            // Check if this is a website content query  
            long websiteContextCount = relevantContext.stream()
                .filter(doc -> doc.getRelatedLink() != null && doc.getRelatedLink().contains("https://kaaspro.com"))
                .count();
            
            boolean contentFromBlog = isTopResultFromBlog(relevantContext);
            if (websiteContextCount > 0 && contentFromBlog) {
                additionalContext += "\n\nNOTE: Many of the provided documents are from the " + companyConfigService.getCompanyDisplayName() + " website. " +
                    "Focus on the information in your response and mention the specific topics found.";
            }
            
            // Get conversation context if enabled and user ID is provided
            String conversationHistory = "";
            if (contextEnabled && request.isUseContext() && request.getUserId() != null && !request.getUserId().trim().isEmpty()) {
                conversationHistory = buildConversationHistory(request.getUserId());
                log.info("Retrieved conversation history for user {}: {} characters", request.getUserId(), conversationHistory.length());
            }
            
            // Note: Contact collection disabled - user name not available
            String userName = null;
            
            // Generate response using Claude with context
            log.info("🔍 DEBUG UnifiedChatService - About to call ClaudeResponseService:");
            log.info("   - Query: '{}'", preprocessedQuery);
            log.info("   - Context count: {}", relevantContext.size());
            log.info("   - Additional context length: {}", additionalContext.length());
            log.info("   - Has conversation history: {}", !conversationHistory.isEmpty());
            
            long claudeStartTime = System.currentTimeMillis();
            String claudeResponse;
            if (!conversationHistory.isEmpty()) {
                // Use the new method with conversation history
                claudeResponse = claudeResponseService.generateResponseWithHistory(
                    preprocessedQuery, 
                    relevantContext,
                    additionalContext,
                    conversationHistory,
                    userName,
                    request.getUserId()
                );
            } else {
                // Use the original method without history
                claudeResponse = claudeResponseService.generateResponse(
                    preprocessedQuery, 
                    relevantContext,
                    additionalContext,
                    userName,
                    request.getUserId()
                );
            }
            
            long claudeTime = System.currentTimeMillis() - claudeStartTime;
            log.info("[TIMING] Claude API took {} {} | Response length: {} chars", 
                formatTime(claudeTime), getPerformanceIndicator(claudeTime), claudeResponse.length());
            STEP_TIMING_LOG.info("STEP|CLAUDE_API|user={}|query={}|time={}|response_length={}", 
                request.getUserId(), request.getQuery(), formatTime(claudeTime), claudeResponse.length());
            log.debug("🔍 DEBUG UnifiedChatService - Claude response: '{}'", 
                claudeResponse.length() > 100 ? claudeResponse.substring(0, 100) + "..." : claudeResponse);
            
            // Note: Click here removal logic moved to after rejection response detection
            
            // Sanitize response to ensure industry-neutral language for rejection messages
            claudeResponse = sanitizeResponseForIndustryNeutrality(claudeResponse);
            
            // Step 4: Sales escalation disabled due to contact collection removal
            boolean shouldEscalateSales = false;
            
            
            // Step 5: Check if Claude's response indicates irrelevant content
            String lowerClaudeResponse = claudeResponse.toLowerCase();
            boolean isRejectionResponse = lowerClaudeResponse.contains("topic falls outside the scope") ||
                                        lowerClaudeResponse.contains("we apologize") ||
                                        lowerClaudeResponse.contains("i apologize") ||
                                        lowerClaudeResponse.contains("does not contain") ||
                                        lowerClaudeResponse.contains("not contain any information") ||
                                        lowerClaudeResponse.contains("no information") ||
                                        lowerClaudeResponse.contains("doesn't contain") ||
                                        lowerClaudeResponse.contains("no mention") ||
                                        lowerClaudeResponse.contains("don't have that specific information") ||
                                        lowerClaudeResponse.contains("don't have the specific") ||
                                        lowerClaudeResponse.contains("don't have specific information") ||
                                        lowerClaudeResponse.contains("do not have any information") ||
                                        lowerClaudeResponse.contains("we do not have");
            
            log.info("🚨 REJECTION DEBUG: Query: '{}', isRejectionResponse: {}, claudeResponse preview: '{}'", 
                request.getQuery(), isRejectionResponse, 
                claudeResponse.length() > 100 ? claudeResponse.substring(0, 100) + "..." : claudeResponse);
            
            // Remove "click here" phrases from blog responses and rejection responses  
            if (contentFromBlog || isRejectionResponse) {
                claudeResponse = claudeResponse.replaceAll("Please click here for more reference\\.?", "");
                claudeResponse = claudeResponse.replaceAll("Click here for more (?:information|details|reference)\\.?", "");
                claudeResponse = claudeResponse.replaceAll("Click here to read more\\.?", "");
                String responseType = contentFromBlog ? "blog response" : "rejection response";
                log.info("Removed click here phrases from {}", responseType);
            }
            
            boolean isRelevantResponse = !isRejectionResponse;
            
            // Step 6: Create unified response
            ChatResponse response = new ChatResponse();
            response.setQuery(request.getQuery());
            
            // If this is a sales escalation case, append the escalation question to the normal response
            if (shouldEscalateSales) {
                claudeResponse = claudeResponse + "\n\nWould you like me to connect you with a sales person to discuss your requirements in detail?";
                response.setAnswer(claudeResponse);
                response.setTimestamp(LocalDateTime.now().toString());
                response.setFound(true);
                response.setCategory("sales_escalation");
                response.setSessionId(generateSessionId());
                response.setFeedbackRequested(false);
                response.setRelatedLinks(List.of()); // No related links for sales escalation
            } else {
                response.setAnswer(claudeResponse);
                response.setTimestamp(LocalDateTime.now().toString());
                response.setFound(isRelevantResponse);
                
                // Set appropriate category based on response type
                if (isRejectionResponse) {
                    response.setCategory("low_relevance");
                    log.info("🚨 REJECTION RESPONSE: Setting found=false, category=low_relevance for query: '{}'", request.getQuery());
                } else {
                    response.setCategory("ai_response");
                }
                
                response.setSessionId(generateSessionId());
                response.setFeedbackRequested(false);
            }
            
            // Set related links based on relevance and content source (but not for sales escalation)
            if (!shouldEscalateSales) {
                List<String> finalLinks = isRelevantResponse ? relatedLinks : List.of();
                log.info("Setting finalLinks: isRelevantResponse={}, relatedLinks.size()={}, finalLinks.size()={}, finalLinks={}", 
                    isRelevantResponse, relatedLinks.size(), finalLinks.size(), finalLinks);
                if (isRejectionResponse) {
                    log.info("🚨 REJECTION RESPONSE: Forcing empty links for rejection response");
                }
                response.setRelatedLinks(finalLinks);
            }
            
            // Save the interaction to chat history if user ID is provided
            long historyStartTime = System.currentTimeMillis();
            if (request.getUserId() != null && !request.getUserId().trim().isEmpty()) {
                try {
                    // Ensure we have a session ID
                    String sessionId = request.getSessionId();
                    if (sessionId == null || sessionId.trim().isEmpty()) {
                        sessionId = response.getSessionId();
                    }
                    
                    // Save user query
                    log.debug("💾 Attempting to save user query for user: {}", request.getUserId());
                    chatHistoryService.saveMessage(
                        request.getUserId(),
                        sessionId,
                        request.getQuery(),
                        true, // isUserMessage
                        "unified", // searchMode
                        request.getCategory()
                    );
                    log.debug("✅ User query saved successfully");
                    
                    // Save bot response
                    log.debug("💾 Attempting to save bot response for user: {}", request.getUserId());
                    chatHistoryService.saveMessage(
                        request.getUserId(),
                        sessionId,
                        claudeResponse,
                        false, // isUserMessage
                        "unified", // searchMode
                        response.getCategory()
                    );
                    log.debug("✅ Bot response saved successfully");
                    
                    long historyTime = System.currentTimeMillis() - historyStartTime;
                    log.info("[TIMING] Chat history saved in {} for user: {}", formatTime(historyTime), request.getUserId());
                    STEP_TIMING_LOG.info("STEP|HISTORY_SAVE|user={}|query={}|time={}|status=success", 
                        request.getUserId(), request.getQuery(), formatTime(historyTime));
                } catch (Exception e) {
                    long historyTime = System.currentTimeMillis() - historyStartTime;
                    log.error("Failed to save chat history in {}: {}", formatTime(historyTime), e.getMessage(), e);
                    STEP_TIMING_LOG.info("STEP|HISTORY_SAVE|user={}|query={}|time={}|status=failed", 
                        request.getUserId(), request.getQuery(), formatTime(historyTime));
                    // Don't fail the response if history saving fails
                }
            }
            
            // Cache successful responses in query index
            long cacheStoreStartTime = System.currentTimeMillis();
            if (response.isFound() && !shouldEscalateSales) {
                queryIndexService.cacheResponse(request.getQuery(), response);
                long cacheStoreTime = System.currentTimeMillis() - cacheStoreStartTime;
                log.info("[TIMING] Query response cached in {}", formatTime(cacheStoreTime));
                STEP_TIMING_LOG.info("STEP|CACHE_STORE|user={}|query={}|time={}", 
                    request.getUserId(), request.getQuery(), formatTime(cacheStoreTime));
            }
            
            long totalTransactionTime = System.currentTimeMillis() - transactionStartTime;
            long processingTime = System.currentTimeMillis() - searchStartTime;
            
            // log comprehensive timing breakdown
            long historyTotalTime = (request.getUserId() != null) ? (System.currentTimeMillis() - historyStartTime) : 0;
            
            // Find the slowest step
            String slowestStep = "Claude API";
            long slowestTime = claudeTime;
            if (searchTime > slowestTime) { slowestStep = "Vector Search"; slowestTime = searchTime; }
            if (contactTime > slowestTime) { slowestStep = "Contact Collection"; slowestTime = contactTime; }
            double slowestPercentage = (slowestTime * 100.0) / totalTransactionTime;
            
            log.info("[TRANSACTION COMPLETE] Query: '{}' | Total: {} | {} was slowest ({:.0f}% of total time)", 
                request.getQuery(), 
                formatTime(totalTransactionTime),
                slowestStep,
                slowestPercentage);
            
            log.info("[TIMING BREAKDOWN] Injection: {} | Contact: {} | Cache: {} | Vector: {} | Claude: {} | History: {}",
                formatTime(injectionTime),
                formatTime(contactTime),
                formatTime(cacheTime),
                formatTime(searchTime),
                formatTime(claudeTime),
                formatTime(historyTotalTime));
            
            // Ensure log file exists before writing
            ensureLogFileExists();
            
            // log to dedicated transaction timing file with structured format
            TRANSACTION_TIMING_LOG.info("\n" +
                "========================================\n" +
                "TRANSACTION COMPLETED\n" +
                "User: {}\n" +
                "Query: \"{}\"\n" +
                "Total Time: {}\n" +
                "Performance: {}\n" +
                "Breakdown:\n" +
                "  - Injection Check: {}\n" +
                "  - Contact Check: {}\n" +
                "  - Cache lookup: {}\n" +
                "  - Vector Search: {} (found {} results)\n" +
                "  - Claude API: {} [{}% of total]\n" +
                "  - History Save: {}\n" +
                "Slowest Step: {} ({}% of total time)\n" +
                "Status: {}\n" +
                "========================================\n",
                request.getUserId() != null ? request.getUserId() : "anonymous",
                request.getQuery(),
                formatTime(totalTransactionTime),
                getPerformanceIndicator(totalTransactionTime),
                formatTime(injectionTime),
                formatTime(contactTime),
                formatTime(cacheTime),
                formatTime(searchTime), relevantContext.size(),
                formatTime(claudeTime), String.format("%.0f", (claudeTime * 100.0) / totalTransactionTime),
                formatTime(historyTotalTime),
                slowestStep, String.format("%.0f", slowestPercentage),
                isRelevantResponse ? "SUCCESS" : "LOW_RELEVANCE");
            
            return response;
            
        } catch (Exception e) {
            log.error("Error processing unified query: {}", e.getMessage(), e);
            
            // Return error response without fallback
            ChatResponse errorResponse = new ChatResponse();
            errorResponse.setQuery(request.getQuery());
            errorResponse.setAnswer("I encountered an error while processing your query. Please try again later or contact support if the issue persists.");
            errorResponse.setTimestamp(LocalDateTime.now().toString());
            errorResponse.setFound(false);
            errorResponse.setCategory("processing_error");
            return errorResponse;
        }
    }
    
    public boolean isServiceHealthy() {
        try {
            // Test ChromaDB connection and data availability
            boolean chromaAvailable = directChromaService.isAvailable();
            int documentCount = directChromaService.getDocumentCount();
            
            boolean healthy = chromaAvailable && documentCount > 0;
            
            log.info("Service health check: ChromaDB available={}, documents={}, healthy={}", 
                chromaAvailable, documentCount, healthy);
            
            return healthy;
        } catch (Exception e) {
            log.warn("Service health check failed: {}", e.getMessage());
            return false;
        }
    }
    
    private String generateSessionId() {
        return "session_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }
    
    @CacheEvict(value = "queryResponses", allEntries = true)
    public void clearQueryCache() {
        log.info("Clearing all query response cache entries");
        // Also clear the in-memory query index cache
        queryIndexService.clearAllCache();
    }
    
    /**
     * Builds conversation history string from recent messages
     */
    private String buildConversationHistory(String userId) {
        try {
            List<ChatHistory> recentMessages = chatHistoryService.getConversationContext(userId, maxContextMessages);
            
            if (recentMessages.isEmpty()) {
                log.debug("No conversation history found for user: {}", userId);
                return "";
            }
            
            StringBuilder historyBuilder = new StringBuilder();
            int messageCount = 0;
            int currentLength = 0;
            final int MAX_CONTEXT_LENGTH = 2000; // Maximum context length
            
            for (ChatHistory message : recentMessages) {
                String messageText = message.getMessage();
                if (messageText == null || messageText.trim().isEmpty()) {
                    continue;
                }
                
                // Prepare message format
                String formattedMessage;
                if (message.isUserMessage()) {
                    formattedMessage = "[User]: " + messageText.trim() + "\n\n";
                } else {
                    formattedMessage = "[Assistant]: " + messageText.trim() + "\n\n";
                }
                
                // Check if adding this message would exceed the length limit
                if (currentLength + formattedMessage.length() > MAX_CONTEXT_LENGTH) {
                    log.debug("Context length limit reached for user {}: {} characters", userId, currentLength);
                    break;
                }
                
                historyBuilder.append(formattedMessage);
                currentLength += formattedMessage.length();
                messageCount++;
            }
            
            String finalHistory = historyBuilder.toString().trim();
            log.debug("Built conversation history for user {}: {} messages, {} characters", 
                     userId, messageCount, finalHistory.length());
            
            return finalHistory;
        } catch (Exception e) {
            log.error("Error building conversation history for user {}: {}", userId, e.getMessage(), e);
            return "";
        }
    }
    
    /**
     * Generates standard fallback response for low relevance queries
     */
    private String generateDynamicLowRelevanceResponse(List<VectorDocument> relevantContext) {
        // For low relevance queries, always return the standard fallback message
        // This prevents the system from trying to extract services from unrelated content
        // Use industry-neutral language
        return companyConfigService.getHelpMessage();
    }
    
    /**
     * Sanitizes Claude's response to ensure industry-neutral language
     * Replaces any industry-specific mentions in rejection messages
     */
    private String sanitizeResponseForIndustryNeutrality(String response) {
        if (response == null) return response;
        
        // Check if this is a rejection/error response
        String lowerResponse = response.toLowerCase();
        boolean isRejectionResponse = lowerResponse.contains("cannot") || 
                                     lowerResponse.contains("unable") ||
                                     lowerResponse.contains("apologize") ||
                                     lowerResponse.contains("do not have") ||
                                     lowerResponse.contains("don't have") ||
                                     lowerResponse.contains("outside the scope") ||
                                     lowerResponse.contains("not related");
        
        if (isRejectionResponse) {
            // Replace healthcare-specific mentions with generic terms
            response = response.replaceAll("(?i)healthcare technology solutions", "technology solutions and services");
            response = response.replaceAll("(?i)healthcare technology", "technology");
            response = response.replaceAll("(?i)healthcare solutions", "services and solutions");
            response = response.replaceAll("(?i)healthcare services", "services");
            response = response.replaceAll("(?i)medical industry", "various industries");
            response = response.replaceAll("(?i)healthcare industry", "various industries");
            
            // Replace other industry-specific mentions
            response = response.replaceAll("(?i)financial technology", "technology");
            response = response.replaceAll("(?i)financial services", "services");
            response = response.replaceAll("(?i)banking solutions", "solutions");
            
            // log if we made any changes
            if (!response.equals(lowerResponse)) {
                log.debug("Sanitized response for industry neutrality");
            }
        }
        
        return response;
    }
    
    
    /**
     * Preprocesses user query to handle pronouns and improve search accuracy
     */
    private String preprocessQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return query;
        }
        
        String processedQuery = query;
        String companyName = companyConfigService.getCompanyDisplayName();
        String companyPossessive = companyConfigService.getCompanyPossessive();
        
        // Replace "you" and related pronouns with company name for better context matching
        // Handle various forms and contexts
        processedQuery = processedQuery.replaceAll("\\bhow can you help\\b", "how can " + companyName + " help");
        processedQuery = processedQuery.replaceAll("\\bwhat can you do\\b", "what can " + companyName + " do"); 
        processedQuery = processedQuery.replaceAll("\\bwhat do you offer\\b", "what does " + companyName + " offer");
        processedQuery = processedQuery.replaceAll("\\bwhat services do you provide\\b", "what services does " + companyName + " provide");
        processedQuery = processedQuery.replaceAll("\\bdo you have\\b", "does " + companyName + " have");
        processedQuery = processedQuery.replaceAll("\\bcan you help\\b", "can " + companyName + " help");
        processedQuery = processedQuery.replaceAll("\\bare you\\b", "is " + companyName);
        processedQuery = processedQuery.replaceAll("\\bwho are you\\b", "what is " + companyName);
        processedQuery = processedQuery.replaceAll("\\btell me about you\\b", "tell me about " + companyName);
        
        // More general "you" replacements for remaining cases
        processedQuery = processedQuery.replaceAll("\\byou\\b", companyName);
        processedQuery = processedQuery.replaceAll("\\byour\\b", companyPossessive);
        
        log.debug("Query preprocessed: '{}' -> '{}'", query, processedQuery);
        
        return processedQuery;
    }
    
    
    
    
    /**
     * Check if a query is sales-related and should trigger sales escalation
     */
    private boolean isSalesRelatedQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return false;
        }
        
        String lowerQuery = query.toLowerCase();
        String[] salesKeywords = {
            "sales", "price", "pricing", "cost", "quote", 
            "sell", "selling", "purchase", "buy", "buying", 
            "consultation", "contact", "demo", "trial", 
            "partner", "partnership", "reseller", "channel", "distributor", "affiliate", "agent",
            "steps", "rate"
        };
        
        for (String keyword : salesKeywords) {
            if (lowerQuery.contains(keyword)) {
                log.info("🎯 SALES DETECTION - Query '{}' contains sales keyword: '{}'", query, keyword);
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Check if user response is affirmative (yes) to sales escalation
     */
    private boolean isYesResponse(String response) {
        if (response == null || response.trim().isEmpty()) {
            return false;
        }
        
        String lowerResponse = response.toLowerCase().trim();
        
        // Simple yes responses only
        return lowerResponse.equals("yes") || lowerResponse.equals("yeah") || lowerResponse.equals("yep") ||
               lowerResponse.equals("y") || lowerResponse.equals("ok") || lowerResponse.equals("okay");
    }
    
    /**
     * Check if user response is negative (no) to sales escalation
     */
    private boolean isNoResponse(String response) {
        if (response == null || response.trim().isEmpty()) {
            return false;
        }
        
        String lowerResponse = response.toLowerCase().trim();
        
        // Simple no responses only
        return lowerResponse.equals("no") || lowerResponse.equals("nope") || lowerResponse.equals("n");
    }
    
    /**
     * Create a sales ticket in CRM for a user who said yes to sales escalation
     */
    private void createSalesTicketForUser(String userId, String originalQuery, String environmentTag) {
        log.info("❌ SALES ESCALATION - Disabled due to contact collection removal");
    }
    
    /**
     * Clear cached query responses for a specific user
     * @param userId The user ID to clear cache for
     */
    @CacheEvict(value = "queryResponses", key = "*_#userId")
    public void clearUserCache(String userId) {
        log.info("🗑️ UNIFIED CHAT SERVICE: Clearing user-specific cache for user: {}", userId);
        // The @CacheEvict annotation will handle clearing cache entries that match the pattern
    }
    
    /**
     * Generate smart links based on content source and query type
     */
    private List<String> generateSmartLinks(List<VectorDocument> relevantContext, String query) {
        if (relevantContext.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Count documents by collection source
        Map<String, Long> collectionCounts = relevantContext.stream()
            .filter(doc -> doc.getMetadata() != null && doc.getMetadata().get("collection_source") != null)
            .collect(Collectors.groupingBy(
                doc -> doc.getMetadata().get("collection_source").toString(),
                Collectors.counting()
            ));
        
        log.info("🔗 SMART LINKS DEBUG: Query '{}', Collection counts: {}", query, collectionCounts);
        
        // Check if majority content is from case studies
        long caseStudiesCount = collectionCounts.getOrDefault("case_studies", 0L);
        long whitePapersCount = collectionCounts.getOrDefault("white_papers", 0L);
        long totalDocs = relevantContext.size();
        
        // Case Studies: if >50% or top result is from case studies
        if (caseStudiesCount > totalDocs / 2 || isTopResultFromCollection(relevantContext, "case_studies")) {
            log.info("🔗 SMART LINKS: Directing to case studies page ({}% case studies content)", 
                Math.round(caseStudiesCount * 100.0 / totalDocs));
            return List.of("https://kaaspro.com/case-studies.html");
        }
        
        // White Papers: if >50% or top result is from white papers
        if (whitePapersCount > totalDocs / 2 || isTopResultFromCollection(relevantContext, "white_papers")) {
            log.info("🔗 SMART LINKS: Directing to white papers page ({}% white papers content)", 
                Math.round(whitePapersCount * 100.0 / totalDocs));
            return List.of("https://kaaspro.com/white-papers.html");
        }
        
        // Check for blog content (existing logic)
        boolean contentFromBlog = isTopResultFromBlog(relevantContext);
        if (contentFromBlog) {
            log.info("🔗 SMART LINKS: Blog content detected - no links shown");
            return new ArrayList<>();
        }
        
        // General case: Return single most relevant link from kaaspro documents using dynamic semantic matching
        String mostRelevantLink = getMostRelevantCompanyLink(relevantContext, query);
        if (mostRelevantLink != null) {
            log.info("🔗 SMART LINKS: Single most relevant link: {}", mostRelevantLink);
            return List.of(mostRelevantLink);
        }
        
        log.info("🔗 SMART LINKS: No relevant links found");
        return new ArrayList<>();
    }
    
    private boolean isTopResultFromCollection(List<VectorDocument> docs, String collectionName) {
        if (docs.isEmpty()) return false;
        VectorDocument topDoc = docs.get(0);
        if (topDoc.getMetadata() == null) return false;
        Object source = topDoc.getMetadata().get("collection_source");
        return collectionName.equals(source);
    }
    
    private boolean isTopResultFromBlog(List<VectorDocument> docs) {
        if (docs.isEmpty()) return false;
        VectorDocument topDoc = docs.get(0);
        return topDoc.getRelatedLink() != null && topDoc.getRelatedLink().contains("blog.75health.com");
    }
    
    private String getMostRelevantCompanyLink(List<VectorDocument> docs, String query) {
        if (docs.isEmpty()) return null;
        
        // Generate embedding for the query
        List<Float> queryEmbedding = directChromaService.generateEmbedding(query);
        if (queryEmbedding.isEmpty()) {
            log.warn("🔗 DYNAMIC LINKS: Failed to generate query embedding, falling back to distance-based selection");
            return docs.stream()
                .filter(doc -> doc.getRelatedLink() != null && 
                              !doc.getRelatedLink().trim().isEmpty() &&
                              !doc.getRelatedLink().contains("blog.75health.com"))
                .findFirst()
                .map(VectorDocument::getRelatedLink)
                .orElse(null);
        }
        
        // Calculate semantic similarity between query and each document
        double bestScore = -1.0;
        String bestLink = null;
        String bestReason = "";
        
        log.info("🔗 DYNAMIC LINKS: Analyzing {} documents for query: '{}'", docs.size(), query);
        
        for (int i = 0; i < docs.size(); i++) {
            VectorDocument doc = docs.get(i);
            
            // Skip documents without valid links
            if (doc.getRelatedLink() == null || 
                doc.getRelatedLink().trim().isEmpty() || 
                doc.getRelatedLink().contains("blog.75health.com")) {
                continue;
            }
            
            // Generate embedding for document content
            List<Float> docEmbedding = directChromaService.generateEmbedding(doc.getContent());
            if (docEmbedding.isEmpty()) continue;
            
            // Calculate cosine similarity
            double cosineSimilarity = calculateCosineSimilarity(queryEmbedding, docEmbedding);
            
            // Combine with inverse distance score (lower distance = higher relevance)
            double distanceScore = doc.getDistance() != null ? (1.0 / (1.0 + doc.getDistance())) : 0.5;
            
            // Combined score: semantic similarity (70%) + distance relevance (30%) + link specificity boost
            double combinedScore = (cosineSimilarity * 0.7) + (distanceScore * 0.3);
            
            // Add link specificity boost to prefer specialized pages over generic ones
            double linkSpecificityBoost = getLinkSpecificityBoost(doc.getRelatedLink(), query, doc.getContent());
            combinedScore += linkSpecificityBoost;
            
            String linkName = doc.getRelatedLink().substring(doc.getRelatedLink().lastIndexOf('/') + 1);
            String titlePreview = doc.getTitle().length() > 50 ? doc.getTitle().substring(0, 50) + "..." : doc.getTitle();
            log.info("🔗 Document {}: link={}, cosine={}, distance={}, boost={}, combined={}, title='{}'", 
                i+1, linkName, 
                String.format("%.4f", cosineSimilarity), 
                String.format("%.4f", distanceScore), 
                String.format("%.4f", linkSpecificityBoost), 
                String.format("%.4f", combinedScore), 
                titlePreview);
            
            if (combinedScore > bestScore) {
                bestScore = combinedScore;
                bestLink = doc.getRelatedLink();
                bestReason = String.format("cosine=%.4f, distance=%.4f, combined=%.4f", 
                    cosineSimilarity, distanceScore, combinedScore);
            }
        }
        
        if (bestLink != null) {
            log.info("🔗 DYNAMIC LINKS: Selected '{}' with score {} ({})", 
                bestLink.substring(bestLink.lastIndexOf('/') + 1), bestScore, bestReason);
        } else {
            log.warn("🔗 DYNAMIC LINKS: No suitable link found for query: '{}'", query);
        }
        
        return bestLink;
    }
    
    /**
     * Calculate cosine similarity between two embeddings
     * @param embedding1 First embedding vector
     * @param embedding2 Second embedding vector
     * @return Cosine similarity score between -1 and 1
     */
    private double calculateCosineSimilarity(List<Float> embedding1, List<Float> embedding2) {
        if (embedding1.size() != embedding2.size()) {
            log.warn("Embedding size mismatch: {} vs {}", embedding1.size(), embedding2.size());
            return 0.0;
        }
        
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        for (int i = 0; i < embedding1.size(); i++) {
            float val1 = embedding1.get(i);
            float val2 = embedding2.get(i);
            
            dotProduct += val1 * val2;
            norm1 += val1 * val1;
            norm2 += val2 * val2;
        }
        
        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0;
        }
        
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
    
    /**
     * Calculate link specificity boost based on query content and link relevance
     * @param link The related link URL
     * @param query The user query
     * @return Boost score (0.0 to 0.1) to add to combined score
     */
    private double getLinkSpecificityBoost(String link, String query, String documentContent) {
        if (link == null) return 0.0;
        
        String queryLower = query.toLowerCase();
        String linkLower = link.toLowerCase();
        String contentLower = documentContent != null ? documentContent.toLowerCase() : "";
        
        // Services-related queries should prefer service pages - VERY STRONG BOOST
        if (queryLower.contains("service") || queryLower.contains("software") || 
            queryLower.contains("development") || queryLower.contains("IT") ||
            queryLower.contains("provide") || queryLower.contains("offer") || 
            queryLower.contains("what do you") || queryLower.contains("solutions")) {
            
            if (linkLower.contains("service") || linkLower.contains("managed-it")) {
                // Extra boost if document content is also service-focused
                double contentBoost = 0.0;
                if (contentLower.contains("software development") || contentLower.contains("cloud solutions") ||
                    contentLower.contains("mobile app") || contentLower.contains("web development") ||
                    contentLower.contains("it services") || contentLower.contains("digital transformation")) {
                    contentBoost = 0.05; // Additional boost for service-rich content
                }
                return 0.25 + contentBoost; // VERY STRONG boost + content boost
            }
        }
        
        // Case studies queries should prefer case studies pages - STRONG BOOST
        if (queryLower.contains("case") || queryLower.contains("study") || 
            queryLower.contains("example") || queryLower.contains("project") ||
            queryLower.contains("client work") || queryLower.contains("portfolio")) {
            if (linkLower.contains("case-studies")) {
                return 0.15; // STRONG boost for case studies pages
            }
        }
        
        // White papers / research queries should prefer white papers pages - STRONG BOOST
        if (queryLower.contains("white") || queryLower.contains("paper") || 
            queryLower.contains("research") || queryLower.contains("report") ||
            queryLower.contains("whitepaper") || queryLower.contains("documentation")) {
            if (linkLower.contains("white-papers")) {
                return 0.15; // STRONG boost for white papers pages
            }
        }
        
        // About/company queries should prefer index pages - MODERATE BOOST
        if (queryLower.contains("about") || queryLower.contains("company") || 
            queryLower.contains("who are") || queryLower.contains("overview") ||
            queryLower.contains("kaaspro") || queryLower.contains("organization")) {
            if (linkLower.contains("index") || linkLower.contains("about")) {
                return 0.08; // Moderate boost for company info queries
            }
        }
        
        // VERY STRONG penalty for generic index.html on specific queries
        if ((queryLower.contains("service") || queryLower.contains("case") || 
             queryLower.contains("study") || queryLower.contains("specific") ||
             queryLower.contains("what do you") || queryLower.contains("provide") ||
             queryLower.contains("offer") || queryLower.contains("solutions")) && 
            linkLower.contains("index.html")) {
            return -0.10; // VERY STRONG penalty for generic pages on specific queries
        }
        
        return 0.0; // No boost
    }
}