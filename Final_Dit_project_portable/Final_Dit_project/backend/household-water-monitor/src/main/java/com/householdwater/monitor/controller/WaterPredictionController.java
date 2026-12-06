package com.householdwater.monitor.controller;

import com.householdwater.monitor.service.WaterPredictionService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/predictions")
@CrossOrigin(origins = "*")
public class WaterPredictionController {

    private final WaterPredictionService predictionService;

    public WaterPredictionController(WaterPredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @GetMapping("/tank/{tankId}")
    public Map<String, Object> predict(@PathVariable Long tankId) {
        return predictionService.predict(tankId);
    }
}
