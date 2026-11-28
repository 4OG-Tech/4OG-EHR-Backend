package com.health.admin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.google.gson.Gson;
import com.health.admin.constants.AdminConstants;
import com.health.admin.filter.AdminJwtAuthenticationFilter;
import com.health.admin.repository.AdminUserListRepository;
import com.health.admin.service.AdminJwtService;

import lombok.RequiredArgsConstructor;

/**
 * Security configuration for admin module
 * This configuration is designed to be microservices-ready
 * Can be extracted to a separate admin service in the future
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class AdminSecurityConfig {

    private final AdminJwtService adminJwtService;
    private final AdminUserListRepository adminUserListRepository;
    private final Gson gson;

    /**
     * Create AdminJwtAuthenticationFilter as a Bean
     * Not @Component to avoid global servlet filter registration
     */
    @Bean
    public AdminJwtAuthenticationFilter adminJwtAuthenticationFilter() {
        return new AdminJwtAuthenticationFilter(adminJwtService, adminUserListRepository, gson);
    }

    /**
     * Admin-specific security filter chain
     * Processes requests to /api/admin/** endpoints
     * Uses separate AdminJwtAuthenticationFilter for admin JWT validation
     */
    @Bean
    @Order(2)
    public SecurityFilterChain adminSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher(AdminConstants.ADMIN_SECURITY_PATH + "/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    AdminConstants.ADMIN_SECURITY_PATH + AdminConstants.AUTH_PATH + AdminConstants.LOGIN_PATH,
                    AdminConstants.ADMIN_SECURITY_PATH + AdminConstants.AUTH_PATH + AdminConstants.REFRESH_TOKEN_PATH
                ).permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(adminJwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
