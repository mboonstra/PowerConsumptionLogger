package com.example.telegramservice.database;

import com.example.telegramservice.database.model.TelegramEntity;
import com.example.telegramservice.database.repository.TelegramRepository;
import com.example.telegramservice.domain.model.Telegram;
import com.example.telegramservice.domain.port.TelegramPersistencePort;
import com.example.telegramservice.mapper.DomainToEntityMapper;
import com.example.telegramservice.mapper.EntityToDomainMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class TelegramPersistenceAdapter implements TelegramPersistencePort {

    private final TelegramRepository telegramRepository;
    private final DomainToEntityMapper domainToEntityMapper;
    private final EntityToDomainMapper entityToDomainMapper;

    public TelegramPersistenceAdapter(TelegramRepository telegramRepository,
                                       DomainToEntityMapper domainToEntityMapper,
                                       EntityToDomainMapper entityToDomainMapper) {
        this.telegramRepository = telegramRepository;
        this.domainToEntityMapper = domainToEntityMapper;
        this.entityToDomainMapper = entityToDomainMapper;
    }

    @Override
    public void storeTelegram(Telegram telegram) {
        TelegramEntity entity = domainToEntityMapper.domainToEntity(telegram);
        telegramRepository.save(entity);
    }

    @Override
    public List<Telegram> getTelegramsBetweenTimestamps(LocalDateTime from, LocalDateTime to) {
        return telegramRepository.getTelegramsBetweenTimestamps(from, to)
                .stream()
                .map(entityToDomainMapper::entityToDomain)
                .toList();
    }
}
