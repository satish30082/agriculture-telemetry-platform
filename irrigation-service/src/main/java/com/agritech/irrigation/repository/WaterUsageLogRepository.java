package com.agritech.irrigation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agritech.irrigation.entity.WaterUsageLog;

public interface WaterUsageLogRepository extends JpaRepository<WaterUsageLog, Long> {

    List<WaterUsageLog> findByCropIdOrderByLoggedAtDesc(Long cropId);
}
