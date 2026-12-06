package com.householdwater.monitor.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tanks")
public class Tank {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tankName;
    private String shape;

    private double heightCm;
    private double diameterCm;
    private double lengthCm;
    private double widthCm;

    private double currentLevelCm;
    private double capacityLitres;
    private double currentVolumeLitres;
    private double waterPercentage;

    public Tank() {}

    public Long getId() { return id; }

    public String getTankName() { return tankName; }
    public void setTankName(String tankName) { this.tankName = tankName; }

    public String getShape() { return shape; }
    public void setShape(String shape) { this.shape = shape; }

    public double getHeightCm() { return heightCm; }
    public void setHeightCm(double heightCm) { this.heightCm = heightCm; }

    public double getDiameterCm() { return diameterCm; }
    public void setDiameterCm(double diameterCm) { this.diameterCm = diameterCm; }

    public double getLengthCm() { return lengthCm; }
    public void setLengthCm(double lengthCm) { this.lengthCm = lengthCm; }

    public double getWidthCm() { return widthCm; }
    public void setWidthCm(double widthCm) { this.widthCm = widthCm; }

    public double getCurrentLevelCm() { return currentLevelCm; }
    public void setCurrentLevelCm(double currentLevelCm) { this.currentLevelCm = currentLevelCm; }

    public double getCapacityLitres() { return capacityLitres; }
    public void setCapacityLitres(double capacityLitres) { this.capacityLitres = capacityLitres; }

    public double getCurrentVolumeLitres() { return currentVolumeLitres; }
    public void setCurrentVolumeLitres(double currentVolumeLitres) { this.currentVolumeLitres = currentVolumeLitres; }

    public double getWaterPercentage() { return waterPercentage; }
    public void setWaterPercentage(double waterPercentage) { this.waterPercentage = waterPercentage; }
}
