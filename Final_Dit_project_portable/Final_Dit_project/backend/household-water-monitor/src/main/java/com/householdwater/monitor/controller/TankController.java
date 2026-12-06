package com.householdwater.monitor.controller;

import com.householdwater.monitor.entity.Tank;
import com.householdwater.monitor.service.TankService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tanks")
@CrossOrigin(origins = "*")
public class TankController {

    private final TankService tankService;

    public TankController(TankService tankService) {
        this.tankService = tankService;
    }

    @GetMapping
    public List<Tank> getAllTanks() {
        return tankService.getAllTanks();
    }

    @GetMapping("/{id}")
    public Tank getTankById(@PathVariable Long id) {
        return tankService.getTankById(id);
    }

    @PostMapping
    public Tank createTank(@RequestBody Tank tank) {
        return tankService.createTank(tank);
    }

    @PutMapping("/{id}")
    public Tank updateTank(@PathVariable Long id, @RequestBody Tank tank) {
        return tankService.updateTank(id, tank);
    }

    @DeleteMapping("/{id}")
    public String deleteTank(@PathVariable Long id) {
        tankService.deleteTank(id);
        return "Tank deleted successfully";
    }
}
