package com.agritech.irrigation.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IrrigationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void autoScheduleCreationAndExecutionFlow() throws Exception {
        String autoPayload = """
                {
                  "cropId": 88,
                  "farmerId": 2,
                  "cropName": "Sugarcane",
                  "fieldPlot": "South Canal Block",
                  "soilMoisture": 21.0,
                  "temperature": 37.5,
                  "riskLevel": "HIGH",
                  "reason": "Severe Drought Stress detected"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/irrigation/internal/auto-schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(autoPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cropId").value(88))
                .andExpect(jsonPath("$.triggerSource").value("AUTO_DROUGHT"))
                .andReturn();

        Long scheduleId = objectMapper.readTree(result.getResponse().getContentAsString()).get("scheduleId").asLong();

        mockMvc.perform(get("/api/irrigation/schedules/crop/88"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(scheduleId));

        mockMvc.perform(post("/api/irrigation/schedules/" + scheduleId + "/execute"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(get("/api/irrigation/water-logs/crop/88"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].scheduleId").value(scheduleId));
    }
}
