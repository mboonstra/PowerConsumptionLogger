package com.example.powerconsumption.database;

import com.example.powerconsumption.database.model.TimedPowerConsumptionEntity;
import com.example.powerconsumption.database.repository.TimedPowerConsumptionRepository;
import com.example.powerconsumption.domain.db.TimedPowerConsumptionPersistencePort;
import com.example.powerconsumption.domain.model.TimedPowerConsumption;
import com.example.powerconsumption.mapper.TimedPowerConsumptionDomainToEntityMapper;
import com.example.powerconsumption.mapper.TimedPowerConsumptionEntityToDomainMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class TimedPowerConsumptionPersistenceAdapter implements TimedPowerConsumptionPersistencePort {

    private final TimedPowerConsumptionRepository repository;
    private final TimedPowerConsumptionDomainToEntityMapper domainToEntityMapper;
    private final TimedPowerConsumptionEntityToDomainMapper entityToDomainMapper;

    public TimedPowerConsumptionPersistenceAdapter(
            TimedPowerConsumptionRepository repository,
            TimedPowerConsumptionDomainToEntityMapper domainToEntityMapper,
            TimedPowerConsumptionEntityToDomainMapper entityToDomainMapper) {
        this.repository = repository;
        this.domainToEntityMapper = domainToEntityMapper;
        this.entityToDomainMapper = entityToDomainMapper;
    }

    @Override
    public void store(TimedPowerConsumption timedPowerConsumption) {
        TimedPowerConsumptionEntity entity = domainToEntityMapper.toEntity(timedPowerConsumption);
        repository.save(entity);
    }

    @Override
    public Optional<TimedPowerConsumption> findByStartTime(LocalDateTime startTime) {
        return repository.findByStartTime(startTime)
                .map(entityToDomainMapper::toDomain);
    }

    @Override
    public List<TimedPowerConsumption> findByStartTimeBetween(LocalDateTime from, LocalDateTime to) {
        return repository.findByStartTimeBetween(from, to).stream()
                .map(entityToDomainMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByStartTime(LocalDateTime startTime) {
        return repository.existsByStartTime(startTime);
    }
}
