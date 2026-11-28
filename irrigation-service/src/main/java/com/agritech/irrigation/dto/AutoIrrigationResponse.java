package com.agritech.irrigation.dto;

public class AutoIrrigationResponse {

    private Long scheduleId;
    private Long cropId;
    private String status;
    private String triggerSource;
    private Double waterVolumeLiters;
    private Integer durationMinutes;
    private String message;

    public AutoIrrigationResponse() {
    }

    public AutoIrrigationResponse(Long scheduleId, Long cropId, String status, String triggerSource,
                                  Double waterVolumeLiters, Integer durationMinutes, String message) {
        this.scheduleId = scheduleId;
        this.cropId = cropId;
        this.status = status;
        this.triggerSource = triggerSource;
        this.waterVolumeLiters = waterVolumeLiters;
        this.durationMinutes = durationMinutes;
        this.message = message;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTriggerSource() {
        return triggerSource;
    }

    public void setTriggerSource(String triggerSource) {
        this.triggerSource = triggerSource;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
