package com.example.telegramservice.domain.service;

import com.example.powerconsumption.common.TelegramResponse;
import com.example.telegramservice.domain.model.Telegram;
import com.example.telegramservice.domain.port.TelegramApiPort;
import com.example.telegramservice.domain.port.TelegramPersistencePort;
import com.example.telegramservice.mapper.DomainToDtoMapper;
import com.example.telegramservice.mapper.DtoToDomainMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TelegramDomainService implements TelegramApiPort {

    private static final Logger log = LoggerFactory.getLogger(TelegramDomainService.class);
    private final TelegramPersistencePort persistencePort;
    private final DtoToDomainMapper dtoToDomainMapper;
    private final DomainToDtoMapper domainToDtoMapper;

    public TelegramDomainService(TelegramPersistencePort persistencePort,
                                  DtoToDomainMapper dtoToDomainMapper,
                                  DomainToDtoMapper domainToDtoMapper) {
        this.persistencePort = persistencePort;
        this.dtoToDomainMapper = dtoToDomainMapper;
        this.domainToDtoMapper = domainToDtoMapper;
    }

    @Override
    public void storeTelegram(TelegramResponse telegram) {
        Telegram domainTelegram = dtoToDomainMapper.dtoToDomain(telegram);
        log.info("{} | delivered: {}W, returned: {}W", domainTelegram.getTimestamp(), domainTelegram.getPowerDelivered(), domainTelegram.getPowerReturned());
        persistencePort.storeTelegram(domainTelegram);
    }

    @Override
    public List<TelegramResponse> getTelegramsByTimeRange(LocalDateTime from, LocalDateTime to) {
        log.info("Delegating to persistence port");
        List<Telegram> telegrams = persistencePort.getTelegramsBetweenTimestamps(from, to);
        log.info("{} telegrams found", telegrams.size());
        return telegrams.stream()
                .map(domainToDtoMapper::domainToDto)
                .toList();
    }
}
