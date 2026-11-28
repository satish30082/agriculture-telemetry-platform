package com.agritech.irrigation.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateScheduleRequest {

    @NotNull(message = "Crop ID is required")
    private Long cropId;

    private Long farmerId;

    @NotBlank(message = "Crop name is required")
    private String cropName;

    @NotBlank(message = "Field plot is required")
    private String fieldPlot;

    @NotNull(message = "Water volume is required")
    @Min(value = 10, message = "Water volume must be at least 10 liters")
    @Max(value = 100000, message = "Water volume cannot exceed 100,000 liters")
    private Double waterVolumeLiters;

    @NotNull(message = "Duration is required")
    @Min(value = 5, message = "Duration must be at least 5 minutes")
    @Max(value = 480, message = "Duration cannot exceed 480 minutes")
    private Integer durationMinutes;

    private String reason;

    private LocalDateTime scheduledAt;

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

    public Double getWaterVolumeLiters() {
        return waterVolumeLiters;
    }

    public void setWaterVolumeLiters(Double waterVolumeLiters) {
        this.waterVolumeLiters = waterVolumeLiters;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }
}
