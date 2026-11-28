package com.agritech.crop.dto;

import java.time.Instant;

import com.agritech.crop.entity.RiskLevel;

public class AdvisoryResponse {

    private Long cropId;
    private String cropName;
    private String farmerName;
    private String recipientEmail;
    private RiskLevel riskLevel;
    private Double riskScore;
    private boolean smtpDelivered;
    private String message;
    private Instant sentAt;

    public AdvisoryResponse() {
    }

    public AdvisoryResponse(Long cropId, String cropName, String farmerName, String recipientEmail,
                            RiskLevel riskLevel, Double riskScore, boolean smtpDelivered,
                            String message, Instant sentAt) {
        this.cropId = cropId;
        this.cropName = cropName;
        this.farmerName = farmerName;
        this.recipientEmail = recipientEmail;
        this.riskLevel = riskLevel;
        this.riskScore = riskScore;
        this.smtpDelivered = smtpDelivered;
        this.message = message;
        this.sentAt = sentAt;
    }

    public Long getCropId() {
        return cropId;
    }

    public void setCropId(Long cropId) {
        this.cropId = cropId;
    }

    public String getCropName() {
        return cropName;
    }

    public void setCropName(String cropName) {
        this.cropName = cropName;
    }

    public String getFarmerName() {
        return farmerName;
    }

    public void setFarmerName(String farmerName) {
        this.farmerName = farmerName;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public Double getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Double riskScore) {
        this.riskScore = riskScore;
    }

    public boolean isSmtpDelivered() {
        return smtpDelivered;
    }

    public void setSmtpDelivered(boolean smtpDelivered) {
        this.smtpDelivered = smtpDelivered;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public void setSentAt(Instant sentAt) {
        this.sentAt = sentAt;
    }
}
