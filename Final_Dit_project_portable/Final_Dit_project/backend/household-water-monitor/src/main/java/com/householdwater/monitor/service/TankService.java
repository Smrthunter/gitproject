package com.householdwater.monitor.service;

import com.householdwater.monitor.entity.Tank;
import com.householdwater.monitor.repository.TankRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TankService {

    private final TankRepository tankRepository;

    public TankService(TankRepository tankRepository) {
        this.tankRepository = tankRepository;
    }

    public List<Tank> getAllTanks() {
        return tankRepository.findAll();
    }

    public Tank getTankById(Long id) {
        return tankRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tank not found"));
    }

    public Tank createTank(Tank tank) {
        calculateTankValues(tank);
        return tankRepository.save(tank);
    }

    public Tank updateTank(Long id, Tank updatedTank) {
        Tank existing = getTankById(id);

        existing.setTankName(updatedTank.getTankName());
        existing.setShape(updatedTank.getShape());
        existing.setHeightCm(updatedTank.getHeightCm());
        existing.setDiameterCm(updatedTank.getDiameterCm());
        existing.setLengthCm(updatedTank.getLengthCm());
        existing.setWidthCm(updatedTank.getWidthCm());
        existing.setCurrentLevelCm(updatedTank.getCurrentLevelCm());

        calculateTankValues(existing);
        return tankRepository.save(existing);
    }

    public void deleteTank(Long id) {
        tankRepository.delete(getTankById(id));
    }

    private void calculateTankValues(Tank tank) {
        if (tank.getTankName() == null || tank.getTankName().isBlank()) {
            throw new IllegalArgumentException("Tank name is required");
        }

        if (tank.getHeightCm() <= 0) {
            throw new IllegalArgumentException("Tank height must be positive");
        }

        if (tank.getCurrentLevelCm() < 0 ||
                tank.getCurrentLevelCm() > tank.getHeightCm()) {
            throw new IllegalArgumentException(
                    "Water level must be between zero and tank height");
        }

        String shape = tank.getShape() == null
                ? "" : tank.getShape().trim().toUpperCase();

        double capacity;

        if (shape.equals("CYLINDRICAL")) {
            if (tank.getDiameterCm() <= 0) {
                throw new IllegalArgumentException("Diameter must be positive");
            }

            double radius = tank.getDiameterCm() / 2.0;
            capacity = Math.PI * radius * radius * tank.getHeightCm() / 1000.0;

        } else if (shape.equals("RECTANGULAR")) {
            if (tank.getLengthCm() <= 0 || tank.getWidthCm() <= 0) {
                throw new IllegalArgumentException(
                        "Length and width must be positive");
            }

            capacity = tank.getLengthCm() * tank.getWidthCm()
                    * tank.getHeightCm() / 1000.0;

        } else {
            throw new IllegalArgumentException(
                    "Shape must be CYLINDRICAL or RECTANGULAR");
        }

        double volume = capacity
                * (tank.getCurrentLevelCm() / tank.getHeightCm());

        tank.setShape(shape);
        tank.setCapacityLitres(capacity);
        tank.setCurrentVolumeLitres(volume);
        tank.setWaterPercentage(
                (tank.getCurrentLevelCm() / tank.getHeightCm()) * 100.0);
    }
}
