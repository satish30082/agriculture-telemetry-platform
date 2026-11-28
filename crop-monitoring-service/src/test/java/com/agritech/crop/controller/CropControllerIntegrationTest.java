package com.agritech.crop.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.agritech.crop.client.AuthServiceClient;
import com.agritech.crop.client.IrrigationServiceClient;
import com.agritech.crop.dto.AutoIrrigationRequestDto;
import com.agritech.crop.dto.AutoIrrigationResponseDto;
import com.agritech.crop.dto.FarmerProfileDto;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CropControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthServiceClient authServiceClient;

    @MockitoBean
    private IrrigationServiceClient irrigationServiceClient;

    @Test
    void createCropSubmitCriticalTelemetryAndSendAdvisory() throws Exception {
        FarmerProfileDto farmer = new FarmerProfileDto();
        farmer.setId(5L);
        farmer.setFullName("Vikram Singh");
        farmer.setEmail("vikram@agritech.com");
        when(authServiceClient.getFarmerById(5L)).thenReturn(farmer);

        AutoIrrigationResponseDto irrRes = new AutoIrrigationResponseDto();
        irrRes.setScheduleId(101L);
        irrRes.setStatus("ACTIVE");
        irrRes.setMessage("Auto-irrigation triggered.");
        when(irrigationServiceClient.triggerAutoIrrigation(any(AutoIrrigationRequestDto.class))).thenReturn(irrRes);

        String cropPayload = """
                {
                  "farmerId": 5,
                  "cropName": "Basmati Rice",
                  "cropType": "Rice",
                  "fieldPlot": "East Paddy 3",
                  "areaHectares": 3.5,
                  "growthStage": "Panicle Initiation"
                }
                """;

        MvcResult cropResult = mockMvc.perform(post("/api/crops")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cropPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cropName").value("Basmati Rice"))
                .andReturn();

        Long cropId = objectMapper.readTree(cropResult.getResponse().getContentAsString()).get("id").asLong();

        String telemetryPayload = String.format("""
                {
                  "cropId": %d,
                  "soilMoisture": 19.0,
                  "temperature": 38.5,
                  "humidity": 86.0,
                  "soilPh": 5.3,
                  "leafWetness": 82.0
                }
                """, cropId);

        mockMvc.perform(post("/api/crops/telemetry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(telemetryPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.riskLevel").value("CRITICAL"))
                .andExpect(jsonPath("$.autoIrrigationTriggered").value(true))
                .andExpect(jsonPath("$.irrigationScheduleId").value(101))
                .andExpect(jsonPath("$.emailAlertSent").value(true))
                .andExpect(jsonPath("$.farmerEmail").value("vikram@agritech.com"));

        mockMvc.perform(post("/api/crops/" + cropId + "/send-advisory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"additionalNotes\":\"Urgent inspection requested\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recipientEmail").value("vikram@agritech.com"));

        mockMvc.perform(get("/api/crops/analytics/risk"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.criticalCount").isNumber());
    }
}
