package com.agritech.crop.service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.agritech.crop.client.AuthServiceClient;
import com.agritech.crop.client.IrrigationServiceClient;
import com.agritech.crop.dto.AdvisoryRequest;
import com.agritech.crop.dto.AdvisoryResponse;
import com.agritech.crop.dto.AutoIrrigationRequestDto;
import com.agritech.crop.dto.AutoIrrigationResponseDto;
import com.agritech.crop.dto.CropRequest;
import com.agritech.crop.dto.FarmerProfileDto;
import com.agritech.crop.dto.RiskAnalyticsResponse;
import com.agritech.crop.dto.TelemetryRequest;
import com.agritech.crop.dto.TelemetryResponse;
import com.agritech.crop.entity.Crop;
import com.agritech.crop.entity.CropStatus;
import com.agritech.crop.entity.RiskLevel;
import com.agritech.crop.entity.TelemetryReading;
import com.agritech.crop.exception.ResourceNotFoundException;
import com.agritech.crop.repository.CropRepository;
import com.agritech.crop.repository.TelemetryReadingRepository;
import com.agritech.crop.service.PestDiseaseRiskEngine.RiskEvaluation;

@Service
public class CropMonitoringService {

    private static final Logger log = LoggerFactory.getLogger(CropMonitoringService.class);

    private final CropRepository cropRepository;
    private final TelemetryReadingRepository telemetryRepository;
    private final PestDiseaseRiskEngine riskEngine;
    private final AuthServiceClient authServiceClient;
    private final IrrigationServiceClient irrigationServiceClient;
    private final CropAlertEmailService emailService;

    public CropMonitoringService(
            CropRepository cropRepository,
            TelemetryReadingRepository telemetryRepository,
            PestDiseaseRiskEngine riskEngine,
            AuthServiceClient authServiceClient,
            IrrigationServiceClient irrigationServiceClient,
            CropAlertEmailService emailService) {
        this.cropRepository = cropRepository;
        this.telemetryRepository = telemetryRepository;
        this.riskEngine = riskEngine;
        this.authServiceClient = authServiceClient;
        this.irrigationServiceClient = irrigationServiceClient;
        this.emailService = emailService;
    }

    @Transactional
    public Crop createCrop(CropRequest request) {
        Crop crop = new Crop();
        crop.setFarmerId(request.getFarmerId());
        crop.setCropName(request.getCropName().trim());
        crop.setCropType(request.getCropType().trim());
        crop.setFieldPlot(request.getFieldPlot().trim());
        crop.setAreaHectares(request.getAreaHectares());
        crop.setGrowthStage(request.getGrowthStage().trim());
        crop.setPlantedDate(request.getPlantedDate());
        crop.setStatus(CropStatus.HEALTHY);
        crop.setLastRiskLevel(RiskLevel.LOW);
        crop.setLastRiskScore(0.0);
        return cropRepository.save(crop);
    }

