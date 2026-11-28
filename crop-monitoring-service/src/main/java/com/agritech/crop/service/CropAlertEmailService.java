package com.agritech.crop.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.agritech.crop.entity.Crop;
import com.agritech.crop.entity.RiskLevel;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class CropAlertEmailService {

    private static final Logger log = LoggerFactory.getLogger(CropAlertEmailService.class);

    private final JavaMailSender mailSender;
    private final String mailUsername;
    private final String mailPassword;

    public CropAlertEmailService(
            JavaMailSender mailSender,
            @Value("${spring.mail.username:}") String mailUsername,
            @Value("${spring.mail.password:}") String mailPassword) {
        this.mailSender = mailSender;
        this.mailUsername = mailUsername;
        this.mailPassword = mailPassword;
    }

    public boolean sendCropAlertEmail(
            String recipientEmail,
            String farmerName,
            Crop crop,
            double soilMoisture,
            double temperature,
            double humidity,
            double soilPh,
            double leafWetness,
            RiskLevel riskLevel,
            double riskScore,
            String primaryThreat,
            List<String> correctiveActions,
            boolean autoIrrigationTriggered,
            Long irrigationScheduleId,
            String additionalNotes) {

        String subject = String.format("[AgriTech %s ALERT] %s (%s) - Risk Score %.1f/100",
                riskLevel.name(), crop.getCropName(), crop.getFieldPlot(), riskScore);

        if (!StringUtils.hasText(mailUsername) || !StringUtils.hasText(mailPassword)) {
            log.info("=================================================================");
            log.info("[DEMO FARMER ALERT EMAIL FALLBACK - SMTP credentials not set]");
            log.info("To: {} ({})", recipientEmail, farmerName);
            log.info("Subject: {}", subject);
            log.info("Crop: {} [{}] | Risk: {} ({}/100)", crop.getCropName(), crop.getFieldPlot(), riskLevel, riskScore);
            log.info("Telemetry -> Moisture: {}%, Temp: {}C, Humidity: {}%, pH: {}, LeafWetness: {}%",
                    soilMoisture, temperature, humidity, soilPh, leafWetness);
            log.info("Threat: {}", primaryThreat);
            log.info("Auto-Irrigation Triggered: {} (Schedule ID: {})", autoIrrigationTriggered, irrigationScheduleId);
            log.info("Actions: {}", String.join(" | ", correctiveActions));
            log.info("=================================================================");
            return false;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(mailUsername);
            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setText(buildAlertHtml(
                    farmerName, crop, soilMoisture, temperature, humidity, soilPh, leafWetness,
                    riskLevel, riskScore, primaryThreat, correctiveActions,
                    autoIrrigationTriggered, irrigationScheduleId, additionalNotes), true);

            mailSender.send(message);
            log.info("Crop alert email delivered via Gmail SMTP to {} for crop {}", recipientEmail, crop.getCropName());
            return true;
        } catch (MailException | MessagingException ex) {
            log.warn("SMTP delivery failed for {} (logged fallback alert): {}", recipientEmail, ex.getMessage());
            log.info("[FALLBACK ALERT LOG] To: {} | Subject: {} | Threat: {}", recipientEmail, subject, primaryThreat);
            return false;
        }
    }

    private String buildAlertHtml(
            String farmerName, Crop crop,
            double soilMoisture, double temperature, double humidity, double soilPh, double leafWetness,
            RiskLevel riskLevel, double riskScore, String primaryThreat, List<String> actions,
            boolean autoIrrigationTriggered, Long irrigationScheduleId, String additionalNotes) {

        String badgeColor = switch (riskLevel) {
            case CRITICAL -> "#b71c1c";
            case HIGH -> "#e65100";
            case MEDIUM -> "#f9a825";
            case LOW -> "#2e7d32";
        };

        StringBuilder actionItems = new StringBuilder();
        for (String action : actions) {
            actionItems.append("<li style=\"margin-bottom: 6px;\">").append(action).append("</li>");
        }

        String irrigationBanner = autoIrrigationTriggered
                ? "<div style=\"background:#e3f2fd;border-left:4px solid #1565c0;padding:12px;margin:14px 0;\">"
                + "<strong>Auto-Irrigation Activated:</strong> Schedule #" + irrigationScheduleId
                + " has been automatically created in Irrigation Service.</div>"
                : "";

        String notesSection = StringUtils.hasText(additionalNotes)
                ? "<p><strong>Agronomist Note:</strong> " + additionalNotes + "</p>"
                : "";

        return """
                <div style="font-family: Arial, sans-serif; max-width: 640px; margin: 0 auto; border: 1px solid #cfd8dc; border-radius: 10px; overflow: hidden;">
                  <div style="background: %s; color: #ffffff; padding: 20px;">
                    <h2 style="margin: 0;">AgriTech Smart Crop Advisory [%s RISK]</h2>
                    <p style="margin: 6px 0 0;">Crop: %s (%s) &bull; Plot: %s &bull; Score: %.1f / 100</p>
                  </div>
                  <div style="padding: 22px; background: #ffffff; color: #263238;">
                    <p>Dear <strong>%s</strong>,</p>
                    <p>Our Smart Pest &amp; Disease Risk Engine detected the following threat on your field:</p>
                    <p style="padding: 12px; background: #fff3e0; border-left: 4px solid %s;"><strong>%s</strong></p>
                    <table style="width: 100%%; border-collapse: collapse; margin: 16px 0; font-size: 14px;">
                      <tr style="background: #f5f5f5;"><th style="padding: 8px; text-align: left;">Sensor Metric</th><th style="padding: 8px; text-align: left;">Reading</th></tr>
                      <tr><td style="padding: 8px; border-bottom: 1px solid #eee;">Soil Moisture</td><td style="padding: 8px; border-bottom: 1px solid #eee;">%.1f%%</td></tr>
                      <tr><td style="padding: 8px; border-bottom: 1px solid #eee;">Temperature</td><td style="padding: 8px; border-bottom: 1px solid #eee;">%.1f &deg;C</td></tr>
                      <tr><td style="padding: 8px; border-bottom: 1px solid #eee;">Relative Humidity</td><td style="padding: 8px; border-bottom: 1px solid #eee;">%.1f%%</td></tr>
                      <tr><td style="padding: 8px; border-bottom: 1px solid #eee;">Soil pH</td><td style="padding: 8px; border-bottom: 1px solid #eee;">%.2f</td></tr>
                      <tr><td style="padding: 8px;">Leaf Wetness</td><td style="padding: 8px;">%.1f%%</td></tr>
                    </table>
                    %s
                    <h4 style="margin-bottom: 8px; color: #1b5e20;">Recommended Corrective Steps</h4>
                    <ul style="padding-left: 20px;">%s</ul>
                    %s
                  </div>
                </div>
                """.formatted(
                badgeColor, riskLevel.name(), crop.getCropName(), crop.getCropType(), crop.getFieldPlot(), riskScore,
                farmerName, badgeColor, primaryThreat,
                soilMoisture, temperature, humidity, soilPh, leafWetness,
                irrigationBanner, actionItems.toString(), notesSection);
    }
}
