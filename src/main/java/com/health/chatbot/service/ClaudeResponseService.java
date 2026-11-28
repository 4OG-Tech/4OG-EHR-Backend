package com.health.chatbot.service;

import com.health.chatbot.config.ClaudeEmbeddingConfig;
import com.health.chatbot.model.VectorDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClaudeResponseService {
    
    @Value("${claude.api.key}")
    private String claudeApiKey;
    
    @Value("${claude.embedding.model:claude-3-haiku-20240307}")
    private String claudeModel;
    
    @Value("${company.name:75health}")
    private String companyName;
    
    @Value("${company.display.name:75Health}")
    private String companyDisplayName;
    
    private final WebClient webClient;
    
    @Cacheable(value = "claudeResponses", key = "#userQuery + '_' + (#relevantContext != null ? #relevantContext.size() : 0)", 
               unless = "#result == null || #result.length() < 10")
    public String generateResponse(String userQuery, List<VectorDocument> relevantContext) {
        try {
            // Check if API key is properly configured
            if (claudeApiKey == null || claudeApiKey.equals("REPLACE_WITH_YOUR_VALID_CLAUDE_API_KEY") || claudeApiKey.trim().isEmpty()) {
                log.warn("Claude API key is not properly configured. Using fallback response.");
                return generateFallbackResponse(userQuery, relevantContext);
            }
            
            String contextText = buildContextText(relevantContext);
            String prompt = buildPrompt(userQuery, contextText);
            
            log.info("=== CLAUDE REQUEST DEBUG START ===");
            log.info("User Query: {}", userQuery);
            log.info("Context Documents Count: {}", relevantContext != null ? relevantContext.size() : 0);
            if (relevantContext != null && !relevantContext.isEmpty()) {
                log.info("Context Documents Details:");
                for (int i = 0; i < relevantContext.size(); i++) {
                    VectorDocument doc = relevantContext.get(i);
                    log.info("  Document {}: Title='{}', Category='{}', Content Length={}", 
                        i + 1, doc.getTitle(), doc.getCategory(), doc.getContent().length());
                }
            }
            log.info("Complete Prompt Sent to Claude:\n{}", prompt);
            log.debug("Generating response for query: {}", userQuery);
            log.debug("Context documents: {}", relevantContext != null ? relevantContext.size() : 0);
            
            // Smart token adjustment for queries that need complete URLs
            int maxTokens = determineOptimalTokens(userQuery, relevantContext);
            
            Map<String, Object> requestBody = Map.of(
                "model", claudeModel,
                "max_tokens", maxTokens,
                "temperature", 0.7,
                "messages", List.of(
                    Map.of(
                        "role", "user",
                        "content", prompt
                    )
                )
            );
            
            log.debug("Making Claude API request with key: {}...", claudeApiKey.substring(0, Math.min(20, claudeApiKey.length())));
            log.debug("Request body: {}", requestBody);
            
            Map<String, Object> response = webClient.post()
                    .uri("https://api.anthropic.com/v1/messages")
                    .header("x-api-key", claudeApiKey)
                    .header("anthropic-version", "2023-06-01")
                    .header("content-type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            log.info("Claude Raw Response: {}", response);
            
            if (response != null && response.containsKey("content")) {
                List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
                if (!content.isEmpty()) {
                    String responseText = (String) content.get(0).get("text");
                    log.info("Claude Response Text: {}", responseText);
                    log.info("=== CLAUDE REQUEST DEBUG END ===");
                    
                    // Write to file
                    writeClaudeInteractionToFile(userQuery, relevantContext, null, prompt, responseText);
                    
                    log.debug("Generated response length: {}", responseText.length());
                    return responseText;
                }
            }
            
            return "We apologize for the technical difficulty. Please try again.";
            
        } catch (Exception e) {
            log.error("Error generating response with Claude: {}", e.getMessage(), e);
            return generateFallbackResponse(userQuery, relevantContext);
        }
    }
    
    // Overloaded method with additional context - backward compatibility (WARNING: may cache across users)
    public String generateResponse(String userQuery, List<VectorDocument> relevantContext, String additionalContext) {
        return generateResponse(userQuery, relevantContext, additionalContext, null, null);
    }
    
    // Overloaded method with userName but no userId - backward compatibility (WARNING: may cache across users)
    public String generateResponse(String userQuery, List<VectorDocument> relevantContext, String additionalContext, String userName) {
        return generateResponse(userQuery, relevantContext, additionalContext, userName, null);
    }
    
    
    // Overloaded method with additional context and userName - add caching
    @Cacheable(value = "claudeResponsesWithContext", 
               key = "#userQuery + '_' + (#relevantContext != null ? #relevantContext.size() : 0) + '_' + (#additionalContext != null ? #additionalContext.hashCode() : 0) + '_' + (#userName != null ? #userName.hashCode() : 0) + '_' + (#userId != null ? #userId.hashCode() : 'anonymous')", 
               unless = "#result == null || #result.length() < 10")
    public String generateResponse(String userQuery, List<VectorDocument> relevantContext, String additionalContext, String userName, String userId) {
        try {
            // Get initial response
            String initialResponse = generateInitialResponse(userQuery, relevantContext, additionalContext, userName);
            
            // Start grammar validation asynchronously (but still wait for it)
            CompletableFuture<String> validationFuture = validateAndFixResponseAsync(initialResponse, userName);
            
            // Wait for validation to complete (maintaining same behavior, but with potential for optimization)
            return validationFuture.get();
        } catch (Exception e) {
            log.error("Error in generateResponse: {}", e.getMessage(), e);
            return generateFallbackResponse(userQuery, relevantContext);
        }
    }
    
    private String generateInitialResponse(String userQuery, List<VectorDocument> relevantContext, String additionalContext, String userName) {
        try {
            // Check if API key is properly configured
            if (claudeApiKey == null || claudeApiKey.equals("REPLACE_WITH_YOUR_VALID_CLAUDE_API_KEY") || claudeApiKey.trim().isEmpty()) {
                log.warn("Claude API key is not properly configured. Using fallback response.");
                return generateFallbackResponse(userQuery, relevantContext);
            }
            
            String contextText = buildContextText(relevantContext);
            // Append additional context if provided
            if (additionalContext != null && !additionalContext.trim().isEmpty()) {
                contextText += additionalContext;
            }
            String prompt = buildPrompt(userQuery, contextText, userName);
            
            log.info("=== CLAUDE REQUEST DEBUG START (with additional context) ===");
            log.info("User Query: {}", userQuery);
            log.info("Context Documents Count: {}", relevantContext != null ? relevantContext.size() : 0);
            log.info("Additional Context: {}", additionalContext);
            if (relevantContext != null && !relevantContext.isEmpty()) {
                log.info("Context Documents Details:");
                for (int i = 0; i < relevantContext.size(); i++) {
                    VectorDocument doc = relevantContext.get(i);
                    log.info("  Document {}: Title='{}', Category='{}', Content Length={}", 
                        i + 1, doc.getTitle(), doc.getCategory(), doc.getContent().length());
                }
            }
            log.info("Complete Prompt Sent to Claude:\n{}", prompt);
            log.debug("Generating response for query: {}", userQuery);
            log.debug("Context documents: {}", relevantContext != null ? relevantContext.size() : 0);
            log.debug("Additional context provided: {}", additionalContext != null && !additionalContext.trim().isEmpty());
            
            // Smart token adjustment for queries that need complete URLs
            int maxTokens = determineOptimalTokens(userQuery, relevantContext);
            
            Map<String, Object> requestBody = Map.of(
                "model", claudeModel,
                "max_tokens", maxTokens,
                "temperature", 0.7,
                "messages", List.of(
                    Map.of(
                        "role", "user",
                        "content", prompt
                    )
                )
            );
            
            log.debug("Making Claude API request with key: {}...", claudeApiKey.substring(0, Math.min(claudeApiKey.length(), 15)));
            log.debug("Request body: {}", requestBody);
            
            Map<String, Object> response = webClient.post()
                .uri("https://api.anthropic.com/v1/messages")
                .header("x-api-key", claudeApiKey)
                .header("anthropic-version", "2023-06-01")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
            
            log.info("Claude Raw Response: {}", response);
            
            if (response != null && response.containsKey("content")) {
                List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
                if (!content.isEmpty()) {
                    String responseText = (String) content.get(0).get("text");
                    log.info("Claude Response Text: {}", responseText);
                    log.info("=== CLAUDE REQUEST DEBUG END ===");
                    
                    // Write to file
                    writeClaudeInteractionToFile(userQuery, relevantContext, additionalContext, prompt, responseText);
                    
                    log.debug("Generated response length: {}", responseText.length());
                    return responseText;
                }
            }
            
            return "We apologize for the technical difficulty. Please try again.";
            
        } catch (Exception e) {
            log.error("Error generating response with Claude: {}", e.getMessage(), e);
            return generateFallbackResponse(userQuery, relevantContext);
        }
    }
    
    private String buildContextText(List<VectorDocument> relevantContext) {
        if (relevantContext == null || relevantContext.isEmpty()) {
            return "No relevant context available.";
        }
        
        final int MAX_CONTENT_LENGTH = 1500; // Increased limit to allow more context for complete responses
        
        StringBuilder contextBuilder = new StringBuilder();
        int totalContentLength = 0;
        
        for (int i = 0; i < relevantContext.size(); i++) {
            VectorDocument doc = relevantContext.get(i);
            contextBuilder.append(String.format("Document %d:\n", i + 1));
            contextBuilder.append(String.format("Title: %s\n", doc.getTitle()));
            contextBuilder.append(String.format("Category: %s\n", doc.getCategory()));
            
            // Limit and truncate content for better Claude API performance
            String content = doc.getContent();
            if (content != null) {
                if (content.length() > MAX_CONTENT_LENGTH) {
                    content = content.substring(0, MAX_CONTENT_LENGTH) + "...";
                }
                contextBuilder.append(String.format("Content: %s\n", content));
                totalContentLength += content.length();
            } else {
                contextBuilder.append("Content: [No content available]\n");
            }
            
            contextBuilder.append("\n---\n\n");
        }
        
        log.debug("Built context with {} documents, total content length: {} characters", 
                 relevantContext.size(), totalContentLength);
        
        return contextBuilder.toString();
    }
    
    private String buildPrompt(String userQuery, String contextText) {
        return buildPrompt(userQuery, contextText, null);
    }
    
    /**
     * Common method that builds the shared instructions for both prompt types
     * This eliminates ~95% duplication between buildPrompt and buildPromptWithConversationHistory
     */
    private String buildCommonPromptSections(String userName) {
        String nameInstruction = "";
        if (userName != null && !userName.trim().isEmpty()) {
            nameInstruction = String.format("Use the user's name \"%s\" naturally when appropriate. IMPORTANT: Use this name EXACTLY as provided - do NOT change its spelling even if it looks like a typo (e.g., keep 'sheik' as 'sheik', not 'sheikh').", userName);
        }
        
        // Direct company voice prompt template
        return """
            You are %s. Respond directly as the company using first-person pronouns (we, our, us). Be conversational and direct, not formal like customer service.
            
            CRITICAL RULES:
            1. Only answer using the provided context documents. Never add information not in the context.
            2. Always respond as the company itself - use "We", "Our", "We offer", "We provide" etc.
            3. Be direct and conversational, avoid lengthy formal explanations.
            4. Sound natural and friendly, like the company is speaking directly.
            5. Write in natural paragraph form with complete, flowing sentences. Never use bullet points, numbered lists, or any formatting like "1.", "2.", "-", "*", or "•".
            6. NEVER add phrases like "For more details", "Click here", "Please let us know", closing statements, or follow-up prompts - the interface handles these. EXCEPTION: Extract WhatsApp URLs without the prefix.
            7. When mentioning URLs: State websites directly (e.g., "Our website is 75health.com"). For WhatsApp, provide: "WhatsApp: https://api.whatsapp.com/send/?phone=919566674451".
            8. When users use "you", "your", "yours", "yourself", or "yourselves", interpret these as referring to %s (the company).
            9. Maintain consistent use of %s throughout your response when referring to the company.
            10. Keep responses concise and directly focused on answering the user's specific question without unnecessary elaboration.
            11. CRITICAL: Always end with complete sentences. Stop writing before reaching the token limit to ensure no sentence cuts off. Prefer shorter complete responses over longer incomplete ones.
            12. Monitor your response length and stop early to avoid mid-sentence cutoffs. Quality over quantity - complete thoughts are mandatory.
            13. CRITICAL: Keep responses to maximum 8-9 complete sentences total. No exceptions.
            14. STRICT: Cover maximum 3 main points only. Do not elaborate extensively.
            15. MANDATORY: Each response must fit within 9-10 lines of text. Stop writing before exceeding this length.
            
            If the context contains relevant information, use it to answer directly and naturally.
            If the context doesn't contain enough relevant information, respond with: "We don't have that specific information available in our current resources."
            
            %s
            
            %%s
            """.formatted(companyDisplayName, companyDisplayName, companyDisplayName, nameInstruction);
    }
    
    private String buildPrompt(String userQuery, String contextText, String userName) {
        // Use the common prompt template with context-specific content
        String commonPrompt = buildCommonPromptSections(userName);
        String contextSection = String.format("""
            Context:
            %s
            
            Question: %s
            """, contextText != null ? contextText : "No relevant context available.", userQuery);
        
        return String.format(commonPrompt, contextSection);
    }
    
    public String buildPromptWithConversationHistory(String userQuery, String contextText, String conversationHistory) {
        return buildPromptWithConversationHistory(userQuery, contextText, conversationHistory, null);
    }
    
    public String buildPromptWithConversationHistory(String userQuery, String contextText, String conversationHistory, String userName) {
        // Use the common prompt template with history-specific content
        String commonPrompt = buildCommonPromptSections(userName);
        String historyContextSection = String.format("""
            Previous conversation:
            %s
            
            Knowledge base info:
            %s
            
            Current question: %s
            """, conversationHistory != null ? conversationHistory : "No previous conversation.", 
                 contextText != null ? contextText : "No relevant context available.", 
                 userQuery);
        
        return String.format(commonPrompt, historyContextSection);
    }
    
    private String generateFallbackResponse(String userQuery, List<VectorDocument> relevantContext) {
        log.info("Generating fallback response");
        
        if (relevantContext == null || relevantContext.isEmpty()) {
            return "We don't have that specific information available in our current resources.";
        }
        
        // Focus on the most relevant document (first one) for targeted response
        VectorDocument bestMatch = relevantContext.get(0);
        
        // Return content from the database without modification
        String content = bestMatch.getContent();
        if (content != null && !content.isEmpty()) {
            // Truncate if too long but keep database content
            if (content.length() > 1000) {
                content = content.substring(0, 1000) + "...";
            }
            return content;
        }
        
        return "We don't have that specific information available in our current resources.";
    }
    
    public String generateSimpleResponse(String userQuery) {
        return generateResponse(userQuery, null);
    }
    
    
    
    /**
     * Async version of validateAndFixResponse for parallel processing
     */
    @Async
    public CompletableFuture<String> validateAndFixResponseAsync(String response, String userName) {
        String result = validateAndFixResponse(response, userName);
        return CompletableFuture.completedFuture(result);
    }
    
    /**
     * Checks for grammatical errors and fixes the response - cached to avoid repeated validation
     */
    @Cacheable(value = "grammarValidation", key = "#response.hashCode() + '_' + (#userName != null ? #userName.hashCode() : 0)", 
               unless = "#result == null || #result.length() < 10")
    private String validateAndFixResponse(String response, String userName) {
        try {
            if (response == null || response.trim().isEmpty()) {
                log.warn("GRAMMAR CHECK: Response is empty or null");
                return response;
            }
            
            // Use Claude to check for grammatical errors and incomplete responses
            String grammarCheckPrompt = String.format("""
                Check this response for grammatical errors, completeness, and adherence to guidelines:
                
                Response: %s
                %s
                
                Check for:
                1. Grammar, spelling, and punctuation errors (but NEVER correct proper names or usernames)
                2. Proper capitalization
                3. Professional tone
                4. Presence of "At " + companyDisplayName + "" (should not be there)
                5. Correct use of "we/us/our" perspective
                6. Check if the response ends mid-sentence or appears incomplete
                7. Look for responses that end abruptly (e.g., ending with "of", "the", "and", prepositions, or incomplete thoughts)
                8. Verify the response provides a complete answer to the question
                9. IMPORTANT: Do NOT flag proper names or usernames as spelling errors - preserve them exactly as written
                
                If there are ANY grammatical errors, incomplete sentences, or the phrase "At " + companyDisplayName + "" appears, respond with:
                ERRORS_FOUND: [list the errors including incomplete sentences]
                
                If the response is grammatically perfect, complete, and follows all guidelines, respond with:
                NO_ERRORS
                
                Be strict - even minor errors or incomplete sentences should be flagged.
                BUT: Never flag proper names or usernames as errors, even if they appear to be "misspelled".
                """, response,
                (userName != null && !userName.trim().isEmpty()) ? 
                "User's name is: " + userName + " - This name must be preserved exactly as-is, do NOT mark it as a spelling error." : "");
            
            Map<String, Object> checkRequestBody = Map.of(
                "model", claudeModel,
                "max_tokens", 200,
                "temperature", 0.1, // Very low temperature for consistent checking
                "messages", List.of(
                    Map.of(
                        "role", "user",
                        "content", grammarCheckPrompt
                    )
                )
            );
            
            Map<String, Object> checkResponse = webClient.post()
                .uri("https://api.anthropic.com/v1/messages")
                .header("x-api-key", claudeApiKey)
                .header("anthropic-version", "2023-06-01")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(checkRequestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
            
            if (checkResponse != null && checkResponse.containsKey("content")) {
                List<Map<String, Object>> content = (List<Map<String, Object>>) checkResponse.get("content");
                if (!content.isEmpty()) {
                    String checkResult = (String) content.get(0).get("text");
                    
                    // Check if errors were found
                    if (checkResult.contains("ERRORS_FOUND")) {
                        log.error("GRAMMAR CHECK: Errors found in response: {}", checkResult);
                        log.error("GRAMMAR CHECK: Original response: '{}'", response);
                        
                        // Fix the response
                        String fixPrompt = String.format("""
                            Fix this response that has grammatical errors or is incomplete:
                            
                            Original response: %s
                            
                            Errors found: %s
                            
                            Rewrite the response to:
                            1. Fix grammatical and punctuation errors (but NEVER change proper names or usernames)
                            2. Remove any instances of "At " + companyDisplayName + "" - start with "We" instead
                            3. Maintain professional tone using "we/us/our"
                            4. Complete any incomplete sentences or thoughts
                            5. Ensure the response fully answers the question
                            6. If the response was truncated, provide a complete, coherent response
                            7. Ensure perfect grammar and proper capitalization
                            8. CRITICAL: Preserve ALL proper names exactly as they appear - do NOT "correct" names
                            
                            Provide ONLY the corrected and completed response, nothing else.
                            %s
                            """, response, checkResult,
                            (userName != null && !userName.trim().isEmpty()) ? 
                            "The user's name is \"" + userName + "\" - preserve this EXACTLY as-is, do NOT change its spelling (even if it looks like a typo)." : "");
                        
                        Map<String, Object> fixRequestBody = Map.of(
                            "model", claudeModel,
                            "max_tokens", 250,
                            "temperature", 0.3,
                            "messages", List.of(
                                Map.of(
                                    "role", "user",
                                    "content", fixPrompt
                                )
                            )
                        );
                        
                        Map<String, Object> fixResponse = webClient.post()
                            .uri("https://api.anthropic.com/v1/messages")
                            .header("x-api-key", claudeApiKey)
                            .header("anthropic-version", "2023-06-01")
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(fixRequestBody)
                            .retrieve()
                            .bodyToMono(Map.class)
                            .block();
                        
                        if (fixResponse != null && fixResponse.containsKey("content")) {
                            List<Map<String, Object>> fixContent = (List<Map<String, Object>>) fixResponse.get("content");
                            if (!fixContent.isEmpty()) {
                                String fixedResponse = (String) fixContent.get(0).get("text");
                                log.info("GRAMMAR CHECK: Response corrected - Original: '{}', Fixed: '{}'", response, fixedResponse);
                                return fixedResponse;
                            }
                        }
                        
                        log.error("GRAMMAR CHECK: Failed to fix response, returning original");
                        return response;
                        
                    } else {
                        log.debug("GRAMMAR CHECK: Response passed all checks");
                        return response; // Response is grammatically correct
                    }
                }
            }
            
            // If grammar check fails, return original
            log.warn("GRAMMAR CHECK: Unable to check grammar, returning original response");
            return response;
            
        } catch (Exception e) {
            log.error("GRAMMAR CHECK: Exception during grammar check: {}", e.getMessage(), e);
            return response; // Return original on error
        }
    }
    
    // New method to generate response with conversation history - add caching
    @Cacheable(value = "claudeResponsesWithHistory", 
               key = "#userQuery + '_' + (#relevantContext != null ? #relevantContext.size() : 0) + '_' + (#conversationHistory != null ? #conversationHistory.hashCode() : 0) + '_' + (#userName != null ? #userName.hashCode() : 0) + '_' + (#userId != null ? #userId.hashCode() : 'anonymous')", 
               unless = "#result == null || #result.length() < 10")
    public String generateResponseWithHistory(String userQuery, List<VectorDocument> relevantContext, 
                                            String additionalContext, String conversationHistory, String userId) {
        return generateResponseWithHistory(userQuery, relevantContext, additionalContext, conversationHistory, null, userId);
    }
    
    // Backward compatibility method (WARNING: may cache across users if userName is null)
    public String generateResponseWithHistory(String userQuery, List<VectorDocument> relevantContext, 
                                            String additionalContext, String conversationHistory) {
        return generateResponseWithHistory(userQuery, relevantContext, additionalContext, conversationHistory, null, null);
    }
    
    public String generateResponseWithHistory(String userQuery, List<VectorDocument> relevantContext, 
                                            String additionalContext, String conversationHistory, String userName, String userId) {
        try {
            // Check if API key is properly configured
            if (claudeApiKey == null || claudeApiKey.equals("REPLACE_WITH_YOUR_VALID_CLAUDE_API_KEY") || claudeApiKey.trim().isEmpty()) {
                log.warn("Claude API key is not properly configured. Using fallback response.");
                return generateFallbackResponse(userQuery, relevantContext);
            }
            
            String contextText = buildContextText(relevantContext);
            // Append additional context if provided
            if (additionalContext != null && !additionalContext.trim().isEmpty()) {
                contextText += additionalContext;
            }
            
            // Use the prompt with conversation history
            String prompt = buildPromptWithConversationHistory(userQuery, contextText, conversationHistory, userName);
            
            log.info("=== CLAUDE REQUEST DEBUG (with conversation history) ===");
            log.info("User Query: {}", userQuery);
            log.info("Has Conversation History: {}", conversationHistory != null && !conversationHistory.isEmpty());
            log.info("Context Documents Count: {}", relevantContext != null ? relevantContext.size() : 0);
            log.info("Additional Context: {}", additionalContext);
            
            // Smart token adjustment for queries that need complete URLs
            int maxTokens = determineOptimalTokens(userQuery, relevantContext);
            
            Map<String, Object> requestBody = Map.of(
                "model", claudeModel,
                "max_tokens", maxTokens,
                "temperature", 0.7,
                "messages", List.of(
                    Map.of(
                        "role", "user",
                        "content", prompt
                    )
                )
            );
            
            Map<String, Object> response = webClient.post()
                .uri("https://api.anthropic.com/v1/messages")
                .header("x-api-key", claudeApiKey)
                .header("anthropic-version", "2023-06-01")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
            
            log.info("Claude Raw Response: {}", response);
            
            if (response != null && response.containsKey("content")) {
                List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
                if (!content.isEmpty()) {
                    String responseText = (String) content.get(0).get("text");
                    log.info("Claude Response Text: {}", responseText);
                    
                    // Write to file with conversation history
                    writeClaudeInteractionToFile(userQuery, relevantContext, 
                        additionalContext + "\nConversation History:\n" + conversationHistory, 
                        prompt, responseText);
                    
                    // Validate and fix the response asynchronously (but wait for result)
                    CompletableFuture<String> validationFuture = validateAndFixResponseAsync(responseText, userName);
                    return validationFuture.get();
                }
            }
            
            return "We apologize for the technical difficulty. Please try again.";
            
        } catch (Exception e) {
            log.error("Error generating response with Claude: {}", e.getMessage(), e);
            return generateFallbackResponse(userQuery, relevantContext);
        }
    }
    
    private void writeClaudeInteractionToFile(String userQuery, List<VectorDocument> relevantContext, 
                                            String additionalContext, String prompt, String claudeResponse) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String fileName = "/home/yogesh/Desktop/Client-Chatbot/backend/claude_interactions.txt";
            
            try (FileWriter writer = new FileWriter(fileName, true)) {
                writer.write("================================================================================\n");
                writer.write("CLAUDE INTERACTION - " + timestamp + "\n");
                writer.write("================================================================================\n\n");
                
                writer.write("USER QUERY:\n");
                writer.write(userQuery + "\n\n");
                
                writer.write("CONTEXT DOCUMENTS (" + (relevantContext != null ? relevantContext.size() : 0) + "):\n");
                if (relevantContext != null && !relevantContext.isEmpty()) {
                    for (int i = 0; i < relevantContext.size(); i++) {
                        VectorDocument doc = relevantContext.get(i);
                        writer.write("Document " + (i + 1) + ":\n");
                        writer.write("  Title: " + doc.getTitle() + "\n");
                        writer.write("  Category: " + doc.getCategory() + "\n");
                        writer.write("  Content Length: " + doc.getContent().length() + " characters\n");
                        writer.write("  Content: " + doc.getContent() + "\n\n");
                    }
                } else {
                    writer.write("No context documents provided.\n\n");
                }
                
                if (additionalContext != null && !additionalContext.trim().isEmpty()) {
                    writer.write("ADDITIONAL CONTEXT:\n");
                    writer.write(additionalContext + "\n\n");
                }
                
                writer.write("COMPLETE PROMPT SENT TO CLAUDE:\n");
                writer.write(prompt + "\n\n");
                
                writer.write("CLAUDE RESPONSE:\n");
                writer.write(claudeResponse + "\n\n");
                
                writer.write("================================================================================\n\n\n");
                writer.flush();
            }
        } catch (IOException e) {
            log.error("Failed to write Claude interaction to file: {}", e.getMessage());
        }
    }
    
    /**
     * Determines the optimal token count based on query type and context content.
     * Uses 300 tokens for all queries to allow more detailed responses.
     */
    private int determineOptimalTokens(String userQuery, List<VectorDocument> relevantContext) {
        if (userQuery == null) {
            return 300; // Default tokens
        }
        
        String queryLower = userQuery.toLowerCase();
        
        // Check if query is related to support/contact
        boolean isContactQuery = queryLower.contains("contact") ||
                               queryLower.contains("support") ||
                               queryLower.contains("help") ||
                               queryLower.contains("whatsapp") ||
                               queryLower.contains("reach") ||
                               queryLower.contains("connect") ||
                               queryLower.contains("speak") ||
                               queryLower.contains("talk");
        
        // Check if context contains WhatsApp URLs
        boolean hasWhatsAppUrl = false;
        if (relevantContext != null) {
            for (VectorDocument doc : relevantContext) {
                if (doc.getContent() != null && doc.getContent().toLowerCase().contains("whatsapp.com")) {
                    hasWhatsAppUrl = true;
                    break;
                }
            }
        }
        
        // Use higher token count if it's a contact query OR if context has WhatsApp URLs
        if (isContactQuery || hasWhatsAppUrl) {
            log.debug("Using enhanced tokens (300) for query: '{}' (contact query: {}, has WhatsApp: {})",
                     userQuery, isContactQuery, hasWhatsAppUrl);
            return 300;
        }

        log.debug("Using standard tokens (300) for query: '{}'", userQuery);
        return 300;
    }
}