package com.example.energymetricsservice.mapper;

import com.example.energymetricsservice.database.model.TimedEnergyConsumptionEntity;
import com.example.energymetricsservice.domain.model.TimedEnergyConsumption;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.Duration;

@Mapper(componentModel = "spring")
public interface EntityToDomainMapper {

    @Mapping(target = "duration", source = "durationSeconds", qualifiedByName = "secondsToDuration")
    TimedEnergyConsumption toDomain(TimedEnergyConsumptionEntity entity);

    @Named("secondsToDuration")
    default Duration secondsToDuration(Long seconds) {
        return seconds == null ? null : Duration.ofSeconds(seconds);
    }
}
