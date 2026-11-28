package com.agritech.irrigation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class WaterUsageRequest {

    @NotNull(message = "Schedule ID is required")
    private Long scheduleId;

    @NotNull(message = "Crop ID is required")
    private Long cropId;

    @NotNull(message = "Liters used is required")
    @Min(value = 1, message = "Liters used must be at least 1")
    private Double litersUsed;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer durationMinutes;

    private String notes;

    public Long getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Long scheduleId) {
        this.scheduleId = scheduleId;
    }

    public Long getCropId() {
        return cropId;
    }

    public void setCropId(Long cropId) {
        this.cropId = cropId;
    }

    public Double getLitersUsed() {
        return litersUsed;
    }

    public void setLitersUsed(Double litersUsed) {
        this.litersUsed = litersUsed;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
