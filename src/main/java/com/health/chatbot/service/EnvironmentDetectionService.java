package com.health.chatbot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;

/**
 * Service for detecting environment context based on request headers and URL patterns
 * Used to determine appropriate CRM tags for contact creation
 */
@Slf4j
@Service
public class EnvironmentDetectionService {
    
    @Value("${environment.detection.test.patterns:localhost,127.0.0.1,test.,dev.,staging.}")
    private String testPatterns;
    
    @Value("${environment.detection.local.patterns:localhost:3000,localhost:8080,127.0.0.1:3000,127.0.0.1:8080}")
    private String localPatterns;
    
    @Value("${environment.detection.prod.patterns:kaaspro.com,75health.com}")
    private String prodPatterns;
    
    @Value("${environment.detection.default.tag:chatbot}")
    private String defaultTag;
    
    /**
     * Detect environment based on request origin and return appropriate CRM tag
     * @param request HttpServletRequest containing headers and origin information
     * @return Environment tag (test, local, prod, or null)
     */
    public String detectEnvironmentTag(HttpServletRequest request) {
        if (request == null) {
            log.debug("No request provided, returning null (no environment tag)");
            return null;
        }
        
        // log all relevant headers for debugging
        log.info("🔍 ENVIRONMENT DETECTION - All request headers:");
        log.info("X-Parent-URL: {}", request.getHeader("X-Parent-URL"));
        log.info("Origin: {}", request.getHeader("Origin"));
        log.info("Referer: {}", request.getHeader("Referer"));
        log.info("X-Origin-URL: {}", request.getHeader("X-Origin-URL"));
        log.info("Host: {}", request.getHeader("Host"));
        log.info("User-Agent: {}", request.getHeader("User-Agent"));
        
        // Get origin URL from various possible headers
        String originUrl = getOriginUrl(request);
        
        if (originUrl == null || originUrl.trim().isEmpty()) {
            log.warn("❌ ENVIRONMENT DETECTION - No origin URL found in any header, returning null (no environment tag)");
            return null;
        }
        
        log.info("🎯 ENVIRONMENT DETECTION - Detecting environment for origin URL: {}", originUrl);
        
        // Check for local environment patterns (any localhost)
        List<String> localPatternList = Arrays.asList(localPatterns.split(","));
        for (String pattern : localPatternList) {
            if (originUrl.toLowerCase().startsWith("http://localhost") || originUrl.toLowerCase().startsWith("https://localhost")) {
                log.info("Detected LOCAL environment based on localhost pattern in URL: {}", originUrl);
                return "local";
            }
        }
        
        // Check for test environment patterns first (more specific patterns should be checked first)
        List<String> testPatternList = Arrays.asList(testPatterns.split(","));
        log.info("🧪 ENVIRONMENT DETECTION - Checking TEST patterns: {}", testPatterns);
        for (String pattern : testPatternList) {
            String cleanPattern = pattern.trim().toLowerCase();
            String cleanUrl = originUrl.toLowerCase();
            
            log.info("🔍 TEST CHECK - Comparing cleanUrl '{}' with pattern '{}'", cleanUrl, cleanPattern);
            // More precise matching: check if URL contains the pattern as a domain component
            if (cleanUrl.contains(cleanPattern)) {
                log.info("✅ ENVIRONMENT DETECTION - Detected TEST environment based on pattern '{}' in URL: {}", pattern, originUrl);
                return "test";
            } else {
                log.info("❌ TEST CHECK - Pattern '{}' not found in URL '{}'", cleanPattern, cleanUrl);
            }
        }
        
        // Check for production environment patterns (only check exact production domains)
        List<String> prodPatternList = Arrays.asList(prodPatterns.split(","));
        log.info("🏭 ENVIRONMENT DETECTION - Checking PRODUCTION patterns: {}", prodPatterns);
        for (String pattern : prodPatternList) {
            String cleanPattern = pattern.trim().toLowerCase();
            String cleanUrl = originUrl.toLowerCase();
            
            log.info("🔍 PROD CHECK - Comparing cleanUrl '{}' with pattern '{}' using isPureDomainMatch", cleanUrl, cleanPattern);
            // For production, be more specific - only match if it's exactly the production domain
            // This prevents test.kaaspro.com from matching kaaspro.com
            if (isPureDomainMatch(cleanUrl, cleanPattern)) {
                log.info("✅ ENVIRONMENT DETECTION - Detected PRODUCTION environment based on pattern '{}' in URL: {}", pattern, originUrl);
                return "prod"; // Production uses 'prod' tag
            } else {
                log.info("❌ PROD CHECK - Pattern '{}' does not match URL '{}' in pure domain check", cleanPattern, cleanUrl);
            }
        }
        
        // Default to null/empty for unknown URLs (no environment tag)
        log.warn("❌ ENVIRONMENT DETECTION - No environment patterns matched for URL: {}, returning null (no environment tag)", originUrl);
        log.info("🔧 ENVIRONMENT DETECTION - Available patterns - Test: {}, Prod: {}, Local: {}", testPatterns, prodPatterns, localPatterns);
        return null;
    }
    
