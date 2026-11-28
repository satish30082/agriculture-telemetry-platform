package com.agritech.crop.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.agritech.crop.dto.FarmerProfileDto;

@FeignClient(name = "auth-service")
public interface AuthServiceClient {

    @GetMapping("/api/auth/users/{id}")
    FarmerProfileDto getFarmerById(@PathVariable("id") Long id);
}
