package com.example.powerconsumption.database.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "timed_power_consumption")
public class TimedPowerConsumptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private Long durationSeconds;

    @Column
    private Long energyConsumed;

    @Column
    private Long energyProduced;

    @Column
    private Long netEnergyConsumed;

    @Column
    private Long netEnergySupplied;

    @Column
    private Integer telegramCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Long getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Long durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public Long getEnergyConsumed() {
        return energyConsumed;
    }

    public void setEnergyConsumed(Long energyConsumed) {
        this.energyConsumed = energyConsumed;
    }

    public Long getEnergyProduced() {
        return energyProduced;
    }

    public void setEnergyProduced(Long energyProduced) {
        this.energyProduced = energyProduced;
    }

    public Long getNetEnergyConsumed() {
        return netEnergyConsumed;
    }

    public void setNetEnergyConsumed(Long netEnergyConsumed) {
        this.netEnergyConsumed = netEnergyConsumed;
    }

    public Long getNetEnergySupplied() {
        return netEnergySupplied;
    }

    public void setNetEnergySupplied(Long netEnergySupplied) {
        this.netEnergySupplied = netEnergySupplied;
    }

    public Integer getTelegramCount() {
        return telegramCount;
    }

    public void setTelegramCount(Integer telegramCount) {
        this.telegramCount = telegramCount;
    }
}