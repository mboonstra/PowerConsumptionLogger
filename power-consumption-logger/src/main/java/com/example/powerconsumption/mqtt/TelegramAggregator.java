package com.example.powerconsumption.mqtt;

import com.example.powerconsumption.domain.model.Telegram;
import com.example.powerconsumption.domain.process.TelegramService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TelegramAggregator {

    private static final Logger logger = LoggerFactory.getLogger(TelegramAggregator.class);
    private static final DateTimeFormatter DSMR_TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyMMddHHmmss'W'");

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final TelegramService telegramService;
    private final Map<String, Object> currentFields = new ConcurrentHashMap<>();
    private volatile long lastMessageTime = 0;

    public TelegramAggregator(TelegramService telegramService) {
        this.telegramService = telegramService;
    }

    public void addMessage(String topic, String payload) {
        String field = extractFieldName(topic);
        if (field == null) {
            logger.warn("Could not extract field name from topic: {}", topic);
            return;
        }

        logger.debug("Processing field '{}' with payload: {}", field, payload);

        try {
            Object value = parseValue(field, payload);
            if (value != null) {
                logger.debug("Parsed field '{}' = {}", field, value);
                currentFields.put(field, value);
                lastMessageTime = System.currentTimeMillis();
            } else {
                logger.warn("parseValue returned null for field '{}', payload: {}", field, payload);
            }
        } catch (Exception e) {
            logger.error("Failed to parse payload for field {}: {}", field, payload, e);
        }
    }

    @Scheduled(fixedDelay = 500)
    public void checkAndEmit() {
        if (currentFields.isEmpty() || lastMessageTime == 0) {
            return;
        }

        long timeSinceLastMessage = System.currentTimeMillis() - lastMessageTime;
        if (timeSinceLastMessage >= 2000) {
            emitTelegram();
        }
    }

    private void emitTelegram() {
        if (currentFields.isEmpty()) {
            return;
        }

        Telegram telegram = buildTelegram();
        logger.debug("Emitting telegram with {} fields: {}", currentFields.size(), telegram);
        currentFields.clear();
        lastMessageTime = 0;

        telegramService.process(telegram);
    }

    private String extractFieldName(String topic) {
        if (topic == null || !topic.startsWith("DSMR-API/")) {
            return null;
        }
        return topic.substring("DSMR-API/".length());
    }

    private Object parseValue(String field, String payload) throws Exception {
        JsonNode root = objectMapper.readTree(payload);
        JsonNode fieldNode = root.get(field);
        if (fieldNode == null || !fieldNode.isArray() || fieldNode.isEmpty()) {
            return null;
        }

        JsonNode valueNode = fieldNode.get(0).get("value");
        if (valueNode == null) {
            return null;
        }

        if (valueNode.isNumber()) {
            return valueNode.asDouble();
        } else if (valueNode.isInt()) {
            return valueNode.asInt();
        } else {
            return valueNode.asString();
        }
    }

    private Telegram buildTelegram() {
        Telegram t = new Telegram();

        if (currentFields.containsKey("identification")) {
            t.setDeviceId((String) currentFields.get("identification"));
        }
        if (currentFields.containsKey("timestamp")) {
            String ts = (String) currentFields.get("timestamp");
            try {
                t.setTimestamp(LocalDateTime.parse(ts, DSMR_TIMESTAMP_FORMAT));
            } catch (Exception e) {
                logger.warn("Failed to parse timestamp: {}", ts);
            }
        }
        if (currentFields.containsKey("energy_delivered_tariff1")) {
            t.setEnergyDeliveredTariff1(toWattHours((Double) currentFields.get("energy_delivered_tariff1")));
        }
        if (currentFields.containsKey("energy_delivered_tariff2")) {
            t.setEnergyDeliveredTariff2(toWattHours((Double) currentFields.get("energy_delivered_tariff2")));
        }
        if (currentFields.containsKey("energy_returned_tariff1")) {
            t.setEnergyReturnedTariff1(toWattHours((Double) currentFields.get("energy_returned_tariff1")));
        }
        if (currentFields.containsKey("energy_returned_tariff2")) {
            t.setEnergyReturnedTariff2(toWattHours((Double) currentFields.get("energy_returned_tariff2")));
        }
        if (currentFields.containsKey("electricity_tariff")) {
            t.setElectricityTariff((String) currentFields.get("electricity_tariff"));
        }
        if (currentFields.containsKey("power_delivered")) {
            t.setPowerDelivered(toWatts((Double) currentFields.get("power_delivered")));
        }
        if (currentFields.containsKey("power_returned")) {
            t.setPowerReturned(toWatts((Double) currentFields.get("power_returned")));
        }
        if (currentFields.containsKey("electricity_failures")) {
            t.setElectricityFailures(((Number) currentFields.get("electricity_failures")).intValue());
        }
        if (currentFields.containsKey("electricity_long_failures")) {
            t.setElectricityLongFailures(((Number) currentFields.get("electricity_long_failures")).intValue());
        }
        if (currentFields.containsKey("voltage_l1")) {
            t.setVoltageL1((Double) currentFields.get("voltage_l1"));
        }
        if (currentFields.containsKey("voltage_l2")) {
            t.setVoltageL2((Double) currentFields.get("voltage_l2"));
        }
        if (currentFields.containsKey("voltage_l3")) {
            t.setVoltageL3((Double) currentFields.get("voltage_l3"));
        }
        if (currentFields.containsKey("current_l1")) {
            t.setCurrentL1((Double) currentFields.get("current_l1"));
        }
        if (currentFields.containsKey("current_l2")) {
            t.setCurrentL2((Double) currentFields.get("current_l2"));
        }
        if (currentFields.containsKey("current_l3")) {
            t.setCurrentL3((Double) currentFields.get("current_l3"));
        }
        if (currentFields.containsKey("power_delivered_l1")) {
            t.setPowerDeliveredL1(toWatts((Double) currentFields.get("power_delivered_l1")));
        }
        if (currentFields.containsKey("power_delivered_l2")) {
            t.setPowerDeliveredL2(toWatts((Double) currentFields.get("power_delivered_l2")));
        }
        if (currentFields.containsKey("power_delivered_l3")) {
            t.setPowerDeliveredL3(toWatts((Double) currentFields.get("power_delivered_l3")));
        }
        if (currentFields.containsKey("power_returned_l1")) {
            t.setPowerReturnedL1(toWatts((Double) currentFields.get("power_returned_l1")));
        }
        if (currentFields.containsKey("power_returned_l2")) {
            t.setPowerReturnedL2(toWatts((Double) currentFields.get("power_returned_l2")));
        }
        if (currentFields.containsKey("power_returned_l3")) {
            t.setPowerReturnedL3(toWatts((Double) currentFields.get("power_returned_l3")));
        }

        return t;
    }

    private Long toWatts(Double kilowatts) {
        return kilowatts == null ? null : Math.round(kilowatts * 1000);
    }

    private Long toWattHours(Double kilowattHours) {
        return kilowattHours == null ? null : Math.round(kilowattHours * 1000);
    }
}
