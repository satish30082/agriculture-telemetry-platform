package com.agritech.irrigation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.agritech.irrigation.dto.AutoIrrigationRequest;
import com.agritech.irrigation.dto.AutoIrrigationResponse;
import com.agritech.irrigation.entity.IrrigationSchedule;
import com.agritech.irrigation.entity.ScheduleStatus;
import com.agritech.irrigation.entity.TriggerSource;
import com.agritech.irrigation.repository.IrrigationScheduleRepository;
import com.agritech.irrigation.repository.WaterUsageLogRepository;

@ExtendWith(MockitoExtension.class)
class IrrigationServiceTest {

    @Mock
    private IrrigationScheduleRepository scheduleRepository;
    @Mock
    private WaterUsageLogRepository waterUsageLogRepository;

    private IrrigationService service;

    @BeforeEach
    void setUp() {
        service = new IrrigationService(scheduleRepository, waterUsageLogRepository);
    }

    @Test
    void createAutoScheduleCalculatesVolumeAndSetsDroughtSource() {
        when(scheduleRepository.save(any(IrrigationSchedule.class))).thenAnswer(inv -> {
            IrrigationSchedule s = inv.getArgument(0);
            s.setId(15L);
            return s;
        });

        AutoIrrigationRequest req = new AutoIrrigationRequest();
        req.setCropId(3L);
        req.setFarmerId(1L);
        req.setCropName("Hybrid Tomato");
        req.setFieldPlot("Plot B");
        req.setSoilMoisture(18.5);
        req.setTemperature(39.0);
        req.setRiskLevel("CRITICAL");

        AutoIrrigationResponse res = service.createAutoSchedule(req);

        assertEquals(15L, res.getScheduleId());
        assertEquals(ScheduleStatus.ACTIVE.name(), res.getStatus());
        assertEquals(TriggerSource.AUTO_DROUGHT.name(), res.getTriggerSource());
        assertTrue(res.getWaterVolumeLiters() > 500.0);
        assertTrue(res.getDurationMinutes() >= 15);
    }
}
