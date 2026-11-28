package com.agritech.crop.dto;

public class AutoIrrigationRequestDto {

    private Long cropId;
    private Long farmerId;
    private String cropName;
    private String fieldPlot;
    private Double soilMoisture;
    private Double temperature;
    private String riskLevel;
    private String reason;

    public AutoIrrigationRequestDto() {
    }

    public AutoIrrigationRequestDto(Long cropId, Long farmerId, String cropName, String fieldPlot,
                                    Double soilMoisture, Double temperature, String riskLevel, String reason) {
        this.cropId = cropId;
        this.farmerId = farmerId;
        this.cropName = cropName;
        this.fieldPlot = fieldPlot;
        this.soilMoisture = soilMoisture;
        this.temperature = temperature;
        this.riskLevel = riskLevel;
        this.reason = reason;
    }

    public Long getCropId() {
        return cropId;
    }

    public void setCropId(Long cropId) {
        this.cropId = cropId;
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

    public String getFieldPlot() {
        return fieldPlot;
    }

    public void setFieldPlot(String fieldPlot) {
        this.fieldPlot = fieldPlot;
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

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
