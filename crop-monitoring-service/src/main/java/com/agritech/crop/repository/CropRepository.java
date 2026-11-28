package com.agritech.crop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agritech.crop.entity.Crop;

public interface CropRepository extends JpaRepository<Crop, Long> {

    List<Crop> findByFarmerId(Long farmerId);
}
