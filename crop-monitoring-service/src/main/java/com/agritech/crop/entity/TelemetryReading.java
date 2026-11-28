package com.agritech.crop.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "telemetry_readings")
public class TelemetryReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long cropId;

    @Column(nullable = false)
    private Double soilMoisture;

    @Column(nullable = false)
    private Double temperature;

    @Column(nullable = false)
    private Double humidity;

    @Column(nullable = false)
    private Double soilPh;

    @Column(nullable = false)
    private Double leafWetness;

    @Column(nullable = false)
    private Double riskScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskLevel riskLevel;

    @Column(length = 500)
    private String primaryThreat;

    @Column(columnDefinition = "TEXT")
    private String recommendations;

    @Column(nullable = false)
    private boolean autoIrrigationTriggered;

    private Long irrigationScheduleId;

    @Column(nullable = false)
    private boolean emailAlertSent;

    @Column(nullable = false, updatable = false)
    private LocalDateTime recordedAt;

    @PrePersist
    protected void onCreate() {
        this.recordedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCropId() {
        return cropId;
    }

    public void setCropId(Long cropId) {
        this.cropId = cropId;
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

    public String getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(String recommendations) {
        this.recommendations = recommendations;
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

    public boolean isEmailAlertSent() {
        return emailAlertSent;
    }

    public void setEmailAlertSent(boolean emailAlertSent) {
        this.emailAlertSent = emailAlertSent;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}
