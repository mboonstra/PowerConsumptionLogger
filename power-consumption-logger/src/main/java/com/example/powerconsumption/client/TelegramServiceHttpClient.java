package com.example.powerconsumption.client;

import com.example.powerconsumption.common.TelegramResponse;
import com.example.powerconsumption.domain.db.TelegramPersistencePort;
import com.example.powerconsumption.domain.model.Telegram;
import com.example.powerconsumption.mapper.TelegramDomainToDtoMapper;
import com.example.powerconsumption.mapper.TelegramDtoToDomainMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Component
public class TelegramServiceHttpClient implements TelegramPersistencePort {

    private static final Logger logger = LoggerFactory.getLogger(TelegramServiceHttpClient.class);
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final RestClient restClient;
    private final TelegramDomainToDtoMapper domainToDtoMapper;
    private final TelegramDtoToDomainMapper dtoToDomainMapper;

    public TelegramServiceHttpClient(
            @Value("${telegram-service.url}") String telegramServiceUrl,
            TelegramDomainToDtoMapper domainToDtoMapper,
            TelegramDtoToDomainMapper dtoToDomainMapper) {
        this.restClient = RestClient.builder()
                .baseUrl(telegramServiceUrl)
                .build();
        this.domainToDtoMapper = domainToDtoMapper;
        this.dtoToDomainMapper = dtoToDomainMapper;
        logger.info("TelegramServiceHttpClient initialized with base URL: {}", telegramServiceUrl);
    }

    @Override
    public void storeTelegram(Telegram telegram) {
        TelegramResponse dto = domainToDtoMapper.domainToDto(telegram);
        logger.debug("Sending telegram to TelegramService: {}", dto);

        restClient.post()
                .uri("/telegrams")
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .retrieve()
                .toBodilessEntity();

        logger.debug("Telegram successfully sent to TelegramService");
    }

    @Override
    public Optional<Telegram> getFirstAfterTimestamp(LocalDateTime timestamp) {
        LocalDateTime farFuture = timestamp.plusYears(100);
        List<Telegram> telegrams = getTelegramsBetweenTimestamps(timestamp, farFuture);
        return telegrams.isEmpty() ? Optional.empty() : Optional.of(telegrams.getFirst());
    }

    @Override
    public Optional<Telegram> getLastBeforeTimestamp(LocalDateTime timestamp) {
        LocalDateTime farPast = timestamp.minusYears(100);
        List<Telegram> telegrams = getTelegramsBetweenTimestamps(farPast, timestamp);
        return telegrams.isEmpty() ? Optional.empty() : Optional.of(telegrams.getLast());
    }

    @Override
    public List<Telegram> getTelegramsBetweenTimestamps(LocalDateTime startTime, LocalDateTime endTime) {
        logger.debug("Fetching telegrams between {} and {}", startTime, endTime);

        List<TelegramResponse> dtos = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/telegrams")
                        .queryParam("from", startTime.format(ISO_FORMATTER))
                        .queryParam("to", endTime.format(ISO_FORMATTER))
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (dtos == null) {
            return List.of();
        }

        logger.debug("Received {} telegrams from TelegramService", dtos.size());
        return dtos.stream()
                .map(dtoToDomainMapper::dtoToDomain)
                .toList();
    }
}