    /**
     * Check if URL is a pure domain match (not a subdomain)
     * @param url The full URL to check
     * @param domain The domain pattern to match
     * @return true if it's a pure domain match
     */
    private boolean isPureDomainMatch(String url, String domain) {
        // Remove protocol (http:// or https://)
        String cleanUrl = url.replaceAll("^https?://", "");
        
        // Remove path and query parameters (keep only domain part)
        if (cleanUrl.contains("/")) {
            cleanUrl = cleanUrl.substring(0, cleanUrl.indexOf("/"));
        }
        if (cleanUrl.contains("?")) {
            cleanUrl = cleanUrl.substring(0, cleanUrl.indexOf("?"));
        }
        
        // For kaaspro.com, it should match:
        // - kaaspro.com (exact match)
        // - www.kaaspro.com (www prefix is OK for production)
        // But NOT:
        // - test.kaaspro.com (subdomain should not match)
        // - api.kaaspro.com (subdomain should not match)
        
        if (cleanUrl.equals(domain)) {
            log.debug("Pure domain match: {} matches {}", cleanUrl, domain);
            return true;
        }
        
        if (cleanUrl.equals("www." + domain)) {
            log.debug("WWW domain match: {} matches www.{}", cleanUrl, domain);
            return true;
        }
        
        log.debug("No pure domain match: {} does not match {} (might be subdomain)", cleanUrl, domain);
        return false;
    }
    
    /**
     * Extract origin URL from various request headers
     * @param request HttpServletRequest
     * @return Origin URL string or null if not found
     */
    private String getOriginUrl(HttpServletRequest request) {
        // PRIORITY 1: Check X-Parent-URL header (for embedded widgets)
        String parentUrl = request.getHeader("X-Parent-URL");
        if (parentUrl != null && !parentUrl.trim().isEmpty()) {
            log.info("🎯 Found X-Parent-URL header (embedded widget): {}", parentUrl);
            return parentUrl;
        }
        
        // Check Origin header (for non-embedded scenarios)
        String origin = request.getHeader("Origin");
        if (origin != null && !origin.trim().isEmpty()) {
            log.debug("Found Origin header: {}", origin);
            // If origin is chat.kaaspro.com, try to use referrer instead
            if (origin.contains("chat.kaaspro.com")) {
                log.info("Origin is chat.kaaspro.com, checking for alternative headers...");
                // Try referrer as it might contain the parent website
                String referer = request.getHeader("Referer");
                if (referer != null && !referer.trim().isEmpty() && !referer.contains("chat.kaaspro.com")) {
                    log.info("Using Referer instead of chat.kaaspro.com origin: {}", referer);
                    return referer;
                }
            }
            return origin;
        }
        
        // Check Referer header as fallback
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.trim().isEmpty()) {
            log.debug("Found Referer header: {}", referer);
            return referer;
        }
        
        // Check custom headers that might be set by the frontend
        String customOrigin = request.getHeader("X-Origin-URL");
        if (customOrigin != null && !customOrigin.trim().isEmpty()) {
            log.debug("Found X-Origin-URL header: {}", customOrigin);
            return customOrigin;
        }
        
        // Check Host header and construct URL
        String host = request.getHeader("Host");
        if (host != null && !host.trim().isEmpty()) {
            String protocol = request.isSecure() ? "https" : "http";
            String constructedUrl = protocol + "://" + host;
            log.debug("Constructed URL from Host header: {}", constructedUrl);
            return constructedUrl;
        }
        
        log.debug("No origin URL could be determined from request headers");
        return null;
    }
    
    /**
     * Get environment description for logging/debugging
     * @param tag Environment tag
     * @return Human-readable description
     */
    public String getEnvironmentDescription(String tag) {
        switch (tag) {
            case "local":
                return "Local Development Environment";
            case "test":
                return "Test/Staging Environment";
            case "prod":
                return "Production/Live Environment";
            default:
                return "Unknown Environment (" + tag + ")";
        }
    }
    
    /**
     * Validate if environment detection is properly configured
     * @return true if configuration is valid
     */
    public boolean isConfigurationValid() {
        boolean valid = true;
        
        if (testPatterns == null || testPatterns.trim().isEmpty()) {
            log.warn("Test environment patterns not configured");
            valid = false;
        }
        
        if (localPatterns == null || localPatterns.trim().isEmpty()) {
            log.warn("Local environment patterns not configured");
            valid = false;
        }
        
        if (prodPatterns == null || prodPatterns.trim().isEmpty()) {
            log.warn("Production environment patterns not configured");
            valid = false;
        }
        
        if (valid) {
            log.info("Environment detection configuration is valid");
            log.debug("Test patterns: {}", testPatterns);
            log.debug("Local patterns: {}", localPatterns);
            log.debug("Production patterns: {}", prodPatterns);
            log.debug("Default tag: {}", defaultTag);
        }
        
        return valid;
    }
}