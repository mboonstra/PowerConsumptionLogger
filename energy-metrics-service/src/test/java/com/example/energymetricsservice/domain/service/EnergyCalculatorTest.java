package com.example.energymetricsservice.domain.service;

import com.example.energymetricsservice.domain.model.Telegram;
import com.example.energymetricsservice.domain.model.TimedEnergyConsumption;
import com.example.energymetricsservice.testutil.TelegramTestDataFactory;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EnergyCalculatorTest {

    private final EnergyCalculator calculator = new EnergyCalculator();

    private static final LocalDateTime WINDOW_START = LocalDateTime.of(2025, 1, 15, 10, 0, 0);
    private static final LocalDateTime WINDOW_END = LocalDateTime.of(2025, 1, 15, 10, 1, 0);

    @Test
    void calculateWindow_setsBasicMetadata() {
        Telegram before = TelegramTestDataFactory.telegram(WINDOW_START.minusSeconds(5), 1_000, 200, 0, 0);
        Telegram after = TelegramTestDataFactory.telegram(WINDOW_END.plusSeconds(5), 1_000, 200, 0, 0);

        TimedEnergyConsumption result = calculator.calculateWindow(WINDOW_START, WINDOW_END, before, after, List.of());

        assertThat(result.getStartTime()).isEqualTo(WINDOW_START);
        assertThat(result.getEndTime()).isEqualTo(WINDOW_END);
        assertThat(result.getDuration()).isEqualTo(Duration.ofMinutes(1));
        assertThat(result.getTelegramCount()).isZero();
    }

    @Test
    void integratedEnergy_constantPower_yieldsExpectedMilliWattHours() {
        // 3600 W constant for 60 seconds = 60 Wh = 60_000 mWh
        Telegram before = TelegramTestDataFactory.telegram(WINDOW_START.minusSeconds(5), 1_000, 0, 3_600, 0);
        Telegram after = TelegramTestDataFactory.telegram(WINDOW_END.plusSeconds(5), 1_060, 0, 3_600, 0);

        TimedEnergyConsumption result = calculator.calculateWindow(WINDOW_START, WINDOW_END, before, after, List.of());

        assertThat(result.getEnergyConsumed()).isEqualTo(60_000L);
        assertThat(result.getEnergyProduced()).isZero();
    }

    @Test
    void integratedEnergy_constantPowerProduction_yieldsExpectedMilliWattHours() {
        // 1800 W return for 60 seconds = 30 Wh = 30_000 mWh
        Telegram before = TelegramTestDataFactory.telegram(WINDOW_START.minusSeconds(5), 1_000, 0, 0, 1_800);
        Telegram after = TelegramTestDataFactory.telegram(WINDOW_END.plusSeconds(5), 1_000, 30, 0, 1_800);

        TimedEnergyConsumption result = calculator.calculateWindow(WINDOW_START, WINDOW_END, before, after, List.of());

        assertThat(result.getEnergyConsumed()).isZero();
        assertThat(result.getEnergyProduced()).isEqualTo(30_000L);
    }

    @Test
    void netEnergy_linearMeterIncrease_interpolatesAtBoundaries() {
        // Meter delivered increases by 60 Wh exactly across the window.
        // before at -10s, value 1000; after at +70s (i.e. 10s past window end), value 1080.
        // Linear rate: 1 Wh/s. At windowStart (offset +10s) → 1010, at windowEnd (offset +70s) → 1070.
        // Net delivered = 60 Wh = 60_000 mWh.
        Telegram before = TelegramTestDataFactory.telegram(WINDOW_START.minusSeconds(10), 1_000, 0, 3_600, 0);
        Telegram after = TelegramTestDataFactory.telegram(WINDOW_END.plusSeconds(10), 1_080, 0, 3_600, 0);

        TimedEnergyConsumption result = calculator.calculateWindow(WINDOW_START, WINDOW_END, before, after, List.of());

        assertThat(result.getNetEnergyConsumed()).isEqualTo(60_000L);
        assertThat(result.getNetEnergySupplied()).isZero();
    }

    @Test
    void netEnergy_withInWindowTelegrams_usesNearestForBoundaries() {
        // Three telegrams in-window at 15s, 30s, 45s; meter readings 1015, 1030, 1045
        // before at -1s (1000-ish), after at 61s (1060-ish). Boundary interpolation should still yield ~60 Wh delta.
        Telegram before = TelegramTestDataFactory.telegram(WINDOW_START.minusSeconds(1), 999, 0, 3_600, 0);
        Telegram inA = TelegramTestDataFactory.telegram(WINDOW_START.plusSeconds(15), 1_015, 0, 3_600, 0);
        Telegram inB = TelegramTestDataFactory.telegram(WINDOW_START.plusSeconds(30), 1_030, 0, 3_600, 0);
        Telegram inC = TelegramTestDataFactory.telegram(WINDOW_START.plusSeconds(45), 1_045, 0, 3_600, 0);
        Telegram after = TelegramTestDataFactory.telegram(WINDOW_END.plusSeconds(1), 1_061, 0, 3_600, 0);

        TimedEnergyConsumption result = calculator.calculateWindow(
                WINDOW_START, WINDOW_END, before, after, List.of(inA, inB, inC));

        assertThat(result.getTelegramCount()).isEqualTo(3);
        // Allow ±1 mWh tolerance for rounding in interpolation
        assertThat(result.getNetEnergyConsumed()).isBetween(59_000L, 61_000L);
        // Integrated should also be ~60_000 mWh
        assertThat(result.getEnergyConsumed()).isBetween(59_000L, 61_000L);
    }

    @Test
    void integratedEnergy_partialBoundarySegments_clampedToWindow() {
        // before far before window start, after far after window end. Power is 7200 W in 'before',
        // 0 W in any telegram in window, 0 W in after. Only the segment from before→after intersects window.
        // The earlier-telegram-rule means the segment uses 'before's power = 7200 W for 60s = 120 Wh = 120_000 mWh.
        Telegram before = TelegramTestDataFactory.telegram(WINDOW_START.minusSeconds(120), 1_000, 0, 7_200, 0);
        Telegram after = TelegramTestDataFactory.telegram(WINDOW_END.plusSeconds(120), 1_000, 0, 0, 0);

        TimedEnergyConsumption result = calculator.calculateWindow(WINDOW_START, WINDOW_END, before, after, List.of());

        assertThat(result.getEnergyConsumed()).isEqualTo(120_000L);
    }

    @Test
    void calculation_handlesNullPowerFieldsGracefully() {
        Telegram before = new Telegram();
        before.setTimestamp(WINDOW_START.minusSeconds(5));
        before.setEnergyDeliveredTariff1(500L);
        before.setEnergyDeliveredTariff2(500L);
        Telegram after = new Telegram();
        after.setTimestamp(WINDOW_END.plusSeconds(5));
        after.setEnergyDeliveredTariff1(500L);
        after.setEnergyDeliveredTariff2(500L);

        TimedEnergyConsumption result = calculator.calculateWindow(WINDOW_START, WINDOW_END, before, after, List.of());

        assertThat(result.getEnergyConsumed()).isZero();
        assertThat(result.getEnergyProduced()).isZero();
        assertThat(result.getNetEnergyConsumed()).isZero();
        assertThat(result.getNetEnergySupplied()).isZero();
    }
}
