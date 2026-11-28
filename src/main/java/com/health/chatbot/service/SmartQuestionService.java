package com.health.chatbot.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.PostConstruct;
import java.util.*;

@Slf4j
@Service
public class SmartQuestionService {
    
    // Fallback logger for IDE compatibility (when @Slf4j annotation processing fails)
    private static final Logger log = LoggerFactory.getLogger(SmartQuestionService.class);
    
    @Autowired
    private CompanyConfigService companyConfigService;
    
    public enum ConversationType {
        SALES, TECHNICAL, PRODUCT, SUPPORT, GENERAL, FHIR, EHR, PRICING
    }
    
    private final Map<ConversationType, List<String>> questionTemplates;
    private final Map<String, Map<String, List<String>>> questionFollowUps;
    
    public SmartQuestionService() {
        this.questionTemplates = new HashMap<>();
        this.questionFollowUps = new HashMap<>();
    }
    
    @PostConstruct
    private void initialize() {
        initializeQuestionTemplates();
        initializeFollowUpQuestions();
    }
    
    private void initializeQuestionTemplates() {
        // Sales-focused questions
        questionTemplates.put(ConversationType.SALES, Arrays.asList(
            "Would you like to schedule a demo of our 75Health EHR platform?",
            "Interested in learning more about our pricing plans?",
            "Can I help you get started with a free trial?",
            "Would you like to speak with our sales team about implementation?",
            "Need information about our migration services?"
        ));
        
        // Technical questions
        questionTemplates.put(ConversationType.TECHNICAL, Arrays.asList(
            "Do you need help with technical implementation details?",
            "Have questions about system integration requirements?",
            "Would you like to know more about our API capabilities?",
            "Need information about security and compliance features?",
            "Any questions about system requirements or setup?"
        ));
        
        // Product-related questions
        questionTemplates.put(ConversationType.PRODUCT, Arrays.asList(
            "Want to explore more features of our EHR platform?",
            "Curious about our workflow automation capabilities?",
            "Would you like to see how other features can help your practice?",
            "Interested in learning about our mobile app features?",
            "Need to know more about our reporting and analytics tools?"
        ));
        
        // Support questions
        questionTemplates.put(ConversationType.SUPPORT, Arrays.asList(
            "Do you need help with troubleshooting any issues?",
            "Would you like to know about our support options?",
            "Need assistance with user training or documentation?",
            "Any questions about our maintenance and updates?",
            "Would you like to contact our technical support team?"
        ));
        
        // FHIR-specific questions
        questionTemplates.put(ConversationType.FHIR, Arrays.asList(
            "Would you like to know more about our FHIR implementation capabilities?",
            "Interested in learning about FHIR data exchange features?",
            "Need help understanding FHIR compliance requirements?",
            "Want to see how we handle FHIR integration with other systems?",
            "Questions about FHIR data migration from your current system?"
        ));
        
        // EHR-specific questions
        questionTemplates.put(ConversationType.EHR, Arrays.asList(
            "Would you like a personalized demo of our EHR features?",
            "Interested in seeing how our EHR can streamline your workflow?",
            "Want to learn about EHR customization options for your practice?",
            "Need information about EHR data migration and implementation?",
            "Questions about EHR training and user adoption?"
        ));
        
        // Pricing questions
        questionTemplates.put(ConversationType.PRICING, Arrays.asList(
            "Would you like detailed pricing information for your practice size?",
            "Interested in comparing our plans with your current costs?",
            "Want to know about volume discounts or special offers?",
            "Need information about implementation and setup costs?",
            "Questions about ROI and cost savings with our platform?"
        ));
        
        // General fallback questions
        questionTemplates.put(ConversationType.GENERAL, Arrays.asList(
            "Is there anything else about " + companyConfigService.getCompanyDisplayName() + " services you'd like to know?",
            "Would you like to explore other healthcare technology solutions we offer?",
            "Any other questions about how we can help your organization?",
            "Need information about our other products and services?",
            "Would you like to get in touch with our team for more information?"
        ));
    }
    
