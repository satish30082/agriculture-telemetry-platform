package com.agritech.irrigation.dto;

public class IrrigationSummaryResponse {

    private long totalSchedules;
    private long activeSchedules;
    private long completedSchedules;
    private long autoTriggeredSchedules;
    private double totalWaterLitersLogged;

    public IrrigationSummaryResponse() {
    }

    public IrrigationSummaryResponse(long totalSchedules, long activeSchedules, long completedSchedules,
                                     long autoTriggeredSchedules, double totalWaterLitersLogged) {
        this.totalSchedules = totalSchedules;
        this.activeSchedules = activeSchedules;
        this.completedSchedules = completedSchedules;
        this.autoTriggeredSchedules = autoTriggeredSchedules;
        this.totalWaterLitersLogged = totalWaterLitersLogged;
    }

    public long getTotalSchedules() {
        return totalSchedules;
    }

    public long getActiveSchedules() {
        return activeSchedules;
    }

    public long getCompletedSchedules() {
        return completedSchedules;
    }

    public long getAutoTriggeredSchedules() {
        return autoTriggeredSchedules;
    }

    public double getTotalWaterLitersLogged() {
        return totalWaterLitersLogged;
    }
}
