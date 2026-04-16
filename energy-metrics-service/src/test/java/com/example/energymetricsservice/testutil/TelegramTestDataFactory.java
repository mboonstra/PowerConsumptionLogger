package com.example.energymetricsservice.testutil;

import com.example.energymetricsservice.domain.model.Telegram;
import com.example.energymetricsservice.domain.model.TimedEnergyConsumption;

import java.time.Duration;
import java.time.LocalDateTime;

public final class TelegramTestDataFactory {

    private TelegramTestDataFactory() {
    }

    /**
     * Build a telegram with controllable cumulative meter values and per-phase power.
     */
    public static Telegram telegram(LocalDateTime timestamp,
                                    long energyDeliveredWh,
                                    long energyReturnedWh,
                                    long powerDeliveredW,
                                    long powerReturnedW) {
        Telegram t = new Telegram();
        t.setDeviceId("device-001");
        t.setTimestamp(timestamp);
        // Split half/half across tariffs
        t.setEnergyDeliveredTariff1(energyDeliveredWh / 2);
        t.setEnergyDeliveredTariff2(energyDeliveredWh - energyDeliveredWh / 2);
        t.setEnergyReturnedTariff1(energyReturnedWh / 2);
        t.setEnergyReturnedTariff2(energyReturnedWh - energyReturnedWh / 2);
        // Split power across 3 phases (remainder onto L1)
        long base = powerDeliveredW / 3;
        t.setPowerDeliveredL1(powerDeliveredW - 2 * base);
        t.setPowerDeliveredL2(base);
        t.setPowerDeliveredL3(base);
        long baseR = powerReturnedW / 3;
        t.setPowerReturnedL1(powerReturnedW - 2 * baseR);
        t.setPowerReturnedL2(baseR);
        t.setPowerReturnedL3(baseR);
        return t;
    }

    public static TimedEnergyConsumption sampleDomain(LocalDateTime start) {
        TimedEnergyConsumption d = new TimedEnergyConsumption();
        d.setStartTime(start);
        d.setEndTime(start.plusMinutes(1));
        d.setDuration(Duration.ofMinutes(1));
        d.setEnergyConsumed(25_000L);
        d.setEnergyProduced(5_000L);
        d.setNetEnergyConsumed(24_000L);
        d.setNetEnergySupplied(4_000L);
        d.setTelegramCount(6);
        return d;
    }
}
