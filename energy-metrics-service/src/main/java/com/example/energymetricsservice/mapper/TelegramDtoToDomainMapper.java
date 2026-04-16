package com.example.energymetricsservice.mapper;

import com.example.energymetricsservice.domain.model.Telegram;
import com.example.powerconsumption.common.TelegramResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TelegramDtoToDomainMapper {

    Telegram dtoToDomain(TelegramResponse dto);
}
