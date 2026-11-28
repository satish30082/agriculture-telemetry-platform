package com.agritech.irrigation.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agritech.irrigation.dto.AutoIrrigationRequest;
import com.agritech.irrigation.dto.AutoIrrigationResponse;
import com.agritech.irrigation.dto.CreateScheduleRequest;
import com.agritech.irrigation.dto.IrrigationSummaryResponse;
import com.agritech.irrigation.dto.WaterUsageRequest;
import com.agritech.irrigation.entity.IrrigationSchedule;
import com.agritech.irrigation.entity.ScheduleStatus;
import com.agritech.irrigation.entity.TriggerSource;
import com.agritech.irrigation.entity.WaterUsageLog;
import com.agritech.irrigation.exception.ResourceNotFoundException;
import com.agritech.irrigation.repository.IrrigationScheduleRepository;
import com.agritech.irrigation.repository.WaterUsageLogRepository;

@Service
public class IrrigationService {

    private static final Logger log = LoggerFactory.getLogger(IrrigationService.class);

    private final IrrigationScheduleRepository scheduleRepository;
    private final WaterUsageLogRepository waterUsageLogRepository;

    public IrrigationService(
            IrrigationScheduleRepository scheduleRepository,
            WaterUsageLogRepository waterUsageLogRepository) {
        this.scheduleRepository = scheduleRepository;
        this.waterUsageLogRepository = waterUsageLogRepository;
    }

    @Transactional
    public IrrigationSchedule createManualSchedule(CreateScheduleRequest request) {
        IrrigationSchedule schedule = new IrrigationSchedule();
        schedule.setCropId(request.getCropId());
        schedule.setFarmerId(request.getFarmerId() != null ? request.getFarmerId() : 1L);
        schedule.setCropName(request.getCropName().trim());
        schedule.setFieldPlot(request.getFieldPlot().trim());
        schedule.setTriggerSource(TriggerSource.MANUAL);
        schedule.setStatus(ScheduleStatus.SCHEDULED);
        schedule.setWaterVolumeLiters(request.getWaterVolumeLiters());
        schedule.setDurationMinutes(request.getDurationMinutes());
        schedule.setReason(request.getReason() != null ? request.getReason() : "Manual farmer irrigation schedule");
        schedule.setScheduledAt(request.getScheduledAt() != null ? request.getScheduledAt() : LocalDateTime.now());
        return scheduleRepository.save(schedule);
    }

    @Transactional
    public AutoIrrigationResponse createAutoSchedule(AutoIrrigationRequest request) {
        double moisture = request.getSoilMoisture();
        double temp = request.getTemperature();

        TriggerSource source = moisture < 35.0 ? TriggerSource.AUTO_DROUGHT : TriggerSource.AUTO_HEAT_STRESS;
        double moistureDeficit = Math.max(10.0, 55.0 - moisture);
        double tempBonus = temp >= 35.0 ? 150.0 : 0.0;
        double waterVolume = Math.round((moistureDeficit * 25.0 + tempBonus) * 10.0) / 10.0;
        int durationMinutes = (int) Math.min(120, Math.max(15, Math.round(moistureDeficit * 1.2)));

        IrrigationSchedule schedule = new IrrigationSchedule();
        schedule.setCropId(request.getCropId());
        schedule.setFarmerId(request.getFarmerId() != null ? request.getFarmerId() : 1L);
        schedule.setCropName(request.getCropName().trim());
        schedule.setFieldPlot(request.getFieldPlot().trim());
        schedule.setTriggerSource(source);
        schedule.setStatus(ScheduleStatus.ACTIVE);
        schedule.setWaterVolumeLiters(waterVolume);
        schedule.setDurationMinutes(durationMinutes);
        schedule.setSoilMoistureAtTrigger(moisture);
        schedule.setReason(request.getReason() != null
                ? request.getReason()
                : String.format("Auto-triggered (%s): moisture=%.1f%%, temp=%.1fC", source, moisture, temp));
        schedule.setScheduledAt(LocalDateTime.now());

        IrrigationSchedule saved = scheduleRepository.save(schedule);
        log.info("Auto-created irrigation schedule #{} for cropId={} ({}L, {} min, source={})",
                saved.getId(), saved.getCropId(), waterVolume, durationMinutes, source);

        String msg = String.format("Emergency %s schedule #%d activated: %.1f L over %d minutes.",
                source.name(), saved.getId(), waterVolume, durationMinutes);

        return new AutoIrrigationResponse(
                saved.getId(),
                saved.getCropId(),
                saved.getStatus().name(),
                saved.getTriggerSource().name(),
                saved.getWaterVolumeLiters(),
                saved.getDurationMinutes(),
                msg);
    }

