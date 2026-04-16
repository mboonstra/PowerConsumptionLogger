package com.example.powerconsumption.common;

import java.time.LocalDateTime;

/**
 * DTO representing energy consumption/production over a time window.
 * All energy fields are in milliwatt-hours (mWh).
 *
 * Duration is stored as seconds (Long) for easy JSON serialization.
 */
public class TimedEnergyConsumptionResponse {
    /** Database ID - nullable, only present when persisted */
    private Long id;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    /** Duration in seconds for JSON-friendly serialization */
    private Long durationSeconds;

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

    public TimedEnergyConsumptionResponse() {
    }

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
