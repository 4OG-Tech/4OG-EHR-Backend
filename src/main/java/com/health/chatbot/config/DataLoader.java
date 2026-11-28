package com.health.chatbot.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.chatbot.model.FaqData;
import com.health.chatbot.model.Question;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DataLoader {
    
    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);
    
    private FaqData faqData;
    private final ObjectMapper objectMapper;
    
    public DataLoader(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    
    public FaqData getFaqData() {
        return faqData;
    }
    
    @PostConstruct
    public void loadData() {
        try {
            ClassPathResource resource = new ClassPathResource("RAG.json");
            
            // Check if resource exists first
            if (!resource.exists()) {
                log.warn("RAG.json not found, creating empty FAQ data");
                faqData = new FaqData();
                faqData.setFaqs(List.of());
                return;
            }
            
            // For RAG.json, it's an array of questions directly
            Question[] questionsArray = objectMapper.readValue(resource.getInputStream(), Question[].class);
            faqData = new FaqData();
            faqData.setFaqs(List.of(questionsArray));
            
            int questionCount = questionsArray.length;
            
            // Count unique categories from RAG data
            Set<String> uniqueCategories = faqData.getFaqs().stream()
                    .map(Question::getCategory)
                    .collect(Collectors.toSet());
            int categoryCount = uniqueCategories.size();
            
            log.info("Successfully loaded {} questions from {} categories", 
                    questionCount, categoryCount);
        } catch (Exception e) {
            log.error("Failed to load FAQ data: {}", e.getMessage());
            log.warn("Creating empty FAQ data to allow server startup");
            faqData = new FaqData();
            faqData.setFaqs(List.of());
        }
    }
}