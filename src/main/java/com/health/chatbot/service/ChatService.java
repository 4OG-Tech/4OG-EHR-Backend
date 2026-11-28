package com.health.chatbot.service;

import com.health.chatbot.config.DataLoader;
import com.health.chatbot.model.ChatRequest;
import com.health.chatbot.model.ChatResponse;
import com.health.chatbot.model.Question;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

@Service
public class ChatService {
    
    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private final DataLoader dataLoader;
    
    public ChatService(DataLoader dataLoader) {
        this.dataLoader = dataLoader;
    }
    
    public ChatResponse processQuery(ChatRequest request) {
        String query = request.getQuery().toLowerCase().trim();
        String category = request.getCategory();
        
        // Handle both old and new data format
        List<Question> allQuestions = dataLoader.getFaqData().getFaqs() != null ? 
                dataLoader.getFaqData().getFaqs() : 
                dataLoader.getFaqData().getQuestions();
        
        // Filter by category if specified
        if (category != null && !category.isEmpty()) {
            allQuestions = allQuestions.stream()
                    .filter(q -> q.getCategory().equalsIgnoreCase(category))
                    .collect(Collectors.toList());
        }
        
        // Find best matching question
        Question bestMatch = findBestMatch(query, allQuestions);
        
        if (bestMatch != null) {
            // Find related questions
            List<Question> relatedQuestions = findRelatedQuestions(bestMatch, allQuestions, 3);
            
            ChatResponse response = new ChatResponse(
                    bestMatch.getAnswer(),
                    relatedQuestions,
                    true,
                    bestMatch.getCategory()
            );
            response.setSessionId(generateSessionId());
            response.setFeedbackRequested(false);
            response.setTimestamp(LocalDateTime.now().toString());
            
            return response;
        } else {
            // No exact match found, return suggestions
            List<Question> suggestions = findSuggestions(query, allQuestions, 5);
            
            String message = "I couldn't find an exact answer to your question. " +
                    "Here are some related topics that might help:";
            
            ChatResponse response = new ChatResponse(
                    message,
                    suggestions,
                    false,
                    null
            );
            response.setSessionId(generateSessionId());
            response.setFeedbackRequested(false);
            response.setTimestamp(LocalDateTime.now().toString());
            
            return response;
        }
    }
    
    private Question findBestMatch(String query, List<Question> questions) {
        double threshold = 0.2; // Even lower threshold for better matching
        Question bestMatch = null;
        double bestScore = 0;
        
        for (Question question : questions) {
            // Check both title and content for RAG format
            double titleScore = calculateSimilarity(query, question.getQuestion().toLowerCase());
            double contentScore = calculateSimilarity(query, question.getAnswer().toLowerCase()) * 0.9; // Higher weight for content
            
            // Give bonus for specific keywords in content
            String content = question.getAnswer().toLowerCase();
            if (query.contains("founder") && content.contains("founded")) {
                contentScore += 0.4; // Boost for founder-related queries
            }
            if (query.contains("kumar") && content.contains("kumar")) {
                contentScore += 0.3; // Boost for specific names
            }
            
            double maxScore = Math.max(titleScore, contentScore);
            if (maxScore > bestScore && maxScore >= threshold) {
                bestScore = maxScore;
                bestMatch = question;
            }
        }
        
        return bestMatch;
    }
    
    private List<Question> findRelatedQuestions(Question mainQuestion, List<Question> allQuestions, int limit) {
        // First, try to get questions from the same category (excluding the main question)
        List<Question> sameCategoryQuestions = allQuestions.stream()
                .filter(q -> !q.equals(mainQuestion))
                .filter(q -> q.getCategory().equals(mainQuestion.getCategory()))
                .collect(Collectors.toList());
        
        // Shuffle for randomness
        Collections.shuffle(sameCategoryQuestions);
        
        // If we have enough questions from the same category, return them
        if (sameCategoryQuestions.size() >= limit) {
            return sameCategoryQuestions.stream()
                    .limit(limit)
                    .collect(Collectors.toList());
        }
        
        // If not enough questions in the same category, add from other categories
        List<Question> result = new ArrayList<>(sameCategoryQuestions);
        
        // Get questions from other categories
        List<Question> otherQuestions = allQuestions.stream()
                .filter(q -> !q.equals(mainQuestion))
                .filter(q -> !q.getCategory().equals(mainQuestion.getCategory()))
                .collect(Collectors.toList());
        
        // Shuffle other questions for variety
        Collections.shuffle(otherQuestions);
        
        // Add questions from other categories until we reach the limit
        for (Question q : otherQuestions) {
            if (result.size() >= limit) break;
            if (!result.contains(q)) {
                result.add(q);
            }
        }
        
        return result;
    }
    
