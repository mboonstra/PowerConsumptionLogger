package com.example.energymetricsservice.database;

import com.example.energymetricsservice.database.model.TimedEnergyConsumptionEntity;
import com.example.energymetricsservice.database.repository.TimedEnergyConsumptionRepository;
import com.example.energymetricsservice.domain.model.TimedEnergyConsumption;
import com.example.energymetricsservice.domain.port.TimedEnergyConsumptionPersistencePort;
import com.example.energymetricsservice.mapper.DomainToEntityMapper;
import com.example.energymetricsservice.mapper.EntityToDomainMapper;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class TimedEnergyConsumptionPersistenceAdapter implements TimedEnergyConsumptionPersistencePort {

    private final TimedEnergyConsumptionRepository repository;
    private final DomainToEntityMapper domainToEntityMapper;
    private final EntityToDomainMapper entityToDomainMapper;

    public TimedEnergyConsumptionPersistenceAdapter(
            TimedEnergyConsumptionRepository repository,
            DomainToEntityMapper domainToEntityMapper,
            EntityToDomainMapper entityToDomainMapper) {
        this.repository = repository;
        this.domainToEntityMapper = domainToEntityMapper;
        this.entityToDomainMapper = entityToDomainMapper;
    }

    @Override
    public TimedEnergyConsumption store(TimedEnergyConsumption timedEnergyConsumption) {
        TimedEnergyConsumptionEntity entity = domainToEntityMapper.toEntity(timedEnergyConsumption);
        TimedEnergyConsumptionEntity saved = repository.save(entity);
        return entityToDomainMapper.toDomain(saved);
    }

    @Override
    public List<TimedEnergyConsumption> findByStartTimeBetween(LocalDateTime from, LocalDateTime to, Duration interval) {
        return repository.findByStartTimeBetweenAndDuration(from, to, interval.toSeconds()).stream()
                .map(entityToDomainMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByStartTimeAndDuration(LocalDateTime startTime, Duration duration) {
        return repository.existsByStartTimeAndDurationSeconds(startTime, duration.toSeconds());
    }
}
