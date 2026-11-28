package com.health.config;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.util.FileSize;
import io.sentry.Sentry;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LogbackConfiguration {

    private final LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();

    @Bean
    @ConditionalOnProperty(name = "spring.profiles.active", havingValue = "prod")
    public Logger configureProductionLogging(@Value("${sentry.dsn}") String sentryDsn) {
        // Initialize Sentry for Production
        Sentry.init(options -> {
            options.setDsn(sentryDsn);
            options.setEnvironment("production");
            options.setTracesSampleRate(1.0);
            options.setDebug(false); // Set to false in production
        });
        
        Logger rootLogger = loggerContext.getLogger("ROOT");
        rootLogger.setLevel(Level.WARN);
        
        // Optional: Test error log to verify Sentry integration
        rootLogger.error("Sentry integration test - This message should appear in Sentry");
        
        return rootLogger;
    }

    @Bean
    @ConditionalOnProperty(name = "spring.profiles.active", havingValue = "local", matchIfMissing = true)
    public Logger configureLocalLogging() {
        return configureStandardLogging(Level.INFO);
    }

    @Bean
    @ConditionalOnProperty(name = "spring.profiles.active", havingValue = "staging")
    public Logger configureStagingLogging() {
        return configureStandardLogging(Level.INFO);
    }

    private Logger configureStandardLogging(Level logLevel) {
        Logger rootLogger = loggerContext.getLogger("ROOT");
        rootLogger.setLevel(logLevel);
        rootLogger.detachAndStopAllAppenders(); // Clear any existing appenders

        // Console Appender
        ConsoleAppender<ILoggingEvent> consoleAppender = new ConsoleAppender<>();
        consoleAppender.setContext(loggerContext);
        consoleAppender.setName("CONSOLE");

        PatternLayoutEncoder consoleEncoder = new PatternLayoutEncoder();
        consoleEncoder.setContext(loggerContext);
        consoleEncoder.setPattern("%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level %logger{36} - %msg%n");
        consoleEncoder.start();

        consoleAppender.setEncoder(consoleEncoder);
        consoleAppender.start();

        // Rolling File Appender
        RollingFileAppender<ILoggingEvent> fileAppender = new RollingFileAppender<>();
        fileAppender.setContext(loggerContext);
        fileAppender.setName("FILE");
        fileAppender.setFile("logs/application.log"); // Changed to a more standard location

        // Rolling Policy
        SizeAndTimeBasedRollingPolicy<ILoggingEvent> rollingPolicy = new SizeAndTimeBasedRollingPolicy<>();
        rollingPolicy.setContext(loggerContext);
        rollingPolicy.setParent(fileAppender);
        rollingPolicy.setFileNamePattern("logs/application-%d{yyyy-MM-dd}-%i.log");
        rollingPolicy.setMaxHistory(30);
        rollingPolicy.setMaxFileSize(FileSize.valueOf("10MB"));
        rollingPolicy.start();

        PatternLayoutEncoder fileEncoder = new PatternLayoutEncoder();
        fileEncoder.setContext(loggerContext);
        fileEncoder.setPattern("%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level %logger{36} - %msg%n");
        fileEncoder.start();

        fileAppender.setRollingPolicy(rollingPolicy);
        fileAppender.setEncoder(fileEncoder);
        fileAppender.start();

        rootLogger.addAppender(consoleAppender);
        rootLogger.addAppender(fileAppender);

        return rootLogger;
    }
}