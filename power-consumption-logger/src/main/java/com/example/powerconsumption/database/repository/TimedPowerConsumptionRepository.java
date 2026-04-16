package com.example.powerconsumption.database.repository;

import com.example.powerconsumption.database.model.TimedPowerConsumptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TimedPowerConsumptionRepository extends JpaRepository<TimedPowerConsumptionEntity, Long> {

    @Query("SELECT t FROM TimedPowerConsumptionEntity t WHERE t.startTime = :startTime")
    Optional<TimedPowerConsumptionEntity> findByStartTime(@Param("startTime") LocalDateTime startTime);

    @Query("SELECT t FROM TimedPowerConsumptionEntity t WHERE t.startTime >= :from AND t.startTime < :to ORDER BY t.startTime ASC")
    List<TimedPowerConsumptionEntity> findByStartTimeBetween(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);

    boolean existsByStartTime(LocalDateTime startTime);
}