    private List<Question> findSuggestions(String query, List<Question> questions, int limit) {
        Map<Question, Double> scoreMap = new HashMap<>();
        
        for (Question question : questions) {
            double score = calculateSimilarity(query, question.getQuestion().toLowerCase());
            if (score > 0.1) {
                scoreMap.put(question, score);
            }
        }
        
        // If we have scored questions, use them
        if (!scoreMap.isEmpty()) {
            // Get top scored questions (twice the limit for variety)
            List<Question> topQuestions = scoreMap.entrySet().stream()
                    .sorted(Map.Entry.<Question, Double>comparingByValue().reversed())
                    .limit(limit * 2)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
            
            // Shuffle for variety and return limit
            Collections.shuffle(topQuestions);
            return topQuestions.stream()
                    .limit(limit)
                    .collect(Collectors.toList());
        }
        
        // If no good matches, return random questions
        List<Question> randomQuestions = new ArrayList<>(questions);
        Collections.shuffle(randomQuestions);
        return randomQuestions.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    private double calculateSimilarity(String query, String question) {
        // Split into words
        Set<String> queryWords = new HashSet<>(Arrays.asList(query.split("\\s+")));
        Set<String> questionWords = new HashSet<>(Arrays.asList(question.split("\\s+")));
        
        // Remove common words
        Set<String> commonWords = Set.of("what", "is", "the", "a", "an", "of", "in", "to", "for", "and", "or", "how", "does", "who");
        queryWords.removeAll(commonWords);
        questionWords.removeAll(commonWords);
        
        if (queryWords.isEmpty() || questionWords.isEmpty()) {
            return 0;
        }
        
        // Calculate Jaccard similarity
        Set<String> intersection = new HashSet<>(queryWords);
        intersection.retainAll(questionWords);
        
        Set<String> union = new HashSet<>(queryWords);
        union.addAll(questionWords);
        
        double jaccardSimilarity = (double) intersection.size() / union.size();
        
        // Boost score if query is contained in question or vice versa
        if (question.contains(query)) {
            jaccardSimilarity += 0.3;
        }
        if (query.contains(question)) {
            jaccardSimilarity += 0.2;
        }
        
        return Math.min(jaccardSimilarity, 1.0);
    }
    
    public Set<String> getAllCategories() {
        // Handle both old and new data format
        if (dataLoader.getFaqData().getCategories() != null) {
            return new HashSet<>(dataLoader.getFaqData().getCategories());
        } else if (dataLoader.getFaqData().getCategoriesMap() != null) {
            return dataLoader.getFaqData().getCategoriesMap().keySet();
        }
        return new HashSet<>();
    }
    
    public List<Question> getQuestionsByCategory(String category) {
        // Handle both old and new data format
        if (dataLoader.getFaqData().getCategoriesMap() != null) {
            return dataLoader.getFaqData().getCategoriesMap().getOrDefault(category, new ArrayList<>());
        } else {
            // For new format, filter from all questions
            List<Question> allQuestions = dataLoader.getFaqData().getFaqs() != null ? 
                    dataLoader.getFaqData().getFaqs() : 
                    dataLoader.getFaqData().getQuestions();
            
            return allQuestions.stream()
                    .filter(q -> q.getCategory().equalsIgnoreCase(category))
                    .collect(Collectors.toList());
        }
    }
    
    private String generateSessionId() {
        return "session_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }
    
    public List<Question> getRandomQuestions(int limit) {
        // Get questions from generic categories that work for any business type
        List<String> goodCategories = Arrays.asList("company_info", "pricing_plans", "support_services", "features");
        List<Question> allGoodQuestions = new ArrayList<>();
        
        // Collect questions from good categories
        for (String category : goodCategories) {
            List<Question> categoryQuestions = getQuestionsByCategory(category);
            if (categoryQuestions != null && !categoryQuestions.isEmpty()) {
                allGoodQuestions.addAll(categoryQuestions);
            }
        }
        
        // If no questions found, fallback to all questions
        if (allGoodQuestions.isEmpty()) {
            allGoodQuestions = dataLoader.getFaqData().getFaqs() != null ? 
                    dataLoader.getFaqData().getFaqs() : 
                    dataLoader.getFaqData().getQuestions();
        }
        
        // Shuffle and return limited number
        Collections.shuffle(allGoodQuestions);
        return allGoodQuestions.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
}