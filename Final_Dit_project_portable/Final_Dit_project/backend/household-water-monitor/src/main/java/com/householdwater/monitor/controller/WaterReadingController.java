package com.householdwater.monitor.controller;

import com.householdwater.monitor.entity.WaterReading;
import com.householdwater.monitor.service.WaterReadingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/readings")
@CrossOrigin(origins = "*")
public class WaterReadingController {

    private final WaterReadingService readingService;

    public WaterReadingController(WaterReadingService readingService) {
        this.readingService = readingService;
    }

    @PostMapping
    public WaterReading recordReading(@RequestBody Map<String, Object> request) {
        Long tankId = Long.valueOf(request.get("tankId").toString());
        double level = Double.parseDouble(request.get("waterLevelCm").toString());
        String source = request.get("source") == null
                ? "MANUAL" : request.get("source").toString();

        return readingService.recordReading(tankId, level, source);
    }

    @GetMapping("/tank/{tankId}")
    public List<WaterReading> getTankReadings(@PathVariable Long tankId) {
        return readingService.getTankReadings(tankId);
    }
}
