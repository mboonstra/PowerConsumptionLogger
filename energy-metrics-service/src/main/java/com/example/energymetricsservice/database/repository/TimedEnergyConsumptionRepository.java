package com.example.energymetricsservice.database.repository;

import com.example.energymetricsservice.database.model.TimedEnergyConsumptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TimedEnergyConsumptionRepository extends JpaRepository<TimedEnergyConsumptionEntity, Long> {

    @Query("SELECT t FROM TimedEnergyConsumptionEntity t " +
            "WHERE t.startTime >= :from AND t.startTime < :to AND t.durationSeconds = :durationSeconds " +
            "ORDER BY t.startTime ASC")
    List<TimedEnergyConsumptionEntity> findByStartTimeBetweenAndDuration(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("durationSeconds") Long durationSeconds);

    boolean existsByStartTimeAndDurationSeconds(LocalDateTime startTime, Long durationSeconds);
}
