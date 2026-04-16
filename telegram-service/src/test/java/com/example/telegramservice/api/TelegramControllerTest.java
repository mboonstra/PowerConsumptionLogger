package com.example.telegramservice.api;

import com.example.powerconsumption.common.TelegramResponse;
import com.example.telegramservice.domain.port.TelegramApiPort;
import com.example.telegramservice.testutil.TelegramTestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TelegramController.class)
class TelegramControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TelegramApiPort telegramApiPort;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void storeTelegram_shouldReturn201() throws Exception {
        TelegramResponse dto = TelegramTestDataFactory.createTelegramResponse();

        mockMvc.perform(post("/telegrams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        verify(telegramApiPort).storeTelegram(any(TelegramResponse.class));
    }

    @Test
    void getTelegrams_shouldReturn200WithResults() throws Exception {
        LocalDateTime from = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2025, 1, 31, 23, 59);
        TelegramResponse dto = TelegramTestDataFactory.createTelegramResponse();

        when(telegramApiPort.getTelegramsByTimeRange(from, to)).thenReturn(List.of(dto));

        mockMvc.perform(get("/telegrams")
                        .param("from", "2025-01-01T00:00:00")
                        .param("to", "2025-01-31T23:59:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deviceId").value("device-001"))
                .andExpect(jsonPath("$[0].powerDelivered").value(1500));
    }

    @Test
    void getTelegrams_withNoResults_shouldReturnEmptyList() throws Exception {
        LocalDateTime from = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2025, 1, 31, 23, 59);

        when(telegramApiPort.getTelegramsByTimeRange(from, to)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/telegrams")
                        .param("from", "2025-01-01T00:00:00")
                        .param("to", "2025-01-31T23:59:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getTelegrams_withInvalidDateFormat_shouldReturn400() throws Exception {
        mockMvc.perform(get("/telegrams")
                        .param("from", "not-a-date")
                        .param("to", "2025-01-31T23:59:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid parameter format: from"));
    }

    @Test
    void getTelegrams_withMissingParams_shouldReturn400() throws Exception {
        mockMvc.perform(get("/telegrams"))
                .andExpect(status().isBadRequest());
    }
}
