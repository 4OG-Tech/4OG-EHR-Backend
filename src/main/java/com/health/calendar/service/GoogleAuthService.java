package com.health.calendar.service;

import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.api.services.calendar.CalendarScopes;
import com.health.constants.AppConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;

@Service
public class GoogleAuthService {

    private static final String SCOPES = CalendarScopes.CALENDAR;

    @Value("${google.credentials.path}")
    private String credentialsPath;

    public String getAccessToken() throws IOException {

        if (credentialsPath == null || credentialsPath.isBlank()) {
            throw new FileNotFoundException(
                "Google credentials not configured. Set GOOGLE_CREDENTIALS_PATH (e.g. file:/path/to/google-api-credentials.json)"
            );
        }

        // Supports "file:/abs/path.json" or "classpath:name.json" (plain names resolve from classpath)
        Resource resource = new DefaultResourceLoader().getResource(credentialsPath);
        if (!resource.exists()) {
            throw new FileNotFoundException("Google credentials file not found: " + credentialsPath);
        }

        try (InputStream serviceAccountStream = resource.getInputStream()) {
            GoogleCredentials credentials = ServiceAccountCredentials
                    .fromStream(serviceAccountStream)
                    .createScoped(Collections.singleton(SCOPES))
                    .createDelegated(AppConstants.ADMIN_EMAIL);

            credentials.refreshIfExpired();
            AccessToken accessToken = credentials.getAccessToken();

            return accessToken.getTokenValue();
        }
    }
}
