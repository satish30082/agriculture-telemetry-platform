package com.agritech.crop.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agritech.crop.entity.TelemetryReading;

public interface TelemetryReadingRepository extends JpaRepository<TelemetryReading, Long> {

    List<TelemetryReading> findByCropIdOrderByRecordedAtDesc(Long cropId);

    Optional<TelemetryReading> findTopByCropIdOrderByRecordedAtDesc(Long cropId);
}
