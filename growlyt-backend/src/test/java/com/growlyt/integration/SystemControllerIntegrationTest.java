package com.growlyt.integration;

import com.growlyt.module.system.controller.SystemController;
import com.growlyt.module.system.dto.SystemStatusResponse;
import com.growlyt.module.system.service.SystemStatusService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for System Controller endpoints.
 * Uses standalone MockMvc setup to avoid full context loading.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("System Controller Integration Tests")
class SystemControllerIntegrationTest {

    private MockMvc mockMvc;

    @Mock
    private SystemStatusService systemStatusService;

    @InjectMocks
    private SystemController systemController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(systemController).build();
    }

    @Test
    @DisplayName("GET /api/v1/system/ping - should return status ok")
    void ping_ShouldReturnPong() throws Exception {
        mockMvc.perform(get("/api/v1/system/ping"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("ok"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("GET /api/v1/system/version - should return version info")
    void version_ShouldReturnVersionInfo() throws Exception {
        Map<String, String> versionInfo = Map.of(
                "name", "Growlyt API",
                "version", "1.0.0",
                "environment", "test"
        );
        when(systemStatusService.getVersionInfo()).thenReturn(versionInfo);

        mockMvc.perform(get("/api/v1/system/version"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Growlyt API"))
                .andExpect(jsonPath("$.data.version").value("1.0.0"))
                .andExpect(jsonPath("$.data.environment").value("test"));
    }

    @Test
    @DisplayName("GET /api/v1/system/status - should return system status")
    void status_ShouldReturnStatus() throws Exception {
        SystemStatusResponse statusResponse = SystemStatusResponse.builder()
                .status("healthy")
                .uptimeSeconds(3600L)
                .build();
        when(systemStatusService.getSystemStatus()).thenReturn(statusResponse);

        mockMvc.perform(get("/api/v1/system/status"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("healthy"));
    }

    @Test
    @DisplayName("GET /api/v1/system/status - should return uptime")
    void status_ShouldReturnUptime() throws Exception {
        SystemStatusResponse statusResponse = SystemStatusResponse.builder()
                .status("healthy")
                .uptimeSeconds(7200L)
                .version("1.0.0")
                .build();
        when(systemStatusService.getSystemStatus()).thenReturn(statusResponse);

        mockMvc.perform(get("/api/v1/system/status"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.uptimeSeconds").value(7200));
    }

    @Test
    @DisplayName("GET /api/v1/system/status - should return version in status")
    void status_ShouldReturnVersion() throws Exception {
        SystemStatusResponse statusResponse = SystemStatusResponse.builder()
                .status("UP")
                .uptimeSeconds(1000L)
                .version("1.0.0")
                .environment("test")
                .build();
        when(systemStatusService.getSystemStatus()).thenReturn(statusResponse);

        mockMvc.perform(get("/api/v1/system/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.version").value("1.0.0"))
                .andExpect(jsonPath("$.data.environment").value("test"));
    }
}
