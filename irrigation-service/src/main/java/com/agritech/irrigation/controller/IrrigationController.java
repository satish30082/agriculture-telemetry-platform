package com.agritech.irrigation.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.agritech.irrigation.dto.AutoIrrigationRequest;
import com.agritech.irrigation.dto.AutoIrrigationResponse;
import com.agritech.irrigation.dto.CreateScheduleRequest;
import com.agritech.irrigation.dto.IrrigationSummaryResponse;
import com.agritech.irrigation.dto.WaterUsageRequest;
import com.agritech.irrigation.entity.IrrigationSchedule;
import com.agritech.irrigation.entity.WaterUsageLog;
import com.agritech.irrigation.service.IrrigationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/irrigation")
public class IrrigationController {

    private final IrrigationService irrigationService;

    public IrrigationController(IrrigationService irrigationService) {
        this.irrigationService = irrigationService;
    }

    @PostMapping("/schedules")
    public ResponseEntity<IrrigationSchedule> createManualSchedule(
            @Valid @RequestBody CreateScheduleRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId) {
        if (request.getFarmerId() == null && headerUserId != null) {
            request.setFarmerId(headerUserId);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(irrigationService.createManualSchedule(request));
    }

    @PostMapping("/internal/auto-schedule")
    public ResponseEntity<AutoIrrigationResponse> createAutoSchedule(
            @Valid @RequestBody AutoIrrigationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(irrigationService.createAutoSchedule(request));
    }

    @GetMapping("/schedules")
    public ResponseEntity<List<IrrigationSchedule>> getAllSchedules() {
        return ResponseEntity.ok(irrigationService.getAllSchedules());
    }

    @GetMapping("/schedules/crop/{cropId}")
    public ResponseEntity<List<IrrigationSchedule>> getSchedulesByCrop(@PathVariable("cropId") Long cropId) {
        return ResponseEntity.ok(irrigationService.getSchedulesByCrop(cropId));
    }

    @GetMapping("/schedules/farmer/{farmerId}")
    public ResponseEntity<List<IrrigationSchedule>> getSchedulesByFarmer(@PathVariable("farmerId") Long farmerId) {
        return ResponseEntity.ok(irrigationService.getSchedulesByFarmer(farmerId));
    }

    @PostMapping("/schedules/{scheduleId}/execute")
    public ResponseEntity<IrrigationSchedule> executeSchedule(@PathVariable("scheduleId") Long scheduleId) {
        return ResponseEntity.ok(irrigationService.executeSchedule(scheduleId));
    }

    @PostMapping("/water-logs")
    public ResponseEntity<WaterUsageLog> logWaterUsage(@Valid @RequestBody WaterUsageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(irrigationService.logWaterUsage(request));
    }

    @GetMapping("/water-logs/crop/{cropId}")
    public ResponseEntity<List<WaterUsageLog>> getWaterLogsByCrop(@PathVariable("cropId") Long cropId) {
        return ResponseEntity.ok(irrigationService.getWaterLogsByCrop(cropId));
    }

    @GetMapping("/summary")
    public ResponseEntity<IrrigationSummaryResponse> getSummary() {
        return ResponseEntity.ok(irrigationService.getSummary());
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("service", "irrigation-service", "status", "UP"));
    }
}
