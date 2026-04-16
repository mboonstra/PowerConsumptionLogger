package com.example.powerconsumption.domain.db;

import com.example.powerconsumption.domain.model.Telegram;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TelegramPersistencePort {

    void storeTelegram(Telegram t);

    Optional<Telegram> getFirstAfterTimestamp(LocalDateTime timestamp);

    Optional<Telegram> getLastBeforeTimestamp(LocalDateTime timestamp);

    List<Telegram> getTelegramsBetweenTimestamps(LocalDateTime startTime, LocalDateTime endTime);
}
