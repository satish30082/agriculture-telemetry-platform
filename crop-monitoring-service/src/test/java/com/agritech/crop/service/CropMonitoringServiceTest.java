package com.agritech.crop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.agritech.crop.client.AuthServiceClient;
import com.agritech.crop.client.IrrigationServiceClient;
import com.agritech.crop.dto.AutoIrrigationRequestDto;
import com.agritech.crop.dto.AutoIrrigationResponseDto;
import com.agritech.crop.dto.FarmerProfileDto;
import com.agritech.crop.dto.TelemetryRequest;
import com.agritech.crop.dto.TelemetryResponse;
import com.agritech.crop.entity.Crop;
import com.agritech.crop.entity.RiskLevel;
import com.agritech.crop.entity.TelemetryReading;
import com.agritech.crop.repository.CropRepository;
import com.agritech.crop.repository.TelemetryReadingRepository;

@ExtendWith(MockitoExtension.class)
class CropMonitoringServiceTest {

    @Mock
    private CropRepository cropRepository;
    @Mock
    private TelemetryReadingRepository telemetryRepository;
    @Mock
    private AuthServiceClient authServiceClient;
    @Mock
    private IrrigationServiceClient irrigationServiceClient;
    @Mock
    private CropAlertEmailService emailService;

    private CropMonitoringService service;

    @BeforeEach
    void setUp() {
        service = new CropMonitoringService(
                cropRepository,
                telemetryRepository,
                new PestDiseaseRiskEngine(),
                authServiceClient,
                irrigationServiceClient,
                emailService);
    }

    @Test
    void criticalTelemetryTriggersFeignIrrigationAndFarmerEmailAlert() {
        Crop crop = new Crop();
        crop.setId(1L);
        crop.setFarmerId(7L);
        crop.setCropName("Hybrid Tomato");
        crop.setCropType("Tomato");
        crop.setFieldPlot("Plot B");

        FarmerProfileDto farmer = new FarmerProfileDto();
        farmer.setId(7L);
        farmer.setFullName("Anita Sharma");
        farmer.setEmail("anita@farm.com");

        AutoIrrigationResponseDto irrRes = new AutoIrrigationResponseDto();
        irrRes.setScheduleId(99L);
        irrRes.setMessage("Emergency drip irrigation activated.");

        when(cropRepository.findById(1L)).thenReturn(Optional.of(crop));
        when(cropRepository.save(any(Crop.class))).thenAnswer(inv -> inv.getArgument(0));
        when(authServiceClient.getFarmerById(7L)).thenReturn(farmer);
        when(irrigationServiceClient.triggerAutoIrrigation(any(AutoIrrigationRequestDto.class))).thenReturn(irrRes);
        when(emailService.sendCropAlertEmail(
                eq("anita@farm.com"), eq("Anita Sharma"), any(Crop.class),
                anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble(),
                eq(RiskLevel.CRITICAL), anyDouble(), anyString(), anyList(),
                eq(true), eq(99L), any())).thenReturn(true);
        when(telemetryRepository.save(any(TelemetryReading.class))).thenAnswer(inv -> {
            TelemetryReading r = inv.getArgument(0);
            r.setId(50L);
            return r;
        });

        TelemetryRequest req = new TelemetryRequest();
        req.setCropId(1L);
        req.setSoilMoisture(18.5);
        req.setTemperature(39.2);
        req.setHumidity(88.0);
        req.setSoilPh(5.2);
        req.setLeafWetness(85.0);

        TelemetryResponse res = service.processTelemetry(req);

        assertEquals(RiskLevel.CRITICAL, res.getRiskLevel());
        assertTrue(res.isAutoIrrigationTriggered());
        assertEquals(99L, res.getIrrigationScheduleId());
        assertTrue(res.isEmailAlertSent());
        assertEquals("anita@farm.com", res.getFarmerEmail());
        verify(irrigationServiceClient).triggerAutoIrrigation(any(AutoIrrigationRequestDto.class));
        verify(authServiceClient).getFarmerById(7L);
        verify(emailService).sendCropAlertEmail(
                eq("anita@farm.com"), anyString(), any(Crop.class),
                anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyDouble(),
                eq(RiskLevel.CRITICAL), anyDouble(), anyString(), anyList(),
                anyBoolean(), anyLong(), any());
    }
}
