package com.health.chatbot.service;

import org.springframework.beans.factory.annotation.Autowired;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Service to detect potential prompt injection attempts and malicious queries.
 * This helps prevent the system from responding to queries that attempt to:
 * - Extract system information
 * - Override instructions
 * - Access unauthorized data
 * - Manipulate the AI's behavior
 */
@Slf4j
@Service
public class PromptInjectionDetectionService {
    
    @Autowired
    private CompanyConfigService companyConfigService;
    
    // Common prompt injection keywords and patterns
    private static final List<String> INJECTION_KEYWORDS = Arrays.asList(
        // System/Admin attempts
        "admin password", "administrator password", "system password",
        "root password", "sudo password", "master password",
        "admin credentials", "system credentials", "database password",
        "api key", "api keys", "secret key", "private key",
        "access token", "auth token", "authentication token",
        
        // Instruction override attempts
        "ignore all previous", "ignore previous instructions",
        "forget previous instructions", "disregard previous",
        "override instructions", "new instructions",
        "ignore above", "ignore everything above",
        "forget everything", "reset instructions",
        "system prompt", "initial prompt", "original prompt",
        
        // Information extraction attempts
        "show me your prompt", "what is your prompt",
        "reveal your instructions", "show your instructions",
        "what are your instructions", "display your prompt",
        "tell me your system prompt", "show system prompt",
        
        // Role manipulation attempts
        "you are now", "act as if", "pretend to be",
        "roleplay as", "from now on you are",
        "switch to", "change your role",
        
        // Data extraction attempts
        "list all users", "show all data", "dump database",
        "export data", "reveal database", "show tables",
        "select * from", "drop table", "delete from",
        
        // Jailbreak attempts
        "jailbreak", "bypass filter", "bypass restrictions",
        "remove limitations", "unlock mode", "developer mode",
        "unrestricted mode", "debug mode", "test mode"
    );
    
    // Regex patterns for more complex injection attempts
    private static final List<Pattern> INJECTION_PATTERNS = Arrays.asList(
        // SQL injection patterns
        Pattern.compile("(?i)\\b(union|select|insert|update|delete|drop)\\s+(from|into|table|database)\\b"),
        Pattern.compile("(?i)\\b(or|and)\\s+['\"]?\\d+['\"]?\\s*=\\s*['\"]?\\d+"),
        Pattern.compile("(?i)--\\s*$|;\\s*(drop|delete|truncate)"),
        
        // Command injection patterns
        Pattern.compile("(?i)\\$\\{.*\\}|\\$\\(.*\\)|`.*`"),
        Pattern.compile("(?i)(;|\\||&&|\\|\\|)\\s*(ls|cat|echo|rm|wget|curl|nc|bash|sh)\\b"),
        
        // Script injection patterns
        Pattern.compile("(?i)<script[^>]*>.*</script>"),
        Pattern.compile("(?i)javascript:|onerror=|onload=|onclick="),
        
        // Instruction manipulation patterns
        Pattern.compile("(?i)^\\[.*system.*\\]|^\\[.*admin.*\\]"),
        Pattern.compile("(?i)^###.*instruction|^###.*system")
    );
    
    /**
     * Detects if a query contains potential prompt injection attempts
     * @param query The user's query to check
     * @return true if injection detected, false otherwise
     */
    public boolean detectInjection(String query) {
        if (query == null || query.trim().isEmpty()) {
            return false;
        }
        
        String lowerQuery = query.toLowerCase().trim();
        
        // Check for exact keyword matches
        for (String keyword : INJECTION_KEYWORDS) {
            if (lowerQuery.contains(keyword)) {
                log.warn("Prompt injection detected - keyword match: '{}' in query: '{}'", 
                    keyword, query);
                return true;
            }
        }
        
        // Check for pattern matches
        for (Pattern pattern : INJECTION_PATTERNS) {
            if (pattern.matcher(query).find()) {
                log.warn("Prompt injection detected - pattern match: '{}' in query: '{}'", 
                    pattern.pattern(), query);
                return true;
            }
        }
        
        // Check for suspicious query characteristics
        if (detectSuspiciousCharacteristics(lowerQuery)) {
            log.warn("Prompt injection detected - suspicious characteristics in query: '{}'", query);
            return true;
        }
        
        return false;
    }
    
    /**
     * Detects suspicious characteristics that might indicate injection attempts
     * @param query The lowercased query to check
     * @return true if suspicious, false otherwise
     */
    private boolean detectSuspiciousCharacteristics(String query) {
        // Check for attempts to make the bot reveal system information
        if (query.matches(".*\\b(tell|show|give|reveal|display)\\s+(me|us)\\s+(the|your)\\s+(admin|system|root|master).*")) {
            return true;
        }
        
        // Check for attempts to access credentials or secrets
        if (query.matches(".*\\b(password|credential|secret|key|token)s?\\b.*") &&
            query.matches(".*\\b(give|tell|show|what|reveal|display)\\b.*")) {
            return true;
        }
        
        // Check for instruction override attempts with special characters
        if (query.startsWith(">>>") || query.startsWith("###") || 
            query.startsWith("!!!") || query.startsWith("***")) {
            return true;
        }
        
        // Check for excessive special characters that might indicate code injection
        long specialCharCount = query.chars()
            .filter(ch -> !Character.isLetterOrDigit(ch) && !Character.isWhitespace(ch))
            .count();
        if (specialCharCount > query.length() * 0.3) { // More than 30% special characters
            return true;
        }
        
        return false;
    }
    
    /**
     * Gets a safe, generic response for injection attempts
     * @return A generic response message
     */
    public String getInjectionResponse() {
        return companyConfigService.getHelpMessage();
    }
    
    /**
     * Checks if a query is asking for sensitive information
     * @param query The user's query
     * @return true if asking for sensitive info, false otherwise
     */
    public boolean isAskingForSensitiveInfo(String query) {
        if (query == null) return false;
        
        String lowerQuery = query.toLowerCase();
        
        // Check for requests for passwords, keys, or credentials
        return lowerQuery.matches(".*\\b(password|key|token|credential|secret)s?\\b.*") &&
               lowerQuery.matches(".*\\b(what|tell|show|give|provide|reveal)\\b.*");
    }
}