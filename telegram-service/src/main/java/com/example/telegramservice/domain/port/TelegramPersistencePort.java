package com.example.telegramservice.domain.port;

import com.example.telegramservice.domain.model.Telegram;

import java.time.LocalDateTime;
import java.util.List;

public interface TelegramPersistencePort {

    void storeTelegram(Telegram telegram);

    List<Telegram> getTelegramsBetweenTimestamps(LocalDateTime from, LocalDateTime to);
}
