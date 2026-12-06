package com.householdwater.monitor.service;

import com.householdwater.monitor.entity.Tank;
import com.householdwater.monitor.entity.WaterReading;
import com.householdwater.monitor.repository.TankRepository;
import com.householdwater.monitor.repository.WaterReadingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WaterReadingService {

    private final TankRepository tankRepository;
    private final WaterReadingRepository readingRepository;
    private final NotificationService notificationService;

    public WaterReadingService(TankRepository tankRepository,
                               WaterReadingRepository readingRepository,
                               NotificationService notificationService) {
        this.tankRepository = tankRepository;
        this.readingRepository = readingRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public WaterReading recordReading(Long tankId, double level, String source) {
        Tank tank = tankRepository.findById(tankId)
                .orElseThrow(() -> new RuntimeException("Tank not found"));

        if (level < 0 || level > tank.getHeightCm()) {
            throw new IllegalArgumentException("Invalid water level");
        }

        double percentage = (level / tank.getHeightCm()) * 100.0;
        double volume = tank.getCapacityLitres() * percentage / 100.0;

        tank.setCurrentLevelCm(level);
        tank.setCurrentVolumeLitres(volume);
        tank.setWaterPercentage(percentage);
        tankRepository.save(tank);

        notificationService.checkWaterLevel(tank);

        WaterReading reading = new WaterReading();
        reading.setTank(tank);
        reading.setWaterLevelCm(level);
        reading.setVolumeLitres(volume);
        reading.setWaterPercentage(percentage);
        reading.setSource(source == null || source.isBlank()
                ? "MANUAL" : source.toUpperCase());

        return readingRepository.save(reading);
    }

    public List<WaterReading> getTankReadings(Long tankId) {
        return readingRepository.findByTank_IdOrderByRecordedAtDesc(tankId);
    }
}
