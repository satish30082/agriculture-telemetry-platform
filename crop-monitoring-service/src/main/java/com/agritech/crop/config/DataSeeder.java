package com.agritech.crop.config;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.agritech.crop.entity.Crop;
import com.agritech.crop.entity.CropStatus;
import com.agritech.crop.entity.RiskLevel;
import com.agritech.crop.entity.TelemetryReading;
import com.agritech.crop.repository.CropRepository;
import com.agritech.crop.repository.TelemetryReadingRepository;

@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    public CommandLineRunner seedCropData(CropRepository cropRepository,
                                          TelemetryReadingRepository telemetryRepository) {
        return args -> {
            if (cropRepository.count() == 0) {
                Crop wheat = new Crop();
                wheat.setFarmerId(1L);
                wheat.setCropName("Sharbati Wheat");
                wheat.setCropType("Wheat");
                wheat.setFieldPlot("North Plot A");
                wheat.setAreaHectares(4.5);
                wheat.setGrowthStage("Tillering");
                wheat.setPlantedDate(LocalDate.now().minusDays(28));
                wheat.setStatus(CropStatus.HEALTHY);
                wheat.setLastRiskLevel(RiskLevel.LOW);
                wheat.setLastRiskScore(10.0);

                Crop tomato = new Crop();
                tomato.setFarmerId(1L);
                tomato.setCropName("Roma Hybrid Tomato");
                tomato.setCropType("Tomato");
                tomato.setFieldPlot("Greenhouse Block B");
                tomato.setAreaHectares(2.0);
                tomato.setGrowthStage("Flowering");
                tomato.setPlantedDate(LocalDate.now().minusDays(35));
                tomato.setStatus(CropStatus.STRESSED);
                tomato.setLastRiskLevel(RiskLevel.MEDIUM);
                tomato.setLastRiskScore(32.0);

                Crop savedWheat = cropRepository.save(wheat);
                cropRepository.save(tomato);

                if (telemetryRepository.count() == 0) {
                    TelemetryReading baseline = new TelemetryReading();
                    baseline.setCropId(savedWheat.getId());
                    baseline.setSoilMoisture(54.0);
                    baseline.setTemperature(24.5);
                    baseline.setHumidity(58.0);
                    baseline.setSoilPh(6.5);
                    baseline.setLeafWetness(20.0);
                    baseline.setRiskScore(0.0);
                    baseline.setRiskLevel(RiskLevel.LOW);
                    baseline.setPrimaryThreat("Optimal Field Conditions - Minimal Stress");
                    baseline.setRecommendations("Maintain current irrigation and nutrient schedule.");
                    baseline.setAutoIrrigationTriggered(false);
                    baseline.setEmailAlertSent(false);
                    telemetryRepository.save(baseline);
                }
                log.info("Seeded sample crops and baseline telemetry into agritech_crop.");
            }
        };
    }
}
