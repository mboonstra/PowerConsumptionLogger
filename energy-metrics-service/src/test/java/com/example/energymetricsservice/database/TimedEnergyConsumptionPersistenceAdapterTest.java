package com.example.energymetricsservice.database;

import com.example.energymetricsservice.database.model.TimedEnergyConsumptionEntity;
import com.example.energymetricsservice.database.repository.TimedEnergyConsumptionRepository;
import com.example.energymetricsservice.domain.model.TimedEnergyConsumption;
import com.example.energymetricsservice.mapper.DomainToEntityMapper;
import com.example.energymetricsservice.mapper.EntityToDomainMapper;
import com.example.energymetricsservice.testutil.TelegramTestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimedEnergyConsumptionPersistenceAdapterTest {

    @Mock private TimedEnergyConsumptionRepository repository;
    @Mock private DomainToEntityMapper domainToEntityMapper;
    @Mock private EntityToDomainMapper entityToDomainMapper;

    @InjectMocks private TimedEnergyConsumptionPersistenceAdapter adapter;

    private static final LocalDateTime START = LocalDateTime.of(2025, 1, 15, 10, 0);

    @Test
    void store_mapsAndPersistsAndReturnsDomain() {
        TimedEnergyConsumption domain = TelegramTestDataFactory.sampleDomain(START);
        TimedEnergyConsumptionEntity entity = new TimedEnergyConsumptionEntity();
        TimedEnergyConsumptionEntity saved = new TimedEnergyConsumptionEntity();
        TimedEnergyConsumption savedDomain = TelegramTestDataFactory.sampleDomain(START);

        when(domainToEntityMapper.toEntity(domain)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(entityToDomainMapper.toDomain(saved)).thenReturn(savedDomain);

        TimedEnergyConsumption result = adapter.store(domain);

        assertThat(result).isSameAs(savedDomain);
        verify(repository).save(entity);
    }

    @Test
    void findByStartTimeBetween_mapsResults() {
        TimedEnergyConsumptionEntity entity = new TimedEnergyConsumptionEntity();
        TimedEnergyConsumption domain = TelegramTestDataFactory.sampleDomain(START);

        when(repository.findByStartTimeBetweenAndDuration(START, START.plusHours(1), 60L))
                .thenReturn(List.of(entity));
        when(entityToDomainMapper.toDomain(entity)).thenReturn(domain);

        List<TimedEnergyConsumption> result = adapter.findByStartTimeBetween(
                START, START.plusHours(1), Duration.ofMinutes(1));

        assertThat(result).containsExactly(domain);
    }

    @Test
    void findByStartTimeBetween_whenEmpty_returnsEmptyList() {
        when(repository.findByStartTimeBetweenAndDuration(any(), any(), any())).thenReturn(List.of());

        List<TimedEnergyConsumption> result = adapter.findByStartTimeBetween(
                START, START.plusHours(1), Duration.ofMinutes(1));

        assertThat(result).isEmpty();
    }

    @Test
    void existsByStartTimeAndDuration_delegates() {
        when(repository.existsByStartTimeAndDurationSeconds(START, 60L)).thenReturn(true);
        assertThat(adapter.existsByStartTimeAndDuration(START, Duration.ofMinutes(1))).isTrue();
    }
}
