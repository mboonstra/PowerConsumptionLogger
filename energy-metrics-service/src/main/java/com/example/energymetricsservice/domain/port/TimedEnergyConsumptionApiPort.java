package com.example.energymetricsservice.domain.port;

import com.example.powerconsumption.common.TimedEnergyConsumptionResponse;
import com.example.powerconsumption.common.TimeRangeRequest;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public interface TimedEnergyConsumptionApiPort {

    TimedEnergyConsumptionResponse calculateAndPersist(TimeRangeRequest request);

    TimedEnergyConsumptionResponse calculateOnDemand(TimeRangeRequest request);

    List<TimedEnergyConsumptionResponse> getStored(LocalDateTime from, LocalDateTime to, Duration interval);
}
