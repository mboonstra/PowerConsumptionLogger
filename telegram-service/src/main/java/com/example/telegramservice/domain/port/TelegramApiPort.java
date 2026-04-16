package com.example.telegramservice.domain.port;

import com.example.powerconsumption.common.TelegramResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface TelegramApiPort {

    void storeTelegram(TelegramResponse telegram);

    List<TelegramResponse> getTelegramsByTimeRange(LocalDateTime from, LocalDateTime to);
}
