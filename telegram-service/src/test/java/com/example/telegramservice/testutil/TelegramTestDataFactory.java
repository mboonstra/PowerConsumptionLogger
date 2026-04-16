package com.example.telegramservice.testutil;

import com.example.powerconsumption.common.TelegramResponse;
import com.example.telegramservice.database.model.TelegramEntity;
import com.example.telegramservice.domain.model.Telegram;

import java.time.LocalDateTime;

public final class TelegramTestDataFactory {

    private static final LocalDateTime DEFAULT_TIMESTAMP = LocalDateTime.of(2025, 1, 15, 10, 30, 0);

    private TelegramTestDataFactory() {
    }

    public static TelegramResponse createTelegramResponse() {
        return createTelegramResponse(DEFAULT_TIMESTAMP);
    }

    public static TelegramResponse createTelegramResponse(LocalDateTime timestamp) {
        TelegramResponse response = new TelegramResponse();
        response.setDeviceId("device-001");
        response.setTimestamp(timestamp);
        response.setEnergyDeliveredTariff1(100000L);
        response.setEnergyDeliveredTariff2(200000L);
        response.setEnergyReturnedTariff1(50000L);
        response.setEnergyReturnedTariff2(60000L);
        response.setElectricityTariff("0002");
        response.setPowerDelivered(1500L);
        response.setPowerReturned(300L);
        response.setElectricityFailures(2);
        response.setElectricityLongFailures(1);
        response.setVoltageL1(230.0);
        response.setVoltageL2(231.0);
        response.setVoltageL3(229.0);
        response.setCurrentL1(5.0);
        response.setCurrentL2(3.0);
        response.setCurrentL3(4.0);
        response.setPowerDeliveredL1(500L);
        response.setPowerDeliveredL2(400L);
        response.setPowerDeliveredL3(600L);
        response.setPowerReturnedL1(100L);
        response.setPowerReturnedL2(100L);
        response.setPowerReturnedL3(100L);
        return response;
    }

    public static Telegram createTelegram() {
        return createTelegram(DEFAULT_TIMESTAMP);
    }

    public static Telegram createTelegram(LocalDateTime timestamp) {
        Telegram telegram = new Telegram();
        telegram.setDeviceId("device-001");
        telegram.setTimestamp(timestamp);
        telegram.setEnergyDeliveredTariff1(100000L);
        telegram.setEnergyDeliveredTariff2(200000L);
        telegram.setEnergyReturnedTariff1(50000L);
        telegram.setEnergyReturnedTariff2(60000L);
        telegram.setElectricityTariff("0002");
        telegram.setPowerDelivered(1500L);
        telegram.setPowerReturned(300L);
        telegram.setElectricityFailures(2);
        telegram.setElectricityLongFailures(1);
        telegram.setVoltageL1(230.0);
        telegram.setVoltageL2(231.0);
        telegram.setVoltageL3(229.0);
        telegram.setCurrentL1(5.0);
        telegram.setCurrentL2(3.0);
        telegram.setCurrentL3(4.0);
        telegram.setPowerDeliveredL1(500L);
        telegram.setPowerDeliveredL2(400L);
        telegram.setPowerDeliveredL3(600L);
        telegram.setPowerReturnedL1(100L);
        telegram.setPowerReturnedL2(100L);
        telegram.setPowerReturnedL3(100L);
        return telegram;
    }

    public static TelegramEntity createTelegramEntity() {
        return createTelegramEntity(DEFAULT_TIMESTAMP);
    }

    public static TelegramEntity createTelegramEntity(LocalDateTime timestamp) {
        TelegramEntity entity = new TelegramEntity();
        entity.setDeviceId("device-001");
        entity.setTimestamp(timestamp);
        entity.setEnergyDeliveredTariff1(100000L);
        entity.setEnergyDeliveredTariff2(200000L);
        entity.setEnergyReturnedTariff1(50000L);
        entity.setEnergyReturnedTariff2(60000L);
        entity.setElectricityTariff("0002");
        entity.setPowerDelivered(1500L);
        entity.setPowerReturned(300L);
        entity.setElectricityFailures(2);
        entity.setElectricityLongFailures(1);
        entity.setVoltageL1(230.0);
        entity.setVoltageL2(231.0);
        entity.setVoltageL3(229.0);
        entity.setCurrentL1(5.0);
        entity.setCurrentL2(3.0);
        entity.setCurrentL3(4.0);
        entity.setPowerDeliveredL1(500L);
        entity.setPowerDeliveredL2(400L);
        entity.setPowerDeliveredL3(600L);
        entity.setPowerReturnedL1(100L);
        entity.setPowerReturnedL2(100L);
        entity.setPowerReturnedL3(100L);
        return entity;
    }
}