    public String generateSmartQuestion(String lastQuery, String conversationHistory) {
        log.info("=== SmartQuestionService.generateSmartQuestion called ===");
        log.info("Input - lastQuery: '{}', conversationHistory: '{}'", lastQuery, conversationHistory);
        
        ConversationType conversationType = analyzeConversationType(lastQuery, conversationHistory);
        log.info("Analyzed conversation type: {}", conversationType);
        
        List<String> questions = questionTemplates.get(conversationType);
        log.info("Found {} questions for type {}", questions != null ? questions.size() : 0, conversationType);
        
        if (questions == null || questions.isEmpty()) {
            log.warn("No questions found for type {}, falling back to GENERAL", conversationType);
            questions = questionTemplates.get(ConversationType.GENERAL);
        }
        
        // Select a random question from the appropriate category
        Random random = new Random();
        String selectedQuestion = questions.get(random.nextInt(questions.size()));
        
        log.info("=== RESULT: Generated smart question for conversation type {}: {} ===", conversationType, selectedQuestion);
        return selectedQuestion;
    }
    
    public List<String> generateMultipleQuestions(String lastQuery, String conversationHistory, int count) {
        ConversationType conversationType = analyzeConversationType(lastQuery, conversationHistory);
        List<String> questions = new ArrayList<>(questionTemplates.get(conversationType));
        
        if (questions.isEmpty()) {
            questions = new ArrayList<>(questionTemplates.get(ConversationType.GENERAL));
        }
        
        // Shuffle and return up to 'count' questions
        Collections.shuffle(questions);
        return questions.subList(0, Math.min(count, questions.size()));
    }
    
    private ConversationType analyzeConversationType(String lastQuery, String conversationHistory) {
        if (lastQuery == null) {
            return ConversationType.GENERAL;
        }
        
        String queryLower = lastQuery.toLowerCase();
        String historyLower = conversationHistory != null ? conversationHistory.toLowerCase() : "";
        String combinedText = queryLower + " " + historyLower;
        
        // Check for sales-related keywords
        if (containsAny(combinedText, "demo", "trial", "price", "pricing", "cost", "buy", "purchase", "sales", "quote", "plan")) {
            return ConversationType.SALES;
        }
        
        // Check for FHIR-specific keywords
        if (containsAny(combinedText, "fhir", "fast healthcare interoperability", "interoperability", "hl7", "data exchange")) {
            return ConversationType.FHIR;
        }
        
        // Check for EHR-specific keywords
        if (containsAny(combinedText, "ehr", "electronic health record", "emr", "electronic medical record", "health record")) {
            return ConversationType.EHR;
        }
        
        // Check for technical keywords
        if (containsAny(combinedText, "api", "integration", "technical", "implementation", "setup", "install", "configure", "system", "database")) {
            return ConversationType.TECHNICAL;
        }
        
        // Check for product keywords
        if (containsAny(combinedText, "feature", "functionality", "workflow", "automation", "reporting", "analytics", "mobile", "app")) {
            return ConversationType.PRODUCT;
        }
        
        // Check for support keywords
        if (containsAny(combinedText, "support", "help", "issue", "problem", "trouble", "error", "bug", "training", "documentation")) {
            return ConversationType.SUPPORT;
        }
        
        // Check for pricing-specific keywords
        if (containsAny(combinedText, "pricing", "cost", "price", "expensive", "cheap", "afford", "budget", "roi", "return on investment")) {
            return ConversationType.PRICING;
        }
        
        return ConversationType.GENERAL;
    }
    
    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
    
    public ConversationType getConversationType(String lastQuery, String conversationHistory) {
        return analyzeConversationType(lastQuery, conversationHistory);
    }
    
    /**
     * Get a rating prompt for idle users (replaced sales questions)
     */
    public String getRatingPrompt() {
        log.info("=== Getting rating prompt for idle user ===");
        String ratingPrompt = "How are you liking the chat session?";
        log.info("=== Generated rating prompt: {} ===", ratingPrompt);
        return ratingPrompt;
    }
    
