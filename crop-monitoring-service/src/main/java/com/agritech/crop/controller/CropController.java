package com.agritech.crop.controller;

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

import com.agritech.crop.dto.AdvisoryRequest;
import com.agritech.crop.dto.AdvisoryResponse;
import com.agritech.crop.dto.CropRequest;
import com.agritech.crop.dto.RiskAnalyticsResponse;
import com.agritech.crop.dto.TelemetryRequest;
import com.agritech.crop.dto.TelemetryResponse;
import com.agritech.crop.entity.Crop;
import com.agritech.crop.entity.TelemetryReading;
import com.agritech.crop.service.CropMonitoringService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/crops")
public class CropController {

    private final CropMonitoringService cropMonitoringService;

    public CropController(CropMonitoringService cropMonitoringService) {
        this.cropMonitoringService = cropMonitoringService;
    }

    @PostMapping
    public ResponseEntity<Crop> createCrop(
            @Valid @RequestBody CropRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId) {
        if (request.getFarmerId() == null && headerUserId != null) {
            request.setFarmerId(headerUserId);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(cropMonitoringService.createCrop(request));
    }

    @GetMapping
    public ResponseEntity<List<Crop>> getAllCrops() {
        return ResponseEntity.ok(cropMonitoringService.getAllCrops());
    }

    @GetMapping("/{cropId}")
    public ResponseEntity<Crop> getCropById(@PathVariable("cropId") Long cropId) {
        return ResponseEntity.ok(cropMonitoringService.getCropById(cropId));
    }

    @GetMapping("/farmer/{farmerId}")
    public ResponseEntity<List<Crop>> getCropsByFarmer(@PathVariable("farmerId") Long farmerId) {
        return ResponseEntity.ok(cropMonitoringService.getCropsByFarmer(farmerId));
    }

    @PostMapping("/telemetry")
    public ResponseEntity<TelemetryResponse> submitTelemetry(@Valid @RequestBody TelemetryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cropMonitoringService.processTelemetry(request));
    }

    @GetMapping("/{cropId}/telemetry")
    public ResponseEntity<List<TelemetryReading>> getTelemetryHistory(@PathVariable("cropId") Long cropId) {
        return ResponseEntity.ok(cropMonitoringService.getTelemetryHistory(cropId));
    }

    @PostMapping("/{cropId}/send-advisory")
    public ResponseEntity<AdvisoryResponse> sendManualAdvisory(
            @PathVariable("cropId") Long cropId,
            @Valid @RequestBody(required = false) AdvisoryRequest request) {
        return ResponseEntity.ok(cropMonitoringService.sendManualAdvisory(cropId, request));
    }

    @GetMapping("/analytics/risk")
    public ResponseEntity<RiskAnalyticsResponse> getRiskAnalytics() {
        return ResponseEntity.ok(cropMonitoringService.getRiskAnalytics());
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("service", "crop-monitoring-service", "status", "UP"));
    }
}
