package com.example.telegramservice.mapper;

import com.example.telegramservice.database.model.TelegramEntity;
import com.example.telegramservice.domain.model.Telegram;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DomainToEntityMapper {

    @Mapping(target = "id", ignore = true)
    TelegramEntity domainToEntity(Telegram domain);
}
