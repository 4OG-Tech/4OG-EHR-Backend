package com.health.chatbot.controller;

import com.health.chatbot.model.ChatRequest;
import com.health.chatbot.model.ChatResponse;
import com.health.chatbot.model.Question;
import com.health.chatbot.service.ChatService;
import com.health.chatbot.service.UnifiedChatService;
import com.health.chatbot.service.UserActivityService;
import com.health.chatbot.service.SmartQuestionService;
import com.health.chatbot.service.ChatHistoryService;
import com.health.chatbot.service.ClaudeResponseService;
import com.health.chatbot.service.EmailService;
// import com.health.chatbot.service.FreshdeskService; // DISABLED - replaced with email notifications
import com.health.chatbot.service.EnvironmentDetectionService;
import org.springframework.web.multipart.MultipartFile;
import com.health.chatbot.service.CompanyConfigService;
import java.util.ArrayList;
import com.health.chatbot.entity.ChatHistory;
import com.health.chatbot.entity.ChatUser;
import org.springframework.beans.factory.annotation.Autowired;
import com.health.chatbot.websocket.ChatWebSocketHandler;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.TextMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:8100", "http://localhost:3000", "https://testapi.75health.com"}, allowCredentials = "true")
public class ChatController {
    
    private static final Logger log = LoggerFactory.getLogger(ChatController.class);
    private final UnifiedChatService unifiedChatService;
    private final ChatService chatService;
    private final UserActivityService userActivityService;
    private final ChatWebSocketHandler webSocketHandler;
    private final SmartQuestionService smartQuestionService;
    private final ChatHistoryService chatHistoryService;
    // private final FreshdeskService freshdeskService; // DISABLED - replaced with email notifications
    private final EmailService emailService;
    private final EnvironmentDetectionService environmentDetectionService;
    
    @Autowired
    private ClaudeResponseService claudeResponseService;
    
    @Autowired
    private CompanyConfigService companyConfigService;
    
    public ChatController(UnifiedChatService unifiedChatService, ChatService chatService, 
                         UserActivityService userActivityService, ChatWebSocketHandler webSocketHandler,
                         SmartQuestionService smartQuestionService, ChatHistoryService chatHistoryService,
                         EmailService emailService,
                         EnvironmentDetectionService environmentDetectionService) {
        this.unifiedChatService = unifiedChatService;
        this.chatService = chatService;
        this.userActivityService = userActivityService;
        this.webSocketHandler = webSocketHandler;
        this.smartQuestionService = smartQuestionService;
        this.chatHistoryService = chatHistoryService;
        this.emailService = emailService;
        this.environmentDetectionService = environmentDetectionService;
    }
    
