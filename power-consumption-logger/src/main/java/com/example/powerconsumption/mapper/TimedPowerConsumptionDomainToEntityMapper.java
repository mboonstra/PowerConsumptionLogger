package com.example.powerconsumption.mapper;

import com.example.powerconsumption.database.model.TimedPowerConsumptionEntity;
import com.example.powerconsumption.domain.model.TimedPowerConsumption;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.Duration;

@Mapper(componentModel = "spring")
public interface TimedPowerConsumptionDomainToEntityMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "durationSeconds", source = "duration", qualifiedByName = "durationToSeconds")
    TimedPowerConsumptionEntity toEntity(TimedPowerConsumption domain);

    @Named("durationToSeconds")
    default Long durationToSeconds(Duration duration) {
        return duration == null ? null : duration.toSeconds();
    }
}
