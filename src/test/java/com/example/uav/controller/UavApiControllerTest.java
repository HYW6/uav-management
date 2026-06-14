package com.example.uav.controller;

import com.example.uav.domain.Uav;
import com.example.uav.service.UavService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UavApiControllerTest {

    private MockMvc mockMvc;
    private UavService uavService;
    private ObjectMapper objectMapper = new ObjectMapper();

    private Uav sampleUav;

    @BeforeEach
    void setUp() {
        uavService = mock(UavService.class);
        UavApiController controller = new UavApiController();
        ReflectionTestUtils.setField(controller, "uavService", uavService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new com.example.uav.common.exception.GlobalExceptionHandler())
                .build();

        sampleUav = new Uav();
        sampleUav.setId(1L);
        sampleUav.setUavCode("UAV-001");
        sampleUav.setModel("Mavic 3");
        sampleUav.setManufacturer("DJI");
        sampleUav.setStatus(1);
        sampleUav.setAiGenerated(0);
    }

    @Test
    void shouldReturnAllUavs() throws Exception {
        when(uavService.listAll()).thenReturn(Arrays.asList(sampleUav));

        mockMvc.perform(get("/api/uav"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].uavCode").value("UAV-001"));
    }

    @Test
    void shouldReturnSingleUav() throws Exception {
        when(uavService.getById(1L)).thenReturn(sampleUav);

        mockMvc.perform(get("/api/uav/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.uavCode").value("UAV-001"));
    }

    @Test
    void shouldReturnErrorWhenUavNotFound() throws Exception {
        when(uavService.getById(999L)).thenReturn(null);

        mockMvc.perform(get("/api/uav/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.msg").value("无人机不存在"));
    }

    @Test
    void shouldAddUav() throws Exception {
        when(uavService.add(any(Uav.class))).thenReturn(sampleUav);

        mockMvc.perform(post("/api/uav")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleUav)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    @Test
    void shouldUpdateUav() throws Exception {
        when(uavService.update(eq(1L), any(Uav.class))).thenReturn(sampleUav);

        mockMvc.perform(put("/api/uav/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleUav)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    @Test
    void shouldDeleteUav() throws Exception {
        mockMvc.perform(delete("/api/uav/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    @Test
    void shouldAiGenerate() throws Exception {
        when(uavService.aiGenerate(5)).thenReturn(Arrays.asList(sampleUav));

        mockMvc.perform(post("/api/uav/ai-generate").param("count", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
