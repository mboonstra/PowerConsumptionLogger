package com.example.telegramservice.database;

import com.example.telegramservice.database.model.TelegramEntity;
import com.example.telegramservice.database.repository.TelegramRepository;
import com.example.telegramservice.domain.model.Telegram;
import com.example.telegramservice.mapper.DomainToEntityMapper;
import com.example.telegramservice.mapper.EntityToDomainMapper;
import com.example.telegramservice.testutil.TelegramTestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TelegramPersistenceAdapterTest {

    @Mock
    private TelegramRepository telegramRepository;

    @Mock
    private DomainToEntityMapper domainToEntityMapper;

    @Mock
    private EntityToDomainMapper entityToDomainMapper;

    @InjectMocks
    private TelegramPersistenceAdapter adapter;

    @Test
    void storeTelegram_shouldMapAndSave() {
        Telegram domain = TelegramTestDataFactory.createTelegram();
        TelegramEntity entity = TelegramTestDataFactory.createTelegramEntity();
        when(domainToEntityMapper.domainToEntity(domain)).thenReturn(entity);

        adapter.storeTelegram(domain);

        verify(domainToEntityMapper).domainToEntity(domain);
        verify(telegramRepository).save(entity);
    }

    @Test
    void getTelegramsBetweenTimestamps_shouldQueryAndMapResults() {
        LocalDateTime from = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2025, 1, 31, 23, 59);
        TelegramEntity entity = TelegramTestDataFactory.createTelegramEntity();
        Telegram domain = TelegramTestDataFactory.createTelegram();

        when(telegramRepository.getTelegramsBetweenTimestamps(from, to)).thenReturn(List.of(entity));
        when(entityToDomainMapper.entityToDomain(entity)).thenReturn(domain);

        List<Telegram> result = adapter.getTelegramsBetweenTimestamps(from, to);

        assertThat(result).hasSize(1).containsExactly(domain);
        verify(telegramRepository).getTelegramsBetweenTimestamps(from, to);
        verify(entityToDomainMapper).entityToDomain(entity);
    }

    @Test
    void getTelegramsBetweenTimestamps_whenEmpty_shouldReturnEmptyList() {
        LocalDateTime from = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2025, 1, 31, 23, 59);

        when(telegramRepository.getTelegramsBetweenTimestamps(from, to)).thenReturn(Collections.emptyList());

        List<Telegram> result = adapter.getTelegramsBetweenTimestamps(from, to);

        assertThat(result).isEmpty();
    }
}
