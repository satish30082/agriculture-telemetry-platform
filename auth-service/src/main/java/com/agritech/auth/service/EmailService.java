package com.agritech.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String mailUsername;
    private final String mailPassword;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${spring.mail.username:}") String mailUsername,
            @Value("${spring.mail.password:}") String mailPassword) {
        this.mailSender = mailSender;
        this.mailUsername = mailUsername;
        this.mailPassword = mailPassword;
    }

    public boolean sendOtpEmail(String recipientEmail, String fullName, String otpCode) {
        if (!StringUtils.hasText(mailUsername) || !StringUtils.hasText(mailPassword)) {
            log.info("=================================================================");
            log.info("[DEMO EMAIL FALLBACK - SMTP credentials not configured]");
            log.info("To: {} ({})", recipientEmail, fullName);
            log.info("Subject: AgriTech Email Verification OTP");
            log.info("6-Digit OTP: {} (valid for 10 minutes)", otpCode);
            log.info("=================================================================");
            return false;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(mailUsername);
            helper.setTo(recipientEmail);
            helper.setSubject("AgriTech Platform - Verify Your Farmer Account (OTP: " + otpCode + ")");
            helper.setText(buildOtpHtml(fullName, otpCode), true);

            mailSender.send(message);
            log.info("Verification OTP email successfully sent to {}", recipientEmail);
            return true;
        } catch (MailException | MessagingException ex) {
            log.warn("Failed to send OTP email to {} via SMTP (falling back to log): {}",
                    recipientEmail, ex.getMessage());
            log.info("[FALLBACK OTP LOG] Email: {} | OTP: {}", recipientEmail, otpCode);
            return false;
        }
    }

    private String buildOtpHtml(String fullName, String otpCode) {
        return """
                <div style="font-family: Arial, sans-serif; max-width: 560px; margin: 0 auto; border: 1px solid #d7e8d5; border-radius: 10px; overflow: hidden;">
                  <div style="background: #1b5e20; color: #ffffff; padding: 20px; text-align: center;">
                    <h2 style="margin: 0;">AgriTech Smart Farming Platform</h2>
                    <p style="margin: 6px 0 0; font-size: 14px;">Account Email Verification</p>
                  </div>
                  <div style="padding: 24px; background: #ffffff; color: #263238;">
                    <p>Hello <strong>%s</strong>,</p>
                    <p>Thank you for registering with AgriTech. Use the 6-digit verification code below to activate your account:</p>
                    <div style="margin: 22px 0; padding: 16px; background: #f1f8e9; border: 1px dashed #2e7d32; border-radius: 8px; text-align: center;">
                      <span style="font-size: 32px; font-weight: bold; letter-spacing: 8px; color: #1b5e20;">%s</span>
                    </div>
                    <p style="font-size: 13px; color: #546e7a;">This OTP expires in <strong>10 minutes</strong>.</p>
                  </div>
                </div>
                """.formatted(fullName, otpCode);
    }
}
