package com.example.energymetricsservice.api;

import com.example.energymetricsservice.domain.port.TimedEnergyConsumptionApiPort;
import com.example.powerconsumption.common.TimedEnergyConsumptionResponse;
import com.example.powerconsumption.common.TimeRangeRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TimedEnergyConsumptionController.class)
class TimedEnergyConsumptionControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private TimedEnergyConsumptionApiPort apiPort;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void calculateAndPersist_shouldReturn201() throws Exception {
        TimeRangeRequest req = new TimeRangeRequest(
                LocalDateTime.of(2025, 1, 15, 10, 0),
                LocalDateTime.of(2025, 1, 15, 10, 1));
        TimedEnergyConsumptionResponse dto = new TimedEnergyConsumptionResponse();
        dto.setEnergyConsumed(60_000L);

        when(apiPort.calculateAndPersist(any(TimeRangeRequest.class))).thenReturn(dto);

        mockMvc.perform(post("/timed-energy-consumption")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.energyConsumed").value(60000));

        verify(apiPort).calculateAndPersist(any(TimeRangeRequest.class));
    }

    @Test
    void calculateOnDemand_shouldReturn200() throws Exception {
        TimeRangeRequest req = new TimeRangeRequest(
                LocalDateTime.of(2025, 1, 15, 10, 0),
                LocalDateTime.of(2025, 1, 15, 10, 1));
        TimedEnergyConsumptionResponse dto = new TimedEnergyConsumptionResponse();
        dto.setEnergyConsumed(42L);

        when(apiPort.calculateOnDemand(any(TimeRangeRequest.class))).thenReturn(dto);

        mockMvc.perform(post("/timed-energy-consumption/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.energyConsumed").value(42));
    }

    @Test
    void getStored_shouldReturnListWithIntervalParam() throws Exception {
        LocalDateTime from = LocalDateTime.of(2025, 1, 15, 10, 0);
        LocalDateTime to = LocalDateTime.of(2025, 1, 15, 11, 0);
        TimedEnergyConsumptionResponse dto = new TimedEnergyConsumptionResponse();
        dto.setEnergyConsumed(123L);

        when(apiPort.getStored(eq(from), eq(to), eq(Duration.ofMinutes(1)))).thenReturn(List.of(dto));

        mockMvc.perform(get("/timed-energy-consumption")
                        .param("from", "2025-01-15T10:00:00")
                        .param("to", "2025-01-15T11:00:00")
                        .param("interval", "PT1M"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].energyConsumed").value(123));
    }

    @Test
    void getStored_emptyList_returns200() throws Exception {
        when(apiPort.getStored(any(), any(), any())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/timed-energy-consumption")
                        .param("from", "2025-01-15T10:00:00")
                        .param("to", "2025-01-15T11:00:00")
                        .param("interval", "PT1M"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getStored_invalidDate_returns400() throws Exception {
        mockMvc.perform(get("/timed-energy-consumption")
                        .param("from", "not-a-date")
                        .param("to", "2025-01-15T11:00:00")
                        .param("interval", "PT1M"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }
}
