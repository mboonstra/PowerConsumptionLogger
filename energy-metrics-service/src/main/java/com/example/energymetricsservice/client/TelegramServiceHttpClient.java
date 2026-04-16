package com.example.energymetricsservice.client;

import com.example.energymetricsservice.domain.model.Telegram;
import com.example.energymetricsservice.domain.port.TelegramQueryPort;
import com.example.energymetricsservice.mapper.TelegramDtoToDomainMapper;
import com.example.powerconsumption.common.TelegramResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Component
public class TelegramServiceHttpClient implements TelegramQueryPort {

    private static final Logger logger = LoggerFactory.getLogger(TelegramServiceHttpClient.class);
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final RestClient restClient;
    private final TelegramDtoToDomainMapper dtoToDomainMapper;

    public TelegramServiceHttpClient(
            @Value("${telegram-service.url}") String telegramServiceUrl,
            TelegramDtoToDomainMapper dtoToDomainMapper) {
        this.restClient = RestClient.builder().baseUrl(telegramServiceUrl).build();
        this.dtoToDomainMapper = dtoToDomainMapper;
        logger.info("TelegramServiceHttpClient initialized with base URL: {}", telegramServiceUrl);
    }

    @Override
    public List<Telegram> getTelegramsBetweenTimestamps(LocalDateTime from, LocalDateTime to) {
        logger.debug("Fetching telegrams between {} and {}", from, to);

        List<TelegramResponse> dtos = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/telegrams")
                        .queryParam("from", from.format(ISO_FORMATTER))
                        .queryParam("to", to.format(ISO_FORMATTER))
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (dtos == null) {
            return List.of();
        }

        logger.debug("Received {} telegrams from TelegramService", dtos.size());
        return dtos.stream().map(dtoToDomainMapper::dtoToDomain).toList();
    }

    @Override
    public Optional<Telegram> getLastBeforeTimestamp(LocalDateTime timestamp) {
        LocalDateTime farPast = timestamp.minusYears(100);
        List<Telegram> telegrams = getTelegramsBetweenTimestamps(farPast, timestamp);
        return telegrams.isEmpty() ? Optional.empty() : Optional.of(telegrams.getLast());
    }

    @Override
    public Optional<Telegram> getFirstAfterTimestamp(LocalDateTime timestamp) {
        LocalDateTime farFuture = timestamp.plusYears(100);
        List<Telegram> telegrams = getTelegramsBetweenTimestamps(timestamp, farFuture);
        return telegrams.isEmpty() ? Optional.empty() : Optional.of(telegrams.getFirst());
    }
}
