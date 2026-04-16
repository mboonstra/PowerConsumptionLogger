package com.example.energymetricsservice.api;

import com.example.energymetricsservice.domain.port.TimedEnergyConsumptionApiPort;
import com.example.powerconsumption.common.TimedEnergyConsumptionResponse;
import com.example.powerconsumption.common.TimeRangeRequest;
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

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/timed-energy-consumption")
public class TimedEnergyConsumptionController {

    private static final Logger log = LoggerFactory.getLogger(TimedEnergyConsumptionController.class);

    private final TimedEnergyConsumptionApiPort apiPort;

    public TimedEnergyConsumptionController(TimedEnergyConsumptionApiPort apiPort) {
        this.apiPort = apiPort;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TimedEnergyConsumptionResponse calculateAndPersist(@RequestBody TimeRangeRequest request) {
        log.info("Calculate & persist {} → {}", request.getFrom(), request.getTo());
        return apiPort.calculateAndPersist(request);
    }

    @PostMapping("/calculate")
    public TimedEnergyConsumptionResponse calculateOnDemand(@RequestBody TimeRangeRequest request) {
        log.info("Calculate on-demand {} → {}", request.getFrom(), request.getTo());
        return apiPort.calculateOnDemand(request);
    }

    @GetMapping
    public List<TimedEnergyConsumptionResponse> getStored(
            @RequestParam(name = "from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(name = "to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(name = "interval") Duration interval) {
        log.info("GET stored from={} to={} interval={}", from, to, interval);
        return apiPort.getStored(from, to, interval);
    }
}
