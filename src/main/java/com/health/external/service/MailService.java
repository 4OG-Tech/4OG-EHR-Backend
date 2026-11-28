package com.health.external.service;

import java.io.File;
import java.io.FileNotFoundException;
import java.net.URL;
import java.util.Map;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;
import freemarker.template.Configuration;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailService {

	private final JavaMailSender mailSender;
	private final Configuration configuration;

	private String senderEmailAddr = "accounts@75health.com";
	
	  public void sendMail(String to, String subject, String content) {
	        sendMail(to, subject, content, null); // Delegate to the main method
	    }

	  /**
	   * Sends an email with or without an attachment. 
	   * If an attachment is provided, it is fetched from the classpath and added to the email.
	   */
//	  public void sendMail(String to, String subject, String content, String attachment) {
//	      try {
//	          if (attachment == null || attachment.isEmpty()) {
//	              SimpleMailMessage message = new SimpleMailMessage();
//	              message.setFrom(senderEmailAddr);
//	              message.setTo(to);
//	              message.setSubject(subject);
//	              message.setText(content);
//	              mailSender.send(message);
//	              log.info("Simple email sent successfully!");
//	          } else {
//	              MimeMessage message = mailSender.createMimeMessage();
//	              MimeMessageHelper helper = new MimeMessageHelper(message, true);
//	              helper.setFrom(senderEmailAddr);
//	              helper.setTo(to);
//	              helper.setSubject(subject);
//	              helper.setText(content, true);
//
//	              URL url = getClass().getClassLoader().getResource(attachment);
//	              if (url == null) throw new FileNotFoundException("Attachment not found: " + attachment);
//
//	              helper.addAttachment(attachment, new FileSystemResource(new File(url.getFile())));
//	              mailSender.send(message);
//	              log.info("Email with attachment sent successfully!");
//	          }
//	      } catch (MessagingException | FileNotFoundException e) {
//	          log.error("Email sending failed!", e);
//	      } catch (Exception e) {
//	          log.error("Unexpected error occurred while sending email!", e);
//	      }
//	  }
	  
	  public void sendMail(String to, String subject, String content, String attachment) {
		    try {
		        MimeMessage message = mailSender.createMimeMessage();
		        MimeMessageHelper helper = new MimeMessageHelper(message, true);
		        helper.setFrom(senderEmailAddr);
		        helper.setTo(to);
		        helper.setSubject(subject);
		        helper.setText(content, true); // Ensure HTML content is rendered properly

		        if (attachment != null && !attachment.isEmpty()) {
		            URL url = getClass().getClassLoader().getResource(attachment);
		            if (url == null) throw new FileNotFoundException("Attachment not found: " + attachment);
		            
		            helper.addAttachment(attachment, new FileSystemResource(new File(url.getFile())));
		            log.info("Email with attachment sent successfully!");
		        } else {
		            log.info("Simple HTML email sent successfully!");
		        }

		        mailSender.send(message);
		    } catch (MessagingException | FileNotFoundException e) {
		        log.error("Email sending failed!", e);
		    } catch (Exception e) {
		        log.error("Unexpected error occurred while sending email!", e);
		    }
		}

		/**
		 * Processes email templates and sends the email.
		 */
		public boolean processAndSendEmail(String recipient, String subject, Map<String, Object> model,String contentTemplate, boolean hasSubject) {
		    try {
		        // Process main content template
		        String content = FreeMarkerTemplateUtils.processTemplateIntoString(configuration.getTemplate(contentTemplate), model);
		        model.put("content", content);
		        // Process email wrapper template
		        String finalEmail = FreeMarkerTemplateUtils.processTemplateIntoString(configuration.getTemplate("email.ftl"), model);
		        // Send the email
		        sendMail(recipient,  hasSubject ? subject : model.get("caption") + " " + subject, finalEmail);
		        return true;
		    } catch (Exception e) {
		        log.error("Error processing email template", e);
		        return false;
		    }
		}
		
		public boolean processAndSendEmailWithAttachment(String recipient, String subject, 
		        Map<String, Object> model, String contentTemplate, boolean hasSubject,
		        byte[] attachment, String attachmentFilename) {
		    try {
		        // Process main content template
		        String content = FreeMarkerTemplateUtils.processTemplateIntoString(
		            configuration.getTemplate(contentTemplate), model);
		        model.put("content", content);
		        
		        // Process email wrapper template
		        String finalEmail = FreeMarkerTemplateUtils.processTemplateIntoString(
		            configuration.getTemplate("email.ftl"), model);
		        
		        // Send the email with attachment
		        sendMailWithAttachment(recipient, hasSubject ? subject : model.get("caption") + " " + subject, 
		                finalEmail, attachment, attachmentFilename);
		        return true;
		    } catch (Exception e) {
		        log.error("Error processing email template", e);
		        return false;
		    }
		}
		
		private void sendMailWithAttachment(String to, String subject, String body, 
		        byte[] attachment, String attachmentFilename) {
		    try {
		        MimeMessage message = mailSender.createMimeMessage();
		        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
		        
		        helper.setTo(to);
		        helper.setSubject(subject);
		        helper.setText(body, true);
		        helper.setFrom(senderEmailAddr); // Make sure this matches your SMTP auth
		        
		        // Add attachment
		        ByteArrayResource resource = new ByteArrayResource(attachment);
		        helper.addAttachment(attachmentFilename, resource);
		        
		        mailSender.send(message);
		        log.info("Email with attachment sent successfully to: {}", to);
		        
		    } catch (jakarta.mail.SendFailedException e) {
		        log.error("SMTP send failed for recipient: {}. Invalid addresses or authentication issue.", to, e);
		        throw new RuntimeException("Email sending failed due to SMTP configuration issues", e);
		    } catch (jakarta.mail.MessagingException e) {
		        log.error("Messaging exception while sending email to: {}", to, e);
		        throw new RuntimeException("Email messaging error", e);
		    } catch (Exception e) {
		        log.error("Unexpected error while sending email to: {}", to, e);
		        throw new RuntimeException("Failed to send email with attachment", e);
		    }
		}
	  
}