    /**
     * Get a random sales-focused question for immediate sales prompts (not idle)
     */
    public String getRandomSalesQuestion() {
        log.info("=== Getting random sales question for immediate prompt ===");
        
        // Combine all sales-related questions
        List<String> allSalesQuestions = new ArrayList<>();
        allSalesQuestions.addAll(questionTemplates.get(ConversationType.SALES));
        allSalesQuestions.addAll(questionTemplates.get(ConversationType.PRICING));
        
        // Select a random sales question
        Random random = new Random();
        String selectedQuestion = allSalesQuestions.get(random.nextInt(allSalesQuestions.size()));
        
        log.info("=== Selected random sales question: {} ===", selectedQuestion);
        return selectedQuestion;
    }
    
    /**
     * Check if a query is sales-related
     */
    public boolean isSalesRelatedQuery(String query) {
        if (query == null) return false;
        String queryLower = query.toLowerCase();
        
        // Check for any sales or pricing keywords
        boolean isSales = containsAny(queryLower, 
            "demo", "trial", "price", "pricing", "cost", "buy", "purchase", 
            "sales", "quote", "plan", "expensive", "cheap", "afford", "budget", 
            "roi", "return on investment");
            
        log.info("Query '{}' is sales-related: {}", query, isSales);
        return isSales;
    }
    
    private void initializeFollowUpQuestions() {
        // Follow-ups for "Would you like to schedule a demo of our 75Health EHR platform?"
        Map<String, List<String>> demoFollowUps = new HashMap<>();
        demoFollowUps.put("yes", Arrays.asList(
            "Great! What day works best for you - this week or next week?",
            "Excellent! Would you prefer a morning or afternoon demo session?",
            "Perfect! How many providers are in your practice?",
            "Wonderful! What specific features are you most interested in seeing?"
        ));
        demoFollowUps.put("no", Arrays.asList(
            "No problem! Would you like to receive detailed product information instead?",
            "I understand. Would you prefer to start with a free trial?",
            "That's fine. Can I send you some case studies from similar practices?"
        ));
        questionFollowUps.put("Would you like to schedule a demo of our 75Health EHR platform?", demoFollowUps);
        
        // Follow-ups for "Interested in learning more about our pricing plans?"
        Map<String, List<String>> pricingFollowUps = new HashMap<>();
        pricingFollowUps.put("yes", Arrays.asList(
            "Great! How many providers would need access to the system?",
            "Excellent! Are you looking for monthly or annual billing options?",
            "Perfect! Would you like to see a comparison with your current costs?",
            "Wonderful! What's your current monthly EHR budget?"
        ));
        pricingFollowUps.put("no", Arrays.asList(
            "No worries! Would you like to know more about our features instead?",
            "I understand. Are you currently evaluating multiple EHR systems?",
            "That's okay. Would you like to see our ROI calculator?"
        ));
        questionFollowUps.put("Interested in learning more about our pricing plans?", pricingFollowUps);
        
        // Follow-ups for "Can I help you get started with a free trial?"
        Map<String, List<String>> trialFollowUps = new HashMap<>();
        trialFollowUps.put("yes", Arrays.asList(
            "Excellent! I'll need your email to set up your trial account. What's your email?",
            "Great choice! What type of practice do you run?",
            "Perfect! How soon would you like to start your trial?",
            "Wonderful! Would you like training included with your trial?"
        ));
        trialFollowUps.put("no", Arrays.asList(
            "No problem! Would you prefer to see a demo first?",
            "I understand. What information would be helpful for your decision?",
            "That's fine. Would you like to speak with our sales team instead?"
        ));
        questionFollowUps.put("Can I help you get started with a free trial?", trialFollowUps);
        
        // Follow-ups for "Would you like detailed pricing information for your practice size?"
        Map<String, List<String>> detailedPricingFollowUps = new HashMap<>();
        detailedPricingFollowUps.put("yes", Arrays.asList(
            "Great! How many providers are in your practice?",
            "Perfect! What specialty is your practice?",
            "Excellent! Do you need just EHR or integrated billing too?",
            "Wonderful! What's your typical monthly patient volume?"
        ));
        detailedPricingFollowUps.put("no", Arrays.asList(
            "No worries! What other information can I provide?",
            "I understand. Would you like to see general pricing tiers?",
            "That's okay. Are you in the early stages of evaluation?"
        ));
        questionFollowUps.put("Would you like detailed pricing information for your practice size?", detailedPricingFollowUps);
        
        // Follow-ups for "Would you like to speak with our sales team about implementation?"
        Map<String, List<String>> salesTeamFollowUps = new HashMap<>();
        salesTeamFollowUps.put("yes", Arrays.asList(
            "Perfect! What's the best phone number to reach you?",
            "Great! When would be the best time to call you?",
            "Excellent! What's your preferred communication method - phone or email?",
            "Wonderful! Should I schedule a call for this week or next?"
        ));
        salesTeamFollowUps.put("no", Arrays.asList(
            "No problem! Would you prefer to continue via chat or email?",
            "I understand. What information can I provide right now?",
            "That's fine. Would you like me to send you detailed product materials?"
        ));
        questionFollowUps.put("Would you like to speak with our sales team about implementation?", salesTeamFollowUps);
        
        // Follow-ups for "Want to know about volume discounts or special offers?"
        Map<String, List<String>> discountFollowUps = new HashMap<>();
        discountFollowUps.put("yes", Arrays.asList(
            "Great! How many users would you need licenses for?",
            "Perfect! Are you considering a multi-year commitment?",
            "Excellent! What's your target go-live date?",
            "Wonderful! Are you looking at multiple locations?"
        ));
        discountFollowUps.put("no", Arrays.asList(
            "No worries! What other aspects of our solution interest you?",
            "I understand. Would you like to see our standard pricing?",
            "That's okay. Are you interested in our free trial instead?"
        ));
        questionFollowUps.put("Want to know about volume discounts or special offers?", discountFollowUps);
        
        // Follow-ups for "Interested in comparing our plans with your current costs?"
        Map<String, List<String>> comparisonFollowUps = new HashMap<>();
        comparisonFollowUps.put("yes", Arrays.asList(
            "Great! What EHR system are you currently using?",
            "Perfect! What's your current monthly EHR cost?",
            "Excellent! How many providers are you paying for currently?",
            "Wonderful! What additional costs do you have - support, upgrades, hardware?"
        ));
        comparisonFollowUps.put("no", Arrays.asList(
            "No problem! Would you like to see our pricing breakdown instead?",
            "I understand. Are you in the early research phase?",
            "That's fine. What would be most helpful for your evaluation?"
        ));
        questionFollowUps.put("Interested in comparing our plans with your current costs?", comparisonFollowUps);
        
        log.info("Initialized {} question follow-up mappings", questionFollowUps.size());
    }
    
