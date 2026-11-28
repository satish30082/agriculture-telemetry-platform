package com.agritech.irrigation.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "crop-monitoring-service")
public interface CropServiceClient {

    @GetMapping("/api/crops/{cropId}")
    Map<String, Object> getCropById(@PathVariable("cropId") Long cropId);
}
