package com.example.powerconsumption.mapper;

import com.example.powerconsumption.database.model.TimedPowerConsumptionEntity;
import com.example.powerconsumption.domain.model.TimedPowerConsumption;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.Duration;

@Mapper(componentModel = "spring")
public interface TimedPowerConsumptionEntityToDomainMapper {

    @Mapping(target = "duration", source = "durationSeconds", qualifiedByName = "secondsToDuration")
    TimedPowerConsumption toDomain(TimedPowerConsumptionEntity entity);

    @Named("secondsToDuration")
    default Duration secondsToDuration(Long seconds) {
        return seconds == null ? null : Duration.ofSeconds(seconds);
    }
}
