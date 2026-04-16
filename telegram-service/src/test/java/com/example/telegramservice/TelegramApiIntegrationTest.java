package com.example.telegramservice;

import com.example.powerconsumption.common.TelegramResponse;
import com.example.telegramservice.database.repository.TelegramRepository;
import com.example.telegramservice.testutil.TelegramTestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TelegramApiIntegrationTest {

    @Autowired
    private RestTestClient restClient;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TelegramRepository telegramRepository;

    @BeforeEach
    void setUp() {
        telegramRepository.deleteAll();
    }

    @Test
    void postTelegram_shouldPersistAndReturn201() {
        TelegramResponse dto = TelegramTestDataFactory.createTelegramResponse();

        restClient
                .post()
                .uri("/telegrams")
                .body(dto)
                .exchange()
                .expectStatus()
                .isCreated();

        assertThat(telegramRepository.count()).isEqualTo(1);
    }

    @Test
    void postThenGet_shouldRoundTrip() {
        LocalDateTime timestamp = LocalDateTime.of(2025, 3, 15, 12, 0, 0);
        TelegramResponse dto = TelegramTestDataFactory.createTelegramResponse(timestamp);
        List<TelegramResponse> expectedResponse = List.of(dto);

        restClient
                .post()
                .uri("/telegrams")
                .body(dto)
                .exchange()
                .expectStatus()
                .isCreated();

        restClient
                .get()
                .uri("/telegrams?from=2025-03-15T00:00:00&to=2025-03-15T23:59:59")
                .exchange()
                .expectBody()
                .json(objectMapper.writeValueAsString(expectedResponse));
    }

    @Test
    void getTelegrams_withTimeRange_shouldFilterCorrectly() {
        LocalDateTime t1 = LocalDateTime.of(2025, 1, 10, 10, 0);
        LocalDateTime t2 = LocalDateTime.of(2025, 1, 15, 10, 0);
        LocalDateTime t3 = LocalDateTime.of(2025, 1, 20, 10, 0);

        restClient
                .post()
                .uri("/telegrams")
                .body(TelegramTestDataFactory.createTelegram(t1))
                .exchange()
                .expectStatus()
                .isCreated();
        restClient
                .post()
                .uri("/telegrams")
                .body(TelegramTestDataFactory.createTelegram(t2))
                .exchange()
                .expectStatus()
                .isCreated();
        restClient
                .post()
                .uri("/telegrams")
                .body(TelegramTestDataFactory.createTelegram(t3))
                .exchange()
                .expectStatus()
                .isCreated();

        List<TelegramResponse> telegrams = restClient
                .get()
                .uri("/telegrams?from=2025-01-14T00:00:00&to=2025-01-16T00:00:00")
                .exchange()
                .expectAll(
                        spec -> spec.expectStatus().isOk(),
                        spec -> spec.expectHeader().contentType(MediaType.APPLICATION_JSON)
                )
                .expectBody(new ParameterizedTypeReference<List<TelegramResponse>>() {})
                .returnResult()
                .getResponseBody();

        System.out.println(objectMapper.writeValueAsString(telegrams));
        assertThat(telegrams).hasSize(1);
        assertThat(telegrams.getFirst().getTimestamp()).isEqualTo(t2);
    }
}
