package com.example.telegramservice.api;

import com.example.powerconsumption.common.TelegramResponse;
import com.example.telegramservice.domain.port.TelegramApiPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/telegrams")
public class TelegramController {

    private static final Logger log = LoggerFactory.getLogger(TelegramController.class);
    private final TelegramApiPort telegramApiPort;

    public TelegramController(TelegramApiPort telegramApiPort) {
        this.telegramApiPort = telegramApiPort;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void storeTelegram(@RequestBody TelegramResponse telegram) {
        log.info("{} | delivered: {}W, returned: {}W.", telegram.getTimestamp(), telegram.getPowerDelivered(), telegram.getPowerReturned());
        telegramApiPort.storeTelegram(telegram);
    }

    @GetMapping
    public List<TelegramResponse> getTelegrams(
            @RequestParam(name = "from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(name = "to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        log.info("from: {}, to: {}", from, to);
        return telegramApiPort.getTelegramsByTimeRange(from, to);
    }
}
