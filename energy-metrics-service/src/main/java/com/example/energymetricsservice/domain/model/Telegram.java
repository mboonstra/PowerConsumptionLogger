package com.example.energymetricsservice.domain.model;

import java.time.LocalDateTime;

public class Telegram {
    private String deviceId;
    private LocalDateTime timestamp;
    private Long energyDeliveredTariff1;
    private Long energyDeliveredTariff2;
    private Long energyReturnedTariff1;
    private Long energyReturnedTariff2;
    private String electricityTariff;
    private Long powerDelivered;
    private Long powerReturned;
    private Integer electricityFailures;
    private Integer electricityLongFailures;
    private Double voltageL1;
    private Double voltageL2;
    private Double voltageL3;
    private Double currentL1;
    private Double currentL2;
    private Double currentL3;
    private Long powerDeliveredL1;
    private Long powerDeliveredL2;
    private Long powerDeliveredL3;
    private Long powerReturnedL1;
    private Long powerReturnedL2;
    private Long powerReturnedL3;

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Long getEnergyDeliveredTariff1() { return energyDeliveredTariff1; }
    public void setEnergyDeliveredTariff1(Long v) { this.energyDeliveredTariff1 = v; }

    public Long getEnergyDeliveredTariff2() { return energyDeliveredTariff2; }
    public void setEnergyDeliveredTariff2(Long v) { this.energyDeliveredTariff2 = v; }

    public Long getEnergyReturnedTariff1() { return energyReturnedTariff1; }
    public void setEnergyReturnedTariff1(Long v) { this.energyReturnedTariff1 = v; }

    public Long getEnergyReturnedTariff2() { return energyReturnedTariff2; }
    public void setEnergyReturnedTariff2(Long v) { this.energyReturnedTariff2 = v; }

    public String getElectricityTariff() { return electricityTariff; }
    public void setElectricityTariff(String v) { this.electricityTariff = v; }

    public Long getPowerDelivered() { return powerDelivered; }
    public void setPowerDelivered(Long v) { this.powerDelivered = v; }

    public Long getPowerReturned() { return powerReturned; }
    public void setPowerReturned(Long v) { this.powerReturned = v; }

    public Integer getElectricityFailures() { return electricityFailures; }
    public void setElectricityFailures(Integer v) { this.electricityFailures = v; }

    public Integer getElectricityLongFailures() { return electricityLongFailures; }
    public void setElectricityLongFailures(Integer v) { this.electricityLongFailures = v; }

    public Double getVoltageL1() { return voltageL1; }
    public void setVoltageL1(Double v) { this.voltageL1 = v; }

    public Double getVoltageL2() { return voltageL2; }
    public void setVoltageL2(Double v) { this.voltageL2 = v; }

    public Double getVoltageL3() { return voltageL3; }
    public void setVoltageL3(Double v) { this.voltageL3 = v; }

    public Double getCurrentL1() { return currentL1; }
    public void setCurrentL1(Double v) { this.currentL1 = v; }

    public Double getCurrentL2() { return currentL2; }
    public void setCurrentL2(Double v) { this.currentL2 = v; }

    public Double getCurrentL3() { return currentL3; }
    public void setCurrentL3(Double v) { this.currentL3 = v; }

    public Long getPowerDeliveredL1() { return powerDeliveredL1; }
    public void setPowerDeliveredL1(Long v) { this.powerDeliveredL1 = v; }

    public Long getPowerDeliveredL2() { return powerDeliveredL2; }
    public void setPowerDeliveredL2(Long v) { this.powerDeliveredL2 = v; }

    public Long getPowerDeliveredL3() { return powerDeliveredL3; }
    public void setPowerDeliveredL3(Long v) { this.powerDeliveredL3 = v; }

    public Long getPowerReturnedL1() { return powerReturnedL1; }
    public void setPowerReturnedL1(Long v) { this.powerReturnedL1 = v; }

    public Long getPowerReturnedL2() { return powerReturnedL2; }
    public void setPowerReturnedL2(Long v) { this.powerReturnedL2 = v; }

    public Long getPowerReturnedL3() { return powerReturnedL3; }
    public void setPowerReturnedL3(Long v) { this.powerReturnedL3 = v; }
}
