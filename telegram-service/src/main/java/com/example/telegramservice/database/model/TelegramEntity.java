package com.example.telegramservice.database.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "telegram")
public class TelegramEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String deviceId;

    @Column
    private LocalDateTime timestamp;

    @Column
    private Long energyDeliveredTariff1;

    @Column
    private Long energyDeliveredTariff2;

    @Column
    private Long energyReturnedTariff1;

    @Column
    private Long energyReturnedTariff2;

    @Column
    private String electricityTariff;

    @Column
    private Long powerDelivered;

    @Column
    private Long powerReturned;

    @Column
    private Integer electricityFailures;

    @Column
    private Integer electricityLongFailures;

    @Column
    private Double voltageL1;

    @Column
    private Double voltageL2;

    @Column
    private Double voltageL3;

    @Column
    private Double currentL1;

    @Column
    private Double currentL2;

    @Column
    private Double currentL3;

    @Column
    private Long powerDeliveredL1;

    @Column
    private Long powerDeliveredL2;

    @Column
    private Long powerDeliveredL3;

    @Column
    private Long powerReturnedL1;

    @Column
    private Long powerReturnedL2;

    @Column
    private Long powerReturnedL3;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Long getEnergyDeliveredTariff1() {
        return energyDeliveredTariff1;
    }

    public void setEnergyDeliveredTariff1(Long energyDeliveredTariff1) {
        this.energyDeliveredTariff1 = energyDeliveredTariff1;
    }

    public Long getEnergyDeliveredTariff2() {
        return energyDeliveredTariff2;
    }

    public void setEnergyDeliveredTariff2(Long energyDeliveredTariff2) {
        this.energyDeliveredTariff2 = energyDeliveredTariff2;
    }

    public Long getEnergyReturnedTariff1() {
        return energyReturnedTariff1;
    }

    public void setEnergyReturnedTariff1(Long energyReturnedTariff1) {
        this.energyReturnedTariff1 = energyReturnedTariff1;
    }

    public Long getEnergyReturnedTariff2() {
        return energyReturnedTariff2;
    }

    public void setEnergyReturnedTariff2(Long energyReturnedTariff2) {
        this.energyReturnedTariff2 = energyReturnedTariff2;
    }

    public String getElectricityTariff() {
        return electricityTariff;
    }

    public void setElectricityTariff(String electricityTariff) {
        this.electricityTariff = electricityTariff;
    }

    public Long getPowerDelivered() {
        return powerDelivered;
    }

    public void setPowerDelivered(Long powerDelivered) {
        this.powerDelivered = powerDelivered;
    }

    public Long getPowerReturned() {
        return powerReturned;
    }

    public void setPowerReturned(Long powerReturned) {
        this.powerReturned = powerReturned;
    }

    public Integer getElectricityFailures() {
        return electricityFailures;
    }

    public void setElectricityFailures(Integer electricityFailures) {
        this.electricityFailures = electricityFailures;
    }

    public Integer getElectricityLongFailures() {
        return electricityLongFailures;
    }

    public void setElectricityLongFailures(Integer electricityLongFailures) {
        this.electricityLongFailures = electricityLongFailures;
    }

    public Double getVoltageL1() {
        return voltageL1;
    }

    public void setVoltageL1(Double voltageL1) {
        this.voltageL1 = voltageL1;
    }

    public Double getVoltageL2() {
        return voltageL2;
    }

    public void setVoltageL2(Double voltageL2) {
        this.voltageL2 = voltageL2;
    }

    public Double getVoltageL3() {
        return voltageL3;
    }

    public void setVoltageL3(Double voltageL3) {
        this.voltageL3 = voltageL3;
    }

    public Double getCurrentL1() {
        return currentL1;
    }

    public void setCurrentL1(Double currentL1) {
        this.currentL1 = currentL1;
    }

    public Double getCurrentL2() {
        return currentL2;
    }

    public void setCurrentL2(Double currentL2) {
        this.currentL2 = currentL2;
    }

    public Double getCurrentL3() {
        return currentL3;
    }

    public void setCurrentL3(Double currentL3) {
        this.currentL3 = currentL3;
    }

    public Long getPowerDeliveredL1() {
        return powerDeliveredL1;
    }

    public void setPowerDeliveredL1(Long powerDeliveredL1) {
        this.powerDeliveredL1 = powerDeliveredL1;
    }

    public Long getPowerDeliveredL2() {
        return powerDeliveredL2;
    }

    public void setPowerDeliveredL2(Long powerDeliveredL2) {
        this.powerDeliveredL2 = powerDeliveredL2;
    }

    public Long getPowerDeliveredL3() {
        return powerDeliveredL3;
    }

    public void setPowerDeliveredL3(Long powerDeliveredL3) {
        this.powerDeliveredL3 = powerDeliveredL3;
    }

    public Long getPowerReturnedL1() {
        return powerReturnedL1;
    }

    public void setPowerReturnedL1(Long powerReturnedL1) {
        this.powerReturnedL1 = powerReturnedL1;
    }

    public Long getPowerReturnedL2() {
        return powerReturnedL2;
    }

    public void setPowerReturnedL2(Long powerReturnedL2) {
        this.powerReturnedL2 = powerReturnedL2;
    }

    public Long getPowerReturnedL3() {
        return powerReturnedL3;
    }

    public void setPowerReturnedL3(Long powerReturnedL3) {
        this.powerReturnedL3 = powerReturnedL3;
    }
}
