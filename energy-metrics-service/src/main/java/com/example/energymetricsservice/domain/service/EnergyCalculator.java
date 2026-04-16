package com.example.energymetricsservice.domain.service;

import com.example.energymetricsservice.domain.model.Telegram;
import com.example.energymetricsservice.domain.model.TimedEnergyConsumption;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure energy aggregation logic for a time window.
 * Ported from PowerConsumptionLogger's TimedPowerConsumptionService — no Spring or persistence collaborators.
 */
@Component
public class EnergyCalculator {

    /**
     * Calculate a TimedEnergyConsumption for the window [windowStart, windowEnd]
     * given the telegram immediately before windowStart, the telegram immediately after windowEnd,
     * and all telegrams whose timestamps fall within the window.
     */
    public TimedEnergyConsumption calculateWindow(
            LocalDateTime windowStart,
            LocalDateTime windowEnd,
            Telegram beforeStart,
            Telegram afterEnd,
            List<Telegram> telegramsBetween) {

        TimedEnergyConsumption result = new TimedEnergyConsumption();
        result.setStartTime(windowStart);
        result.setEndTime(windowEnd);
        result.setDuration(Duration.between(windowStart, windowEnd));
        result.setTelegramCount(telegramsBetween.size());

        List<Telegram> allTelegrams = new ArrayList<>(telegramsBetween.size() + 2);
        allTelegrams.add(beforeStart);
        allTelegrams.addAll(telegramsBetween);
        allTelegrams.add(afterEnd);

        calculateNetEnergy(result, windowStart, windowEnd, beforeStart, afterEnd, telegramsBetween);
        calculateIntegratedEnergy(result, windowStart, windowEnd, allTelegrams);

        return result;
    }

    private void calculateNetEnergy(
            TimedEnergyConsumption result,
            LocalDateTime windowStart,
            LocalDateTime windowEnd,
            Telegram beforeStart,
            Telegram afterEnd,
            List<Telegram> telegramsBetween) {

        // Telegram immediately after windowStart for start interpolation
        Telegram firstInOrAfter = telegramsBetween.isEmpty() ? afterEnd : telegramsBetween.getFirst();
        // Telegram immediately before windowEnd for end interpolation
        Telegram lastInOrBefore = telegramsBetween.isEmpty() ? beforeStart : telegramsBetween.getLast();

        long energyDeliveredAtStart = interpolateEnergy(
                getTotalEnergyDelivered(beforeStart),
                getTotalEnergyDelivered(firstInOrAfter),
                beforeStart.getTimestamp(),
                firstInOrAfter.getTimestamp(),
                windowStart);

        long energyDeliveredAtEnd = interpolateEnergy(
                getTotalEnergyDelivered(lastInOrBefore),
                getTotalEnergyDelivered(afterEnd),
                lastInOrBefore.getTimestamp(),
                afterEnd.getTimestamp(),
                windowEnd);

        long energyReturnedAtStart = interpolateEnergy(
                getTotalEnergyReturned(beforeStart),
                getTotalEnergyReturned(firstInOrAfter),
                beforeStart.getTimestamp(),
                firstInOrAfter.getTimestamp(),
                windowStart);

        long energyReturnedAtEnd = interpolateEnergy(
                getTotalEnergyReturned(lastInOrBefore),
                getTotalEnergyReturned(afterEnd),
                lastInOrBefore.getTimestamp(),
                afterEnd.getTimestamp(),
                windowEnd);

        // Telegram fields are in Wh; convert to mWh
        result.setNetEnergyConsumed((energyDeliveredAtEnd - energyDeliveredAtStart) * 1000);
        result.setNetEnergySupplied((energyReturnedAtEnd - energyReturnedAtStart) * 1000);
    }

    private void calculateIntegratedEnergy(
            TimedEnergyConsumption result,
            LocalDateTime windowStart,
            LocalDateTime windowEnd,
            List<Telegram> allTelegrams) {

        double totalConsumedWs = 0.0;
        double totalProducedWs = 0.0;

        for (int i = 0; i < allTelegrams.size() - 1; i++) {
            Telegram current = allTelegrams.get(i);
            Telegram next = allTelegrams.get(i + 1);

            LocalDateTime segmentStart = current.getTimestamp().isBefore(windowStart) ? windowStart : current.getTimestamp();
            LocalDateTime segmentEnd = next.getTimestamp().isAfter(windowEnd) ? windowEnd : next.getTimestamp();

            if (!segmentStart.isBefore(segmentEnd)) {
                continue;
            }

            long segmentSeconds = Duration.between(segmentStart, segmentEnd).toSeconds();

            long powerDelivered = sumPowerDelivered(current);
            long powerReturned = sumPowerReturned(current);

            totalConsumedWs += powerDelivered * (double) segmentSeconds;
            totalProducedWs += powerReturned * (double) segmentSeconds;
        }

        // Watt-seconds → milliwatt-hours: Ws / 3600 * 1000 = Ws / 3.6
        result.setEnergyConsumed(Math.round(totalConsumedWs / 3.6));
        result.setEnergyProduced(Math.round(totalProducedWs / 3.6));
    }

    private long interpolateEnergy(long valueBefore, long valueAfter,
                                   LocalDateTime timeBefore, LocalDateTime timeAfter,
                                   LocalDateTime targetTime) {
        long totalMs = Duration.between(timeBefore, timeAfter).toMillis();
        if (totalMs == 0) {
            return valueBefore;
        }
        long elapsedMs = Duration.between(timeBefore, targetTime).toMillis();
        double fraction = (double) elapsedMs / totalMs;
        return Math.round(valueBefore + (valueAfter - valueBefore) * fraction);
    }

    private long sumPowerDelivered(Telegram t) {
        return safeSum(safeSum(t.getPowerDeliveredL1(), t.getPowerDeliveredL2()), t.getPowerDeliveredL3());
    }

    private long sumPowerReturned(Telegram t) {
        return safeSum(safeSum(t.getPowerReturnedL1(), t.getPowerReturnedL2()), t.getPowerReturnedL3());
    }

    private long safeSum(Long a, Long b) {
        return (a == null ? 0L : a) + (b == null ? 0L : b);
    }

    private long getTotalEnergyDelivered(Telegram t) {
        return safeSum(t.getEnergyDeliveredTariff1(), t.getEnergyDeliveredTariff2());
    }

    private long getTotalEnergyReturned(Telegram t) {
        return safeSum(t.getEnergyReturnedTariff1(), t.getEnergyReturnedTariff2());
    }
}
