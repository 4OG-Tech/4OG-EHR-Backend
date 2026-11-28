package com.health.config;

import java.util.Properties;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import org.springframework.beans.factory.annotation.Value;

@Configuration
@ConditionalOnProperty(name = "mail.config.enabled", havingValue = "true", matchIfMissing = true)
public class MailConfig {
	@Value("${email.username}")
	private String emailUsername;
	
	@Value("${email.password}")
	private String emailPassword;
    @Bean
    JavaMailSender javaMailSender() {
    	
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost("smtp.pepipost.com");
        mailSender.setPort(587); // Use the appropriate port
        mailSender.setUsername(emailUsername);
        mailSender.setPassword(emailPassword);

        // Configure additional properties (e.g., SSL settings)
        Properties properties = mailSender.getJavaMailProperties();
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.auth", "true");

        return mailSender;
    }
}