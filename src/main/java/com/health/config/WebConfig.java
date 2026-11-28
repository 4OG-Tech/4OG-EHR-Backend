package com.health.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/v1",
                HandlerTypePredicate.forAnnotation(RestController.class).and(HandlerTypePredicate.forBasePackage("com.health")));
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(
                    "http://localhost:8080",
                    "http://localhost:3000",
                    "http://localhost:4200",
                    "http://localhost:8100",
                    "http://192.168.1.59:4200",
                    "https://chat.75health.com",
                    "http://chat.75health.com",
                    "https://test.75health.com",
                    "http://test.75health.com",
                    "https://75health.com",
                    "http://75health.com",
                    "https://chat.kaaspro.com",
                    "http://chat.kaaspro.com",
                    "https://test.kaaspro.com",
                    "http://test.kaaspro.com",
                    "https://kaaspro.com",
                    "http://kaaspro.com"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("X-Parent-URL")
                .allowCredentials(true);
    }
}