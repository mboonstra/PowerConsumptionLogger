package com.example.powerconsumption.mqtt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.MessagingException;
import org.springframework.stereotype.Component;

@Component
public class PowerConsumptionMessageHandler implements MessageHandler {

    private static final Logger log = LoggerFactory.getLogger(PowerConsumptionMessageHandler.class);

    private final TelegramAggregator telegramAggregator;

    public PowerConsumptionMessageHandler(TelegramAggregator telegramAggregator) {
        this.telegramAggregator = telegramAggregator;
    }

    @Override
    public void handleMessage(Message<?> message) throws MessagingException {
        String topic = (String) message.getHeaders().get("mqtt_receivedTopic");
        String payload = message.getPayload().toString();

        log.debug("Received message from topic '{}': {}", topic, payload);

        telegramAggregator.addMessage(topic, payload);
    }
}
