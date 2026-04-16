package com.example.telegramservice.mapper;

import com.example.telegramservice.database.model.TelegramEntity;
import com.example.telegramservice.domain.model.Telegram;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EntityToDomainMapper {

    Telegram entityToDomain(TelegramEntity entity);
}
