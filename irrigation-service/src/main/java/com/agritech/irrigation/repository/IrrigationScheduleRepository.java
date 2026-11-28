package com.agritech.irrigation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agritech.irrigation.entity.IrrigationSchedule;

public interface IrrigationScheduleRepository extends JpaRepository<IrrigationSchedule, Long> {

    List<IrrigationSchedule> findAllByOrderByCreatedAtDesc();

    List<IrrigationSchedule> findByCropIdOrderByCreatedAtDesc(Long cropId);

    List<IrrigationSchedule> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);
}
