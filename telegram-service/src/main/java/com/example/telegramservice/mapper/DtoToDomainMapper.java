package com.example.telegramservice.mapper;

import com.example.powerconsumption.common.TelegramResponse;
import com.example.telegramservice.domain.model.Telegram;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DtoToDomainMapper {

    Telegram dtoToDomain(TelegramResponse dto);
}
