package com.health.external.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import io.sentry.Sentry;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j // Use Lombok for logging
@RequiredArgsConstructor
public class SessionService {


    private HttpSession httpSession;

    /**
     * Creates a session and stores user details in session attributes.
     * Returns session information in a map.
     */
    public Map<String, Object> createSession(Map<String, Object> partyDetail) {
        Map<String, Object> result = new HashMap<>();
        try {
            String sessionId = httpSession.getId();
            String username = (String) partyDetail.get("userLoginId");
            String partyId = (String) partyDetail.get("partyId");
            String role = (String) partyDetail.get("roleTypeId");

            // Set session attributes
            httpSession.setAttribute("username75", username);
            httpSession.setAttribute("LPiD", partyId);
            httpSession.setAttribute("LUiD", username);
            httpSession.setAttribute("LRiD", role);
            httpSession.setMaxInactiveInterval(30 * 60);

            // Prepare response
            result.put("username75", username);
            result.put("sessionId", sessionId);
        } catch (Exception e) {
            log.error("Error creating session: {}", e.getMessage(), e);
            Sentry.captureException(e);
        }
        return result;
    }

    /**
     * Destroys the session and removes session attributes.
     * Ensures session cleanup to prevent unauthorized access.
     */
    public void destroySession(String sessionValue) {
        try {
            if (sessionValue != null) {
                // Perform logout and cleanup logic
                httpSession.invalidate();
            }
        } catch (Exception e) {
            log.error("Error destroying session: {}", e.getMessage(), e);
            Sentry.captureException(e);
        }
    }


    /**
     * Validates if a session is active.
     * Returns true if the session is valid, false otherwise.
     */
    public boolean sessionValidate(HttpServletRequest request) {
        try {
            Map<String, Object> sessionValidate = getSessionValues(request);
            return !"sessionDeleted".equals(sessionValidate.get("username75"));
        } catch (Exception e) {
            log.error("Error validating session: {}", e.getMessage(), e);
            Sentry.captureException(e);
            return false;
        }
    }

    /**
     * Retrieves stored session values.
     * Returns a map with session attributes or indicates if the session is deleted.
     */
    public Map<String, Object> getSessionValues(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            HttpSession session = request.getSession(true);
            if (session.getAttribute("username75") != null) {
                result.put("username75", session.getAttribute("username75").toString());
            } else {
                result.put("username75", "sessionDeleted");
            }
        } catch (Exception e) {
            log.error("Error getting session values: {}", e.getMessage(), e);
            Sentry.captureException(e);
            result.put("username75", "sessionDeleted");
        }
        return result;
    }
}
