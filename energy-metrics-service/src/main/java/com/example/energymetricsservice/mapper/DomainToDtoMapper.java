package com.example.energymetricsservice.mapper;

import com.example.energymetricsservice.domain.model.TimedEnergyConsumption;
import com.example.powerconsumption.common.TimedEnergyConsumptionResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.Duration;

@Mapper(componentModel = "spring")
public interface DomainToDtoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "durationSeconds", source = "duration", qualifiedByName = "durationToSeconds")
    TimedEnergyConsumptionResponse toDto(TimedEnergyConsumption domain);

    @Named("durationToSeconds")
    default Long durationToSeconds(Duration duration) {
        return duration == null ? null : duration.toSeconds();
    }
}
