package com.health.chatbot.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service for managing company configuration and branding
 * Provides centralized access to company name and display information
 */
@Service
public class CompanyConfigService {
    
    @Value("${company.name:75health}")
    private String companyName;
    
    @Value("${company.display.name:75Health}")
    private String companyDisplayName;
    
    @Value("${company.website:https://75health.com}")
    private String companyWebsite;
    
    /**
     * Get the company name (used for technical/internal purposes)
     * @return Company name (e.g., "75health")
     */
    public String getCompanyName() {
        return companyName;
    }
    
    /**
     * Get the company display name (used for user-facing content)
     * @return Company display name (e.g., "75Health")
     */
    public String getCompanyDisplayName() {
        return companyDisplayName;
    }
    
    /**
     * Get company possessive form for sentences like "Company's services"
     * @return Company display name with possessive apostrophe
     */
    public String getCompanyPossessive() {
        return companyDisplayName + "'s";
    }
    
    /**
     * Get chatbot branding text
     * @return Branded chatbot name (e.g., "75Health Chatbot")
     */
    public String getChatbotName() {
        return companyDisplayName + " Chatbot";
    }
    
    /**
     * Get welcome message with company branding
     * @return Welcome message with company name
     */
    public String getWelcomeMessage() {
        return "Hello! Welcome to " + companyDisplayName + " ✨";
    }
    
    /**
     * Get generic help message with company branding
     * @return Help message referencing company services
     */
    public String getHelpMessage() {
        return "I can help you with questions about " + getCompanyPossessive() + 
               " services and solutions. Please ask me about our offerings, capabilities, " +
               "or how we can assist your business needs.";
    }
    
    /**
     * Get follow-up question with company branding
     * @return Follow-up question about company services
     */
    public String getFollowUpQuestion() {
        return "Is there anything else about " + companyDisplayName + " services you'd like to know?";
    }
    
    /**
     * Get company website URL
     * @return Company website URL
     */
    public String getCompanyWebsite() {
        return companyWebsite;
    }
}