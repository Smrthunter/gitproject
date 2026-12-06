package com.householdwater.monitor.service;

import com.householdwater.monitor.entity.Tank;
import com.householdwater.monitor.entity.WaterReading;
import com.householdwater.monitor.repository.TankRepository;
import com.householdwater.monitor.repository.WaterReadingRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class WaterPredictionService {

    private static final double SIMULATION_TIME_MULTIPLIER = 360.0;

    private final TankRepository tankRepository;
    private final WaterReadingRepository readingRepository;

    public WaterPredictionService(
            TankRepository tankRepository,
            WaterReadingRepository readingRepository) {
        this.tankRepository = tankRepository;
        this.readingRepository = readingRepository;
    }

    public Map<String, Object> predict(Long tankId) {

        Tank tank = tankRepository.findById(tankId)
                .orElseThrow(() -> new RuntimeException("Tank not found"));

        List<WaterReading> readings =
                readingRepository.findByTank_IdOrderByRecordedAtDesc(tankId);

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("tankId", tankId);
        result.put("tankName", tank.getTankName());
        result.put("currentVolumeLitres", tank.getCurrentVolumeLitres());
        result.put("waterPercentage", tank.getWaterPercentage());
        result.put("readingsUsed", readings.size());

        double consumedLitres = 0;
        double effectiveElapsedSeconds = 0;
        int intervalsUsed = 0;

        for (int i = 0; i < readings.size() - 1; i++) {

            WaterReading newer = readings.get(i);
            WaterReading older = readings.get(i + 1);

            // Only compare two consecutive simulator readings.
            // Manual test readings must not distort simulated consumption.
            boolean bothSimulated =
                    "IOT_SIMULATOR".equalsIgnoreCase(newer.getSource())
                    && "IOT_SIMULATOR".equalsIgnoreCase(older.getSource());

            if (!bothSimulated) {
                continue;
            }

            long intervalSeconds = Duration.between(
                    older.getRecordedAt(),
                    newer.getRecordedAt()
            ).getSeconds();

            if (intervalSeconds <= 0) {
                continue;
            }

            double decrease =
                    older.getVolumeLitres() - newer.getVolumeLitres();

            // Refill increases are not counted as consumption.
            if (decrease > 0) {
                consumedLitres += decrease;
            }

            effectiveElapsedSeconds +=
                    intervalSeconds * SIMULATION_TIME_MULTIPLIER;

            intervalsUsed++;
        }

        result.put("simulationIntervalsUsed", intervalsUsed);
        result.put("timeBasis", "ACCELERATED_IOT_SIMULATION");

        if (intervalsUsed == 0 || effectiveElapsedSeconds <= 0) {
            result.put("status", "INSUFFICIENT_DATA");
            result.put("message",
                    "At least two consecutive IoT simulator readings are required.");
            return result;
        }

        double elapsedDays = effectiveElapsedSeconds / 86400.0;
        double dailyConsumption = consumedLitres / elapsedDays;

        result.put("status", "CALCULATED");
        result.put("averageDailyConsumptionLitres",
                round(dailyConsumption));

        if (dailyConsumption <= 0) {
            result.put("daysRemaining", null);
            result.put("estimatedDepletionDate", null);
            result.put("shortageRisk", "UNKNOWN");
            result.put("message",
                    "No measurable water consumption detected in the simulator readings.");
            return result;
        }

        double daysRemaining =
                tank.getCurrentVolumeLitres() / dailyConsumption;

        LocalDateTime depletionDate = LocalDateTime.now()
                .plusSeconds((long) (daysRemaining * 86400));

        String risk = daysRemaining <= 1 ? "HIGH"
                : daysRemaining <= 3 ? "MEDIUM" : "LOW";

        result.put("daysRemaining", round(daysRemaining));
        result.put("estimatedDepletionDate", depletionDate);
        result.put("shortageRisk", risk);
        result.put("message",
                "Prediction uses consecutive IoT simulator readings and accelerated time. "
                + "Estimates are for demonstration purposes.");

        return result;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