    @Transactional(readOnly = true)
    public List<Crop> getAllCrops() {
        return cropRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Crop getCropById(Long cropId) {
        return cropRepository.findById(cropId)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + cropId));
    }

    @Transactional(readOnly = true)
    public List<Crop> getCropsByFarmer(Long farmerId) {
        return cropRepository.findByFarmerId(farmerId);
    }

    @Transactional(readOnly = true)
    public List<TelemetryReading> getTelemetryHistory(Long cropId) {
        if (!cropRepository.existsById(cropId)) {
            throw new ResourceNotFoundException("Crop not found with id: " + cropId);
        }
        return telemetryRepository.findByCropIdOrderByRecordedAtDesc(cropId);
    }

    @Transactional
    public TelemetryResponse processTelemetry(TelemetryRequest request) {
        Crop crop = getCropById(request.getCropId());

        RiskEvaluation eval = riskEngine.evaluate(
                request.getSoilMoisture(),
                request.getTemperature(),
                request.getHumidity(),
                request.getSoilPh(),
                request.getLeafWetness(),
                crop.getCropType());

        crop.setLastRiskScore(eval.riskScore());
        crop.setLastRiskLevel(eval.riskLevel());
        crop.setStatus(mapCropStatus(eval.riskLevel()));
        cropRepository.save(crop);

        // 1. Auto-trigger irrigation via OpenFeign if moisture < 35% or severe heat stress
        boolean autoIrrigationTriggered = false;
        Long irrigationScheduleId = null;
        String irrigationMsg = "Soil moisture adequate; auto-irrigation not needed.";

        if (eval.needsIrrigation()) {
            try {
                AutoIrrigationRequestDto irrigationReq = new AutoIrrigationRequestDto(
                        crop.getId(),
                        crop.getFarmerId(),
                        crop.getCropName(),
                        crop.getFieldPlot(),
                        request.getSoilMoisture(),
                        request.getTemperature(),
                        eval.riskLevel().name(),
                        eval.primaryThreat());
                AutoIrrigationResponseDto irrigationRes = irrigationServiceClient.triggerAutoIrrigation(irrigationReq);
                autoIrrigationTriggered = true;
                irrigationScheduleId = irrigationRes != null ? irrigationRes.getScheduleId() : null;
                irrigationMsg = irrigationRes != null && irrigationRes.getMessage() != null
                        ? irrigationRes.getMessage()
                        : "Auto-irrigation schedule created via irrigation-service.";
            } catch (Exception ex) {
                log.warn("Feign call to irrigation-service failed for crop {}: {}", crop.getId(), ex.getMessage());
                irrigationMsg = "Auto-irrigation recommended, but irrigation-service is currently unreachable: "
                        + ex.getMessage();
            }
        }

        // 2. Fetch farmer profile from auth-service via OpenFeign
        FarmerProfileDto farmer = fetchFarmerProfileSafely(crop.getFarmerId());

        // 3. Send formatted email alert whenever risk is HIGH or CRITICAL
        boolean emailAlertSent = false;
        String emailMsg = "Risk level " + eval.riskLevel() + " does not require emergency email alert.";
        if (eval.riskLevel() == RiskLevel.HIGH || eval.riskLevel() == RiskLevel.CRITICAL) {
            boolean smtpDelivered = emailService.sendCropAlertEmail(
                    farmer.getEmail(),
                    farmer.getFullName(),
                    crop,
                    request.getSoilMoisture(),
                    request.getTemperature(),
                    request.getHumidity(),
                    request.getSoilPh(),
                    request.getLeafWetness(),
                    eval.riskLevel(),
                    eval.riskScore(),
                    eval.primaryThreat(),
                    eval.correctiveActions(),
                    autoIrrigationTriggered,
                    irrigationScheduleId,
                    null);
            emailAlertSent = true;
            emailMsg = smtpDelivered
                    ? "Alert email delivered via Gmail SMTP to " + farmer.getEmail()
                    : "Alert email processed for " + farmer.getEmail() + " (logged via demo fallback; set MAIL_USERNAME/MAIL_PASSWORD for Gmail delivery).";
        }

        TelemetryReading reading = new TelemetryReading();
        reading.setCropId(crop.getId());
        reading.setSoilMoisture(request.getSoilMoisture());
        reading.setTemperature(request.getTemperature());
        reading.setHumidity(request.getHumidity());
        reading.setSoilPh(request.getSoilPh());
        reading.setLeafWetness(request.getLeafWetness());
        reading.setRiskScore(eval.riskScore());
        reading.setRiskLevel(eval.riskLevel());
        reading.setPrimaryThreat(eval.primaryThreat());
        reading.setRecommendations(String.join(" | ", eval.correctiveActions()));
        reading.setAutoIrrigationTriggered(autoIrrigationTriggered);
        reading.setIrrigationScheduleId(irrigationScheduleId);
        reading.setEmailAlertSent(emailAlertSent);

        TelemetryReading saved = telemetryRepository.save(reading);

        TelemetryResponse response = new TelemetryResponse();
        response.setReadingId(saved.getId());
        response.setCropId(crop.getId());
        response.setCropName(crop.getCropName());
        response.setFieldPlot(crop.getFieldPlot());
        response.setFarmerId(crop.getFarmerId());
        response.setFarmerName(farmer.getFullName());
        response.setFarmerEmail(farmer.getEmail());
        response.setSoilMoisture(saved.getSoilMoisture());
        response.setTemperature(saved.getTemperature());
        response.setHumidity(saved.getHumidity());
        response.setSoilPh(saved.getSoilPh());
        response.setLeafWetness(saved.getLeafWetness());
        response.setRiskScore(saved.getRiskScore());
        response.setRiskLevel(saved.getRiskLevel());
        response.setPrimaryThreat(saved.getPrimaryThreat());
        response.setCorrectiveActions(eval.correctiveActions());
        response.setAutoIrrigationTriggered(autoIrrigationTriggered);
        response.setIrrigationScheduleId(irrigationScheduleId);
        response.setIrrigationStatusMessage(irrigationMsg);
        response.setEmailAlertSent(emailAlertSent);
        response.setEmailStatusMessage(emailMsg);
        response.setRecordedAt(saved.getRecordedAt());
        return response;
    }

    @Transactional
    public AdvisoryResponse sendManualAdvisory(Long cropId, AdvisoryRequest request) {
        Crop crop = getCropById(cropId);
        FarmerProfileDto farmer = fetchFarmerProfileSafely(crop.getFarmerId());

        String recipientEmail = (request != null && StringUtils.hasText(request.getOverrideEmail()))
                ? request.getOverrideEmail().trim()
                : farmer.getEmail();
        String additionalNotes = request != null ? request.getAdditionalNotes() : null;

        TelemetryReading latest = telemetryRepository.findTopByCropIdOrderByRecordedAtDesc(cropId).orElse(null);

        double moisture = latest != null ? latest.getSoilMoisture() : 45.0;
        double temp = latest != null ? latest.getTemperature() : 28.0;
        double humidity = latest != null ? latest.getHumidity() : 60.0;
        double ph = latest != null ? latest.getSoilPh() : 6.5;
        double wetness = latest != null ? latest.getLeafWetness() : 25.0;
        RiskLevel level = latest != null ? latest.getRiskLevel() : crop.getLastRiskLevel();
        double score = latest != null ? latest.getRiskScore() : crop.getLastRiskScore();
        String threat = latest != null && latest.getPrimaryThreat() != null
                ? latest.getPrimaryThreat()
                : "Routine Agronomic Status Report";
        List<String> actions = (latest != null && StringUtils.hasText(latest.getRecommendations()))
                ? Arrays.asList(latest.getRecommendations().split("\\s*\\|\\s*"))
                : List.of("Continue regular soil moisture and foliar scouting.");

        boolean smtpDelivered = emailService.sendCropAlertEmail(
                recipientEmail,
                farmer.getFullName(),
                crop,
                moisture,
                temp,
                humidity,
                ph,
                wetness,
                level,
                score,
                threat,
                actions,
                latest != null && latest.isAutoIrrigationTriggered(),
                latest != null ? latest.getIrrigationScheduleId() : null,
                additionalNotes);

        String message = smtpDelivered
                ? "On-demand advisory email delivered via Gmail SMTP to " + recipientEmail
                : "On-demand advisory email dispatched to logs for " + recipientEmail + " (SMTP fallback mode).";

        return new AdvisoryResponse(
                crop.getId(),
                crop.getCropName(),
                farmer.getFullName(),
                recipientEmail,
                level,
                score,
                smtpDelivered,
                message,
                Instant.now());
    }

    @Transactional(readOnly = true)
    public RiskAnalyticsResponse getRiskAnalytics() {
        List<Crop> crops = cropRepository.findAll();
        List<TelemetryReading> readings = telemetryRepository.findAll();

        long critical = crops.stream().filter(c -> c.getLastRiskLevel() == RiskLevel.CRITICAL).count();
        long high = crops.stream().filter(c -> c.getLastRiskLevel() == RiskLevel.HIGH).count();
        long medium = crops.stream().filter(c -> c.getLastRiskLevel() == RiskLevel.MEDIUM).count();
        long low = crops.stream().filter(c -> c.getLastRiskLevel() == RiskLevel.LOW).count();

        double avgScore = crops.stream()
                .mapToDouble(Crop::getLastRiskScore)
                .average()
                .orElse(0.0);

        long autoIrrigations = readings.stream().filter(TelemetryReading::isAutoIrrigationTriggered).count();
        long alertsSent = readings.stream().filter(TelemetryReading::isEmailAlertSent).count();

        List<RiskAnalyticsResponse.CropRiskSummary> atRisk = crops.stream()
                .filter(c -> c.getLastRiskLevel() == RiskLevel.HIGH || c.getLastRiskLevel() == RiskLevel.CRITICAL)
                .map(c -> new RiskAnalyticsResponse.CropRiskSummary(
                        c.getId(), c.getCropName(), c.getFieldPlot(), c.getStatus(),
                        c.getLastRiskLevel(), c.getLastRiskScore()))
                .toList();

        RiskAnalyticsResponse analytics = new RiskAnalyticsResponse();
        analytics.setTotalCrops(crops.size());
        analytics.setTotalTelemetryReadings(readings.size());
        analytics.setCriticalCount(critical);
        analytics.setHighCount(high);
        analytics.setMediumCount(medium);
        analytics.setLowCount(low);
        analytics.setAverageRiskScore(Math.round(avgScore * 10.0) / 10.0);
        analytics.setAutoIrrigationsTriggered(autoIrrigations);
        analytics.setEmailAlertsSent(alertsSent);
        analytics.setCropsAtRisk(atRisk);
        return analytics;
    }

    private FarmerProfileDto fetchFarmerProfileSafely(Long farmerId) {
        try {
            FarmerProfileDto dto = authServiceClient.getFarmerById(farmerId);
            if (dto != null && StringUtils.hasText(dto.getEmail())) {
                return dto;
            }
        } catch (Exception ex) {
            log.warn("Feign call to auth-service failed for farmerId={}: {}", farmerId, ex.getMessage());
        }
        FarmerProfileDto fallback = new FarmerProfileDto();
        fallback.setId(farmerId);
        fallback.setFullName("Farmer #" + farmerId);
        fallback.setEmail("farmer" + farmerId + "@agritech.local");
        return fallback;
    }

    private CropStatus mapCropStatus(RiskLevel level) {
        return switch (level) {
            case CRITICAL -> CropStatus.CRITICAL;
            case HIGH -> CropStatus.AT_RISK;
            case MEDIUM -> CropStatus.STRESSED;
            case LOW -> CropStatus.HEALTHY;
        };
    }
}
