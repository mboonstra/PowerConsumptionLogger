package com.example.energymetricsservice.domain.port;

import com.example.energymetricsservice.domain.model.TimedEnergyConsumption;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public interface TimedEnergyConsumptionPersistencePort {

    TimedEnergyConsumption store(TimedEnergyConsumption timedEnergyConsumption);

    List<TimedEnergyConsumption> findByStartTimeBetween(LocalDateTime from, LocalDateTime to, Duration interval);

    boolean existsByStartTimeAndDuration(LocalDateTime startTime, Duration duration);
}