    /**
     * Get contextual follow-up questions based on the original question and user's response
     */
    public String getContextualFollowUp(String originalQuestion, String userResponse) {
        log.info("Getting contextual follow-up for question: '{}', response: '{}'", originalQuestion, userResponse);
        
        // Normalize the response
        String normalizedResponse = userResponse.toLowerCase().trim();
        if (normalizedResponse.contains("yes") || normalizedResponse.contains("yeah") || 
            normalizedResponse.contains("sure") || normalizedResponse.contains("ok")) {
            normalizedResponse = "yes";
        } else if (normalizedResponse.contains("no") || normalizedResponse.contains("not")) {
            normalizedResponse = "no";
        }
        
        // Get follow-ups for this question
        Map<String, List<String>> followUps = questionFollowUps.get(originalQuestion);
        if (followUps == null) {
            log.warn("No follow-ups found for question: '{}', returning random sales question", originalQuestion);
            return getRandomSalesQuestion();
        }
        
        // Get follow-ups for this response type
        List<String> responseFollowUps = followUps.get(normalizedResponse);
        if (responseFollowUps == null || responseFollowUps.isEmpty()) {
            log.warn("No follow-ups found for response: '{}', returning random sales question", normalizedResponse);
            return getRandomSalesQuestion();
        }
        
        // Select a random follow-up from the appropriate list
        Random random = new Random();
        String selectedFollowUp = responseFollowUps.get(random.nextInt(responseFollowUps.size()));
        
        log.info("Selected contextual follow-up: '{}'", selectedFollowUp);
        return selectedFollowUp;
    }
}