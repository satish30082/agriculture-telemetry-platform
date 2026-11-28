package com.agritech.crop.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CropRequest {

    @NotNull(message = "Farmer ID is required")
    private Long farmerId;

    @NotBlank(message = "Crop name is required")
    private String cropName;

    @NotBlank(message = "Crop type is required")
    private String cropType;

    @NotBlank(message = "Field plot is required")
    private String fieldPlot;

    @NotNull(message = "Area in hectares is required")
    @DecimalMin(value = "0.1", message = "Area must be at least 0.1 hectares")
    private Double areaHectares;

    @NotBlank(message = "Growth stage is required")
    private String growthStage;

    private LocalDate plantedDate;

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
}
