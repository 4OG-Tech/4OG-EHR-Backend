package com.health.chatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;
import java.util.List;

import com.health.chatbot.entity.ChatUser;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EmailService {
    
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${email.support.address:rahul.v@kaaspro.com}")
    private String supportEmail;
    
    @Value("${email.support.cc:yogesh.j@kaaspro.com}")
    private String supportCcEmail;
    
    @Value("${email.from.address:info@75health.com}")
    private String fromEmail;
    
    @Value("${email.enabled:true}")
    private boolean emailEnabled;
    
    @Value("${company.display.name:75Health}")
    private String companyDisplayName;
    
    /**
     * Send user idle notification email with chat history
     * @param user The user who became idle
     * @param conversationHistory The chat conversation history
     * @return true if email sent successfully, false otherwise
     */
    public boolean sendUserIdleNotification(ChatUser user, String conversationHistory) {
        if (!emailEnabled) {
            log.info("📧 Email notifications are disabled - skipping idle notification for user: {}", 
                user != null ? user.getUserId() : "Unknown");
            return false;
        }
        
        try {
            log.info("📧 STARTING idle notification email for user: {}", 
                user != null ? user.getUserId() : "Unknown");
            
            if (user == null) {
                log.error("❌ Cannot send email - user is null");
                return false;
            }
            
            // Create email message
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(supportEmail);
            message.setCc(supportCcEmail);
            message.setSubject(companyDisplayName + " Chatbot - User Details");
            
            // Format email content
            String emailBody = formatIdleNotificationEmail(user, conversationHistory);
            message.setText(emailBody);
            
            // Send email
            log.info("📤 Sending idle notification email to: {}", supportEmail);
            log.info("📏 Email content length: {} characters", emailBody.length());
            
            mailSender.send(message);
            
            log.info("✅ SUCCESS: Idle notification email sent for user: {} ({})", 
                user.getUserId(), "Contact info not available");
            
            return true;
            
        } catch (Exception e) {
            log.error("❌ FAILED: Could not send idle notification email for user: {} - Error: {}", 
                user != null ? user.getUserId() : "Unknown", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Send support ticket notification email
     * @param subject The ticket subject
     * @param description The ticket description
     * @param userId The user who submitted the ticket
     * @param sessionId The session ID
     * @param priority The ticket priority
     * @return true if email sent successfully, false otherwise
     */
    public boolean sendSupportTicketEmail(String subject, String description, String userId, String sessionId, String priority, String partyId, String userName, String userEmail) {
        if (!emailEnabled) {
            log.info("📧 Email notifications are disabled - skipping support ticket notification");
            return false;
        }
        
        try {
            log.info("📧 STARTING support ticket email for user: {}", userId);
            
            // Create email message
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(supportEmail);
            
            // Only add CC if it's not empty
            if (supportCcEmail != null && !supportCcEmail.trim().isEmpty()) {
                message.setCc(supportCcEmail);
            }
            
            message.setSubject("Support Ticket - " + subject);
            
            // Format email content
            String emailBody = formatSupportTicketEmail(subject, description, userId, sessionId, priority, partyId, userName, userEmail);
            message.setText(emailBody);
            
            // Send email
            log.info("📤 Sending support ticket email to: {}", supportEmail);
            mailSender.send(message);
            
            log.info("✅ SUCCESS: Support ticket email sent for user: {}", userId);
            return true;
            
        } catch (Exception e) {
            log.error("❌ FAILED: Could not send support ticket email for user: {} - Error: {}", userId, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Send support ticket notification email with file attachments
     * @param subject The ticket subject
     * @param description The ticket description
     * @param userId The user who submitted the ticket
     * @param sessionId The session ID
     * @param priority The ticket priority
     * @param attachments List of file attachments
     * @return true if email sent successfully, false otherwise
     */
    public boolean sendSupportTicketEmailWithAttachments(String subject, String description, String userId, 
                                                        String sessionId, String priority, String partyId, String userName, String userEmail, List<MultipartFile> attachments) {
        if (!emailEnabled) {
            log.info("📧 Email notifications are disabled - skipping support ticket notification");
            return false;
        }
        
        try {
            log.info("📧 STARTING support ticket email with attachments for user: {}, files: {}", 
                userId, attachments != null ? attachments.size() : 0);
            
            // Create email message with attachments
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8"); // true = multipart
            
            helper.setFrom(fromEmail);
            helper.setTo(supportEmail);
            
            // Only add CC if it's not empty
            if (supportCcEmail != null && !supportCcEmail.trim().isEmpty()) {
                helper.setCc(supportCcEmail);
            }
            
            helper.setSubject("Support Ticket - " + subject);
            
            // Format email content
            String emailBody = formatSupportTicketEmail(subject, description, userId, sessionId, priority, partyId, userName, userEmail);
            helper.setText(emailBody);
            
            // Add file attachments
            if (attachments != null && !attachments.isEmpty()) {
                for (MultipartFile file : attachments) {
                    if (!file.isEmpty()) {
                        try {
                            helper.addAttachment(file.getOriginalFilename(), file);
                            log.info("📎 Added attachment: {} ({} bytes)", file.getOriginalFilename(), file.getSize());
                        } catch (Exception e) {
                            log.error("❌ Failed to attach file: {} - Error: {}", file.getOriginalFilename(), e.getMessage());
                        }
                    }
                }
            }
            
            // Send email
            log.info("📤 Sending support ticket email with {} attachments to: {}", 
                attachments != null ? attachments.size() : 0, supportEmail);
            mailSender.send(message);
            
            log.info("✅ SUCCESS: Support ticket email with attachments sent for user: {}", userId);
            return true;
            
        } catch (Exception e) {
            log.error("❌ FAILED: Could not send support ticket email with attachments for user: {} - Error: {}", 
                userId, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Format support ticket email content
     */
    private String formatSupportTicketEmail(String subject, String description, String userId, String sessionId, String priority, String partyId, String userName, String userEmail) {
        StringBuilder emailBody = new StringBuilder();
        
        emailBody.append("=== SUPPORT TICKET ===\n\n");
        emailBody.append("Subject: ").append(subject).append("\n");
        emailBody.append("Party ID: ").append(partyId != null && !partyId.trim().isEmpty() ? partyId : "Not provided").append("\n");
        emailBody.append("User Name: ").append(userName != null && !userName.trim().isEmpty() ? userName : "Not provided").append("\n");
        emailBody.append("User Email: ").append(userEmail != null && !userEmail.trim().isEmpty() ? userEmail : "Not provided").append("\n");
        emailBody.append("Source: Help Widget\n");
        emailBody.append("Priority: ").append(priority != null ? priority.toUpperCase() : "MEDIUM").append("\n");
        emailBody.append("User ID: ").append(userId).append("\n");
        emailBody.append("Session ID: ").append(sessionId).append("\n");
        emailBody.append("Submitted: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");
        
        emailBody.append("=== DESCRIPTION ===\n");
        emailBody.append(description).append("\n\n");
        
        emailBody.append("=== ADDITIONAL INFO ===\n");
        emailBody.append("This ticket was submitted through the ").append(companyDisplayName).append(" Help Widget.\n");
        emailBody.append("Please follow up with the user if needed.\n");
        
        return emailBody.toString();
    }

    /**
     * Send user rating notification email
     * @param user The user who submitted a rating
     * @param rating The rating value
     * @param feedback Optional feedback text
     * @param conversationHistory The chat conversation history
     * @return true if email sent successfully, false otherwise
     */
    public boolean sendUserRatingNotification(ChatUser user, int rating, String feedback, String conversationHistory) {
        if (!emailEnabled) {
            log.info("📧 Email notifications are disabled - skipping rating notification for user: {}", 
                user != null ? user.getUserId() : "Unknown");
            return false;
        }
        
        try {
            log.info("📧 STARTING rating notification email for user: {} with rating: {}", 
                user != null ? user.getUserId() : "Unknown", rating);
            
            if (user == null) {
                log.error("❌ Cannot send email - user is null");
                return false;
            }
            
            // Create email message
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(supportEmail);
            message.setCc(supportCcEmail);
            message.setSubject(companyDisplayName + " Chatbot - User Rating Submitted");
            
            // Format email content
            String emailBody = formatRatingNotificationEmail(user, rating, feedback, conversationHistory);
            message.setText(emailBody);
            
            // Send email
            log.info("📤 Sending rating notification email to: {}", supportEmail);
            log.info("📏 Email content length: {} characters", emailBody.length());
            
            mailSender.send(message);
            
            log.info("✅ SUCCESS: Rating notification email sent for user: {} ({}) with rating: {}", 
                user.getUserId(), "Contact info not available", rating);
            
            return true;
            
        } catch (Exception e) {
            log.error("❌ FAILED: Could not send rating notification email for user: {} - Error: {}", 
                user != null ? user.getUserId() : "Unknown", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Format email content for idle user notification
     */
    private String formatIdleNotificationEmail(ChatUser user, String conversationHistory) {
        StringBuilder emailContent = new StringBuilder();
        
        emailContent.append("=== 75HEALTH CHATBOT - USER IDLE NOTIFICATION ===\n\n");
        
        // Date and time
        emailContent.append("Date: ").append(LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        )).append("\n");
        
        // User details
        emailContent.append("User ID: ").append(user.getUserId() != null ? user.getUserId() : "Not provided").append("\n");
        emailContent.append("User Email: ").append("Contact info not available").append("\n\n");
        
        // Notification details
        emailContent.append("NOTIFICATION TYPE: User became idle after 10 minutes of inactivity\n");
        emailContent.append("TRIGGER: Automated notification system\n\n");
        
        // Chat history
        if (conversationHistory != null && !conversationHistory.trim().isEmpty()) {
            emailContent.append("CONVERSATION HISTORY:\n");
            emailContent.append("------------------------\n");
            emailContent.append(conversationHistory);
            emailContent.append("\n\n");
        } else {
            emailContent.append("CONVERSATION HISTORY: No conversation found\n\n");
        }
        
        // Footer
        emailContent.append("=== END OF NOTIFICATION ===\n");
        emailContent.append("Generated by 75Health Chatbot System\n");
        emailContent.append("This is an automated notification - please do not reply to this email");
        
        return emailContent.toString();
    }
    
    /**
     * Format email content for user rating notification
     */
    private String formatRatingNotificationEmail(ChatUser user, int rating, String feedback, String conversationHistory) {
        StringBuilder emailContent = new StringBuilder();
        
        emailContent.append("=== 75HEALTH CHATBOT - USER RATING SUBMITTED ===\n\n");
        
        // Date and time
        emailContent.append("Date: ").append(LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        )).append("\n");
        
        // User details
        emailContent.append("User ID: ").append(user.getUserId() != null ? user.getUserId() : "Not provided").append("\n");
        emailContent.append("User Email: ").append("Contact info not available").append("\n\n");
        
        // Rating details
        emailContent.append("RATING SUBMITTED: ").append(rating).append(" stars\n");
        
        if (feedback != null && !feedback.trim().isEmpty()) {
            emailContent.append("USER FEEDBACK: ").append(feedback).append("\n");
        } else {
            emailContent.append("USER FEEDBACK: No feedback provided\n");
        }
        emailContent.append("\n");
        
        // Chat history
        if (conversationHistory != null && !conversationHistory.trim().isEmpty()) {
            emailContent.append("CONVERSATION HISTORY:\n");
            emailContent.append("------------------------\n");
            emailContent.append(conversationHistory);
            emailContent.append("\n\n");
        } else {
            emailContent.append("CONVERSATION HISTORY: No conversation found\n\n");
        }
        
        // Footer
        emailContent.append("=== END OF RATING NOTIFICATION ===\n");
        emailContent.append("Generated by 75Health Chatbot System\n");
        emailContent.append("This is an automated notification - please do not reply to this email");
        
        return emailContent.toString();
    }
    
    /**
     * Send contact form notification email
     * @param name The user's name from the contact form
     * @param email The user's email from the contact form  
     * @param phone The user's phone number from the contact form (optional)
     * @return true if email sent successfully, false otherwise
     */
    public boolean sendContactFormNotification(String name, String email, String phone) {
        // Contact form email notifications are disabled as per requirement
        log.info("📧 Contact form email notifications are disabled - not sending email for: {} ({})", 
            name, email);
        return false;
        
        /* Original implementation commented out
        if (!emailEnabled) {
            log.info("📧 Email notifications are disabled - skipping contact form notification for: {} ({})", 
                name, email);
            return false;
        }
        
        try {
            log.info("📧 STARTING contact form notification email for: {} ({})", name, email);
            
            if (name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty()) {
                log.error("❌ Cannot send contact form email - name or email is missing");
                return false;
            }
            
            // Create email message
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("info@kaaspro.com"); // As specified in requirements
            message.setTo("support@75health.com"); // As specified in requirements
            message.setSubject("New Chat Contact: " + name);
            
            // Format email content
            String emailBody = formatContactFormNotificationEmail(name, email, phone);
            message.setText(emailBody);
            
            // Send email
            log.info("📤 Sending contact form notification email to: support@75health.com");
            log.info("📏 Email content length: {} characters", emailBody.length());
            
            mailSender.send(message);
            
            log.info("✅ SUCCESS: Contact form notification email sent for: {} ({})", name, email);
            
            return true;
            
        } catch (Exception e) {
            log.error("❌ FAILED: Could not send contact form notification email for: {} ({}) - Error: {}", 
                name, email, e.getMessage(), e);
            return false;
        }
        */
    }
    
    /**
     * Format email content for contact form notification
     */
    private String formatContactFormNotificationEmail(String name, String email, String phone) {
        StringBuilder emailContent = new StringBuilder();
        
        emailContent.append("=== NEW CONTACT FROM CHATBOT ===\n\n");
        
        // Date and time
        emailContent.append("Date: ").append(LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        )).append("\n\n");
        
        // Contact details
        emailContent.append("New contact from chatbot:\n\n");
        emailContent.append("Name: ").append(name).append("\n");
        emailContent.append("Email: ").append(email).append("\n");
        emailContent.append("Phone: ").append(phone != null && !phone.trim().isEmpty() ? phone : "Not provided").append("\n\n");
        
        // Footer
        emailContent.append("=== END OF CONTACT NOTIFICATION ===\n");
        emailContent.append("Generated by 75Health Chatbot System\n");
        emailContent.append("Please follow up with this contact as needed.");
        
        return emailContent.toString();
    }
    
    /**
     * Test email connectivity
     * @return true if email service is working, false otherwise
     */
    public boolean testEmailConnection() {
        try {
            log.info("🔧 Testing email connection...");
            
            SimpleMailMessage testMessage = new SimpleMailMessage();
            testMessage.setFrom(fromEmail);
            testMessage.setTo(supportEmail);
            testMessage.setSubject(companyDisplayName + " Chatbot - Email Service Test");
            testMessage.setText("This is a test email to verify email service connectivity.\n\nGenerated at: " + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            mailSender.send(testMessage);
            
            log.info("✅ Email service test successful");
            return true;
            
        } catch (Exception e) {
            log.error("❌ Email service test failed: {}", e.getMessage(), e);
            return false;
        }
    }
}