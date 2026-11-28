package com.health.chatbot.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
public class WebClientConfig {
    
    @Bean
    public WebClient webClient() {
        // Configure connection pooling
        ConnectionProvider connectionProvider = ConnectionProvider.builder("claude-api-pool")
            .maxConnections(50)  // Max connections in pool
            .maxIdleTime(Duration.ofSeconds(30))  // Max idle time
            .maxLifeTime(Duration.ofMinutes(5))   // Max connection lifetime
            .pendingAcquireTimeout(Duration.ofSeconds(10))  // Timeout waiting for connection
            .evictInBackground(Duration.ofSeconds(30))      // Background eviction interval
            .build();
        
        // Configure HTTP client with timeouts and connection pooling
        HttpClient httpClient = HttpClient.create(connectionProvider)
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 10000)  // 10 second connection timeout
            .doOnConnected(conn -> 
                conn.addHandlerLast(new ReadTimeoutHandler(30, TimeUnit.SECONDS))   // 30 second read timeout
                    .addHandlerLast(new WriteTimeoutHandler(10, TimeUnit.SECONDS))  // 10 second write timeout
            )
            .responseTimeout(Duration.ofSeconds(30));  // 30 second response timeout
        
        return WebClient.builder()
            .clientConnector(new ReactorClientHttpConnector(httpClient))
            .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024)) // 10MB buffer
            .build();
    }
}