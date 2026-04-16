package com.example.energymetricsservice.domain.port;

import com.example.energymetricsservice.domain.model.Telegram;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Outbound port for fetching telegrams from the telegram-service.
 */
public interface TelegramQueryPort {

    List<Telegram> getTelegramsBetweenTimestamps(LocalDateTime from, LocalDateTime to);

    Optional<Telegram> getLastBeforeTimestamp(LocalDateTime timestamp);

    Optional<Telegram> getFirstAfterTimestamp(LocalDateTime timestamp);
}
