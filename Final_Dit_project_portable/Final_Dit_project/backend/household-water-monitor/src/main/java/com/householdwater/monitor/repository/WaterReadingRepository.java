package com.householdwater.monitor.repository;

import com.householdwater.monitor.entity.WaterReading;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WaterReadingRepository extends JpaRepository<WaterReading, Long> {
    List<WaterReading> findByTank_IdOrderByRecordedAtDesc(Long tankId);
}
