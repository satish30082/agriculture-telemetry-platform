package com.agritech.crop.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.agritech.crop.entity.RiskLevel;

public class TelemetryResponse {

    private Long readingId;
    private Long cropId;
    private String cropName;
    private String fieldPlot;
    private Long farmerId;
    private String farmerName;
    private String farmerEmail;
    private Double soilMoisture;
    private Double temperature;
    private Double humidity;
    private Double soilPh;
    private Double leafWetness;
    private Double riskScore;
    private RiskLevel riskLevel;
    private String primaryThreat;
    private List<String> correctiveActions;
    private boolean autoIrrigationTriggered;
    private Long irrigationScheduleId;
    private String irrigationStatusMessage;
    private boolean emailAlertSent;
    private String emailStatusMessage;
    private LocalDateTime recordedAt;

    public Long getReadingId() {
        return readingId;
    }

    public void setReadingId(Long readingId) {
        this.readingId = readingId;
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

    public String getFieldPlot() {
        return fieldPlot;
    }

    public void setFieldPlot(String fieldPlot) {
        this.fieldPlot = fieldPlot;
    }

    public Long getFarmerId() {
        return farmerId;
    }

    public void setFarmerId(Long farmerId) {
        this.farmerId = farmerId;
    }

    public String getFarmerName() {
        return farmerName;
    }

    public void setFarmerName(String farmerName) {
        this.farmerName = farmerName;
    }

    public String getFarmerEmail() {
        return farmerEmail;
    }

    public void setFarmerEmail(String farmerEmail) {
        this.farmerEmail = farmerEmail;
    }

    public Double getSoilMoisture() {
        return soilMoisture;
    }

    public void setSoilMoisture(Double soilMoisture) {
        this.soilMoisture = soilMoisture;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getHumidity() {
        return humidity;
    }

    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }

    public Double getSoilPh() {
        return soilPh;
    }

    public void setSoilPh(Double soilPh) {
        this.soilPh = soilPh;
    }

    public Double getLeafWetness() {
        return leafWetness;
    }

    public void setLeafWetness(Double leafWetness) {
        this.leafWetness = leafWetness;
    }

    public Double getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Double riskScore) {
        this.riskScore = riskScore;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getPrimaryThreat() {
        return primaryThreat;
    }

    public void setPrimaryThreat(String primaryThreat) {
        this.primaryThreat = primaryThreat;
    }

    public List<String> getCorrectiveActions() {
        return correctiveActions;
    }

    public void setCorrectiveActions(List<String> correctiveActions) {
        this.correctiveActions = correctiveActions;
    }

    public boolean isAutoIrrigationTriggered() {
        return autoIrrigationTriggered;
    }

    public void setAutoIrrigationTriggered(boolean autoIrrigationTriggered) {
        this.autoIrrigationTriggered = autoIrrigationTriggered;
    }

    public Long getIrrigationScheduleId() {
        return irrigationScheduleId;
    }

    public void setIrrigationScheduleId(Long irrigationScheduleId) {
        this.irrigationScheduleId = irrigationScheduleId;
    }

    public String getIrrigationStatusMessage() {
        return irrigationStatusMessage;
    }

    public void setIrrigationStatusMessage(String irrigationStatusMessage) {
        this.irrigationStatusMessage = irrigationStatusMessage;
    }

    public boolean isEmailAlertSent() {
        return emailAlertSent;
    }

    public void setEmailAlertSent(boolean emailAlertSent) {
        this.emailAlertSent = emailAlertSent;
    }

    public String getEmailStatusMessage() {
        return emailStatusMessage;
    }

    public void setEmailStatusMessage(String emailStatusMessage) {
        this.emailStatusMessage = emailStatusMessage;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}
