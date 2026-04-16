package com.example.energymetricsservice.testutil;

import com.example.energymetricsservice.domain.model.Telegram;
import com.example.energymetricsservice.domain.port.TelegramQueryPort;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.context.annotation.Primary;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@TestComponent
@Primary
public class FakeTelegramQueryPort implements TelegramQueryPort {

    public Telegram before;
    public Telegram after;
    public List<Telegram> between = new ArrayList<>();

    public void reset() {
        before = null;
        after = null;
        between = new ArrayList<>();
    }

    @Override
    public List<Telegram> getTelegramsBetweenTimestamps(LocalDateTime from, LocalDateTime to) {
        return between;
    }

    @Override
    public Optional<Telegram> getLastBeforeTimestamp(LocalDateTime timestamp) {
        return Optional.ofNullable(before);
    }

    @Override
    public Optional<Telegram> getFirstAfterTimestamp(LocalDateTime timestamp) {
        return Optional.ofNullable(after);
    }
}
