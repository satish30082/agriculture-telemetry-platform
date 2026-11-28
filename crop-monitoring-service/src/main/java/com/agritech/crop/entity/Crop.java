package com.agritech.crop.entity;

import java.time.LocalDate;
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
@Table(name = "crops")
public class Crop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long farmerId;

    @Column(nullable = false, length = 120)
    private String cropName;

    @Column(nullable = false, length = 80)
    private String cropType;

    @Column(nullable = false, length = 120)
    private String fieldPlot;

    @Column(nullable = false)
    private Double areaHectares;

    @Column(nullable = false, length = 60)
    private String growthStage;

    private LocalDate plantedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CropStatus status = CropStatus.HEALTHY;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskLevel lastRiskLevel = RiskLevel.LOW;

    @Column(nullable = false)
    private Double lastRiskScore = 0.0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.plantedDate == null) {
            this.plantedDate = LocalDate.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFarmerId() {
        return farmerId;
    }

    public void setFarmerId(Long farmerId) {
        this.farmerId = farmerId;
    }

    public String getCropName() {
        return cropName;
    }

    public void setCropName(String cropName) {
        this.cropName = cropName;
    }

    public String getCropType() {
        return cropType;
    }

    public void setCropType(String cropType) {
        this.cropType = cropType;
    }

    public String getFieldPlot() {
        return fieldPlot;
    }

    public void setFieldPlot(String fieldPlot) {
        this.fieldPlot = fieldPlot;
    }

    public Double getAreaHectares() {
        return areaHectares;
    }

    public void setAreaHectares(Double areaHectares) {
        this.areaHectares = areaHectares;
    }

    public String getGrowthStage() {
        return growthStage;
    }

    public void setGrowthStage(String growthStage) {
        this.growthStage = growthStage;
    }

    public LocalDate getPlantedDate() {
        return plantedDate;
    }

    public void setPlantedDate(LocalDate plantedDate) {
        this.plantedDate = plantedDate;
    }

    public CropStatus getStatus() {
        return status;
    }

    public void setStatus(CropStatus status) {
        this.status = status;
    }

    public RiskLevel getLastRiskLevel() {
        return lastRiskLevel;
    }

    public void setLastRiskLevel(RiskLevel lastRiskLevel) {
        this.lastRiskLevel = lastRiskLevel;
    }

    public Double getLastRiskScore() {
        return lastRiskScore;
    }

    public void setLastRiskScore(Double lastRiskScore) {
        this.lastRiskScore = lastRiskScore;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
