package com.example.telegramservice.domain.service;

import com.example.powerconsumption.common.TelegramResponse;
import com.example.telegramservice.domain.model.Telegram;
import com.example.telegramservice.domain.port.TelegramPersistencePort;
import com.example.telegramservice.mapper.DomainToDtoMapper;
import com.example.telegramservice.mapper.DtoToDomainMapper;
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
class TelegramDomainServiceTest {

    @Mock
    private TelegramPersistencePort persistencePort;

    @Mock
    private DtoToDomainMapper dtoToDomainMapper;

    @Mock
    private DomainToDtoMapper domainToDtoMapper;

    @InjectMocks
    private TelegramDomainService service;

    @Test
    void storeTelegram_shouldMapDtoToDomainAndDelegateToPersistence() {
        TelegramResponse dto = TelegramTestDataFactory.createTelegramResponse();
        Telegram domain = TelegramTestDataFactory.createTelegram();
        when(dtoToDomainMapper.dtoToDomain(dto)).thenReturn(domain);

        service.storeTelegram(dto);

        verify(dtoToDomainMapper).dtoToDomain(dto);
        verify(persistencePort).storeTelegram(domain);
    }

    @Test
    void getTelegramsByTimeRange_shouldQueryAndMapResults() {
        LocalDateTime from = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2025, 1, 31, 23, 59);
        Telegram domain = TelegramTestDataFactory.createTelegram();
        TelegramResponse dto = TelegramTestDataFactory.createTelegramResponse();

        when(persistencePort.getTelegramsBetweenTimestamps(from, to)).thenReturn(List.of(domain));
        when(domainToDtoMapper.domainToDto(domain)).thenReturn(dto);

        List<TelegramResponse> result = service.getTelegramsByTimeRange(from, to);

        assertThat(result).hasSize(1).containsExactly(dto);
        verify(persistencePort).getTelegramsBetweenTimestamps(from, to);
        verify(domainToDtoMapper).domainToDto(domain);
    }

    @Test
    void getTelegramsByTimeRange_whenNoResults_shouldReturnEmptyList() {
        LocalDateTime from = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2025, 1, 31, 23, 59);

        when(persistencePort.getTelegramsBetweenTimestamps(from, to)).thenReturn(Collections.emptyList());

        List<TelegramResponse> result = service.getTelegramsByTimeRange(from, to);

        assertThat(result).isEmpty();
    }
}
