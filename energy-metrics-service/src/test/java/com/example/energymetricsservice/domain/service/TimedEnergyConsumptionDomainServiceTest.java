package com.example.energymetricsservice.domain.service;

import com.example.energymetricsservice.domain.model.Telegram;
import com.example.energymetricsservice.domain.model.TimedEnergyConsumption;
import com.example.energymetricsservice.domain.port.TelegramQueryPort;
import com.example.energymetricsservice.domain.port.TimedEnergyConsumptionPersistencePort;
import com.example.energymetricsservice.mapper.DomainToDtoMapper;
import com.example.energymetricsservice.testutil.TelegramTestDataFactory;
import com.example.powerconsumption.common.TimedEnergyConsumptionResponse;
import com.example.powerconsumption.common.TimeRangeRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimedEnergyConsumptionDomainServiceTest {

    @Mock private TelegramQueryPort telegramQueryPort;
    @Mock private TimedEnergyConsumptionPersistencePort persistencePort;
    @Mock private EnergyCalculator calculator;
    @Mock private DomainToDtoMapper domainToDtoMapper;

    @InjectMocks private TimedEnergyConsumptionDomainService service;

    private static final LocalDateTime FROM = LocalDateTime.of(2025, 1, 15, 10, 0);
    private static final LocalDateTime TO = LocalDateTime.of(2025, 1, 15, 10, 1);

    @Test
    void calculateAndPersist_orchestratesAllCollaborators() {
        Telegram before = TelegramTestDataFactory.telegram(FROM.minusSeconds(5), 1_000, 0, 1_200, 0);
        Telegram after = TelegramTestDataFactory.telegram(TO.plusSeconds(5), 1_020, 0, 1_200, 0);
        Telegram in = TelegramTestDataFactory.telegram(FROM.plusSeconds(30), 1_010, 0, 1_200, 0);
        TimedEnergyConsumption calculated = TelegramTestDataFactory.sampleDomain(FROM);
        TimedEnergyConsumption stored = TelegramTestDataFactory.sampleDomain(FROM);
        TimedEnergyConsumptionResponse dto = new TimedEnergyConsumptionResponse();

        when(telegramQueryPort.getLastBeforeTimestamp(FROM)).thenReturn(Optional.of(before));
        when(telegramQueryPort.getFirstAfterTimestamp(TO)).thenReturn(Optional.of(after));
        when(telegramQueryPort.getTelegramsBetweenTimestamps(FROM, TO)).thenReturn(List.of(in));
        when(calculator.calculateWindow(eq(FROM), eq(TO), eq(before), eq(after), eq(List.of(in)))).thenReturn(calculated);
        when(persistencePort.store(calculated)).thenReturn(stored);
        when(domainToDtoMapper.toDto(stored)).thenReturn(dto);

        TimedEnergyConsumptionResponse result = service.calculateAndPersist(new TimeRangeRequest(FROM, TO));

        assertThat(result).isSameAs(dto);
        verify(persistencePort).store(calculated);
    }

    @Test
    void calculateOnDemand_doesNotPersist() {
        Telegram before = TelegramTestDataFactory.telegram(FROM.minusSeconds(5), 1_000, 0, 1_200, 0);
        Telegram after = TelegramTestDataFactory.telegram(TO.plusSeconds(5), 1_020, 0, 1_200, 0);
        TimedEnergyConsumption calculated = TelegramTestDataFactory.sampleDomain(FROM);
        TimedEnergyConsumptionResponse dto = new TimedEnergyConsumptionResponse();

        when(telegramQueryPort.getLastBeforeTimestamp(FROM)).thenReturn(Optional.of(before));
        when(telegramQueryPort.getFirstAfterTimestamp(TO)).thenReturn(Optional.of(after));
        when(telegramQueryPort.getTelegramsBetweenTimestamps(FROM, TO)).thenReturn(List.of());
        when(calculator.calculateWindow(any(), any(), any(), any(), any())).thenReturn(calculated);
        when(domainToDtoMapper.toDto(calculated)).thenReturn(dto);

        TimedEnergyConsumptionResponse result = service.calculateOnDemand(new TimeRangeRequest(FROM, TO));

        assertThat(result).isSameAs(dto);
        verify(persistencePort, never()).store(any());
    }

    @Test
    void calculate_throwsWhenBoundaryTelegramMissing() {
        when(telegramQueryPort.getLastBeforeTimestamp(FROM)).thenReturn(Optional.empty());
        when(telegramQueryPort.getFirstAfterTimestamp(TO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.calculateAndPersist(new TimeRangeRequest(FROM, TO)))
                .isInstanceOf(InsufficientTelegramDataException.class);
        verify(persistencePort, never()).store(any());
    }

    @Test
    void getStored_delegatesToPersistencePort() {
        TimedEnergyConsumption stored = TelegramTestDataFactory.sampleDomain(FROM);
        TimedEnergyConsumptionResponse dto = new TimedEnergyConsumptionResponse();
        Duration interval = Duration.ofMinutes(1);

        when(persistencePort.findByStartTimeBetween(FROM, TO, interval)).thenReturn(List.of(stored));
        when(domainToDtoMapper.toDto(stored)).thenReturn(dto);

        List<TimedEnergyConsumptionResponse> result = service.getStored(FROM, TO, interval);

        assertThat(result).containsExactly(dto);
    }
}
