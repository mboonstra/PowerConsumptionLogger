package com.example.energymetricsservice;

import com.example.energymetricsservice.database.repository.TimedEnergyConsumptionRepository;
import com.example.energymetricsservice.testutil.FakeTelegramQueryPort;
import com.example.energymetricsservice.testutil.TelegramTestDataFactory;
import com.example.powerconsumption.common.TimeRangeRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(FakeTelegramQueryPort.class)
class EnergyMetricsApiIntegrationTest {

    @Autowired private RestTestClient restClient;
    @Autowired private TimedEnergyConsumptionRepository repository;
    @Autowired private FakeTelegramQueryPort fakeTelegramQueryPort;

    private static final LocalDateTime FROM = LocalDateTime.of(2025, 1, 15, 10, 0);
    private static final LocalDateTime TO = LocalDateTime.of(2025, 1, 15, 10, 1);

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        fakeTelegramQueryPort.reset();
    }

    @Test
    void postCalculateAndPersist_returns201AndStoresRow() {
        seedConstantPower(3_600);

        TimeRangeRequest req = new TimeRangeRequest(FROM, TO);

        restClient.post()
                .uri("/timed-energy-consumption")
                .body(req)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.energyConsumed").isEqualTo(60000)
                .jsonPath("$.durationSeconds").isEqualTo(60);

        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void postCalculate_doesNotPersist() {
        seedConstantPower(3_600);

        restClient.post()
                .uri("/timed-energy-consumption/calculate")
                .body(new TimeRangeRequest(FROM, TO))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.energyConsumed").isEqualTo(60000);

        assertThat(repository.count()).isZero();
    }

    @Test
    void getStored_returnsPersistedWindows() {
        seedConstantPower(1_800);

        // Persist one window
        restClient.post().uri("/timed-energy-consumption")
                .body(new TimeRangeRequest(FROM, TO))
                .exchange().expectStatus().isCreated();

        restClient.get()
                .uri("/timed-energy-consumption?from=2025-01-15T09:00:00&to=2025-01-15T11:00:00&interval=PT1M")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].energyConsumed").isEqualTo(30000)
                .jsonPath("$[0].durationSeconds").isEqualTo(60);
    }

    private void seedConstantPower(long watts) {
        fakeTelegramQueryPort.before = TelegramTestDataFactory.telegram(
                FROM.minusSeconds(5), 1_000, 0, watts, 0);
        fakeTelegramQueryPort.after = TelegramTestDataFactory.telegram(
                TO.plusSeconds(5), 1_000 + watts / 60 + 1, 0, watts, 0);
        fakeTelegramQueryPort.between = Collections.emptyList();
    }

}
