package com.example.telegramservice.database.repository;

import com.example.telegramservice.database.model.TelegramEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TelegramRepository extends JpaRepository<TelegramEntity, Long> {

    @Query("SELECT t FROM TelegramEntity t WHERE t.timestamp BETWEEN :startTime AND :endTime ORDER BY t.timestamp ASC")
    List<TelegramEntity> getTelegramsBetweenTimestamps(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
