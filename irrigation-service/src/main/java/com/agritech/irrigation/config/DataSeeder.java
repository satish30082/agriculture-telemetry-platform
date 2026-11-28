package com.agritech.irrigation.config;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.agritech.irrigation.entity.IrrigationSchedule;
import com.agritech.irrigation.entity.ScheduleStatus;
import com.agritech.irrigation.entity.TriggerSource;
import com.agritech.irrigation.entity.WaterUsageLog;
import com.agritech.irrigation.repository.IrrigationScheduleRepository;
import com.agritech.irrigation.repository.WaterUsageLogRepository;

@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    public CommandLineRunner seedIrrigationData(
            IrrigationScheduleRepository scheduleRepository,
            WaterUsageLogRepository waterUsageLogRepository) {
        return args -> {
            if (scheduleRepository.count() == 0) {
                IrrigationSchedule completed = new IrrigationSchedule();
                completed.setCropId(1L);
                completed.setFarmerId(1L);
                completed.setCropName("Sharbati Wheat");
                completed.setFieldPlot("North Plot A");
                completed.setTriggerSource(TriggerSource.SCHEDULED);
                completed.setStatus(ScheduleStatus.COMPLETED);
                completed.setWaterVolumeLiters(850.0);
                completed.setDurationMinutes(40);
                completed.setSoilMoistureAtTrigger(38.0);
                completed.setReason("Routine morning drip irrigation cycle");
                completed.setScheduledAt(LocalDateTime.now().minusDays(1));
                completed.setExecutedAt(LocalDateTime.now().minusDays(1).plusMinutes(40));

                IrrigationSchedule saved = scheduleRepository.save(completed);

                if (waterUsageLogRepository.count() == 0) {
                    WaterUsageLog logEntry = new WaterUsageLog();
                    logEntry.setScheduleId(saved.getId());
                    logEntry.setCropId(1L);
                    logEntry.setLitersUsed(850.0);
                    logEntry.setDurationMinutes(40);
                    logEntry.setNotes("Baseline seeded morning cycle");
                    waterUsageLogRepository.save(logEntry);
                }
                log.info("Seeded sample irrigation schedule and water log into agritech_irrigation.");
            }
        };
    }
}
