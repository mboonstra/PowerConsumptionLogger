package com.example.powerconsumption.domain.db;

import com.example.powerconsumption.domain.model.TimedPowerConsumption;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TimedPowerConsumptionPersistencePort {

    void store(TimedPowerConsumption timedPowerConsumption);

    Optional<TimedPowerConsumption> findByStartTime(LocalDateTime startTime);

    List<TimedPowerConsumption> findByStartTimeBetween(LocalDateTime from, LocalDateTime to);

    boolean existsByStartTime(LocalDateTime startTime);
}