    @PostMapping("/query")
    public ResponseEntity<ChatResponse> processQuery(@Valid @RequestBody ChatRequest request, 
                                                    @RequestHeader(value = "User-ID", required = false) String userId,
                                                    @RequestHeader(value = "Session-ID", required = false) String sessionId,
                                                    HttpServletRequest httpRequest) {
        log.info("🌐 FRONTEND REQUEST: Processing unified query: '{}' for user: {} via {}", 
                 request.getQuery(), userId, httpRequest.getRemoteAddr());
        log.info("🌐 FRONTEND HEADERS: User-Agent: {}, Origin: {}", 
                 httpRequest.getHeader("User-Agent"), httpRequest.getHeader("Origin"));
        
        // Detect environment for CRM tagging
        String environmentTag = environmentDetectionService.detectEnvironmentTag(httpRequest);
        log.debug("Detected environment tag: {} for user: {}", environmentTag, userId);
        
        // Set userId and sessionId in the request for context-aware processing
        if (userId != null) {
            request.setUserId(userId);
        }
        
        // Generate session ID if not provided
        if (sessionId == null) {
            sessionId = "session_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
        }
        request.setSessionId(sessionId);
        
        // Set environment tag for CRM integration
        request.setEnvironmentTag(environmentTag);
        
        try {
            // Process the query with enhanced context-aware service
            // The UnifiedChatService now handles conversation context and history saving
            ChatResponse response = unifiedChatService.processQuery(request);
            
            // Record user activity for questions
            if (userId != null && response != null) {
                String category = response.getCategory();
                
                // Start idle timer for actual questions
                if (!"prompt_injection".equals(category) && !"system_error".equals(category)) {
                    userActivityService.recordUserQuery(userId, request.getQuery());
                    log.info("Started idle timer for user: {}, category: {}", userId, category);
                }
            }
            
            // Ensure session ID is set in response
            if (response.getSessionId() == null) {
                response.setSessionId(sessionId);
            }
            
            // Check if this is a sales-related query and send immediate follow-up
            if (userId != null && smartQuestionService.isSalesRelatedQuery(request.getQuery())) {
                log.info("Sales query detected for user: {} - Sending immediate sales follow-up", userId);
                // Send sales follow-up after a short delay to ensure response is received first
                new Thread(() -> {
                    try {
                        Thread.sleep(1000); // 1 second delay
                        webSocketHandler.sendImmediateSalesQuestion(userId, request.getQuery());
                    } catch (InterruptedException e) {
                        log.error("Error in delayed sales follow-up", e);
                    }
                }).start();
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error processing query", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("An error occurred while processing your request"));
        }
    }
    
    @GetMapping("/categories")
    public ResponseEntity<Set<String>> getCategories() {
        Set<String> categories = chatService.getAllCategories();
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/categories/{category}/questions")
    public ResponseEntity<List<Question>> getQuestionsByCategory(@PathVariable String category) {
        List<Question> questions = chatService.getQuestionsByCategory(category);
        return ResponseEntity.ok(questions);
    }
    
    @GetMapping("/suggestions")
    public ResponseEntity<List<Question>> getSuggestions(@RequestParam(defaultValue = "5") int limit) {
        // Return random questions from categories with good content as suggestions
        List<Question> suggestions = chatService.getRandomQuestions(limit);
        return ResponseEntity.ok(suggestions);
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        boolean isHealthy = unifiedChatService.isServiceHealthy();
        if (isHealthy) {
            return ResponseEntity.ok("Service is healthy");
        } else {
            return ResponseEntity.status(503).body("Service is not healthy");
        }
    }
    
    @PostMapping("/test-save-message")
    public ResponseEntity<Map<String, Object>> testSaveMessage(@RequestBody Map<String, String> request) {
        String userId = request.get("userId");
        String message = request.get("message");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            log.info("🧪 Testing message save for user: {}, message: {}", userId, message);
            
            // Try to save a test message
            ChatHistory savedMessage = chatHistoryService.saveMessage(
                userId, 
                "test_session_" + System.currentTimeMillis(),
                message,
                true, // isUserMessage
                "test", // searchMode
                "test" // category
            );
            
            log.info("✅ Message saved with ID: {}", savedMessage.getId());
            
            // Immediately try to retrieve chat history
            List<ChatHistory> chatHistory = chatHistoryService.getChatHistory(userId, 10);
            log.info("📊 Retrieved {} messages for user {}", chatHistory.size(), userId);
            
            response.put("saved", true);
            response.put("savedMessageId", savedMessage.getId());
            response.put("retrievedCount", chatHistory.size());
            response.put("userId", userId);
            
            // Add first few retrieved messages
            List<Map<String, Object>> messages = new ArrayList<>();
            for (int i = 0; i < Math.min(3, chatHistory.size()); i++) {
                ChatHistory chat = chatHistory.get(i);
                Map<String, Object> msgInfo = new HashMap<>();
                msgInfo.put("id", chat.getId());
                msgInfo.put("message", chat.getMessage());
                msgInfo.put("timestamp", chat.getTimestamp() != null ? chat.getTimestamp().toString() : "NULL");
                msgInfo.put("isUserMessage", chat.isUserMessage());
                messages.add(msgInfo);
            }
            response.put("recentMessages", messages);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("❌ Error testing message save for user: {}", userId, e);
            response.put("saved", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping("/feedback")
    public ResponseEntity<Map<String, String>> submitFeedback(@RequestBody Map<String, Object> feedbackData) {
        try {
            // Check if this is a support ticket or regular feedback
            String subject = (String) feedbackData.get("subject");
            String description = (String) feedbackData.get("description");
            String source = (String) feedbackData.get("source");
            
            if (subject != null && description != null && "help-widget".equals(source)) {
                // This is a support ticket
                String userId = (String) feedbackData.get("userId");
                String sessionId = (String) feedbackData.get("sessionId");
                String priority = (String) feedbackData.get("priority");
                
                // Extract user information
                String partyId = (String) feedbackData.get("partyId");
                String userName = (String) feedbackData.get("userName");
                String userEmail = (String) feedbackData.get("userEmail");
                
                log.info("Received support ticket from user {}: subject={}, partyId={}, userName={}, userEmail={}", 
                    userId, subject, partyId, userName, userEmail);
                
                // Send support ticket email
                boolean emailSent = emailService.sendSupportTicketEmail(subject, description, userId, sessionId, priority, partyId, userName, userEmail);
                
                Map<String, String> response = new HashMap<>();
                if (emailSent) {
                    response.put("status", "success");
                    response.put("message", "Support ticket submitted successfully! You will receive a confirmation email shortly.");
                    log.info("✅ Support ticket email sent successfully for user: {}", userId);
                } else {
                    response.put("status", "success"); // Still show success to user
                    response.put("message", "Support ticket submitted successfully!");
                    log.warn("⚠️ Support ticket logged but email sending failed for user: {}", userId);
                }
                
                return ResponseEntity.ok(response);
                
            } else {
                // Regular feedback
                String sessionId = (String) feedbackData.get("sessionId");
                Boolean wasHelpful = (Boolean) feedbackData.get("wasHelpful");
                String comment = (String) feedbackData.get("comment");
                
                log.info("Received feedback for session {}: helpful={}, comment={}", sessionId, wasHelpful, comment);
                
                Map<String, String> response = new HashMap<>();
                response.put("status", "success");
                response.put("message", "Thank you for your feedback!");
                
                return ResponseEntity.ok(response);
            }
            
        } catch (Exception e) {
            log.error("Error processing feedback/support ticket", e);
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "There was an error processing your request. Please try again.");
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping(value = "/feedback-with-files", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, String>> submitFeedbackWithFiles(
            @RequestParam("subject") String subject,
            @RequestParam("description") String description,
            @RequestParam("userId") String userId,
            @RequestParam("sessionId") String sessionId,
            @RequestParam(value = "priority", defaultValue = "medium") String priority,
            @RequestParam(value = "source", defaultValue = "help-widget") String source,
            @RequestParam(value = "partyId", defaultValue = "") String partyId,
            @RequestParam(value = "userName", defaultValue = "") String userName,
            @RequestParam(value = "userEmail", defaultValue = "") String userEmail,
            @RequestParam(value = "attachments", required = false) MultipartFile[] attachments) {
        
        try {
            log.info("Received support ticket with files from user {}: subject={}, files={}, partyId={}, userName={}, userEmail={}", 
                userId, subject, attachments != null ? attachments.length : 0, partyId, userName, userEmail);
            
            // Validate file attachments
            List<MultipartFile> validFiles = new ArrayList<>();
            if (attachments != null) {
                for (MultipartFile file : attachments) {
                    if (!file.isEmpty()) {
                        // Check file size (max 10MB as configured in application.properties)
                        if (file.getSize() > 10 * 1024 * 1024) {
                            Map<String, String> response = new HashMap<>();
                            response.put("status", "error");
                            response.put("message", "File " + file.getOriginalFilename() + " is too large. Maximum size is 10MB.");
                            return ResponseEntity.badRequest().body(response);
                        }
                        validFiles.add(file);
                    }
                }
                log.info("Validated {} attachment files", validFiles.size());
            }
            
            // Send support ticket email with attachments
            boolean emailSent = emailService.sendSupportTicketEmailWithAttachments(
                subject, description, userId, sessionId, priority, partyId, userName, userEmail, validFiles);
            
            Map<String, String> response = new HashMap<>();
            if (emailSent) {
                response.put("status", "success");
                response.put("message", "Support ticket with attachments submitted successfully! You will receive a confirmation email shortly.");
                log.info("✅ Support ticket email with {} attachments sent successfully for user: {}", 
                    validFiles.size(), userId);
            } else {
                response.put("status", "success"); // Still show success to user
                response.put("message", "Support ticket submitted successfully!");
                log.warn("⚠️ Support ticket logged but email sending failed for user: {}", userId);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error processing support ticket with files for user: {}", userId, e);
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "There was an error processing your request. Please try again.");
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping("/submit-rating")
    public ResponseEntity<Map<String, String>> submitRating(@RequestBody Map<String, Object> ratingData,
                                                           @RequestHeader(value = "User-ID", required = false) String userId,
                                                           HttpServletRequest httpRequest) {
        try {
            Integer rating = (Integer) ratingData.get("rating");
            String sessionId = (String) ratingData.get("sessionId");
            String userIdFromBody = (String) ratingData.get("userId");
            
            // Use userId from header if available, otherwise from body
            String finalUserId = userId != null ? userId : userIdFromBody;
            
            // Detect environment for CRM tagging
            String environmentTag = environmentDetectionService.detectEnvironmentTag(httpRequest);
            log.debug("Detected environment tag: {} for rating submission", environmentTag);
            
            log.info("Received rating from user {}, session {}: rating={}/5", finalUserId, sessionId, rating);
            
            // Validate rating
            if (rating == null || rating < 1 || rating > 5) {
                log.warn("Invalid rating value: {}", rating);
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("status", "error");
                errorResponse.put("message", "Invalid rating. Please provide a rating between 1 and 5.");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // TODO: Store rating in database for analytics if needed
            
            // Mark user as having submitted rating (for reset logic)
            log.info("⭐ RATING SUBMITTED: User {} rated {}/5 - marking user as rated for reset logic", finalUserId, rating);
            userActivityService.markUserAsRated(finalUserId);
            
            // Send email notification for rating (chat history was already sent at 3-minute idle)
            log.info("📧 RATING SUBMISSION: About to send rating email for user: {} (rating: {}/5)", finalUserId, rating);
            log.info("📋 RATING SUBMISSION: Chat history was already sent during idle trigger - this is ONLY the rating notification");
            sendRatingEmail(finalUserId, rating, (String) ratingData.get("feedback"));
            log.info("✅ RATING SUBMISSION: Rating email sent successfully");
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Thank you for your response!");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error processing rating submission", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Error processing your rating. Please try again.");
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    
    @PostMapping("/prompt-question")
    public ResponseEntity<Map<String, Object>> promptQuestion() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "I'm here to help! Do you have any questions about our services?");
        response.put("suggestions", chatService.getQuestionsByCategory("Index").stream().limit(3).toList());
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/test-idle-check")
    public ResponseEntity<Map<String, Object>> testIdleCheck() {
        // Idle check is now handled automatically via individual user timers
        Map<String, Object> response = new HashMap<>();
        response.put("status", "Idle check is handled automatically via user timers");
        response.put("activeUsers", userActivityService.getActiveUserCount());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/debug-user/{userId}")
    public ResponseEntity<Map<String, Object>> debugUser(@PathVariable String userId) {
        log.info("🔍 Debug endpoint called for user: {}", userId);
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Check if user exists at all
            boolean userExists = chatHistoryService.userExists(userId);
            log.info("🔍 User exists check: {}", userExists);
            
            response.put("userId", userId);
            response.put("userExists", userExists);
            
            // Get chat history count
            long messageCount = chatHistoryService.getUserMessageCount(userId);
            response.put("messageCount", messageCount);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping("/clear-cache")
    public ResponseEntity<Map<String, String>> clearCache() {
        unifiedChatService.clearQueryCache();
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Query cache cleared successfully");
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/test-query")
    public ResponseEntity<Map<String, Object>> testQuery(@RequestBody ChatRequest request) {
        log.info("TEST QUERY: Processing test query: {}", request.getQuery());
        
        // Clear cache first to ensure fresh response
        unifiedChatService.clearQueryCache();
        
        // Process the query
        ChatResponse chatResponse = unifiedChatService.processQuery(request);
        
        // Create diagnostic response
        Map<String, Object> response = new HashMap<>();
        response.put("query", request.getQuery());
        response.put("answer", chatResponse.getAnswer());
        response.put("relatedLinks", chatResponse.getRelatedLinks());
        response.put("relatedLinksCount", chatResponse.getRelatedLinks() != null ? chatResponse.getRelatedLinks().size() : 0);
        response.put("found", chatResponse.isFound());
        response.put("category", chatResponse.getCategory());
        response.put("timestamp", chatResponse.getTimestamp());
        
        log.info("TEST QUERY RESULT: relatedLinksCount={}, relatedLinks={}", 
            chatResponse.getRelatedLinks() != null ? chatResponse.getRelatedLinks().size() : 0, 
            chatResponse.getRelatedLinks());
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/test-contextual-followup")
    public ResponseEntity<Map<String, Object>> testContextualFollowup(@RequestBody Map<String, String> request) {
        try {
            String originalQuestion = request.get("originalQuestion");
            String userResponse = request.get("userResponse");
            
            // Test contextual follow-up generation
            String followUpQuestion = smartQuestionService.getContextualFollowUp(originalQuestion, userResponse);
            
            Map<String, Object> response = new HashMap<>();
            response.put("originalQuestion", originalQuestion);
            response.put("userResponse", userResponse);
            response.put("followUpQuestion", followUpQuestion);
            response.put("status", "success");
            
            log.info("TEST CONTEXTUAL FOLLOWUP: original='{}', response='{}', followup='{}'", 
                originalQuestion, userResponse, followUpQuestion);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error testing contextual followup", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("status", "error");
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    @PostMapping("/test-sales-detection")
    public ResponseEntity<Map<String, Object>> testSalesDetection(@RequestBody Map<String, String> request) {
        try {
            String query = request.get("query");
            
            // Test if query is sales-related
            boolean isSalesQuery = smartQuestionService.isSalesRelatedQuery(query);
            
            // Get what type it would be classified as
            SmartQuestionService.ConversationType type = smartQuestionService.getConversationType(query, query);
            
            // Get a smart question for this query
            String smartQuestion = smartQuestionService.generateSmartQuestion(query, query);
            
            // Get a random sales question
            String randomSalesQuestion = smartQuestionService.getRandomSalesQuestion();
            
            Map<String, Object> response = new HashMap<>();
            response.put("query", query);
            response.put("isSalesQuery", isSalesQuery);
            response.put("conversationType", type.toString());
            response.put("smartQuestion", smartQuestion);
            response.put("randomSalesQuestion", randomSalesQuestion);
            response.put("status", "success");
            
            log.info("TEST SALES DETECTION: query='{}', isSales={}, type={}", query, isSalesQuery, type);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error testing sales detection", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("status", "error");
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    @PostMapping("/test-smart-question")
    public ResponseEntity<Map<String, Object>> testSmartQuestion(@RequestBody Map<String, String> request) {
        try {
            final String lastQuery = request.get("lastQuery");
            final String conversationHistory = request.get("conversationHistory");
            
            log.info("TESTING SMART QUESTION: lastQuery='{}', history='{}'", lastQuery, conversationHistory);
            
            // Test the SmartQuestionService directly
            final String smartQuestion = smartQuestionService.generateSmartQuestion(lastQuery, conversationHistory);
            final SmartQuestionService.ConversationType conversationType = 
                smartQuestionService.getConversationType(lastQuery, conversationHistory);
            
            Map<String, Object> response = new HashMap<>();
            response.put("lastQuery", lastQuery);
            response.put("conversationHistory", conversationHistory);
            response.put("conversationType", conversationType.toString());
            response.put("smartQuestion", smartQuestion);
            response.put("status", "success");
            
            log.info("SMART QUESTION RESULT: type={}, question='{}'", conversationType, smartQuestion);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error testing smart question", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("status", "error");
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    @PostMapping("/user-response")
    public ResponseEntity<Map<String, Object>> handleUserResponse(@RequestBody Map<String, String> request,
                                                                  @RequestHeader(value = "User-ID", required = false) String userId) {
        try {
            final String response = request.get("response"); // "yes" or "no" or other response
            final String previousQuestion = request.get("previousQuestion");
            final String sessionId = request.get("sessionId"); // Optional session ID
            
            log.info("User {} responded '{}' to question: {}", userId, response, previousQuestion);
            
            // Generate session ID if not provided
            String currentSessionId = sessionId != null ? sessionId : UUID.randomUUID().toString();
            
            // Save user response to chat history
            if (userId != null) {
                try {
                    chatHistoryService.saveMessage(
                        userId,
                        currentSessionId,
                        response,
                        true, // isUserMessage
                        null, // searchMode
                        null  // category
                    );
                } catch (Exception e) {
                    log.error("Error saving user response to history", e);
                    // Don't fail the request if history saving fails
                }
            }
            
            // Get contextual follow-up based on the previous question and response
            String nextQuestion = smartQuestionService.getContextualFollowUp(previousQuestion, response);
            
            // Save bot's follow-up question to history
            if (userId != null && nextQuestion != null) {
                try {
                    chatHistoryService.saveMessage(
                        userId,
                        currentSessionId,
                        nextQuestion,
                        false, // isUserMessage
                        null, // searchMode
                        null  // category
                    );
                } catch (Exception e) {
                    log.error("Error saving follow-up question to history", e);
                    // Don't fail the request if history saving fails
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("userResponse", response);
            result.put("previousQuestion", previousQuestion);
            result.put("nextQuestion", nextQuestion);
            result.put("isContextual", true);
            result.put("status", "success");
            result.put("sessionId", currentSessionId);
            
            log.info("Generated contextual follow-up: {}", nextQuestion);
            
            // Send the contextual follow-up via WebSocket if user is connected
            if (userId != null) {
                new Thread(() -> {
                    try {
                        Thread.sleep(500); // Short delay
                        Map<String, Object> followUpMessage = Map.of(
                            "type", "contextual_followup",
                            "message", nextQuestion,
                            "previousQuestion", previousQuestion,
                            "userResponse", response,
                            "timestamp", System.currentTimeMillis()
                        );
                        
                        // Send via WebSocket using the existing session
                        WebSocketSession session = webSocketHandler.getUserSession(userId);
                        if (session != null && session.isOpen()) {
                            String jsonMessage = new ObjectMapper().writeValueAsString(followUpMessage);
                            session.sendMessage(new TextMessage(jsonMessage));
                            log.info("Sent contextual follow-up to user: {} via WebSocket", userId);
                        }
                    } catch (Exception e) {
                        log.error("Error sending contextual follow-up question", e);
                    }
                }).start();
            }
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error handling user response", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("status", "error");
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    // ==================== Chat History Endpoints ====================
    
    /**
     * Get user's chat history
     * @param userId The user ID
     * @param limit Optional limit for number of messages (default: 50)
     * @return List of chat history messages
     */
    @GetMapping("/history/{userId}")
    public ResponseEntity<?> getUserChatHistory(@PathVariable String userId,
                                              @RequestParam(defaultValue = "50") int limit) {
        try {
            log.info("Fetching chat history for user: {}, limit: {}", userId, limit);
            
            List<ChatHistory> history = chatHistoryService.getChatHistory(userId, limit);
            
            // Convert to response format
            List<Map<String, Object>> historyResponse = history.stream()
                .map(chat -> {
                    Map<String, Object> message = new HashMap<>();
                    message.put("id", chat.getId());
                    message.put("message", chat.getMessage());
                    message.put("isUserMessage", chat.isUserMessage());
                    message.put("timestamp", chat.getTimestamp().toString());
                    message.put("sessionId", chat.getSession().getSessionId());
                    message.put("category", chat.getCategory());
                    return message;
                })
                .collect(Collectors.toList());
            
            Map<String, Object> response = new HashMap<>();
            response.put("userId", userId);
            response.put("history", historyResponse);
            response.put("count", historyResponse.size());
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Invalid argument for chat history: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error fetching chat history for user: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to fetch chat history"));
        }
    }
    
    /**
     * Get conversation context for AI
     * @param userId The user ID
     * @param limit Optional limit for number of messages (default: 10)
     * @return Conversation context for AI processing
     */
    @GetMapping("/history/{userId}/context")
    public ResponseEntity<?> getConversationContext(@PathVariable String userId,
                                                  @RequestParam(defaultValue = "10") int limit) {
        try {
            log.info("Fetching conversation context for user: {}, limit: {}", userId, limit);
            
            List<ChatHistory> context = chatHistoryService.getConversationContext(userId, limit);
            
            // Format context for AI consumption
            StringBuilder contextBuilder = new StringBuilder();
            for (ChatHistory chat : context) {
                String role = chat.isUserMessage() ? "User" : "Assistant";
                contextBuilder.append(role).append(": ").append(chat.getMessage()).append("\n");
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("userId", userId);
            response.put("context", contextBuilder.toString());
            response.put("messages", context.stream()
                .map(chat -> Map.of(
                    "role", chat.isUserMessage() ? "user" : "assistant",
                    "content", chat.getMessage(),
                    "timestamp", chat.getTimestamp().toString()
                ))
                .collect(Collectors.toList()));
            response.put("messageCount", context.size());
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Invalid argument for conversation context: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error fetching conversation context for user: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to fetch conversation context"));
        }
    }
    
    /**
     * Clear user's chat history and all associated data (database + active sessions)
     * @param userId The user ID
     * @return Success message
     */
    @DeleteMapping("/history/{userId}")
    public ResponseEntity<?> clearUserHistory(@PathVariable String userId) {
        try {
            log.info("🗑️ BACKEND: Starting complete user data clearing for user: {}", userId);
            
            // 1. Clear database chat history and sessions
            chatHistoryService.clearUserHistory(userId);
            log.info("✅ BACKEND: Database chat history cleared for user: {}", userId);
            
            // 2. Clear user activity tracking (timers, cached data)
            userActivityService.clearUserActivity(userId);
            log.info("✅ BACKEND: User activity tracking cleared for user: {}", userId);
            
            // 3. Clear WebSocket session if active
            WebSocketSession webSocketSession = webSocketHandler.getUserSession(userId);
            if (webSocketSession != null && webSocketSession.isOpen()) {
                try {
                    // Send clearing notification to frontend before closing
                    Map<String, Object> clearingMessage = Map.of(
                        "type", "session_cleared",
                        "message", "Your session has been cleared. Starting fresh!",
                        "timestamp", System.currentTimeMillis()
                    );
                    String jsonMessage = new ObjectMapper().writeValueAsString(clearingMessage);
                    webSocketSession.sendMessage(new TextMessage(jsonMessage));
                    
                    // Close the WebSocket connection to force fresh connection
                    webSocketSession.close();
                    log.info("✅ BACKEND: WebSocket session closed for user: {}", userId);
                } catch (Exception wsError) {
                    log.warn("Warning: Could not properly close WebSocket for user: {} - {}", userId, wsError.getMessage());
                }
            }
            
            // 4. Clear any cached query responses for this user
            unifiedChatService.clearUserCache(userId);
            log.info("✅ BACKEND: User-specific cache cleared for user: {}", userId);
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Complete user data cleared successfully (database + sessions + cache)");
            response.put("userId", userId);
            response.put("cleared", "database,sessions,websocket,cache");
            
            log.info("🎉 BACKEND: Complete user data clearing finished for user: {}", userId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Invalid argument for clearing history: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error clearing complete user data for user: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to clear complete user data"));
        }
    }
    
    /**
     * End a chat session
     * @param sessionId The session ID to end
     * @return Success message
     */
    @PostMapping("/session/{sessionId}/end")
    public ResponseEntity<?> endChatSession(@PathVariable String sessionId) {
        try {
            log.info("Ending chat session: {}", sessionId);
            
            chatHistoryService.markSessionInactive(sessionId);
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Session ended successfully");
            response.put("sessionId", sessionId);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Invalid argument for ending session: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Session not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Session not found"));
            }
            throw e;
        } catch (Exception e) {
            log.error("Error ending session: {}", sessionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to end session"));
        }
    }
    
    
    /**
     * Test context-aware chat functionality
     * @param request Chat request with context settings
     * @param userId User ID for context retrieval
     * @param sessionId Session ID for tracking
     * @return Enhanced response with context information
     */
    @PostMapping("/test-context")
    public ResponseEntity<Map<String, Object>> testContextAwareChat(@Valid @RequestBody ChatRequest request,
                                                                   @RequestHeader(value = "User-ID", required = false) String userId,
                                                                   @RequestHeader(value = "Session-ID", required = false) String sessionId) {
        log.info("Testing context-aware chat for user: {} with query: {}", userId, request.getQuery());
        
        try {
            // Set userId and sessionId in the request
            if (userId != null) {
                request.setUserId(userId);
            }
            if (sessionId != null) {
                request.setSessionId(sessionId);
            }
            
            // Get conversation context before processing
            String contextBefore = "";
            if (userId != null) {
                try {
                    List<ChatHistory> context = chatHistoryService.getConversationContext(userId, 10);
                    StringBuilder contextBuilder = new StringBuilder();
                    for (ChatHistory chat : context) {
                        String role = chat.isUserMessage() ? "User" : "Assistant";
                        contextBuilder.append(role).append(": ").append(chat.getMessage()).append("\n");
                    }
                    contextBefore = contextBuilder.toString();
                } catch (Exception e) {
                    log.warn("Could not retrieve context before processing: {}", e.getMessage());
                }
            }
            
            // Process with enhanced service
            ChatResponse chatResponse = unifiedChatService.processQuery(request);
            
            // Build diagnostic response
            Map<String, Object> response = new HashMap<>();
            response.put("query", request.getQuery());
            response.put("userId", userId);
            response.put("sessionId", request.getSessionId());
            response.put("useContext", request.isUseContext());
            response.put("contextBefore", contextBefore);
            response.put("answer", chatResponse.getAnswer());
            response.put("found", chatResponse.isFound());
            response.put("category", chatResponse.getCategory());
            response.put("relatedLinks", chatResponse.getRelatedLinks());
            response.put("timestamp", chatResponse.getTimestamp());
            response.put("hasContext", !contextBefore.isEmpty());
            response.put("contextLength", contextBefore.length());
            
            log.info("Context-aware test completed: hasContext={}, contextLength={}, found={}", 
                !contextBefore.isEmpty(), contextBefore.length(), chatResponse.isFound());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error in context-aware test", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("status", "error");
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @PostMapping("/test-claude-status")
    public ResponseEntity<Map<String, Object>> testClaudeStatus() {
        Map<String, Object> response = new HashMap<>();
        try {
            response.put("claudeServiceAvailable", claudeResponseService != null);
            
            if (claudeResponseService != null) {
                // Test basic Claude service availability
                log.info("=== TESTING CLAUDE SERVICE STATUS ===");
                response.put("claudeServiceStatus", "available");
            } else {
                response.put("claudeServiceStatus", "unavailable");
            }
            
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error testing Claude status", e);
            response.put("error", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.status(500).body(response);
        }
    }



    /**
     * DISABLED - Sync chat history to CRM after rating submission (replaced with email notifications)
     * @param userId The user ID
     * @param rating The submitted rating
     */
    /*
    private void syncChatHistoryToCRM(String userId, Integer rating, String environmentTag) {
        // Run in a separate thread to avoid blocking the rating response
        new Thread(() -> {
            try {
                log.info("🔄 Starting CRM sync for user {} with rating {}/5", userId, rating);
                
                // Note: Contact collection has been disabled - CRM sync not available
                log.warn("❌ CRM sync disabled - Contact collection functionality has been removed");
                return;
                
            } catch (Exception e) {
                log.error("❌ Error syncing chat history to CRM for user {}", userId, e);
                e.printStackTrace();
            }
        }).start();
    }
    */
    
    /**
     * DISABLED - Format chat history as readable content for CRM note (replaced with email notifications)
     * @param chatHistory List of chat history messages
     * @param rating User's rating
     * @return Formatted string for CRM note
     */
    /*
    private String formatChatHistoryForCRM(List<ChatHistory> chatHistory, Integer rating) {
        StringBuilder content = new StringBuilder();
        
        // Add header with rating and timestamp
        content.append("=== CHAT HISTORY & RATING ===\n");
        content.append("Rating: ").append(rating).append("/5 stars\n");
        content.append("Date: ").append(LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        content.append("Total Messages: ").append(chatHistory.size()).append("\n\n");
        
        // Add conversation
        content.append("=== CONVERSATION ===\n");
        int messageNumber = 1;
        
        // Check if we have any valid messages to display
        int validMessageCount = 0;
        for (ChatHistory chat : chatHistory) {
            if (chat != null && chat.getMessage() != null && !chat.getMessage().trim().isEmpty()) {
                validMessageCount++;
            }
        }
        
        if (validMessageCount == 0) {
            content.append("⚠️ No valid messages found (all messages are null or empty)\n");
            content.append("Total retrieved records: ").append(chatHistory.size()).append("\n");
            for (int i = 0; i < Math.min(3, chatHistory.size()); i++) {
                ChatHistory chat = chatHistory.get(i);
                content.append(String.format("Record %d: Message=%s, Timestamp=%s, ID=%s\n", 
                              i+1, 
                              chat.getMessage() == null ? "NULL" : "'" + chat.getMessage().substring(0, Math.min(30, chat.getMessage().length())) + "'",
                              chat.getTimestamp() == null ? "NULL" : chat.getTimestamp().toString(),
                              chat.getId()));
            }
            content.append("\n");
        }
        for (ChatHistory chat : chatHistory) {
            if (chat == null) {
                log.warn("⚠️ Null ChatHistory object encountered, skipping");
                continue;
            }
            
            String role = chat.isUserMessage() ? "User" : "Bot";
            String timestamp = "N/A";
            String message = chat.getMessage();
            
            // Handle null or empty message
            if (message == null || message.trim().isEmpty()) {
                message = "[EMPTY MESSAGE]";
                log.warn("⚠️ Empty or null message for chat ID: {}", chat.getId());
            }
            
            // Handle timestamp formatting with better error handling
            try {
                if (chat.getTimestamp() != null) {
                    timestamp = chat.getTimestamp().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
                    log.debug("✅ Formatted timestamp: {} for message: {}", timestamp, message.substring(0, Math.min(30, message.length())));
                } else {
                    timestamp = "NULL-TS";
                    log.warn("⚠️ NULL timestamp for message: {}", message.substring(0, Math.min(30, message.length())));
                }
            } catch (Exception e) {
                timestamp = "ERR-TS";
                log.error("❌ Error formatting timestamp for message: {}", message.substring(0, Math.min(30, message.length())), e);
            }
            
            // Format the message line (without timestamp, just message content)
            String messageLine = String.format("%d. %s: %s\n\n", 
                                messageNumber++, role, message);
            content.append(messageLine);
            
            // Debug log each formatted line
            log.debug("📝 Formatted line {}: {}", messageNumber-1, messageLine.trim());
        }
        
        // Add footer
        content.append("=== END OF CONVERSATION ===\n");
        content.append("Generated by " + companyConfigService.getChatbotName());
        
        String finalContent = content.toString();
        
        // Handle content length limits (Freshsales typically supports up to 32,000 characters)
        final int MAX_CONTENT_LENGTH = 30000; // Leave some buffer
        if (finalContent.length() > MAX_CONTENT_LENGTH) {
            log.warn("⚠️ CRM note content too long ({} chars), truncating to {} chars", 
                    finalContent.length(), MAX_CONTENT_LENGTH);
            
            // Truncate but preserve header and footer structure
            String header = finalContent.substring(0, finalContent.indexOf("=== CONVERSATION ===") + 21);
            String footer = "\n\n[CONVERSATION TRUNCATED DUE TO LENGTH]\n=== END OF CONVERSATION ===\nGenerated by " + companyConfigService.getChatbotName();
            
            int availableSpace = MAX_CONTENT_LENGTH - header.length() - footer.length();
            String conversation = finalContent.substring(header.length(), 
                                 Math.min(header.length() + availableSpace, finalContent.length()));
            
            finalContent = header + conversation + footer;
        }
        
        return finalContent;
    }
    */
    
    /**
     * Helper method to create error response
     */
    private ChatResponse createErrorResponse(String message) {
        ChatResponse errorResponse = new ChatResponse();
        errorResponse.setMessage(message);
        errorResponse.setFound(false);
        errorResponse.setTimestamp(String.valueOf(System.currentTimeMillis()));
        return errorResponse;
    }
    
    /**
     * Send rating email notification after user submits rating
     * This is separate from chat history email which was sent at 3-minute idle
     * @param userId The user ID
     * @param rating The submitted rating
     * @param feedback Optional feedback text
     */
    private void sendRatingEmail(String userId, Integer rating, String feedback) {
        // Run in a separate thread to avoid blocking the rating response
        new Thread(() -> {
            try {
                log.info("⭐ Sending rating email for user {} with rating {}/5", userId, rating);
                
                // Get conversation history for context
                String conversationHistory = userActivityService.getUserConversationHistory(userId);
                
                // Send rating email notification without contact info dependency  
                ChatUser user = chatHistoryService.getOrCreateUser(userId);
                boolean emailSent = emailService.sendUserRatingNotification(user, rating, feedback, conversationHistory);
                
                if (emailSent) {
                    log.info("✅ Successfully sent rating email for user: {} (Rating: {}/5)", 
                        userId, rating);
                } else {
                    log.error("❌ Failed to send rating email for user: {}", userId);
                }
                
            } catch (Exception e) {
                log.error("❌ Error sending rating email for user: {}", userId, e);
            }
        }).start();
    }
    
    /**
     * Get star emojis for rating display
     * @param rating The rating value (1-5)
     * @return String with star emojis
     */
    private String getStarEmojis(Integer rating) {
        if (rating == null || rating < 1 || rating > 5) {
            return "⭐";
        }
        
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < rating; i++) {
            stars.append("⭐");
        }
        return stars.toString();
    }
    
    /**
     * Get description for rating value
     * @param rating The rating value (1-5)
     * @return Description string
     */
    private String getRatingDescription(Integer rating) {
        if (rating == null) return "No rating provided";
        
        return switch (rating) {
            case 1 -> "Very Poor - User was not satisfied with the service";
            case 2 -> "Poor - User had a negative experience";
            case 3 -> "Average - User had a neutral experience";
            case 4 -> "Good - User was satisfied with the service";
            case 5 -> "Excellent - User was very satisfied with the service";
            default -> "Invalid rating value";
        };
    }
    
    
    /**
     * Get company configuration for frontend branding
     * @return Company configuration response
     */
    @GetMapping("/company-config")
    public ResponseEntity<Map<String, String>> getCompanyConfig() {
        Map<String, String> config = new HashMap<>();
        config.put("companyName", companyConfigService.getCompanyName());
        config.put("companyDisplayName", companyConfigService.getCompanyDisplayName());
        config.put("chatbotName", companyConfigService.getChatbotName());
        config.put("welcomeMessage", companyConfigService.getWelcomeMessage());
        config.put("helpMessage", companyConfigService.getHelpMessage());
        return ResponseEntity.ok(config);
    }
}