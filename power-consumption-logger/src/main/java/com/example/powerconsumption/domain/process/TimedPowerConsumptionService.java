package com.example.powerconsumption.domain.process;

import com.example.powerconsumption.domain.db.TelegramPersistencePort;
import com.example.powerconsumption.domain.db.TimedPowerConsumptionPersistencePort;
import com.example.powerconsumption.domain.model.Telegram;
import com.example.powerconsumption.domain.model.TimedPowerConsumption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TimedPowerConsumptionService {

    private static final Logger logger = LoggerFactory.getLogger(TimedPowerConsumptionService.class);

    private final TelegramPersistencePort telegramPersistencePort;
    private final TimedPowerConsumptionPersistencePort timedPowerConsumptionPersistencePort;

    public TimedPowerConsumptionService(
            TelegramPersistencePort telegramPersistencePort,
            TimedPowerConsumptionPersistencePort timedPowerConsumptionPersistencePort) {
        this.telegramPersistencePort = telegramPersistencePort;
        this.timedPowerConsumptionPersistencePort = timedPowerConsumptionPersistencePort;
    }

    /**
     * Called when a new telegram is persisted. Checks if any minute windows can now be closed.
     */
    public void onTelegramPersisted(Telegram telegram) {
        // TODO: Allow for checking & persisting multiple windows - 5-minute, 15-minute, 1-hour, 3-hour, 6-hour, 1-day, 7-day, 1-month.
        LocalDateTime telegramTime = telegram.getTimestamp();
        if (telegramTime == null) {
            logger.warn("Telegram has no timestamp, skipping window check");
            return;
        }

        // e.g., if telegram is at 14:24:08, check if [14:23 - 14:24] can be calculated
        LocalDateTime previousMinuteEnd = telegramTime.truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime previousMinuteStart = previousMinuteEnd.minusMinutes(1);

        // Only proceed if telegram is after the window end (which it should be)
        if (telegramTime.isAfter(previousMinuteEnd)) {
            tryCalculateWindow(previousMinuteStart, previousMinuteEnd);
        }
    }

    /**
     * Attempts to calculate a TimedPowerConsumption for the given window.
     * Skips if already calculated or if required telegrams are missing.
     */
    public void tryCalculateWindow(LocalDateTime windowStart, LocalDateTime windowEnd) {
        // Skip if already calculated
        if (timedPowerConsumptionPersistencePort.existsByStartTime(windowStart)) {
            logger.debug("Window {} already calculated, skipping", windowStart);
            return;
        }

        // Get boundary telegrams
        Optional<Telegram> beforeStart = telegramPersistencePort.getLastBeforeTimestamp(windowStart);
        Optional<Telegram> afterEnd = telegramPersistencePort.getFirstAfterTimestamp(windowEnd);

        // Skip if missing boundary telegrams
        if (beforeStart.isEmpty()) {
            logger.debug("No telegram before window start {}, skipping", windowStart);
            return;
        }
        if (afterEnd.isEmpty()) {
            logger.debug("No telegram after window end {}, skipping", windowEnd);
            return;
        }

        // Get telegrams within the window
        List<Telegram> telegramsBetween = telegramPersistencePort.getTelegramsBetweenTimestamps(windowStart, windowEnd);

        // Calculate and persist
        TimedPowerConsumption result = calculateWindow(windowStart, windowEnd, beforeStart.get(), afterEnd.get(), telegramsBetween);
        timedPowerConsumptionPersistencePort.store(result);
        logger.info("Calculated and stored TimedPowerConsumption for window {}: {}", windowStart, result);
    }

    /**
     * Core calculation logic for a time window.
     */
    TimedPowerConsumption calculateWindow(
            LocalDateTime windowStart,
            LocalDateTime windowEnd,
            Telegram beforeStart,
            Telegram afterEnd,
            List<Telegram> telegramsBetween) {

        TimedPowerConsumption result = new TimedPowerConsumption();
        result.setStartTime(windowStart);
        result.setEndTime(windowEnd);
        result.setDuration(Duration.between(windowStart, windowEnd));

        // Build ordered list: beforeStart + telegrams between + afterEnd
        List<Telegram> allTelegrams = new ArrayList<>();
        allTelegrams.add(beforeStart);
        allTelegrams.addAll(telegramsBetween);
        allTelegrams.add(afterEnd);

        // Telegram count (excluding boundary telegrams that are outside the window)
        result.setTelegramCount(telegramsBetween.size());

        // Calculate net energy from meter readings (interpolation at boundaries)
        calculateNetEnergy(result, windowStart, windowEnd, beforeStart, getFirstInOrAfterWindow(telegramsBetween, afterEnd));

        // Calculate estimated energy from power integration
        calculateIntegratedEnergy(result, windowStart, windowEnd, allTelegrams);

        return result;
    }

    /**
     * Calculate netEnergyConsumed and netEnergySupplied using meter readings.
     * Interpolates values at exact window boundaries.
     */
    private void calculateNetEnergy(
            TimedPowerConsumption result,
            LocalDateTime windowStart,
            LocalDateTime windowEnd,
            Telegram beforeStart,
            Telegram firstInOrAfter) {

        Optional<Telegram> beforeEnd = telegramPersistencePort.getLastBeforeTimestamp(windowEnd);
        Optional<Telegram> afterEnd = telegramPersistencePort.getFirstAfterTimestamp(windowEnd);

        if (beforeEnd.isEmpty() || afterEnd.isEmpty()) {
            logger.warn("Cannot interpolate end values, missing telegrams");
            return;
        }

        // Interpolate energyDelivered at start and end
        long energyDeliveredAtStart = interpolateEnergy(
                getTotalEnergyDelivered(beforeStart),
                getTotalEnergyDelivered(firstInOrAfter),
                beforeStart.getTimestamp(),
                firstInOrAfter.getTimestamp(),
                windowStart);

        long energyDeliveredAtEnd = interpolateEnergy(
                getTotalEnergyDelivered(beforeEnd.get()),
                getTotalEnergyDelivered(afterEnd.get()),
                beforeEnd.get().getTimestamp(),
                afterEnd.get().getTimestamp(),
                windowEnd);

        // Interpolate energyReturned at start and end
        long energyReturnedAtStart = interpolateEnergy(
                getTotalEnergyReturned(beforeStart),
                getTotalEnergyReturned(firstInOrAfter),
                beforeStart.getTimestamp(),
                firstInOrAfter.getTimestamp(),
                windowStart);

        long energyReturnedAtEnd = interpolateEnergy(
                getTotalEnergyReturned(beforeEnd.get()),
                getTotalEnergyReturned(afterEnd.get()),
                beforeEnd.get().getTimestamp(),
                afterEnd.get().getTimestamp(),
                windowEnd);

        // Net energy is the delta (already in Wh from Telegram, convert to mWh)
        result.setNetEnergyConsumed((energyDeliveredAtEnd - energyDeliveredAtStart) * 1000);
        result.setNetEnergySupplied((energyReturnedAtEnd - energyReturnedAtStart) * 1000);
    }

    /**
     * Calculate energyConsumed and energyProduced by integrating power over time segments.
     */
    private void calculateIntegratedEnergy(
            TimedPowerConsumption result,
            LocalDateTime windowStart,
            LocalDateTime windowEnd,
            List<Telegram> allTelegrams) {

        double totalConsumedWs = 0.0;  // Watt-seconds
        double totalProducedWs = 0.0;

        for (int i = 0; i < allTelegrams.size() - 1; i++) {
            Telegram current = allTelegrams.get(i);
            Telegram next = allTelegrams.get(i + 1);

            // Determine the effective time segment within the window
            LocalDateTime segmentStart = current.getTimestamp().isBefore(windowStart) ? windowStart : current.getTimestamp();
            LocalDateTime segmentEnd = next.getTimestamp().isAfter(windowEnd) ? windowEnd : next.getTimestamp();

            // Skip if segment is outside window
            if (!segmentStart.isBefore(segmentEnd)) {
                continue;
            }

            long segmentSeconds = Duration.between(segmentStart, segmentEnd).toSeconds();

            // Use power from the earlier telegram for this segment
            Long powerDelivered = sumPowerDelivered(current);
            Long powerReturned = sumPowerReturned(current);

            totalConsumedWs += powerDelivered * segmentSeconds;
            totalProducedWs += powerReturned * segmentSeconds;
        }

        // Convert Watt-seconds to milliwatt-hours: Ws / 3600 * 1000 = Ws / 3.6
        result.setEnergyConsumed(Math.round(totalConsumedWs / 3.6));
        result.setEnergyProduced(Math.round(totalProducedWs / 3.6));
    }

    /**
     * Interpolate energy value at a target time between two telegrams.
     */
    private long interpolateEnergy(long valueBefore, long valueAfter,
                                   LocalDateTime timeBefore, LocalDateTime timeAfter,
                                   LocalDateTime targetTime) {
        long totalMs = Duration.between(timeBefore, timeAfter).toMillis();
        long elapsedMs = Duration.between(timeBefore, targetTime).toMillis();

        if (totalMs == 0) {
            return valueBefore;
        }

        double fraction = (double) elapsedMs / totalMs;
        return Math.round(valueBefore + (valueAfter - valueBefore) * fraction);
    }

    /**
     * Sum all powerDelivered fields per phase to get gross consumption.
     */
    private Long sumPowerDelivered(Telegram t) {
        return safeSum(safeSum(t.getPowerDeliveredL1(), t.getPowerDeliveredL2()),
                       t.getPowerDeliveredL3());
    }

    /**
     * Sum all powerReturned fields per phase to get gross production.
     */
    private Long sumPowerReturned(Telegram t) {
        return safeSum(safeSum(t.getPowerReturnedL1(), t.getPowerReturnedL2()),
                       t.getPowerReturnedL3());
    }

    /**
     * Get first telegram in the window, or afterEnd if window is empty.
     */
    private Telegram getFirstInOrAfterWindow(List<Telegram> telegramsBetween, Telegram afterEnd) {
        return telegramsBetween.isEmpty() ? afterEnd : telegramsBetween.getFirst();
    }

    /**
     * Safely sum nullable Long values, treating null as 0.
     */
    private long safeSum(Long a, Long b) {
        return (a == null ? 0L : a) + (b == null ? 0L : b);
    }

    /**
     * Get total energy delivered from a telegram (sum of both tariffs).
     */
    private long getTotalEnergyDelivered(Telegram t) {
        return safeSum(t.getEnergyDeliveredTariff1(), t.getEnergyDeliveredTariff2());
    }

    /**
     * Get total energy returned from a telegram (sum of both tariffs).
     */
    private long getTotalEnergyReturned(Telegram t) {
        return safeSum(t.getEnergyReturnedTariff1(), t.getEnergyReturnedTariff2());
    }
}