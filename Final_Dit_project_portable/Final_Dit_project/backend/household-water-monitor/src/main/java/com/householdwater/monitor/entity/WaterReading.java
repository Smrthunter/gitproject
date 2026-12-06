package com.householdwater.monitor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "water_readings")
public class WaterReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tank_id", nullable = false)
    private Tank tank;

    private double waterLevelCm;
    private double volumeLitres;
    private double waterPercentage;
    private String source;
    private LocalDateTime recordedAt;

    public WaterReading() {}

    @PrePersist
    public void onCreate() {
        recordedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Tank getTank() { return tank; }
    public void setTank(Tank tank) { this.tank = tank; }
    public double getWaterLevelCm() { return waterLevelCm; }
    public void setWaterLevelCm(double waterLevelCm) { this.waterLevelCm = waterLevelCm; }
    public double getVolumeLitres() { return volumeLitres; }
    public void setVolumeLitres(double volumeLitres) { this.volumeLitres = volumeLitres; }
    public double getWaterPercentage() { return waterPercentage; }
    public void setWaterPercentage(double waterPercentage) { this.waterPercentage = waterPercentage; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
}
