package com.example.energymetricsservice.domain.service;

public class InsufficientTelegramDataException extends RuntimeException {
    public InsufficientTelegramDataException(String message) {
        super(message);
    }
}
