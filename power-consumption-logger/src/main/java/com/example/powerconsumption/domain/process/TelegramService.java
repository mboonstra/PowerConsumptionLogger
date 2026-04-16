package com.example.powerconsumption.domain.process;

import com.example.powerconsumption.domain.db.TelegramPersistencePort;
import com.example.powerconsumption.domain.model.Telegram;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TelegramService {

    private static final Logger logger = LoggerFactory.getLogger(TelegramService.class);

    private final TelegramPersistencePort telegramPersistencePort;
    private final TimedPowerConsumptionService timedPowerConsumptionService;

    public TelegramService(
            TelegramPersistencePort telegramPersistencePort,
            TimedPowerConsumptionService timedPowerConsumptionService) {
        this.telegramPersistencePort = telegramPersistencePort;
        this.timedPowerConsumptionService = timedPowerConsumptionService;
    }

    public void process(Telegram telegram) {
        logger.debug("Processing telegram: {}", telegram);
        logger.info("{} | Power delivered: {} W, power returned: {} W",
                telegram.getTimestamp(),
                telegram.getPowerDelivered(),
                telegram.getPowerReturned());

        telegramPersistencePort.storeTelegram(telegram);
        logger.debug("Telegram persisted successfully");

        // Notify TimedPowerConsumptionService to check if any windows can be closed
//        timedPowerConsumptionService.onTelegramPersisted(telegram);
    }
}