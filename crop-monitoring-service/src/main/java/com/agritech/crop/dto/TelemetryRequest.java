package com.agritech.crop.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class TelemetryRequest {

    @NotNull(message = "Crop ID is required")
    private Long cropId;

    @NotNull(message = "Soil moisture is required")
    @Min(value = 0, message = "Soil moisture must be at least 0%")
    @Max(value = 100, message = "Soil moisture cannot exceed 100%")
    private Double soilMoisture;

    @NotNull(message = "Temperature is required")
    @Min(value = -10, message = "Temperature must be at least -10°C")
    @Max(value = 65, message = "Temperature cannot exceed 65°C")
    private Double temperature;

    @NotNull(message = "Humidity is required")
    @Min(value = 0, message = "Humidity must be at least 0%")
    @Max(value = 100, message = "Humidity cannot exceed 100%")
    private Double humidity;

    @NotNull(message = "Soil pH is required")
    @DecimalMin(value = "0.0", message = "Soil pH must be >= 0.0")
    @DecimalMax(value = "14.0", message = "Soil pH must be <= 14.0")
    private Double soilPh;

    @NotNull(message = "Leaf wetness is required")
    @Min(value = 0, message = "Leaf wetness must be at least 0%")
    @Max(value = 100, message = "Leaf wetness cannot exceed 100%")
    private Double leafWetness;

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
}
