package com.example.energymetricsservice.domain.service;

import com.example.energymetricsservice.domain.model.Telegram;
import com.example.energymetricsservice.domain.model.TimedEnergyConsumption;
import com.example.energymetricsservice.domain.port.TelegramQueryPort;
import com.example.energymetricsservice.domain.port.TimedEnergyConsumptionApiPort;
import com.example.energymetricsservice.domain.port.TimedEnergyConsumptionPersistencePort;
import com.example.energymetricsservice.mapper.DomainToDtoMapper;
import com.example.powerconsumption.common.TimedEnergyConsumptionResponse;
import com.example.powerconsumption.common.TimeRangeRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TimedEnergyConsumptionDomainService implements TimedEnergyConsumptionApiPort {

    private static final Logger logger = LoggerFactory.getLogger(TimedEnergyConsumptionDomainService.class);

    private final TelegramQueryPort telegramQueryPort;
    private final TimedEnergyConsumptionPersistencePort persistencePort;
    private final EnergyCalculator calculator;
    private final DomainToDtoMapper domainToDtoMapper;

    public TimedEnergyConsumptionDomainService(
            TelegramQueryPort telegramQueryPort,
            TimedEnergyConsumptionPersistencePort persistencePort,
            EnergyCalculator calculator,
            DomainToDtoMapper domainToDtoMapper) {
        this.telegramQueryPort = telegramQueryPort;
        this.persistencePort = persistencePort;
        this.calculator = calculator;
        this.domainToDtoMapper = domainToDtoMapper;
    }

    @Override
    public TimedEnergyConsumptionResponse calculateAndPersist(TimeRangeRequest request) {
        TimedEnergyConsumption result = calculate(request.getFrom(), request.getTo());
        TimedEnergyConsumption stored = persistencePort.store(result);
        logger.info("Calculated and persisted TimedEnergyConsumption for window {}-{}: {}",
                request.getFrom(), request.getTo(), stored);
        return domainToDtoMapper.toDto(stored);
    }

    @Override
    public TimedEnergyConsumptionResponse calculateOnDemand(TimeRangeRequest request) {
        TimedEnergyConsumption result = calculate(request.getFrom(), request.getTo());
        logger.info("Calculated on-demand TimedEnergyConsumption for window {}-{}: {}",
                request.getFrom(), request.getTo(), result);
        return domainToDtoMapper.toDto(result);
    }

    @Override
    public List<TimedEnergyConsumptionResponse> getStored(LocalDateTime from, LocalDateTime to, Duration interval) {
        return persistencePort.findByStartTimeBetween(from, to, interval).stream()
                .map(domainToDtoMapper::toDto)
                .toList();
    }

    private TimedEnergyConsumption calculate(LocalDateTime from, LocalDateTime to) {
        Optional<Telegram> beforeStart = telegramQueryPort.getLastBeforeTimestamp(from);
        Optional<Telegram> afterEnd = telegramQueryPort.getFirstAfterTimestamp(to);

        if (beforeStart.isEmpty() || afterEnd.isEmpty()) {
            throw new InsufficientTelegramDataException(
                    "Cannot calculate window " + from + " - " + to + ": missing boundary telegrams");
        }

        List<Telegram> telegramsBetween = telegramQueryPort.getTelegramsBetweenTimestamps(from, to);
        return calculator.calculateWindow(from, to, beforeStart.get(), afterEnd.get(), telegramsBetween);
    }
}