    @Transactional(readOnly = true)
    public List<IrrigationSchedule> getAllSchedules() {
        return scheduleRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<IrrigationSchedule> getSchedulesByCrop(Long cropId) {
        return scheduleRepository.findByCropIdOrderByCreatedAtDesc(cropId);
    }

    @Transactional(readOnly = true)
    public List<IrrigationSchedule> getSchedulesByFarmer(Long farmerId) {
        return scheduleRepository.findByFarmerIdOrderByCreatedAtDesc(farmerId);
    }

    @Transactional
    public IrrigationSchedule executeSchedule(Long scheduleId) {
        IrrigationSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Irrigation schedule not found with id: " + scheduleId));

        schedule.setStatus(ScheduleStatus.COMPLETED);
        schedule.setExecutedAt(LocalDateTime.now());
        IrrigationSchedule updated = scheduleRepository.save(schedule);

        WaterUsageLog usage = new WaterUsageLog();
        usage.setScheduleId(updated.getId());
        usage.setCropId(updated.getCropId());
        usage.setLitersUsed(updated.getWaterVolumeLiters());
        usage.setDurationMinutes(updated.getDurationMinutes());
        usage.setNotes("Executed irrigation schedule #" + updated.getId() + " (" + updated.getTriggerSource() + ")");
        waterUsageLogRepository.save(usage);

        return updated;
    }

    @Transactional
    public WaterUsageLog logWaterUsage(WaterUsageRequest request) {
        if (!scheduleRepository.existsById(request.getScheduleId())) {
            throw new ResourceNotFoundException("Irrigation schedule not found with id: " + request.getScheduleId());
        }
        WaterUsageLog usage = new WaterUsageLog();
        usage.setScheduleId(request.getScheduleId());
        usage.setCropId(request.getCropId());
        usage.setLitersUsed(request.getLitersUsed());
        usage.setDurationMinutes(request.getDurationMinutes());
        usage.setNotes(request.getNotes());
        return waterUsageLogRepository.save(usage);
    }

    @Transactional(readOnly = true)
    public List<WaterUsageLog> getWaterLogsByCrop(Long cropId) {
        return waterUsageLogRepository.findByCropIdOrderByLoggedAtDesc(cropId);
    }

    @Transactional(readOnly = true)
    public IrrigationSummaryResponse getSummary() {
        List<IrrigationSchedule> schedules = scheduleRepository.findAll();
        long active = schedules.stream().filter(s -> s.getStatus() == ScheduleStatus.ACTIVE).count();
        long completed = schedules.stream().filter(s -> s.getStatus() == ScheduleStatus.COMPLETED).count();
        long autoTriggered = schedules.stream()
                .filter(s -> s.getTriggerSource() == TriggerSource.AUTO_DROUGHT
                        || s.getTriggerSource() == TriggerSource.AUTO_HEAT_STRESS)
                .count();
        double totalLiters = waterUsageLogRepository.findAll().stream()
                .mapToDouble(WaterUsageLog::getLitersUsed)
                .sum();

        return new IrrigationSummaryResponse(
                schedules.size(),
                active,
                completed,
                autoTriggered,
                Math.round(totalLiters * 10.0) / 10.0);
    }
}
