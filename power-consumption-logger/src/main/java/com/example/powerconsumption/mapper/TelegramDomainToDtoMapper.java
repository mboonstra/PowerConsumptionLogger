package com.example.powerconsumption.mapper;

import com.example.powerconsumption.common.TelegramResponse;
import com.example.powerconsumption.domain.model.Telegram;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TelegramDomainToDtoMapper {

    TelegramResponse domainToDto(Telegram telegram);
}
