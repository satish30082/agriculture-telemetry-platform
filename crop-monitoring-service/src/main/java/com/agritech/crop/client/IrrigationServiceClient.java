package com.agritech.crop.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.agritech.crop.dto.AutoIrrigationRequestDto;
import com.agritech.crop.dto.AutoIrrigationResponseDto;

@FeignClient(name = "irrigation-service")
public interface IrrigationServiceClient {

    @PostMapping("/api/irrigation/internal/auto-schedule")
    AutoIrrigationResponseDto triggerAutoIrrigation(@RequestBody AutoIrrigationRequestDto request);
}
