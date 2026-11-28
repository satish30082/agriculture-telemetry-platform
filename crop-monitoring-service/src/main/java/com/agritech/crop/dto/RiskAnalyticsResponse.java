package com.agritech.crop.dto;

import java.util.List;

import com.agritech.crop.entity.CropStatus;
import com.agritech.crop.entity.RiskLevel;

public class RiskAnalyticsResponse {

    private long totalCrops;
    private long totalTelemetryReadings;
    private long criticalCount;
    private long highCount;
    private long mediumCount;
    private long lowCount;
    private double averageRiskScore;
    private long autoIrrigationsTriggered;
    private long emailAlertsSent;
    private List<CropRiskSummary> cropsAtRisk;

    public static class CropRiskSummary {
        private Long cropId;
        private String cropName;
        private String fieldPlot;
        private CropStatus status;
        private RiskLevel riskLevel;
        private Double riskScore;

        public CropRiskSummary() {
        }

        public CropRiskSummary(Long cropId, String cropName, String fieldPlot, CropStatus status,
                               RiskLevel riskLevel, Double riskScore) {
            this.cropId = cropId;
            this.cropName = cropName;
            this.fieldPlot = fieldPlot;
            this.status = status;
            this.riskLevel = riskLevel;
            this.riskScore = riskScore;
        }

        public Long getCropId() {
            return cropId;
        }

        public String getCropName() {
            return cropName;
        }

        public String getFieldPlot() {
            return fieldPlot;
        }

        public CropStatus getStatus() {
            return status;
        }

        public RiskLevel getRiskLevel() {
            return riskLevel;
        }

        public Double getRiskScore() {
            return riskScore;
        }
    }

    public long getTotalCrops() {
        return totalCrops;
    }

    public void setTotalCrops(long totalCrops) {
        this.totalCrops = totalCrops;
    }

    public long getTotalTelemetryReadings() {
        return totalTelemetryReadings;
    }

    public void setTotalTelemetryReadings(long totalTelemetryReadings) {
        this.totalTelemetryReadings = totalTelemetryReadings;
    }

    public long getCriticalCount() {
        return criticalCount;
    }

    public void setCriticalCount(long criticalCount) {
        this.criticalCount = criticalCount;
    }

    public long getHighCount() {
        return highCount;
    }

    public void setHighCount(long highCount) {
        this.highCount = highCount;
    }

    public long getMediumCount() {
        return mediumCount;
    }

    public void setMediumCount(long mediumCount) {
        this.mediumCount = mediumCount;
    }

    public long getLowCount() {
        return lowCount;
    }

    public void setLowCount(long lowCount) {
        this.lowCount = lowCount;
    }

    public double getAverageRiskScore() {
        return averageRiskScore;
    }

    public void setAverageRiskScore(double averageRiskScore) {
        this.averageRiskScore = averageRiskScore;
    }

    public long getAutoIrrigationsTriggered() {
        return autoIrrigationsTriggered;
    }

    public void setAutoIrrigationsTriggered(long autoIrrigationsTriggered) {
        this.autoIrrigationsTriggered = autoIrrigationsTriggered;
    }

    public long getEmailAlertsSent() {
        return emailAlertsSent;
    }

    public void setEmailAlertsSent(long emailAlertsSent) {
        this.emailAlertsSent = emailAlertsSent;
    }

    public List<CropRiskSummary> getCropsAtRisk() {
        return cropsAtRisk;
    }

    public void setCropsAtRisk(List<CropRiskSummary> cropsAtRisk) {
        this.cropsAtRisk = cropsAtRisk;
    }
}
