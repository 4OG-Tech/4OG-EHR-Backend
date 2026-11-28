package com.health.chatbot.model;

import java.util.List;
import java.util.Map;

public class FaqData {
    private String generated;
    private int totalQuestions;
    private int totalPages;
    private String averageQuestionsPerPage;
    private List<String> categories;
    private Map<String, Object> statistics;
    private List<Question> faqs;
    
    // Keep backward compatibility
    private Map<String, Object> metadata;
    private Map<String, List<Question>> categoriesMap;
    private List<Question> questions;

    // Getters and setters
    public String getGenerated() { return generated; }
    public void setGenerated(String generated) { this.generated = generated; }
    
    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }
    
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
    
    public String getAverageQuestionsPerPage() { return averageQuestionsPerPage; }
    public void setAverageQuestionsPerPage(String averageQuestionsPerPage) { this.averageQuestionsPerPage = averageQuestionsPerPage; }
    
    public List<String> getCategories() { return categories; }
    public void setCategories(List<String> categories) { this.categories = categories; }
    
    public Map<String, Object> getStatistics() { return statistics; }
    public void setStatistics(Map<String, Object> statistics) { this.statistics = statistics; }
    
    public List<Question> getFaqs() { return faqs; }
    public void setFaqs(List<Question> faqs) { this.faqs = faqs; }
    
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    
    public Map<String, List<Question>> getCategoriesMap() { return categoriesMap; }
    public void setCategoriesMap(Map<String, List<Question>> categoriesMap) { this.categoriesMap = categoriesMap; }
    
    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }
}