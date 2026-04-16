package com.example.telegramservice.database.repository;

import com.example.telegramservice.database.model.TelegramEntity;
import com.example.telegramservice.testutil.TelegramTestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class TelegramRepositoryTest {

    @Autowired
    private TelegramRepository telegramRepository;

    @Test
    void getTelegramsBetweenTimestamps_shouldReturnEntitiesInRange() {
        LocalDateTime t1 = LocalDateTime.of(2025, 1, 10, 10, 0);
        LocalDateTime t2 = LocalDateTime.of(2025, 1, 15, 10, 0);
        LocalDateTime t3 = LocalDateTime.of(2025, 1, 20, 10, 0);

        telegramRepository.save(TelegramTestDataFactory.createTelegramEntity(t1));
        telegramRepository.save(TelegramTestDataFactory.createTelegramEntity(t2));
        telegramRepository.save(TelegramTestDataFactory.createTelegramEntity(t3));

        List<TelegramEntity> result = telegramRepository.getTelegramsBetweenTimestamps(
                LocalDateTime.of(2025, 1, 12, 0, 0),
                LocalDateTime.of(2025, 1, 18, 0, 0));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTimestamp()).isEqualTo(t2);
    }

    @Test
    void getTelegramsBetweenTimestamps_shouldIncludeBoundaryTimestamps() {
        LocalDateTime boundary = LocalDateTime.of(2025, 1, 15, 10, 0);
        telegramRepository.save(TelegramTestDataFactory.createTelegramEntity(boundary));

        List<TelegramEntity> result = telegramRepository.getTelegramsBetweenTimestamps(boundary, boundary);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTimestamp()).isEqualTo(boundary);
    }

    @Test
    void getTelegramsBetweenTimestamps_shouldReturnOrderedByTimestampAsc() {
        LocalDateTime t1 = LocalDateTime.of(2025, 1, 20, 10, 0);
        LocalDateTime t2 = LocalDateTime.of(2025, 1, 10, 10, 0);
        LocalDateTime t3 = LocalDateTime.of(2025, 1, 15, 10, 0);

        telegramRepository.save(TelegramTestDataFactory.createTelegramEntity(t1));
        telegramRepository.save(TelegramTestDataFactory.createTelegramEntity(t2));
        telegramRepository.save(TelegramTestDataFactory.createTelegramEntity(t3));

        List<TelegramEntity> result = telegramRepository.getTelegramsBetweenTimestamps(
                LocalDateTime.of(2025, 1, 1, 0, 0),
                LocalDateTime.of(2025, 1, 31, 0, 0));

        assertThat(result).hasSize(3);
        assertThat(result.get(0).getTimestamp()).isEqualTo(t2);
        assertThat(result.get(1).getTimestamp()).isEqualTo(t3);
        assertThat(result.get(2).getTimestamp()).isEqualTo(t1);
    }

    @Test
    void getTelegramsBetweenTimestamps_whenNoMatch_shouldReturnEmptyList() {
        telegramRepository.save(TelegramTestDataFactory.createTelegramEntity(
                LocalDateTime.of(2025, 6, 1, 10, 0)));

        List<TelegramEntity> result = telegramRepository.getTelegramsBetweenTimestamps(
                LocalDateTime.of(2025, 1, 1, 0, 0),
                LocalDateTime.of(2025, 1, 31, 0, 0));

        assertThat(result).isEmpty();
    }

    @Test
    void save_shouldPersistAllFields() {
        TelegramEntity entity = TelegramTestDataFactory.createTelegramEntity();
        TelegramEntity saved = telegramRepository.save(entity);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getDeviceId()).isEqualTo("device-001");
        assertThat(saved.getEnergyDeliveredTariff1()).isEqualTo(100000L);
        assertThat(saved.getEnergyDeliveredTariff2()).isEqualTo(200000L);
        assertThat(saved.getEnergyReturnedTariff1()).isEqualTo(50000L);
        assertThat(saved.getEnergyReturnedTariff2()).isEqualTo(60000L);
        assertThat(saved.getElectricityTariff()).isEqualTo("0002");
        assertThat(saved.getPowerDelivered()).isEqualTo(1500L);
        assertThat(saved.getPowerReturned()).isEqualTo(300L);
        assertThat(saved.getElectricityFailures()).isEqualTo(2);
        assertThat(saved.getElectricityLongFailures()).isEqualTo(1);
        assertThat(saved.getVoltageL1()).isEqualTo(230.0);
        assertThat(saved.getVoltageL2()).isEqualTo(231.0);
        assertThat(saved.getVoltageL3()).isEqualTo(229.0);
        assertThat(saved.getCurrentL1()).isEqualTo(5.0);
        assertThat(saved.getCurrentL2()).isEqualTo(3.0);
        assertThat(saved.getCurrentL3()).isEqualTo(4.0);
        assertThat(saved.getPowerDeliveredL1()).isEqualTo(500L);
        assertThat(saved.getPowerDeliveredL2()).isEqualTo(400L);
        assertThat(saved.getPowerDeliveredL3()).isEqualTo(600L);
        assertThat(saved.getPowerReturnedL1()).isEqualTo(100L);
        assertThat(saved.getPowerReturnedL2()).isEqualTo(100L);
        assertThat(saved.getPowerReturnedL3()).isEqualTo(100L);
    }
}
