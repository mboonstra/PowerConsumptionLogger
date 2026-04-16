package com.example.powerconsumption.domain.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Represents energy consumption/production over a time window.
 * All energy fields are in milliwatt-hours (mWh).
 */
public class TimedPowerConsumption {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Duration duration;

    /** Estimated energy consumed by integrating instantaneous power readings (mWh) */
    private Long energyConsumed;

    /** Estimated energy produced by integrating instantaneous power readings (mWh) */
    private Long energyProduced;

    /** Net energy consumed from grid, from meter readings delta (mWh) */
    private Long netEnergyConsumed;

    /** Net energy supplied to grid, from meter readings delta (mWh) */
    private Long netEnergySupplied;

    /** Number of telegrams used in calculation (indicator of data quality) */
    private Integer telegramCount;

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

    public Duration getDuration() {
        return duration;
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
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

    @Override
    public String toString() {
        return "TimedPowerConsumption{" +
                "startTime=" + startTime +
                ", endTime=" + endTime +
                ", duration=" + duration +
                ", energyConsumed=" + energyConsumed + " mWh" +
                ", energyProduced=" + energyProduced + " mWh" +
                ", netEnergyConsumed=" + netEnergyConsumed + " mWh" +
                ", netEnergySupplied=" + netEnergySupplied + " mWh" +
                ", telegramCount=" + telegramCount +
                '}';
    }
}